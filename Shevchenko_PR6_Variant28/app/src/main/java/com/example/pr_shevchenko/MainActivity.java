package com.example.pr_shevchenko;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.snackbar.Snackbar;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText etLength;
    private EditText etWidth;
    private EditText etHeight;
    private TextView tvResult;
    private ConstraintLayout rootLayout;

    private double calculatedArea;
    private double calculatedLiters;

    private static final String STATE_AREA = "state_area";
    private static final String STATE_LITERS = "state_liters";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Находим элементы разметки по id.
        rootLayout = findViewById(R.id.mainRoot);
        etLength = findViewById(R.id.etLength);
        etWidth = findViewById(R.id.etWidth);
        etHeight = findViewById(R.id.etHeight);
        tvResult = findViewById(R.id.tvResult);

        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnNext = findViewById(R.id.btnNext);
        ImageView ivPaint = findViewById(R.id.ivPaint);

        // Проверяем каждое поле при потере фокуса.
        etLength.setOnFocusChangeListener((view, hasFocus) -> {
            if (!hasFocus) validateField(etLength, getString(R.string.label_length));
        });
        etWidth.setOnFocusChangeListener((view, hasFocus) -> {
            if (!hasFocus) validateField(etWidth, getString(R.string.label_width));
        });
        etHeight.setOnFocusChangeListener((view, hasFocus) -> {
            if (!hasFocus) validateField(etHeight, getString(R.string.label_height));
        });

        // Дополнительное событие: нажатие на иллюстрацию показывает подсказку.
        ivPaint.setOnClickListener(view ->
                Snackbar.make(rootLayout, R.string.paint_tip, Snackbar.LENGTH_LONG).show());

        // Рассчитываем площадь стен и необходимое количество краски.
        btnCalculate.setOnClickListener(view -> {
            if (calculate()) {
                tvResult.setText(getString(
                        R.string.result_main,
                        formatNumber(calculatedArea),
                        formatNumber(calculatedLiters)
                ));
            }
        });

        // Переходим на второй экран и передаём рассчитанные значения.
        btnNext.setOnClickListener(view -> {
            if (calculate()) {
                Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                intent.putExtra(SecondActivity.EXTRA_AREA, calculatedArea);
                intent.putExtra(SecondActivity.EXTRA_LITERS, calculatedLiters);
                startActivity(intent);
            }
        });

        // Восстанавливаем результат после пересоздания Activity.
        if (savedInstanceState != null) {
            calculatedArea = savedInstanceState.getDouble(STATE_AREA, 0.0);
            calculatedLiters = savedInstanceState.getDouble(STATE_LITERS, 0.0);
            if (calculatedArea > 0) {
                tvResult.setText(getString(
                        R.string.result_main,
                        formatNumber(calculatedArea),
                        formatNumber(calculatedLiters)
                ));
            }
        }
    }

    // Проверка отдельного поля при потере фокуса.
    private boolean validateField(EditText field, String fieldName) {
        String value = field.getText().toString().trim();
        if (value.isEmpty()) {
            field.setError(getString(R.string.error_required, fieldName));
            return false;
        }

        Double number = parseNumber(value);
        if (number == null) {
            field.setError(getString(R.string.error_number));
            return false;
        }
        if (number <= 0) {
            field.setError(getString(R.string.error_positive));
            return false;
        }

        field.setError(null);
        return true;
    }

    // Единый метод проверки всех значений и расчёта результата.
    private boolean calculate() {
        boolean lengthValid = validateField(etLength, getString(R.string.label_length));
        boolean widthValid = validateField(etWidth, getString(R.string.label_width));
        boolean heightValid = validateField(etHeight, getString(R.string.label_height));

        if (!lengthValid || !widthValid || !heightValid) {
            Snackbar.make(rootLayout, R.string.error_check_fields, Snackbar.LENGTH_LONG).show();
            return false;
        }

        Double length = parseNumber(etLength.getText().toString().trim());
        Double width = parseNumber(etWidth.getText().toString().trim());
        Double height = parseNumber(etHeight.getText().toString().trim());

        if (length == null || width == null || height == null) {
            Snackbar.make(rootLayout, R.string.error_number, Snackbar.LENGTH_LONG).show();
            return false;
        }

        // Площадь четырёх стен: 2 × (длина + ширина) × высота.
        calculatedArea = 2.0 * (length + width) * height;

        // По условию на каждый квадратный метр требуется 0,1 литра краски.
        calculatedLiters = calculatedArea * 0.1;
        return true;
    }

    // Поддерживаем ввод как с точкой, так и с десятичной запятой.
    private Double parseNumber(String value) {
        try {
            return Double.parseDouble(value.replace(',', '.'));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String formatNumber(double value) {
        return String.format(Locale.getDefault(), "%.2f", value);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putDouble(STATE_AREA, calculatedArea);
        outState.putDouble(STATE_LITERS, calculatedLiters);
        super.onSaveInstanceState(outState);
    }
}
