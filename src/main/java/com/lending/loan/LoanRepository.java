package com.lending.loan;
import org.springframework.data.jpa.repository.JpaRepository;
import com.lending.loan.Loan;
public interface LoanRepository extends JpaRepository<Loan, Long> {
    java.util.List<Loan> findByCustomerId(Long customerId);
    java.util.List<Loan> findByStatusIn(java.util.Collection<LoanStatus> statuses);
}
