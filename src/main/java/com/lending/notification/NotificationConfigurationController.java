package com.lending.notification;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/notification-config")
public class NotificationConfigurationController {
 private final NotificationTemplateRepository templates; private final NotificationRuleRepository rules; private final CustomerNotificationPreferenceRepository preferences;
 public NotificationConfigurationController(NotificationTemplateRepository t,NotificationRuleRepository r,CustomerNotificationPreferenceRepository p){templates=t;rules=r;preferences=p;}
 @PostMapping("/templates") public NotificationTemplate template(@Valid @RequestBody TemplateRequest r){NotificationTemplate t=new NotificationTemplate();t.setEventType(r.eventType());t.setChannel(r.channel().toUpperCase());t.setBody(r.body());return templates.save(t);}
 @GetMapping("/templates") public List<NotificationTemplate> templates(){return templates.findAll();}
 @PostMapping("/rules") public NotificationRule rule(@Valid @RequestBody RuleRequest r){NotificationRule n=new NotificationRule();n.setEventType(r.eventType());n.setChannel(r.channel().toUpperCase());n.setEnabled(r.enabled());n.setProductId(r.productId());n.setCustomerSegment(r.customerSegment());return rules.save(n);}
 @GetMapping("/rules") public List<NotificationRule> rules(){return rules.findAll();}
 @PutMapping("/customers/{customerId}/preferences/{channel}") public CustomerNotificationPreference preference(@PathVariable Long customerId,@PathVariable String channel,@RequestParam boolean enabled){CustomerNotificationPreference p=preferences.findByCustomerIdAndChannelIgnoreCase(customerId,channel).orElseGet(CustomerNotificationPreference::new);p.setCustomerId(customerId);p.setChannel(channel.toUpperCase());p.setEnabled(enabled);return preferences.save(p);}
 public record TemplateRequest(@NotBlank String eventType,@NotBlank String channel,@NotBlank String body){}
 public record RuleRequest(@NotBlank String eventType,@NotBlank String channel,boolean enabled,Long productId,String customerSegment){}
}
