package com.lending.notification;
import com.lending.customer.CustomerRepository;
import com.lending.customer.Customer;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import java.util.*;
@Component
public class MockNotificationService {
 private final NotificationRepository repo; private final NotificationTemplateRepository templates;
 private final NotificationRuleRepository rules; private final CustomerNotificationPreferenceRepository preferences; private final CustomerRepository customers;
 public MockNotificationService(NotificationRepository r,NotificationTemplateRepository t,NotificationRuleRepository rules,CustomerNotificationPreferenceRepository p,CustomerRepository c){repo=r;templates=t;this.rules=rules;preferences=p;customers=c;}
 @EventListener public void handle(LoanBusinessEvent event){
  String segment=customers.findById(event.getCustomerId()).map(Customer::getCustomerSegment).orElse(null);
  for(String channel:List.of("EMAIL","SMS","PUSH")){
   List<NotificationRule> matching=rules.findAll().stream().filter(rule->rule.getEventType().equals(event.getEventType())&&rule.getChannel().equalsIgnoreCase(channel))
    .filter(rule->rule.getProductId()==null||Objects.equals(rule.getProductId(),event.getProductId()))
    .filter(rule->rule.getCustomerSegment()==null||Objects.equals(rule.getCustomerSegment(),segment))
    .sorted(Comparator.comparingInt((NotificationRule rule)->(rule.getProductId()!=null?1:0)+(rule.getCustomerSegment()!=null?1:0)).reversed()).toList();
   boolean enabled=matching.isEmpty()?(channel.equals("EMAIL")||channel.equals("SMS")):matching.get(0).isEnabled();
   enabled=enabled&&preferences.findByCustomerIdAndChannelIgnoreCase(event.getCustomerId(),channel).map(CustomerNotificationPreference::isEnabled).orElse(true);
   if(!enabled)continue;
   String body=templates.findFirstByEventTypeAndChannelAndActiveTrue(event.getEventType(),channel).map(NotificationTemplate::getBody).orElse(event.getMessage());
   body=body.replace("{{customerId}}",String.valueOf(event.getCustomerId())).replace("{{loanId}}",String.valueOf(event.getLoanId())).replace("{{message}}",event.getMessage());
   Notification n=new Notification();n.setCustomerId(event.getCustomerId());n.setEventType(event.getEventType());n.setChannel(channel);n.setMessage(body);repo.save(n);
   System.out.println("[MOCK "+channel+"] customer="+event.getCustomerId()+", loan="+event.getLoanId()+": "+body);
  }
 }
}
