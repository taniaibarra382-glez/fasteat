package com.example.fasteattania.notification;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.fasteattania.MainActivity;
import com.example.fasteattania.R;
import com.example.fasteattania.data.model.EstatusOrden;

public class NotificationHelper {

    private static final String CHANNEL_ID = "fasteat_orders_channel";
    private static final String CHANNEL_NAME = "Alertas de Pedidos FastEat";
    private static final String CHANNEL_DESC = "Notificaciones prioritarias para el estado de tus pedidos en cafetería";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance);
            channel.setDescription(CHANNEL_DESC);
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{100, 300, 200, 300});

            NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static void showOrderStatusNotification(Context context, String ordenId, String nuevoEstatus) {
        createNotificationChannel(context);

        String title;
        String body;

        String estatusClean = nuevoEstatus != null ? nuevoEstatus.toLowerCase() : "";

        switch (estatusClean) {
            case EstatusOrden.PREPARANDO:
                title = "👩‍🍳 ¡Tu pedido se está preparando!";
                body = "La cocina ha comenzado a preparar tu orden #" + ordenId + ".";
                break;
            case EstatusOrden.LISTO:
                title = "🎉 ¡TU PEDIDO ESTÁ LISTO PARA RECOGER!";
                body = "Orden #" + ordenId + " lista en caja. ¡Pasa por ella sin hacer filas!";
                break;
            case EstatusOrden.ENTREGADO:
                title = "✅ Pedido Entregado";
                body = "¡Gracias por usar FastEat! Que disfrutes tu alimento.";
                break;
            default:
                title = "🔔 Actualización de Pedido FastEat";
                body = "Tu pedido #" + ordenId + " cambió de estado a " + EstatusOrden.getDisplayName(nuevoEstatus) + ".";
                break;
        }

        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("OPEN_ORDERS", true);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                ordenId != null ? ordenId.hashCode() : 0,
                intent,
                flags
        );

        Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setSound(soundUri)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.notify(ordenId != null ? ordenId.hashCode() : 0, builder.build());
        }
    }
}
