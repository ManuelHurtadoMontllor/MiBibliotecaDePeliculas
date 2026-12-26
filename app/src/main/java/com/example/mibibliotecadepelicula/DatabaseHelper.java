package com.example.mibibliotecadepelicula;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mibibliotecadepelicula.models.Genre;
import com.example.mibibliotecadepelicula.models.Movie;
import com.example.mibibliotecadepelicula.models.User;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "biblioteca_peliculas.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "usuarios";
    public static final String TABLE_GENRES = "generos";
    public static final String TABLE_MOVIES = "peliculas";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre_usuario TEXT UNIQUE, " +
                "contrasena TEXT)";

        String CREATE_GENRES_TABLE = "CREATE TABLE " + TABLE_GENRES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT UNIQUE)";

        String CREATE_MOVIES_TABLE = "CREATE TABLE " + TABLE_MOVIES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titulo TEXT, " +
                "anio INTEGER, " +
                "id_genero INTEGER, " +
                "valoracion REAL, " +
                "descripcion TEXT, " +
                "portada TEXT, " +
                "id_usuario INTEGER, " +
                "FOREIGN KEY(id_genero) REFERENCES " + TABLE_GENRES + "(id), " +
                "FOREIGN KEY(id_usuario) REFERENCES " + TABLE_USERS + "(id))";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_GENRES_TABLE);
        db.execSQL(CREATE_MOVIES_TABLE);

        // Insert default genres
        ContentValues cv = new ContentValues();
        cv.put("nombre", "Acción");
        db.insert(TABLE_GENRES, null, cv);
        cv.clear();
        cv.put("nombre", "Comedia");
        db.insert(TABLE_GENRES, null, cv);
        cv.clear();
        cv.put("nombre", "Drama");
        db.insert(TABLE_GENRES, null, cv);
        cv.clear();
        cv.put("nombre", "Ciencia Ficción");
        db.insert(TABLE_GENRES, null, cv);
        cv.clear();
        cv.put("nombre", "Terror");
        db.insert(TABLE_GENRES, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GENRES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- User Operations (Parameterized) ---
    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre_usuario", username);
        values.put("contrasena", password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public User loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{"id", "nombre_usuario", "contrasena"},
                "nombre_usuario = ? AND contrasena = ?",
                new String[]{username, password},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String uname = cursor.getString(cursor.getColumnIndexOrThrow("nombre_usuario"));
            String pass = cursor.getString(cursor.getColumnIndexOrThrow("contrasena"));
            user = new User(id, uname, pass);
            cursor.close();
        }
        return user;
    }

    // --- Genre Operations ---
    public boolean addGenre(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", name);
        long result = db.insert(TABLE_GENRES, null, values);
        return result != -1;
    }

    public List<Genre> getAllGenres() {
        List<Genre> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, nombre FROM " + TABLE_GENRES, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("nombre"));
                list.add(new Genre(id, name));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // --- Movie CRUD Operations (Parameterized) ---
    public boolean addMovie(String title, int year, int genreId, double rating, String description, String poster, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("titulo", title);
        values.put("anio", year);
        values.put("id_genero", genreId);
        values.put("valoracion", rating);
        values.put("descripcion", description);
        values.put("portada", poster);
        values.put("id_usuario", userId);
        long result = db.insert(TABLE_MOVIES, null, values);
        return result != -1;
    }

    public boolean updateMovie(int id, String title, int year, int genreId, double rating, String description, String poster, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("titulo", title);
        values.put("anio", year);
        values.put("id_genero", genreId);
        values.put("valoracion", rating);
        values.put("descripcion", description);
        values.put("portada", poster);
        int rows = db.update(TABLE_MOVIES, values, "id = ? AND id_usuario = ?", new String[]{String.valueOf(id), String.valueOf(userId)});
        return rows > 0;
    }

    public boolean deleteMovie(int id, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MOVIES, "id = ? AND id_usuario = ?", new String[]{String.valueOf(id), String.valueOf(userId)});
        return rows > 0;
    }

    public List<Movie> getMovies(int userId, String genreFilter, String sortBy) {
        List<Movie> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder(
                "SELECT m.id, m.titulo, m.anio, m.id_genero, g.nombre as genero_nombre, m.valoracion, m.descripcion, m.portada, m.id_usuario " +
                        "FROM " + TABLE_MOVIES + " m " +
                        "LEFT JOIN " + TABLE_GENRES + " g ON m.id_genero = g.id " +
                        "WHERE m.id_usuario = ?"
        );

        List<String> argsList = new ArrayList<>();
        argsList.add(String.valueOf(userId));

        if (genreFilter != null && !genreFilter.isEmpty() && !genreFilter.equals("Todos")) {
            query.append(" AND g.nombre = ?");
            argsList.add(genreFilter);
        }

        if (sortBy != null) {
            if (sortBy.equals("year_asc")) {
                query.append(" ORDER BY m.anio ASC");
            } else if (sortBy.equals("year_desc")) {
                query.append(" ORDER BY m.anio DESC");
            } else if (sortBy.equals("rating_desc")) {
                query.append(" ORDER BY m.valoracion DESC");
            } else if (sortBy.equals("rating_asc")) {
                query.append(" ORDER BY m.valoracion ASC");
            }
        }

        Cursor cursor = db.rawQuery(query.toString(), argsList.toArray(new String[0]));
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("titulo"));
                int year = cursor.getInt(cursor.getColumnIndexOrThrow("anio"));
                int genreId = cursor.getInt(cursor.getColumnIndexOrThrow("id_genero"));
                String genreName = cursor.getString(cursor.getColumnIndexOrThrow("genero_nombre"));
                double rating = cursor.getDouble(cursor.getColumnIndexOrThrow("valoracion"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"));
                String poster = cursor.getString(cursor.getColumnIndexOrThrow("portada"));
                list.add(new Movie(id, title, year, genreId, genreName, rating, description, poster, userId));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // Statistics queries
    public int getTotalMovies(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_MOVIES + " WHERE id_usuario = ?", new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public double getAverageRating(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT AVG(valoracion) FROM " + TABLE_MOVIES + " WHERE id_usuario = ?", new String[]{String.valueOf(userId)});
        double avg = 0.0;
        if (cursor != null && cursor.moveToFirst()) {
            avg = cursor.getDouble(0);
            cursor.close();
        }
        return avg;
    }

    public List<String> getMoviesPerGenreStats(int userId) {
        List<String> stats = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT g.nombre, COUNT(m.id) as total " +
                "FROM " + TABLE_GENRES + " g " +
                "LEFT JOIN " + TABLE_MOVIES + " m ON g.id = m.id_genero AND m.id_usuario = ? " +
                "GROUP BY g.id, g.nombre";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String genreName = cursor.getString(0);
                int total = cursor.getInt(1);
                stats.add(genreName + ": " + total + " películas");
            } while (cursor.moveToNext());
            cursor.close();
        }
        return stats;
    }

    public void insertDefaultMovies(int userId) {
        if (getTotalMovies(userId) == 0) {
            addMovie("Origen (Inception)", 2010, 4, 9.0, "Un ladrón que roba secretos corporativos a través de los sueños.", "poster_origen", userId);
            addMovie("El Padrino", 1972, 3, 9.2, "El patriarca envejecido de una dinastía del crimen organizado transfiere el control a su hijo.", "poster_padrino", userId);
            addMovie("Matrix", 1999, 4, 8.7, "Un hacker informático aprende de misteriosos rebeldes sobre la verdadera naturaleza de su realidad.", "poster_matrix", userId);
            addMovie("Interstellar", 2014, 4, 8.6, "Un equipo de exploradores viaja a través de un agujero de gusano en el espacio en un intento de asegurar la supervivencia de la humanidad.", "poster_interestelar", userId);
            addMovie("Gladiator", 2000, 1, 8.5, "Un ex general romano busca venganza contra el emperador corrupto que asesinó a su familia.", "poster_gladiator", userId);
        }
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, nombre_usuario, contrasena FROM " + TABLE_USERS, null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String uname = cursor.getString(cursor.getColumnIndexOrThrow("nombre_usuario"));
                String pass = cursor.getString(cursor.getColumnIndexOrThrow("contrasena"));
                list.add(new User(id, uname, pass));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public boolean deleteUser(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MOVIES, "id_usuario = ?", new String[]{String.valueOf(userId)});
        int rows = db.delete(TABLE_USERS, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }
}
