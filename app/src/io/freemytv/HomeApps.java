package io.freemytv;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.View;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
final class HomeApps {
    static final int ALL_APPS = 3;
    static final int ANDROID_SETTINGS = 5;
    static final int APP = 0;
    static final int INPUT = 2;
    static final int INPUTS = 7;
    static final int LIVE_TV = 1;
    private static final int LOGO_VERSION = 2;
    static final int MAX_SHELF = 8;
    static final int SETTINGS = 4;
    static final int TILE_H = 216;
    static final int TILE_W = 384;
    static final int WIFI = 8;
    private static final String[][] SHELF = {new String[]{"netflix", "Netflix", "com.netflix.ninja", "E50914", "", "1"}, new String[]{"youtube", "YouTube", "com.google.android.youtube.tv", "FF0033", "play", "1"}, new String[]{"prime", "Prime Video", "com.amazon.amazonvideo.livingroom", "1A98FF", "tint", "0.96"}, new String[]{"disney", "Disney+", "com.disney.disneyplus", "1838C8", "", "1"}, new String[]{"max", "Max", "com.wbd.stream", "6C3BE0", "", "1.32"}, new String[]{"appletv", "Apple TV", "com.apple.atve.androidtv.appletv", "B8BCC6", "", "1.1"}, new String[]{"hulu", "Hulu", "com.hulu.livingroomplus", "1CE783", "", "1"}, new String[]{"paramount", "Paramount+", "com.cbs.ott", "0064FF", "", "1"}, new String[]{"peacock", "Peacock", "com.peacocktv.peacockandroid", "6E55DC", "", "1"}, new String[]{"globoplay", "Globoplay", "com.globo.globotv", "FF5A1F", "tint", "1"}, new String[]{"spotify", "Spotify", "com.spotify.tv.android", "1DB954", "", "1"}};
    static final String[] LIVE_TV_APPS = {"com.tcl.tv", "com.google.android.tv", "com.mediatek.wwtv.tvcenter", "com.sony.dtv.tvx"};
    private static final Set<String> HIDDEN = new HashSet(Arrays.asList("com.google.android.play.games", "com.tcl.t_solo", "com.tcl.waterfall.overseas", "com.tcl.dashboard", "com.tcl.ocean.instructions", "com.tcl.guard", "com.homwee.factory", "com.mstar.android.tv.disclaimercustomization", "com.homwee.chtvmanager", "com.homwee.multiscreenshare", "com.xiaomi.mitv.manualhelp", "com.google.android.videos", "com.disney.starplus", "com.tcl.exhibit"));
    private static final Map<String, Bitmap> TILES = new HashMap();
    private static final Map<String, Bitmap> LOGOS = new HashMap();
    private static final int MAX_APP_ICONS = 64;
    private static final LruCache<String, Bitmap> APP_ICONS = new LruCache<>(MAX_APP_ICONS);
    private static final String[][] DEVICE_WORDS = {new String[]{"gamepad", "playstation", "ps5", "ps4", "ps3", "xbox", "nintendo", "switch", "steam deck", "console", "game"}, new String[]{"play", "apple tv", "chromecast", "fire tv", "firetv", "roku", "shield", "mi box", "tv box", "tvbox", "stick", "streaming", "google tv", "android tv"}, new String[]{"speaker", "soundbar", "sound bar", "receiver", "denon", "yamaha", "marantz", "onkyo", "bose", "sonos", "jbl", "audio", "home theater"}, new String[]{"tv", "cable", "set-top", "decoder", "decodificador", "tuner", "sky", "claro", "vivo"}};

    static final class Item {
        Bitmap appIcon;
        String inputId;
        String key;
        int kind;
        String label;
        Bitmap logo;
        Bitmap logoDark;
        float logoInk;
        String number;
        String pkg;
        String symbol;
        Bitmap tile;
        float logoScale = 1.0f;
        boolean connected = true;

        Item() {
        }
    }

    private HomeApps() {
    }

    static Item action(int i, String str, String str2, String str3) {
        return shortcut(i, str, str2, str3);
    }

    private static void add(float[] fArr, int i, float f) {
        fArr[APP] = fArr[APP] + ((((i >> 16) & 255) / 255.0f) * f);
        fArr[LIVE_TV] = fArr[LIVE_TV] + ((((i >> 8) & 255) / 255.0f) * f);
        fArr[2] = fArr[2] + (((i & 255) / 255.0f) * f);
    }

    static List<Item> allInputs(Context context) {
        ArrayList arrayList = new ArrayList();
        if (liveTv(context) != null) {
            arrayList.add(shortcut(LIVE_TV, "live", Ui.tr("TV ao Vivo", "Live TV"), "tv"));
        }
        arrayList.addAll(inputs(context, true));
        return arrayList;
    }

    static Item app(String str, String str2) {
        Item item = new Item();
        item.kind = APP;
        item.key = str;
        item.pkg = str;
        item.label = str2;
        return item;
    }

    private static synchronized Bitmap appTile(Context context, String str, String str2, int i) {
        String str3 = str != null ? str : str2;
        Map<String, Bitmap> map = TILES;
        if (map.containsKey(str3)) {
            return map.get(str3);
        }
        Bitmap bitmapOwnLogo = str == null ? null : ownLogo(context, str);
        Bitmap bitmapLogoTile = bitmapOwnLogo != null ? logoTile(bitmapOwnLogo, i) : bannerTile(context, str2);
        if (bitmapLogoTile == null) {
            bitmapLogoTile = iconTile(context, str2);
        }
        bitmapLogoTile.setHasMipMap(true);
        map.put(str3, bitmapLogoTile);
        return bitmapLogoTile;
    }

    private static Drawable bannerDrawable(Context context, String str) {
        ActivityInfo activityInfo;
        int bannerResource;
        PackageManager packageManager = context.getPackageManager();
        try {
            Intent intentLaunchIntent = launchIntent(packageManager, str);
            if (intentLaunchIntent == null || intentLaunchIntent.getComponent() == null || (bannerResource = (activityInfo = packageManager.getActivityInfo(intentLaunchIntent.getComponent(), APP)).getBannerResource()) == 0) {
                return packageManager.getApplicationBanner(str);
            }
            Resources resourcesForApplication = packageManager.getResourcesForApplication(activityInfo.applicationInfo);
            TypedValue typedValue = new TypedValue();
            resourcesForApplication.getValue(bannerResource, typedValue, true);
            Drawable drawableForDensity = resourcesForApplication.getDrawableForDensity(bannerResource, 640, null);
            if (drawableForDensity != null) {
                AppLog.w("TV banner for " + str + ": " + ((Object) typedValue.string) + " (" + drawableForDensity.getIntrinsicWidth() + "×" + drawableForDensity.getIntrinsicHeight() + ")");
            }
            return drawableForDensity;
        } catch (PackageManager.NameNotFoundException | RuntimeException unused) {
            return null;
        }
    }

