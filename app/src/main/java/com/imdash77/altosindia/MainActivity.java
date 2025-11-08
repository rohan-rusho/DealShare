package com.imdash77.altosindia;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText inputOriginalPrice, inputDiscount, inputBuyers;
    private CardView resultCardDealShare;
    private TextView textDealShareResult;
    private AppCompatButton btnCalculateDealShare, btnCopyDealShare, btnShareDealShare, btnResetDealShare;
    private final DecimalFormat df = new DecimalFormat("#0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputOriginalPrice = findViewById(R.id.inputOriginalPrice);
        inputDiscount = findViewById(R.id.inputDiscount);
        inputBuyers = findViewById(R.id.inputBuyers);

        resultCardDealShare = findViewById(R.id.resultCardDealShare);
        textDealShareResult = findViewById(R.id.textDealShareResult);

        btnCalculateDealShare = findViewById(R.id.btnCalculateDealShare);
        btnCopyDealShare = findViewById(R.id.btnCopyDealShare);
        btnShareDealShare = findViewById(R.id.btnShareDealShare);
        btnResetDealShare = findViewById(R.id.btnResetDealShare);

        btnCalculateDealShare.setOnClickListener(v -> calculateDealShare());
        btnCopyDealShare.setOnClickListener(v -> copyResultToClipboard());
        btnShareDealShare.setOnClickListener(v -> shareResult());
        btnResetDealShare.setOnClickListener(v -> resetForm());
    }

    private void calculateDealShare() {
        String origStr = inputOriginalPrice.getText().toString().trim();
        String discStr = inputDiscount.getText().toString().trim();
        String buyersStr = inputBuyers.getText().toString().trim();

        boolean hasError = false;

        if (TextUtils.isEmpty(origStr)) {
            inputOriginalPrice.setError("Enter original price");
            hasError = true;
        }
        if (TextUtils.isEmpty(discStr)) {
            inputDiscount.setError("Enter discount (%)");
            hasError = true;
        }
        if (TextUtils.isEmpty(buyersStr)) {
            inputBuyers.setError("Enter number of buyers");
            hasError = true;
        }
        if (hasError) return;

        double originalPrice;
        double discount;
        int buyers;

        try {
            originalPrice = Double.parseDouble(origStr);
            if (originalPrice <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            inputOriginalPrice.setError("Enter valid price (> 0)");
            return;
        }

        try {
            discount = Double.parseDouble(discStr);
            if (discount < 0 || discount > 100) throw new NumberFormatException();
        } catch (Exception e) {
            inputDiscount.setError("Enter discount (0-100)");
            return;
        }

        try {
            buyers = Integer.parseInt(buyersStr);
            if (buyers <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            inputBuyers.setError("Buyers must be 1 or more");
            return;
        }

        double savings = originalPrice * (discount / 100.0);
        double finalPrice = originalPrice - savings;
        double perPerson = finalPrice / buyers;

        String result = "Final per person: " + df.format(perPerson) +
                "\nYou save: " + df.format(savings) + " (" + df.format(discount) + "% off, shared)";
        textDealShareResult.setText(result);

        resultCardDealShare.setVisibility(View.VISIBLE);
        btnCopyDealShare.setVisibility(View.VISIBLE);
        btnShareDealShare.setVisibility(View.VISIBLE);
    }

    private void copyResultToClipboard() {
        String result = textDealShareResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DealShare Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textDealShareResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "DealShare split:\n" + result);
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        inputOriginalPrice.setText("");
        inputDiscount.setText("");
        inputBuyers.setText("");
        resultCardDealShare.setVisibility(View.GONE);
        btnCopyDealShare.setVisibility(View.GONE);
        btnShareDealShare.setVisibility(View.GONE);
    }
}