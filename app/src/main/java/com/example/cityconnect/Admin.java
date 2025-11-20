package com.example.cityconnect;

import android.content.Intent;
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

public class Admin extends AppCompatActivity {

    private EditText editTextAdminId;
    private EditText editTextPassword;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);
        ImageView back=findViewById(R.id.backArrow);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        editTextAdminId = findViewById(R.id.editTextAdminId);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String adminId = editTextAdminId.getText().toString().trim();
                String password = editTextPassword.getText().toString().trim();


                new LoginTask().execute(adminId, password);
            }
        });
    }

    private class LoginTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String adminId = params[0];
            String password = params[1];

            try {
                URL url = new URL("http://192.168.30.218/Project/login.php");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);


                String data = URLEncoder.encode("adminId", "UTF-8") + "=" + URLEncoder.encode(adminId, "UTF-8") +
                        "&" + URLEncoder.encode("password", "UTF-8") + "=" + URLEncoder.encode(password, "UTF-8");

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
                Intent intent=new Intent(Admin.this,AdminSection.class);
                startActivity(intent);
                Toast.makeText(Admin.this, "Login Successful", Toast.LENGTH_SHORT).show();

            } else if (result.equals("failure")) {

                Toast.makeText(Admin.this, "Login Failed", Toast.LENGTH_SHORT).show();
            } else {

                Toast.makeText(Admin.this, "Error", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
