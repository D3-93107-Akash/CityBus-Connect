package com.example.cityconnect;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.os.AsyncTask;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class Suggestions extends AppCompatActivity {

    EditText edit1, edit2, edit3, edit4;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suggestions);

        edit1 = (EditText) findViewById(R.id.fname);
        edit2 = (EditText) findViewById(R.id.phoneno);
        edit3 = (EditText) findViewById(R.id.suggestiontxt);
        edit4 = (EditText) findViewById(R.id.mail);

        Button btn = (Button) findViewById(R.id.sub);

        ImageView back2 = findViewById(R.id.back2);
        back2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String fullname = edit1.getText().toString();
                String mobilenumber = edit2.getText().toString();
                String email = edit4.getText().toString();
                String suggestion = edit3.getText().toString();


                new InsertData().execute(fullname, mobilenumber, email, suggestion);
            }
        });
    }

    private class InsertData extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String result = "";
            try {

                String phpScriptUrl = "http://192.168.140.218/Project/insert_suggestions.php";

                URL url = new URL(phpScriptUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);


                String data = "fullname=" + params[0] + "&mobilenumber=" + params[1] + "&email=" + params[2] + "&suggestion=" + params[3];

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

            if (result.equals("Data inserted successfully.")) {
                showSuccessDialog();
                clearEditTextFields();
            } else {
                showfailureDialog();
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
    private void showfailureDialog(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.custom_server_down, null);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

    }
    private void clearEditTextFields() {
        edit1.getText().clear();
        edit2.getText().clear();
        edit3.getText().clear();
        edit4.getText().clear();
    }







}

