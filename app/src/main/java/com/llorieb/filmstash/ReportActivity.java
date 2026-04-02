package com.llorieb.filmstash;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private View layoutContent;
    private PieChart pieChart;
    private RecyclerView rvTop;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        // Inicializar vistas
        progressBar = findViewById(R.id.progressBar);
        layoutContent = findViewById(R.id.layout_content);
        pieChart = findViewById(R.id.pieChart);
        rvTop = findViewById(R.id.rvTopExpired);
        db = new DatabaseHelper(this);

        // Iniciar proceso en background
        cargarDatosAsincronos();
    }

    private void cargarDatosAsincronos() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            // --- TRABAJO EN SEGUNDO PLANO ---
            List<Film> allFilms = db.getAllFilms();
            int totalExpiredStock = 0;
            int totalFreshStock = 0;
            List<Film> expiredListForTable = new ArrayList<>();

            for (Film f : allFilms) {
                if (f.isExpired()) {
                    totalExpiredStock += f.getStock();
                    expiredListForTable.add(f);
                } else {
                    totalFreshStock += f.getStock();
                }
            }

            // Ordenamiento
            Collections.sort(expiredListForTable, (f1, f2) -> {
                try {
                    String[] parts1 = f1.getExpiryDate().split("/");
                    String[] parts2 = f2.getExpiryDate().split("/");
                    String key1 = parts1[1] + parts1[0];
                    String key2 = parts2[1] + parts2[0];
                    return key1.compareTo(key2);
                } catch (Exception e) { return 0; }
            });

            List<Film> top10 = new ArrayList<>(expiredListForTable.subList(0, Math.min(expiredListForTable.size(), 10)));
            int finalGrandTotal = totalExpiredStock + totalFreshStock;
            int finalExpired = totalExpiredStock;
            int finalFresh = totalFreshStock;

            // --- VOLVER AL HILO DE UI ---
            handler.post(() -> {
                actualizarInterfaz(finalExpired, finalFresh, finalGrandTotal, top10);
            });
        });
    }

    private void actualizarInterfaz(int expired, int fresh, int total, List<Film> top10) {
        // Ocultar cargador y mostrar contenido
        progressBar.setVisibility(View.GONE);
        layoutContent.setVisibility(View.VISIBLE);

        if (total == 0) {
            pieChart.setNoDataText("No hay stock registrado");
        } else {
            ArrayList<PieEntry> entries = new ArrayList<>();
            if (expired > 0) entries.add(new PieEntry(expired, "Vencidas"));
            if (fresh > 0) entries.add(new PieEntry(fresh, "Frescas"));

            PieDataSet dataSet = new PieDataSet(entries, "");
            dataSet.setColors(new int[]{Color.parseColor("#EF5350"), Color.parseColor("#66BB6A")});
            dataSet.setSliceSpace(3f);
            dataSet.setValueTextColor(Color.WHITE);
            dataSet.setValueTextSize(16f);

            PieData data = new PieData(dataSet);
            data.setValueFormatter(new PercentFormatter(pieChart));
            pieChart.setData(data);
            pieChart.setUsePercentValues(true);
            pieChart.setCenterText("Stock Total\n" + total + " rollos");
            pieChart.setCenterTextSize(16f);
            pieChart.getDescription().setEnabled(false);
            pieChart.animateY(1400);
            pieChart.invalidate();
        }

        rvTop.setLayoutManager(new LinearLayoutManager(this));
        rvTop.setAdapter(new FilmAdapter(this, top10, db));
    }
}