package com.example.mibibliotecadepelicula;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mibibliotecadepelicula.models.Movie;

import java.util.List;

public class DetailActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private int userId;
    private int movieId;
    private Movie currentMovie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        movieId = getIntent().getIntExtra("movie_id", -1);

        if (userId == -1 || movieId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        ImageView ivDetailPoster = findViewById(R.id.ivDetailPoster);
        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        TextView tvDetailYearGenre = findViewById(R.id.tvDetailYearGenre);
        TextView tvDetailRating = findViewById(R.id.tvDetailRating);
        TextView tvDetailDescription = findViewById(R.id.tvDetailDescription);
        Button btnEditMovie = findViewById(R.id.btnEditMovie);
        Button btnDeleteMovie = findViewById(R.id.btnDeleteMovie);

        loadMovieData();

        if (currentMovie == null) {
            Toast.makeText(this, "Película no encontrada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailTitle.setText(currentMovie.getTitle());
        tvDetailYearGenre.setText(currentMovie.getYear() + " | " + (currentMovie.getGenreName() != null ? currentMovie.getGenreName() : "Sin género"));
        tvDetailRating.setText("★ " + currentMovie.getRating());
        tvDetailDescription.setText(currentMovie.getDescription() != null ? currentMovie.getDescription() : "Sin descripción");

        String poster = currentMovie.getPoster();
        if (poster != null && !poster.isEmpty()) {
            int resId = getResources().getIdentifier(poster, "drawable", getPackageName());
            if (resId != 0) {
                ivDetailPoster.setImageResource(resId);
            } else {
                ivDetailPoster.setImageResource(R.drawable.ic_launcher_foreground);
            }
        } else {
            ivDetailPoster.setImageResource(R.drawable.ic_launcher_foreground);
        }

        btnEditMovie.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, FormActivity.class);
            intent.putExtra("movie_id", movieId);
            startActivity(intent);
        });

        btnDeleteMovie.setOnClickListener(v -> {
            boolean deleted = dbHelper.deleteMovie(movieId, userId);
            if (deleted) {
                Toast.makeText(this, "Película eliminada", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al eliminar la película", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMovieData();
        if (currentMovie != null) {
            TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
            TextView tvDetailYearGenre = findViewById(R.id.tvDetailYearGenre);
            TextView tvDetailRating = findViewById(R.id.tvDetailRating);
            TextView tvDetailDescription = findViewById(R.id.tvDetailDescription);
            ImageView ivDetailPoster = findViewById(R.id.ivDetailPoster);

            tvDetailTitle.setText(currentMovie.getTitle());
            tvDetailYearGenre.setText(currentMovie.getYear() + " | " + (currentMovie.getGenreName() != null ? currentMovie.getGenreName() : "Sin género"));
            tvDetailRating.setText("★ " + currentMovie.getRating());
            tvDetailDescription.setText(currentMovie.getDescription() != null ? currentMovie.getDescription() : "Sin descripción");

            String poster = currentMovie.getPoster();
            if (poster != null && !poster.isEmpty()) {
                int resId = getResources().getIdentifier(poster, "drawable", getPackageName());
                if (resId != 0) {
                    ivDetailPoster.setImageResource(resId);
                }
            }
        }
    }

    private void loadMovieData() {
        List<Movie> movies = dbHelper.getMovies(userId, null, null);
        currentMovie = null;
        for (Movie m : movies) {
            if (m.getId() == movieId) {
                currentMovie = m;
                break;
            }
        }
    }
}
