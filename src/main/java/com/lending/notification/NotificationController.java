package com.lending.notification;
import org.springframework.web.bind.annotation.*; import java.util.List;
@RestController @RequestMapping("/api/notifications") public class NotificationController {
 private final NotificationRepository repo; public NotificationController(NotificationRepository r){repo=r;}
 @GetMapping public List<Notification> all(){return repo.findAll();}
 @GetMapping("/customer/{customerId}") public List<Notification> customer(@PathVariable Long customerId){return repo.findByCustomerId(customerId);}
}
