package com.lending.loan;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record CreateLoanRequest(@NotNull Long customerId,@NotNull Long productId,@NotNull @DecimalMin("0.01") BigDecimal amount,LoanStructure structure,@Min(1) Integer numberOfInstallments) {}
