package com.example.digitalaudiometer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import java.util.LinkedHashMap;
import java.util.Map;

public class AudiogramCanvasView extends View {

    private static final int[] FREQS = {250, 500, 1000, 2000, 4000, 8000};
    private static final int[] DB_LEVELS = {0, 20, 40, 60, 80, 100};

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rightLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint leftLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private Map<Integer, Integer> rightThresholds = new LinkedHashMap<>();
    private Map<Integer, Integer> leftThresholds = new LinkedHashMap<>();

    public AudiogramCanvasView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initPaints();
    }

    private void initPaints() {
        gridPaint.setColor(Color.parseColor("#CBD5E1"));
        gridPaint.setStrokeWidth(2f);

        labelPaint.setColor(Color.parseColor("#1E293B"));
        labelPaint.setTextSize(28f);

        rightLinePaint.setColor(Color.parseColor("#DC2626"));
        rightLinePaint.setStrokeWidth(5f);
        rightLinePaint.setStyle(Paint.Style.STROKE);

        leftLinePaint.setColor(Color.parseColor("#2563EB"));
        leftLinePaint.setStrokeWidth(5f);
        leftLinePaint.setStyle(Paint.Style.STROKE);
    }

    public void setThresholds(Map<Integer, Integer> rightMap, Map<Integer, Integer> leftMap) {
        if (rightMap != null) this.rightThresholds = rightMap;
        if (leftMap != null) this.leftThresholds = leftMap;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float padLeft = 110f;
        float padRight = 50f;
        float padTop = 50f;
        float padBottom = 80f;

        float width = getWidth() - padLeft - padRight;
        float height = getHeight() - padTop - padBottom;

        for (int db : DB_LEVELS) {
            float y = padTop + (db / 100f) * height;
            canvas.drawLine(padLeft, y, padLeft + width, y, gridPaint);
            canvas.drawText(db + " dB", 12f, y + 10f, labelPaint);
        }

        float stepX = width / (FREQS.length - 1);
        for (int i = 0; i < FREQS.length; i++) {
            float x = padLeft + i * stepX;
            canvas.drawLine(x, padTop, x, padTop + height, gridPaint);
            canvas.drawText(FREQS[i] + "Hz", x - 40f, padTop + height + 45f, labelPaint);
        }

        drawEarCurve(canvas, rightThresholds, rightLinePaint, true, padLeft, padTop, stepX, height);
        drawEarCurve(canvas, leftThresholds, leftLinePaint, false, padLeft, padTop, stepX, height);
    }

    private void drawEarCurve(Canvas canvas, Map<Integer, Integer> map, Paint paint,
                              boolean isRight, float padLeft, float padTop, float stepX, float height) {
        if (map == null || map.isEmpty()) return;

        float prevX = -1;
        float prevY = -1;

        for (int i = 0; i < FREQS.length; i++) {
            int f = FREQS[i];
            if (!map.containsKey(f)) continue;
            int hl = map.get(f);

            float x = padLeft + i * stepX;
            float y = padTop + (hl / 100f) * height;

            if (prevX >= 0) {
                canvas.drawLine(prevX, prevY, x, y, paint);
            }

            if (isRight) {
                canvas.drawCircle(x, y, 11f, paint);
            } else {
                canvas.drawLine(x - 10f, y - 10f, x + 10f, y + 10f, paint);
                canvas.drawLine(x - 10f, y + 10f, x + 10f, y - 10f, paint);
            }
            prevX = x;
            prevY = y;
        }
    }
}
