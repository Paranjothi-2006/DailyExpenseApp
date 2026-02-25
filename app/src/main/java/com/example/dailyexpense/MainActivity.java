package com.example.dailyexpense;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // UI Elements
    private EditText etAmount, etDescription;
    private Spinner spinnerCategory;
    private RadioGroup rgPaymentMode;
    private Button btnAddExpense, btnCall, btnSMS, btnEmail;
    private ListView lvExpenses;

    // Data
    private List<Expense> expenseList;
    private ExpenseAdapter adapter;

    // Accountant Contact Info
    private static final String ACCOUNTANT_PHONE = "9876543210";
    private static final String ACCOUNTANT_EMAIL = "accountant@company.com";

    // Permission Request Codes
    private static final int REQUEST_CALL_PERMISSION = 101;
    private static final int REQUEST_SMS_PERMISSION  = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupSpinner();
        setupListView();
        setupButtons();
    }

    private void initViews() {
        etAmount        = findViewById(R.id.etAmount);
        etDescription   = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        rgPaymentMode   = findViewById(R.id.rgPaymentMode);
        btnAddExpense   = findViewById(R.id.btnAddExpense);
        btnCall         = findViewById(R.id.btnCall);
        btnSMS          = findViewById(R.id.btnSMS);
        btnEmail        = findViewById(R.id.btnEmail);
        lvExpenses      = findViewById(R.id.lvExpenses);
    }

    private void setupSpinner() {
        String[] categories = {
                "Office Supplies",
                "Travel / Taxi",
                "Client Meeting",
                "Printing / Xerox",
                "Internet / Phone Bill"
        };
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);
    }

    private void setupListView() {
        expenseList = new ArrayList<>();
        adapter = new ExpenseAdapter(this, expenseList);
        lvExpenses.setAdapter(adapter);
    }

    private void setupButtons() {

        // Add Expense
        btnAddExpense.setOnClickListener(v -> {
            String amount      = etAmount.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String category    = spinnerCategory.getSelectedItem().toString();

            // Get selected payment mode
            int selectedId = rgPaymentMode.getCheckedRadioButtonId();
            RadioButton selectedRb = findViewById(selectedId);
            String paymentMode = selectedRb != null ? selectedRb.getText().toString() : "Cash";

            // Validation
            if (amount.isEmpty()) {
                etAmount.setError("Please enter amount");
                return;
            }
            if (description.isEmpty()) {
                etDescription.setError("Please enter description");
                return;
            }

            // Add to list
            Expense expense = new Expense(amount, description, category, paymentMode);
            expenseList.add(expense);
            adapter.notifyDataSetChanged();

            // Clear inputs
            etAmount.setText("");
            etDescription.setText("");
            rgPaymentMode.check(R.id.rbCash);
            spinnerCategory.setSelection(0);

            Toast.makeText(this, "Expense added successfully!", Toast.LENGTH_SHORT).show();
        });

        // Call Button
        btnCall.setOnClickListener(v -> showConfirmationDialog(
                "Confirm Call",
                "Do you want to call the accountant at " + ACCOUNTANT_PHONE + "?",
                () -> makeCall()
        ));

        // SMS Button
        btnSMS.setOnClickListener(v -> showConfirmationDialog(
                "Confirm SMS",
                "Do you want to send an SMS to the accountant at " + ACCOUNTANT_PHONE + "?",
                () -> sendSMS()
        ));

        // Email Button
        btnEmail.setOnClickListener(v -> showConfirmationDialog(
                "Confirm Email",
                "Do you want to send an email to " + ACCOUNTANT_EMAIL + "?",
                () -> sendEmail()
        ));
    }

    // ── Confirmation Dialog ─────────────────────────────────────────────────

    private void showConfirmationDialog(String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Yes", (dialog, which) -> onConfirm.run())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    // ── Telephony Actions ───────────────────────────────────────────────────

    private void makeCall() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
        } else {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + ACCOUNTANT_PHONE));
            startActivity(callIntent);
        }
    }

    private void sendSMS() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, REQUEST_SMS_PERMISSION);
        } else {
            try {
                String smsBody = buildExpenseSummary();
                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(ACCOUNTANT_PHONE, null, smsBody, null, null);
                Toast.makeText(this, "SMS sent successfully!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Failed to send SMS: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void sendEmail() {
        String subject = "Daily Expense Report";
        String body    = buildExpenseSummary();

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:" + ACCOUNTANT_EMAIL));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        try {
            startActivity(Intent.createChooser(emailIntent, "Send Email via..."));
        } catch (Exception e) {
            Toast.makeText(this, "No email client found!", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private String buildExpenseSummary() {
        if (expenseList.isEmpty()) {
            return "No expenses recorded yet.";
        }
        StringBuilder sb = new StringBuilder("Daily Expense Summary:\n\n");
        double total = 0;
        for (int i = 0; i < expenseList.size(); i++) {
            Expense e = expenseList.get(i);
            sb.append((i + 1)).append(". ")
                    .append(e.getDescription())
                    .append(" | ").append(e.getCategory())
                    .append(" | ").append(e.getPaymentMode())
                    .append(" | ₹").append(e.getAmount())
                    .append("\n");
            try { total += Double.parseDouble(e.getAmount()); } catch (NumberFormatException ignored) {}
        }
        sb.append("\nTotal: ₹").append(String.format("%.2f", total));
        return sb.toString();
    }

    // ── Permission Result ────────────────────────────────────────────────────

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (requestCode == REQUEST_CALL_PERMISSION) {
                makeCall();
            } else if (requestCode == REQUEST_SMS_PERMISSION) {
                sendSMS();
            }
        } else {
            Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show();
        }
    }
}