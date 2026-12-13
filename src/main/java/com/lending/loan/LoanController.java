package com.lending.loan;
import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/loans") public class LoanController {
 private final LoanService service; public LoanController(LoanService s){service=s;}
 @PostMapping public Loan create(@Valid @RequestBody CreateLoanRequest r){return service.create(r);}
 @GetMapping public List<Loan> all(){return service.all();}
 @GetMapping("/{id}") public Loan get(@PathVariable Long id){return service.get(id);}
 @GetMapping("/{id}/installments") public List<Installment> schedule(@PathVariable Long id){return service.schedule(id);}
 @GetMapping("/{id}/repayments") public List<Repayment> history(@PathVariable Long id){return service.history(id);}
 @PatchMapping("/{id}/disburse") public Loan disburse(@PathVariable Long id){return service.disburse(id);}
 @PatchMapping("/{id}/cancel") public Loan cancel(@PathVariable Long id){return service.cancel(id);}
 @PatchMapping("/{id}/write-off") public Loan writeOff(@PathVariable Long id){return service.writeOff(id);}
 @PostMapping("/{id}/repayments") public Repayment repay(@PathVariable Long id,@Valid @RequestBody RepaymentRequest r){return service.repay(id,r);}
}
