package com.lending.customer;
import jakarta.validation.constraints.*; import java.math.BigDecimal;
public record CustomerRequest(@NotBlank String firstName,@NotBlank String lastName,@NotBlank @Email String email,@NotBlank String phoneNumber,@NotNull @DecimalMin("0.00") BigDecimal loanLimit,@Min(1) @Max(28) Integer billingDayOfMonth,String customerSegment) {}
