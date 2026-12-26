package com.example.mibibliotecadepelicula;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mibibliotecadepelicula.models.Genre;
import com.example.mibibliotecadepelicula.models.Movie;

import java.util.List;

public class FormActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private int userId;
    private int movieId = -1;
    private List<Genre> genreList;
    private String selectedPoster = "ic_launcher_foreground";

    private ImageView ivFormPoster;
    private EditText etFormTitle, etFormYear, etFormRating, etFormDescription;
    private Spinner spinnerFormGenre;

    private ActivityResultLauncher<Intent> posterLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        userId = prefs.getInt("logged_user_id", -1);
        if (userId == -1) {
            finish();
            return;
        }

        dbHelper = new DatabaseHelper(this);

        ivFormPoster = findViewById(R.id.ivFormPoster);
        Button btnSelectPoster = findViewById(R.id.btnSelectPoster);
        etFormTitle = findViewById(R.id.etFormTitle);
        etFormYear = findViewById(R.id.etFormYear);
        spinnerFormGenre = findViewById(R.id.spinnerFormGenre);
        etFormRating = findViewById(R.id.etFormRating);
        etFormDescription = findViewById(R.id.etFormDescription);
        Button btnFormSave = findViewById(R.id.btnFormSave);

        loadGenresSpinner();

        movieId = getIntent().getIntExtra("movie_id", -1);
        if (movieId != -1) {
            setTitle("Editar Película");
            loadMovieForEdit();
        } else {
            setTitle("Añadir Película");
        }

        posterLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedPoster = result.getData().getStringExtra("poster");
                        if (selectedPoster != null) {
                            int resId = getResources().getIdentifier(selectedPoster, "drawable", getPackageName());
                            if (resId != 0) {
                                ivFormPoster.setImageResource(resId);
                            }
                        }
                    }
                }
        );

        btnSelectPoster.setOnClickListener(v -> {
            Intent intent = new Intent(FormActivity.this, PosterSelectActivity.class);
            posterLauncher.launch(intent);
        });

        btnFormSave.setOnClickListener(v -> saveMovie());
    }

    private void loadGenresSpinner() {
        genreList = dbHelper.getAllGenres();
        ArrayAdapter<Genre> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, genreList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFormGenre.setAdapter(adapter);
    }

    private void loadMovieForEdit() {
        List<Movie> movies = dbHelper.getMovies(userId, null, null);
        Movie movieToEdit = null;
        for (Movie m : movies) {
            if (m.getId() == movieId) {
                movieToEdit = m;
                break;
            }
        }

        if (movieToEdit != null) {
            etFormTitle.setText(movieToEdit.getTitle());
            etFormYear.setText(String.valueOf(movieToEdit.getYear()));
            etFormRating.setText(String.valueOf(movieToEdit.getRating()));
            etFormDescription.setText(movieToEdit.getDescription());
            selectedPoster = movieToEdit.getPoster();

            if (selectedPoster != null && !selectedPoster.isEmpty()) {
                int resId = getResources().getIdentifier(selectedPoster, "drawable", getPackageName());
                if (resId != 0) {
                    ivFormPoster.setImageResource(resId);
                }
            }

            // Select genre in spinner
            for (int i = 0; i < genreList.size(); i++) {
                if (genreList.get(i).getId() == movieToEdit.getGenreId()) {
                    spinnerFormGenre.setSelection(i);
                    break;
                }
            }
        }
    }

    private void saveMovie() {
        String title = etFormTitle.getText().toString().trim();
        String yearStr = etFormYear.getText().toString().trim();
        String ratingStr = etFormRating.getText().toString().trim();
        String description = etFormDescription.getText().toString().trim();

        if (title.isEmpty() || yearStr.isEmpty() || ratingStr.isEmpty()) {
            Toast.makeText(this, "Por favor complete título, año y valoración", Toast.LENGTH_SHORT).show();
            return;
        }

        int year;
        double rating;
        try {
            year = Integer.parseInt(yearStr);
            rating = Double.parseDouble(ratingStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Año o valoración inválidos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (rating < 0.0 || rating > 10.0) {
            Toast.makeText(this, "La valoración debe estar entre 0.0 y 10.0", Toast.LENGTH_SHORT).show();
            return;
        }

        Genre selectedGenre = (Genre) spinnerFormGenre.getSelectedItem();
        int genreId = selectedGenre != null ? selectedGenre.getId() : 1;

        boolean success;
        if (movieId != -1) {
            success = dbHelper.updateMovie(movieId, title, year, genreId, rating, description, selectedPoster, userId);
        } else {
            success = dbHelper.addMovie(title, year, genreId, rating, description, selectedPoster, userId);
        }

        if (success) {
            Toast.makeText(this, "Película guardada correctamente", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar la película", Toast.LENGTH_SHORT).show();
        }
    }
}
