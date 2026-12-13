package com.lending.loan;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record RepaymentRequest(@NotNull @DecimalMin("0.01") BigDecimal amount,@NotBlank String referenceNumber) {}
