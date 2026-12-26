package com.example.mibibliotecadepelicula.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.mibibliotecadepelicula.R;
import com.example.mibibliotecadepelicula.models.Movie;

import java.util.List;

public class MovieAdapter extends BaseAdapter {
    private Context context;
    private List<Movie> movies;
    private LayoutInflater inflater;

    public MovieAdapter(Context context, List<Movie> movies) {
        this.context = context;
        this.movies = movies;
        this.inflater = LayoutInflater.from(context);
    }

    public void updateData(List<Movie> newMovies) {
        this.movies = newMovies;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return movies.size();
    }

    @Override
    public Object getItem(int position) {
        return movies.get(position);
    }

    @Override
    public long getItemId(int position) {
        return movies.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_movie, parent, false);
        }

        Movie movie = movies.get(position);

        ImageView ivPoster = convertView.findViewById(R.id.ivMoviePoster);
        TextView tvTitle = convertView.findViewById(R.id.tvMovieTitle);
        TextView tvYearGenre = convertView.findViewById(R.id.tvMovieYearGenre);
        TextView tvRating = convertView.findViewById(R.id.tvMovieRating);

        tvTitle.setText(movie.getTitle());
        tvYearGenre.setText(movie.getYear() + " | " + (movie.getGenreName() != null ? movie.getGenreName() : "Sin género"));
        tvRating.setText("★ " + movie.getRating());

        String poster = movie.getPoster();
        if (poster != null && !poster.isEmpty()) {
            int resId = context.getResources().getIdentifier(poster, "drawable", context.getPackageName());
            if (resId != 0) {
                ivPoster.setImageResource(resId);
            } else {
                ivPoster.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            ivPoster.setImageResource(R.drawable.ic_launcher_foreground);
        }

        return convertView;
    }
}
