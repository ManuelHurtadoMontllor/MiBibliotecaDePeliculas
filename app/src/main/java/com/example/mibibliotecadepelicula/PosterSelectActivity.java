package com.example.mibibliotecadepelicula;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PosterSelectActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_poster_select);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupPosterClick(R.id.ivPosterOrigen, "poster_origen");
        setupPosterClick(R.id.ivPosterPadrino, "poster_padrino");
        setupPosterClick(R.id.ivPosterMatrix, "poster_matrix");
        setupPosterClick(R.id.ivPosterInterestelar, "poster_interestelar");
        setupPosterClick(R.id.ivPosterGladiator, "poster_gladiator");
        setupPosterClick(R.id.ivPosterPlaceholder, "poster_placeholder");
    }

    private void setupPosterClick(int viewId, String posterName) {
        ImageView iv = findViewById(viewId);
        if (iv != null) {
            iv.setOnClickListener(v -> {
                Intent returnIntent = new Intent();
                returnIntent.putExtra("poster", posterName);
                setResult(RESULT_OK, returnIntent);
                finish();
            });
        }
    }
}
