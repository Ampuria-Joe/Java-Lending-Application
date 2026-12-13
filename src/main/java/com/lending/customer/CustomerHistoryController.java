package com.lending.customer;
import com.lending.loan.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.*;
@RestController @RequestMapping("/api/customers")
public class CustomerHistoryController {
 private final CustomerRepository customers; private final LoanRepository loans; private final RepaymentRepository repayments;
 public CustomerHistoryController(CustomerRepository c,LoanRepository l,RepaymentRepository r){customers=c;loans=l;repayments=r;}
 @GetMapping("/{id}/financial-history") public FinancialHistory history(@PathVariable Long id){
  customers.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found"));
  List<Loan> customerLoans=loans.findByCustomerId(id);
  BigDecimal borrowed=customerLoans.stream().map(Loan::getPrincipalAmount).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
  BigDecimal repaid=customerLoans.stream().map(Loan::getAmountPaid).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
  BigDecimal exposure=customerLoans.stream().filter(l->l.getStatus()==LoanStatus.CREATED||l.getStatus()==LoanStatus.OPEN||l.getStatus()==LoanStatus.OVERDUE).map(l->l.getStatus()==LoanStatus.CREATED?l.getPrincipalAmount():l.getOutstandingBalance()).filter(Objects::nonNull).reduce(BigDecimal.ZERO,BigDecimal::add);
  return new FinancialHistory(id,customerLoans.size(),borrowed,repaid,exposure,customerLoans.stream().map(l->new LoanHistory(l.getId(),l.getStatus(),l.getPrincipalAmount(),l.getAmountPaid(),l.getOutstandingBalance(),repayments.findByLoanIdOrderByReceivedAtDesc(l.getId()).size())).toList());
 }
 public record FinancialHistory(Long customerId,int loanCount,BigDecimal totalPrincipalBorrowed,BigDecimal totalRepaid,BigDecimal currentExposure,List<LoanHistory> loans){}
 public record LoanHistory(Long loanId,LoanStatus status,BigDecimal principal,BigDecimal amountPaid,BigDecimal outstanding,int repaymentCount){}
}
