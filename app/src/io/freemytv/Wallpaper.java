package io.freemytv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import java.io.IOException;
import java.io.InputStream;

/**
 * The photo wallpapers (assets/backgrounds): seven for the home screen, three for the screensaver. Prefs keeps the
 * choice and the automatic rotation. Home and screensaver keep a slot each, so switching between them never decodes
 * a full-screen JPEG while drawing.
 */
final class Wallpaper {
    private Wallpaper() {}

    static final String[] HOME_IDS = {"cabin_lake", "samurai_autumn", "spartan_ring", "neon_city", "sunset_lake",
            "samurai_moon", "space_world"};
    static final String[] SCREENSAVER_IDS = {"aurora", "galaxy_beach", "neon_waves"};
    static final int HOME_COUNT = HOME_IDS.length;
    static final int SCREENSAVER_COUNT = SCREENSAVER_IDS.length;
    /** Older name, still read by the settings screen. */
    static final int COUNT = HOME_COUNT;
    static final String[] IDS = HOME_IDS;

    private static final int HOME = 0, SCREENSAVER = 1;
    private static final Bitmap[] full = new Bitmap[2];
    private static final String[] fullPath = new String[2];

    private static String file(String id) {
        return "backgrounds/" + id + ".jpg";
    }

    /** Draws the bitmap to fill dst (center crop), clipped to it. out is scratch space: no allocation. */
    static void cover(Canvas canvas, Bitmap bitmap, RectF dst, RectF out, Paint paint) {
        if (bitmap == null || bitmap.isRecycled()) return;
        float box = dst.width() / Math.max(1f, dst.height());
        float image = bitmap.getWidth() / (float) Math.max(1, bitmap.getHeight());
        if (image > box) {
            float half = dst.height() * image / 2f;
            out.set(dst.centerX() - half, dst.top, dst.centerX() + half, dst.bottom);
        } else {
            float half = dst.width() / image / 2f;
            out.set(dst.left, dst.centerY() - half, dst.right, dst.centerY() + half);
        }
        int save = canvas.save();
        canvas.clipRect(dst);
        canvas.drawBitmap(bitmap, (Rect) null, out, paint);
        canvas.restoreToCount(save);
    }

    static Bitmap current(Context c) {
        return full(c, HOME, file(HOME_IDS[Math.floorMod(Prefs.wallpaperIndex(), HOME_COUNT)]));
    }

    /** The home photo already in memory (the previous one while the new one loads), or null: never decodes. */
    static synchronized Bitmap loaded() {
        Bitmap b = full[HOME];
        return b != null && !b.isRecycled() ? b : null;
    }

    /** True when the chosen home photo is the one in memory. */
    static synchronized boolean homeReady() {
        return loaded() != null && file(HOME_IDS[Math.floorMod(Prefs.wallpaperIndex(), HOME_COUNT)]).equals(fullPath[HOME]);
    }

    static Bitmap screensaver(Context c) {
        return full(c, SCREENSAVER, file(SCREENSAVER_IDS[Math.floorMod(Prefs.screensaverIndex(), SCREENSAVER_COUNT)]));
    }

    static Bitmap homePreview(Context c, int i) {
        return decode(c, file(HOME_IDS[Math.floorMod(i, HOME_COUNT)]), 480, 270);
    }

    static Bitmap screensaverPreview(Context c, int i) {
        return decode(c, file(SCREENSAVER_IDS[Math.floorMod(i, SCREENSAVER_COUNT)]), 480, 270);
    }

    static Bitmap preview(Context c, int i) {
        return homePreview(c, i);
    }

    static Bitmap preview(Context c, int i, boolean screensaver) {
        return screensaver ? screensaverPreview(c, i) : homePreview(c, i);
    }

    /** Frees both full-screen wallpapers (the screen went away or memory is short). */
    static synchronized void release() {
        for (int i = 0; i < full.length; i++) {
            if (full[i] != null && !full[i].isRecycled()) full[i].recycle();
            full[i] = null;
            fullPath[i] = null;
        }
    }

    private static synchronized Bitmap full(Context c, int slot, String path) {
        Bitmap b = full[slot];
        if (b != null && !b.isRecycled() && path.equals(fullPath[slot])) return b;
        Bitmap fresh = decode(c, path, 1920, 1080);
        if (fresh == null) return b != null && !b.isRecycled() ? b : null;
        // Not recycled: the screen may still be drawing it. The garbage collector frees it.
        full[slot] = fresh;
        fullPath[slot] = path;
        if (slot == HOME) measureClockArea(fresh);
        return fresh;
    }

