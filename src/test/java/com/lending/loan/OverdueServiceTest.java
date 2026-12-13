package com.lending.loan;
import com.lending.product.*; import com.lending.notification.LoanBusinessEvent;
import org.junit.jupiter.api.Test; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension; import org.springframework.context.ApplicationEventPublisher;
import java.time.LocalDate; import java.util.List; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class OverdueServiceTest {
 @Mock LoanRepository loans; @Mock LoanProductRepository products; @Mock InstallmentRepository installments; @Mock ApplicationEventPublisher events;
 @InjectMocks OverdueService service;
 @Test void ignoresLoansWithoutPastDueOutstandingInstallments(){
  Loan loan=new Loan();loan.setId(1L);loan.setProductId(2L);loan.setStatus(LoanStatus.OPEN);
  LoanProduct product=new LoanProduct();product.setId(2L);
  when(loans.findByStatusIn(anyCollection())).thenReturn(List.of(loan));when(products.findById(2L)).thenReturn(Optional.of(product));when(installments.findByLoanIdOrderBySequenceNumber(1L)).thenReturn(List.of());
  assertEquals(0,service.sweep(LocalDate.now()));
  verify(events,never()).publishEvent(any(LoanBusinessEvent.class));
  verify(loans,never()).save(any());
 }
}
