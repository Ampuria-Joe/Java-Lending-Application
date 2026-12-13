package com.lending.loan;
import com.lending.product.*; import org.junit.jupiter.api.Test; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension; import org.springframework.context.ApplicationEventPublisher;
import java.util.Optional; import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class LoanCancellationTest {
 @Mock LoanRepository loans; @Mock com.lending.customer.CustomerRepository customers; @Mock LoanProductRepository products; @Mock InstallmentRepository installments; @Mock RepaymentRepository repayments; @Mock ApplicationEventPublisher events;
 @InjectMocks LoanService service;
 @Test void permitsCancellationBeforeDisbursement(){
  Loan loan=new Loan();loan.setId(3L);loan.setProductId(4L);loan.setStatus(LoanStatus.CREATED);
  LoanProduct product=new LoanProduct();product.setId(4L);
  when(loans.findById(3L)).thenReturn(Optional.of(loan));when(products.findById(4L)).thenReturn(Optional.of(product));when(loans.save(loan)).thenReturn(loan);
  assertEquals(LoanStatus.CANCELLED,service.cancel(3L).getStatus());
 }
 @Test void rejectsCancellationAfterGracePeriod(){
  Loan loan=new Loan();loan.setId(3L);loan.setProductId(4L);loan.setStatus(LoanStatus.OPEN);loan.setDisbursedDate(LocalDate.now().minusDays(5));
  LoanProduct product=new LoanProduct();product.setId(4L);product.setCancellationGracePeriodDays(2);
  when(loans.findById(3L)).thenReturn(Optional.of(loan));when(products.findById(4L)).thenReturn(Optional.of(product));
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.cancel(3L));
 }
}
