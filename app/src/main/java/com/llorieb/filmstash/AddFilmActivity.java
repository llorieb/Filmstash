package com.llorieb.filmstash;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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

        // 1. Cargar y configurar Dropdown de Fabricantes desde strings.xml
        String[] manufacturers = getResources().getStringArray(R.array.manufacturers_array);
        ArrayAdapter<String> adapterMan = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, manufacturers);
        AutoCompleteTextView etMan = findViewById(R.id.etManufacturer);
        etMan.setAdapter(adapterMan);

        // 2. Cargar y configurar Dropdown de Formatos desde strings.xml
        String[] formats = getResources().getStringArray(R.array.formats_array);
        ArrayAdapter<String> adapterFormat = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, formats);
        AutoCompleteTextView etFormat = findViewById(R.id.etFormat);
        etFormat.setAdapter(adapterFormat);

        // Otros campos
        EditText etBrand = findViewById(R.id.etBrand);
        EditText etIso = findViewById(R.id.etIso);
        EditText etExpiry = findViewById(R.id.etExpiry);
        EditText etStock = findViewById(R.id.etStock);
        Button btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String man = etMan.getText().toString();
            String brand = etBrand.getText().toString();
            String format = etFormat.getText().toString();
            String exp = etExpiry.getText().toString();

            if(man.isEmpty() || brand.isEmpty() || exp.isEmpty() || format.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                db.addFilm(new Film(0, man, brand,
                        Integer.parseInt(etIso.getText().toString()),
                        format,
                        exp,
                        Integer.parseInt(etStock.getText().toString())));
                finish();
            } catch (Exception e) {
                Toast.makeText(this, "Error en los datos ingresados", Toast.LENGTH_SHORT).show();
            }
        });
    }
}