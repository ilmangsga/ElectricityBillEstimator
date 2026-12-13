package com.uitm.electricitybill;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;
import java.util.Locale;

public class BillAdapter extends ArrayAdapter<BillModel> {

    public BillAdapter(@NonNull Context context, @NonNull List<BillModel> bills) {
        super(context, 0, bills);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_bill, parent, false);
        }

        BillModel bill = getItem(position);
        TextView tvMonth = convertView.findViewById(R.id.tvItemMonth);
        TextView tvFinalCost = convertView.findViewById(R.id.tvItemFinalCost);

        if (bill != null) {
            tvMonth.setText(bill.getMonth());
            tvFinalCost.setText(String.format(Locale.US, "RM %.2f", bill.getFinalCost()));
        }

        return convertView;
    }
}
