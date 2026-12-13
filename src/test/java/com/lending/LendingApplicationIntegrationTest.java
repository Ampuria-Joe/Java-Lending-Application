package com.lending;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={
 "spring.datasource.url=jdbc:h2:mem:tezza-test;DB_CLOSE_DELAY=-1",
 "spring.datasource.driver-class-name=org.h2.Driver",
 "spring.jpa.hibernate.ddl-auto=create-drop",
 "app.sweep.cron=0 0 1 1 1 *"
})
@AutoConfigureMockMvc
class LendingApplicationIntegrationTest {
 @Autowired MockMvc mvc;
 @Test void customerAndProductCanBePersistedThroughRestApi() throws Exception {
  mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON)
   .content("{\"firstName\":\"Test\",\"lastName\":\"Customer\",\"email\":\"test@example.com\",\"phoneNumber\":\"+254700000000\",\"loanLimit\":5000,\"billingDayOfMonth\":15,\"customerSegment\":\"RETAIL\"}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.id").exists()).andExpect(jsonPath("$.customerSegment").value("RETAIL"));
  mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
   .content("{\"name\":\"Test Loan\",\"minAmount\":100,\"maxAmount\":2000,\"interestRate\":5,\"tenure\":30,\"tenureType\":\"DAYS\",\"serviceFeeType\":\"FIXED\",\"serviceFeeValue\":10,\"dailyFeeRate\":0,\"lateFeeAmount\":50,\"daysAfterDueBeforeFees\":2,\"maxInstallments\":3,\"serviceFeeTiming\":\"POST_DISBURSEMENT\",\"cancellationGracePeriodDays\":2}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.serviceFeeTiming").value("POST_DISBURSEMENT"));
 }
}
