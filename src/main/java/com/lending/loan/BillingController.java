package com.lending.loan;

import com.lending.customer.Customer;
import com.lending.customer.CustomerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/billing")
public class BillingController {
    private final CustomerRepository customers;
    private final LoanRepository loans;
    private final InstallmentRepository installments;
    public BillingController(CustomerRepository customers, LoanRepository loans, InstallmentRepository installments) {
        this.customers=customers; this.loans=loans; this.installments=installments;
    }
    @GetMapping("/customers/{customerId}/statement")
    public ConsolidatedStatement statement(@PathVariable Long customerId, @RequestParam(required=false) LocalDate dueDate) {
        Customer customer=customers.findById(customerId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found"));
        List<ConsolidatedStatement.Line> lines=new ArrayList<>();
        for(Loan loan:loans.findByCustomerId(customerId)) {
            if(loan.getStatus()!=LoanStatus.OPEN && loan.getStatus()!=LoanStatus.OVERDUE) continue;
            for(Installment item:installments.findByLoanIdOrderBySequenceNumber(loan.getId())) {
                if(item.outstanding().signum()>0 && (dueDate==null || item.getDueDate().equals(dueDate)))
                    lines.add(new ConsolidatedStatement.Line(loan.getId(),item.getId(),item.getDueDate(),item.outstanding()));
            }
        }
        lines.sort(Comparator.comparing(ConsolidatedStatement.Line::dueDate));
        BigDecimal total=lines.stream().map(ConsolidatedStatement.Line::amountDue).reduce(BigDecimal.ZERO,BigDecimal::add);
        return new ConsolidatedStatement(customerId,customer.getBillingDayOfMonth(),lines,total);
    }
    public record ConsolidatedStatement(Long customerId,Integer configuredBillingDay,List<Line> obligations,BigDecimal totalDue) {
        public record Line(Long loanId,Long installmentId,LocalDate dueDate,BigDecimal amountDue) {}
    }
}
