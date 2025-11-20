package com.example.cityconnect;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class AdminSection extends AppCompatActivity {

    private EditText editTextAnnouncement;
    private Button buttonSendAnnouncement;
    private ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_section);

        ImageView back=findViewById(R.id.back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        editTextAnnouncement = findViewById(R.id.editTextAnnouncement);
        buttonSendAnnouncement = findViewById(R.id.buttonSendAnnouncement);
        backButton = findViewById(R.id.back);

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        buttonSendAnnouncement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String announcementContent = editTextAnnouncement.getText().toString().trim();


                new SendAnnouncementTask().execute(announcementContent);
            }
        });
    }

    private class SendAnnouncementTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String announcementContent = params[0];

            try {
                URL url = new URL("http://192.168.140.218/Project/store_announcement.php");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);


                String data = URLEncoder.encode("announcementContent", "UTF-8") + "=" + URLEncoder.encode(announcementContent, "UTF-8");

                OutputStream os = connection.getOutputStream();
                os.write(data.getBytes());
                os.flush();
                os.close();


                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String response = reader.readLine();
                reader.close();

                return response;
            } catch (IOException e) {
                return "error";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.equals("success")) {

                Toast.makeText(AdminSection.this, "Announcement Sent Successfully", Toast.LENGTH_SHORT).show();

                editTextAnnouncement.setText("");
            } else {

                Toast.makeText(AdminSection.this, "Error Sending Announcement", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
