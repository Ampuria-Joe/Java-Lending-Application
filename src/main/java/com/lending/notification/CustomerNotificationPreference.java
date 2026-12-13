package com.lending.notification;
import jakarta.persistence.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
@Entity @Table(name="customer_notification_preferences", uniqueConstraints=@UniqueConstraint(columnNames={"customer_id","channel"}))
@Getter @Setter @NoArgsConstructor
public class CustomerNotificationPreference {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="customer_id",nullable=false) private Long customerId;
 @Column(nullable=false) private String channel;
 private boolean enabled=true;
}
