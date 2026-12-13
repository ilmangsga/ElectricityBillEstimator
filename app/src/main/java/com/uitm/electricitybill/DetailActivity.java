package com.uitm.electricitybill;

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
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.Arrays;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private RadioGroup rgRebate;
    private TextView tvTotalCharges, tvFinalCost;
    private DatabaseHelper dbHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetail);
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        etUnits = findViewById(R.id.etDetailUnits);
        rgRebate = findViewById(R.id.rgDetailRebate);
        tvTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvFinalCost = findViewById(R.id.tvDetailFinalCost);
        Button btnUpdate = findViewById(R.id.btnUpdate);
        Button btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, MainActivity.MONTHS);
        spinnerMonth.setAdapter(adapter);

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        BillModel bill = dbHelper.getBillById(billId);
        if (bill == null) {
            finish();
            return;
        }

        int monthIndex = Arrays.asList(MainActivity.MONTHS).indexOf(bill.getMonth());
        if (monthIndex >= 0) spinnerMonth.setSelection(monthIndex);

        etUnits.setText(String.valueOf(bill.getUnits()));

        switch (bill.getRebate()) {
            case 1: rgRebate.check(R.id.rbDetail1); break;
            case 2: rgRebate.check(R.id.rbDetail2); break;
            case 3: rgRebate.check(R.id.rbDetail3); break;
            case 4: rgRebate.check(R.id.rbDetail4); break;
            case 5: rgRebate.check(R.id.rbDetail5); break;
            default: rgRebate.check(R.id.rbDetail0); break;
        }

        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", bill.getTotalCharges()));
        tvFinalCost.setText(String.format(Locale.US, "Final Cost: RM %.2f", bill.getFinalCost()));
    }

    private void updateRecord() {
        String unitsStr = etUnits.getText().toString().trim();
        if (TextUtils.isEmpty(unitsStr)) {
            etUnits.setError("Enter units (1 - 1000)");
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number");
            return;
        }
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000");
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = getSelectedRebate();
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        dbHelper.updateBill(billId, month, units, totalCharges, rebate, finalCost);
        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));

        Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int getSelectedRebate() {
        int checkedId = rgRebate.getCheckedRadioButtonId();
        if (checkedId == R.id.rbDetail1) return 1;
        if (checkedId == R.id.rbDetail2) return 2;
        if (checkedId == R.id.rbDetail3) return 3;
        if (checkedId == R.id.rbDetail4) return 4;
        if (checkedId == R.id.rbDetail5) return 5;
        return 0;
    }
}
