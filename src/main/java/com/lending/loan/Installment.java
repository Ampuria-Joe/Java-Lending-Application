package com.lending.loan;

import jakarta.persistence.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import java.math.BigDecimal; import java.time.LocalDate;

@Entity @Table(name="installments") @Getter @Setter @NoArgsConstructor
public class Installment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private Long loanId;
    private int sequenceNumber;
    private LocalDate dueDate;
    @Column(precision=19,scale=2) private BigDecimal amountDue;
    @Column(precision=19,scale=2) private BigDecimal amountPaid = BigDecimal.ZERO;
    private boolean lateFeeApplied;
    private int dailyFeeDaysBilled;
    @Enumerated(EnumType.STRING) private InstallmentStatus status = InstallmentStatus.PENDING;
    public BigDecimal outstanding(){ return amountDue.subtract(amountPaid).max(BigDecimal.ZERO.setScale(2));
    }
}