    // MARK: - Text that sits on the photo (clock, date, weather): its color follows the wallpaper

    /** Where the clock, date and weather sit on a 16:9 screen (fractions of the width and height). */
    private static final float AREA_L = 0.68f, AREA_T = 0.10f, AREA_R = 0.97f, AREA_B = 0.42f;
    /** Behind the clock: how bright (0-1) and the average color. Dark and bluish until the first wallpaper loads. */
    private static volatile float areaLuma = 0.2f;
    private static volatile int areaColor = 0xFF1A2440;
    /** Bumps when the measure changes, so the home screen recolors its text once. */
    static volatile int clockToneVersion;

    /** Samples a grid over the clock's area of the photo (once per wallpaper, ~1000 pixels). */
    private static void measureClockArea(Bitmap b) {
        int w = b.getWidth(), h = b.getHeight();
        // The photo is drawn center-cropped to 16:9: map the screen area onto the bitmap.
        float scale = Math.max(1920f / w, 1080f / h), dx = (1920 - w * scale) / 2, dy = (1080 - h * scale) / 2;
        long r = 0, g = 0, bl = 0, n = 0;
        double luma = 0;
        for (int sy = 0; sy < 24; sy++) {
            for (int sx = 0; sx < 40; sx++) {
                float screenX = 1920 * (AREA_L + (AREA_R - AREA_L) * (sx + 0.5f) / 40);
                float screenY = 1080 * (AREA_T + (AREA_B - AREA_T) * (sy + 0.5f) / 24);
                int x = Math.round((screenX - dx) / scale), y = Math.round((screenY - dy) / scale);
                if (x < 0 || y < 0 || x >= w || y >= h) continue;
                int p = b.getPixel(x, y);
                int pr = (p >> 16) & 255, pg = (p >> 8) & 255, pb = p & 255;
                r += pr;
                g += pg;
                bl += pb;
                luma += (0.2126 * pr + 0.7152 * pg + 0.0722 * pb) / 255;
                n++;
            }
        }
        if (n == 0) return;
        areaLuma = (float) (luma / n);
        areaColor = 0xFF000000 | (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (bl / n);
        clockToneVersion++;
    }

    /** True when the clock sits on a bright part of the photo: dark text there. */
    static boolean brightBehindClock() {
        return areaLuma > 0.58f;
    }

    /**
     * The clock's color: the photo's own hue, as a bright pastel on dark wallpapers (icy blue on a night sky, rose
     * on red leaves) and as a deep shade on bright ones. Only the hue comes from the photo, so the text never turns
     * gray. alpha: 1 for the clock, less for the date and details.
     */
    static int clockInk(float alpha) {
        float[] hsv = new float[3];
        android.graphics.Color.colorToHSV(areaColor, hsv);
        // A nearly gray area has no color worth showing: keep the text neutral.
        float tint = hsv[1] < 0.08f ? 0 : 1;
        if (brightBehindClock()) {
            hsv[1] = 0.55f * tint;
            hsv[2] = 0.16f;
        } else {
            hsv[1] = 0.22f * tint;
            hsv[2] = 1.0f;
        }
        return (Math.round(255 * alpha) << 24) | (android.graphics.Color.HSVToColor(hsv) & 0xFFFFFF);
    }

    /** The soft halo that keeps the text readable on busy parts of the photo. */
    static int clockShadow() {
        return brightBehindClock() ? 0x66FFFFFF : 0x99000000;
    }

    /** RGB_565 and sampled down to about the size asked: half the memory of ARGB_8888 on 2 GB TVs. */
    private static Bitmap decode(Context c, String path, int w, int h) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = c.getAssets().open(path)) {
            BitmapFactory.decodeStream(in, null, bounds);
        } catch (IOException e) {
            AppLog.w("wallpaper bounds: " + e.getMessage());
            return null;
        }
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inPreferredConfig = Bitmap.Config.RGB_565;
        o.inDither = true;
        o.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, w, h);
        try (InputStream in = c.getAssets().open(path)) {
            return BitmapFactory.decodeStream(in, null, o);
        } catch (IOException | OutOfMemoryError e) {
            AppLog.w("wallpaper decode: " + e);
            return null;
        }
    }

    private static int sampleSize(int width, int height, int w, int h) {
        int s = 1;
        while (width / (s * 2) >= w && height / (s * 2) >= h) s *= 2;
        return s;
    }
}
