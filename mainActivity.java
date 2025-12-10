package com.wmp.attandanceapps;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "AttendancePrefs";
    private static final String KEY_HISTORY = "history";
    private static final int MAX_HISTORY_ENTRIES = 100; // Limit untuk mencegah memory bloat
    private static final String KEY_INSTANCE_NAME = "instance_name";
    private static final String KEY_INSTANCE_SUBJECT = "instance_subject";
    private static final String KEY_INSTANCE_NOTES = "instance_notes";
    private static final String KEY_INSTANCE_PRESENT = "instance_present";
    private static final String KEY_INSTANCE_EXCUSED = "instance_excused";

    private EditText etName, etSubject, etNotes;
    private CheckBox cbPresent, cbExcused;
    private Button btnSubmit;
    private Button btnViewHistory;

    // guard untuk mencegah rekursi saat mengubah checkbox lain
    private boolean isUpdatingCheckBoxes = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi View
        etName = findViewById(R.id.etName);
        etSubject = findViewById(R.id.etSubject);
        etNotes = findViewById(R.id.etNotes);
        cbPresent = findViewById(R.id.cbPresent);
        cbExcused = findViewById(R.id.cbExcused);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnViewHistory = findViewById(R.id.btnViewHistory);

        // Setup CheckBox agar eksklusif
        setupCheckBoxes();

        // Listener tombol Submit
        btnSubmit.setOnClickListener(v -> submitAttendance());

        // Listener tombol View History (FIX: Listener ditambahkan)
        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity3.class);
            startActivity(intent);
        });
    }

    private void setupCheckBoxes() {
        CompoundButton.OnCheckedChangeListener listener = (buttonView, isChecked) -> {
            if (isUpdatingCheckBoxes) return;

            isUpdatingCheckBoxes = true;
            if (buttonView == cbPresent && isChecked) {
                cbExcused.setChecked(false);
            } else if (buttonView == cbExcused && isChecked) {
                cbPresent.setChecked(false);
            }
            isUpdatingCheckBoxes = false;
        };

        cbPresent.setOnCheckedChangeListener(listener);
        cbExcused.setOnCheckedChangeListener(listener);
    }

    private void submitAttendance() {
        // Ambil input dan trim
        String name = etName.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        // Validasi input
        boolean hasError = false;
        if (name.isEmpty()) {
            etName.setError("Name is required");
            hasError = true;
        }

        if (subject.isEmpty()) {
            etSubject.setError("Subject is required");
            hasError = true;
        }

        if (hasError) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tentukan status (default Absent jika tidak ada checkbox dicentang)
        String status = "Absent";
        if (cbPresent.isChecked()) {
            status = "Present";
        } else if (cbExcused.isChecked()) {
            status = "Excused";
        }

        // FIX: Simpan ke SharedPreferences
        saveToHistory(name, subject, status, notes);

        // Tampilkan pesan hasil
        String resultMessage = "✅ Attendance Submitted\n"
                + "Name: " + name + "\n"
                + "Subject: " + subject + "\n"
                + "Status: " + status + "\n"
                + "Notes: " + (notes.isEmpty() ? "-" : notes);

        Toast.makeText(this, resultMessage, Toast.LENGTH_LONG).show();

        // Clear form setelah submit
        clearForm();
    }

    // FIX: Method untuk menyimpan data ke SharedPreferences
    private void saveToHistory(String name, String subject, String status, String notes) {
        SharedPreferences prefs = getSharedPreferences("AttendancePrefs", MODE_PRIVATE);
        String existingHistory = prefs.getString("history", "");

        // Format timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        String timestamp = sdf.format(new Date());

        // Format entry: "Name | Subject | Status | Notes | Timestamp"
        String entry = name + " | " + subject + " | " + status + " | "
                + (notes.isEmpty() ? "-" : notes) + " | " + timestamp;

        // Tambahkan ke history yang sudah ada
        String newHistory;
        if (existingHistory.isEmpty()) {
            newHistory = entry;
        } else {
            newHistory = existingHistory + ";;;" + entry;
        }

        // Simpan ke SharedPreferences
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("history", newHistory);
        editor.apply();
    }

    // Method untuk clear form setelah submit
    private void clearForm() {
        etName.setText("");
        etSubject.setText("");
        etNotes.setText("");
        cbPresent.setChecked(false);
        cbExcused.setChecked(false);
    }
