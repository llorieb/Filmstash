package com.llorieb.filmstash;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddFilmActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_film);

        DatabaseHelper db = new DatabaseHelper(this);

        EditText etMan = findViewById(R.id.etManufacturer);
        EditText etBrand = findViewById(R.id.etBrand);
        EditText etIso = findViewById(R.id.etIso);
        EditText etFormat = findViewById(R.id.etFormat);
        EditText etExpiry = findViewById(R.id.etExpiry); // Formato esperado MM/YYYY
        EditText etStock = findViewById(R.id.etStock);
        Button btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String man = etMan.getText().toString();
            String brand = etBrand.getText().toString();
            String exp = etExpiry.getText().toString();

            if(man.isEmpty() || brand.isEmpty() || exp.isEmpty()) {
                Toast.makeText(this, "Completa los campos obligatorios", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                db.addFilm(new Film(0, man, brand,
                        Integer.parseInt(etIso.getText().toString()),
                        etFormat.getText().toString(),
                        exp,
                        Integer.parseInt(etStock.getText().toString())));
                finish(); // Regresa a la lista principal
            } catch (Exception e) {
                Toast.makeText(this, "Error en formato de números", Toast.LENGTH_SHORT).show();
            }
        });
    }
}