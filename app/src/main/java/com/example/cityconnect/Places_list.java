package com.example.cityconnect;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cityconnect.TouristPlace;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;

public class Places_list extends AppCompatActivity {

    private ArrayList<TouristPlace> touristPlaces;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_places_list);

        ImageView imageView;
        imageView=findViewById(R.id.headerImage);
        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               onBackPressed();
            }
        });

        touristPlaces = new ArrayList<>();
        loadTouristPlaces();

        ListView listView = findViewById(R.id.listView1);
        TouristPlaceAdapter adapter = new TouristPlaceAdapter();
        listView.setAdapter(adapter);
    }

    private void loadTouristPlaces() {
        try {
            InputStream is = getAssets().open("tourist_places.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, "UTF-8");

            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String name = jsonObject.getString("name");
                String photo = jsonObject.getString("photo");
                String information = jsonObject.getString("information");

                double latitude = jsonObject.getDouble("latitude");
                double longitude = jsonObject.getDouble("longitude");

                touristPlaces.add(new TouristPlace(name, photo, information, latitude, longitude));
            }

        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
    }

    private class TouristPlaceAdapter extends ArrayAdapter<TouristPlace> {

        TouristPlaceAdapter() {
            super(Places_list.this, R.layout.cardview_item, touristPlaces);
        }

        @NonNull
        @Override
        public View getView(int position, View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.cardview_item, parent, false);
            }

            TouristPlace currentPlace = getItem(position);

            if (currentPlace != null) {
                ImageView imageView = convertView.findViewById(R.id.imageView);
                TextView nameTextView = convertView.findViewById(R.id.placeName);
                TextView infoTextView = convertView.findViewById(R.id.placeInfo);
                Button directionButton = convertView.findViewById(R.id.directionButton);

                // Set the image, name, and information
                Picasso.get().load(currentPlace.getPhoto()).into(imageView);
                nameTextView.setText(currentPlace.getName());
                infoTextView.setText(currentPlace.getInformation());

                directionButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent=new Intent(Places_list.this,Route_map.class);
                        intent.putExtra("latitude", currentPlace.getLatitude());
                        intent.putExtra("longitude", currentPlace.getLongitude());
                        startActivity(intent);
                    }
                });
            }

            return convertView;
        }
    }
}
