package com.example.cityconnect;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Announcement extends AppCompatActivity {

    private LinearLayout announcementsLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_announcement);
        ImageView back=findViewById(R.id.backArrow);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        announcementsLayout = findViewById(R.id.announcementsLayout);


        new FetchAnnouncementsTask(this).execute();
    }

    private static class FetchAnnouncementsTask extends AsyncTask<Void, Void, String> {

        private Context context;

        FetchAnnouncementsTask(Context context) {
            this.context = context;
        }

        @Override
        protected String doInBackground(Void... voids) {

            String apiUrl = "http://192.168.30.218/Project/fetch_announcements.php";
            StringBuilder result = new StringBuilder();

            try {
                URL url = new URL(apiUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                InputStreamReader inputStreamReader = new InputStreamReader(connection.getInputStream());
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    result.append(line);
                }

                bufferedReader.close();
                inputStreamReader.close();
                connection.disconnect();
            } catch (IOException e) {
                e.printStackTrace();
            }

            return result.toString();
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONArray jsonArray = new JSONArray(result);

                for (int i = jsonArray.length() - 1; i >= 0; i--) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);

                    String content = jsonObject.getString("content");
                    String timestamp = jsonObject.getString("created_at");


                    View cardView = LayoutInflater.from(context).inflate(R.layout.card_announcement, null);


                    TextView contentTextView = cardView.findViewById(R.id.contentTextView);
                    TextView timestampTextView = cardView.findViewById(R.id.timestampTextView);

                    contentTextView.setText(content);
                    timestampTextView.setText(timestamp);


                    ((LinearLayout) ((Announcement) context).findViewById(R.id.announcementsLayout)).addView(cardView);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }
}
