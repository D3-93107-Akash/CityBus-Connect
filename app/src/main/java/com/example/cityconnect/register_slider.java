package com.example.cityconnect;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class register_slider extends AppCompatActivity {

    EditText driverNameEditText, driverIdEditText, secretPinEditText, setPasswordEditText, confirmPasswordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register_slider);

        driverNameEditText = (EditText) findViewById(R.id.drivername);
        driverIdEditText = (EditText)findViewById(R.id.driverId);
        secretPinEditText =(EditText) findViewById(R.id.secretpin);
        setPasswordEditText =(EditText) findViewById(R.id.setpassword);
        confirmPasswordEditText =(EditText) findViewById(R.id.confirmpassword);

        Button registerButton = (Button) findViewById(R.id.register);

//        ImageView backArrow = findViewById(R.id.back_arrow);
//        backArrow.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                onBackPressed();
//            }
//        });

        registerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String driverName = driverNameEditText.getText().toString();
                String driverId = driverIdEditText.getText().toString();
                String secretPin = secretPinEditText.getText().toString();
                String password = setPasswordEditText.getText().toString();
                String confirmPassword = confirmPasswordEditText.getText().toString();


                if (password.equals(confirmPassword)) {

                    new RegisterDriverTask().execute(driverName, driverId, secretPin, password);
                } else {
                    showPasswordMismatchDialog();
                }
            }
        });
    }

    private class RegisterDriverTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "";
            try {

                String phpScriptUrl = "http://192.168.140.218/Project/insert_driver.php";

                URL url = new URL(phpScriptUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);


                String data = "drivername=" + params[0] + "&driverId=" + params[1] + "&secretpin=" + params[2] + "&setpassword=" + params[3];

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
            if (result.equals("Registration successful")) {
                showSuccessDialog();
                clearEditTextFields();
            } else {
                showFailureDialog();
            }
        }
    }

    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.custom_success_box, null);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showFailureDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.custom_server_down, null);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void showPasswordMismatchDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Passwords do not match.")
                .setPositiveButton("OK", null)
                .create()
                .show();
    }

    private void clearEditTextFields() {
        driverNameEditText.getText().clear();
        driverIdEditText.getText().clear();
        secretPinEditText.getText().clear();
        setPasswordEditText.getText().clear();
        confirmPasswordEditText.getText().clear();
    }
}
