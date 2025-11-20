package com.example.cityconnect;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class login_slider extends AppCompatActivity {

    EditText driverIdEditText, passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_slider);

        driverIdEditText = findViewById(R.id.drivername);
        passwordEditText = findViewById(R.id.setpassword);

        Button loginButton = findViewById(R.id.Login);
        TextView forgetPasswordTextView = findViewById(R.id.forget_password);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String driverId = driverIdEditText.getText().toString();
                String password = passwordEditText.getText().toString();


                new DriverLoginTask().execute(driverId, password);
            }
        });

        forgetPasswordTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
    }

    private class DriverLoginTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "";
            try {

                String phpScriptUrl = "http://192.168.140.218/Project/driver_login.php";

                URL url = new URL(phpScriptUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);


                String data = "driverId=" + params[0] + "&password=" + params[1];

                OutputStream os = connection.getOutputStream();
                OutputStreamWriter writer = new OutputStreamWriter(os);
                writer.write(data);
                writer.flush();


                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result += line;
                    }
                }

                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                result = "Error: " + e.getMessage();
            }
            return result;
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.equals("Login successful")) {
                Intent intent = new Intent(login_slider.this, Driver_dashboard.class);
                String driverId = driverIdEditText.getText().toString();
                intent.putExtra("driverId", driverId);
                startActivity(intent);
                finish();
                Toast.makeText(login_slider.this, "Login Successful", Toast.LENGTH_SHORT).show();

            } else {
                Toast.makeText(login_slider.this, "Login Un-Successfull", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
