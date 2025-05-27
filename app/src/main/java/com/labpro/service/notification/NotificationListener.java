package com.labpro.service.notification;

import com.labpro.model.user.User;

public interface NotificationListener {
    public void  onNotificationReceived(String message, User user);
}
