package net.frygo.findmybuddy;

import android.content.Context;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessaging;

import java.util.ArrayList;

/**
 * Handles FCM (Firebase Cloud Messaging) token registration.
 * Replaces the legacy GCM registration.
 */
public class GCMregistration {

    private static final String TAG = "GCMregistration";

    /**
     * Requests the FCM token and registers it with the server.
     * Token retrieval is asynchronous; registration happens in the callback.
     */
    public static void getId(Context context) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.w(TAG, "Fetching FCM token failed", task.getException());
                        return;
                    }
                    String token = task.getResult();
                    Log.d(TAG, "FCM token: " + token);
                    sendTokenToServer(context, token);
                });
    }

    private static void sendTokenToServer(Context context, String token) {
        String email = new SharedPreference(context).retrievedata("email");
        if (email.equalsIgnoreCase("default")) {
            return;
        }
        ArrayList<NameValuePair> params = new ArrayList<>();
        params.add(new NameValuePair("reg_Id", token));
        params.add(new NameValuePair("email_Id", email));
        Getdatawithoutpbar obj = new Getdatawithoutpbar(context, params);
        obj.execute(URL.url + "gcm_register.php");
    }
}
