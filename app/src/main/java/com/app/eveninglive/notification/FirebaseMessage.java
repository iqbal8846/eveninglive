package com.app.eveninglive.notification;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import com.app.eveninglive.MainApplication;
import com.app.eveninglive.R;
import com.app.eveninglive.SessionManager;
import com.app.eveninglive.activity.HostRequestActivity;
import com.app.eveninglive.activity.SplashActivity;
import com.app.eveninglive.audioLive.WatchAudioLiveActivity;
import com.app.eveninglive.chat.ChatActivity;
import com.app.eveninglive.pk.HostPKLiveActivity;
import com.app.eveninglive.pkRoot.PkAudioLiveUserRoot;
import com.app.eveninglive.posts.FeedListActivity;
import com.app.eveninglive.reels.ReelsActivity;
import com.app.eveninglive.retrofit.Const;
import com.app.eveninglive.user.guestUser.GuestActivity;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

public class FirebaseMessage extends FirebaseMessagingService {
    public static final String TAG = "mmmmmm";
    private SessionManager sessionManager;

    @NonNull
    @Override
    protected Intent getStartCommandIntent(@NonNull Intent intent) {
        Log.d(TAG, "getStartCommandIntent: ");
        return super.getStartCommandIntent(intent);
    }

    boolean isLocal = false;

    @Override
    public boolean handleIntentOnMainThread(@NonNull Intent intent) {
        Log.d(TAG, "handleIntentOnMainThread: " + intent.toString());
        return super.handleIntentOnMainThread(intent);

    }

    public FirebaseMessage() {
        super();
    }


    @Override
    public void handleIntent(@NonNull Intent intent) {
//        super.handleIntent(intent);
        Log.d(TAG, "handleIntent: " + intent.toString());
        Log.d(TAG, "handleIntent: " + intent.getExtras().toString());
        if (intent.getExtras() != null) {
            for (String key : intent.getExtras().keySet()) {
                Object value = intent.getExtras().get(key);
                Log.d("Activity onResume", "Key: " + key + " Value: " + value);
            }
        }
        try {
            if (intent.getExtras() != null) {
                RemoteMessage.Builder builder = new RemoteMessage.Builder("MessagingService");
                for (String key : intent.getExtras().keySet()) {
                    builder.addData(key, intent.getExtras().get(key).toString());
                }

                onMessageReceived(builder.build());

            } else {
//                super.handleIntent(intent);
            }
        } catch (Exception e) {
//            super.handleIntent(intent);
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        sessionManager = new SessionManager(FirebaseMessage.this);
        Log.d(TAG, "onMessageReceived triggered");

        Map<String, String> messageData = remoteMessage.getData();
        String type = messageData.get("type");
        String data = messageData.get("data");

        if (type == null || type.trim().isEmpty()) {
            Log.w(TAG, "Missing 'type' in Firebase message");

            // Handle notification-only message
            RemoteMessage.Notification notification = remoteMessage.getNotification();
            if (notification != null) {
                Intent intent = new Intent(this, SplashActivity.class);  // or any default activity
                if (sessionManager.isNotificationOn()) {
                    getFireBaseNotification(remoteMessage, notification.getBody(), intent);
                } else {
                    Log.d(TAG, "Notifications are disabled in session settings");
                }
            } else {
                Log.w(TAG, "Notification is also null, nothing to show");
            }

            return;
        }


        // Handle CALL type separately
        if ("CALL".equals(type)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                if (MainApplication.isAppOpen) {
                    Log.d(TAG, "App is open, skipping CALL notification");
                    return;
                }

                if (remoteMessage.getNotification() != null) {
                    Intent serviceIntent = new Intent(getApplicationContext(), HeadsUpNotificationService.class);
                    Bundle mBundle = new Bundle();
                    mBundle.putString(HeadsUpNotificationService.TITLE, remoteMessage.getNotification().getTitle());
                    mBundle.putString(HeadsUpNotificationService.DES, remoteMessage.getNotification().getBody());
                    mBundle.putString(HeadsUpNotificationService.TYPE, type);
                    mBundle.putString(HeadsUpNotificationService.CALL_FROM, messageData.get("callFrom"));
                    mBundle.putString(HeadsUpNotificationService.DATA, data);
                    serviceIntent.putExtras(mBundle);

                    ContextCompat.startForegroundService(getApplicationContext(), serviceIntent);
                    Log.d(TAG, "Started CALL notification service");
                } else {
                    Log.w(TAG, "Notification is null for CALL type");
                }
            }
            return;
        }

        // Handle other types
        Log.d(TAG, "Handling notification type: " + type);

        if (remoteMessage.getNotification() != null) {
            String notificationBody = remoteMessage.getNotification().getBody();
            Log.d(TAG, "Notification body: " + notificationBody);

            Intent intent = null;

            switch (type) {
                case "MESSAGE":
                    intent = new Intent(this, ChatActivity.class);
                    intent.putExtra(Const.CHATROOM, data);
                    break;
                case "USER":
                    intent = new Intent(this, GuestActivity.class);
                    intent.putExtra(Const.USERID, data);
                    break;
                case "POST":
                    intent = new Intent(this, FeedListActivity.class);
                    intent.putExtra(Const.DATA, data);
                    break;
                case "RELITE":
                    intent = new Intent(this, ReelsActivity.class);
                    intent.putExtra(Const.DATA, data);
                    break;
                case "LIVE":
                    try {
                        PkAudioLiveUserRoot.UsersItem usersItem = new Gson().fromJson(data, PkAudioLiveUserRoot.UsersItem.class);
                        if (usersItem.isAudio()) {
                            intent = new Intent(this, WatchAudioLiveActivity.class);
                        } else {
                            intent = new Intent(this, HostPKLiveActivity.class);
                        }
                        intent.putExtra(Const.DATA, data);
                        intent.putExtra(Const.isNotification, true);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to parse LIVE user data", e);
                        return;
                    }
                    break;
                case "HOSTREQUEST":
                    intent = new Intent(this, HostRequestActivity.class);
                    intent.putExtra(Const.DATA, data);
                    break;
                default:
                    intent = new Intent(this, SplashActivity.class);
                    break;
            }

            // Avoid showing notification if user is already chatting with the same user
            try {
                if ("MESSAGE".equals(type) && data != null) {
                    JSONObject dataObj = new JSONObject(data);
                    if (ChatActivity.isOPEN && ChatActivity.otherUserId.equals(dataObj.getString("userId"))) {
                        Log.d(TAG, "User is already in chat, skipping notification");
                        return;
                    }
                }
            } catch (JSONException e) {
                Log.e(TAG, "Failed to parse JSON from 'data'", e);
            }

            // Show notification if enabled in session
            if (sessionManager.isNotificationOn()) {
                getFireBaseNotification(remoteMessage, notificationBody, intent);
            }
        } else {
            Log.w(TAG, "Notification payload is null");
        }

        // Optional logging for data payloads
        if (!messageData.isEmpty()) {
            Log.d(TAG, "Message data payload: " + messageData);
        }
    }


