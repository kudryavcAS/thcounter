package com.example.thcounter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class GraphView extends View {

    private Paint axisPaint;
    private Paint asymptotePaint;
    private Paint curvePaint;
    private Paint pointPaint;
    private Paint textPaint;
    private Paint borderPaint;
    private Path curvePath;

    private boolean hasPoint = false;
    private double pointX = 0;
    private double pointY = 0;

    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setColor(Color.parseColor("#475569"));
        axisPaint.setStrokeWidth(3f);

        asymptotePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        asymptotePaint.setColor(Color.parseColor("#94A3B8"));
        asymptotePaint.setStrokeWidth(2f);
        asymptotePaint.setStyle(Paint.Style.STROKE);
        asymptotePaint.setPathEffect(new DashPathEffect(new float[]{14f, 10f}, 0));

        curvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        curvePaint.setColor(Color.parseColor("#2563EB"));
        curvePaint.setStrokeWidth(6f);
        curvePaint.setStyle(Paint.Style.STROKE);

        pointPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pointPaint.setColor(Color.parseColor("#DC2626"));
        pointPaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#334155"));
        textPaint.setTextSize(32f);

        borderPaint = new Paint();
        borderPaint.setColor(Color.parseColor("#CBD5E1"));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(3f);

        curvePath = new Path();
    }

    public void setPoint(double x, double y) {
        this.pointX = x;
        this.pointY = y;
        this.hasPoint = true;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;

        float scaleX = w / 10f;
        float scaleY = h / 3f;

        canvas.drawColor(Color.parseColor("#F8FAFC"));
        canvas.drawRect(0, 0, w, h, borderPaint);

        float yPlusOne = cy - scaleY;
        float yMinusOne = cy + scaleY;
        canvas.drawLine(0, yPlusOne, w, yPlusOne, asymptotePaint);
        canvas.drawLine(0, yMinusOne, w, yMinusOne, asymptotePaint);

        canvas.drawLine(0, cy, w, cy, axisPaint);
        canvas.drawLine(cx, 0, cx, h, axisPaint);

        canvas.drawText("X", w - 35f, cy - 12f, textPaint);
        canvas.drawText("Y", cx + 14f, 38f, textPaint);
        canvas.drawText("0", cx + 10f, cy + 34f, textPaint);
        canvas.drawText("1", cx + 12f, yPlusOne - 8f, textPaint);
        canvas.drawText("-1", cx + 12f, yMinusOne + 32f, textPaint);

        curvePath.reset();
        for (int px = 0; px <= w; px += 2) {
            double mathX = (px - cx) / scaleX;
            double mathY = Math.tanh(mathX);
            float py = (float) (cy - mathY * scaleY);
            if (px == 0) {
                curvePath.moveTo(px, py);
            } else {
                curvePath.lineTo(px, py);
            }
        }
        canvas.drawPath(curvePath, curvePaint);

        if (hasPoint) {
            double clampedX = Math.max(-4.8, Math.min(4.8, pointX));
            float dotX = (float) (cx + clampedX * scaleX);
            float dotY = (float) (cy - pointY * scaleY);
            canvas.drawCircle(dotX, dotY, 13f, pointPaint);
        }
    }
}