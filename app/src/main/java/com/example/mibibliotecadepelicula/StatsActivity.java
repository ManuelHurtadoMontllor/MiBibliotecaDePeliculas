package com.example.mibibliotecadepelicula;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stats);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        TextView tvTotalMovies = findViewById(R.id.tvTotalMovies);
        TextView tvAverageRating = findViewById(R.id.tvAverageRating);
        ListView lvGenreStats = findViewById(R.id.lvGenreStats);

        int totalMovies = dbHelper.getTotalMovies(userId);
        double avgRating = dbHelper.getAverageRating(userId);
        List<String> genreStats = dbHelper.getMoviesPerGenreStats(userId);

        tvTotalMovies.setText("Total de películas: " + totalMovies);
        tvAverageRating.setText(String.format("Valoración media: %.2f", avgRating));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, genreStats);
        lvGenreStats.setAdapter(adapter);
    }
}
