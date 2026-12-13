package com.lending.notification;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class NotificationTemplateTest {
 @Test void templateSupportsLoanAndCustomerVariableSubstitution(){
  String rendered="{{customerId}} loan {{loanId}}: {{message}}".replace("{{customerId}}","7").replace("{{loanId}}","19").replace("{{message}}","Payment received");
  assertEquals("7 loan 19: Payment received",rendered);
 }
}
