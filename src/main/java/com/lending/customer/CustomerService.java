package com.lending.customer;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.http.HttpStatus; import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal; import java.util.List;
@Service public class CustomerService {
 private final CustomerRepository repo; public CustomerService(CustomerRepository repo){this.repo=repo;}
 @Transactional public Customer create(CustomerRequest r){ Customer c=new Customer(); c.setFirstName(r.firstName()); c.setLastName(r.lastName()); c.setEmail(r.email()); c.setPhoneNumber(r.phoneNumber()); c.setLoanLimit(r.loanLimit()); c.setBillingDayOfMonth(r.billingDayOfMonth()); c.setCustomerSegment(r.customerSegment()); return repo.save(c); }
 @Transactional public Customer updateBillingDay(Long id,Integer day){if(day!=null&&(day<1||day>28))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Billing day must be between 1 and 28");Customer c=get(id);c.setBillingDayOfMonth(day);return repo.save(c);}
 public List<Customer> all(){return repo.findAll();} public Customer get(Long id){return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found"));}
 @Transactional public Customer updateLimit(Long id, BigDecimal limit){if(limit==null||limit.signum()<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Loan limit must be zero or more"); Customer c=get(id); c.setLoanLimit(limit); return repo.save(c);}
}
