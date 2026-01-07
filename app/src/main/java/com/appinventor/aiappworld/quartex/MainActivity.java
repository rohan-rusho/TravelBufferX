package com.appinventor.aiappworld.quartex;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTravelTime, editTextBufferPercent;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTravelBufferResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTravelTime = findViewById(R.id.editTextTravelTime);
        editTextBufferPercent = findViewById(R.id.editTextBufferPercent);
        btnCalculate = findViewById(R.id.btnCalculateStartTime);
        btnCopy = findViewById(R.id.btnCopyTravelBuffer);
        btnShare = findViewById(R.id.btnShareTravelBuffer);
        btnReset = findViewById(R.id.btnResetTravelBuffer);
        resultCard = findViewById(R.id.resultCardTravelBufferX);
        textTravelBufferResult = findViewById(R.id.textTravelBufferXResult);

        resultCard.setVisibility(View.VISIBLE);
        textTravelBufferResult.setText("Recommended start time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateRecommendedStartTime());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateRecommendedStartTime() {
        String travelStr = editTextTravelTime.getText().toString().trim();
        String bufferStr = editTextBufferPercent.getText().toString().trim();

        if (travelStr.isEmpty() || bufferStr.isEmpty()) {
            Toast.makeText(this, "Enter both travel time and buffer percent.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float travel = Float.parseFloat(travelStr);
            float buffer = Float.parseFloat(bufferStr);

            if (travel < 0 || buffer < 0) {
                resultText = "Values must be positive.";
            } else {
                float totalNeeded = travel * (1 + buffer / 100f);
                // Get current time
                Calendar cal = Calendar.getInstance();
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                String nowString = sdf.format(cal.getTime());
                // Compute recommended start time = now - totalNeeded min (or user can set target arrival time)
                cal.add(Calendar.MINUTE, (int) -totalNeeded);
                String recTime = sdf.format(cal.getTime());
                resultText = "Recommended Start Time: " + recTime +
                        "\n(Leave now and arrive with buffer, total travel+buffer: " +
                        String.format("%.2f", totalNeeded) + " min)";
            }

            textTravelBufferResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Recommended Start Time:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Recommended Start Time:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers for travel time and buffer.";
            textTravelBufferResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Recommended Start Time:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TravelBufferX Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Recommended Start Time:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextTravelTime.setText("");
        editTextBufferPercent.setText("");
        resultText = "";
        textTravelBufferResult.setText("Recommended start time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}