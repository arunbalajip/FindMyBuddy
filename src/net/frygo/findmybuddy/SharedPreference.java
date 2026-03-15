package net.frygo.findmybuddy;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPreference {
    public static SharedPreferences setting;
    public static final String PRES_NAME = "Findmybuddy";
    Context c;

    public SharedPreference(Context context) {
        setting = context.getSharedPreferences(PRES_NAME, 0);
        c = context;
    }

    public void storedata(String name, String email) {
        SharedPreferences.Editor editor = setting.edit();
        editor.putString("name", name);
        editor.putString("email", email);
        editor.apply();
        // Register FCM token with server now that we have the email
        GCMregistration.getId(c);
    }

    public String retrievedata(String key) {
        return setting.getString(key, "default");
    }
}
