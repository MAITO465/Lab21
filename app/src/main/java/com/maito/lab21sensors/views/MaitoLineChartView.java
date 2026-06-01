package com.maito.lab21sensors.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class MaitoLineChartView extends View {

    private final List<Float> values = new ArrayList<>();
    private final int maxPoints = 80;

    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public MaitoLineChartView(Context context) {
        super(context);

        axisPaint.setColor(Color.parseColor("#424242"));
        axisPaint.setStrokeWidth(4);

        linePaint.setColor(Color.parseColor("#00E5FF")); // accent_cyan
        linePaint.setStrokeWidth(8);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        linePaint.setStrokeCap(Paint.Cap.ROUND);

        textPaint.setColor(Color.parseColor("#9E9E9E")); // text_secondary
        textPaint.setTextSize(36);
    }

    public void addValue(float value) {
        if (values.size() >= maxPoints) {
            values.remove(0);
        }
        values.add(value);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // Axes
        canvas.drawLine(60, height - 60, width - 20, height - 60, axisPaint);
        canvas.drawLine(60, 20, 60, height - 60, axisPaint);

        if (values.size() < 2) {
            canvas.drawText("Analyse des données...", 80, height / 2f, textPaint);
            return;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;

        for (float value : values) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        if (max == min) max = min + 1;

        Path path = new Path();
        Path fillPath = new Path();

        float startX = 60;
        float startY = 0;

        for (int i = 0; i < values.size(); i++) {
            float x = 60 + i * ((width - 80f) / (maxPoints - 1));
            float normalizedValue = (values.get(i) - min) / (max - min);
            float y = height - 60 - normalizedValue * (height - 100);

            if (i == 0) {
                path.moveTo(x, y);
                fillPath.moveTo(x, height - 60);
                fillPath.lineTo(x, y);
                startX = x;
                startY = y;
            } else {
                path.lineTo(x, y);
                fillPath.lineTo(x, y);
            }

            if (i == values.size() - 1) {
                fillPath.lineTo(x, height - 60);
                fillPath.close();
            }
        }

        // Gradient Fill
        LinearGradient gradient = new LinearGradient(0, 0, 0, height, 
            Color.parseColor("#6600E5FF"), Color.TRANSPARENT, Shader.TileMode.CLAMP);
        fillPaint.setShader(gradient);
        
        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(path, linePaint);
        canvas.drawText(String.format("Min: %.1f | Max: %.1f", min, max), 80, 50, textPaint);
    }
}
