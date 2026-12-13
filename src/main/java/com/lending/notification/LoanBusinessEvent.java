package com.lending.notification;
import org.springframework.context.ApplicationEvent;
public class LoanBusinessEvent extends ApplicationEvent {
 private final Long customerId; private final Long loanId; private final Long productId; private final String eventType; private final String message;
 public LoanBusinessEvent(Object source,Long customerId,Long loanId,String eventType,String message){this(source,customerId,loanId,null,eventType,message);}
 public LoanBusinessEvent(Object source,Long customerId,Long loanId,Long productId,String eventType,String message){super(source);this.customerId=customerId;this.loanId=loanId;this.productId=productId;this.eventType=eventType;this.message=message;}
 public Long getCustomerId(){return customerId;} public Long getLoanId(){return loanId;} public Long getProductId(){return productId;} public String getEventType(){return eventType;} public String getMessage(){return message;}
}
