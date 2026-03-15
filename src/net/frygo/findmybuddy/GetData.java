package net.frygo.findmybuddy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;


public class GetData extends AsyncTask<String, Void, String> {
    Context context;
    String key;
    final List<NameValuePair> nameValuePairs;
    String name;

    GetData(Context arg, String k, final List<NameValuePair> n) {
        context = arg;
        key = k;
        nameValuePairs = n;
    }

    GetData(Context arg, String k, final List<NameValuePair> n, String username) {
        context = arg;
        key = k;
        nameValuePairs = n;
        name = username;
    }

    ProgressDialog pDialog;
    String data = null;

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        pDialog = new ProgressDialog(context);
        pDialog.setMessage("Loading...");
        pDialog.setCancelable(true);
        pDialog.show();
    }

    @Override
    protected String doInBackground(String... arg0) {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        try {
            java.net.URL url = new java.net.URL(arg0[0]);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            // Build POST body
            StringBuilder postBody = new StringBuilder();
            for (NameValuePair pair : nameValuePairs) {
                if (postBody.length() > 0) postBody.append('&');
                postBody.append(URLEncoder.encode(pair.getName(), "UTF-8"));
                postBody.append('=');
                postBody.append(URLEncoder.encode(pair.getValue() != null ? pair.getValue() : "", "UTF-8"));
            }

            byte[] postData = postBody.toString().getBytes("UTF-8");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            connection.setRequestProperty("Content-Length", String.valueOf(postData.length));

            OutputStream os = connection.getOutputStream();
            os.write(postData);
            os.flush();

            int statusCode = connection.getResponseCode();
            if (statusCode != HttpURLConnection.HTTP_OK) {
                return "Internet connection failed";
            }

            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder buffer = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
            data = buffer.toString();

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) {}
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
        return data;
    }

    protected void onCancelled() {
        ShowToast.showToast("failed to connect", context);
        if (null != pDialog && pDialog.isShowing()) {
            pDialog.dismiss();
        }
    }

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
        Log.v("ARUN", "1");
        JSONObject json;
        if (result != null) {
            try {
                Log.v("ARUN", "2");
                json = new JSONObject(result);
                Log.v("ARUN", "3");
                if (!key.equalsIgnoreCase(customlistview.ARRAY_NAME)) {
                    Log.v("ARUN", "4");
                    data = json.getString(key);
                    Log.v("ARUN", "5");
                    if (data.equalsIgnoreCase("Passcode matched")) {
                        Log.v("ARUN", data);
                        Log.v("ARUN", "--" + json.getString("user_name"));
                        Log.v("ARUN", json.getString("user_email"));
                        String uname = json.getString("user_name");
                        String email = json.getString("user_email");
                        new SharedPreference(context).storedata(uname, email);

                        Intent i = context.getPackageManager()
                                .getLaunchIntentForPackage(context.getPackageName());
                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        ((Activity) context).finish();
                        context.startActivity(i);

                    } else if (key.equalsIgnoreCase("add_contact")) {
                        ShowToast.showToast(name + " " + data, context);

                    } else if (key.equalsIgnoreCase("success") && data.equalsIgnoreCase("location found")) {
                        Double d1 = json.getDouble("latitude");
                        Double d2 = json.getDouble("Longitude");
                        Intent i = new Intent(context, locationview.class);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT);
                        i.putExtra("latitude", d1);
                        i.putExtra("longitude", d2);
                        context.startActivity(i);

                    } else if (key.equalsIgnoreCase("add_friend")) {
                        Intent i = context.getPackageManager()
                                .getLaunchIntentForPackage(context.getPackageName());
                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        ((Activity) context).finish();
                        context.startActivity(i);
                    } else {
                        ShowToast.showToast(data, context);
                    }
                } else {
                    JSONArray jsonArray = json.getJSONArray(customlistview.ARRAY_NAME);
                    if (jsonArray.length() != 0) {
                        for (int i = 0; i < jsonArray.length(); i++) {
                            user_listview_handler du = new user_listview_handler(context);
                            JSONObject objJson = jsonArray.getJSONObject(i);
                            String uname = objJson.getString(customlistview.NAME);
                            String email = objJson.getString(customlistview.EMAIL);
                            String imgurl = objJson.getString(customlistview.PHOTOURL);
                            du.addContact(new userinfo(uname, email, String.valueOf(i), imgurl));
                        }
                        Intent i = new Intent(context, customlistview.class);
                        context.startActivity(i);

                    } else {
                        Log.e("ARUN", "10");
                        ArrayList<String> appointment = new ArrayList<>();
                        appointment.add("No Friends found");
                        ArrayAdapter<String> aa = new ArrayAdapter<>(context,
                                android.R.layout.simple_list_item_1, appointment);
                        customlistview.listView.setAdapter(aa);
                    }
                    Log.e("ARUN", "11");
                }

            } catch (JSONException e) {
                Log.v("ARUN", "Exception");
                e.printStackTrace();
            }

            if (null != pDialog && pDialog.isShowing()) {
                pDialog.dismiss();
            }
        }
    }
}
