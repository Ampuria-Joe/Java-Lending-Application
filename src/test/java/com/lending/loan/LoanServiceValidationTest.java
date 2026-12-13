package com.lending.loan;
import com.lending.customer.*; import com.lending.product.*;
import org.junit.jupiter.api.Test; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import java.math.BigDecimal; import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class LoanServiceValidationTest {
 @Mock LoanRepository loans; @Mock CustomerRepository customers; @Mock LoanProductRepository products; @Mock InstallmentRepository installments; @Mock RepaymentRepository repayments; @Mock ApplicationEventPublisher events;
 @InjectMocks LoanService service;
 @Test void rejectsInactiveProduct(){
  Customer c=new Customer();c.setId(1L);c.setLoanLimit(new BigDecimal("10000"));
  LoanProduct p=new LoanProduct();p.setId(2L);p.setActive(false);p.setMinAmount(BigDecimal.ONE);p.setMaxAmount(new BigDecimal("1000"));
  when(customers.findById(1L)).thenReturn(Optional.of(c));when(products.findById(2L)).thenReturn(Optional.of(p));
  CreateLoanRequest request=new CreateLoanRequest(1L,2L,new BigDecimal("100"),LoanStructure.LUMP_SUM,1);
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(request));
  verify(loans,never()).save(any());
 }
 @Test void rejectsLoanAboveCustomerLimit(){
  Customer c=new Customer();c.setId(1L);c.setLoanLimit(new BigDecimal("100"));
  LoanProduct p=new LoanProduct();p.setId(2L);p.setActive(true);p.setMinAmount(BigDecimal.ONE);p.setMaxAmount(new BigDecimal("1000"));
  when(customers.findById(1L)).thenReturn(Optional.of(c));when(products.findById(2L)).thenReturn(Optional.of(p));when(loans.findByCustomerId(1L)).thenReturn(java.util.List.of());
  CreateLoanRequest request=new CreateLoanRequest(1L,2L,new BigDecimal("101"),LoanStructure.LUMP_SUM,1);
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(request));
 }
}
