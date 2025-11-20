package com.example.cityconnect;

import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class Driver_dashboard extends AppCompatActivity {

    TextView driverNameTextView, driverIdTextView;
    Spinner selectRouteSpinner, selectTimeSpinner, tripStatusSpinner;
    EditText busNumberEditText;
    Button confirmTripButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);

        ImageView backImageView = findViewById(R.id.backImageView);
        backImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        driverNameTextView = findViewById(R.id.driverNameTextView);
        driverIdTextView = findViewById(R.id.driverIdTextView);
        selectRouteSpinner = findViewById(R.id.selectRouteSpinner);
        selectTimeSpinner = findViewById(R.id.selectTimeSpinner);
        tripStatusSpinner = findViewById(R.id.tripStatusSpinner);
        busNumberEditText = findViewById(R.id.busNumberEditText);
        confirmTripButton = findViewById(R.id.confirmTripButton);

        String driverId = getIntent().getStringExtra("driverId");

        new FetchDriverDataTask().execute(driverId);
        new FetchRoutesTask().execute();

        confirmTripButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Retrieve data from UI components
                Route selectedRoute = (Route) selectRouteSpinner.getSelectedItem();
                String busNumber = busNumberEditText.getText().toString();
                String tripTime = selectTimeSpinner.getSelectedItem().toString();
                String tripStatus = tripStatusSpinner.getSelectedItem().toString();
                String currentTime = getCurrentTime();

                // Execute AsyncTask to send data to the server
                new SaveTripTask().execute(driverId, selectedRoute.getRouteNumber(),
                        selectedRoute.getRouteName(), busNumber, tripTime, tripStatus, currentTime);
            }
        });
    }

    private class SaveTripTask extends AsyncTask<String, Void, Boolean> {

        @Override
        protected Boolean doInBackground(String... params) {
            String driverId = params[0];
            String routeNumber = params[1];
            String routeName = params[2];
            String busNumber = params[3];
            String tripTime = params[4];
            String tripStatus = params[5];
            String currentTime = params[6];

            String phpScriptUrl = "http://192.168.140.218/Project/save_trip.php";
            String urlParameters = "driverId=" + driverId + "&routeNumber=" + routeNumber +
                    "&routeName=" + routeName + "&busNumber=" + busNumber +
                    "&tripTime=" + tripTime + "&tripStatus=" + tripStatus + "&currentTime=" + currentTime;

            try {
                URL url = new URL(phpScriptUrl + "?" + urlParameters);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                int responseCode = connection.getResponseCode();
                return responseCode == HttpURLConnection.HTTP_OK;

            } catch (IOException e) {
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean result) {
            // Handle the result, e.g., show a Toast message
            if (result) {
                // Data saved successfully
                Toast.makeText(Driver_dashboard.this, "Trip confirmed successfully", Toast.LENGTH_SHORT).show();
            } else {
                // Data not saved
                Toast.makeText(Driver_dashboard.this, "Error confirming trip", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class FetchDriverDataTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            String driverId = params[0];
            String phpScriptUrl = "http://192.168.140.218/Project/get_driver_data.php";
            String urlParameters = "driverId=" + driverId;

            try {
                URL url = new URL(phpScriptUrl + "?" + urlParameters);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                return response.toString();
            } catch (IOException e) {
                e.printStackTrace();
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try {
                JSONObject jsonObject = new JSONObject(result);


                if (jsonObject.has("error")) {
                    String error = jsonObject.getString("error");
                    Toast.makeText(Driver_dashboard.this, "Error: " + error, Toast.LENGTH_SHORT).show();
                } else {

                    String driverName = jsonObject.getString("driver_name");
                    String driverId = jsonObject.getString("driver_id");

                    driverNameTextView.setText("Driver Name: " + driverName);
                    driverIdTextView.setText("Driver ID: " + driverId);
                }
            } catch (JSONException e) {
                e.printStackTrace();

                Toast.makeText(Driver_dashboard.this, "Error parsing JSON", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private class FetchRoutesTask extends AsyncTask<Void, Void, ArrayList<Route>> {

        @Override
        protected ArrayList<Route> doInBackground(Void... voids) {
            String phpScriptUrl = "http://192.168.140.218/Project/get_routes.php";

            try {
                URL url = new URL(phpScriptUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                // Parse JSON response
                JSONArray jsonArray = new JSONArray(response.toString());
                ArrayList<Route> routes = new ArrayList<>();
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject routeObject = jsonArray.getJSONObject(i);
                    String routeNumber = routeObject.getString("routenumber");
                    String routeName = routeObject.getString("routename");
                    routes.add(new Route(routeNumber, routeName));
                }

                return routes;
            } catch (IOException | JSONException e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(ArrayList<Route> routes) {
            if (routes != null) {

                ArrayAdapter<Route> adapter = new ArrayAdapter<>(Driver_dashboard.this,
                        android.R.layout.simple_spinner_item, routes);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                selectRouteSpinner.setAdapter(adapter);
            } else {
                Toast.makeText(Driver_dashboard.this, "Error fetching routes", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String getCurrentTime() {
        // Helper method to get current time in a suitable format
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    private class Route {
        private String routeNumber;
        private String routeName;

        public Route(String routeNumber, String routeName) {
            this.routeNumber = routeNumber;
            this.routeName = routeName;
        }

        @Override
        public String toString() {
            return routeNumber + " - " + routeName;
        }

        public String getRouteNumber() {
            return routeNumber;
        }

        public String getRouteName() {
            return routeName;
        }
    }
}
