package com.example.pr_shevchenko;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

public class SecondActivity extends AppCompatActivity {

    public static final String EXTRA_AREA = "extra_area";
    public static final String EXTRA_LITERS = "extra_liters";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        ConstraintLayout rootLayout = findViewById(R.id.secondRoot);
        TextView tvArea = findViewById(R.id.tvArea);
        TextView tvLiters = findViewById(R.id.tvLiters);
        Button btnBack = findViewById(R.id.btnBack);

        // Получаем площадь стен и количество краски из Intent.
        double area = getIntent().getDoubleExtra(EXTRA_AREA, 0.0);
        double liters = getIntent().getDoubleExtra(EXTRA_LITERS, 0.0);

        tvArea.setText(getString(R.string.result_area, formatNumber(area)));
        int roundedLiters = (int) Math.ceil(liters);
        String exactAmount = getString(R.string.result_liters_exact, formatNumber(liters));
        String roundedAmount = getResources().getQuantityString(
                R.plurals.paint_liters,
                roundedLiters,
                roundedLiters
        );
        tvLiters.setText(exactAmount + "\\n" + roundedAmount);

        // Возвращаемся на первый экран без создания новой Activity.
        btnBack.setOnClickListener(view -> finish());

        if (area <= 0 || liters <= 0) {
            Snackbar.make(rootLayout, R.string.error_received_data, Snackbar.LENGTH_LONG).show();
        }
    }

    private String formatNumber(double value) {
        return String.format(Locale.getDefault(), "%.2f", value);
    }
}
