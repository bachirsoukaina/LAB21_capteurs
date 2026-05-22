package com.example.lab21_capteurs.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.CornerPathEffect;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

import java.util.ArrayDeque;
import java.util.Deque;

public class WaveGraphView extends View {

    private static final int CAPACITY = 100;

    private final Deque<Float> dataBuffer = new ArrayDeque<>();

    private final Paint gridPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint curvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint   = new Paint(Paint.ANTI_ALIAS_FLAG);

    private String unitLabel = "";

    public WaveGraphView(Context context) {
        super(context);
        setWillNotDraw(false);

        gridPaint.setColor(Color.parseColor("#E0E0E0"));
        gridPaint.setStrokeWidth(2f);
        gridPaint.setStyle(Paint.Style.STROKE);

        curvePaint.setColor(Color.parseColor("#7C4DFF"));
        curvePaint.setStrokeWidth(5f);
        curvePaint.setStyle(Paint.Style.STROKE);
        curvePaint.setPathEffect(new CornerPathEffect(10f));

        fillPaint.setStyle(Paint.Style.FILL);

        labelPaint.setTextSize(26f);

        dotPaint.setColor(Color.parseColor("#7C4DFF"));
        dotPaint.setStyle(Paint.Style.FILL);
    }

    public void setUnitLabel(String unit) {
        this.unitLabel = unit == null ? "" : unit;
    }

    public void push(float sample) {
        if (dataBuffer.size() >= CAPACITY) {
            dataBuffer.pollFirst();
        }
        dataBuffer.addLast(sample);
        invalidate();
    }

    public void clearData() {
        dataBuffer.clear();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();

        int padL = 55, padR = 20, padT = 35, padB = 45;

        // fond blanc arrondi simulé
        Paint bg = new Paint();
        bg.setColor(Color.WHITE);
        canvas.drawRect(0, 0, w, h, bg);

        // grille horizontale (4 lignes)
        gridPaint.setColor(Color.parseColor("#EEEEEE"));
        float drawH = h - padT - padB;
        for (int i = 1; i <= 3; i++) {
            float gy = padT + drawH * i / 4f;
            canvas.drawLine(padL, gy, w - padR, gy, gridPaint);
        }

        // axes
        gridPaint.setColor(Color.parseColor("#BDBDBD"));
        canvas.drawLine(padL, padT, padL, h - padB, gridPaint);
        canvas.drawLine(padL, h - padB, w - padR, h - padB, gridPaint);

        if (dataBuffer.size() < 2) {
            labelPaint.setColor(Color.parseColor("#BDBDBD"));
            canvas.drawText("En attente des donnees...", padL + 12, h / 2f, labelPaint);
            return;
        }

        Float[] arr = dataBuffer.toArray(new Float[0]);

        float minVal = arr[0], maxVal = arr[0];
        for (float v : arr) {
            if (v < minVal) minVal = v;
            if (v > maxVal) maxVal = v;
        }
        if (maxVal == minVal) maxVal = minVal + 1f;

        float drawW = w - padL - padR;
        float step  = drawW / (CAPACITY - 1f);

        // dégradé de remplissage
        fillPaint.setShader(new LinearGradient(
                0, padT, 0, h - padB,
                Color.parseColor("#997C4DFF"),
                Color.parseColor("#007C4DFF"),
                Shader.TileMode.CLAMP));

        Path curvePath = new Path();
        Path fillPath  = new Path();

        float lastX = 0, lastY = 0;

        for (int i = 0; i < arr.length; i++) {
            float x = padL + i * step;
            float norm = (arr[i] - minVal) / (maxVal - minVal);
            float y = (h - padB) - norm * drawH;

            if (i == 0) {
                curvePath.moveTo(x, y);
                fillPath.moveTo(x, h - padB);
                fillPath.lineTo(x, y);
            } else {
                curvePath.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
            lastX = x;
            lastY = y;
        }

        fillPath.lineTo(lastX, h - padB);
        fillPath.close();

        canvas.drawPath(fillPath, fillPaint);
        canvas.drawPath(curvePath, curvePaint);

        // point actuel
        canvas.drawCircle(lastX, lastY, 8f, dotPaint);

        // labels min / max
        labelPaint.setColor(Color.parseColor("#7C4DFF"));
        canvas.drawText(
                String.format("Max: %.2f %s", maxVal, unitLabel),
                padL + 8, padT + 26, labelPaint);

        labelPaint.setColor(Color.parseColor("#9E9E9E"));
        canvas.drawText(
                String.format("Min: %.2f %s", minVal, unitLabel),
                padL + 8, h - padB - 8, labelPaint);
    }
}