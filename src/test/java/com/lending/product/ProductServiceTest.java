package com.lending.product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class ProductServiceTest {
 @Mock LoanProductRepository repository; @InjectMocks ProductService service;
 @Test void rejectsMaximumBelowMinimum(){
  ProductRequest request=new ProductRequest("Test",new BigDecimal("100"),new BigDecimal("50"),BigDecimal.ZERO,30,TenureType.DAYS,FeeType.FIXED,BigDecimal.ZERO,BigDecimal.ZERO,BigDecimal.ZERO,0,3,FeeApplicationTiming.AT_ORIGINATION,0);
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(request));
  verify(repository,never()).save(any());
 }
}
