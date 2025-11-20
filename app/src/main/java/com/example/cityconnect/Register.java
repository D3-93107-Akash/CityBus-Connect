package com.example.cityconnect;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Register extends AppCompatActivity {

    DatabaseReference databaseReference= FirebaseDatabase.getInstance().getReferenceFromUrl("https://loginregister-64a32-default-rtdb.firebaseio.com/");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        final EditText fullname=findViewById(R.id.fullname);
        final EditText email=findViewById(R.id.email);
        final EditText phone=findViewById(R.id.phone);
        final EditText password=findViewById(R.id.password);
        final EditText conpassword=findViewById(R.id.conpassword);

        final Button registerbtn=findViewById(R.id.registerbtn);
        final TextView loginbtn=findViewById(R.id.loginnow);

      registerbtn.setOnClickListener(new View.OnClickListener() {
          @Override
          public void onClick(View view) {

              final String fullnametxt=fullname.getText().toString();
              final String emailtxt=email.getText().toString();
              final  String phonetext=phone.getText().toString();
              final String passwordtxt=password.getText().toString();
              final String confpasswordtxt=conpassword.getText().toString();

              if(fullnametxt.isEmpty()||emailtxt.isEmpty()||phonetext.isEmpty()||passwordtxt.isEmpty()){
                  Toast.makeText(Register.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
              }
              else if(!passwordtxt.equals(confpasswordtxt)){
                  Toast.makeText(Register.this, "Password are not matching", Toast.LENGTH_SHORT).show();
              }
              else{
                  databaseReference.child("users").addListenerForSingleValueEvent(new ValueEventListener() {
                      @Override
                      public void onDataChange(@NonNull DataSnapshot snapshot) {


                          if(snapshot.hasChild(phonetext)){
                              Toast.makeText(Register.this, "Phone is already registered!", Toast.LENGTH_SHORT).show();
                          }else{
                              databaseReference.child("users").child(phonetext).child("fullname").setValue(fullnametxt);
                              databaseReference.child("users").child(phonetext).child("email").setValue(emailtxt);
                              databaseReference.child("users").child(phonetext).child("password").setValue(passwordtxt);

                              Toast.makeText(Register.this, "User registered Successfully!", Toast.LENGTH_SHORT).show();
                              finish();

                          }
                      }

                      @Override
                      public void onCancelled(@NonNull DatabaseError error) {

                      }
                  });







              }

          }
      });




        loginbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });

    }
}