package com.eventplanner.notification;

public interface PushNotificationSender {

    void send(DeviceToken deviceToken, Notification notification);
}
