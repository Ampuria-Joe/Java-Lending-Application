package com.lending.loan;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class LoanStatusTest {
 @Test void loanStartsCreated(){Loan loan=new Loan();assertEquals(LoanStatus.CREATED,loan.getStatus());}
 @Test void accruedFeesAreIncludedInOutstandingBalance(){Loan loan=new Loan();loan.setTotalPayable(new java.math.BigDecimal("100.00"));loan.setLateFees(new java.math.BigDecimal("10.00"));loan.setDailyFees(new java.math.BigDecimal("5.00"));loan.setAmountPaid(new java.math.BigDecimal("20.00"));loan.refreshBalance();assertEquals(new java.math.BigDecimal("95.00"),loan.getOutstandingBalance());}
 @Test void balanceNeverGoesBelowZero(){Loan loan=new Loan();loan.setTotalPayable(new java.math.BigDecimal("100"));loan.setAmountPaid(new java.math.BigDecimal("120"));loan.refreshBalance();assertEquals(new java.math.BigDecimal("0.00"),loan.getOutstandingBalance());}
}
