package com.lending.customer;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="customers") @Getter @Setter @NoArgsConstructor
public class Customer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    @Email @NotBlank @Column(unique=true) private String email;
    @NotBlank private String phoneNumber;
    @NotNull @DecimalMin("0.00") @Column(precision=19,scale=2) private BigDecimal loanLimit;
    private LocalDateTime createdAt;
    @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(28) private Integer billingDayOfMonth;
    private String customerSegment;
    @PrePersist void onCreate(){ createdAt=LocalDateTime.now(); }
}
