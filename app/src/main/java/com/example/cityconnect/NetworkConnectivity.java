package com.example.cityconnect;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import java.util.TimerTask;

public class NetworkConnectivity extends AppCompatActivity {
    Context context;
    Button button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_network_connectivity);

        if(!isConnected()){
            Toast.makeText(NetworkConnectivity.this,"No Internet Access",Toast.LENGTH_SHORT).show();
        }else{
            Intent intent=new Intent(NetworkConnectivity.this,MainActivity.class);
            startActivity(intent);
            finish();
        }
        button=(Button) findViewById(R.id.tryagain);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(isConnected()){
                    Intent intent=new Intent(NetworkConnectivity.this,MainActivity.class);
                    startActivity(intent);
                    finish();

                }else{
                    Toast.makeText(NetworkConnectivity.this,"No Internet Access",Toast.LENGTH_SHORT).show();
                }

            }
        });
    }

    private boolean isConnected(){
        ConnectivityManager connectivityManager=(ConnectivityManager) getApplicationContext().getSystemService(context.CONNECTIVITY_SERVICE);
        return connectivityManager.getActiveNetworkInfo()!=null && connectivityManager.getActiveNetworkInfo().isConnectedOrConnecting();
    }

}