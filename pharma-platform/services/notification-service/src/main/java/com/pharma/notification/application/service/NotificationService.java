package com.pharma.notification.application.service;

import com.pharma.notification.domain.model.Notification;
import com.pharma.notification.domain.model.NotificationType;
import com.pharma.notification.infrastructure.persistence.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification sendNotification(String orderId, NotificationType type,
                                          String subject, String message, String recipient) {
        log.info("Sending {} notification for orderId={} to={}", type, orderId, recipient);

        Notification notification = Notification.builder()
                .orderId(orderId)
                .type(type)
                .subject(subject)
                .message(message)
                .recipient(recipient)
                .channel("IN_APP")
                .sent(true)
                .build();

        Notification saved = notificationRepository.save(notification);
        log.info("Notification saved id={} type={}", saved.getId(), type);
        return saved;
    }

    public Page<Notification> getAll(Pageable pageable) {
        return notificationRepository.findAllByOrderByCreatedAtDesc(pageable);
    }
}
