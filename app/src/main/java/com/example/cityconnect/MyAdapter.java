package com.example.cityconnect;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.holder> {

   public ArrayList<String>routename1=new ArrayList<>();
   public ArrayList<String>routeno1=new ArrayList<>();
    public MyAdapter(ArrayList<String> routename1, ArrayList<String> routeno1) {
        this.routename1=routename1;
        this.routeno1=routeno1;

    }

    @NonNull
    @Override
    public holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater=LayoutInflater.from(parent.getContext());
        View view=inflater.inflate(R.layout.list_item,parent,false);
        return new holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull holder holder, int position) {
     holder.routeno.setText(routeno1.get(position));
     holder.routename.setText(routename1.get(position));
    }

    @Override
    public int getItemCount() {

        return routename1.size();
    }


    class holder extends RecyclerView.ViewHolder
    {
        TextView routeno;
        TextView routename;
        public holder(@NonNull View itemView) {
            super(itemView);
            routename=(TextView) itemView.findViewById(R.id.routenametext);

        }
    }
}
