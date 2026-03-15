package net.frygo.findmybuddy;

import java.util.ArrayList;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

public class NetworkChangeReceiver extends BroadcastReceiver {

    AlarmManager service;
    Intent i;
    PendingIntent pending;

    long Timestamp = AlarmManager.INTERVAL_FIFTEEN_MINUTES;

    public void onReceive(Context context, Intent intent) {
        Log.e("Tag", "Networkchangereceiver");
        if (Utils.isNetworkAvailable(context)) {
            SetAlarm(context);
            buildLocation(context);
        } else {
            CancelAlarm(context);
        }
    }

    public void SetAlarm(Context context) {
        service = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        i = new Intent(context, NetworkChangeReceiver.class);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        pending = PendingIntent.getBroadcast(context, 0, i, flags);

        Log.e("Tag", "Networkchangereceiver updating");
        service.setRepeating(AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + Timestamp, Timestamp, pending);
    }

    public void CancelAlarm(Context context) {
        service = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        i = new Intent(context, NetworkChangeReceiver.class);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        pending = PendingIntent.getBroadcast(context, 0, i, flags);
        service.cancel(pending);
    }

    private void buildLocation(Context context) {
        double latitude = 0.0;
        double longitude = 0.0;

        GPSTracker gps = new GPSTracker(context);
        if (gps.canGetLocation()) {
            latitude = gps.getLatitude();
            longitude = gps.getLongitude();
            gps.stopUsingGPS();
        }

        ArrayList<NameValuePair> nameValuePairs = new ArrayList<>();
        nameValuePairs.add(new NameValuePair("email_id_2",
                new SharedPreference(context).retrievedata("email")));
        nameValuePairs.add(new NameValuePair("latitude", String.valueOf(latitude)));
        nameValuePairs.add(new NameValuePair("longitude", String.valueOf(longitude)));
        Getdatawithoutpbar obj = new Getdatawithoutpbar(context, nameValuePairs);
        obj.execute(URL.url + "updatelatitudelongitude.php");
    }
}
