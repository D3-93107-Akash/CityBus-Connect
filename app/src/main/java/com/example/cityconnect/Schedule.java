package com.example.cityconnect;

import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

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
import java.util.ArrayList;

public class Schedule extends AppCompatActivity {
    private CardView downloadCardView;
    private Spinner routeSpinner;
    private long downloadId;
    private Button getScheduleButton;
    private TableLayout timeTable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        ImageView back4 = findViewById(R.id.back4);
        back4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        downloadCardView = findViewById(R.id.downloadCardView);
        downloadCardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                downloadSchedule();
            }
        });

        routeSpinner = findViewById(R.id.routeSpinner);
        new FetchRoutesTask().execute();

        getScheduleButton = findViewById(R.id.getScheduleButton);
        timeTable = findViewById(R.id.timeTable);

        getScheduleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String selectedRoute = getSelectedRoute();
                if (selectedRoute != null) {
                    timeTable.removeAllViews();
                    new FetchScheduleTask().execute(selectedRoute);
                } else {
                    Toast.makeText(Schedule.this, "Please select a route", Toast.LENGTH_SHORT).show();
                }
            }
        });

        registerReceiver(onDownloadComplete, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE));
    }

    private void downloadSchedule() {
        String pdfUrl = "https://www.aurangabadmahapalika.org/assets/300/2022/12/mediafiles/SMART_CITY_BUS_TIMETABLE_-_15_Aug_2022_(1).pdf";
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(pdfUrl));

        request.setTitle("Downloading Schedule");
        request.setDescription("Please wait...");
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "timetable.pdf");

        DownloadManager downloadManager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);

        if (downloadManager != null) {
            downloadId = downloadManager.enqueue(request);
            Toast.makeText(this, "Download started", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Unable to start download", Toast.LENGTH_SHORT).show();
        }
    }

    private String getSelectedRoute() {
        Object selectedRouteObject = routeSpinner.getSelectedItem();
        if (selectedRouteObject != null) {
            return selectedRouteObject.toString().split(" - ")[1];
        }
        return null;
    }

    private class FetchRoutesTask extends AsyncTask<Void, Void, ArrayList<Route>> {
        @Override
        protected ArrayList<Route> doInBackground(Void... voids) {
            try {
                URL url = new URL("http://192.168.140.218/Project/get_routes.php");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                StringBuilder response = new StringBuilder();
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                return parseRoutes(response.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(ArrayList<Route> routes) {
            if (routes != null) {
                ArrayAdapter<Route> adapter = new ArrayAdapter<>(Schedule.this, android.R.layout.simple_spinner_item, routes);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                routeSpinner.setAdapter(adapter);
            } else {
                Toast.makeText(Schedule.this, "Unable to fetch routes", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private ArrayList<Route> parseRoutes(String json) {
        ArrayList<Route> routes = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String routeNumber = jsonObject.getString("routenumber");
                String routeName = jsonObject.getString("routename");
                routes.add(new Route(routeNumber, routeName));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return routes;
    }

    private class FetchScheduleTask extends AsyncTask<String, Void, ArrayList<ScheduleInfo>> {
        @Override
        protected ArrayList<ScheduleInfo> doInBackground(String... params) {
            String routeName = params[0];
            try {
                URL url = new URL("http://192.168.140.218/Project/get_schedule.php?selectedRoute=" + routeName);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                StringBuilder response = new StringBuilder();
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                return parseSchedules(response.toString());
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(ArrayList<ScheduleInfo> schedules) {
            if (schedules != null && !schedules.isEmpty()) {
                // Clear existing rows
                timeTable.removeAllViews();

                // Create a new row for each schedule entry
                for (ScheduleInfo scheduleInfo : schedules) {
                    addScheduleTableRow(scheduleInfo);
                }
            } else {
                Toast.makeText(Schedule.this, "Unable to fetch schedule", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private ArrayList<ScheduleInfo> parseSchedules(String json) {
        ArrayList<ScheduleInfo> schedules = new ArrayList<>();
        try {
            JSONObject jsonObject = new JSONObject(json);
            JSONArray scheduleArray = jsonObject.getJSONArray("schedule");

            for (int i = 0; i < scheduleArray.length(); i++) {
                JSONObject scheduleObject = scheduleArray.getJSONObject(i);
                String departureTime = scheduleObject.getString("departure_time");
                String arrivalTime = scheduleObject.getString("arrival_time");

                schedules.add(new ScheduleInfo(departureTime, arrivalTime));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return schedules;
    }

    private void addScheduleTableRow(ScheduleInfo scheduleInfo) {

        TableRow tableRow = (TableRow) LayoutInflater.from(this).inflate(R.layout.schedule_table_row, null);


        TextView departureTimeTextView = tableRow.findViewById(R.id.departureTimeTextView);
        TextView arrivalTimeTextView = tableRow.findViewById(R.id.arrivalTimeTextView);


        departureTimeTextView.setText(scheduleInfo.getDepartureTime());
        arrivalTimeTextView.setText(scheduleInfo.getArrivalTime());


        timeTable.addView(tableRow);
    }

    private final BroadcastReceiver onDownloadComplete = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            if (id == downloadId) {
                Toast.makeText(Schedule.this, "Download completed", Toast.LENGTH_SHORT).show();
            }
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(onDownloadComplete);
    }

    private static class Route {
        private final String routeNumber;
        private final String routeName;

        public Route(String routeNumber, String routeName) {
            this.routeNumber = routeNumber;
            this.routeName = routeName;
        }

        @Override
        public String toString() {
            return routeNumber + " - " + routeName;
        }
    }

    private static class ScheduleInfo {
        private final String departureTime;
        private final String arrivalTime;

        public ScheduleInfo(String departureTime, String arrivalTime) {
            this.departureTime = departureTime;
            this.arrivalTime = arrivalTime;
        }

        public String getDepartureTime() {
            return departureTime;
        }

        public String getArrivalTime() {
            return arrivalTime;
        }
    }
}
