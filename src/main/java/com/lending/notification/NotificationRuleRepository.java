package com.lending.notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface NotificationRuleRepository extends JpaRepository<NotificationRule,Long>{Optional<NotificationRule> findFirstByEventTypeAndChannel(String eventType,String channel);}
