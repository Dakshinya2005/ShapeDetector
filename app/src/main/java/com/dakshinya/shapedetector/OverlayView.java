package com.dakshinya.shapedetector;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import org.opencv.core.Point;
import org.opencv.core.Rect;

import java.util.ArrayList;
import java.util.List;

public class OverlayView extends View {

    private final Paint paint;
    private final List<Rect> rectangles = new ArrayList<>();

    public OverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint = new Paint();
        paint.setColor(Color.GREEN);
        paint.setStrokeWidth(6f);
        paint.setStyle(Paint.Style.STROKE);
    }

    public void setShapes(List<Rect> shapes) {
        rectangles.clear();
        rectangles.addAll(shapes);
        invalidate(); // Redraw overlay
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Rect rect : rectangles) {
            canvas.drawRect(
                    (float) rect.x,
                    (float) rect.y,
                    (float) (rect.x + rect.width),
                    (float) (rect.y + rect.height),
                    paint
            );
        }
    }
}
