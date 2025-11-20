package com.example.cityconnect;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;

import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

public class listview extends AppCompatActivity {



    ListView list;

    ArrayAdapter<String> listAdapter;

    String url_link="https://smartcitybusdivision.aurangabadsmartcity.in/trinityTransportPortal-API/fleetAction/getRouteDesc";

    public ArrayList<String> rounte_name=new ArrayList<>();
    public ArrayList<String> rounte_no=new ArrayList<>();

    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listview);
        list=findViewById(R.id.listview);

        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                // Handle item click
                String selectedRouteName = rounte_name.get(position);


                Intent intent = new Intent(listview.this, BusTrips.class);
                intent.putExtra("selectedRouteName", selectedRouteName);
                startActivity(intent);
            }
        });


        searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {

                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {

                filterData(newText);
                return true;
            }
        });
        ImageView back3=findViewById(R.id.back3);
        back3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        asyn as=new asyn();
        as.execute(url_link);

    }
    private void filterData(String query) {
        ArrayList<String> filteredRoutes = new ArrayList<>();
        ArrayList<String> filteredRouteNos = new ArrayList<>();


        for (int i = 0; i < rounte_name.size(); i++) {
            if (rounte_name.get(i).toLowerCase().contains(query.toLowerCase()) || rounte_no.get(i).toLowerCase().contains(query.toLowerCase())) {
                filteredRoutes.add(rounte_name.get(i));
                filteredRouteNos.add(rounte_no.get(i));
            }
        }

        adapter myAdapter = new adapter(getApplicationContext(), filteredRoutes, filteredRouteNos);
        list.setAdapter(myAdapter);
    }



    class  asyn extends AsyncTask<String, View,String>{
        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);

            try {
                JSONObject jsonObject=new JSONObject(s);
                JSONArray route=jsonObject.getJSONArray("routeList");
                rounte_name.clear();
                rounte_no.clear();

                for(int i=0;i<route.length();i++){
                    JSONObject routes=route.getJSONObject(i);
                    String routeno1=routes.getString("RouteName");
                    String routename1=routes.getString("RouteViaName");
                    rounte_no.add("Route no:"+routeno1);
                    rounte_name.add(routename1);

                }
                adapter myadpter=new adapter(getApplicationContext(),rounte_name,rounte_no);
                list.setAdapter(myadpter);

            }
            catch (Exception ec)
            {
                ec.getMessage();
            }

        }

        @Override
        protected String doInBackground(String... strings) {
            try {
                URL url=new URL(strings[0]);
                HttpURLConnection con=(HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");
                con.setRequestProperty("Accept", "application/json, text/plain, */*");
                con.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/117.0.0.0 Safari/537.36");
                con.setRequestProperty("Accept-Language", "en-GB,en;q=0.9");
                con.setRequestProperty("Connection", "keep-alive");
                con.setRequestProperty("Sec-Ch-Ua", "\"Chromium\";v=\"116\", \"Not)A;Brand\";v=\"24\", \"Chrome\";v=\"116\"");
                con.setRequestProperty("Referer", "https://smartcitybusdivision.aurangabadsmartcity.in/");
                con.setRequestProperty("Sec-Ch-Ua-Mobile", "?0");
                con.setRequestProperty("Sec-Ch-Ua-Platform", "Linux");
                con.setRequestProperty("Sec-Fetch-Dest", "empty");
                con.setRequestProperty("Sec-Fetch-Mode", "cors");
                con.setRequestProperty("Sec-Fetch-Site", "same-origin");
                con.setRequestProperty("Sec-Gpc", "1");
                BufferedReader bufferedReader=new BufferedReader(new InputStreamReader(con.getInputStream()));
                String s=convert_byte_to_string(bufferedReader);
                return s;
            } catch (MalformedURLException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }
    }


    public String convert_byte_to_string(BufferedReader bufferedReader)
    {
        StringBuilder s=new StringBuilder();
        try {
            int i=bufferedReader.read();

            while (i!=-1)
            {
                s.append((char) i);
                i=bufferedReader.read();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return s.toString();
    }


    class  adapter extends ArrayAdapter<String> {

        Context context;
        ArrayList<String> head11;
        ArrayList<String> head22;
        adapter(Context c,ArrayList<String> header1,ArrayList<String> header2)

        {
            super(c,R.layout.row,R.id.test_name,header1);
            context=c;
            this.head11=header1;
            this.head22=header2;

        }


        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

            LayoutInflater layoutInflater= (LayoutInflater) getApplicationContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            View view=layoutInflater.inflate(R.layout.row,parent,false);
            TextView test_name=view.findViewById(R.id.sub_topic);
            TextView testtopic=view.findViewById(R.id.test_name);
            LinearLayout layout=view.findViewById(R.id.linear);

            test_name.setText(head11.get(position));
            testtopic.setText(head22.get(position));
            return view;
        }
    }



}