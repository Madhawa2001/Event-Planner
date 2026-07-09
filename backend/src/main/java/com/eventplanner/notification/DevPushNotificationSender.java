package com.eventplanner.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class DevPushNotificationSender implements PushNotificationSender {

    private static final Logger log = LoggerFactory.getLogger(DevPushNotificationSender.class);

    @Override
    public void send(DeviceToken deviceToken, Notification notification) {
        log.info(
                "Dev push notification: platform={}, userId={}, notificationId={}, title={}, message={}",
                deviceToken.getPlatform(),
                deviceToken.getUser().getId(),
                notification.getId(),
                notification.getTitle(),
                notification.getMessage()
        );
    }
}
