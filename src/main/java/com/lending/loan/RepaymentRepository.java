package com.lending.loan;
import org.springframework.data.jpa.repository.JpaRepository;
import com.lending.loan.Repayment;
public interface RepaymentRepository extends JpaRepository<Repayment, Long> {
    java.util.List<Repayment> findByLoanIdOrderByReceivedAtDesc(Long loanId);
    boolean existsByLoanIdAndReferenceNumber(Long loanId, String referenceNumber);
}
