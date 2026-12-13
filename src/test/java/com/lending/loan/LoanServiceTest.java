package com.lending.loan;
import com.lending.customer.CustomerRepository; import com.lending.product.LoanProductRepository; import com.lending.customer.Customer; import com.lending.product.LoanProduct; import com.lending.loan.*;
import org.junit.jupiter.api.Test; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension; import org.springframework.context.ApplicationEventPublisher; import java.math.BigDecimal; import java.util.Optional; import static org.junit.jupiter.api.Assertions.*; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class LoanServiceTest {
 @Mock LoanRepository loans; @Mock CustomerRepository customers; @Mock LoanProductRepository products; @Mock InstallmentRepository installments; @Mock RepaymentRepository repayments; @Mock ApplicationEventPublisher events;
 @InjectMocks LoanService service;
 @Test void rejectsMissingCustomer(){when(customers.findById(99L)).thenReturn(Optional.empty());CreateLoanRequest request=new CreateLoanRequest(99L,1L,new BigDecimal("100"),LoanStructure.LUMP_SUM,1);assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(request));}
}
