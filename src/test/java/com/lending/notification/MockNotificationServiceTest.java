package com.lending.notification;
import com.lending.customer.CustomerRepository;
import org.junit.jupiter.api.Test; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.*; import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional; import java.util.List;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class MockNotificationServiceTest {
 @Mock NotificationRepository repository; @Mock NotificationTemplateRepository templates; @Mock NotificationRuleRepository rules; @Mock CustomerNotificationPreferenceRepository preferences; @Mock CustomerRepository customers;
 @Test void defaultsToEmailAndSmsAndDoesNotSendPushWithoutRule(){
  MockNotificationService service=new MockNotificationService(repository,templates,rules,preferences,customers);
  when(rules.findAll()).thenReturn(List.of());when(customers.findById(10L)).thenReturn(Optional.empty());
  when(preferences.findByCustomerIdAndChannelIgnoreCase(10L,"EMAIL")).thenReturn(Optional.empty());
  when(preferences.findByCustomerIdAndChannelIgnoreCase(10L,"SMS")).thenReturn(Optional.empty());
  when(templates.findFirstByEventTypeAndChannelAndActiveTrue(anyString(),anyString())).thenReturn(Optional.empty());
  service.handle(new LoanBusinessEvent(this,10L,20L,"LOAN_CREATED","Loan created"));
  verify(repository,times(2)).save(any(Notification.class));
 }
 @Test void customerPreferenceCanDisableEmail(){
  MockNotificationService service=new MockNotificationService(repository,templates,rules,preferences,customers);
  CustomerNotificationPreference disabled=new CustomerNotificationPreference();disabled.setChannel("EMAIL");disabled.setEnabled(false);
  when(rules.findAll()).thenReturn(List.of());when(customers.findById(10L)).thenReturn(Optional.empty());
  when(preferences.findByCustomerIdAndChannelIgnoreCase(10L,"EMAIL")).thenReturn(Optional.of(disabled));
  when(preferences.findByCustomerIdAndChannelIgnoreCase(10L,"SMS")).thenReturn(Optional.empty());
  when(templates.findFirstByEventTypeAndChannelAndActiveTrue(anyString(),anyString())).thenReturn(Optional.empty());
  service.handle(new LoanBusinessEvent(this,10L,20L,"LOAN_CREATED","Loan created"));
  verify(repository,times(1)).save(any(Notification.class));
 }
}
