package com.example.thcounter;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        ListView lvHistory = findViewById(R.id.lvHistory);
        Button btnClearHistory = findViewById(R.id.btnClearHistory);
        Button btnBack = findViewById(R.id.btnBackFromHistory);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                MainActivity.historyList
        );
        lvHistory.setAdapter(adapter);

        lvHistory.setOnItemClickListener((parent, view, position, id) -> {
            String item = MainActivity.historyList.get(position);
            Toast.makeText(this, "Вычисление: " + item, Toast.LENGTH_SHORT).show();
        });

        btnClearHistory.setOnClickListener(v -> {
            MainActivity.historyList.clear();
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "История очищена", Toast.LENGTH_SHORT).show();
        });

        btnBack.setOnClickListener(v -> finish());

        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();
                if (Math.abs(diffX) > Math.abs(diffY) && diffX < -150 && Math.abs(velocityX) > 150) {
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