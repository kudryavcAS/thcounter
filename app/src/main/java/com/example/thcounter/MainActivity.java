package com.example.thcounter;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final ArrayList<String> historyList = new ArrayList<>();

    private RadioGroup rgMode;
    private RadioButton rbFraction;
    private EditText etArgA;
    private EditText etArgB;
    private CheckBox cbOnlyPositive;
    private Spinner spPrecision;
    private TextView tvResult;

    private GestureDetector swipeDetector;
    private GestureDetector doubleTapDetector;

    private boolean hasResult = false;
    private double lastX = 0;
    private double lastY = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rgMode = findViewById(R.id.rgMode);
        rbFraction = findViewById(R.id.rbFraction);
        etArgA = findViewById(R.id.etArgA);
        etArgB = findViewById(R.id.etArgB);
        cbOnlyPositive = findViewById(R.id.cbOnlyPositive);
        spPrecision = findViewById(R.id.spPrecision);
        tvResult = findViewById(R.id.tvResult);

        Button btnCalculate = findViewById(R.id.btnCalculate);
        Button btnClear = findViewById(R.id.btnClear);
        Button btnGraph = findViewById(R.id.btnGraph);
        Button btnHistory = findViewById(R.id.btnHistory);

        String[] precisions = {"2 знака", "4 знака", "6 знаков", "Без округления"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                precisions
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPrecision.setAdapter(spinnerAdapter);
        spPrecision.setSelection(1);

        rgMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbFraction) {
                etArgA.setHint("Введите числитель a");
                etArgB.setVisibility(View.VISIBLE);
            } else {
                etArgA.setHint("Введите значение x");
                etArgB.setVisibility(View.GONE);
                etArgB.setText("");
            }
        });

        btnCalculate.setOnClickListener(v -> calculate());
        btnClear.setOnClickListener(v -> clearFields());
        btnGraph.setOnClickListener(v -> openGraphActivity());
        btnHistory.setOnClickListener(v -> openHistoryActivity());

        swipeDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();
                if (Math.abs(diffX) > Math.abs(diffY) && Math.abs(diffX) > 150 && Math.abs(velocityX) > 150) {
                    if (diffX < 0) {
                        openGraphActivity();
                    } else {
                        openHistoryActivity();
                    }
                    return true;
                }
                return false;
            }
        });

        doubleTapDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                clearFields();
                return true;
            }
        });

        tvResult.setOnTouchListener((v, event) -> doubleTapDetector.onTouchEvent(event));
    }

    private void calculate() {
        String strA = etArgA.getText().toString().trim();
        if (TextUtils.isEmpty(strA)) {
            showError("Ошибка: введите аргумент!");
            return;
        }

        double x;
        String expression;

        try {
            double a = Double.parseDouble(strA);

            if (rbFraction.isChecked()) {
                String strB = etArgB.getText().toString().trim();
                if (TextUtils.isEmpty(strB)) {
                    showError("Ошибка: введите знаменатель b!");
                    return;
                }
                double b = Double.parseDouble(strB);

                if (b == 0.0) {
                    showError("Ошибка: деление на 0 недопустимо!");
                    return;
                }

                x = a / b;
                expression = "th(" + strA + " / " + strB + ")";
            } else {
                x = a;
                expression = "th(" + strA + ")";
            }
        } catch (NumberFormatException e) {
            showError("Ошибка: некорректный формат числа!");
            return;
        }

        if (cbOnlyPositive.isChecked() && x <= 0) {
            showError("Ошибка: ввод 0 или отрицательных чисел недопустим!");
            return;
        }

        double result = Math.tanh(x);

        String formattedResult;
        switch (spPrecision.getSelectedItemPosition()) {
            case 0:
                formattedResult = String.format(Locale.US, "%.2f", result);
                break;
            case 1:
                formattedResult = String.format(Locale.US, "%.4f", result);
                break;
            case 2:
                formattedResult = String.format(Locale.US, "%.6f", result);
                break;
            default:
                formattedResult = String.valueOf(result);
                break;
        }

        String fullAnswer = expression + " = " + formattedResult;
        tvResult.setTextColor(Color.parseColor("#1E293B"));
        tvResult.setText(fullAnswer);

        Animation anim = AnimationUtils.loadAnimation(this, R.anim.result_appear);
        tvResult.startAnimation(anim);

        lastX = x;
        lastY = result;
        hasResult = true;
        historyList.add(0, fullAnswer);
    }

    private void showError(String message) {
        hasResult = false;
        tvResult.setTextColor(Color.parseColor("#DC2626"));
        tvResult.setText(message);

        Animation anim = AnimationUtils.loadAnimation(this, R.anim.result_appear);
        tvResult.startAnimation(anim);

        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void clearFields() {
        etArgA.setText("");
        etArgB.setText("");
        hasResult = false;
        tvResult.setTextColor(Color.parseColor("#1E293B"));
        tvResult.setText("Результат появится здесь");
        Toast.makeText(this, "Поля очищены", Toast.LENGTH_SHORT).show();
    }

    private void openGraphActivity() {
        Intent intent = new Intent(MainActivity.this, GraphActivity.class);
        intent.putExtra("HAS_POINT", hasResult);
        intent.putExtra("EXTRA_X", lastX);
        intent.putExtra("EXTRA_Y", lastY);
        startActivity(intent);
    }

    private void openHistoryActivity() {
        Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
        startActivity(intent);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        swipeDetector.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }
}