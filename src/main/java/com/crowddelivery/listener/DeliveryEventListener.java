package com.crowddelivery.listener;

import com.crowddelivery.entity.Delivery;
import com.crowddelivery.entity.Notification;
import com.crowddelivery.entity.User;
import com.crowddelivery.entity.enums.DeliveryStatus;
import com.crowddelivery.entity.enums.Role;
import com.crowddelivery.event.DeliveryCreatedEvent;
import com.crowddelivery.event.DeliveryStatusChangedEvent;
import com.crowddelivery.repository.NotificationRepository;
import com.crowddelivery.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Event listener for delivery-related events.
 * Observer pattern: creates notifications when deliveries are created or status changes.
 */
@Component
public class DeliveryEventListener {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Observer Pattern: Listen to delivery creation events
    @EventListener
    @Async
    public void handleDeliveryCreated(DeliveryCreatedEvent event) {
        Delivery delivery = event.getDelivery();
        
        // Notify all commuters about new delivery
        List<User> commuters = userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.COMMUTER)
                .toList();
        
        String title = "New Delivery Available";
        String message = String.format("A new delivery from %s to %s is available for pickup. Price: $%.2f", 
            delivery.getPickupLocation(), delivery.getDropLocation(), delivery.getPrice());
        
        // Create notification for each commuter
        for (User commuter : commuters) {
            Notification notification = new Notification();
            notification.setUser(commuter);
            notification.setDelivery(delivery);
            notification.setTitle(title);
            notification.setMessage(message);
            notification.setType("INFO");
            notification.setIsRead(false);
            notificationRepository.save(notification);
        }
    }
    
    // Observer Pattern: Listen to delivery status change events
    @EventListener
    @Async
    public void handleDeliveryStatusChanged(DeliveryStatusChangedEvent event) {
        Delivery delivery = event.getDelivery();
        DeliveryStatus newStatus = event.getNewStatus();
        
        // Notify customer about status changes
        if (delivery.getCustomer() != null) {
            Notification customerNotification = createStatusNotification(
                delivery.getCustomer(),
                delivery,
                newStatus,
                "customer"
            );
            notificationRepository.save(customerNotification);
        }
        
        // Notify commuter about status changes
        if (delivery.getCommuter() != null) {
            Notification commuterNotification = createStatusNotification(
                delivery.getCommuter(),
                delivery,
                newStatus,
                "commuter"
            );
            notificationRepository.save(commuterNotification);
        }
    }
    
    private Notification createStatusNotification(User user, Delivery delivery, DeliveryStatus status, String userType) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setDelivery(delivery);
        
        String title;
        String message;
        String type;
        
        switch (status) {
            case ASSIGNED:
                if ("customer".equals(userType)) {
                    title = "Delivery Assigned";
                    message = String.format("Your delivery #%d has been assigned to a commuter.", delivery.getId());
                    type = "SUCCESS";
                } else {
                    title = "Delivery Accepted";
                    message = String.format("You have successfully accepted delivery #%d.", delivery.getId());
                    type = "SUCCESS";
                }
                break;
            case PICKED_UP:
                if ("customer".equals(userType)) {
                    title = "Package Picked Up";
                    message = String.format("Your package for delivery #%d has been picked up by the commuter.", delivery.getId());
                    type = "INFO";
                } else {
                    title = "Package Picked Up";
                    message = String.format("You have picked up the package for delivery #%d.", delivery.getId());
                    type = "SUCCESS";
                }
                break;
            case DELIVERED:
                if ("customer".equals(userType)) {
                    title = "Delivery Completed";
                    message = String.format("Your delivery #%d has been successfully delivered!", delivery.getId());
                    type = "SUCCESS";
                } else {
                    title = "Delivery Completed";
                    message = String.format("You have successfully delivered package #%d. Great job!", delivery.getId());
                    type = "SUCCESS";
                }
                break;
            default:
                title = "Delivery Update";
                message = String.format("Delivery #%d status updated to %s.", delivery.getId(), status);
                type = "INFO";
        }
        
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setIsRead(false);
        
        return notification;
    }
}

