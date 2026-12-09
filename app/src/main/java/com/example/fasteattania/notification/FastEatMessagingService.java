package com.example.fasteattania.notification;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.fasteattania.data.model.EstatusOrden;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.Map;

public class FastEatMessagingService extends FirebaseMessagingService {

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d("FCM", "Nuevo FCM Token recibido: " + token);
    }

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {
        super.onMessageReceived(message);
        Log.d("FCM", "Mensaje recibido de FCM: " + message.getData());

        Map<String, String> data = message.getData();
        String ordenId = data.containsKey("orden_id") ? data.get("orden_id") : "ORD-001";
        String estatus = data.containsKey("estatus") ? data.get("estatus") : EstatusOrden.LISTO;

        NotificationHelper.showOrderStatusNotification(getApplicationContext(), ordenId, estatus);
    }
}
