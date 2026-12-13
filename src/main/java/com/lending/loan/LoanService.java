package com.lending.loan;

import com.lending.customer.*; import com.lending.product.*; import com.lending.notification.LoanBusinessEvent;
import org.springframework.context.ApplicationEventPublisher; import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException;
import java.math.*; import java.time.*; import java.util.*;

@Service public class LoanService {
 private final LoanRepository loans; private final CustomerRepository customers; private final LoanProductRepository products; private final InstallmentRepository installments; private final RepaymentRepository repayments; private final ApplicationEventPublisher events;
 public LoanService(LoanRepository l,CustomerRepository c,LoanProductRepository p,InstallmentRepository i,RepaymentRepository r,ApplicationEventPublisher e){loans=l;customers=c;products=p;installments=i;repayments=r;events=e;}
 @Transactional public Loan create(CreateLoanRequest r){
  Customer c=customers.findById(r.customerId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found")); LoanProduct p=products.findById(r.productId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
  if(!p.isActive()||r.amount().compareTo(p.getMinAmount())<0||r.amount().compareTo(p.getMaxAmount())>0) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Amount is outside product limits or product is inactive");
  BigDecimal exposure=loans.findByCustomerId(c.getId()).stream().filter(x->x.getStatus()==LoanStatus.CREATED||x.getStatus()==LoanStatus.OPEN||x.getStatus()==LoanStatus.OVERDUE).map(x->x.getStatus()==LoanStatus.CREATED?x.getPrincipalAmount():x.getOutstandingBalance()).reduce(BigDecimal.ZERO,BigDecimal::add);
  if(exposure.add(r.amount()).compareTo(c.getLoanLimit())>0) throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Customer loan limit exceeded");
  LoanStructure structure=r.structure()==null?LoanStructure.LUMP_SUM:r.structure(); int count=structure==LoanStructure.LUMP_SUM?1:(r.numberOfInstallments()==null?1:r.numberOfInstallments()); if(count<1||count>p.getMaxInstallments()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid number of installments");
  BigDecimal interest=money(r.amount().multiply(p.getInterestRate()).divide(new BigDecimal("100"),8,RoundingMode.HALF_UP)); BigDecimal fee=p.getServiceFeeType()==FeeType.PERCENTAGE?money(r.amount().multiply(p.getServiceFeeValue()).divide(new BigDecimal("100"),8,RoundingMode.HALF_UP)):money(p.getServiceFeeValue()); BigDecimal appliedAtOrigination=p.getServiceFeeTiming()==FeeApplicationTiming.AT_ORIGINATION?fee:BigDecimal.ZERO; BigDecimal total=r.amount().add(interest).add(appliedAtOrigination);
  LocalDate today=LocalDate.now(); LocalDate due=p.getTenureType()==TenureType.MONTHS?today.plusMonths(p.getTenure()):today.plusDays(p.getTenure());
  Loan loan=new Loan(); loan.setCustomerId(c.getId());loan.setProductId(p.getId());loan.setPrincipalAmount(money(r.amount()));loan.setInterestAmount(interest);loan.setServiceFee(appliedAtOrigination);loan.setTotalPayable(money(total));loan.setOutstandingBalance(money(total));loan.setStructure(structure);loan.setNumberOfInstallments(count);loan.setCreatedDate(today);loan.setFinalDueDate(due); loan=loans.save(loan);
  BigDecimal each=total.divide(BigDecimal.valueOf(count),2,RoundingMode.DOWN); BigDecimal allocated=BigDecimal.ZERO;
  for(int n=1;n<=count;n++){Installment in=new Installment();in.setLoanId(loan.getId());in.setSequenceNumber(n);in.setAmountDue(n==count?total.subtract(allocated):each);allocated=allocated.add(in.getAmountDue());in.setDueDate(billingDate(today.plusDays((long)Math.ceil((double)(p.getTenureType()==TenureType.MONTHS?p.getTenure()*30:p.getTenure())*n/count)),c.getBillingDayOfMonth()));installments.save(in);}
  events.publishEvent(new LoanBusinessEvent(this,c.getId(),loan.getId(),p.getId(),"LOAN_CREATED","Your loan request has been created.")); return loan;
 }
 @Transactional public Loan disburse(Long id){
  Loan l=get(id); require(l,LoanStatus.CREATED);
  LoanProduct product=products.findById(l.getProductId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
  LocalDate disbursementDate=LocalDate.now();
  l.setStatus(LoanStatus.OPEN); l.setDisbursedDate(disbursementDate);
  LocalDate finalDate=product.getTenureType()==TenureType.MONTHS?disbursementDate.plusMonths(product.getTenure()):disbursementDate.plusDays(product.getTenure());
  l.setFinalDueDate(finalDate);
  List<Installment> schedule=installments.findByLoanIdOrderBySequenceNumber(id);
  for(Installment installment:schedule){
   int sequence=installment.getSequenceNumber();
   LocalDate due=product.getTenureType()==TenureType.MONTHS
       ? disbursementDate.plusMonths((long)Math.ceil((double)product.getTenure()*sequence/l.getNumberOfInstallments()))
       : disbursementDate.plusDays((long)Math.ceil((double)product.getTenure()*sequence/l.getNumberOfInstallments()));
   Customer customer=customers.findById(l.getCustomerId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found")); installment.setDueDate(billingDate(due,customer.getBillingDayOfMonth())); installments.save(installment);
  }
  if(!schedule.isEmpty()) l.setFinalDueDate(schedule.get(schedule.size()-1).getDueDate());
  if(product.getServiceFeeTiming()==FeeApplicationTiming.POST_DISBURSEMENT && l.getServiceFee().signum()==0) {
   BigDecimal fee=product.getServiceFeeType()==FeeType.PERCENTAGE
       ? money(l.getPrincipalAmount().multiply(product.getServiceFeeValue()).divide(new BigDecimal("100"),8,RoundingMode.HALF_UP))
       : money(product.getServiceFeeValue());
   l.setServiceFee(fee); l.setTotalPayable(l.getTotalPayable().add(fee));
   if(!schedule.isEmpty()){Installment last=schedule.get(schedule.size()-1);last.setAmountDue(last.getAmountDue().add(fee));installments.save(last);}
   l.refreshBalance();
  }
  Loan saved=loans.save(l);
  events.publishEvent(new LoanBusinessEvent(this,l.getCustomerId(),id,l.getProductId(),"LOAN_DISBURSED","Your loan has been disbursed successfully."));
  return saved;
 }
 @Transactional public Loan cancel(Long id){
  Loan l=get(id); LoanProduct product=products.findById(l.getProductId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
  LocalDate today=LocalDate.now();
  if(l.getStatus()==LoanStatus.CREATED){l.setStatus(LoanStatus.CANCELLED);return loans.save(l);}
  if(l.getStatus()==LoanStatus.OPEN && product.getCancellationGracePeriodDays()>0 && l.getDisbursedDate()!=null && !today.isAfter(l.getDisbursedDate().plusDays(product.getCancellationGracePeriodDays()))){l.setStatus(LoanStatus.CANCELLED);return loans.save(l);}
  throw new ResponseStatusException(HttpStatus.CONFLICT,"Loan cannot be cancelled in its current state or the grace period has expired");
 }
 @Transactional public Repayment repay(Long id,RepaymentRequest r){Loan l=get(id);if(l.getStatus()!=LoanStatus.OPEN&&l.getStatus()!=LoanStatus.OVERDUE)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only open or overdue loans can be repaid");if(r.amount().compareTo(l.getOutstandingBalance())>0)throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,"Repayment exceeds outstanding balance");if(repayments.existsByLoanIdAndReferenceNumber(id,r.referenceNumber()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Duplicate repayment reference");
  Repayment receipt=new Repayment();receipt.setLoanId(id);receipt.setAmount(money(r.amount()));receipt.setReferenceNumber(r.referenceNumber());repayments.save(receipt);l.setAmountPaid(l.getAmountPaid().add(r.amount()));l.refreshBalance();
  BigDecimal remaining=r.amount();
  BigDecimal lateApplied=remaining.min(l.getLateFees()); l.setLateFees(l.getLateFees().subtract(lateApplied)); remaining=remaining.subtract(lateApplied);
  BigDecimal dailyApplied=remaining.min(l.getDailyFees()); l.setDailyFees(l.getDailyFees().subtract(dailyApplied)); remaining=remaining.subtract(dailyApplied);
  for(Installment in:installments.findByLoanIdOrderBySequenceNumber(id)){BigDecimal due=in.outstanding();if(remaining.signum()<=0)break;BigDecimal applied=remaining.min(due);in.setAmountPaid(in.getAmountPaid().add(applied));remaining=remaining.subtract(applied);in.setStatus(in.outstanding().signum()==0?InstallmentStatus.PAID:InstallmentStatus.PART_PAID);installments.save(in);}
  l.refreshBalance();
  if(l.getOutstandingBalance().signum()==0)l.setStatus(LoanStatus.CLOSED);else if(l.getStatus()==LoanStatus.OVERDUE&&installments.findByLoanIdOrderBySequenceNumber(id).stream().noneMatch(i->i.getDueDate().isBefore(LocalDate.now())&&i.outstanding().signum()>0))l.setStatus(LoanStatus.OPEN);
  loans.save(l);events.publishEvent(new LoanBusinessEvent(this,l.getCustomerId(),id,l.getProductId(),"REPAYMENT_RECEIVED","We received your repayment of KES "+r.amount()+"."));return receipt;
 }
 @Transactional public Loan writeOff(Long id){Loan l=get(id);require(l,LoanStatus.OVERDUE);l.setStatus(LoanStatus.WRITTEN_OFF);return loans.save(l);}
 public Loan get(Long id){return loans.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Loan not found"));} public List<Loan> all(){return loans.findAll();} public List<Installment> schedule(Long id){get(id);return installments.findByLoanIdOrderBySequenceNumber(id);} public List<Repayment> history(Long id){get(id);return repayments.findByLoanIdOrderByReceivedAtDesc(id);}
 private LocalDate billingDate(LocalDate base,Integer billingDay){
  if(billingDay==null)return base;
  LocalDate candidate=base.withDayOfMonth(Math.min(billingDay,base.lengthOfMonth()));
  return candidate.isBefore(base)?base.plusMonths(1).withDayOfMonth(Math.min(billingDay,base.plusMonths(1).lengthOfMonth())):candidate;
 }
 private void require(Loan l,LoanStatus s){if(l.getStatus()!=s)throw new ResponseStatusException(HttpStatus.CONFLICT,"Loan must be in state "+s);}
 private BigDecimal money(BigDecimal v){return v.setScale(2,RoundingMode.HALF_UP);}
}
