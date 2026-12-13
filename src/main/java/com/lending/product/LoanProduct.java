package com.lending.product;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import java.math.BigDecimal;

@Entity @Table(name="loan_products") @Getter @Setter @NoArgsConstructor
public class LoanProduct {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank private String name;
    @NotNull @DecimalMin("0.01") private BigDecimal minAmount;
    @NotNull @DecimalMin("0.01") private BigDecimal maxAmount;
    @NotNull @DecimalMin("0.00") private BigDecimal interestRate;
    @Min(1) private int tenure;
    @Enumerated(EnumType.STRING) private TenureType tenureType = TenureType.DAYS;
    @Enumerated(EnumType.STRING) private FeeType serviceFeeType = FeeType.FIXED;
    @NotNull @DecimalMin("0.00") private BigDecimal serviceFeeValue = BigDecimal.ZERO;
    @NotNull @DecimalMin("0.00") private BigDecimal dailyFeeRate = BigDecimal.ZERO;
    @NotNull @DecimalMin("0.00") private BigDecimal lateFeeAmount = BigDecimal.ZERO;
    @Min(0) private int daysAfterDueBeforeFees = 0;
    @Min(1) private int maxInstallments = 1;
    private boolean active = true;
    @Enumerated(EnumType.STRING) private FeeApplicationTiming serviceFeeTiming = FeeApplicationTiming.AT_ORIGINATION;
    @Min(0) private int cancellationGracePeriodDays = 0;
}
