package com.lending.notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate,Long>{Optional<NotificationTemplate> findFirstByEventTypeAndChannelAndActiveTrue(String eventType,String channel);}
