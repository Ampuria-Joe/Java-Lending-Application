package com.lending.loan;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class InstallmentTest {
 @Test void outstandingIsAmountDueLessAmountPaid(){
  Installment i=new Installment();i.setAmountDue(new BigDecimal("120.00"));i.setAmountPaid(new BigDecimal("45.00"));
  assertEquals(new BigDecimal("75.00"),i.outstanding());
 }
 @Test void outstandingNeverBecomesNegative(){
  Installment i=new Installment();i.setAmountDue(new BigDecimal("100.00"));i.setAmountPaid(new BigDecimal("120.00"));
  assertEquals(new BigDecimal("0.00"),i.outstanding());
 }
}
