package com.example.activities;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PieChartView extends View {

    private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rectF = new RectF();
    
    private List<Double> dataValues = new ArrayList<>();
    private final List<Integer> colors = new ArrayList<>();
    private double totalAmount = 0.0;
    private boolean isDemoMode = false;

    private static final int[] PRESET_COLORS = {
            Color.parseColor("#6200EE"), // Indigo/Primary
            Color.parseColor("#00B0FF"), // Electric Blue
            Color.parseColor("#00E676"), // Bright Green
            Color.parseColor("#FF3D00"), // Red Orange
            Color.parseColor("#FFEA00"), // Yellow Gold
            Color.parseColor("#D500F9"), // Neon Purple
            Color.parseColor("#FF4081")  // Hot Pink
    };

    public PieChartView(Context context) {
        super(context);
        init();
    }

    public PieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public PieChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Enable software rendering fallback if hardware acceleration has precision issues with arc strokes
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);

        // Configure Arc paints
        arcPaint.setStyle(Paint.Style.STROKE);
        arcPaint.setStrokeCap(Paint.Cap.ROUND); // Smooth round caps for sectors

        // Configure background ring paint
        bgRingPaint.setStyle(Paint.Style.STROKE);
        bgRingPaint.setColor(Color.parseColor("#F5F5F7")); // Warm light gray background ring

        // Configure text paints for center text
        textPaint.setColor(Color.parseColor("#1D1D1F"));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);

        labelPaint.setColor(Color.parseColor("#86868B"));
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setFakeBoldText(true);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        int size;
        if (widthMode == MeasureSpec.EXACTLY && heightMode == MeasureSpec.EXACTLY) {
            size = Math.min(widthSize, heightSize);
        } else if (widthMode == MeasureSpec.EXACTLY) {
            size = widthSize;
        } else if (heightMode == MeasureSpec.EXACTLY) {
            size = heightSize;
        } else {
            size = 500; // default standard size in pixels
        }

        setMeasuredDimension(size, size);
    }

    public void setData(List<Double> values) {
        this.dataValues = values;
        this.colors.clear();
        this.totalAmount = 0.0;

        if (values != null) {
            for (int i = 0; i < values.size(); i++) {
                colors.add(PRESET_COLORS[i % PRESET_COLORS.length]);
                totalAmount += values.get(i);
            }
        }
        invalidate(); // Redraw chart
    }

    public void setDemoMode(boolean demo) {
        this.isDemoMode = demo;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int size = getWidth();
        float center = size / 2f;
        
        // Dynamic stroke width proportional to size
        float strokeWidth = size * 0.15f; 
        float radius = (size - strokeWidth) / 2f - 16f; // spacing padding

        rectF.set(center - radius, center - radius, center + radius, center + radius);

        // Configure paints dynamically based on size
        arcPaint.setStrokeWidth(strokeWidth);
        bgRingPaint.setStrokeWidth(strokeWidth);
        textPaint.setTextSize(size * 0.10f);
        labelPaint.setTextSize(size * 0.045f);

        // 1. Draw beautiful background grey ring
        canvas.drawCircle(center, center, radius, bgRingPaint);

        double total = 0;
        for (double val : dataValues) {
            total += val;
        }

        // 2. Draw colored segments
        if (total > 0) {
            float startAngle = -90f; // Start from top
            
            // If only one segment exists, draw a full 360 ring
            if (dataValues.size() == 1) {
                arcPaint.setColor(colors.get(0));
                canvas.drawArc(rectF, 0, 360, false, arcPaint);
            } else {
                for (int i = 0; i < dataValues.size(); i++) {
                    double val = dataValues.get(i);
                    float sweepAngle = (float) ((val / total) * 360.0);
                    
                    if (sweepAngle > 0) {
                        arcPaint.setColor(colors.get(i));
                        // Draw segment with a tiny gap for a premium split-arc style
                        float gapAngle = 3f; // 3 degrees gap
                        if (sweepAngle > gapAngle) {
                            canvas.drawArc(rectF, startAngle + gapAngle / 2f, sweepAngle - gapAngle, false, arcPaint);
                        } else {
                            canvas.drawArc(rectF, startAngle, sweepAngle, false, arcPaint);
                        }
                    }
                    startAngle += sweepAngle;
                }
            }
        }

        // 3. Draw elegant center text (Summary label + bold expense total)
        if (isDemoMode) {
            canvas.drawText("DEMO BREAKDOWN", center, center - (size * 0.03f), labelPaint);
            canvas.drawText("$800.00", center, center + (size * 0.07f), textPaint);
        } else {
            canvas.drawText("TOTAL EXPENSE", center, center - (size * 0.03f), labelPaint);
            String formattedTotal = String.format(Locale.US, "$%.2f", totalAmount);
            canvas.drawText(formattedTotal, center, center + (size * 0.07f), textPaint);
        }
    }

    public int getColorForIndex(int index) {
        return PRESET_COLORS[index % PRESET_COLORS.length];
    }
}
