package com.example.mibibliotecadepelicula.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.mibibliotecadepelicula.models.Genre;

import java.util.List;

public class GenreAdapter extends BaseAdapter {
    private Context context;
    private List<Genre> genres;
    private LayoutInflater inflater;

    public GenreAdapter(Context context, List<Genre> genres) {
        this.context = context;
        this.genres = genres;
        this.inflater = LayoutInflater.from(context);
    }

    public void updateData(List<Genre> newGenres) {
        this.genres = newGenres;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return genres.size();
    }

    @Override
    public Object getItem(int position) {
        return genres.get(position);
    }

    @Override
    public long getItemId(int position) {
        return genres.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(android.R.layout.simple_list_item_1, parent, false);
        }

        Genre genre = genres.get(position);
        TextView textView = convertView.findViewById(android.R.id.text1);
        textView.setText(genre.getName());

        return convertView;
    }
}
