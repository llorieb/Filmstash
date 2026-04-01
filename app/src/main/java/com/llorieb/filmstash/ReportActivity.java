package com.llorieb.filmstash;

import android.graphics.Color;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReportActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        PieChart pieChart = findViewById(R.id.pieChart);
        DatabaseHelper db = new DatabaseHelper(this);
        List<Film> allFilms = db.getAllFilms();

        int expiredCount = 0;
        int validCount = 0;
        List<Film> expiredList = new ArrayList<>();

        for (Film f : allFilms) {
            if (f.isExpired()) {
                expiredCount++;
                expiredList.add(f);
            } else {
                validCount++;
            }
        }

        // 1. Configurar Gráfico de Torta
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(expiredCount, "Vencidas"));
        entries.add(new PieEntry(validCount, "Al día"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(new int[]{Color.parseColor("#E57373"), Color.parseColor("#81C784")});
        dataSet.setValueTextSize(16f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Estado Stock");
        pieChart.animateY(1000);
        pieChart.invalidate();

        // 2. Tabla Top 10 Vencidas
        // Ordenar: Las más viejas primero (vencimiento ascendente)
        Collections.sort(expiredList, (f1, f2) -> {
            // Comparación simple de strings "MM/YYYY"
            // Para mayor precisión se recomienda convertir a Date en el modelo
            return f1.getExpiryDate().compareTo(f2.getExpiryDate());
        });

        List<Film> top10 = expiredList.subList(0, Math.min(expiredList.size(), 10));

        RecyclerView rvTop = findViewById(R.id.rvTopExpired);
        rvTop.setLayoutManager(new LinearLayoutManager(this));
        // Reutilizamos el adaptador para mostrar los items
        rvTop.setAdapter(new FilmAdapter(this, top10, db));
    }
}