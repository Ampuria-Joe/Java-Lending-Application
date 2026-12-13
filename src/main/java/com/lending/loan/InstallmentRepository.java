package com.lending.loan;
import org.springframework.data.jpa.repository.JpaRepository;
import com.lending.loan.Installment;
public interface InstallmentRepository extends JpaRepository<Installment, Long> {
    java.util.List<Installment> findByLoanIdOrderBySequenceNumber(Long loanId);
}
