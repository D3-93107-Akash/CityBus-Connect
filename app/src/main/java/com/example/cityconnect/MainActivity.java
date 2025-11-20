package com.example.cityconnect;

//import static androidx.core.location.LocationManagerCompat.Api28Impl.isLocationEnabled;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toolbar;

import com.google.android.material.navigation.NavigationView;

import java.util.Locale;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{
    NavigationView nav;
    DrawerLayout drawerLayout;
    androidx.appcompat.widget.Toolbar toolbar;
    androidx.cardview.widget.CardView routes;
    androidx.cardview.widget.CardView loc;
    androidx.cardview.widget.CardView help;
    androidx.cardview.widget.CardView suggestions;
    androidx.cardview.widget.CardView schedule;
    androidx.cardview.widget.CardView complaint;
    androidx.cardview.widget.CardView language1;
    androidx.cardview.widget.CardView tourism;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        loadLocale();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);




        drawerLayout=findViewById(R.id.drawer);
        nav=findViewById(R.id.nav);
        toolbar=findViewById(R.id.toolbar);

        setSupportActionBar(toolbar);

        nav.bringToFront();
        ActionBarDrawerToggle toggle=new ActionBarDrawerToggle(this,drawerLayout,toolbar,R.string.opendraw,R.string.clodedraw);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        nav.setNavigationItemSelectedListener(this);
        nav.setCheckedItem(R.id.home_menu);


        language1=findViewById((R.id.language));
        language1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {



                changelanguage();

            }
        });
        tourism=findViewById(R.id.tourism_list);
        tourism.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,Places_list.class);
                startActivity(intent);
            }
        });

        help=findViewById(R.id.help);
        help.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,Helpline.class);
                startActivity(intent);
            }
        });

//        For location
        loc = findViewById(R.id.loc);
        loc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    if (isLocationEnabled()) {
                        Intent intent = new Intent(MainActivity.this, Live_loc.class);
                        startActivity(intent);
                    } else {
                        showLocationDisabledMessage();
                    }
                }
            }

            private void showLocationDisabledMessage() {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Location Services Disabled")
                        .setMessage("Please enable location services to use this feature.")
                        .setPositiveButton("Enable", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Open settings to enable location services
                                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                                startActivity(intent);
                            }
                        })
                        .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                // Handle cancellation or show a message
                            }
                        })
                        .show();
            }

            private boolean isLocationEnabled() {
                LocationManager locationManager = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                }
                return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            }
        });





        suggestions=findViewById(R.id.suggest_card);
        suggestions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent  intent=new Intent(MainActivity.this,Suggestions.class);
                startActivity(intent);
            }
        });


        schedule=findViewById(R.id.schedule);
        schedule.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,Schedule.class);
                startActivity(intent);
            }
        });

        routes=findViewById(R.id.routes);
        routes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,listview.class);
                startActivity(intent);
            }
        });

        complaint=findViewById(R.id.complaint);
        complaint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(MainActivity.this,Complaint.class);
                startActivity(intent);
            }
        });




    }

    private void changelanguage() {
        final Dialog languageDialog = new Dialog(this);
        languageDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        languageDialog.setContentView(R.layout.custom_dialogue_box);
        RadioGroup radioGroup = languageDialog.findViewById(R.id.radioGroup);
        RadioButton radioEnglish = languageDialog.findViewById(R.id.radioEnglish);
        RadioButton radioMarathi = languageDialog.findViewById(R.id.radioMarathi);
        RadioButton radioHindi = languageDialog.findViewById(R.id.radioHindi);
        TextView dialogTitle = languageDialog.findViewById(R.id.dialogTitle);

        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == radioEnglish.getId()) {
                setLocale("");
                recreate();
            } else if (checkedId == radioMarathi.getId()) {
                setLocale("mr");
                recreate();
            } else if (checkedId == radioHindi.getId()) {
                setLocale("hi");
                recreate();
            }

            languageDialog.dismiss();
        });


        Animation animation = AnimationUtils.loadAnimation(this, R.anim.dialog_animation);
        languageDialog.getWindow().getDecorView().startAnimation(animation);


        languageDialog.show();

    }

    private void setLocale(String language) {
        Locale locale=new Locale(language);
        Locale.setDefault(locale);

        Configuration configuration=new Configuration();
        configuration.locale=locale;
        getBaseContext().getResources().updateConfiguration(configuration ,getBaseContext().getResources().getDisplayMetrics());

        SharedPreferences.Editor editor=getSharedPreferences("Settings",MODE_PRIVATE).edit();
        editor.putString("app_lang",language);
        editor.apply();
    }
    private void loadLocale(){
        SharedPreferences preferences=getSharedPreferences("Settings",MODE_PRIVATE);
        String language=preferences.getString("app_lang","");
        setLocale(language);
    }


    @Override
    public void onBackPressed() {
        if(drawerLayout.isDrawerOpen(GravityCompat.START)){
            drawerLayout.closeDrawer(GravityCompat.START);
        }
        else{
            new AlertDialog.Builder(this)
                    .setTitle("Exit")
                    .setMessage("Do you want to exit?")
                    .setPositiveButton(android.R.string.yes, (dialog, which) -> finish())
                    .setNegativeButton(android.R.string.no, (dialog, which) -> dialog.dismiss())
                    .show();

        }







    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        switch(item.getItemId()){
            case R.id.language:
                    changelanguage();
                    break;
            case R.id.home_menu:

                break;

            case R.id.terms_menu:
                Intent intent1=new Intent(MainActivity.this,TermsandCondition.class);
                startActivity(intent1);
                break;
            case R.id.about_menu:
                Intent intent2=new Intent(MainActivity.this,About.class);
                startActivity(intent2);
                break;
            case R.id.announce_menu:
                Intent intent3=new Intent(MainActivity.this,Announcement.class);
                startActivity(intent3);
                break;
            case R.id.emer_menu:
                Intent intent4=new Intent(MainActivity.this,Emergency.class);
                startActivity(intent4);
                break;
            case R.id.share_menu:
                    Intent intent5=new Intent();
                    intent5.setAction(Intent.ACTION_SEND);
                    intent5.putExtra(Intent.EXTRA_TEXT,"Welcome to CityConnect,its our pleasure to serve you.<<---Link--->");
                    intent5.setType("text/plain");
                    startActivity(Intent.createChooser(intent5,"Share via"));
                    break;
            case R.id.complaint_menu:
                   Intent intent=new Intent(MainActivity.this,Complaint.class);
                   startActivity(intent);
                   break;

            case R.id.driver:
                Intent intent6=new Intent(MainActivity.this,Driver_sec.class);
                startActivity(intent6);
                break;
            case R.id.admin:
                Intent intent7=new Intent(MainActivity.this,Admin.class);
                startActivity(intent7);



        }
        drawerLayout.closeDrawer(GravityCompat.START);

        return true;
    }
}