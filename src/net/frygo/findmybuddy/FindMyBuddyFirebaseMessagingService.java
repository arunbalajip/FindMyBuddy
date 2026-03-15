package net.frygo.findmybuddy;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

public class FindMyBuddyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "FCMService";

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "New FCM token: " + token);
        // Store token and register with server if user is logged in
        String email = new SharedPreference(this).retrievedata("email");
        if (!email.equalsIgnoreCase("default")) {
            ArrayList<NameValuePair> params = new ArrayList<>();
            params.add(new NameValuePair("reg_Id", token));
            params.add(new NameValuePair("email_Id", email));
            Getdatawithoutpbar obj = new Getdatawithoutpbar(this, params);
            obj.execute(URL.url + "gcm_register.php");
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "Message received from: " + remoteMessage.getFrom());

        Map<String, String> data = remoteMessage.getData();

        String contactNotification = data.get("ContactNotification");
        if (contactNotification != null) {
            generateNotification(this, contactNotification);
            return;
        }

        String location = data.get("Location");
        if (location != null) {
            double latitude = 0.0;
            double longitude = 0.0;
            GPSTracker gps = new GPSTracker(this);
            if (gps.canGetLocation()) {
                latitude = gps.getLatitude();
                longitude = gps.getLongitude();
                gps.stopUsingGPS();
            }
            ArrayList<NameValuePair> params = new ArrayList<>();
            params.add(new NameValuePair("email_id_2",
                    new SharedPreference(this).retrievedata("email")));
            params.add(new NameValuePair("latitude", String.valueOf(latitude)));
            params.add(new NameValuePair("longitude", String.valueOf(longitude)));
            Getdatawithoutpbar obj = new Getdatawithoutpbar(this, params);
            obj.execute(URL.url + "updatelatitudelongitude.php");
            return;
        }

        String accepted = data.get("Contactrequestaccepted");
        if (accepted != null) {
            generateAcceptFriendNotification(this, accepted, "accept");
            return;
        }

        String rejected = data.get("Contactrequestrejected");
        if (rejected != null) {
            generateAcceptFriendNotification(this, rejected, "reject");
        }
    }

    private static void generateNotification(Context context, String message) {
        int notifId = new Random().nextInt();
        String title = context.getString(R.string.app_name);
        String displayMessage = message + " would like to add you as friend";

        Intent notificationIntent = new Intent(context, customlistview.class);
        notificationIntent.putExtra("alert", message);
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, notificationIntent, flags);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, FindMyBuddyApp.NOTIFICATION_CHANNEL_ID)
                        .setSmallIcon(R.drawable.logo)
                        .setContentTitle(title)
                        .setContentText(displayMessage)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(notifId, builder.build());
    }

    private static void generateAcceptFriendNotification(
            Context context, String message, String status) {
        int notifId = new Random().nextInt();
        String title = context.getString(R.string.app_name);
        String displayMessage = status.equalsIgnoreCase("accept")
                ? message + " added you as buddy"
                : message + " rejected you as buddy";

        Intent notificationIntent = new Intent(context, customlistview.class);
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, notificationIntent, flags);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, FindMyBuddyApp.NOTIFICATION_CHANNEL_ID)
                        .setSmallIcon(R.drawable.logo)
                        .setContentTitle(title)
                        .setContentText(displayMessage)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(notifId, builder.build());
    }
}
