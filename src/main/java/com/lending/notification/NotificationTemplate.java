package com.lending.notification;
import jakarta.persistence.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
@Entity @Table(name="notification_templates", uniqueConstraints=@UniqueConstraint(columnNames={"event_type","channel"}))
@Getter @Setter @NoArgsConstructor
public class NotificationTemplate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="event_type",nullable=false) private String eventType;
 @Column(nullable=false) private String channel;
 @Column(length=1000,nullable=false) private String body;
 private boolean active=true;
}
