package com.example.dailyexpense;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class ExpenseAdapter extends ArrayAdapter<Expense> {

    public ExpenseAdapter(Context context, List<Expense> expenses) {
        super(context, R.layout.expense_item, expenses);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.expense_item, parent, false);
        }

        Expense expense = getItem(position);

        TextView tvDesc    = convertView.findViewById(R.id.tvItemDescription);
        TextView tvCat     = convertView.findViewById(R.id.tvItemCategory);
        TextView tvPayment = convertView.findViewById(R.id.tvItemPayment);
        TextView tvAmount  = convertView.findViewById(R.id.tvItemAmount);

        tvDesc.setText(expense.getDescription());
        tvCat.setText("Category: " + expense.getCategory());
        tvPayment.setText("Payment: " + expense.getPaymentMode());
        tvAmount.setText("₹" + expense.getAmount());

        return convertView;
    }
}