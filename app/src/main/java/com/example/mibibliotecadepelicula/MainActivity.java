package com.example.mibibliotecadepelicula;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mibibliotecadepelicula.adapters.MovieAdapter;
import com.example.mibibliotecadepelicula.models.Genre;
import com.example.mibibliotecadepelicula.models.Movie;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private int userId;
    private ListView lvMovies;
    private Spinner spinnerGenreFilter;
    private Spinner spinnerSort;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private List<String> genreNames;

    private String currentGenreFilter = "Todos";
    private String currentSort = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        String username = prefs.getString("logged_username", "Usuario");

        if (userId == -1) {
            startActivity(new Intent(MainActivity.this, WelcomeActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        dbHelper.insertDefaultMovies(userId);

        TextView tvWelcomeUser = findViewById(R.id.tvWelcomeUser);
        tvWelcomeUser.setText("Biblioteca de " + username);

        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnAddMovie = findViewById(R.id.btnAddMovie);
        Button btnGenres = findViewById(R.id.btnGenres);
        Button btnStats = findViewById(R.id.btnStats);

        spinnerGenreFilter = findViewById(R.id.spinnerGenreFilter);
        spinnerSort = findViewById(R.id.spinnerSort);
        lvMovies = findViewById(R.id.lvMovies);

        setupSpinners();

        movieList = new ArrayList<>();
        movieAdapter = new MovieAdapter(this, movieList);
        lvMovies.setAdapter(movieAdapter);

        lvMovies.setOnItemClickListener((parent, view, position, id) -> {
            Movie selectedMovie = (Movie) movieAdapter.getItem(position);
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra("movie_id", selectedMovie.getId());
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();
            Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnAddMovie.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormActivity.class);
            startActivity(intent);
        });

        btnGenres.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, GenresActivity.class);
            startActivity(intent);
        });

        btnStats.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, StatsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGenresSpinnerData();
        loadMovies();
    }

    private void setupSpinners() {
        // Sort options
        List<String> sortOptions = new ArrayList<>();
        sortOptions.add("Sin ordenar");
        sortOptions.add("Año (Ascendente)");
        sortOptions.add("Año (Descendente)");
        sortOptions.add("Mayor Valoración");
        sortOptions.add("Menor Valoración");

        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, sortOptions);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 1: currentSort = "year_asc"; break;
                    case 2: currentSort = "year_desc"; break;
                    case 3: currentSort = "rating_desc"; break;
                    case 4: currentSort = "rating_asc"; break;
                    default: currentSort = null; break;
                }
                loadMovies();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentSort = null;
            }
        });
    }

    private void loadGenresSpinnerData() {
        List<Genre> genres = dbHelper.getAllGenres();
        genreNames = new ArrayList<>();
        genreNames.add("Todos");
        for (Genre g : genres) {
            genreNames.add(g.getName());
        }

        ArrayAdapter<String> genreAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genreNames);
        genreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGenreFilter.setAdapter(genreAdapter);

        spinnerGenreFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentGenreFilter = genreNames.get(position);
                loadMovies();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                currentGenreFilter = "Todos";
            }
        });
    }

    private void loadMovies() {
        if (userId == -1) return;
        movieList = dbHelper.getMovies(userId, currentGenreFilter, currentSort);
        if (movieAdapter != null) {
            movieAdapter.updateData(movieList);
        }
    }
}
