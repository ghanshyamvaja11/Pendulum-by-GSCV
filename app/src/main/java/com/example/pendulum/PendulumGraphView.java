package com.example.pendulum;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;

public class PendulumGraphView extends View {

    private final ArrayList<Double> data = new ArrayList<>();
    private final Paint linePaint = new Paint();
    private final Paint axisPaint = new Paint();

    public PendulumGraphView(Context context, AttributeSet attrs) {
        super(context, attrs);

        linePaint.setColor(Color.GREEN);
        linePaint.setStrokeWidth(4f);
        linePaint.setAntiAlias(true);

        axisPaint.setColor(Color.GRAY);
        axisPaint.setStrokeWidth(2f);
    }

    public void addPoint(double value) {
        if (data.size() > 300) data.remove(0);
        data.add(value);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();

        // Draw center axis
        canvas.drawLine(0, h / 2f, w, h / 2f, axisPaint);

        if (data.size() < 2) return;

        double max = 10; // degrees
        float dx = (float) w / (data.size() - 1);

        for (int i = 0; i < data.size() - 1; i++) {
            float x1 = i * dx;
            float x2 = (i + 1) * dx;

            float y1 = (float) (h / 2f - (data.get(i) / max) * h / 2f);
            float y2 = (float) (h / 2f - (data.get(i + 1) / max) * h / 2f);

            canvas.drawLine(x1, y1, x2, y2, linePaint);
        }
    }
}