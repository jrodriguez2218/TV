package io.freemytv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
final class DreamView extends View {
    private static final Locale ES = new Locale("es", "ES");
    private final float baseDetailTextSize;
    private String clock;
    private float clockBaseline;
    private final Paint clockPaint;
    private float clockWidth;
    private String date;
    private float dateBaseline;
    private final Paint detailPaint;
    private int h;
    private final Handler handler;
    private final RectF hud;
    private final Paint imagePaint;
    private final RectF imageRect;
    private float k;
    private boolean running;
    private final RectF screen;
    private final Paint scrim;
    private float textX;
    private final Runnable tick;
    private int w;

    DreamView(Context context) {
        super(context);
        this.handler = new Handler(Looper.getMainLooper());
        this.screen = new RectF();
        this.imageRect = new RectF();
        this.hud = new RectF();
        this.imagePaint = new Paint(7);
        Paint paint = new Paint(1);
        this.scrim = paint;
        Paint paint2 = new Paint(131);
        this.clockPaint = paint2;
        Paint paint3 = new Paint(1);
        this.detailPaint = paint3;
        this.baseDetailTextSize = paint3.getTextSize();
        this.clock = "";
        this.date = "";
        this.k = 1.0f;
        this.tick = new Runnable() { // from class: io.freemytv.DreamView.1
            @Override // java.lang.Runnable
            public void run() {
                if (DreamView.this.running) {
                    DreamView.this.updateClock();
                    DreamView.this.invalidate();
                    DreamView.this.handler.postDelayed(this, 60040 - (System.currentTimeMillis() % 60000));
                }
            }
        };
        setLayerType(Ui.LEGACY ? 0 : 2, null);
        paint.setColor(369098752);
        paint2.setTextAlign(Paint.Align.RIGHT);
        paint3.setStrokeCap(Paint.Cap.ROUND);
        paint3.setStyle(Paint.Style.STROKE);
    }

    private void drawTracked(Canvas canvas, String str, float f, float f2, float f3) {
        float fMeasureText = f - (this.detailPaint.measureText(str) + (Math.max(0, str.length() - 1) * f3));
        int i = 0;
        while (i < str.length()) {
            int i2 = i + 1;
            Canvas canvas2 = canvas;
            canvas2.drawText(str, i, i2, fMeasureText, f2, this.detailPaint);
            fMeasureText += this.detailPaint.measureText(str, i, i2) + f3;
            canvas = canvas2;
            i = i2;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateClock() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        this.clock = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(jCurrentTimeMillis));
        Locale locale = ES;
        this.date = new SimpleDateFormat("EEEE, d 'de' MMMM", locale).format(new Date(jCurrentTimeMillis)).toUpperCase(locale);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Bitmap bitmapScreensaver = Wallpaper.screensaver(getContext());
        canvas.drawColor(-16249575);
        Wallpaper.cover(canvas, bitmapScreensaver, this.screen, this.imageRect, this.imagePaint);
        canvas.drawRect(this.screen, this.scrim);
        if (this.clock.isEmpty()) {
            return;
        }
        float f = this.k;
        float f2 = this.textX;
        float f3 = f2 - this.clockWidth;
        this.detailPaint.setStrokeWidth(2.0f * f);
        this.detailPaint.setColor(-1073757090);
        float f4 = f3 - (38.0f * f);
        float f5 = this.clockBaseline;
        float f6 = f * 112.0f;
        float f7 = f * 18.0f;
        canvas.drawLine(f4, f5 - f6, f3 + f7, f5 - f6, this.detailPaint);
        float f8 = this.clockBaseline;
        canvas.drawLine(f4, f8 - f6, f4, f8 - (62.0f * f), this.detailPaint);
        float f9 = this.clockBaseline;
        float f10 = f2 + f7;
        canvas.drawLine(f2 - (10.0f * f), f9 - f6, f10, f9 - f6, this.detailPaint);
        this.detailPaint.setColor(-385921096);
        float f11 = this.clockBaseline;
        canvas.drawLine(f10, f11 - f6, f10, f11 - (50.0f * f), this.detailPaint);
        this.detailPaint.setStyle(Paint.Style.FILL);
        this.detailPaint.setColor(-39484);
        canvas.drawCircle(f10, this.clockBaseline - f6, 4.0f * f, this.detailPaint);
        this.detailPaint.setStyle(Paint.Style.STROKE);
        this.detailPaint.setColor(-268449175);
        float f12 = this.clockBaseline - (34.0f * f);
        float f13 = f3 - (150.0f * f);
        float f14 = f3 - (76.0f * f);
        canvas.drawLine(f13, f12, f14, f12, this.detailPaint);
        canvas.drawLine(f14, f12, f3 - (42.0f * f), this.clockBaseline - (68.0f * f), this.detailPaint);
        float f15 = 8.0f * f;
        this.hud.set(f3 - (166.0f * f), f12 - f15, f13, f12 + f15);
        canvas.drawRect(this.hud, this.detailPaint);
        this.detailPaint.setStyle(Paint.Style.FILL);
        canvas.drawText(this.clock, f2, this.clockBaseline, this.clockPaint);
        this.detailPaint.setColor(-420808705);
        this.detailPaint.setStyle(Paint.Style.FILL);
        drawTracked(canvas, this.date, f2, this.dateBaseline, f * 6.0f);
        this.detailPaint.setStyle(Paint.Style.STROKE);
        this.detailPaint.setStrokeWidth(1.5f * f);
        this.detailPaint.setColor(-1073757090);
        float f16 = this.dateBaseline + (20.0f * f);
        canvas.drawLine(f2 - this.clockWidth, f16, f2, f16, this.detailPaint);
        this.detailPaint.setStyle(Paint.Style.FILL);
        this.detailPaint.setColor(-39484);
        canvas.drawCircle(f2, f16, f * 3.0f, this.detailPaint);
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        this.w = i;
        this.h = i2;
        this.k = Math.min(i / 1920.0f, i2 / 1080.0f);
        this.screen.set(0.0f, 0.0f, this.w, this.h);
        this.clockPaint.setTypeface(Ui.thin);
        this.clockPaint.setTextSize(this.k * 184.0f);
        Paint paint = this.clockPaint;
        float f = this.k;
        paint.setShadowLayer(18.0f * f, 0.0f, f * 2.0f, -872017118);
        this.clockPaint.setShader(new LinearGradient(0.0f, 0.0f, this.w * 0.34f, 0.0f, new int[]{-1, -1837313, -12330753}, (float[]) null, Shader.TileMode.CLAMP));
        this.detailPaint.setStrokeWidth(this.k * 2.0f);
        this.detailPaint.setTextSize(this.baseDetailTextSize * 1.24f * this.k);
        this.textX = this.w * 0.895f;
        int i5 = this.h;
        this.clockBaseline = i5 * 0.205f;
        this.dateBaseline = i5 * 0.258f;
        this.clockWidth = this.clockPaint.measureText("00:00");
    }

    void start() {
        if (this.running) {
            return;
        }
        this.running = true;
        updateClock();
        this.handler.postDelayed(this.tick, 60040 - (System.currentTimeMillis() % 60000));
        invalidate();
    }

    void stop() {
        this.running = false;
        this.handler.removeCallbacks(this.tick);
        Wallpaper.release();
    }
}
