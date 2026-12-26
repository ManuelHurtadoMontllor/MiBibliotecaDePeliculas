package com.example.mibibliotecadepelicula;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mibibliotecadepelicula.adapters.GenreAdapter;
import com.example.mibibliotecadepelicula.models.Genre;

import java.util.List;

public class GenresActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private GenreAdapter genreAdapter;
    private List<Genre> genreList;
    private EditText etNewGenre;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_genres);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        etNewGenre = findViewById(R.id.etNewGenre);
        Button btnAddGenre = findViewById(R.id.btnAddGenre);
        ListView lvGenres = findViewById(R.id.lvGenres);

        loadGenres();
        genreAdapter = new GenreAdapter(this, genreList);
        lvGenres.setAdapter(genreAdapter);

        btnAddGenre.setOnClickListener(v -> {
            String name = etNewGenre.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Ingrese el nombre del género", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.addGenre(name);
            if (success) {
                Toast.makeText(this, "Género añadido", Toast.LENGTH_SHORT).show();
                etNewGenre.setText("");
                loadGenres();
                genreAdapter.updateData(genreList);
            } else {
                Toast.makeText(this, "El género ya existe o hubo un error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadGenres() {
        genreList = dbHelper.getAllGenres();
    }
}
