package com.wmp.attandanceapps;

import androidx.appcompat.app.AppCompatActivity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;

public class HistoryActivity3 extends AppCompatActivity {

    private ListView listHistory;
    private Button btnBack, btnClear;
    private ArrayList<String> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history3);

        // Inisialisasi view
        listHistory = findViewById(R.id.listHistory);
        btnBack = findViewById(R.id.btnBack);
        btnClear = findViewById(R.id.btnClear);

        // Load history dari SharedPreferences
        loadHistory();

        // Adapter dan set ke ListView
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                historyList
        );
        listHistory.setAdapter(adapter);

        // Tombol Back: finish activity
        btnBack.setOnClickListener(v -> finish());

        // Tombol Clear: hapus SharedPreferences dan update list
        btnClear.setOnClickListener(v -> {
            clearHistory();
            historyList.clear();
            historyList.add("No attendance history yet.");
            adapter.notifyDataSetChanged();
        });
    }

    private void loadHistory() {
        SharedPreferences prefs = getSharedPreferences("AttendancePrefs", MODE_PRIVATE);
        String data = prefs.getString("history", "");

        if (data == null || data.isEmpty()) {
            historyList.add("No attendance history yet.");
            return;
        }

        String[] arr = data.split(";;;");
        for (String s : arr) {
            if (!s.trim().isEmpty()) {
                historyList.add(s);
            }
        }
    }

    private void clearHistory() {
        SharedPreferences prefs = getSharedPreferences("AttendancePrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove("history");
        editor.apply();
        Toast.makeText(this, "History cleared!", Toast.LENGTH_SHORT).show();
    }
}
