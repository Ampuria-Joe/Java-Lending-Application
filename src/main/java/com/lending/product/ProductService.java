package com.lending.product;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.http.HttpStatus; import org.springframework.web.server.ResponseStatusException; import java.util.List;
@Service public class ProductService {
 private final LoanProductRepository repo; public ProductService(LoanProductRepository repo){this.repo=repo;}
 @Transactional public LoanProduct create(ProductRequest r){ validate(r); LoanProduct p=new LoanProduct(); apply(p,r); return repo.save(p); }
 @Transactional public LoanProduct update(Long id,ProductRequest r){validate(r); LoanProduct p=get(id); apply(p,r); return repo.save(p);}
 private void validate(ProductRequest r){if(r.maxAmount().compareTo(r.minAmount())<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"maxAmount must be greater than minAmount");}
 private void apply(LoanProduct p,ProductRequest r){p.setName(r.name());p.setMinAmount(r.minAmount());p.setMaxAmount(r.maxAmount());p.setInterestRate(r.interestRate());p.setTenure(r.tenure());p.setTenureType(r.tenureType()==null?TenureType.DAYS:r.tenureType());p.setServiceFeeType(r.serviceFeeType()==null?FeeType.FIXED:r.serviceFeeType());p.setServiceFeeValue(r.serviceFeeValue());p.setDailyFeeRate(r.dailyFeeRate());p.setLateFeeAmount(r.lateFeeAmount());p.setDaysAfterDueBeforeFees(r.daysAfterDueBeforeFees());p.setMaxInstallments(r.maxInstallments());p.setServiceFeeTiming(r.serviceFeeTiming()==null?FeeApplicationTiming.AT_ORIGINATION:r.serviceFeeTiming());p.setCancellationGracePeriodDays(r.cancellationGracePeriodDays());p.setActive(true);}
 public List<LoanProduct> all(){return repo.findAll();} public LoanProduct get(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));}
}
