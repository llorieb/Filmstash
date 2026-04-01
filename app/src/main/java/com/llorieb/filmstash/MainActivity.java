package com.llorieb.filmstash;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {
    private FilmAdapter adapter;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        RecyclerView rv = findViewById(R.id.recyclerView);
        rv.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        FloatingActionButton fabReport = findViewById(R.id.fab_report);

        fabAdd.setOnClickListener(v -> {
            // Abrir Activity de carga (debes crearla)
            startActivity(new Intent(this, AddFilmActivity.class));
        });

        fabReport.setOnClickListener(v -> {
            startActivity(new Intent(this, ReportActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter = new FilmAdapter(this, db.getAllFilms(), db);
        ((RecyclerView)findViewById(R.id.recyclerView)).setAdapter(adapter);
    }
}