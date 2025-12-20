package com.devrobin.cloudmessagingapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {


    private static final String TAG = "FIREBASEMSGSERVICE";

    @Override
    public void onMessageReceived(@NonNull RemoteMessage message) {

        Log.v(TAG, "From " + message.getFrom());


        //Check for Data Payloads in the message
        if (message.getData().size() > 0){
            Log.v(TAG, "Message Data Payload" + message.getData());

            if (true){
                scheduleJob();
            }
            else {
                handleNow();
            }
        }

        //Check for Notification payloads in the message
        if (message.getNotification() != null){
            Log.v(TAG, "Message Notification Payloads" + message.getNotification().getBody());
        }

    }

    @Override
    public void onNewToken(@NonNull String token) {
        Log.d(TAG, "onNewToken" + token);

        sendRegistrationServer(token);
    }

    private void scheduleJob() {

        OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(MyWork.class).build();

        WorkManager.getInstance(this).beginWith(workRequest).enqueue();
    }

    private void handleNow(){
        Log.d(TAG, "Short Lived Task is done!");
    }

    private void sendRegistrationServer(String token){

    }

    private void sendNotification(String messageBody){

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_ONE_SHOT);

        String channelId = getString(R.string.default_notification_channel_id);
        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.bell)
                .setContentTitle(getString(R.string.fm_message))
                .setContentText(messageBody)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){

            NotificationChannel notificationChannel = new NotificationChannel(channelId, "Notification Channel", NotificationManager.IMPORTANCE_DEFAULT);

            notificationManager.createNotificationChannel(notificationChannel);

        }


        notificationManager.notify(0, notificationBuilder.build());

    }
}
