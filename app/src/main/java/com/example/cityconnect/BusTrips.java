package com.example.cityconnect;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;


public class BusTrips extends AppCompatActivity {

    ListView busTripsListView;
    CustomBusTripsAdapter busTripsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bus_trips);

        ImageView b1=findViewById(R.id.backButton);
        b1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        busTripsListView = findViewById(R.id.busTripsListView);

        // Get the selected route name from the intent
        String selectedRouteName = getIntent().getStringExtra("selectedRouteName");

        // Fetch bus trips based on the selected route name
        new FetchBusTripsTask().execute(selectedRouteName);
    }

    private class FetchBusTripsTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);

            try {
                JSONObject jsonObject = new JSONObject(s);
                JSONArray busTrips = jsonObject.getJSONArray("busTrips");

                ArrayList<BusTripModel> busTripsList = new ArrayList<>();

                for (int i = 0; i < busTrips.length(); i++) {
                    JSONObject busTrip = busTrips.getJSONObject(i);
                    String busNumber = busTrip.getString("busNumber");
                    String tripTime = busTrip.getString("tripTime");
                    String tripStatus = busTrip.getString("tripStatus");

                    BusTripModel busTripModel = new BusTripModel(busNumber, tripTime, tripStatus);
                    busTripsList.add(busTripModel);
                }

                busTripsAdapter = new CustomBusTripsAdapter(BusTrips.this, busTripsList);
                busTripsListView.setAdapter(busTripsAdapter);

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(BusTrips.this, "Error fetching bus trips", Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        protected String doInBackground(String... strings) {
            try {
                String selectedRouteName = strings[0];

                // Construct the URL for fetching bus trips based on the selected route name
                String busTripsUrl = "http://192.168.140.218/Project/fetch_trips.php?routeName=" + selectedRouteName;

                URL url = new URL(busTripsUrl);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                // ... (Your existing code for setting request properties remains unchanged)

                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                return convert_byte_to_string(bufferedReader);
            } catch (MalformedURLException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }

        private String convert_byte_to_string(BufferedReader bufferedReader) {
            StringBuilder s = new StringBuilder();
            try {
                int i = bufferedReader.read();

                while (i != -1) {
                    s.append((char) i);
                    i = bufferedReader.read();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            return s.toString();
        }
    }

    private static class CustomBusTripsAdapter extends ArrayAdapter<BusTripModel> {

        Context context;
        ArrayList<BusTripModel> busTripsList;

        CustomBusTripsAdapter(Context c, ArrayList<BusTripModel> busTripsList) {
            super(c, R.layout.list_item_layout, busTripsList);
            this.context = c;
            this.busTripsList = busTripsList;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

            LayoutInflater layoutInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View view = layoutInflater.inflate(R.layout.list_item_layout, parent, false);

            TextView busNumberTextView = view.findViewById(R.id.busNumberTextView);
            TextView tripTimeTextView = view.findViewById(R.id.tripTimeTextView);
            TextView tripStatusTextView = view.findViewById(R.id.tripStatusTextView);

            BusTripModel busTrip = busTripsList.get(position);

            busNumberTextView.setText("Bus Number: " + busTrip.getBusNumber());
            tripTimeTextView.setText("Trip Time: " + busTrip.getTripTime());
            tripStatusTextView.setText("Trip Status: " + busTrip.getTripStatus());

            return view;
        }
    }

    private static class BusTripModel {
        private String busNumber;
        private String tripTime;
        private String tripStatus;

        public BusTripModel(String busNumber, String tripTime, String tripStatus) {
            this.busNumber = busNumber;
            this.tripTime = tripTime;
            this.tripStatus = tripStatus;
        }

        public String getBusNumber() {
            return busNumber;
        }

        public String getTripTime() {
            return tripTime;
        }

        public String getTripStatus() {
            return tripStatus;
        }
    }
}