    private static Bitmap bannerLogo(Context context, String str, boolean z, boolean z2) {
        Drawable drawableBannerDrawable = bannerDrawable(context, str);
        Bitmap bitmap = null;
        if (drawableBannerDrawable == null) {
            return null;
        }
        int i = 432;
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(768, 432, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        canvas.drawColor(-15395300);
        int i2 = APP;
        drawableBannerDrawable.setBounds(APP, APP, 768, 432);
        drawableBannerDrawable.draw(canvas);
        int[] iArr = new int[331776];
        bitmapCreateBitmap.getPixels(iArr, APP, 768, APP, APP, 768, 432);
        bitmapCreateBitmap.recycle();
        int iRound = Math.round(12.96f);
        char c = 2;
        boolean z3 = true;
        float[][] fArr = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 432, ALL_APPS);
        float[][] fArr2 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 432, ALL_APPS);
        float[][] fArr3 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 768, ALL_APPS);
        float[][] fArr4 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 768, ALL_APPS);
        int i3 = APP;
        while (i3 < i) {
            Bitmap bitmap2 = bitmap;
            int i4 = i2;
            while (i4 < iRound) {
                boolean z4 = z3;
                int i5 = i3 * 768;
                float f = 1.0f / iRound;
                add(fArr[i3], iArr[i5 + i4], f);
                add(fArr2[i3], iArr[(i5 + 767) - i4], f);
                i4 += LIVE_TV;
                c = c;
                z3 = z4;
                i2 = i2;
            }
            i3 += LIVE_TV;
            i = 432;
            bitmap = bitmap2;
        }
        Bitmap bitmap3 = bitmap;
        char c2 = c;
        boolean z5 = z3;
        int i6 = i2;
        for (int i7 = i6; i7 < 768; i7 += LIVE_TV) {
            for (int i8 = i6; i8 < iRound; i8 += LIVE_TV) {
                float f2 = 1.0f / iRound;
                add(fArr3[i7], iArr[(i8 * 768) + i7], f2);
                add(fArr4[i7], iArr[((431 - i8) * 768) + i7], f2);
            }
        }
        smooth(fArr, 25);
        smooth(fArr2, 25);
        smooth(fArr3, 41);
        smooth(fArr4, 41);
        float[] fArr5 = fArr3[i6];
        float[] fArr6 = fArr3[767];
        float[] fArr7 = fArr4[i6];
        float[] fArr8 = fArr4[767];
        float[] fArr9 = new float[ALL_APPS];
        for (int i9 = i6; i9 < ALL_APPS; i9 += LIVE_TV) {
            fArr9[i9] = (((((((fArr5[i9] + fArr6[i9]) + fArr7[i9]) + fArr8[i9]) + fArr3[TILE_W][i9]) + fArr4[TILE_W][i9]) + fArr[TILE_H][i9]) + fArr2[TILE_H][i9]) / 8.0f;
        }
        float fLum = lum(fArr9);
        float fSat = sat(fArr9);
        int[] iArr2 = new int[331776];
        float[] fArr10 = new float[ALL_APPS];
        float[] fArr11 = new float[ALL_APPS];
        int i10 = i6;
        int i11 = i10;
        while (i10 < 432) {
            float f3 = i10 / 431.0f;
            float[] fArr12 = fArr5;
            float[] fArr13 = fArr6;
            int i12 = i6;
            while (i12 < 768) {
                float f4 = i12 / 767.0f;
                int i13 = i12;
                for (int i14 = i6; i14 < ALL_APPS; i14 += LIVE_TV) {
                    float f5 = 1.0f - f3;
                    float f6 = 1.0f - f4;
                    fArr10[i14] = ((((fArr3[i13][i14] * f5) + (fArr4[i13][i14] * f3)) + (fArr[i10][i14] * f6)) + (fArr2[i10][i14] * f4)) - (((((f6 * f5) * fArr12[i14]) + ((f5 * f4) * fArr13[i14])) + ((f6 * f3) * fArr7[i14])) + ((f4 * f3) * fArr8[i14]));
                }
                int i15 = (i10 * 768) + i13;
                int i16 = iArr[i15];
                float f7 = ((i16 >> 16) & 255) / 255.0f;
                fArr11[i6] = f7;
                float f8 = ((i16 >> 8) & 255) / 255.0f;
                fArr11[z5 ? 1 : 0] = f8;
                float f9 = (i16 & 255) / 255.0f;
                fArr11[c2] = f9;
                float f10 = fArr10[i6];
                float f11 = fArr10[z5 ? 1 : 0];
                float f12 = ((f7 - f10) * (f7 - f10)) + ((f8 - f11) * (f8 - f11));
                float f13 = fArr10[c2];
                float f14 = f3;
                float fSmoothstep = smoothstep(0.07f, 0.22f, (float) Math.sqrt((f12 + ((f9 - f13) * (f9 - f13))) / 3.0f));
                if (fSmoothstep > 0.004f) {
                    for (int i17 = i6; i17 < ALL_APPS; i17 += LIVE_TV) {
                        fArr11[i17] = clamp((fArr11[i17] - ((1.0f - fSmoothstep) * fArr10[i17])) / fSmoothstep);
                    }
                    float fLum2 = lum(fArr11);
                    float fSat2 = sat(fArr11);
                    if (fLum > 0.6f && fLum2 < 0.42f && fSat2 < 0.3f) {
                        fArr11[c2] = 1.0f;
                        fArr11[z5 ? 1 : 0] = 1.0f;
                        fArr11[i6] = 1.0f;
                    } else if (z && fLum <= 0.6f && fLum > 0.1f && fSat > 0.35f && fLum2 > 0.7f && fSat2 < 0.25f) {
                        vivid(fArr10, fArr11);
                    }
                    iArr2[i15] = (Math.round(fSmoothstep * 255.0f) << 24) | (Math.round(fArr11[i6] * 255.0f) << 16) | (Math.round(fArr11[z5 ? 1 : 0] * 255.0f) << 8) | Math.round(fArr11[c2] * 255.0f);
                    if (fSmoothstep > 0.5f) {
                        i11 += LIVE_TV;
                    }
                }
                i12 = i13 + LIVE_TV;
                f3 = f14;
            }
            i10 += LIVE_TV;
            fArr5 = fArr12;
            fArr6 = fArr13;
        }
        float f15 = i11 / 331776.0f;
        if (f15 < 0.01f || f15 > 0.6f) {
            return bitmap3;
        }
        if (z2) {
            fillHoles(iArr2, 768, 432);
        }
        return trimLogo(Bitmap.createBitmap(iArr2, 768, 432, Bitmap.Config.ARGB_8888));
    }

    private static Bitmap bannerTile(Context context, String str) {
        Drawable drawableForDensity;
        ActivityInfo activityInfo;
        int bannerResource;
        PackageManager packageManager = context.getPackageManager();
        try {
            Intent intentLaunchIntent = launchIntent(packageManager, str);
            drawableForDensity = (intentLaunchIntent == null || intentLaunchIntent.getComponent() == null || (bannerResource = (activityInfo = packageManager.getActivityInfo(intentLaunchIntent.getComponent(), APP)).getBannerResource()) == 0) ? null : packageManager.getResourcesForApplication(activityInfo.applicationInfo).getDrawableForDensity(bannerResource, 640, null);
            if (drawableForDensity == null) {
                try {
                    drawableForDensity = packageManager.getApplicationBanner(str);
                } catch (PackageManager.NameNotFoundException | RuntimeException unused) {
                }
            }
        } catch (PackageManager.NameNotFoundException | RuntimeException unused2) {
            drawableForDensity = null;
        }
        if (drawableForDensity == null) {
            return null;
        }
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(TILE_W, TILE_H, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        canvas.drawColor(-15395300);
        drawableForDensity.setBounds(APP, APP, TILE_W, TILE_H);
        drawableForDensity.draw(canvas);
        return bitmapCreateBitmap;
    }

    private static float clamp(float f) {
        return Math.max(0.0f, Math.min(1.0f, f));
    }

    private static Bitmap darkTile() {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(TILE_W, TILE_H, Bitmap.Config.ARGB_8888);
        Paint paint = new Paint();
        paint.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, 216.0f, -13947334, -15263457, Shader.TileMode.CLAMP));
        new Canvas(bitmapCreateBitmap).drawRect(0.0f, 0.0f, 384.0f, 216.0f, paint);
        return bitmapCreateBitmap;
    }

    static String deviceSymbol(String str) {
        String lowerCase = str == null ? "" : str.toLowerCase(Locale.ROOT);
        String[][] strArr = DEVICE_WORDS;
        int length = strArr.length;
        for (int i = APP; i < length; i += LIVE_TV) {
            String[] strArr2 = strArr[i];
            for (int i2 = LIVE_TV; i2 < strArr2.length; i2 += LIVE_TV) {
                if (lowerCase.contains(strArr2[i2])) {
                    return strArr2[APP];
                }
            }
        }
        return "hdmi";
    }

    static List<Item> drawerShortcuts() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(shortcut(ALL_APPS, "all", Ui.tr("Todos os Apps", "All Apps"), "apps"));
        arrayList.add(shortcut(SETTINGS, "settings", Ui.tr("Ajustes do Início", "Home Settings"), "settings"));
        arrayList.add(shortcut(ANDROID_SETTINGS, "tv-settings", Ui.tr("Ajustes da TV", "TV Settings"), "tv_settings"));
        return arrayList;
    }

    private static void fillHoles(int[] iArr, int i, int i2) {
        int i3;
        byte b;
        byte b2;
        int i4 = i * i2;
        byte[] bArr = new byte[i4];
        int[] iArr2 = new int[i4];
        int i5 = APP;
        int i6 = APP;
        int i7 = i6;
        while (true) {
            i3 = 128;
            b = 2;
            b2 = 1;
            if (i6 >= i) {
                break;
            }
            int[] iArr3 = {APP, i2 - 1};
            for (int i8 = APP; i8 < 2; i8 += LIVE_TV) {
                int i9 = (iArr3[i8] * i) + i6;
                if (bArr[i9] == 0 && (iArr[i9] >>> 24) < 128) {
                    bArr[i9] = 1;
                    int i10 = i7 + LIVE_TV;
                    iArr2[i7] = i9;
                    i7 = i10;
                }
            }
            i6 += LIVE_TV;
        }
        for (int i11 = APP; i11 < i2; i11 += LIVE_TV) {
            int[] iArr4 = {APP, i - 1};
            for (int i12 = APP; i12 < 2; i12 += LIVE_TV) {
                int i13 = (i11 * i) + iArr4[i12];
                if (bArr[i13] == 0 && (iArr[i13] >>> 24) < 128) {
                    bArr[i13] = 1;
                    int i14 = i7 + LIVE_TV;
                    iArr2[i7] = i13;
                    i7 = i14;
                }
            }
        }
        int i15 = APP;
        while (i15 < i7) {
            int i16 = i15 + LIVE_TV;
            int i17 = iArr2[i15];
            int i18 = i17 % i;
            int i19 = i17 / i;
            byte b3 = b;
            byte b4 = b2;
            int[] iArr5 = {i18 > 0 ? i17 - 1 : -1, i18 < i + (-1) ? i17 + LIVE_TV : -1, i19 > 0 ? i17 - i : -1, i19 < i2 + (-1) ? i17 + i : -1};
            for (int i20 = i5; i20 < SETTINGS; i20 += LIVE_TV) {
                int i21 = iArr5[i20];
                if (i21 >= 0 && bArr[i21] == 0 && (iArr[i21] >>> 24) < 128) {
                    bArr[i21] = b4;
                    int i22 = i7 + LIVE_TV;
                    iArr2[i7] = i21;
                    i7 = i22;
                }
            }
            i15 = i16;
            i5 = i5;
            b = b3;
            b2 = b4;
        }
        int i23 = i5;
        byte b5 = b;
        int i24 = b2;
        while (i5 < i4) {
            if (bArr[i5] == 0 && (iArr[i5] >>> 24) < i3) {
                iArr2[i23] = i5;
                bArr[i5] = b5;
                float fSat = 0.0f;
                int i25 = i23;
                int i26 = i25;
                int i27 = i24;
                while (i25 < i27) {
                    int i28 = i25 + LIVE_TV;
                    int i29 = iArr2[i25];
                    int i30 = i29 % i;
                    int i31 = i29 / i;
                    int[] iArr6 = {i30 > 0 ? i29 - 1 : -1, i30 < i + (-1) ? i29 + LIVE_TV : -1, i31 > 0 ? i29 - i : -1, i31 < i2 + (-1) ? i29 + i : -1};
                    for (int i32 = i23; i32 < SETTINGS; i32 += LIVE_TV) {
                        int i33 = iArr6[i32];
                        if (i33 >= 0) {
                            int i34 = iArr[i33];
                            if ((i34 >>> 24) >= 128) {
                                float[] fArr = new float[ALL_APPS];
                                fArr[i23] = ((i34 >> 16) & 255) / 255.0f;
                                fArr[i24] = ((i34 >> 8) & 255) / 255.0f;
                                fArr[b5] = (i34 & 255) / 255.0f;
                                fSat += sat(fArr);
                                i26 += LIVE_TV;
                            } else if (bArr[i33] == 0) {
                                bArr[i33] = b5;
                                int i35 = i27 + LIVE_TV;
                                iArr2[i27] = i33;
                                i27 = i35;
                            }
                        }
                    }
                    i25 = i28;
                }
                if (i26 > 0 && fSat / i26 > 0.45f && i27 < i4 / 20) {
                    for (int i36 = i23; i36 < i27; i36 += LIVE_TV) {
                        iArr[iArr2[i36]] = -1;
                    }
                }
            }
            i5 += LIVE_TV;
            i3 = 128;
        }
    }

    private static Bitmap iconTile(Context context, String str) {
        Bitmap bitmapDarkTile = darkTile();
        Canvas canvas = new Canvas(bitmapDarkTile);
        Drawable drawableForDensity = null;
        try {
            PackageManager packageManager = context.getPackageManager();
            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(str, APP);
            if (applicationInfo.icon != 0) {
                try {
                    drawableForDensity = packageManager.getResourcesForApplication(applicationInfo).getDrawableForDensity(applicationInfo.icon, 640, null);
                } catch (PackageManager.NameNotFoundException | RuntimeException unused) {
                }
            }
            if (drawableForDensity == null) {
                drawableForDensity = packageManager.getApplicationIcon(applicationInfo);
            }
        } catch (PackageManager.NameNotFoundException unused2) {
        }
        if (drawableForDensity != null) {
            int iRound = Math.round(120.96f);
            float f = (384 - iRound) / 2.0f;
            float f2 = (216 - iRound) / 2.0f;
            if (drawableForDensity instanceof AdaptiveIconDrawable) {
                AdaptiveIconDrawable adaptiveIconDrawable = (AdaptiveIconDrawable) drawableForDensity;
                Path path = new Path();
                float f3 = iRound;
                RectF rectF = new RectF(f, f2, f + f3, f2 + f3);
                float f4 = f3 * 0.2237f;
                path.addRoundRect(rectF, f4, f4, Path.Direction.CW);
                canvas.save();
                canvas.clipPath(path);
                int i = iRound / SETTINGS;
                Drawable[] drawableArr = {adaptiveIconDrawable.getBackground(), adaptiveIconDrawable.getForeground()};
                for (int i2 = APP; i2 < 2; i2 += LIVE_TV) {
                    Drawable drawable = drawableArr[i2];
                    if (drawable != null) {
                        drawable.setBounds(Math.round(f) - i, Math.round(f2) - i, Math.round(f) + iRound + i, Math.round(f2) + iRound + i);
                        drawable.draw(canvas);
                    }
                }
                canvas.restore();
            } else {
                int iRound2 = Math.round(99.36f);
                drawableForDensity.setBounds((384 - iRound2) / 2, (216 - iRound2) / 2, (iRound2 + TILE_W) / 2, (iRound2 + TILE_H) / 2);
                drawableForDensity.draw(canvas);
            }
        }
        return bitmapDarkTile;
    }

    private static float ink(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int iMax = APP;
        int i = iMax;
        int i2 = i;
        while (iMax < height) {
            for (int iMax2 = APP; iMax2 < width; iMax2 += Math.max(LIVE_TV, width / 96)) {
                if ((bitmap.getPixel(iMax2, iMax) >>> 24) > 128) {
                    i2 += LIVE_TV;
                }
                i += LIVE_TV;
            }
            iMax += Math.max(LIVE_TV, height / 48);
        }
        if (i == 0) {
            return 0.4f;
        }
        return Math.max(0.08f, i2 / i);
    }

    private static List<Item> inputs(Context context) {
        return inputs(context, false);
    }

    private static List<Item> inputs(Context context, boolean z) {
        int inputState;
        CharSequence charSequenceLoadCustomLabel;
        ArrayList arrayList = new ArrayList();
        TvInputManager tvInputManager = (TvInputManager) context.getSystemService("tv_input");
        if (tvInputManager != null) {
            ArrayList arrayList2 = new ArrayList();
            HashMap map = new HashMap();
            try {
                for (TvInputInfo tvInputInfo : tvInputManager.getTvInputList()) {
                    if (tvInputInfo.getType() == 1007) {
                        if (tvInputInfo.getParentId() == null) {
                            arrayList2.add(tvInputInfo);
                        } else {
                            map.put(tvInputInfo.getParentId(), String.valueOf(tvInputInfo.loadLabel(context)).trim());
                        }
                    }
                }
                Collections.sort(arrayList2, new Comparator() { // from class: io.freemytv.HomeApps.0
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        return HomeApps.lambda$inputs$1((TvInputInfo) obj, (TvInputInfo) obj2);
                    }
                });
                Pattern patternCompile = Pattern.compile("(\\d)");
                int i = APP;
                while (i < arrayList2.size()) {
                    TvInputInfo tvInputInfo2 = (TvInputInfo) arrayList2.get(i);
                    i += LIVE_TV;
                    Matcher matcher = patternCompile.matcher(String.valueOf(tvInputInfo2.loadLabel(context)));
                    int i2 = matcher.find() ? Integer.parseInt(matcher.group(LIVE_TV)) : i;
                    try {
                        inputState = tvInputManager.getInputState(tvInputInfo2.getId());
                    } catch (RuntimeException unused) {
                        inputState = 2;
                    }
                    if (z || inputState == 0) {
                        try {
                            charSequenceLoadCustomLabel = tvInputInfo2.loadCustomLabel(context);
                        } catch (RuntimeException unused2) {
                            charSequenceLoadCustomLabel = null;
                        }
                        String string = map.containsKey(tvInputInfo2.getId()) ? (String) map.get(tvInputInfo2.getId()) : "";
                        if (charSequenceLoadCustomLabel != null && charSequenceLoadCustomLabel.length() > 0) {
                            string = charSequenceLoadCustomLabel.toString();
                        } else if (string.isEmpty() || inputState != 0) {
                            string = "HDMI " + i2;
                        }
                        Item itemShortcut = shortcut(2, "hdmi" + i2, string, (inputState == 0 || charSequenceLoadCustomLabel != null) ? deviceSymbol(string) : "hdmi");
                        itemShortcut.inputId = tvInputInfo2.getId();
                        itemShortcut.number = String.valueOf(i2);
                        itemShortcut.connected = inputState == 0;
                        arrayList.add(itemShortcut);
                    }
                }
                Collections.sort(arrayList, new Comparator() { // from class: io.freemytv.HomeApps.1
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        return HomeApps.lambda$inputs$2((Item) obj, (Item) obj2);
                    }
                });
            } catch (RuntimeException unused3) {
            }
        }
        return arrayList;
    }

    private static String[] known(String str) {
        String[][] strArr = SHELF;
        int length = strArr.length;
        for (int i = APP; i < length; i += LIVE_TV) {
            String[] strArr2 = strArr[i];
            if (strArr2[2].equals(str)) {
                return strArr2;
            }
        }
        return null;
    }

    static /* synthetic */ int lambda$inputs$1(TvInputInfo tvInputInfo, TvInputInfo tvInputInfo2) {
        return tvInputInfo.getId().compareTo(tvInputInfo2.getId());
    }

    static /* synthetic */ int lambda$inputs$2(Item item, Item item2) {
        return item.number.compareTo(item2.number);
    }

    static /* synthetic */ int lambda$others$3(Item item, Item item2) {
        return item.label.toLowerCase(Locale.ROOT).compareTo(item2.label.toLowerCase(Locale.ROOT));
    }

    static /* synthetic */ boolean lambda$others$4(Set set, String str) {
        return str.contains(".") && !set.contains(str);
    }

    static /* synthetic */ boolean lambda$saveLogo$5(String str, File file, String str2) {
        return str2.matches(Pattern.quote(str) + "-\\d+-v\\d+\\.png(\\.none)?");
    }

    static /* synthetic */ int lambda$shelfCandidates$0(String[] strArr, String[] strArr2) {
        return strArr[LIVE_TV].toLowerCase(Locale.ROOT).compareTo(strArr2[LIVE_TV].toLowerCase(Locale.ROOT));
    }

    static Intent launchIntent(PackageManager packageManager, String str) {
        Intent leanbackLaunchIntentForPackage = packageManager.getLeanbackLaunchIntentForPackage(str);
        return leanbackLaunchIntentForPackage != null ? leanbackLaunchIntentForPackage : packageManager.getLaunchIntentForPackage(str);
    }

    private static Bitmap launcherIcon(Context context, String str) {
        LruCache<String, Bitmap> lruCache = APP_ICONS;
        synchronized (lruCache) {
            Bitmap bitmap = lruCache.get(str);
            if (bitmap != null && !bitmap.isRecycled()) {
                return bitmap;
            }
            try {
                Drawable applicationIcon = context.getPackageManager().getApplicationIcon(str);
                Bitmap bitmapCreateBitmap = Bitmap.createBitmap(TILE_W, TILE_W, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmapCreateBitmap);
                int intrinsicWidth = applicationIcon.getIntrinsicWidth();
                int intrinsicHeight = applicationIcon.getIntrinsicHeight();
                if (intrinsicWidth <= 0 || intrinsicHeight <= 0) {
                    intrinsicWidth = TILE_W;
                    intrinsicHeight = intrinsicWidth;
                }
                float f = intrinsicWidth;
                float f2 = intrinsicHeight;
                float fMin = Math.min(345.59998f / f, 345.59998f / f2);
                int iMax = Math.max(LIVE_TV, Math.round(f * fMin));
                int iMax2 = Math.max(LIVE_TV, Math.round(f2 * fMin));
                applicationIcon.setBounds((384 - iMax) / 2, (384 - iMax2) / 2, (iMax + TILE_W) / 2, (TILE_W + iMax2) / 2);
                applicationIcon.draw(canvas);
                bitmapCreateBitmap.setHasMipMap(true);
                synchronized (lruCache) {
                    lruCache.put(str, bitmapCreateBitmap);
                }
                return bitmapCreateBitmap;
            } catch (PackageManager.NameNotFoundException | RuntimeException unused) {
                return null;
            }
        }
    }

    static Intent liveTv(Context context) {
        PackageManager packageManager = context.getPackageManager();
        String strTunerInput = tunerInput(context);
        Intent intentLaunchIntent = launchIntent(packageManager, "com.mediatek.wwtv.tvcenter");
        if (intentLaunchIntent != null && strTunerInput != null) {
            return new Intent("android.intent.action.VIEW", TvContract.buildChannelUriForPassthroughInput(strTunerInput)).setComponent(intentLaunchIntent.getComponent());
        }
        if (strTunerInput != null) {
            Intent intent = new Intent("android.intent.action.VIEW", TvContract.buildChannelsUriForInput(strTunerInput));
            if (intent.resolveActivity(packageManager) != null) {
                return intent;
            }
        }
        if (intentLaunchIntent != null) {
            return intentLaunchIntent;
        }
        String[] strArr = LIVE_TV_APPS;
        int length = strArr.length;
        for (int i = APP; i < length; i += LIVE_TV) {
            Intent intentLaunchIntent2 = launchIntent(packageManager, strArr[i]);
            if (intentLaunchIntent2 != null) {
                return intentLaunchIntent2;
            }
        }
        return null;
    }

    private static File logoFile(Context context, String str, String str2) {
        long j;
        try {
            j = context.getPackageManager().getPackageInfo(str2, APP).lastUpdateTime;
        } catch (PackageManager.NameNotFoundException unused) {
            j = 0;
        }
        return new File(new File(context.getCacheDir(), "logos"), str + "-" + j + "-v2.png");
    }

    private static Bitmap logoTile(Bitmap bitmap, int i) {
        Bitmap bitmapDarkTile = darkTile();
        Canvas canvas = new Canvas(bitmapDarkTile);
        Paint paint = new Paint();
        paint.setShader(new RadialGradient(192.0f, 248.4f, 288.0f, Ui.alpha(i, 0.38f), APP, Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, 0.0f, 384.0f, 216.0f, paint);
        boolean z = ((float) bitmap.getWidth()) > ((float) bitmap.getHeight()) * 1.35f;
        float fMin = Math.min(((z ? 0.62f : 0.4f) * 384.0f) / bitmap.getWidth(), ((z ? 0.42f : 0.56f) * 216.0f) / bitmap.getHeight());
        float width = bitmap.getWidth() * fMin;
        float height = bitmap.getHeight() * fMin;
        canvas.drawBitmap(bitmap, (Rect) null, new RectF((384.0f - width) / 2.0f, (216.0f - height) / 2.0f, (width + 384.0f) / 2.0f, (height + 216.0f) / 2.0f), new Paint(ALL_APPS));
        return bitmapDarkTile;
    }

    private static float lum(float[] fArr) {
        return (fArr[APP] * 0.2126f) + (fArr[LIVE_TV] * 0.7152f) + (fArr[2] * 0.0722f);
    }

    static boolean open(Activity activity, Item item, View view, int i, int i2, int i3, int i4) {
        Intent intentLaunchIntent;
        int i5 = item.kind;
        if (i5 == 0) {
            intentLaunchIntent = launchIntent(activity.getPackageManager(), item.pkg);
            if (intentLaunchIntent != null) {
                intentLaunchIntent.addFlags(2097152);
            }
        } else if (i5 == LIVE_TV) {
            intentLaunchIntent = liveTv(activity);
        } else if (i5 == 2) {
            intentLaunchIntent = new Intent("android.intent.action.VIEW", TvContract.buildChannelUriForPassthroughInput(item.inputId));
        } else if (i5 == SETTINGS) {
            intentLaunchIntent = new Intent().setComponent(new ComponentName(activity, (Class<?>) SettingsActivity.class));
        } else if (i5 == ANDROID_SETTINGS) {
            intentLaunchIntent = new Intent("android.settings.SETTINGS");
        } else {
            if (i5 != 8) {
                return false;
            }
            intentLaunchIntent = new Intent("android.settings.WIFI_SETTINGS");
        }
        if (intentLaunchIntent == null) {
            return false;
        }
        intentLaunchIntent.addFlags(268435456);
        try {
            activity.startActivity(intentLaunchIntent, ActivityOptions.makeScaleUpAnimation(view, i, i2, Math.max(i3, LIVE_TV), Math.max(i4, LIVE_TV)).toBundle());
            return true;
        } catch (ActivityNotFoundException | SecurityException e) {
            AppLog.w("couldn't open " + item.label + ": " + e.getMessage());
            return false;
        }
    }

    static List<Item> others(Context context) {
        PackageManager packageManager = context.getPackageManager();
        HashSet hashSet = new HashSet();
        List<String> listShelfPackages = shelfPackages(context);
        String[][] strArr = SHELF;
        int length = strArr.length;
        for (int i = APP; i < length; i += LIVE_TV) {
            String[] strArr2 = strArr[i];
            if (listShelfPackages.contains(strArr2[2])) {
                hashSet.add(strArr2[2]);
            }
        }
        hashSet.addAll(Arrays.asList(LIVE_TV_APPS));
        hashSet.add(context.getPackageName());
        hashSet.addAll(HIDDEN);
        Intent intentAddCategory = new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LEANBACK_LAUNCHER");
        ArrayList arrayList = new ArrayList();
        final HashSet hashSet2 = new HashSet();
        for (ResolveInfo resolveInfo : packageManager.queryIntentActivities(intentAddCategory, APP)) {
            String str = resolveInfo.activityInfo.packageName;
            if (!hashSet.contains(str) && hashSet2.add(str)) {
                Item item = new Item();
                item.kind = APP;
                item.pkg = str;
                item.key = str;
                item.label = String.valueOf(resolveInfo.loadLabel(packageManager));
                item.tile = null;
                item.appIcon = launcherIcon(context, str);
                arrayList.add(item);
            }
        }
        Collections.sort(arrayList, new Comparator() { // from class: io.freemytv.HomeApps.2
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return HomeApps.lambda$others$3((Item) obj, (Item) obj2);
            }
        });
        synchronized (HomeApps.class) {
            TILES.keySet().removeIf(new Predicate() { // from class: io.freemytv.HomeApps.3
                @Override // java.util.function.Predicate
                public final boolean test(Object obj) {
                    return HomeApps.lambda$others$4(hashSet2, (String) obj);
                }
            });
            LruCache<String, Bitmap> lruCache = APP_ICONS;
            synchronized (lruCache) {
                for (String str2 : lruCache.snapshot().keySet()) {
                    if (!str2.startsWith("symbol:") && !hashSet2.contains(str2)) {
                        APP_ICONS.remove(str2);
                    }
                }
            }
        }
        arrayList.add(special(context, SETTINGS, "freemytv-settings", "Free My TV", "sparkles"));
        return arrayList;
    }

    private static Bitmap ownLogo(Context context, String str) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpen = context.getAssets().open("logos/" + str + ".png");
            try {
                BitmapFactory.decodeStream(inputStreamOpen, null, options);
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inSampleSize = LIVE_TV;
                int iMax = Math.max(options.outWidth, options.outHeight);
                while (iMax / (options2.inSampleSize * 2) >= 640) {
                    options2.inSampleSize *= 2;
                }
                InputStream inputStreamOpen2 = context.getAssets().open("logos/" + str + ".png");
                try {
                    Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen2, null, options2);
                    if (inputStreamOpen2 != null) {
                        inputStreamOpen2.close();
                    }
                    if (bitmapDecodeStream == null) {
                        return null;
                    }
                    Bitmap bitmapTrim = trim(bitmapDecodeStream);
                    float fMin = Math.min(1.0f, 512.0f / Math.max(bitmapTrim.getWidth(), bitmapTrim.getHeight()));
                    return fMin < 1.0f ? Bitmap.createScaledBitmap(bitmapTrim, Math.max(LIVE_TV, Math.round(bitmapTrim.getWidth() * fMin)), Math.max(LIVE_TV, Math.round(bitmapTrim.getHeight() * fMin)), true) : bitmapTrim;
                } catch (Throwable th) {
                    if (inputStreamOpen2 != null) {
                        try {
                            inputStreamOpen2.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (Throwable th3) {
                if (inputStreamOpen != null) {
                    try {
                        inputStreamOpen.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        } catch (IOException unused) {
            return null;
        }
    }

    private static Bitmap ownLogoCached(Context context, String str) {
        Map<String, Bitmap> map = LOGOS;
        synchronized (map) {
            if (map.containsKey("own:" + str)) {
                return map.get("own:" + str);
            }
            Bitmap bitmapOwnLogo = ownLogo(context, str);
            synchronized (map) {
                map.put("own:" + str, bitmapOwnLogo);
            }
            return bitmapOwnLogo;
        }
    }

    private static float sat(float[] fArr) {
        float fMax = Math.max(fArr[APP], Math.max(fArr[LIVE_TV], fArr[2]));
        float fMin = Math.min(fArr[APP], Math.min(fArr[LIVE_TV], fArr[2]));
        if (fMax <= 0.0f) {
            return 0.0f;
        }
        return (fMax - fMin) / fMax;
    }

    private static void saveLogo(Bitmap bitmap, File file, File file2) {
        File parentFile = file.getParentFile();
        parentFile.mkdirs();
        String name = file.getName();
        int iLastIndexOf = file.getName().lastIndexOf(45, file.getName().lastIndexOf("-v") - 1);
        final String strSubstring = name.substring(APP, iLastIndexOf);
        File[] fileArrListFiles = parentFile.listFiles(new FilenameFilter() { // from class: io.freemytv.HomeApps.4
            @Override // java.io.FilenameFilter
            public final boolean accept(File file3, String str) {
                return HomeApps.lambda$saveLogo$5(strSubstring, file3, str);
            }
        });
        if (fileArrListFiles != null) {
            int length = fileArrListFiles.length;
            for (int i = APP; i < length; i += LIVE_TV) {
                fileArrListFiles[i].delete();
            }
        }
        try {
            if (bitmap == null) {
                file = file2;
            }
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            if (bitmap != null) {
                try {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
                } catch (Throwable th) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            }
            fileOutputStream.close();
        } catch (IOException e) {
            AppLog.w("logo not saved: " + e.getMessage());
        }
    }

    static Item settings() {
        return shortcut(SETTINGS, "settings", Ui.tr("Ajustes", "Settings"), "settings");
    }

    static List<Item> shelf(Context context, boolean z) {
        ArrayList arrayList = new ArrayList();
        PackageManager packageManager = context.getPackageManager();
        for (String str : shelfPackages(context)) {
            if (arrayList.size() >= 8) {
                break;
            }
            Intent intentLaunchIntent = launchIntent(packageManager, str);
            if (intentLaunchIntent != null) {
                ResolveInfo resolveInfoResolveActivity = packageManager.resolveActivity(intentLaunchIntent, APP);
                String[] strArrKnown = known(str);
                Item item = new Item();
                item.kind = APP;
                item.pkg = str;
                if (strArrKnown == null) {
                    item.key = str;
                    item.label = resolveInfoResolveActivity != null ? String.valueOf(resolveInfoResolveActivity.loadLabel(packageManager)) : str;
                    item.tile = appTile(context, null, str, APP);
                } else {
                    item.key = strArrKnown[APP];
                    item.label = strArrKnown[LIVE_TV];
                    item.logo = shelfLogo(context, strArrKnown[APP], strArrKnown[2], strArrKnown[SETTINGS], z);
                    if (item.logo == null) {
                        item.tile = appTile(context, strArrKnown[APP], strArrKnown[2], Integer.parseInt(strArrKnown[ALL_APPS], 16) | (-16777216));
                    }
                    if (item.logo != null) {
                        item.logoInk = ink(item.logo);
                    }
                    item.logoDark = ownLogoCached(context, strArrKnown[APP] + "-dark");
                    item.logoScale = Float.parseFloat(strArrKnown[ANDROID_SETTINGS]);
                }
                arrayList.add(item);
            }
        }
        arrayList.add(shortcut(ALL_APPS, "all", Ui.tr("Todos os Apps", "All Apps", "Todas las apps"), "apps"));
        return arrayList;
    }

    static List<String[]> shelfCandidates(Context context) {
        PackageManager packageManager = context.getPackageManager();
        ArrayList arrayList = new ArrayList();
        HashSet hashSet = new HashSet();
        String[][] strArr = SHELF;
        int length = strArr.length;
        for (int i = APP; i < length; i += LIVE_TV) {
            String[] strArr2 = strArr[i];
            if (launchIntent(packageManager, strArr2[2]) != null && hashSet.add(strArr2[2])) {
                arrayList.add(new String[]{strArr2[2], strArr2[LIVE_TV]});
            }
        }
        ArrayList arrayList2 = new ArrayList();
        for (ResolveInfo resolveInfo : packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LEANBACK_LAUNCHER"), APP)) {
            String str = resolveInfo.activityInfo.packageName;
            if (!str.equals(context.getPackageName()) && !HIDDEN.contains(str) && hashSet.add(str)) {
                arrayList2.add(new String[]{str, String.valueOf(resolveInfo.loadLabel(packageManager))});
            }
        }
        Collections.sort(arrayList2, new Comparator() { // from class: io.freemytv.HomeApps.5
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return HomeApps.lambda$shelfCandidates$0((String[]) obj, (String[]) obj2);
            }
        });
        arrayList.addAll(arrayList2);
        return arrayList;
    }

    private static Bitmap shelfLogo(Context context, String str, String str2, String str3, boolean z) {
        Map<String, Bitmap> map = LOGOS;
        synchronized (map) {
            if (map.containsKey(str)) {
                return map.get(str);
            }
            Bitmap bitmapOwnLogo = ownLogo(context, str);
            File fileLogoFile = logoFile(context, str, str2);
            File file = new File(fileLogoFile.getPath() + ".none");
            if (bitmapOwnLogo == null && fileLogoFile.exists()) {
                bitmapOwnLogo = BitmapFactory.decodeFile(fileLogoFile.getPath());
            }
            if (bitmapOwnLogo == null) {
                if (file.exists()) {
                    bitmapOwnLogo = null;
                } else {
                    if (!z) {
                        return null;
                    }
                    bitmapOwnLogo = bannerLogo(context, str2, str3.equals("tint"), str3.equals("play"));
                    saveLogo(bitmapOwnLogo, fileLogoFile, file);
                }
            }
            if (bitmapOwnLogo != null) {
                bitmapOwnLogo.setHasMipMap(true);
            }
            synchronized (map) {
                map.put(str, bitmapOwnLogo);
            }
            return bitmapOwnLogo;
        }
    }

    static List<String> shelfPackages(Context context) {
        List<String> listShelf = Prefs.shelf();
        if (listShelf != null) {
            return listShelf;
        }
        ArrayList arrayList = new ArrayList();
        PackageManager packageManager = context.getPackageManager();
        String[][] strArr = SHELF;
        int length = strArr.length;
        for (int i = APP; i < length; i += LIVE_TV) {
            String[] strArr2 = strArr[i];
            if (arrayList.size() < 8 && launchIntent(packageManager, strArr2[2]) != null) {
                arrayList.add(strArr2[2]);
            }
        }
        return arrayList;
    }

    private static Item shortcut(int i, String str, String str2, String str3) {
        Item item = new Item();
        item.kind = i;
        item.key = str;
        item.label = str2;
        item.symbol = str3;
        return item;
    }

    static List<Item> shortcuts(Context context) {
        ArrayList arrayList = new ArrayList();
        if (liveTv(context) != null) {
            arrayList.add(shortcut(LIVE_TV, "live", Ui.tr("TV ao Vivo", "Live TV"), "tv"));
        }
        arrayList.addAll(inputs(context));
        arrayList.add(shortcut(ALL_APPS, "all", Ui.tr("Todos os Apps", "All Apps"), "apps"));
        return arrayList;
    }

    private static void smooth(float[][] fArr, int i) {
        int length = fArr.length;
        int i2 = i / 2;
        float[][] fArr2 = new float[length][];
        for (int i3 = APP; i3 < length; i3 += LIVE_TV) {
            fArr2[i3] = (float[]) fArr[i3].clone();
        }
        for (int i4 = APP; i4 < length; i4 += LIVE_TV) {
            float[] fArr3 = new float[ALL_APPS];
            int i5 = APP;
            for (int iMax = Math.max(APP, i4 - i2); iMax <= Math.min(length - 1, i4 + i2); iMax += LIVE_TV) {
                for (int i6 = APP; i6 < ALL_APPS; i6 += LIVE_TV) {
                    fArr3[i6] = fArr3[i6] + fArr2[iMax][i6];
                }
                i5 += LIVE_TV;
            }
            for (int i7 = APP; i7 < ALL_APPS; i7 += LIVE_TV) {
                fArr[i4][i7] = fArr3[i7] / i5;
            }
        }
    }

    private static float smoothstep(float f, float f2, float f3) {
        float fClamp = clamp((f3 - f) / (f2 - f));
        return fClamp * fClamp * (3.0f - (fClamp * 2.0f));
    }

    private static Item special(Context context, int i, String str, String str2, String str3) {
        Item itemShortcut = shortcut(i, str, str2, str3);
        itemShortcut.tile = symbolTile(context, str, str3);
        itemShortcut.appIcon = symbolIcon(context, str3);
        return itemShortcut;
    }

    private static Bitmap symbolIcon(Context context, String str) {
        String str2 = "symbol:" + str;
        LruCache<String, Bitmap> lruCache = APP_ICONS;
        synchronized (lruCache) {
            Bitmap bitmap = lruCache.get(str2);
            if (bitmap != null && !bitmap.isRecycled()) {
                return bitmap;
            }
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(TILE_W, TILE_W, Bitmap.Config.ARGB_8888);
            Symbols.draw(context, new Canvas(bitmapCreateBitmap), str, 192.0f, 192.0f, 136.0f, -218103809);
            synchronized (lruCache) {
                lruCache.put(str2, bitmapCreateBitmap);
            }
            return bitmapCreateBitmap;
        }
    }

    private static synchronized Bitmap symbolTile(Context context, String str, String str2) {
        Map<String, Bitmap> map = TILES;
        if (map.containsKey(str)) {
            return map.get(str);
        }
        Bitmap bitmapDarkTile = darkTile();
        Symbols.draw(context, new Canvas(bitmapDarkTile), str2, 192.0f, 108.0f, 77.76f, -218103809);
        bitmapDarkTile.setHasMipMap(true);
        map.put(str, bitmapDarkTile);
        return bitmapDarkTile;
    }

    private static Bitmap trim(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int[] iArr = new int[width];
        int i = -1;
        int i2 = -1;
        int i3 = width;
        int i4 = height;
        int i5 = APP;
        while (i5 < height) {
            Bitmap bitmap2 = bitmap;
            bitmap2.getPixels(iArr, APP, width, APP, i5, width, LIVE_TV);
            for (int i6 = APP; i6 < width; i6 += LIVE_TV) {
                if ((iArr[i6] >>> 24) > 10) {
                    if (i5 < i4) {
                        i4 = i5;
                    }
                    if (i6 < i3) {
                        i3 = i6;
                    }
                    if (i6 > i2) {
                        i2 = i6;
                    }
                    i = i5;
                }
            }
            i5 += LIVE_TV;
            bitmap = bitmap2;
        }
        Bitmap bitmap3 = bitmap;
        return i < 0 ? bitmap3 : Bitmap.createBitmap(bitmap3, i3, i4, (i2 - i3) + LIVE_TV, (i - i4) + LIVE_TV);
    }

    private static Bitmap trimLogo(Bitmap bitmap) {
        Bitmap bitmapTrim = trim(bitmap);
        int iMax = Math.max(2, Math.round(Math.max(bitmapTrim.getWidth(), bitmapTrim.getHeight()) * 0.02f));
        int i = iMax * 2;
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmapTrim.getWidth() + i, bitmapTrim.getHeight() + i, Bitmap.Config.ARGB_8888);
        float f = iMax;
        new Canvas(bitmapCreateBitmap).drawBitmap(bitmapTrim, f, f, (Paint) null);
        return bitmapCreateBitmap;
    }

    static synchronized void trimMemory(int i) {
        if (i >= 15 || i >= 80) {
            LruCache<String, Bitmap> lruCache = APP_ICONS;
            synchronized (lruCache) {
                lruCache.evictAll();
            }
            TILES.clear();
            LOGOS.clear();
        } else if (i >= 20 || i >= 60) {
            LruCache<String, Bitmap> lruCache2 = APP_ICONS;
            synchronized (lruCache2) {
                lruCache2.evictAll();
            }
        }
    }

    static String tunerInput(Context context) {
        String id;
        TvInputManager tvInputManager = (TvInputManager) context.getSystemService("tv_input");
        String id2 = null;
        if (tvInputManager == null) {
            return null;
        }
        try {
            id = null;
            for (TvInputInfo tvInputInfo : tvInputManager.getTvInputList()) {
                try {
                    if (tvInputInfo.getType() == 0 && !tvInputInfo.isPassthroughInput()) {
                        if (tvInputInfo.getServiceInfo() != null && tvInputInfo.getServiceInfo().applicationInfo != null && (tvInputInfo.getServiceInfo().applicationInfo.flags & LIVE_TV) != 0) {
                            if (tvInputInfo.getId().contains("/HW")) {
                                return tvInputInfo.getId();
                            }
                            if (id2 == null) {
                                id2 = tvInputInfo.getId();
                            }
                        }
                        if (id == null) {
                            id = tvInputInfo.getId();
                        }
                    }
                } catch (RuntimeException unused) {
                }
            }
        } catch (RuntimeException unused2) {
            id = null;
        }
        return id2 != null ? id2 : id;
    }

    private static void vivid(float[] fArr, float[] fArr2) {
        float[] fArr3 = new float[ALL_APPS];
        Color.RGBToHSV(Math.round(fArr[APP] * 255.0f), Math.round(fArr[LIVE_TV] * 255.0f), Math.round(fArr[2] * 255.0f), fArr3);
        fArr3[LIVE_TV] = Math.max(fArr3[LIVE_TV], 0.55f);
        fArr3[2] = 1.0f;
        int iHSVToColor = Color.HSVToColor(fArr3);
        fArr2[APP] = ((iHSVToColor >> 16) & 255) / 255.0f;
        fArr2[LIVE_TV] = ((iHSVToColor >> 8) & 255) / 255.0f;
        fArr2[2] = (iHSVToColor & 255) / 255.0f;
    }
}