    private void getFireBaseNotification(RemoteMessage ticker, String body, Intent intent) {

        String channelId = "01";

        Log.d("TAG", "onMessageReceived: " + body);

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        NotificationCompat.Builder notificationBuilder;

        Bitmap icon = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher);

        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);


        if (ticker.getNotification().getImageUrl() == null) {

            notificationBuilder = new NotificationCompat.Builder(this, channelId)
                    .setContentTitle(ticker.getNotification().getTitle())
                    .setContentText(body)
                    .setAutoCancel(true)
                    .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                    .setContentIntent(pendingIntent)
                    .setColor(getResources().getColor(R.color.pink))
                    .setLights(Color.MAGENTA, 1000, 300)
                    .setDefaults(Notification.DEFAULT_VIBRATE)
                    .setSmallIcon(R.drawable.a_notification_logo);


        } else {

            String imageUri = ticker.getNotification().getImageUrl().toString();
            Bitmap bitmap = getBitmapfromUrl(imageUri);

            notificationBuilder = new NotificationCompat.Builder(this, channelId)
                    .setContentTitle(ticker.getNotification().getTitle())
                    .setContentText(ticker.getNotification().getBody())
                    .setAutoCancel(true)
                    .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                    .setContentIntent(pendingIntent)
                    .setLargeIcon(icon)
                    .setStyle(new NotificationCompat.BigPictureStyle()
                            .bigPicture(bitmap))
                    .setColor(getResources().getColor(R.color.pink))
                    .setLights(Color.RED, 1000, 300)
                    .setDefaults(Notification.DEFAULT_VIBRATE)
                    .setSmallIcon(R.drawable.ic_msg_icon);


        }

        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            String name = "Channel_001";
            String description = "Channel Description";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel(channelId, name, importance);
            channel.setDescription(description);
            notificationManager.createNotificationChannel(channel);
        }

        notificationManager.notify(0, notificationBuilder.build());
    }


    public Bitmap getBitmapfromUrl(String imageUrl) {

        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            Log.d(TAG, "getBitmapfromUrl: " + imageUrl);
            return bitmap;

        } catch (Exception e) {
            Log.d(TAG, "getBitmapfromUrl: " + e);
            e.printStackTrace();
            return null;

        }
    }
}
