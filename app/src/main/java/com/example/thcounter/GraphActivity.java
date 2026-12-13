package com.example.thcounter;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class GraphActivity extends AppCompatActivity {

    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_graph);

        GraphView graphView = findViewById(R.id.graphView);
        TextView tvPointInfo = findViewById(R.id.tvPointInfo);
        Button btnBack = findViewById(R.id.btnBackFromGraph);

        boolean hasPoint = getIntent().getBooleanExtra("HAS_POINT", false);
        if (hasPoint) {
            double x = getIntent().getDoubleExtra("EXTRA_X", 0);
            double y = getIntent().getDoubleExtra("EXTRA_Y", 0);
            graphView.setPoint(x, y);
            tvPointInfo.setText(String.format(Locale.US, "Точка на графике: x = %.4f, th(x) = %.4f", x, y));
        }

        btnBack.setOnClickListener(v -> finish());

        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();
                if (Math.abs(diffX) > Math.abs(diffY) && diffX > 150 && Math.abs(velocityX) > 150) {
                    finish();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        gestureDetector.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
    }
}