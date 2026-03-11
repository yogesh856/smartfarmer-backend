package com.smartfarmer.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class FcmService {
    private final FirebaseMessaging firebaseMessaging;

    public FcmService() {
        this.firebaseMessaging = FirebaseMessaging.getInstance();
    }

    public void sendToToken(String token, String title, String body, Map<String, String> data) {
        if (token == null || token.isBlank()) return;

        Message.Builder builder = Message.builder()
                .setToken(token)
                .setNotification(Notification.builder().setTitle(title).setBody(body).build());

        if (data != null && !data.isEmpty()) {
            builder.putAllData(data);
        }

        try {
            firebaseMessaging.send(builder.build());
        } catch (FirebaseMessagingException e) {
            // Non-fatal for backend flow; token could be invalid/expired
        }
    }
}

