package com.example.mibibliotecadepelicula;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mibibliotecadepelicula.models.User;

import java.util.ArrayList;
import java.util.List;

public class AdminUsersActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private ListView lvUsers;
    private List<User> userList;
    private ArrayAdapter<String> adapter;
    private List<String> userDisplayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_users);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        lvUsers = findViewById(R.id.lvUsers);

        loadUsers();

        lvUsers.setOnItemClickListener((parent, view, position, id) -> {
            User selectedUser = userList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("Eliminar Usuario")
                    .setMessage("¿Deseas eliminar al usuario '" + selectedUser.getUsername() + "' y todas sus películas?")
                    .setPositiveButton("Eliminar", (dialog, which) -> {
                        boolean success = dbHelper.deleteUser(selectedUser.getId());
                        if (success) {
                            Toast.makeText(this, "Usuario eliminado", Toast.LENGTH_SHORT).show();
                            loadUsers();
                        } else {
                            Toast.makeText(this, "Error al eliminar usuario", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void loadUsers() {
        userList = dbHelper.getAllUsers();
        userDisplayList = new ArrayList<>();
        for (User u : userList) {
            userDisplayList.add("ID: " + u.getId() + " - " + u.getUsername());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, userDisplayList);
        lvUsers.setAdapter(adapter);
    }
}
