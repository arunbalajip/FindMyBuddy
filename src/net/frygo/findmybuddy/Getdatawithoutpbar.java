package net.frygo.findmybuddy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.util.List;

import android.content.Context;
import android.os.AsyncTask;


public class Getdatawithoutpbar extends AsyncTask<String, Void, String> {
    Context context;
    String triggerpoint = null;
    final List<NameValuePair> nameValuePairs;

    public Getdatawithoutpbar(Context arg, final List<NameValuePair> n) {
        context = arg;
        nameValuePairs = n;
    }

    public Getdatawithoutpbar(Context arg, final List<NameValuePair> n, String trigger) {
        context = arg;
        nameValuePairs = n;
        triggerpoint = trigger;
    }

    String data = null;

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

    @Override
    protected void onPostExecute(String result) {
        super.onPostExecute(result);
    }
}
