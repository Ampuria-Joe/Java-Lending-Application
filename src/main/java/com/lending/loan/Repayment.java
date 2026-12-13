package com.lending.loan;

import jakarta.persistence.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import java.math.BigDecimal; import java.time.LocalDateTime;

@Entity @Table(name="repayments", uniqueConstraints=@UniqueConstraint(columnNames={"loan_id","reference_number"})) @Getter @Setter @NoArgsConstructor
public class Repayment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="loan_id") private Long loanId;
    @Column(precision=19,scale=2) private BigDecimal amount;
    @Column(name="reference_number") private String referenceNumber;
    private LocalDateTime receivedAt;
    @PrePersist void onCreate(){ receivedAt=LocalDateTime.now(); }
}
