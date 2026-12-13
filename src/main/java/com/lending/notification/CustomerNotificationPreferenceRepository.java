package com.lending.notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CustomerNotificationPreferenceRepository extends JpaRepository<CustomerNotificationPreference,Long>{Optional<CustomerNotificationPreference> findByCustomerIdAndChannelIgnoreCase(Long customerId,String channel);}
