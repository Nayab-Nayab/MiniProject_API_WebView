package com.example.miniproject;

import android.content.Context;
import android.os.AsyncTask;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class FetchPostsTask extends AsyncTask<Void, Void, Boolean> {

    private Context context;
    private DBHelper dbHelper;

    public FetchPostsTask(Context context) {
        this.context = context;
        dbHelper = new DBHelper(context);
    }

    @Override
    protected Boolean doInBackground(Void... voids) {
        try {
            URL url = new URL(APIService.BASE_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.connect();

            int responseCode = conn.getResponseCode();
            if (responseCode != HttpURLConnection.HTTP_OK) return false;

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            JSONArray jsonArray = new JSONArray(sb.toString());

            // Clear old data
            dbHelper.deleteAllPosts();

            // Insert into SQLite
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                int id = obj.getInt("id");
                int userId = obj.getInt("userId");
                String title = obj.getString("title");
                String body = obj.getString("body");

                dbHelper.insertPost(new Post(id, userId, title, body));
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void onPostExecute(Boolean success) {
        if (success) {
            Toast.makeText(context, "Posts fetched & saved!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Failed to fetch posts", Toast.LENGTH_SHORT).show();
        }
    }
}