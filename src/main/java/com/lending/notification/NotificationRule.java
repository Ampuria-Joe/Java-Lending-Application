package com.lending.notification;
import jakarta.persistence.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
@Entity @Table(name="notification_rules") @Getter @Setter @NoArgsConstructor
public class NotificationRule {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private String eventType;
 @Column(nullable=false) private String channel;
 private boolean enabled=true;
 private Long productId;
 private String customerSegment;
}
