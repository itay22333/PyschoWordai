package com.example.pyschowordai;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

final class WeeklyProgressView extends View {
    private final int[] counts;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;

    WeeklyProgressView(Context context, int[] counts) {
        super(context);
        this.counts = counts.clone();
        density = getResources().getDisplayMetrics().density;
        setMinimumHeight((int) (180 * density));
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        StringBuilder description = new StringBuilder("מילים חדשות לפי שבוע, מהישן לחדש");
        for (int i = 0; i < counts.length; i++) description.append(", שבוע ").append(i + 1).append(": ").append(counts[i]);
        setContentDescription(description);
    }
    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int max = 1;
        for (int count : counts) max = Math.max(max, count);
        float baseline = getHeight() - 28 * density;
        float height = baseline - 28 * density;
        float width = getWidth() / (float) counts.length;
        paint.setColor(ScreenActivity.MUTED);
        canvas.drawLine(0, baseline, getWidth(), baseline, paint);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(13 * density);
        for (int i = 0; i < counts.length; i++) {
            float center = width * (i + 0.5f);
            float barTop = baseline - height * counts[i] / max;
            paint.setColor(ScreenActivity.BLUE);
            canvas.drawRoundRect(center - width * .26f, barTop,
                    center + width * .26f, baseline, 5 * density, 5 * density, paint);
            paint.setColor(ScreenActivity.INK);
            canvas.drawText(String.valueOf(counts[i]), center, barTop - 5 * density, paint);
            canvas.drawText(String.valueOf(i + 1), center, baseline + 19 * density, paint);
        }
    }
}
