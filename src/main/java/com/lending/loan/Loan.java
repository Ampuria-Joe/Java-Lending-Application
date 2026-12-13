package com.lending.loan;

import jakarta.persistence.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import java.math.BigDecimal; import java.time.LocalDate;

@Entity @Table(name="loans") @Getter @Setter @NoArgsConstructor
public class Loan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long customerId;
    @Column(nullable=false) private Long productId;
    @Enumerated(EnumType.STRING) private LoanStatus status = LoanStatus.CREATED;
    @Enumerated(EnumType.STRING) private LoanStructure structure = LoanStructure.LUMP_SUM;
    @Column(precision=19,scale=2) private BigDecimal principalAmount;
    @Column(precision=19,scale=2) private BigDecimal interestAmount;
    @Column(precision=19,scale=2) private BigDecimal serviceFee;
    @Column(precision=19,scale=2) private BigDecimal lateFees = BigDecimal.ZERO;
    @Column(precision=19,scale=2) private BigDecimal dailyFees = BigDecimal.ZERO;
    @Column(precision=19,scale=2) private BigDecimal totalPayable;
    @Column(precision=19,scale=2) private BigDecimal amountPaid = BigDecimal.ZERO;
    @Column(precision=19,scale=2) private BigDecimal outstandingBalance;
    private int numberOfInstallments = 1;
    private LocalDate createdDate;
    private LocalDate disbursedDate;
    private LocalDate finalDueDate;
    @Version private Long version;
    public void refreshBalance() {BigDecimal balance = totalPayable.add(lateFees).add(dailyFees).subtract(amountPaid);
        outstandingBalance = balance.max(new BigDecimal("0.00")).setScale(2, java.math.RoundingMode.HALF_UP);
    }

}
