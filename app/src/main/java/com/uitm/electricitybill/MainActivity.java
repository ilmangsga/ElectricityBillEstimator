package com.uitm.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private RadioGroup rgRebate;
    private TextView tvTotalCharges, tvFinalCost;
    private DatabaseHelper dbHelper;

    public static final String[] MONTHS = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        rgRebate = findViewById(R.id.rgRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnAbout = findViewById(R.id.btnAbout);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MONTHS);
        spinnerMonth.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> calculateAndSave());
        btnHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnAbout.setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
    }

    private void calculateAndSave() {
        String unitsStr = etUnits.getText().toString().trim();

        if (TextUtils.isEmpty(unitsStr)) {
            etUnits.setError("Please enter electricity units (1 - 1000 kWh)");
            etUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format");
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = getSelectedRebate();

        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "Final Cost (After Rebate): RM %.2f", finalCost));

        long result = dbHelper.insertBill(month, units, totalCharges, rebate, finalCost);
        if (result != -1) {
            Toast.makeText(this, "Calculated & saved to local database!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save record.", Toast.LENGTH_SHORT).show();
        }
    }

    private int getSelectedRebate() {
        int checkedId = rgRebate.getCheckedRadioButtonId();
        if (checkedId == R.id.rb1) return 1;
        if (checkedId == R.id.rb2) return 2;
        if (checkedId == R.id.rb3) return 3;
        if (checkedId == R.id.rb4) return 4;
        if (checkedId == R.id.rb5) return 5;
        return 0;
    }
}
