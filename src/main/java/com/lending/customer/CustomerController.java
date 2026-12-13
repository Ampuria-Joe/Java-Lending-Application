package com.lending.customer;
import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.List;
@RestController @RequestMapping("/api/customers") public class CustomerController {
 private final CustomerService service; public CustomerController(CustomerService s){service=s;}
 @PostMapping public Customer create(@Valid @RequestBody CustomerRequest r){return service.create(r);}
 @PatchMapping("/{id}/billing-cycle") public Customer billingCycle(@PathVariable Long id,@RequestParam(required=false) Integer dayOfMonth){return service.updateBillingDay(id,dayOfMonth);}
 @GetMapping public List<Customer> all(){return service.all();}
 @GetMapping("/{id}") public Customer get(@PathVariable Long id){return service.get(id);}
 @PatchMapping("/{id}/loan-limit") public Customer limit(@PathVariable Long id,@RequestParam BigDecimal amount){return service.updateLimit(id,amount);}
}
