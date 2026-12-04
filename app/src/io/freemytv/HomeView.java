package io.freemytv;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.ComponentCallbacks2;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import java.util.HashSet;
import java.util.Set;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.media.tv.TvContract;
import android.media.tv.TvInputInfo;
import android.media.tv.TvInputManager;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.os.SystemClock;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.Choreographer;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeProvider;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
final class HomeView extends ViewGroup implements Choreographer.FrameCallback, HomeData.Listener, Recs.Listener {
    private static final float BUTTON = 56.0f;
    private static final float CAPSULE_H = 68.0f;
    private static final float CAPSULE_TOP = 46.0f;
    private static final float CARDS_H = 300.0f;
    private static final float CARDS_TOP = 708.0f;
    private static final int COLUMNS = 5;
    private static final float CONTENT_R = 1840.0f;
    private static final float DEEP_BLUR = 30.0f;
    private static final int DOWN_COLOR = -47814;
    private static final int DRAWER = 5;
    private static final long FADE_MS = 800;
    private static final float FOCUS_GROW = 0.2f;
    private static final int GRID = 9;
    private static final float GRID_GAP = 50.0f;
    private static final float GRID_H = 300.0f;
    private static final float GRID_RADIUS = 30.0f;
    private static final float GRID_ROW = 390.0f;
    private static final float GRID_TOP = 170.0f;
    private static final float GRID_W = 300.0f;
    private static final int HERO = 1;
    private static final float HERO_TITLE_W = 900.0f;
    private static final long HOLD_MS = 500;
    private static final int INK = -14935010;
    private static final float LIFT_GROW = 0.08f;
    private static final float L_BOTTOM_H = 120.0f;
    private static final float L_BOTTOM_TOP = 872.0f;
    private static final float L_BUTTON = 68.0f;
    private static final float L_BUTTON_CY = 103.0f;
    private static final float L_BUTTON_GAP = 20.0f;
    private static final float L_CARDS_TOP = 262.0f;
    private static final float L_CARD_GAP = 40.0f;
    private static final float L_CARD_H = 442.0f;
    private static final float L_CLOCK_BASE = 330.0f;
    private static final float L_DATE_BASE = 175.0f;
    private static final int L_DIM = -9539981;
    private static final int L_FAINT = -7434605;
    private static final int L_INK = -14869217;
    private static final float L_PLATTER_TOP = 708.0f;
    private static final float L_QUOTES_BASE = 694.0f;
    private static final float L_TABBAR_H = 68.0f;
    private static final float L_TABBAR_TOP = 158.0f;
    private static final float L_TALL_W = 320.0f;
    private static final float L_TILE_H = 138.0f;
    private static final float L_TITLE_BASE = 130.0f;
    private static final float MARGIN = 80.0f;
    private static final long NIGHT_MS = 2000;
    private static final int PLATTER = 3;
    private static final float ROW_H = 126.0f;
    private static final float ROW_TITLE = 518.0f;
    private static final float ROW_TOP = 540.0f;
    private static final float SHADOW_BLUR = 26.0f;
    private static final int SHEET = 6;
    private static final float SHELF_PAD = 40.0f;
    private static final float SHIFT = 560.0f;
    private static final int SKY = 0;
    private static final int SMOKE = -15658733;
    private static final int STATUS = 2;
    private static final int TILES = 4;
    private static final float TILE_GAP = 48.0f;
    private static final float TILE_MAX_W = 270.0f;
    private static final float TILE_RADIUS = 22.0f;
    private static final Map<String, int[]> TILE_STYLE;
    private static final int TOAST = 7;
    private static final long TOAST_MS = 6000;
    private static final int UP_COLOR = -13577896;
    private static final int VISIBLE_ROWS = 2;
    private static final int WHITE = -657929;
    private static final int WIDGETS = 8;
    private static final float WIGGLE_DEG = 1.5f;
    private static final long WIGGLE_MS = 300;
    private static final int Z_BOTTOM = 6;
    private static final int Z_CARDS = 5;
    private static final int Z_DRAWER = 3;
    private static final int Z_HERO = 1;
    private static final int Z_INPUTS = 7;
    private static final int Z_SHELF = 2;
    private static final int Z_STATUS = 0;
    private static final int Z_TOP = 4;
    private final RectF a11yRect;
    private final Activity activity;
    private boolean backDown;
    private long bgFadeAt;
    private Backdrop bgFrom;
    private Backdrop bgTo;
    private Paint bigTemp;
    private final Paint bitmapPaint;
    private final Paint border;
    private Paint botCardBg;
    private Paint botCardBorder;
    private Paint botCenterLabel;
    private Paint botChevron;
    private Paint botFill;
    private Paint botFocusGlow;
    private Paint botFocusRing;
    private Paint botSeparator;
    private Paint botSubtitle;
    private Paint botTitle;
    private Paint botTrack;
    private final RectF bottomCardRect;
    /** Scratch rectangles for drawBottomCard: nothing allocated while drawing. */
    private final RectF botBar = new RectF(), botIcon = new RectF();
    private final Spring[] bottomFocus;
    private final Bitmap[] bottomIcons;
    private int bottomIndex;
    private final RectF[] bottomSectionRects;
    private String btSub;
    private String btTitle;
    private Paint buttonPaint;
    private float capsuleInfoW;
    private final RectF capsuleRect;
    private Paint capsuleText;
    private Paint cardDim;
    private Paint cardDimRight;
    private final Spring[] cardFocus;
    private int cardIndex;
    private final RectF[] cardRects;
    private LinearGradient cardSheen;
    private float cardSheenH;
    private Paint cardText;
    private Paint cardTitle;
    private List<Recs.Pick> cards;
    private final RectF cell;
    private Paint changePaint;
    private final String[] changeText;
    private String cleanSub;
    private String cleanTitle;
    private final Click click;
    private final Path clip;
    private long clockMinute;
    private Paint clockPaint;
    private String clockText;
    private Paint clockWeather;
    private Paint clockWeatherDetail;
    private final Map<String, Bitmap> crispLogos;
    private final HomeData data;
    private String dateText;
    private final Spring drawer;
    private boolean drawerDirty;
    private Spring[] drawerFocus;
    private int drawerIndex;
    private int drawerInputs;
    private List<HomeApps.Item> drawerItems;
    private Paint drawerLabel;
    private final Layer drawerLayer;
    private boolean drawerOpen;
    private RectF[] drawerRects;
    private boolean drawerWasMoving;
    private final Paint fill;
    private final TextPaint fitPaint;
    private final RectF focusedCell;
    private final int[] frostMix;
    private final int[] frostNight;
    private final int[] glassNight;
    private final RectF gridCell;
    private boolean gridDirty;
    private Spring[] gridFocus;
    private int gridIndex;
    private TextPaint gridLabel;
    private StaticLayout[] gridLabels;
    private int h;
    private final Paint halo;
    private final Handler handler;
    private Paint headerActiveFill;
    private Paint headerInactiveFill;
    private Paint headerPillBorder;
    private Paint headerPillGlow;
    private final RectF[] headerPillRects;
    private Paint headerTextActive;
    private Paint headerTextInactive;
    private Hero hero;
    private final RectF heroButton;
    private boolean heroDirty;
    private long heroFadeAt;
    private final Spring heroFocus;
    private Hero heroFrom;
    private final Layer heroLayer;
    private int heroSlide;
    private String highLow;
    private boolean holdArmed;
    private final Runnable holdStart;
    private Paint hourPaint;
    private Paint hourTemp;
    private final String[] hourTempText;
    private final String[] hourText;
    private boolean idle;
    private final Paint imageFill;
    private final Matrix imageMatrix;
    private final Paint imagePaint;
    private final Map<Bitmap, BitmapShader> imageShaders;
    private final TvInputManager.TvInputCallback inputCallback;
    private Paint inputsChevronActive;
    private Paint inputsChevronInactive;
    private Paint inputsCircleActive;
    private Paint inputsCircleInactive;
    private Paint inputsDivider;
    private int inputsIndex;
    private boolean inputsMenuOpen;
    private final RectF inputsPanelRect;
    private Paint inputsRowActiveFill;
    private Paint inputsRowBorder;
    private final Spring[] inputsRowFocus;
    private Paint inputsRowGlow;
    private final RectF[] inputsRowRects;
    private Paint inputsTextActive;
    private Paint inputsTextInactive;
    private float k;
    private Paint lCardMeta;
    private Paint lCardTitle;
    private Paint lClock;
    private Paint lClockQuote;
    private Paint lDate;
    private Paint lQuote;
    private Paint lTab;
    private Paint lTabOn;
    private Paint lTip;
    private Paint lTitle;
    private Paint labelPaint;
    private long lastNanos;
    private long lastStep;
    private int liftIndex;
    private final List<HomeApps.Item> lightButtons;
    private LinearGradient[] lightRims;
    private float[] lightShaderW;
    private LinearGradient[] lightSheens;
    private Paint metaPaint;
    private boolean motionDirty;
    private final Spring moveLift;
    private final int[] neutralFrostPx;
    private final int[] neutralGlassPx;
    private float night;
    private long nightAt;
    private float nightFrom;
    private boolean nightPair;
    private boolean nightTarget;
    private String nowTemp;
    private boolean okDown;
    private boolean okHeld;
    private List<HomeApps.Item> others;
    private int pickIndex;
    private List<Recs.Pick> picks;
    private final Layer platter;
    private final RectF platterRect;
    private Paint pricePaint;
    private final String[] priceText;
    private Paint quotePaint;
    private Quotes quotes;
    private final RectF quotesCard;
    private final Snapshot quotesSnapshot;
    private float ramRatio;
    private String ramText;
    private String ramTitle;
    private final Recs recs;
    private final Runnable reloadSoon;
    private boolean reorderAnim;
    private long reorderAt;
    private List<HomeApps.Item> reorderOrigin;
    private boolean reordering;
    private long resumedAt;
    private final Paint rim;
    private Paint rowTitle;
    private boolean running;
    private final Scene scene;
    private final RectF screen;
    private final Spring scroll;
    private final Paint shadow;
    private final Paint shadowDeep;
    private final Paint shadowSoft;
    private final Shadows shadows;
    private final Paint sheen;
    private final Spring sheet;
    private final Layer sheetLayer;
    private boolean sheetOpen;
    private Paint sheetTitle;
    private List<HomeApps.Item> shelf;
    private Paint shelfFocusBorder;
    private Paint shelfFocusGlow;
    private int shelfIndex;
    private Paint shelfTileBg;
    private final Layer sky;
    private final Spoken spoken;
    private Paint staleQuote;
    private String staleText;
    private final Layer status;
    private boolean statusDirty;
    private Spring[] statusFocus;
    private int statusIndex;
    private List<HomeApps.Item> statusItems;
    private RectF[] statusRects;
    private float storageRatio;
    private String storageText;
    private String storageTitle;
    private String sunriseText;
    private String sunsetText;
    private int tab;
    private String textLanguage;
    private long textMinute;
    private int textPrefs;
    private long textPricesAt;
    private HomeData.Weather textWeather;
    private final Runnable tick;
    private final Paint tileFill;
    private Spring[] tileFocus;
    private LinearGradient tileGlow;
    private RectF[] tileRects;
    private float tileShaderH;
    private LinearGradient[] tileShaders;
    private Spring[] tileSlide;
    private final Layer tiles;
    private boolean tilesDirty;
    private Paint tipPaint;
    private TextPaint titlePaint;
    private final RectF tmp;
    private StaticLayout toast;
    private long toastAt;
    private final Layer toastLayer;
    private TextPaint toastPaint;
    private final ArrayDeque<String> toasts;
    private final Spring[] topFocus;
    private int topIndex;
    private final RectF[] topRects;
    private final TvInputManager tvInputs;
    private final SharedPreferences ui;
    private final Paint veil;
    private float veilAmount;
    private int veilColor;
    private ColorFilter veilFilter;
    private int w;
    private int wallpaperIndex;
    /** The glass made from the home wallpaper: the photo behind the panels is always the wallpaper. */
    private Backdrop wallBackdrop;
    /** Wallpaper.clockToneVersion the text on the photo was last colored for. */
    private int clockTone = -1;
    private final RectF weatherCard;
    private final Snapshot weatherSnapshot;
    private String weatherTitle;
    private final PorterDuffColorFilter whiteLogo;
    private int widgetIndex;
    private String wifiSub;
    private String wifiTitle;
    private float wiggle;
    private int zone;
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor();
    private static final String[] TABS = {"Explorar", "Filmes", "Séries"};
    private static final String[] TABS_RU = {"Обзор", "Фильмы", "Сериалы"};
    private static final String[] TABS_EN = {"Explore", "Movies", "Shows"};
    private static final String[] TABS_ES = {"Explorar", "Películas", "Series"};
    private static final String[] TABS_DE = {"Entdecken", "Filme", "Serien"};
    private static final String[] TAB_KIND = {null, "movie", "tv"};

    private static final class Hero {
        boolean button;
        boolean clock;
        int dot;
        int dots;
        String label;
        String meta;
        String title;
        StaticLayout titleLayout;

        private Hero() {
            this.label = "";
            this.title = "";
            this.meta = "";
        }

        boolean sameText(Hero hero) {
            return hero != null && this.clock == hero.clock && this.label.equals(hero.label) && this.title.equals(hero.title) && this.meta.equals(hero.meta);
        }
    }

    private final class Layer extends View {
        private final int kind;

        Layer(Context context, int i) {
            super(context);
            this.kind = i;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            if (HomeView.this.labelPaint == null) {
                return;
            }
            canvas.translate(-getLeft(), -getTop());
            Scene scene = HomeView.this.scene;
            int i = this.kind;
            scene.setOffset(0.0f, (i == 5 || i == 2) ? 0.0f : getTranslationY());
            switch (this.kind) {
                case 0:
                    HomeView.this.drawSky(canvas);
                    break;
                case 1:
                    HomeView.this.drawLightTop(canvas);
                    break;
                case 2:
                    HomeView.this.drawLightButtons(canvas);
                    break;
                case 3:
                    HomeView.this.drawPlatter(canvas);
                    break;
                case 4:
                    HomeView.this.drawTiles(canvas);
                    break;
                case 5:
                    HomeView.this.drawDrawer(canvas);
                    break;
                case 6:
                    HomeView.this.drawSheet(canvas);
                    break;
                default:
                    HomeView.this.drawToast(canvas);
                    break;
            }
            HomeView.this.scene.setOffset(0.0f, 0.0f);
        }
    }

    private final class Quotes {
        final float cap;
        final int[] coins;
        final float[] glyphs;
        final float halfCap;
        final double[] prices;
        final float size;
        final String[] values;
        final float[] widths;

        Quotes(int[] iArr, double[] dArr, Paint paint) {
            this.coins = iArr;
            this.size = paint.getTextSize();
            this.cap = Ui.cap(paint);
            this.halfCap = Ui.halfCap(paint);
            int length = iArr.length;
            this.prices = new double[length];
            this.values = new String[length];
            this.glyphs = new float[length];
            this.widths = new float[length];
            for (int i = 0; i < length; i++) {
                double[] dArr2 = this.prices;
                double d = dArr[iArr[i]];
                dArr2[i] = d;
                this.values[i] = HomeData.compact(d);
                this.glyphs[i] = Glyphs.width(HomeView.this.getContext(), HomeData.COINS[iArr[i]], this.cap);
                this.widths[i] = paint.measureText(this.values[i]);
            }
        }

        boolean matches(int[] iArr, double[] dArr, float f) {
            if (iArr != this.coins || f != this.size) {
                return false;
            }
            int i = 0;
            while (true) {
                int[] iArr2 = this.coins;
                if (i >= iArr2.length) {
                    return true;
                }
                if (Double.compare(dArr[iArr2[i]], this.prices[i]) != 0) {
                    return false;
                }
                i++;
            }
        }
    }

    private static final class Snapshot {
        private Bitmap bitmap;
        private String key;

        private Snapshot() {
            this.key = "";
        }

        void draw(Canvas canvas, RectF rectF, String str, Consumer<Canvas> consumer) {
            int iRound = Math.round(rectF.left);
            int iRound2 = Math.round(rectF.top);
            int iMax = Math.max(1, Math.round(rectF.right) - iRound);
            int iMax2 = Math.max(1, Math.round(rectF.bottom) - iRound2);
            Bitmap bitmap = this.bitmap;
            if (bitmap == null || bitmap.getWidth() != iMax || this.bitmap.getHeight() != iMax2) {
                this.bitmap = Bitmap.createBitmap(iMax, iMax2, Bitmap.Config.ARGB_8888);
                this.key = "";
            }
            if (!str.equals(this.key)) {
                this.bitmap.eraseColor(0);
                Canvas canvas2 = new Canvas(this.bitmap);
                canvas2.translate(-iRound, -iRound2);
                consumer.accept(canvas2);
                this.key = str;
            }
            canvas.drawBitmap(this.bitmap, iRound, iRound2, (Paint) null);
        }
    }

    static {
        HashMap map = new HashMap();
        TILE_STYLE = map;
        map.put("netflix", new int[]{-16119286, -16777216, 0});
        map.put("youtube", new int[]{INK, -16185078, 0});
        map.put("globoplay", new int[]{-30177, -53926, 1});
        map.put("prime", new int[]{-13981441, -16095020, 1});
        map.put("disney", new int[]{-15256188, -16247745, 0});
        map.put("max", new int[]{-10735384, -14543228, 0});
        map.put("appletv", new int[]{INK, -16777216, 0});
    }

    HomeView(Activity activity) {
        super(activity);
        this.scene = new Scene();
        this.handler = new Handler(Looper.getMainLooper());
        this.spoken = new Spoken(this, new Spoken.Source() { // from class: io.freemytv.HomeView.1
            @Override // io.freemytv.Spoken.Source
            public boolean bounds(int i, Rect rect) {
                return HomeView.this.a11yBounds(i, rect);
            }

            @Override // io.freemytv.Spoken.Source
            public void click(int i) {
                HomeView.this.activate();
            }

            @Override // io.freemytv.Spoken.Source
            public boolean clickable(int i) {
                return (i - 1) / 1000 != HomeView.WIDGETS;
            }

            @Override // io.freemytv.Spoken.Source
            public void focus(int i) {
                HomeView.this.a11yFocus(i);
            }

            @Override // io.freemytv.Spoken.Source
            public int focused() {
                return HomeView.this.a11yFocused();
            }

            @Override // io.freemytv.Spoken.Source
            public void items(List<Integer> list) {
                HomeView.this.a11yItems(list);
            }

            @Override // io.freemytv.Spoken.Source
            public String text(int i) {
                return HomeView.this.a11yText(i);
            }
        });
        this.a11yRect = new RectF();
        this.zone = 2;
        this.glassNight = new int[129600];
        this.frostNight = new int[20736];
        this.neutralGlassPx = new int[129600];
        this.neutralFrostPx = new int[20736];
        this.cards = new ArrayList();
        this.topFocus = new Spring[6];
        this.topRects = new RectF[6];
        this.cardFocus = new Spring[3];
        this.cardRects = new RectF[3];
        this.lightButtons = new ArrayList();
        this.shelf = new ArrayList();
        this.tileFocus = new Spring[0];
        this.tileRects = new RectF[0];
        this.crispLogos = new HashMap();
        this.whiteLogo = new PorterDuffColorFilter(-1, PorterDuff.Mode.SRC_IN);
        this.platterRect = new RectF();
        this.bottomCardRect = new RectF();
        this.bottomSectionRects = new RectF[5];
        this.bottomFocus = new Spring[5];
        this.bottomIndex = 0;
        this.bottomIcons = new Bitmap[5];
        this.headerPillRects = new RectF[3];
        this.inputsPanelRect = new RectF();
        this.inputsRowRects = new RectF[7];
        this.inputsRowFocus = new Spring[7];
        this.inputsIndex = 0;
        this.inputsMenuOpen = false;
        this.wifiTitle = "Wi-Fi";
        this.wifiSub = "Conectado";
        this.btTitle = "Bluetooth";
        this.btSub = "Desactivado";
        this.cleanTitle = "Liberar caché";
        this.cleanSub = "Optimizar TV";
        this.storageTitle = "Almacenamiento";
        this.storageText = "";
        this.storageRatio = 0.0f;
        this.ramTitle = "Memoria";
        this.ramText = "";
        this.ramRatio = 0.0f;
        this.liftIndex = -1;
        this.tileSlide = new Spring[0];
        this.moveLift = new Spring(0.3f, 0.72f, 0.0f);
        this.holdStart = new Runnable() { // from class: io.freemytv.HomeView.15
            @Override // java.lang.Runnable
            public final void run() {
                HomeView.this.m8lambda$new$0$iofreemytvHomeView();
            }
        };
        this.statusItems = new ArrayList();
        this.statusFocus = new Spring[0];
        this.statusRects = new RectF[0];
        this.capsuleRect = new RectF();
        this.picks = new ArrayList();
        this.heroSlide = 1;
        this.heroFocus = new Spring(0.28f, 0.85f, 0.0f);
        this.heroButton = new RectF();
        this.frostMix = new int[20736];
        this.drawerItems = new ArrayList();
        this.drawerFocus = new Spring[0];
        this.drawerRects = new RectF[0];
        this.weatherCard = new RectF();
        this.quotesCard = new RectF();
        this.drawer = new Spring(0.46f, 0.92f, 0.0f);
        this.others = new ArrayList();
        this.gridFocus = new Spring[0];
        this.sheet = new Spring(0.38f, 0.9f, 0.0f);
        this.scroll = new Spring(0.34f, 1.0f, 0.0f);
        this.focusedCell = new RectF();
        this.toasts = new ArrayDeque<>();
        this.motionDirty = true;
        this.k = 1.0f;
        this.clockText = "";
        this.dateText = "";
        this.wallpaperIndex = -1;
        this.clockMinute = -1L;
        this.bitmapPaint = new Paint(3);
        this.imagePaint = new Paint(6);
        this.shadow = new Paint(1);
        this.shadowSoft = new Paint(1);
        this.shadowDeep = new Paint(1);
        this.halo = new Paint(1);
        this.shadows = new Shadows();
        this.imageShaders = new WeakHashMap();
        this.imageMatrix = new Matrix();
        this.imageFill = new Paint(3);
        this.border = new Paint(1);
        this.rim = new Paint(1);
        this.sheen = new Paint(1);
        this.veil = new Paint(1);
        this.fill = new Paint(1);
        this.tileFill = new Paint(1);
        this.clip = new Path();
        this.tmp = new RectF();
        this.cell = new RectF();
        this.screen = new RectF();
        this.fitPaint = new TextPaint();
        this.gridCell = new RectF();
        this.tileShaders = new LinearGradient[0];
        this.lightSheens = new LinearGradient[0];
        this.lightRims = new LinearGradient[0];
        this.lightShaderW = new float[0];
        this.veilAmount = -1.0f;
        this.textPricesAt = -1L;
        this.textMinute = -1L;
        this.textPrefs = -1;
        this.hourText = new String[6];
        this.hourTempText = new String[6];
        this.priceText = new String[HomeData.COINS.length];
        this.changeText = new String[HomeData.COINS.length];
        this.reloadSoon = new Runnable() { // from class: io.freemytv.HomeView.16
            @Override // java.lang.Runnable
            public final void run() {
                HomeView.this.reload();
            }
        };
        this.inputCallback = new TvInputManager.TvInputCallback() { // from class: io.freemytv.HomeView.2
            @Override // android.media.tv.TvInputManager.TvInputCallback
            public void onInputAdded(String str) {
                HomeView.this.reloadSoon();
            }

            @Override // android.media.tv.TvInputManager.TvInputCallback
            public void onInputRemoved(String str) {
                HomeView.this.reloadSoon();
            }

            @Override // android.media.tv.TvInputManager.TvInputCallback
            public void onInputStateChanged(String str, int i) {
                HomeView.this.reloadSoon();
            }
        };
        this.tick = new Runnable() { // from class: io.freemytv.HomeView.3
            @Override // java.lang.Runnable
            public void run() {
                if (HomeView.this.running) {
                    HomeView.this.wake();
                    HomeView.this.data.refreshIfStale();
                    HomeView.this.recs.refreshIfStale();
                    HomeView.this.checkNotices();
                    HomeView.this.updatePalette();
                    HomeView.this.checkWallpaper();
                    if (Wallpaper.clockToneVersion != HomeView.this.clockTone) {
                        // The new photo was measured: the clock and the text on it take its colors.
                        HomeView.this.clockTone = Wallpaper.clockToneVersion;
                        HomeView.this.invalidateAll();
                    }
                    HomeView.this.checkNight(true);
                    HomeView.this.updatePicks();
                    HomeView.this.updateSystemStats();
                    HomeView.this.handler.postDelayed(this, 15000L);
                }
            }
        };
        this.weatherSnapshot = new Snapshot();
        this.quotesSnapshot = new Snapshot();
        this.activity = activity;
        this.data = HomeData.get(activity);
        this.recs = Recs.get(activity);
        this.click = new Click(activity);
        this.ui = activity.getSharedPreferences("home-ui", 0);
        this.tvInputs = (TvInputManager) activity.getSystemService("tv_input");
        setFocusable(true);
        this.sky = new Layer(activity, 0);
        Layer layer = new Layer(activity, 1);
        this.heroLayer = layer;
        Layer layer2 = new Layer(activity, 2);
        this.status = layer2;
        Layer layer3 = new Layer(activity, 3);
        this.platter = layer3;
        Layer layer4 = new Layer(activity, 4);
        this.tiles = layer4;
        Layer layer5 = new Layer(activity, 5);
        this.drawerLayer = layer5;
        Layer layer6 = new Layer(activity, 6);
        this.sheetLayer = layer6;
        this.toastLayer = new Layer(activity, 7);
        View[] viewArr = {layer, layer2, layer3, layer4, layer5, layer6};
        for (int i = 0; i < 6; i++) {
            viewArr[i].setLayerType(Ui.LEGACY ? 0 : 2, null);
        }
        View[] viewArr2 = {this.sky, this.heroLayer, this.status, this.platter, this.tiles, this.drawerLayer, this.sheetLayer, this.toastLayer};
        for (int i2 = 0; i2 < WIDGETS; i2++) {
            View view = viewArr2[i2];
            view.setImportantForAccessibility(2);
            addView(view);
        }
        setContentDescription("Free My TV");
        this.drawerLayer.setVisibility(4);
        for (int i3 = 0; i3 < 6; i3++) {
            this.topFocus[i3] = new Spring(0.26f, 0.85f, 0.0f);
            this.topRects[i3] = new RectF();
        }
        int i4 = 0;
        for (int i5 = 3; i4 < i5; i5 = 3) {
            this.cardFocus[i4] = new Spring(0.32f, 0.78f, 0.0f);
            this.cardRects[i4] = new RectF();
            i4++;
        }
        for (int i6 = 0; i6 < 5; i6++) {
            this.bottomFocus[i6] = new Spring(0.32f, 0.78f, 0.0f);
            this.bottomSectionRects[i6] = new RectF();
        }
        for (int i7 = 0; i7 < 3; i7++) {
            this.headerPillRects[i7] = new RectF();
        }
        for (int i8 = 0; i8 < 7; i8++) {
            this.inputsRowRects[i8] = new RectF();
            this.inputsRowFocus[i8] = new Spring(0.32f, 0.78f, 0.0f);
        }
        initBottomIcons(activity);
        updateSystemStats();
        makeLightButtons();
        this.recs.setLight(true);
        checkNight(false);
        this.sheetLayer.setVisibility(4);
        this.scene.setMotion(0.6f, 0.0f);
        updatePalette();
        setShelf(HomeApps.shelf(activity, false));
        setStatusItems(statusList(activity));
        setDrawerItems(drawerList(activity));
    }

    /** Where TalkBack draws its focus box for an item (group * 1000 + index + 1). */
    private boolean a11yBounds(int id, Rect out) {
        int group = (id - 1) / 1000, i = (id - 1) % 1000;
        float dy;
        switch (group) {
            case GRID: {
                if (!sheetOpen || i >= others.size()) return false;
                float x = (110 + (i % COLUMNS) * 350) * k;
                float y = (GRID_TOP + (i / COLUMNS - scroll.target) * GRID_ROW) * k;
                a11yRect.set(x, y, x + GRID_W * k, y + GRID_W * k);
                dy = 0;
                break;
            }
            case Z_TOP:
                if (i >= 3 + lightButtons.size()) return false;
                a11yRect.set(topRects[i]);
                dy = (i < 3 ? heroLayer : status).getTranslationY();
                break;
            case Z_CARDS:
                if (i >= Math.min(3, cards.size())) return false;
                a11yRect.set(cardRects[i]);
                dy = heroLayer.getTranslationY();
                break;
            case Z_SHELF:
                if (i >= tileRects.length) return false;
                a11yRect.set(tileRects[i]);
                dy = tiles.getTranslationY();
                break;
            case Z_DRAWER:
                if (i >= drawerRects.length) return false;
                a11yRect.set(drawerRects[i]);
                dy = drawerOpen ? 0 : h;
                break;
            case Z_BOTTOM:
                if (i >= bottomSectionRects.length || bottomSectionRects[i] == null) return false;
                a11yRect.set(bottomSectionRects[i]);
                dy = tiles.getTranslationY();
                break;
            case Z_INPUTS:
                if (i >= inputsRowRects.length || inputsRowRects[i] == null) return false;
                a11yRect.set(inputsRowRects[i]);
                dy = status.getTranslationY();
                break;
            case WIDGETS:
                if (!drawerOpen || i != 1 || !Prefs.quotes() || HomeData.active().length == 0) return false;
                a11yRect.set(quotesCard);
                dy = 0;
                break;
            default:
                return false;
        }
        a11yRect.offset(0, dy);
        float edge = 24 * k;
        if (a11yRect.top >= h - edge) a11yRect.set(a11yRect.left, h - edge, a11yRect.right, h);
        else if (a11yRect.bottom <= edge) a11yRect.set(a11yRect.left, 0, a11yRect.right, edge);
        a11yRect.round(out);
        return out.width() > 0 && out.height() > 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a11yFocus(int i) {
        wake();
        int i2 = i - 1;
        int i3 = i2 / 1000;
        int i4 = i2 % 1000;
        boolean z = this.sheetOpen;
        if (i3 == GRID) {
            if (!z || i4 >= this.others.size()) {
                return;
            }
            this.gridIndex = i4;
            retargetGrid(false);
            this.gridDirty = true;
            this.click.move();
            return;
        }
        if (z || this.reordering) {
            return;
        }
        switch (i3) {
            case 2:
                if (i4 >= this.shelf.size()) {
                    return;
                }
                if (this.drawerOpen) {
                    closeDrawer();
                }
                this.shelfIndex = i4;
                break;
            case 3:
                if (i4 >= this.drawerItems.size()) {
                    return;
                }
                if (!this.drawerOpen) {
                    openDrawer();
                }
                this.drawerIndex = i4;
                break;
            case 4:
                if (i4 >= this.lightButtons.size() + 3) {
                    return;
                }
                if (i4 < 3 && !picksOn()) {
                    return;
                }
                if (this.drawerOpen) {
                    closeDrawer();
                }
                this.topIndex = i4;
                if (i4 < 3) {
                    selectTab(i4);
                }
                break;
            case 5:
                if (i4 >= this.cards.size()) {
                    return;
                }
                if (this.drawerOpen) {
                    closeDrawer();
                }
                this.cardIndex = i4;
                break;
            case 6:
                if (i4 >= 5) {
                    return;
                }
                if (this.drawerOpen) {
                    closeDrawer();
                }
                this.bottomIndex = i4;
                break;
            case 7:
                if (i4 >= 7) {
                    return;
                }
                if (this.drawerOpen) {
                    closeDrawer();
                }
                this.zone = 7;
                this.inputsIndex = i4;
                this.inputsMenuOpen = true;
                break;
            case WIDGETS /* 8 */:
                if (!widgets().contains(Integer.valueOf(i4))) {
                    return;
                } else {
                    this.widgetIndex = i4;
                }
                break;
            default:
                return;
        }
        this.zone = i3;
        retarget(false);
        this.click.move();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int a11yFocused() {
        if (this.sheetOpen) {
            if (this.others.isEmpty()) {
                return -1;
            }
            return a11yId(GRID, this.gridIndex);
        }
        switch (this.zone) {
            case 2:
                if (this.shelf.isEmpty()) {
                    return -1;
                }
                return a11yId(2, this.shelfIndex);
            case 3:
                if (this.drawerItems.isEmpty()) {
                    return -1;
                }
                return a11yId(3, this.drawerIndex);
            case 4:
                return a11yId(4, this.topIndex);
            case 5:
                if (this.cardIndex < this.cards.size()) {
                    return a11yId(5, this.cardIndex);
                }
                return -1;
            case 6:
                return a11yId(6, this.bottomIndex);
            case 7:
                return a11yId(7, this.inputsIndex);
            case WIDGETS /* 8 */:
                return a11yId(WIDGETS, this.widgetIndex);
            default:
                return -1;
        }
    }

    private static int a11yId(int i, int i2) {
        return (i * 1000) + i2 + 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void a11yItems(List<Integer> list) {
        int i = 0;
        if (this.sheetOpen) {
            while (i < this.others.size()) {
                list.add(Integer.valueOf(a11yId(GRID, i)));
                i++;
            }
            return;
        }
        for (int i2 = picksOn() ? 0 : 3; i2 < this.lightButtons.size() + 3; i2++) {
            list.add(Integer.valueOf(a11yId(4, i2)));
        }
        for (int i3 = 0; i3 < Math.min(3, this.cards.size()); i3++) {
            list.add(Integer.valueOf(a11yId(5, i3)));
        }
        for (int i4 = 0; i4 < this.shelf.size(); i4++) {
            list.add(Integer.valueOf(a11yId(2, i4)));
        }
        for (int i5 = 0; i5 < 5; i5++) {
            list.add(Integer.valueOf(a11yId(6, i5)));
        }
        if (this.inputsMenuOpen || this.zone == 7) {
            for (int i6 = 0; i6 < 7; i6++) {
                list.add(Integer.valueOf(a11yId(7, i6)));
            }
        }
        while (i < this.drawerItems.size()) {
            list.add(Integer.valueOf(a11yId(3, i)));
            i++;
        }
        if (this.drawerOpen && Prefs.quotes() && HomeData.active().length > 0) {
            list.add(Integer.valueOf(a11yId(WIDGETS, 1)));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String a11yText(int i) {
        int i2 = i - 1;
        int i3 = i2 / 1000;
        int i4 = i2 % 1000;
        switch (i3) {
            case 2:
                if (!this.reordering || i4 != this.shelfIndex) {
                    return label(this.shelf, i4);
                }
                return Ui.tr("Movendo ", "Moving ", "Moviendo ") + label(this.shelf, i4) + Ui.tr(", posição ", ", position ", ", posición ") + (i4 + 1) + Ui.tr(" de ", " of ") + this.shelf.size();
            case 3:
                return label(this.drawerItems, i4);
            case 4:
                if (i4 >= 3) {
                    return label(this.lightButtons, i4 - 3);
                }
                return tabs()[i4] + Ui.tr(", aba ", ", tab ") + (i4 + 1) + Ui.tr(" de 3", " of 3");
            case 5:
                return i4 < this.cards.size() ? pickText(this.cards.get(i4)) : "";
            case 6:
                if (i4 == 0) {
                    return this.cleanTitle + ", " + this.cleanSub;
                }
                if (i4 == 1) {
                    return this.storageTitle + ", " + this.storageText;
                }
                if (i4 != 2) {
                    if (i4 != 3) {
                        return i4 != 4 ? "" : Ui.tr("Ajustes da TV", "TV Settings", "Ajustes del TV");
                    }
                    return Ui.tr("Ajustes de Início", "Home Settings", "Ajustes de inicio");
                }
                return this.ramTitle + ", " + this.ramText;
            case 7:
                return i4 < 7 ? new String[]{"DTV", "ATV", Ui.tr("Compósito", "Composite", "Compuesto"), "HDMI 1", "HDMI 2", "HDMI 3", "HDMI 4"}[i4] : "";
            case WIDGETS /* 8 */:
                return i4 == 1 ? quotesText() : "";
            case GRID /* 9 */:
                if (i4 >= this.others.size()) {
                    return "";
                }
                return label(this.others, i4) + ", " + (i4 + 1) + Ui.tr(" de ", " of ") + this.others.size();
            default:
                return "";
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void activate() {
        HomeApps.Item itemApp;
        RectF rectF;
        wake();
        if (this.reordering) {
            dropReorder();
            return;
        }
        int i = this.zone;
        if (i == 6) {
            this.click.open();
            activateBottom(this.bottomIndex);
            return;
        }
        if (i == 7) {
            this.click.open();
            tuneInput(this.inputsIndex);
            return;
        }
        if (i == 4 && this.topIndex == 3) {
            this.click.open();
            this.zone = 7;
            this.inputsIndex = 0;
            this.inputsMenuOpen = true;
            retarget(false);
            this.statusDirty = true;
            return;
        }
        if (i == 4 && this.topIndex == 4) {
            this.click.open();
            try {
                try {
                    this.activity.startActivity(new Intent("android.settings.WIFI_SETTINGS"));
                    return;
                } catch (Exception unused) {
                    this.activity.startActivity(new Intent("android.settings.SETTINGS"));
                    return;
                }
            } catch (Exception unused2) {
                return;
            }
        }
        boolean z = this.sheetOpen;
        if (z || i != WIDGETS) {
            if (z) {
                if (this.others.isEmpty()) {
                    return;
                }
                itemApp = this.others.get(this.gridIndex);
                rectF = this.focusedCell;
            } else if (i == 1) {
                Recs.Pick pickCurrentPick = currentPick();
                if (pickCurrentPick == null || pickCurrentPick.pkg == null) {
                    return;
                }
                itemApp = HomeApps.app(pickCurrentPick.pkg, Recs.serviceName(pickCurrentPick));
                rectF = this.heroButton;
            } else if (i == 0) {
                if (this.statusItems.isEmpty()) {
                    return;
                }
                itemApp = this.statusItems.get(this.statusIndex);
                rectF = this.statusRects[this.statusIndex];
            } else if (i == 3) {
                if (this.drawerItems.isEmpty()) {
                    return;
                }
                itemApp = this.drawerItems.get(this.drawerIndex);
                rectF = this.drawerRects[this.drawerIndex];
            } else if (i == 4) {
                int i2 = this.topIndex;
                if (i2 < 3) {
                    selectTab(i2);
                    return;
                } else {
                    itemApp = this.lightButtons.get(i2 - 3);
                    rectF = this.topRects[this.topIndex];
                }
            } else if (i == 5) {
                Recs.Pick pick = this.cardIndex < this.cards.size() ? this.cards.get(this.cardIndex) : null;
                if (pick == null || pick.pkg == null) {
                    return;
                }
                itemApp = HomeApps.app(pick.pkg, Recs.serviceName(pick));
                rectF = this.cardRects[this.cardIndex];
            } else {
                if (this.shelf.isEmpty()) {
                    return;
                }
                itemApp = this.shelf.get(this.shelfIndex);
                rectF = this.tileRects[this.shelfIndex];
            }
            HomeApps.Item item = itemApp;
            this.click.open();
            if (item.kind == 3) {
                openSheet();
                return;
            }
            if (item.kind != 7) {
                if (HomeApps.open(this.activity, item, this, Math.round(rectF.left), Math.round(rectF.top), Math.round(rectF.width()), Math.round(rectF.height()))) {
                    return;
                }
                showToast(Ui.tr("Não deu para abrir ", "Couldn't open ") + item.label + ".");
                return;
            }
            openDrawer();
            for (int i3 = 0; i3 < this.drawerItems.size(); i3++) {
                if (this.drawerItems.get(i3).kind == 2) {
                    this.drawerIndex = i3;
                    break;
                }
            }
            retarget(false);
        }
    }

    private void activateBottom(int i) {
        if (i == 0) {
            showCleanCacheDialog();
            return;
        }
        try {
            if (i == 1) {
                try {
                    this.activity.startActivity(new Intent("android.settings.INTERNAL_STORAGE_SETTINGS"));
                } catch (Exception unused) {
                    this.activity.startActivity(new Intent("android.settings.SETTINGS"));
                }
            } else if (i == 2) {
                performRamOptimize();
            } else if (i == 3) {
                this.activity.startActivity(new Intent(this.activity, (Class<?>) SettingsActivity.class));
            } else {
                if (i != 4) {
                    return;
                }
                this.activity.startActivity(new Intent("android.settings.SETTINGS"));
            }
        } catch (Exception unused2) {
        }
    }

    private static boolean aim(Spring[] springArr, int i, boolean z) {
        int i2 = 0;
        boolean z2 = false;
        while (i2 < springArr.length) {
            float f = i2 == i ? 1.0f : 0.0f;
            z2 |= springArr[i2].target != f;
            springArr[i2].target = f;
            if (z) {
                springArr[i2].snap(f);
            }
            i2++;
        }
        return z2;
    }

    private void applyTone() {
        this.lTitle.setColor(tone(L_INK, WHITE));
        this.lTab.setColor(tone(L_DIM, L_FAINT));
        this.lTabOn.setColor(tone(L_INK, WHITE));
        this.lCardTitle.setColor(tone(L_INK, WHITE));
        this.lCardMeta.setColor(tone(L_DIM, -6776675));
        this.lQuote.setColor(tone(L_FAINT, -1191182337));
        this.lTip.setColor(tone(L_INK, WHITE));
        // Clock, date and prices sit right on the photo: their color follows the wallpaper, not the time of day.
        float halo = this.k * 10.0f;
        this.lDate.setColor(Wallpaper.clockInk(0.88f));
        this.lDate.setShadowLayer(halo, 0.0f, this.k * 2.0f, Wallpaper.clockShadow());
        this.lClock.setColor(Wallpaper.clockInk(0.96f));
        this.lClock.setShadowLayer(halo * 1.6f, 0.0f, this.k * 3.0f, Wallpaper.clockShadow());
        this.lClockQuote.setColor(Wallpaper.clockInk(0.82f));
        this.lClockQuote.setShadowLayer(halo, 0.0f, this.k * 2.0f, Wallpaper.clockShadow());
        this.staleQuote.setColor(tone(L_FAINT, -1711276033));
    }

    private void back() {
        if (this.sheetOpen) {
            closeSheet();
        } else {
            int i = this.zone;
            if (i == 7) {
                this.zone = 4;
                this.topIndex = 3;
                this.inputsMenuOpen = false;
                retarget(false);
                this.statusDirty = true;
            } else if (i == 3 || i == WIDGETS) {
                closeDrawer();
                retarget(false);
            } else {
                if (i == 2) {
                    return;
                }
                this.zone = 2;
                this.inputsMenuOpen = false;
                retarget(false);
            }
        }
        this.click.move();
    }

    private static int blend(int i, int i2, float f) {
        int i3 = i >>> 24;
        int i4 = (i >> 16) & 255;
        int i5 = (i >> WIDGETS) & 255;
        int i6 = i & 255;
        return Math.round(i6 + (((i2 & 255) - i6) * f)) | (Math.round(i3 + (((i2 >>> 24) - i3) * f)) << 24) | (Math.round(i4 + ((((i2 >> 16) & 255) - i4) * f)) << 16) | (Math.round(i5 + ((((i2 >> WIDGETS) & 255) - i5) * f)) << WIDGETS);
    }

    private boolean browse(int i) {
        if (this.picks.size() < 2) {
            return false;
        }
        int size = this.pickIndex;
        for (int i2 = 0; i2 < this.picks.size(); i2++) {
            size = ((size + i) + this.picks.size()) % this.picks.size();
            if (this.zone != 1 || this.picks.get(size).pkg != null) {
                break;
            }
        }
        if (size == this.pickIndex) {
            return false;
        }
        this.pickIndex = size;
        this.heroSlide = i;
        refreshHero(true);
        Backdrop backdrop = this.recs.backdrop(currentPick());
        if (backdrop != null) {
            showBackdrop(backdrop);
        }
        this.spoken.focusMoved();
        return true;
    }

    private boolean canReorder() {
        if (!this.sheetOpen && this.zone == 2 && this.shelfIndex < this.shelf.size() && this.shelf.size() >= 2) {
            HomeApps.Item item = this.shelf.get(this.shelfIndex);
            if (item.kind == 0 && item.pkg != null) {
                return true;
            }
        }
        return false;
    }

    private void cancelReorder(boolean z) {
        boolean z2 = this.reordering;
        if (z2 || this.reorderAnim) {
            if (z2) {
                this.reordering = false;
                this.moveLift.target = 0.0f;
                int size = this.shelf.size();
                List<HomeApps.Item> list = this.reorderOrigin;
                if (list != null && list.size() == size) {
                    HomeApps.Item item = this.shelf.get(this.shelfIndex);
                    Spring[] springArr = new Spring[size];
                    Spring[] springArr2 = new Spring[size];
                    LinearGradient[] linearGradientArr = this.tileShaders;
                    if (linearGradientArr.length == size) {
                        linearGradientArr = new LinearGradient[size];
                    }
                    for (int i = 0; i < size; i++) {
                        int iIndexOf = this.shelf.indexOf(this.reorderOrigin.get(i));
                        springArr[i] = this.tileFocus[iIndexOf];
                        Spring spring = this.tileSlide[iIndexOf];
                        springArr2[i] = spring;
                        spring.value += this.tileRects[iIndexOf].left - this.tileRects[i].left;
                        LinearGradient[] linearGradientArr2 = this.tileShaders;
                        if (linearGradientArr != linearGradientArr2) {
                            linearGradientArr[i] = linearGradientArr2[iIndexOf];
                        }
                    }
                    List<HomeApps.Item> list2 = this.reorderOrigin;
                    this.shelf = list2;
                    this.tileFocus = springArr;
                    this.tileSlide = springArr2;
                    this.tileShaders = linearGradientArr;
                    int iIndexOf2 = list2.indexOf(item);
                    this.liftIndex = iIndexOf2;
                    this.shelfIndex = iIndexOf2;
                }
                this.reorderOrigin = null;
                retarget(z);
            }
            if (!z) {
                wake();
                return;
            }
            this.moveLift.snap(0.0f);
            for (Spring spring2 : this.tileSlide) {
                spring2.snap(0.0f);
            }
            this.wiggle = 0.0f;
            this.liftIndex = -1;
            this.reorderAnim = false;
            this.tilesDirty = true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkNight(boolean z) {
        boolean zIsNight = this.data.isNight(System.currentTimeMillis());
        if (zIsNight == this.nightTarget) {
            return;
        }
        this.nightTarget = zIsNight;
        if (z && this.running) {
            this.nightFrom = this.night;
            this.nightAt = SystemClock.uptimeMillis();
        } else {
            this.night = zIsNight ? 1.0f : 0.0f;
            this.nightAt = 0L;
            nightChanged();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void checkNotices() {
        final Context applicationContext = getContext().getApplicationContext();
        LOADER.execute(new Runnable() { // from class: io.freemytv.HomeView.9
            @Override // java.lang.Runnable
            public final void run() {
                HomeView.this.m4lambda$checkNotices$7$iofreemytvHomeView(applicationContext);
            }
        });
    }

    /* JADX WARN: Code duplicated, block: B:21:0x0031  */
    private static boolean cleanDir(File file) {
        File[] fileArrListFiles;
        boolean z = true;
        if (file != null && file.exists() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                if (file2.isDirectory()) {
                    if (!cleanDir(file2)) {
                        z = false;
                    }
                    if (!file2.delete()) {
                        z = false;
                    }
                } else if (!file2.delete()) {
                    z = false;
                }
            }
        }
        return z;
    }

    private void closeDrawer() {
        this.drawerOpen = false;
        this.drawer.target = 0.0f;
        this.zone = 2;
        for (Spring spring : this.drawerFocus) {
            spring.snap(0.0f);
        }
        if (this.shelf.isEmpty()) {
            return;
        }
        int i = this.drawerIndex;
        RectF[] rectFArr = this.drawerRects;
        if (i < rectFArr.length) {
            this.shelfIndex = nearest(this.tileRects, rectFArr[i].centerX());
        }
    }

    private void closeSheet() {
        this.sheetOpen = false;
        this.sheet.target = 0.0f;
        retarget(false);
    }

    private Bitmap crispLogo(HomeApps.Item item, boolean z) {
        Bitmap bitmap = z ? item.logoDark : item.logo;
        if (this.tileRects.length == 0) {
            return bitmap;
        }
        String str = item.key + "@" + System.identityHashCode(bitmap) + "@" + Math.round(this.tileRects[0].width());
        Bitmap bitmap2 = this.crispLogos.get(str);
        if (bitmap2 != null) {
            return bitmap2;
        }
        float fWidth = this.tileRects[0].width() * 1.2f;
        float fHeight = this.tileRects[0].height() * 1.2f;
        float width = bitmap.getWidth();
        float height = bitmap.getHeight();
        float fMin = Math.min(((float) Math.sqrt(((fWidth * fHeight) * 0.085f) / ((width * height) * Math.max(LIFT_GROW, item.logoInk)))) * item.logoScale, Math.min((fWidth * 0.76f) / width, (fHeight * 0.58f) / height));
        Bitmap bitmapDownscale = downscale(bitmap, Math.round(width * fMin), Math.round(height * fMin));
        this.crispLogos.put(str, bitmapDownscale);
        return bitmapDownscale;
    }

    private Recs.Pick currentPick() {
        if (this.picks.isEmpty()) {
            return null;
        }
        List<Recs.Pick> list = this.picks;
        return list.get(Math.min(this.pickIndex, list.size() - 1));
    }

    private float dark() {
        return this.night;
    }

    private static Bitmap downscale(Bitmap bitmap, int i, int i2) {
        int iMax = Math.max(1, i);
        int iMax2 = Math.max(1, i2);
        Bitmap bitmap2 = bitmap;
        while (bitmap2.getWidth() / 2 >= iMax && bitmap2.getHeight() / 2 >= iMax2) {
            Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmap2, bitmap2.getWidth() / 2, bitmap2.getHeight() / 2, true);
            if (bitmap2 != bitmap) {
                bitmap2.recycle();
            }
            bitmap2 = bitmapCreateScaledBitmap;
        }
        Bitmap bitmapCreateScaledBitmap2 = Bitmap.createScaledBitmap(bitmap2, iMax, iMax2, true);
        if (bitmap2 != bitmap && bitmap2 != bitmapCreateScaledBitmap2) {
            bitmap2.recycle();
        }
        return bitmapCreateScaledBitmap2;
    }

    private void drawBottomCard(Canvas canvas) {
        char c;
        float f;
        if (this.botTitle != null) {
            char c2 = 0;
            RectF rectF = this.bottomSectionRects[0];
            if (rectF == null || rectF.isEmpty()) {
                return;
            }
            float f2 = this.k;
            float f3 = f2 * 54.0f;
            float f4 = f2 * 15.0f;
            RectF rectF2 = this.botBar;
            RectF rectF3 = this.botIcon;
            int i = 0;
            while (i < 5) {
                RectF rectF4 = this.bottomSectionRects[i];
                float f5 = this.bottomFocus[i].value;
                float f6 = this.k * L_BUTTON_GAP;
                canvas.drawRoundRect(rectF4, f6, f6, this.botCardBg);
                if (f5 > 0.01f) {
                    this.botFocusGlow.setAlpha(Math.round(200.0f * f5));
                    canvas.drawRoundRect(rectF4, f6, f6, this.botFocusGlow);
                    this.botFocusRing.setAlpha(Math.round(f5 * 255.0f));
                    canvas.drawRoundRect(rectF4, f6, f6, this.botFocusRing);
                } else {
                    canvas.drawRoundRect(rectF4, f6, f6, this.botCardBorder);
                }
                float fCenterY = rectF4.centerY();
                if (i == 0) {
                    c = c2;
                    float f7 = rectF4.left + (this.k * 16.0f);
                    float f8 = fCenterY - (f3 / 2.0f);
                    rectF3.set(f7, f8, f7 + f3, f8 + f3);
                    this.fill.setShader(null);
                    this.fill.setColor(-12371766);
                    canvas.drawRoundRect(rectF3, f4, f4, this.fill);
                    Bitmap bitmap = this.bottomIcons[c];
                    if (bitmap != null && !bitmap.isRecycled()) {
                        float f9 = this.k * 7.0f;
                        this.tmp.set(rectF3.left + f9, rectF3.top + f9, rectF3.right - f9, rectF3.bottom - f9);
                        canvas.drawBitmap(bitmap, (Rect) null, this.tmp, this.bitmapPaint);
                    }
                    float f10 = rectF3.right + (this.k * 14.0f);
                    float f11 = rectF4.right;
                    float f12 = this.k;
                    float f13 = f11 - (f12 * 16.0f);
                    float fMax = Math.max(10.0f, (f13 - f10) - (f12 * 24.0f));
                    canvas.drawText(this.cleanTitle, f10, fCenterY - (this.k * 6.0f), this.botTitle);
                    this.fitPaint.set(this.botSubtitle);
                    canvas.drawText(TextUtils.ellipsize(this.cleanSub, this.fitPaint, fMax, TextUtils.TruncateAt.END).toString(), f10, (this.k * L_BUTTON_GAP) + fCenterY, this.botSubtitle);
                    canvas.drawText("›", f13, fCenterY + (this.k * 8.0f), this.botChevron);
                } else if (i == 1) {
                    c = c2;
                    float f14 = rectF4.left + (this.k * 16.0f);
                    float f15 = fCenterY - (f3 / 2.0f);
                    rectF3.set(f14, f15, f14 + f3, f15 + f3);
                    this.fill.setShader(null);
                    this.fill.setColor(-16612153);
                    canvas.drawRoundRect(rectF3, f4, f4, this.fill);
                    Bitmap bitmap2 = this.bottomIcons[1];
                    if (bitmap2 != null && !bitmap2.isRecycled()) {
                        float f16 = this.k * 7.0f;
                        this.tmp.set(rectF3.left + f16, rectF3.top + f16, rectF3.right - f16, rectF3.bottom - f16);
                        canvas.drawBitmap(bitmap2, (Rect) null, this.tmp, this.bitmapPaint);
                    }
                    float f17 = rectF3.right + (this.k * 14.0f);
                    float f18 = rectF4.right;
                    float f19 = this.k;
                    float f20 = f18 - (SHADOW_BLUR * f19);
                    canvas.drawText(this.storageTitle, f17, fCenterY - (f19 * 14.0f), this.botTitle);
                    float f21 = this.k;
                    rectF2.set(f17, (f21 * 1.0f) + fCenterY, f20, (f21 * 7.0f) + fCenterY);
                    float f22 = this.k;
                    canvas.drawRoundRect(rectF2, f22 * 3.0f, f22 * 3.0f, this.botTrack);
                    this.tmp.set(rectF2.left, rectF2.top, rectF2.left + (rectF2.width() * Math.max(0.0f, Math.min(1.0f, this.storageRatio))), rectF2.bottom);
                    RectF rectF5 = this.tmp;
                    float f23 = this.k;
                    canvas.drawRoundRect(rectF5, f23 * 3.0f, f23 * 3.0f, this.botFill);
                    canvas.drawText(this.storageText, f17, (this.k * 28.0f) + fCenterY, this.botSubtitle);
                    float f24 = rectF4.right;
                    float f25 = this.k;
                    canvas.drawText("›", f24 - (14.0f * f25), fCenterY + (f25 * 8.0f), this.botChevron);
                } else if (i != 2) {
                    if (i == 3) {
                        float fCenterX = rectF4.centerX();
                        Context context = getContext();
                        float f26 = this.k;
                        Symbols.draw(context, canvas, "home", fCenterX, fCenterY - (14.0f * f26), f26 * 34.0f, -1);
                        canvas.drawText(Ui.tr("Ajustes de Início", "Home Settings", "Ajustes de inicio"), fCenterX, fCenterY + (this.k * 30.0f), this.botCenterLabel);
                    } else if (i == 4) {
                        float fCenterX2 = rectF4.centerX();
                        Context context2 = getContext();
                        float f27 = this.k;
                        Symbols.draw(context2, canvas, "settings", fCenterX2, fCenterY - (14.0f * f27), f27 * 34.0f, -1);
                        canvas.drawText(Ui.tr("Ajustes da TV", "TV Settings", "Ajustes del TV"), fCenterX2, fCenterY + (this.k * 30.0f), this.botCenterLabel);
                    }
                    c = c2;
                } else {
                    c = c2;
                    float f28 = rectF4.left + (this.k * 16.0f);
                    float f29 = fCenterY - (f3 / 2.0f);
                    rectF3.set(f28, f29, f28 + f3, f29 + f3);
                    this.fill.setShader(null);
                    this.fill.setColor(-15887224);
                    canvas.drawRoundRect(rectF3, f4, f4, this.fill);
                    Bitmap bitmap3 = this.bottomIcons[2];
                    if (bitmap3 == null || bitmap3.isRecycled()) {
                        f = 1.0f;
                    } else {
                        float f30 = this.k * 7.0f;
                        f = 1.0f;
                        this.tmp.set(rectF3.left + f30, rectF3.top + f30, rectF3.right - f30, rectF3.bottom - f30);
                        canvas.drawBitmap(bitmap3, (Rect) null, this.tmp, this.bitmapPaint);
                    }
                    float f31 = rectF3.right + (this.k * 14.0f);
                    float f32 = rectF4.right;
                    float f33 = this.k;
                    float f34 = f32 - (SHADOW_BLUR * f33);
                    canvas.drawText(this.ramTitle, f31, fCenterY - (f33 * 14.0f), this.botTitle);
                    float f35 = this.k;
                    rectF2.set(f31, (f35 * f) + fCenterY, f34, (f35 * 7.0f) + fCenterY);
                    float f36 = this.k;
                    canvas.drawRoundRect(rectF2, f36 * 3.0f, f36 * 3.0f, this.botTrack);
                    this.tmp.set(rectF2.left, rectF2.top, rectF2.left + (rectF2.width() * Math.max(0.0f, Math.min(f, this.ramRatio))), rectF2.bottom);
                    RectF rectF6 = this.tmp;
                    float f37 = this.k;
                    canvas.drawRoundRect(rectF6, f37 * 3.0f, f37 * 3.0f, this.botFill);
                    canvas.drawText(this.ramText, f31, (this.k * 28.0f) + fCenterY, this.botSubtitle);
                    float f38 = rectF4.right;
                    float f39 = this.k;
                    canvas.drawText("›", f38 - (14.0f * f39), fCenterY + (f39 * 8.0f), this.botChevron);
                }
                i++;
                c2 = c;
            }
        }
    }

    private void drawCard(Canvas canvas, Bitmap bitmap, RectF rectF, float f, float f2, float f3) {
        Canvas canvas2;
        int i;
        float f4 = (f3 * f2) + 1.0f;
        float fCenterX = rectF.centerX();
        float fCenterY = rectF.centerY();
        this.cell.set(fCenterX - ((rectF.width() * f4) / 2.0f), fCenterY - ((rectF.height() * f4) / 2.0f), ((rectF.width() * f4) / 2.0f) + fCenterX, ((rectF.height() * f4) / 2.0f) + fCenterY);
        float f5 = f * f4;
        float fClamp = Ui.clamp(f2);
        if (f2 > 0.01f) {
            this.tmp.set(this.cell);
            this.tmp.offset(0.0f, this.k * 16.0f * f2);
            this.shadow.setColor(Ui.alpha(-16777216, 0.55f * fClamp));
            i = -16777216;
            canvas2 = canvas;
            this.shadows.draw(canvas2, this.tmp, f5, SHADOW_BLUR * this.k, this.shadow);
        } else {
            canvas2 = canvas;
            i = -16777216;
        }
        if (bitmap != null) {
            roundImage(canvas2, bitmap, this.cell, f5);
        } else {
            this.tileFill.setColor(639048226);
            canvas2.drawRoundRect(this.cell, f5, f5, this.tileFill);
        }
        if (f2 > 0.01f) {
            float fHeight = rectF.height();
            if (this.cardSheen == null || this.cardSheenH != fHeight) {
                this.cardSheen = new LinearGradient(0.0f, (-fHeight) / 2.0f, 0.0f, 0.0f, 452984831, 16777215, Shader.TileMode.CLAMP);
                this.cardSheenH = fHeight;
            }
            canvas2.save();
            canvas2.translate(fCenterX, fCenterY);
            canvas2.scale(f4, f4);
            this.tmp.set((-rectF.width()) / 2.0f, (-fHeight) / 2.0f, rectF.width() / 2.0f, fHeight / 2.0f);
            this.sheen.setShader(this.cardSheen);
            this.sheen.setAlpha(Math.round(255.0f * fClamp));
            canvas2.drawRoundRect(this.tmp, f, f, this.sheen);
            this.sheen.setAlpha(255);
            canvas2.restore();
        }
        if (fClamp < 0.99f) {
            this.veil.setColor(Ui.alpha(i, (1.0f - fClamp) * LIFT_GROW));
            canvas2.drawRoundRect(this.cell, f5, f5, this.veil);
        }
        this.border.setColor(352321535);
        canvas2.drawRoundRect(this.cell, f5, f5, this.border);
        if (f2 > 0.01f) {
            this.rim.setShader(null);
            this.rim.setColor(Ui.alpha(-1, fClamp * 0.4f));
            this.rim.setStrokeWidth(this.k * WIGGLE_DEG);
            canvas2.drawRoundRect(this.cell, f5, f5, this.rim);
            this.rim.setStrokeWidth(this.k * 2.5f);
        }
    }

    private void drawClock(Canvas canvas) {
        float f = this.k;
        float f2 = CONTENT_R * f;
        canvas.drawText(this.dateText, f2, f * L_DATE_BASE, this.lDate);
        canvas.drawText(this.clockText, f2, this.k * L_CLOCK_BASE, this.lClock);
    }

    private void drawClockWeather(Canvas canvas) {
        if (Prefs.weather()) {
            refreshDrawerText();
            HomeData.Weather weather = this.textWeather;
            float f = this.k * CONTENT_R;
            this.clockWeather.setColor(Wallpaper.clockInk(0.95f));
            this.clockWeather.setShadowLayer(this.k * 10.0f, 0.0f, this.k * 2.0f, Wallpaper.clockShadow());
            this.clockWeatherDetail.setColor(Wallpaper.clockInk(0.82f));
            this.clockWeatherDetail.setShadowLayer(this.k * 10.0f, 0.0f, this.k * 2.0f, Wallpaper.clockShadow());
            if (Double.isNaN(weather.temp) || weather.code < 0) {
                canvas.drawText(Ui.tr("Clima no disponible", "Weather unavailable", "Clima no disponible"), f, this.k * 400.0f, this.clockWeatherDetail);
                return;
            }
            String strWeather = Symbols.weather(weather.code, weather.isDay);
            String str = this.nowTemp;
            String strCondition = HomeData.condition(weather.code, weather.isDay);
            float f2 = this.k;
            float f3 = f2 * 42.0f;
            float f4 = f2 * 12.0f;
            float fMeasureText = this.clockWeather.measureText(strCondition);
            float fMeasureText2 = this.clockWeather.measureText(str);
            float f5 = f - ((((f3 + f4) + fMeasureText2) + f4) + fMeasureText);
            // Centered a little higher than the text: the rain and snow icons hang below and touched the high/low line.
            Symbols.draw(getContext(), canvas, strWeather, f5 + (f3 / 2.0f), this.k * 380.0f, f3, this.clockWeather.getColor());
            float f6 = f5 + f3 + f4;
            canvas.drawText(str, f6, this.k * 396.0f, this.clockWeather);
            canvas.drawText(strCondition, f6 + fMeasureText2 + f4, this.k * 396.0f, this.clockWeather);
            canvas.drawText(this.highLow, f, this.k * 436.0f, this.clockWeatherDetail);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawDrawer(Canvas canvas) {
        if (this.drawerItems.isEmpty()) {
            return;
        }
        this.rowTitle.setColor(tone(L_DIM, -1275068417));
        this.cardTitle.setColor(tone(L_DIM, -1275068417));
        this.cardText.setColor(drawerInk(0.95f));
        this.cardDim.setColor(tone(L_DIM, -1375731713));
        this.cardDimRight.setColor(tone(L_FAINT, -1711276033));
        this.bigTemp.setColor(drawerInk(1.0f));
        this.hourPaint.setColor(tone(L_DIM, -1375731713));
        this.hourTemp.setColor(drawerInk(0.95f));
        this.pricePaint.setColor(drawerInk(0.95f));
        float f = this.k * ROW_TITLE;
        if (this.drawerInputs > 0) {
            canvas.drawText(Ui.tr("Entradas", "Inputs"), this.drawerRects[0].left + (this.k * 4.0f), f, this.rowTitle);
        }
        if (this.drawerInputs < this.drawerItems.size()) {
            canvas.drawText(Ui.tr("Atalhos", "Shortcuts"), this.drawerRects[this.drawerInputs].left + (this.k * 4.0f), f, this.rowTitle);
        }
        int i = -1;
        for (int i2 = 0; i2 < this.drawerItems.size(); i2++) {
            if (this.drawerFocus[i2].value > 0.02f && (i < 0 || this.drawerFocus[i2].value > this.drawerFocus[i].value)) {
                i = i2;
            }
        }
        for (int i3 = 0; i3 < this.drawerItems.size(); i3++) {
            if (i3 != i) {
                drawDrawerTile(canvas, i3);
            }
        }
        if (i >= 0) {
            drawDrawerTile(canvas, i);
        }
        if (!Prefs.quotes() || HomeData.active().length <= 0) {
            return;
        }
        drawQuotesCard(canvas, this.quotesCard);
    }

    private void drawDrawerTile(Canvas canvas, int i) {
        float f;
        HomeApps.Item item = this.drawerItems.get(i);
        float fClamp = Ui.clamp(this.drawerFocus[i].value);
        float f2 = (0.07f * fClamp) + 1.0f;
        RectF rectF = this.drawerRects[i];
        float fCenterX = rectF.centerX();
        float fCenterY = rectF.centerY();
        this.cell.set(fCenterX - ((rectF.width() * f2) / 2.0f), fCenterY - ((rectF.height() * f2) / 2.0f), ((rectF.width() * f2) / 2.0f) + fCenterX, fCenterY + ((rectF.height() * f2) / 2.0f));
        float f3 = this.k * L_BUTTON_GAP * f2;
        if (fClamp > 0.01f) {
            this.tmp.set(this.cell);
            this.tmp.offset(0.0f, this.k * 12.0f * fClamp);
            this.shadow.setColor(Ui.alpha(-16777216, 0.45f * fClamp));
            f = f3;
            this.shadows.draw(canvas, this.tmp, f, this.k * SHADOW_BLUR, this.shadow);
        } else {
            f = f3;
        }
        if (fClamp < 0.99f) {
            float f4 = f;
            drawerGlass(canvas, this.cell, f4, 0.7f, 335544320, this.k * 6.0f);
            f = f4;
        }
        if (fClamp > 0.01f) {
            this.fill.setShader(null);
            this.fill.setColor(Ui.alpha(WHITE, fClamp));
            canvas.drawRoundRect(this.cell, f, f, this.fill);
        }
        boolean z = item.kind == 2 && !item.connected;
        int iBlend = blend(tone(z ? L_FAINT : L_INK, z ? 1811939327 : -218103809), INK, fClamp);
        Symbols.draw(getContext(), canvas, item.symbol, fCenterX, (this.cell.height() * 0.4f) + this.cell.top, this.k * 34.0f * f2, iBlend);
        this.drawerLabel.setColor(iBlend);
        this.drawerLabel.setTextSize(this.k * 23.0f * f2);
        float fWidth = this.cell.width() - (this.k * 16.0f);
        float fMeasureText = this.drawerLabel.measureText(item.label);
        if (fMeasureText > fWidth) {
            Paint paint = this.drawerLabel;
            float f5 = this.k;
            paint.setTextSize(Math.max(18.0f * f5 * f2, (((f5 * 23.0f) * f2) * fWidth) / fMeasureText));
        }
        this.fitPaint.set(this.drawerLabel);
        canvas.drawText(TextUtils.ellipsize(item.label, this.fitPaint, fWidth, TextUtils.TruncateAt.END).toString(), fCenterX, this.cell.top + (this.cell.height() * 0.8f), this.drawerLabel);
        this.drawerLabel.setTextSize(this.k * 23.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawLightButtons(Canvas canvas) {
        Canvas canvas2;
        Canvas canvas3 = canvas;
        if (this.headerTextInactive == null || this.headerPillRects[0].isEmpty()) {
            return;
        }
        applyTone();
        int i = 0;
        while (true) {
            if (i >= this.lightButtons.size()) {
                break;
            }
            RectF rectF = this.headerPillRects[i];
            float fHeight = rectF.height() / 2.0f;
            int i2 = this.zone;
            boolean z = (i2 == 4 && this.topIndex == i + 3) || (i2 == 7 && i == 0);
            if (z) {
                canvas3.drawRoundRect(rectF, fHeight, fHeight, this.headerPillGlow);
                canvas3.drawRoundRect(rectF, fHeight, fHeight, this.headerActiveFill);
                canvas3.drawRoundRect(rectF, fHeight, fHeight, this.inputsRowBorder);
            } else {
                canvas3.drawRoundRect(rectF, fHeight, fHeight, this.headerInactiveFill);
                canvas3.drawRoundRect(rectF, fHeight, fHeight, this.headerPillBorder);
            }
            Symbols.draw(getContext(), canvas, this.lightButtons.get(i).symbol, rectF.left + (this.k * TILE_RADIUS), rectF.centerY(), this.k * L_BUTTON_GAP, z ? -15592420 : -1);
            canvas3 = canvas;
            Paint paint = z ? this.headerTextActive : this.headerTextInactive;
            canvas3.drawText(this.lightButtons.get(i).label, rectF.left + (this.k * 38.0f), rectF.centerY() + Ui.halfCap(paint), paint);
            i++;
        }
        if ((this.inputsMenuOpen || this.zone == 7) && !this.inputsPanelRect.isEmpty()) {
            float f = this.k * 24.0f;
            this.tmp.set(this.inputsPanelRect);
            this.tmp.offset(0.0f, this.k * 14.0f);
            this.shadow.setColor(1493172224);
            this.shadows.draw(canvas, this.tmp, f, this.k * SHADOW_BLUR, this.shadow);
            this.scene.glass(canvas, this.inputsPanelRect, f, -15920092, 0.9f, 0, 0.0f, 0.02f, 1.0f, 1.0f);
            Canvas canvas4 = canvas;
            canvas4.drawRoundRect(this.inputsPanelRect, f, f, this.headerPillBorder);
            String[] strArr = {"DTV", "ATV", Ui.tr("Compósito", "Composite", "Compuesto"), "HDMI 1", "HDMI 2", "HDMI 3", "HDMI 4"};
            int i3 = 0;
            while (i3 < 7) {
                RectF rectF2 = this.inputsRowRects[i3];
                boolean z2 = this.zone == 7 && this.inputsIndex == i3;
                if (z2) {
                    float f2 = this.k;
                    canvas4.drawRoundRect(rectF2, f2 * 16.0f, f2 * 16.0f, this.inputsRowGlow);
                    float f3 = this.k;
                    canvas4.drawRoundRect(rectF2, f3 * 16.0f, f3 * 16.0f, this.inputsRowActiveFill);
                    float f4 = this.k;
                    canvas4.drawRoundRect(rectF2, f4 * 16.0f, f4 * 16.0f, this.inputsRowBorder);
                }
                float f5 = this.k * 19.0f;
                float f6 = rectF2.left + (this.k * 28.0f);
                float fCenterY = rectF2.centerY();
                canvas4.drawCircle(f6, fCenterY, f5, z2 ? this.inputsCircleActive : this.inputsCircleInactive);
                int i4 = z2 ? -1 : -640952863;
                if (i3 == 0 || i3 == 1) {
                    Symbols.draw(getContext(), canvas, "tv", f6, fCenterY, this.k * TILE_RADIUS, i4);
                    canvas2 = canvas;
                } else if (i3 == 2) {
                    Paint paint2 = this.fill;
                    paint2.setShader(null);
                    paint2.setColor(i4);
                    paint2.setStrokeWidth(this.k * 1.8f);
                    paint2.setStyle(Paint.Style.STROKE);
                    float f7 = this.k;
                    float f8 = fCenterY - (f7 * 9.0f);
                    float f9 = fCenterY + (9.0f * f7);
                    float f10 = f6 - (f7 * 6.0f);
                    float f11 = f6 + (f7 * 6.0f);
                    canvas4.drawLine(f10, f8, f10, f9, paint2);
                    canvas.drawLine(f6, f8, f6, f9, paint2);
                    canvas.drawLine(f11, f8, f11, f9, paint2);
                    paint2.setStyle(Paint.Style.FILL);
                    float f12 = this.k;
                    float f13 = (5.0f * f12) / 2.0f;
                    float f14 = (3.5f * f12) / 2.0f;
                    canvas.drawRoundRect(f10 - f13, (fCenterY - (f12 * 2.0f)) - f14, f10 + f13, (fCenterY - (f12 * 2.0f)) + f14, f12 * WIGGLE_DEG, f12 * WIGGLE_DEG, paint2);
                    float f15 = this.k;
                    canvas.drawRoundRect(f6 - f13, (fCenterY + (f15 * 4.0f)) - f14, f6 + f13, fCenterY + (f15 * 4.0f) + f14, f15 * WIGGLE_DEG, f15 * WIGGLE_DEG, paint2);
                    float f16 = this.k;
                    float f17 = (fCenterY - (4.0f * f16)) + f14;
                    float f18 = f16 * WIGGLE_DEG;
                    float f19 = f16 * WIGGLE_DEG;
                    canvas2 = canvas;
                    canvas2.drawRoundRect(f11 - f13, (fCenterY - (f16 * 4.0f)) - f14, f11 + f13, f17, f18, f19, paint2);
                } else {
                    Symbols.draw(getContext(), canvas, "hdmi", f6, fCenterY, this.k * TILE_RADIUS, i4);
                    canvas2 = canvas;
                }
                Paint paint3 = z2 ? this.inputsTextActive : this.inputsTextInactive;
                canvas2.drawText(strArr[i3], rectF2.left + (this.k * 58.0f), rectF2.centerY() + Ui.halfCap(paint3), paint3);
                Paint paint4 = z2 ? this.inputsChevronActive : this.inputsChevronInactive;
                canvas2.drawText("›", rectF2.right - (this.k * 18.0f), rectF2.centerY() + Ui.halfCap(paint4), paint4);
                if (i3 < 6) {
                    float f20 = rectF2.bottom + (this.k * 1.0f);
                    canvas2.drawLine(rectF2.left + (this.k * 12.0f), f20, rectF2.right - (this.k * 12.0f), f20, this.inputsDivider);
                }
                i3++;
                canvas4 = canvas;
            }
        }
    }

    private void drawLightCard(Canvas canvas, int i) {
        RectF rectF = this.cardRects[i];
        Recs.Pick pick = i < this.cards.size() ? this.cards.get(i) : null;
        float f = this.cardFocus[i].value;
        float fClamp = Ui.clamp(f);
        float f2 = (0.05f * f) + 1.0f;
        float fWidth = rectF.width();
        float fHeight = rectF.height();
        float f3 = 18.0f * this.k;
        float fCenterX = rectF.centerX();
        float fCenterY = rectF.centerY() - ((this.k * 6.0f) * f);
        float f4 = (fWidth * f2) / 2.0f;
        float f5 = (fHeight * f2) / 2.0f;
        this.cell.set(fCenterX - f4, fCenterY - f5, f4 + fCenterX, fCenterY + f5);
        float f6 = f3 * f2;
        canvas.save();
        canvas.translate(fCenterX, fCenterY);
        canvas.scale(f2, f2);
        float f7 = (-fWidth) / 2.0f;
        float f8 = (-fHeight) / 2.0f;
        float f9 = fWidth / 2.0f;
        float f10 = fHeight / 2.0f;
        this.tmp.set(f7, f8, f9, f10);
        this.tmp.offset(0.0f, this.k * ((14.0f * fClamp) + 10.0f));
        this.shadowDeep.setColor(Ui.alpha(-16777216, tone(0.14f, 0.32f) + (tone(FOCUS_GROW, 0.28f) * fClamp)));
        this.shadows.draw(canvas, this.tmp, f3, this.k * 30.0f, this.shadowDeep);
        canvas.restore();
        Backdrop backdrop = pick == null ? null : this.recs.backdrop(pick);
        Bitmap bitmap = backdrop == null ? null : backdrop.tall;
        if (bitmap != null) {
            roundImage(canvas, bitmap, this.cell, f6);
        } else {
            this.fill.setShader(null);
            this.fill.setColor(tone(-2434337, -13882322));
            canvas.drawRoundRect(this.cell, f6, f6, this.fill);
        }
        if (fClamp > 0.01f) {
            int length = this.lightSheens.length;
            RectF[] rectFArr = this.cardRects;
            if (length != rectFArr.length) {
                this.lightSheens = new LinearGradient[rectFArr.length];
                this.lightRims = new LinearGradient[rectFArr.length];
                this.lightShaderW = new float[rectFArr.length];
            }
            LinearGradient[] linearGradientArr = this.lightSheens;
            if (linearGradientArr[i] == null || this.lightShaderW[i] != fWidth) {
                linearGradientArr[i] = new LinearGradient(f7, f8, 0.0f, f10, 956301311, 16777215, Shader.TileMode.CLAMP);
                this.lightRims[i] = new LinearGradient(0.0f, f8, 0.0f, f10, -419430401, 1509949439, Shader.TileMode.CLAMP);
                this.lightShaderW[i] = fWidth;
            }
            int iRound = Math.round(fClamp * 255.0f);
            canvas.save();
            canvas.translate(fCenterX, fCenterY);
            canvas.scale(f2, f2);
            this.tmp.set(f7, f8, f9, f10);
            this.sheen.setShader(this.lightSheens[i]);
            this.sheen.setAlpha(iRound);
            canvas.drawRoundRect(this.tmp, f3, f3, this.sheen);
            this.sheen.setAlpha(255);
            this.rim.setShader(this.lightRims[i]);
            this.rim.setAlpha(iRound);
            this.rim.setStrokeWidth((this.k * 2.5f) / f2);
            canvas.drawRoundRect(this.tmp, f3, f3, this.rim);
            this.rim.setStrokeWidth(this.k * 2.5f);
            this.rim.setAlpha(255);
            canvas.restore();
        }
        if (pick == null) {
            return;
        }
        this.fitPaint.set(this.lCardTitle);
        canvas.drawText(TextUtils.ellipsize(pick.title, this.fitPaint, fWidth, TextUtils.TruncateAt.END).toString(), rectF.left, rectF.bottom + (this.k * CAPSULE_TOP), this.lCardTitle);
        if (i != 0 || pick.meta == null || pick.meta.isEmpty()) {
            return;
        }
        this.fitPaint.set(this.lCardMeta);
        canvas.drawText(TextUtils.ellipsize(pick.meta, this.fitPaint, fWidth, TextUtils.TruncateAt.END).toString(), rectF.left, rectF.bottom + (this.k * MARGIN), this.lCardMeta);
    }

    /**
     * When another wallpaper is chosen (or the rotation steps), it loads in the background, with its glass: the
     * screen keeps the previous photo until both are ready, then the glass fades to the new one.
     */
    void checkWallpaper() {
        int index = Prefs.wallpaperIndex();
        if (index == this.wallpaperIndex) return;
        this.wallpaperIndex = index;
        final int wanted = index;
        final Context c = getContext().getApplicationContext();
        LOADER.execute(() -> {
            Bitmap photo = Wallpaper.current(c);
            Backdrop glass = null;
            if (photo != null) {
                try {
                    glass = Backdrop.wallpaper(photo.copy(photo.getConfig(), false));
                } catch (RuntimeException | OutOfMemoryError e) {
                    AppLog.w("wallpaper glass: " + e);
                }
            }
            final Backdrop ready = glass;
            handler.post(() -> {
                if (wanted != this.wallpaperIndex) return;   // another one was picked meanwhile
                this.wallBackdrop = ready;
                showBackdrop(ready);
                this.sky.invalidate();
            });
        });
    }

    private void drawLightSky(Canvas canvas) {
        checkWallpaper();
        Bitmap photo = Wallpaper.loaded();
        // Only the very first frame can find nothing loaded yet: then it waits for the photo once.
        if (photo == null) photo = Wallpaper.current(getContext());
        Wallpaper.cover(canvas, photo, this.screen, this.tmp, this.imagePaint);
        float fClamp = Ui.clamp(this.drawer.value) * 0.35f;
        if (fClamp > 0.001f) {
            this.fill.setShader(null);
            this.fill.setColorFilter(null);
            this.fill.setColor(Ui.alpha(-16777216, fClamp));
            canvas.drawRect(this.screen, this.fill);
        }
        this.fill.setColor(-1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawLightTop(Canvas canvas) {
        int i;
        Canvas canvas2;
        applyTone();
        drawClock(canvas);
        drawClockWeather(canvas);
        if (!picksOn()) {
            if (HomeData.coinCount() > 0) {
                drawQuotes(canvas);
                return;
            }
            return;
        }
        String strTr = Ui.tr("Para você", "For You");
        canvas.drawText(strTr, (this.k * MARGIN) - Ui.leftBearing(this.lTitle, strTr), this.k * L_TITLE_BASE, this.lTitle);
        float fClamp = Ui.clamp(this.topFocus[this.tab].value);
        int i2 = 0;
        while (true) {
            i = -1;
            if (i2 >= 3) {
                break;
            }
            RectF rectF = this.topRects[i2];
            if (i2 != this.tab || fClamp <= 0.01f) {
                canvas2 = canvas;
            } else {
                float f = (0.05f * fClamp) + 1.0f;
                this.cell.set(rectF.centerX() - ((rectF.width() * f) / 2.0f), rectF.centerY() - ((rectF.height() * f) / 2.0f), rectF.centerX() + ((rectF.width() * f) / 2.0f), rectF.centerY() + ((rectF.height() * f) / 2.0f));
                float fHeight = this.cell.height() / 2.0f;
                if (fClamp > 0.01f) {
                    this.tmp.set(this.cell);
                    this.tmp.offset(0.0f, this.k * 8.0f * fClamp);
                    this.shadow.setColor(Ui.alpha(-16777216, tone(0.22f, 0.4f) * fClamp));
                    canvas2 = canvas;
                    this.shadows.draw(canvas2, this.tmp, fHeight, this.k * SHADOW_BLUR, this.shadow);
                } else {
                    canvas2 = canvas;
                }
                this.fill.setShader(null);
                this.fill.setColor(Ui.alpha(-1, fClamp));
                canvas2.drawRoundRect(this.cell, fHeight, fHeight, this.fill);
            }
            int i3 = this.tab;
            Paint paint = i2 == i3 ? this.lTabOn : this.lTab;
            if (i2 == i3) {
                this.lTabOn.setColor(blend(tone(L_INK, WHITE), L_INK, fClamp));
            }
            canvas2.drawText(tabs()[i2], rectF.centerX() - (paint.measureText(tabs()[i2]) / 2.0f), rectF.centerY() + Ui.halfCap(paint), paint);
            i2++;
            canvas = canvas2;
        }
        Canvas canvas3 = canvas;
        for (int i4 = 0; i4 < 3; i4++) {
            if (this.cardFocus[i4].value > 0.02f && (i < 0 || this.cardFocus[i4].value > this.cardFocus[i].value)) {
                i = i4;
            }
        }
        for (int i5 = 0; i5 < 3; i5++) {
            if (i5 != i) {
                drawLightCard(canvas3, i5);
            }
        }
        if (i >= 0) {
            drawLightCard(canvas3, i);
        }
        if (HomeData.coinCount() > 0) {
            drawQuotes(canvas3);
        }
    }

    private void drawLogo(Canvas canvas, HomeApps.Item item, RectF rectF, float f, int i) {
        Bitmap bitmapCrispLogo = crispLogo(item, i == 2 && item.logoDark != null);
        if (bitmapCrispLogo == null) {
            return;
        }
        float f2 = f / 1.2f;
        float width = bitmapCrispLogo.getWidth() * f2;
        float height = bitmapCrispLogo.getHeight() * f2;
        float fCenterX = rectF.centerX() - (width / 2.0f);
        float fCenterY = rectF.centerY() - (height / 2.0f);
        if (f2 > 0.998f) {
            fCenterX = Math.round(fCenterX);
            fCenterY = Math.round(fCenterY);
        }
        this.tmp.set(fCenterX, fCenterY, width + fCenterX, height + fCenterY);
        this.bitmapPaint.setColorFilter(i == 1 ? this.whiteLogo : null);
        canvas.drawBitmap(bitmapCrispLogo, (Rect) null, this.tmp, this.bitmapPaint);
        this.bitmapPaint.setColorFilter(null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawPlatter(Canvas canvas) {
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: drawPrices, reason: merged with bridge method [inline-methods] */
    public void m5lambda$drawQuotesCard$5$iofreemytvHomeView(Canvas canvas, RectF rectF) {
        int i;
        int i2;
        float f = rectF.left + (this.k * 34.0f);
        float f2 = rectF.right - (this.k * 34.0f);
        refreshDrawerText();
        canvas.drawText(Ui.tr("Cotações", "Crypto"), f, rectF.top + (this.k * 54.0f), this.cardTitle);
        canvas.drawText(this.staleText, f2, rectF.top + (this.k * 54.0f), this.cardDimRight);
        float fCap = Ui.cap(this.cardText);
        int[] iArrActive = HomeData.active();
        for (int i3 = 0; i3 < iArrActive.length; i3++) {
            int i4 = iArrActive[i3];
            float f3 = rectF.top + (((i3 * 52) + 110) * this.k);
            float f4 = f3 - (fCap / 2.0f);
            float fWidth = Glyphs.width(getContext(), HomeData.COINS[i4], fCap);
            Glyphs.coin(getContext(), canvas, HomeData.COINS[i4], (this.k * 14.0f) + f, f4, fCap, tone(L_DIM, -855638017));
            canvas.drawText(HomeData.coinName(i4), (Math.max(fWidth, this.k * 28.0f) / 2.0f) + f + (this.k * 30.0f), f3, this.cardText);
            canvas.drawText(this.priceText[i4], f2 - (this.k * 128.0f), f3, this.pricePaint);
            double d = this.data.changes[i4];
            if (!Double.isNaN(d)) {
                if (d >= 0.0d) {
                    i = -14382531;
                    i2 = UP_COLOR;
                } else {
                    i = -2686955;
                    i2 = DOWN_COLOR;
                }
                int neVar = tone(i, i2);
                RectF rectF2 = this.tmp;
                float f5 = this.k;
                rectF2.set(f2 - (108.0f * f5), f4 - (f5 * 17.0f), f2, (f5 * 17.0f) + f4);
                this.fill.setShader(null);
                this.fill.setColor(Ui.alpha(neVar, FOCUS_GROW));
                RectF rectF3 = this.tmp;
                float f6 = this.k;
                canvas.drawRoundRect(rectF3, f6 * 17.0f, f6 * 17.0f, this.fill);
                this.changePaint.setColor(neVar);
                canvas.drawText(this.changeText[i4], this.tmp.centerX(), f4 + Ui.halfCap(this.changePaint), this.changePaint);
            }
        }
    }

    private void drawQuotes(Canvas canvas) {
        boolean zPicksOn = picksOn();
        float f = this.platterRect.isEmpty() ? this.k * CONTENT_R : this.platterRect.right - (this.k * 40.0f);
        applyTone();
        Paint paint = !zPicksOn ? this.lClockQuote : this.lQuote;
        int i = 3;
        float fMin = 1.0f;
        while (true) {
            if (i >= 6 || !zPicksOn) {
                break;
            }
            fMin = Math.min(fMin, 1.0f - Ui.clamp(this.topFocus[i].value));
            i++;
        }
        if (fMin <= 0.01f) {
            return;
        }
        int color = paint.getColor();
        paint.setColor(Ui.alpha(color, fMin));
        int iCoinCount = HomeData.coinCount();
        if (iCoinCount == 0) {
            paint.setColor(color);
            return;
        }
        int[] iArrActive = HomeData.active();
        Quotes quotes = this.quotes;
        if (quotes == null || !quotes.matches(iArrActive, this.data.prices, paint.getTextSize())) {
            quotes = new Quotes(iArrActive, this.data.prices, paint);
            this.quotes = quotes;
        }
        Quotes quotes2 = quotes;
        float f2 = this.k;
        float f3 = !zPicksOn ? f2 * L_QUOTES_BASE : (f2 * 192.0f) + quotes2.halfCap;
        float f4 = quotes2.cap;
        int i2 = zPicksOn ? 6 : WIDGETS;
        float f5 = this.k;
        float f6 = i2 * f5;
        float f7 = (!zPicksOn ? 32 : 24) * f5;
        float f8 = (iCoinCount - 1) * f7;
        for (int i3 = 0; i3 < iCoinCount; i3++) {
            f8 += quotes2.glyphs[i3] + f6 + quotes2.widths[i3];
        }
        float f9 = !zPicksOn ? this.k * MARGIN : f - f8;
        int color2 = !zPicksOn ? paint.getColor() : Ui.alpha(tone(-1282503021, -1929379841), fMin);
        int i4 = 0;
        float f10 = f9;
        while (i4 < iCoinCount) {
            int i5 = i4;
            Glyphs.coin(getContext(), canvas, HomeData.COINS[iArrActive[i5]], f10 + (quotes2.glyphs[i5] / 2.0f), f3 - (f4 / 2.0f), f4, color2);
            float f11 = f10 + quotes2.glyphs[i5] + f6;
            canvas.drawText(quotes2.values[i5], f11, f3, paint);
            f10 = f11 + quotes2.widths[i5] + f7;
            i4 = i5 + 1;
        }
        paint.setColor(color);
        String strStaleness = HomeData.staleness(this.data.pricesAt, 300000L);
        if (strStaleness.isEmpty()) {
            return;
        }
        float f12 = this.k;
        if (zPicksOn) {
            canvas.drawText(strStaleness, (f - f8) - (f12 * 24.0f), f3, this.staleQuote);
        } else {
            canvas.drawText(strStaleness, (f10 - f7) + (f12 * 24.0f) + this.staleQuote.measureText(strStaleness), f3, this.staleQuote);
        }
    }

    private void drawQuotesCard(Canvas canvas, final RectF rectF) {
        drawerCard(canvas, rectF);
        if (Ui.LEGACY) {
            this.quotesSnapshot.draw(canvas, rectF, drawerCardsKey(), new Consumer<Canvas>() { // from class: io.freemytv.HomeView.12
                @Override // java.util.function.Consumer
                public final void accept(Canvas obj) {
                    HomeView.this.m5lambda$drawQuotesCard$5$iofreemytvHomeView(obj, rectF);
                }
            });
        } else {
            m5lambda$drawQuotesCard$5$iofreemytvHomeView(canvas, rectF);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawSheet(Canvas canvas) {
        canvas.drawColor(-1476395008);
        float f = this.scroll.value * GRID_ROW * this.k;
        canvas.drawText(Ui.tr("Todos os Apps", "All Apps"), this.w / 2.0f, (this.k * 124.0f) - f, this.sheetTitle);
        int size = this.others.size();
        StaticLayout[] staticLayoutArr = this.gridLabels;
        if (staticLayoutArr == null || staticLayoutArr.length != size) {
            this.gridLabels = new StaticLayout[size];
            for (int i = 0; i < size; i++) {
                String str = this.others.get(i).label;
                this.gridLabels[i] = StaticLayout.Builder.obtain(str, 0, str.length(), this.gridLabel, Math.round(this.k * 288.0f)).setMaxLines(2).setEllipsize(TextUtils.TruncateAt.END).setAlignment(Layout.Alignment.ALIGN_CENTER).build();
            }
        }
        float f2 = this.k;
        float f3 = 110.0f * f2;
        float f4 = f2 * GRID_TOP;
        for (int i2 = 0; i2 < size; i2++) {
            int i3 = i2 % 5;
            float f5 = (i2 / 5) * GRID_ROW;
            float f6 = this.k;
            float f7 = ((f5 * f6) + f4) - f;
            if (f7 <= this.h && (f6 * GRID_ROW) + f7 >= 0.0f) {
                float f8 = (i3 * 350.0f * f6) + f3;
                this.gridCell.set(f8, f7, (f6 * 300.0f) + f8, (f6 * 300.0f) + f7);
                float f9 = this.gridFocus[i2].value;
                drawCard(canvas, null, this.gridCell, this.k * 30.0f, f9, LIFT_GROW);
                if (this.sheetOpen && i2 == this.gridIndex) {
                    this.focusedCell.set(this.cell);
                }
                this.gridLabel.setColor(blend(-637534209, -1, Ui.clamp(f9)));
                Bitmap bitmap = this.others.get(i2).appIcon;
                if (bitmap != null) {
                    float f10 = ((this.k * 240.0f) * ((f9 * LIFT_GROW) + 1.0f)) / 2.0f;
                    this.tmp.set(this.cell.centerX() - f10, this.cell.centerY() - f10, this.cell.centerX() + f10, this.cell.centerY() + f10);
                    canvas.drawBitmap(bitmap, (Rect) null, this.tmp, this.bitmapPaint);
                }
                canvas.save();
                canvas.translate(this.gridCell.centerX(), this.gridCell.bottom + (this.k * 14.0f));
                this.gridLabels[i2].draw(canvas);
                canvas.restore();
            }
        }
    }

    private void drawShelfTile(Canvas canvas, int i) {
        float f;
        float f2;
        HomeApps.Item item = this.shelf.get(i);
        float fMax = i == this.liftIndex ? Math.max(0.0f, this.moveLift.value) : 0.0f;
        float f3 = this.tileFocus[i].value;
        float fClamp = Ui.clamp(f3);
        float f4 = (0.06f * f3) + 1.0f + (LIFT_GROW * fMax);
        RectF rectF = this.tileRects[i];
        float fWidth = rectF.width();
        float fHeight = rectF.height();
        float f5 = this.k * TILE_RADIUS;
        float fCenterX = rectF.centerX();
        float fCenterY = rectF.centerY();
        float f6 = (fWidth * f4) / 2.0f;
        float f7 = (fHeight * f4) / 2.0f;
        float f8 = fMax;
        this.cell.set(fCenterX - f6, fCenterY - f7, f6 + fCenterX, fCenterY + f7);
        float f9 = f5 * f4;
        canvas.save();
        canvas.translate(fCenterX, fCenterY);
        canvas.scale(f4, f4);
        float f10 = (-fWidth) / 2.0f;
        float f11 = (-fHeight) / 2.0f;
        float f12 = fWidth / 2.0f;
        float f13 = fHeight / 2.0f;
        this.tmp.set(f10, f11, f12, f13);
        this.tmp.offset(0.0f, this.k * ((f3 * 14.0f) + 4.0f + (6.0f * f8)));
        this.shadowDeep.setColor(Ui.alpha(-16777216, tone(0.14f, 0.3f) + (tone(0.18f, 0.3f) * fClamp) + (Ui.clamp(f8) * 0.14f)));
        this.shadows.draw(canvas, this.tmp, f5, this.k * 30.0f, this.shadowDeep);
        canvas.restore();
        if (item.kind == 3) {
            canvas.drawRoundRect(this.cell, f9, f9, this.shelfTileBg);
            if (fClamp > 0.01f) {
                this.shelfFocusGlow.setAlpha(Math.round(180.0f * fClamp));
                canvas.drawRoundRect(this.cell, f9, f9, this.shelfFocusGlow);
                this.shelfFocusBorder.setAlpha(Math.round(fClamp * 255.0f));
                canvas.drawRoundRect(this.cell, f9, f9, this.shelfFocusBorder);
            } else {
                this.border.setColor(654311423);
                canvas.drawRoundRect(this.cell, f9, f9, this.border);
            }
            Context context = getContext();
            float f14 = this.k;
            Symbols.draw(context, canvas, "apps", fCenterX, fCenterY - (14.0f * f14), f14 * 38.0f, -1);
            canvas.drawText(item.label, fCenterX, fCenterY + (this.k * 34.0f), this.drawerLabel);
            return;
        }
        int[] iArr = TILE_STYLE.get(item.key);
        if (item.logo == null || iArr == null) {
            f = 180.0f;
            if (item.logo != null) {
                this.tileFill.setShader(null);
                this.tileFill.setColor(-653388764);
                canvas.drawRoundRect(this.cell, f9, f9, this.tileFill);
                drawLogo(canvas, item, this.cell, f4, 0);
            } else if (item.tile != null) {
                roundImage(canvas, item.tile, this.cell, f9);
            } else {
                canvas.drawRoundRect(this.cell, f9, f9, this.shelfTileBg);
            }
        } else {
            f = 180.0f;
            if (this.tileShaders.length != this.shelf.size() || this.tileShaderH != fHeight) {
                this.tileShaders = new LinearGradient[this.shelf.size()];
                this.tileShaderH = fHeight;
                this.tileGlow = new LinearGradient(0.0f, f11, 0.0f, 0.0f, 352321535, 16777215, Shader.TileMode.CLAMP);
            }
            LinearGradient[] linearGradientArr = this.tileShaders;
            if (linearGradientArr[i] == null) {
                f2 = f13;
                linearGradientArr[i] = new LinearGradient(0.0f, f11, 0.0f, f13, iArr[0], iArr[1], Shader.TileMode.CLAMP);
            } else {
                f2 = f13;
            }
            canvas.save();
            canvas.translate(fCenterX, fCenterY);
            canvas.scale(f4, f4);
            this.tmp.set(f10, f11, f12, f2);
            this.tileFill.setShader(this.tileShaders[i]);
            this.tileFill.setAlpha(255);
            canvas.drawRoundRect(this.tmp, f5, f5, this.tileFill);
            if (fClamp > 0.01f) {
                this.tileFill.setShader(this.tileGlow);
                this.tileFill.setAlpha(Math.round(fClamp * 255.0f));
                canvas.drawRoundRect(this.tmp, f5, f5, this.tileFill);
                this.tileFill.setAlpha(255);
            }
            this.tileFill.setShader(null);
            canvas.restore();
            drawLogo(canvas, item, this.cell, f4, iArr[2]);
        }
        if (fClamp <= 0.01f) {
            this.border.setColor(536870911);
            canvas.drawRoundRect(this.cell, f9, f9, this.border);
        } else {
            this.shelfFocusGlow.setAlpha(Math.round(fClamp * f));
            canvas.drawRoundRect(this.cell, f9, f9, this.shelfFocusGlow);
            this.shelfFocusBorder.setAlpha(Math.round(fClamp * 255.0f));
            canvas.drawRoundRect(this.cell, f9, f9, this.shelfFocusBorder);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawSky(Canvas canvas) {
        drawLightSky(canvas);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawTiles(Canvas canvas) {
        int i = -1;
        float f = 0.02f;
        for (int i2 = 0; i2 < this.shelf.size(); i2++) {
            if (this.tileFocus[i2].value > f) {
                f = this.tileFocus[i2].value;
                i = i2;
            }
        }
        int i3 = this.liftIndex;
        if (i3 >= 0 && i3 < this.shelf.size() && this.moveLift.value > 0.02f) {
            i = this.liftIndex;
        }
        int i4 = 0;
        while (i4 < 2) {
            int i5 = 0;
            while (i5 < this.shelf.size()) {
                if ((i4 == 0) != (i5 == i)) {
                    Spring[] springArr = this.tileSlide;
                    float f2 = i5 < springArr.length ? springArr[i5].value : 0.0f;
                    float f3 = i5 == this.liftIndex ? this.wiggle * this.moveLift.value : 0.0f;
                    if (f2 == 0.0f && f3 == 0.0f) {
                        drawShelfTile(canvas, i5);
                    } else {
                        canvas.save();
                        canvas.translate(f2, 0.0f);
                        canvas.rotate(f3, this.tileRects[i5].centerX(), this.tileRects[i5].centerY());
                        drawShelfTile(canvas, i5);
                        canvas.restore();
                    }
                }
                i5++;
            }
            i4++;
        }
        drawBottomCard(canvas);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawToast(Canvas canvas) {
        if (this.toast == null) {
            return;
        }
        float fUptimeMillis = (SystemClock.uptimeMillis() - this.toastAt) / 1000.0f;
        float fMin = Math.min(Ui.clamp(fUptimeMillis / 0.3f), Ui.clamp((6.0f - fUptimeMillis) / 0.4f));
        if (fMin <= 0.0f) {
            return;
        }
        float f = this.k;
        float f2 = f * 28.0f;
        float f3 = f * 18.0f;
        float f4 = f * SHADOW_BLUR;
        float fWidth = Symbols.width(getContext(), "bell", f4);
        float width = this.toast.getWidth() + fWidth + (this.k * 16.0f);
        float height = this.toast.getHeight();
        float f5 = this.k;
        float f6 = (64.0f * f5) - (((1.0f - fMin) * 16.0f) * f5);
        RectF rectF = this.tmp;
        int i = this.w;
        rectF.set(((i - width) / 2.0f) - f2, f6, ((i + width) / 2.0f) + f2, height + f6 + (f3 * 2.0f));
        int iSaveLayerAlpha = canvas.saveLayerAlpha(this.tmp.left - 4.0f, this.tmp.top - 4.0f, this.tmp.right + 4.0f, this.tmp.bottom + 4.0f, Math.round(fMin * 255.0f));
        Scene scene = this.scene;
        RectF rectF2 = this.tmp;
        scene.glass(canvas, rectF2, Math.min(rectF2.height() / 2.0f, this.k * 32.0f), SMOKE, 0.55f, 0, 0.0f, 0.02f, 1.0f);
        Symbols.draw(getContext(), canvas, "bell", this.tmp.left + f2 + (fWidth / 2.0f), this.tmp.centerY(), f4, -335544321);
        canvas.translate(this.tmp.left + f2 + fWidth + (this.k * 16.0f), this.tmp.top + f3);
        this.toast.draw(canvas);
        canvas.restoreToCount(iSaveLayerAlpha);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: drawWeather, reason: merged with bridge method [inline-methods] */
    public void m6lambda$drawWeatherCard$4$iofreemytvHomeView(Canvas canvas, RectF rectF) {
        refreshDrawerText();
        float f = rectF.left + (this.k * 34.0f);
        canvas.drawText(this.weatherTitle, f, rectF.top + (this.k * 54.0f), this.cardTitle);
        HomeData.Weather weather = this.textWeather;
        if (Double.isNaN(weather.temp)) {
            canvas.drawText(Ui.tr("Sem dados do clima agora.", "No weather data right now."), f, rectF.top + (this.k * L_BOTTOM_H), this.cardDim);
            return;
        }
        String strWeather = Symbols.weather(weather.code, weather.isDay);
        float fWidth = Symbols.width(getContext(), strWeather, this.k * 52.0f);
        float f2 = rectF.top;
        float f3 = this.k;
        Symbols.draw(getContext(), canvas, strWeather, (fWidth / 2.0f) + f, f2 + (132.0f * f3), f3 * 52.0f, drawerInk(0.95f));
        String str = this.nowTemp;
        canvas.drawText(str, ((fWidth + f) + (this.k * 18.0f)) - Ui.leftBearing(this.bigTemp, str), rectF.top + (this.k * GRID_TOP), this.bigTemp);
        canvas.drawText(HomeData.condition(weather.code, weather.isDay), f, rectF.top + (this.k * 220.0f), this.cardText);
        canvas.drawText(this.highLow, f, rectF.top + (this.k * 258.0f), this.cardDim);
        float f4 = rectF.left + (this.k * 392.0f);
        this.fill.setShader(null);
        this.fill.setColor(tone(436207616, 620756991));
        float f5 = f4 - this.k;
        float f6 = rectF.top;
        float f7 = this.k;
        float f8 = rectF.bottom;
        float f9 = this.k;
        canvas.drawRoundRect(f5, f6 + (f7 * 34.0f), f7 + f4, f8 - (34.0f * f9), f9, f9, this.fill);
        float fSunItem = f4 + (this.k * 30.0f);
        float f10 = ((rectF.right - (this.k * 30.0f)) - fSunItem) / 6.0f;
        for (int i = 0; i < weather.hours.size() && i < 6; i++) {
            float f11 = fSunItem + ((i + 0.5f) * f10);
            canvas.drawText(this.hourText[i], f11, rectF.top + (this.k * 96.0f), this.hourPaint);
            Context context = getContext();
            String strWeather2 = Symbols.weather(weather.hourCode.get(i).intValue(), weather.hourDay.get(i).booleanValue());
            float f12 = rectF.top;
            float f13 = this.k;
            Symbols.draw(context, canvas, strWeather2, f11, f12 + (142.0f * f13), f13 * 30.0f, drawerInk(0.9f));
            canvas.drawText(this.hourTempText[i], f11, rectF.top + (this.k * 196.0f), this.hourTemp);
        }
        float f14 = rectF.top + (this.k * 258.0f);
        if (weather.sunrise != 0) {
            fSunItem = sunItem(canvas, "sunrise", this.sunriseText, fSunItem, f14) + (this.k * 36.0f);
        }
        float f15 = fSunItem;
        if (weather.sunset != 0) {
            sunItem(canvas, "sunset", this.sunsetText, f15, f14);
        }
    }

    private void drawWeatherCard(Canvas canvas, final RectF rectF) {
        drawerCard(canvas, rectF);
        if (Ui.LEGACY) {
            this.weatherSnapshot.draw(canvas, rectF, drawerCardsKey(), new Consumer<Canvas>() { // from class: io.freemytv.HomeView.7
                @Override // java.util.function.Consumer
                public final void accept(Canvas obj) {
                    HomeView.this.m6lambda$drawWeatherCard$4$iofreemytvHomeView(obj, rectF);
                }
            });
        } else {
            m6lambda$drawWeatherCard$4$iofreemytvHomeView(canvas, rectF);
        }
    }

    private void drawerCard(Canvas canvas, RectF rectF) {
        float f = this.k;
        drawerGlass(canvas, rectF, f * 30.0f, 0.72f, 436207616, f * 10.0f);
    }

    private String drawerCardsKey() {
        return this.data.weatherAt + "|" + this.data.pricesAt + "|" + Prefs.version + "|" + Ui.language + "|" + Float.floatToIntBits(dark()) + "|" + (System.currentTimeMillis() / 60000);
    }

    private void drawerGlass(Canvas canvas, RectF rectF, float f, float f2, int i, float f3) {
        float fDark = dark();
        if (fDark < 0.999f) {
            this.tmp.set(rectF);
            this.tmp.offset(0.0f, f3);
            float f4 = 1.0f - fDark;
            this.shadow.setColor(Ui.alpha(i, f4));
            this.shadows.draw(canvas, this.tmp, f, this.k * SHADOW_BLUR, this.shadow);
            this.scene.glass(canvas, rectF, f, -1, f2, 0, 0.0f, 0.02f, 1.0f, f4);
        }
        if (fDark > 0.001f) {
            this.scene.glass(canvas, rectF, f, SMOKE, 0.4f, 0, 0.0f, 0.02f, 1.0f, fDark);
        }
    }

    private int drawerInk(float f) {
        return Ui.alpha(tone(L_INK, -1), f);
    }

    private static List<HomeApps.Item> drawerList(Context context) {
        List<HomeApps.Item> listAllInputs = HomeApps.allInputs(context);
        listAllInputs.addAll(HomeApps.drawerShortcuts());
        return listAllInputs;
    }

    private void dropReorder() {
        if (this.reordering) {
            this.reordering = false;
            this.moveLift.target = 0.0f;
            boolean z = false;
            for (int i = 0; i < this.shelf.size() && !z; i++) {
                z = this.shelf.get(i) != this.reorderOrigin.get(i);
            }
            this.reorderOrigin = null;
            this.click.open();
            retarget(false);
            if (z) {
                final ArrayList arrayList = new ArrayList();
                for (HomeApps.Item item : this.shelf) {
                    if (item.pkg != null) {
                        arrayList.add(item.pkg);
                    }
                }
                final Context applicationContext = getContext().getApplicationContext();
                LOADER.execute(new Runnable() { // from class: io.freemytv.HomeView.11
                    @Override // java.lang.Runnable
                    public final void run() {
                        HomeView.this.m7lambda$dropReorder$11$iofreemytvHomeView(applicationContext, arrayList);
                    }
                });
            }
        }
    }

    private float fadeEase(long j, long j2) {
        return fadeEase(j, j2, 800.0f);
    }

    private static float fadeEase(long j, long j2, float f) {
        float fClamp = Ui.clamp((j2 - j) / f);
        return fClamp * fClamp * (3.0f - (fClamp * 2.0f));
    }

    private int[] frostOf(Backdrop backdrop) {
        if (backdrop.nightFrost != null) {
            float f = this.night;
            if (f > 0.001f) {
                if (f >= 0.999f) {
                    return backdrop.nightFrost;
                }
                if (backdrop != this.bgTo) {
                    return f < 0.5f ? backdrop.frost : backdrop.nightFrost;
                }
                int i = 0;
                while (true) {
                    int[] iArr = this.frostNight;
                    if (i >= iArr.length) {
                        return iArr;
                    }
                    iArr[i] = mix(backdrop.frost[i], backdrop.nightFrost[i], this.night);
                    i++;
                }
            }
        }
        return backdrop.frost;
    }

    private static long getDirSize(File file) {
        File[] fileArrListFiles;
        long dirSize = 0;
        if (file != null && file.exists() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                dirSize += file2.isDirectory() ? getDirSize(file2) : file2.length();
            }
        }
        return dirSize;
    }

    private int[] glassOf(Backdrop backdrop) {
        if (backdrop.nightGlass != null) {
            float f = this.night;
            if (f > 0.001f) {
                if (f >= 0.999f) {
                    return backdrop.nightGlass;
                }
                if (backdrop != this.bgTo) {
                    return f < 0.5f ? backdrop.lightGlass : backdrop.nightGlass;
                }
                int i = 0;
                while (true) {
                    int[] iArr = this.glassNight;
                    if (i >= iArr.length) {
                        return iArr;
                    }
                    iArr[i] = mix(backdrop.lightGlass[i], backdrop.nightGlass[i], this.night);
                    i++;
                }
            }
        }
        return backdrop.lightGlass;
    }

    private void initBottomIcons(Activity activity) {
        String[] strArr = {"symbols/bot_clean.png", "symbols/bot_storage.png", "symbols/bot_ram.png"};
        for (int i = 0; i < 3; i++) {
            try {
                InputStream inputStreamOpen = activity.getAssets().open(strArr[i]);
                try {
                    this.bottomIcons[i] = BitmapFactory.decodeStream(inputStreamOpen);
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                } catch (Throwable th) {
                    if (inputStreamOpen != null) {
                        try {
                            inputStreamOpen.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (Exception unused) {
            }
        }
    }

    private void invalidateAll() {
        View[] viewArr = {this.sky, this.heroLayer, this.status, this.platter, this.tiles, this.drawerLayer};
        for (int i = 0; i < 6; i++) {
            viewArr[i].invalidate();
        }
    }

    private static String label(List<HomeApps.Item> list, int i) {
        return (i < 0 || i >= list.size() || list.get(i).label == null) ? "" : list.get(i).label;
    }

    static /* synthetic */ int lambda$tuneInput$12(TvInputInfo tvInputInfo, TvInputInfo tvInputInfo2) {
        return tvInputInfo.getId().compareTo(tvInputInfo2.getId());
    }

    private StaticLayout layout(String str) {
        return StaticLayout.Builder.obtain(str, 0, str.length(), this.toastPaint, Math.max(1, (int) Math.min(Math.round(this.k * 720.0f), Math.ceil(Layout.getDesiredWidth(str, this.toastPaint))))).setMaxLines(2).setEllipsize(TextUtils.TruncateAt.END).build();
    }

    private void layoutBottomCard() {
        float f = this.k;
        float f2 = f * MARGIN;
        int i = this.w;
        float f3 = i > 0 ? i - (MARGIN * f) : f * CONTENT_R;
        float f4 = L_BOTTOM_TOP * f;
        float f5 = (f * L_BOTTOM_H) + f4;
        this.bottomCardRect.set(f2, f4, f3, f5);
        float f6 = this.k * 16.0f;
        float f7 = (f3 - f2) - (4.0f * f6);
        float fRound = Math.round(0.272f * f7);
        float f8 = 0.226f * f7;
        float fRound2 = Math.round(f8);
        float fRound3 = Math.round(f8);
        float fRound4 = Math.round(0.138f * f7);
        float[] fArr = {fRound, fRound2, fRound3, fRound4, f7 - (((fRound + fRound2) + fRound3) + fRound4)};
        for (int i2 = 0; i2 < 5; i2++) {
            this.bottomSectionRects[i2].set(f2, f4, fArr[i2] + f2, f5);
            f2 += fArr[i2] + f6;
        }
    }

    private void layoutDrawer() {
        int size = this.drawerItems.size();
        float f = this.k;
        float f2 = MARGIN * f;
        float f3 = CONTENT_R * f;
        float f4 = 18.0f * f;
        float f5 = BUTTON * f;
        int i = this.drawerInputs;
        int i2 = (i <= 0 || i >= size) ? 1 : 2;
        float fMin = Math.min(f * 230.0f, (((f3 - f2) - (Math.max(0, size - i2) * f4)) - ((i2 - 1) * f5)) / Math.max(1, size));
        float f6 = this.k * ROW_TOP;
        float f7 = f2;
        for (int i3 = 0; i3 < size; i3++) {
            if (i3 == this.drawerInputs && i3 > 0) {
                f7 += f5 - f4;
            }
            this.drawerRects[i3].set(f7, f6, f7 + fMin, (this.k * ROW_H) + f6);
            f7 += fMin + f4;
        }
        float f8 = this.k;
        float f9 = 708.0f * f8;
        this.quotesCard.set(f2, f9, f3, (f8 * 300.0f) + f9);
        this.drawerDirty = true;
    }

    private void layoutLight() {
        float f;
        if (this.lTab == null) {
            return;
        }
        float f2 = this.k;
        float f3 = SHADOW_BLUR * f2;
        float f4 = L_TABBAR_TOP * f2;
        float f5 = 226.0f * f2;
        float f6 = (f2 * MARGIN) - f3;
        int i = 0;
        for (int i2 = 0; i2 < 3; i2++) {
            this.topRects[i2].set(f6, f4, Math.max(this.lTabOn.measureText(tabs()[i2]), this.lTab.measureText(tabs()[i2])) + f6 + (2.0f * f3), f5);
            f6 = this.topRects[i2].right + (this.k * 4.0f);
        }
        float f7 = this.k;
        float f8 = 44.0f * f7;
        float f9 = CAPSULE_TOP * f7;
        int i3 = this.w;
        float f10 = i3 > 0 ? i3 - (f7 * MARGIN) : CONTENT_R * f7;
        int size = this.lightButtons.size() - 1;
        while (size >= 0) {
            float fMeasureText = (this.headerTextInactive == null || size >= this.lightButtons.size()) ? 70.0f * this.k : this.headerTextInactive.measureText(this.lightButtons.get(size).label);
            float f11 = this.k;
            this.headerPillRects[size].set(f10 - ((((24.0f * f11) + (8.0f * f11)) + fMeasureText) + (f11 * 28.0f)), f8, f10, f8 + f9);
            this.topRects[size + 3].set(this.headerPillRects[size]);
            f10 = this.headerPillRects[size].left - (this.k * 12.0f);
            size--;
        }
        float f12 = this.k * 400.0f;
        float f13 = this.headerPillRects[0].right - f12;
        float f14 = this.k;
        if (f13 < f14 * MARGIN) {
            f13 = f14 * MARGIN;
        }
        float f15 = f8 + f9 + (12.0f * f14);
        float f16 = 60.0f * f14;
        float f17 = f12 + f13;
        this.inputsPanelRect.set(f13, f15, f17, (7.0f * f16) + (f14 * 16.0f) + f15);
        int i4 = 0;
        while (true) {
            f = this.k;
            if (i4 >= 7) {
                break;
            }
            float f18 = (f * 8.0f) + f15 + (i4 * f16);
            this.inputsRowRects[i4].set((f * 8.0f) + f13, f18, f17 - (f * 8.0f), f18 + f16);
            i4++;
        }
        float f19 = L_CARDS_TOP * f;
        float f20 = L_CARD_H * f;
        float f21 = 40.0f * f;
        float f22 = MARGIN * f;
        float f23 = f * L_TALL_W;
        while (true) {
            RectF[] rectFArr = this.cardRects;
            if (i >= rectFArr.length) {
                this.statusDirty = true;
                this.heroDirty = true;
                return;
            } else {
                float f24 = (i * (f23 + f21)) + f22;
                rectFArr[i].set(f24, f19, f24 + f23, f19 + f20);
                i++;
            }
        }
    }

    private void layoutShelf() {
        int size = this.shelf.size();
        float f = this.k;
        float f2 = L_BUTTON_GAP * f;
        float f3 = L_TILE_H * f;
        int i = size - 1;
        float fMin = Math.min(f * 236.0f, ((1760.0f * f) - (Math.max(0, i) * f2)) / Math.max(1, size));
        float fMax = (size * fMin) + (Math.max(0, i) * f2);
        float f4 = (this.w - fMax) / 2.0f;
        float f5 = this.k * 708.0f;
        float f6 = f3 + f5;
        this.platterRect.set(f4, f5, fMax + f4, f6);
        for (int i2 = 0; i2 < size; i2++) {
            this.tileRects[i2].set(f4, f5, f4 + fMin, f6);
            f4 += fMin + f2;
        }
        this.crispLogos.clear();
        layoutBottomCard();
    }

    private void layoutStatus() {
        float f;
        if (this.capsuleText == null) {
            return;
        }
        int size = this.statusItems.size();
        float f2 = this.k;
        float f3 = BUTTON * f2;
        float f4 = 4.0f * f2;
        float f5 = f2 * 6.0f;
        if (showInfo()) {
            float fMeasureText = (this.k * SHADOW_BLUR) + this.capsuleText.measureText(this.clockText);
            HomeData.Weather weather = this.data.weather;
            if (!Double.isNaN(weather.temp) && Prefs.weather()) {
                fMeasureText += (this.k * TILE_RADIUS) + Symbols.width(getContext(), Symbols.weather(weather.code, weather.isDay), this.k * 24.0f) + (this.k * 8.0f) + this.capsuleText.measureText(HomeData.degrees(weather.temp));
            }
            f = fMeasureText + (this.k * TILE_RADIUS);
        } else {
            f = 0.0f;
        }
        this.capsuleInfoW = f;
        float fMax = (size * f3) + (Math.max(0, size - 1) * f4);
        float f6 = this.k;
        float f7 = CONTENT_R * f6;
        float f8 = CAPSULE_TOP * f6;
        float f9 = (f7 - f5) - fMax;
        if (f > 0.0f) {
            f5 = (12.0f * f6) + f;
        }
        this.capsuleRect.set(f9 - f5, f8, f7, (f6 * 68.0f) + f8);
        float fCenterY = this.capsuleRect.centerY();
        for (int i = 0; i < size; i++) {
            float f10 = f3 / 2.0f;
            this.statusRects[i].set(f9, fCenterY - f10, f9 + f3, f10 + fCenterY);
            f9 += f3 + f4;
        }
        this.statusDirty = true;
    }

    private Hero makeHero() {
        Hero hero = new Hero();
        Recs.Pick pickCurrentPick = currentPick();
        if (pickCurrentPick == null) {
            hero.clock = true;
            hero.label = Ui.date(System.currentTimeMillis()).toUpperCase(Ui.locale());
            return hero;
        }
        hero.label = Recs.periodLabel();
        hero.title = pickCurrentPick.title == null ? "" : pickCurrentPick.title;
        hero.meta = pickCurrentPick.meta != null ? pickCurrentPick.meta : "";
        hero.button = pickCurrentPick.pkg != null;
        hero.dots = this.picks.size();
        hero.dot = this.pickIndex;
        hero.titleLayout = StaticLayout.Builder.obtain(hero.title, 0, hero.title.length(), this.titlePaint, Math.max(1, Math.round(this.k * HERO_TITLE_W))).setMaxLines(2).setEllipsize(TextUtils.TruncateAt.END).setLineSpacing(0.0f, 0.94f).setIncludePad(false).build();
        return hero;
    }

    private void makeLightButtons() {
        this.lightButtons.clear();
        this.lightButtons.add(HomeApps.action(7, "inputs", Ui.tr("Entradas", "Inputs", "Entradas"), "hdmi"));
        this.lightButtons.add(HomeApps.action(WIDGETS, "wifi", "Wi-Fi", "wifi"));
    }

    private void makePaints() {
        Paint paintText = Ui.text(Ui.medium, this.k * 25.0f, -939524097);
        this.labelPaint = paintText;
        paintText.setLetterSpacing(0.1f);
        TextPaint textPaint = new TextPaint(Ui.text(Ui.displayMedium, this.k * 76.0f, -1));
        this.titlePaint = textPaint;
        textPaint.setLetterSpacing(0.005f);
        Paint paintText2 = Ui.text(Ui.medium, this.k * 29.0f, -771751937);
        this.metaPaint = paintText2;
        paintText2.setLetterSpacing(0.014f);
        Paint paintNumbers = Ui.numbers(Ui.thin, this.k * 176.0f, -1);
        this.clockPaint = paintNumbers;
        paintNumbers.setLetterSpacing(-0.01f);
        Paint[] paintArr = {this.labelPaint, this.titlePaint, this.metaPaint, this.clockPaint};
        for (int i = 0; i < 4; i++) {
            Paint paint = paintArr[i];
            float f = this.k;
            paint.setShadowLayer(TILE_RADIUS * f, 0.0f, f * 2.0f, 1493172224);
        }
        Paint paintText3 = Ui.text(Ui.displaySemibold, this.k * 76.0f, L_INK);
        this.lTitle = paintText3;
        paintText3.setLetterSpacing(0.004f);
        this.lTab = Ui.text(Ui.medium, this.k * 30.0f, L_DIM);
        this.lTabOn = Ui.text(Ui.semibold, this.k * 30.0f, L_INK);
        Paint paintText4 = Ui.text(Ui.semibold, this.k * 31.0f, L_INK);
        this.lCardTitle = paintText4;
        paintText4.setLetterSpacing(0.012f);
        this.lCardMeta = Ui.text(Ui.medium, this.k * 25.0f, L_DIM);
        this.lQuote = Ui.numbers(Ui.regular, this.k * 21.0f, L_FAINT);
        Paint paintText5 = Ui.text(Ui.semibold, this.k * 25.0f, L_INK);
        this.lTip = paintText5;
        paintText5.setTextAlign(Paint.Align.CENTER);
        this.lDate = Ui.text(Ui.semibold, this.k * 34.0f, L_DIM);
        Paint paintNumbers2 = Ui.numbers(Ui.light, this.k * 176.0f, L_INK);
        this.lClock = paintNumbers2;
        paintNumbers2.setLetterSpacing(-0.01f);
        this.lDate.setTextAlign(Paint.Align.RIGHT);
        this.lClock.setTextAlign(Paint.Align.RIGHT);
        this.clockWeather = Ui.text(Ui.medium, this.k * 30.0f, -1);
        Paint paintText6 = Ui.text(Ui.medium, this.k * 25.0f, -419430401);
        this.clockWeatherDetail = paintText6;
        paintText6.setTextAlign(Paint.Align.RIGHT);
        Paint paint2 = this.clockWeather;
        float f2 = this.k;
        paint2.setShadowLayer(f2 * 16.0f, 0.0f, f2 * 2.0f, -1728053248);
        Paint paint3 = this.clockWeatherDetail;
        float f3 = this.k;
        paint3.setShadowLayer(f3 * 16.0f, 0.0f, f3 * 2.0f, -1728053248);
        this.lClockQuote = Ui.numbers(Ui.medium, this.k * 28.0f, L_DIM);
        this.buttonPaint = Ui.text(Ui.semibold, this.k * 29.0f, INK);
        this.capsuleText = Ui.numbers(Ui.medium, this.k * 29.0f, -218103809);
        Paint paintText7 = Ui.text(Ui.semibold, this.k * 25.0f, -218103809);
        this.tipPaint = paintText7;
        paintText7.setTextAlign(Paint.Align.CENTER);
        Paint paint4 = this.tipPaint;
        float f4 = this.k;
        paint4.setShadowLayer(f4 * 16.0f, 0.0f, f4 * 1.0f, -1728053248);
        Paint paintNumbers3 = Ui.numbers(Ui.regular, this.k * 21.0f, -1191182337);
        this.quotePaint = paintNumbers3;
        float f5 = this.k;
        paintNumbers3.setShadowLayer(f5 * 14.0f, 0.0f, f5 * 1.0f, -1728053248);
        Paint paintText8 = Ui.text(Ui.medium, this.k * 21.0f, -1711276033);
        this.staleQuote = paintText8;
        paintText8.setTextAlign(Paint.Align.RIGHT);
        this.rowTitle = Ui.text(Ui.semibold, this.k * 25.0f, -1275068417);
        Paint paintText9 = Ui.text(Ui.medium, this.k * 23.0f, -335544321);
        this.drawerLabel = paintText9;
        paintText9.setTextAlign(Paint.Align.CENTER);
        this.cardTitle = Ui.text(Ui.semibold, this.k * 25.0f, -1275068417);
        this.cardText = Ui.text(Ui.medium, this.k * 29.0f, -218103809);
        this.cardDim = Ui.numbers(Ui.medium, this.k * 23.0f, -1375731713);
        Paint paintText10 = Ui.text(Ui.medium, this.k * 21.0f, -1711276033);
        this.cardDimRight = paintText10;
        paintText10.setTextAlign(Paint.Align.RIGHT);
        this.bigTemp = Ui.numbers(Ui.light, this.k * 100.0f, -1);
        Paint paintNumbers4 = Ui.numbers(Ui.medium, this.k * TILE_RADIUS, -1375731713);
        this.hourPaint = paintNumbers4;
        paintNumbers4.setTextAlign(Paint.Align.CENTER);
        Paint paintNumbers5 = Ui.numbers(Ui.medium, this.k * SHADOW_BLUR, -218103809);
        this.hourTemp = paintNumbers5;
        paintNumbers5.setTextAlign(Paint.Align.CENTER);
        Paint paintNumbers6 = Ui.numbers(Ui.medium, this.k * SHADOW_BLUR, -218103809);
        this.pricePaint = paintNumbers6;
        paintNumbers6.setTextAlign(Paint.Align.RIGHT);
        Paint paintNumbers7 = Ui.numbers(Ui.semibold, this.k * 21.0f, -1);
        this.changePaint = paintNumbers7;
        paintNumbers7.setTextAlign(Paint.Align.CENTER);
        Paint paintText11 = Ui.text(Ui.displaySemibold, this.k * 40.0f, -1);
        this.sheetTitle = paintText11;
        paintText11.setTextAlign(Paint.Align.CENTER);
        TextPaint textPaint2 = new TextPaint(Ui.text(Ui.medium, this.k * 30.0f, -637534209));
        this.gridLabel = textPaint2;
        textPaint2.setTextAlign(Paint.Align.CENTER);
        this.toastPaint = new TextPaint(Ui.text(Ui.medium, this.k * SHADOW_BLUR, -218103809));
        this.shadow.setMaskFilter(new BlurMaskFilter(this.k * SHADOW_BLUR, BlurMaskFilter.Blur.NORMAL));
        this.shadowSoft.setMaskFilter(new BlurMaskFilter(this.k * 12.0f, BlurMaskFilter.Blur.NORMAL));
        this.shadowDeep.setMaskFilter(new BlurMaskFilter(this.k * 30.0f, BlurMaskFilter.Blur.NORMAL));
        this.halo.setMaskFilter(new BlurMaskFilter(this.k * TILE_RADIUS, BlurMaskFilter.Blur.NORMAL));
        this.border.setStyle(Paint.Style.STROKE);
        this.border.setStrokeWidth(this.k * 2.0f);
        this.rim.setStyle(Paint.Style.STROKE);
        this.rim.setStrokeWidth(this.k * 2.5f);
        Paint paintText12 = Ui.text(Ui.semibold, this.k * 21.0f, -1);
        this.botTitle = paintText12;
        paintText12.setLetterSpacing(0.008f);
        this.botSubtitle = Ui.text(Ui.medium, this.k * 16.0f, -1275068417);
        Paint paintText13 = Ui.text(Ui.semibold, this.k * TILE_RADIUS, -2130706433);
        this.botChevron = paintText13;
        paintText13.setTextAlign(Paint.Align.RIGHT);
        Paint paint5 = new Paint(1);
        this.botTrack = paint5;
        paint5.setColor(872415231);
        this.botTrack.setStyle(Paint.Style.FILL);
        Paint paint6 = new Paint(1);
        this.botFill = paint6;
        paint6.setColor(-16723201);
        this.botFill.setStyle(Paint.Style.FILL);
        Paint paint7 = new Paint(1);
        this.botSeparator = paint7;
        paint7.setColor(654311423);
        this.botSeparator.setStrokeWidth(this.k * WIGGLE_DEG);
        Paint paint8 = new Paint(1);
        this.botFocusRing = paint8;
        paint8.setStyle(Paint.Style.STROKE);
        this.botFocusRing.setStrokeWidth(this.k * 2.5f);
        this.botFocusRing.setColor(-13058568);
        Paint paint9 = new Paint(1);
        this.botCardBg = paint9;
        paint9.setStyle(Paint.Style.FILL);
        this.botCardBg.setColor(-653454300);
        Paint paint10 = new Paint(1);
        this.botCardBorder = paint10;
        paint10.setStyle(Paint.Style.STROKE);
        this.botCardBorder.setStrokeWidth(this.k * WIGGLE_DEG);
        this.botCardBorder.setColor(654311423);
        Paint paint11 = new Paint(1);
        this.botFocusGlow = paint11;
        paint11.setStyle(Paint.Style.STROKE);
        this.botFocusGlow.setStrokeWidth(this.k * 6.0f);
        this.botFocusGlow.setColor(-2145033237);
        this.botFocusGlow.setMaskFilter(new BlurMaskFilter(this.k * 14.0f, BlurMaskFilter.Blur.NORMAL));
        Paint paintText14 = Ui.text(Ui.semibold, this.k * 18.0f, -1);
        this.botCenterLabel = paintText14;
        paintText14.setTextAlign(Paint.Align.CENTER);
        Paint paint12 = new Paint(1);
        this.shelfFocusBorder = paint12;
        paint12.setStyle(Paint.Style.STROKE);
        this.shelfFocusBorder.setStrokeWidth(this.k * 3.0f);
        this.shelfFocusBorder.setColor(-16745729);
        Paint paint13 = new Paint(1);
        this.shelfFocusGlow = paint13;
        paint13.setStyle(Paint.Style.STROKE);
        this.shelfFocusGlow.setStrokeWidth(this.k * 6.0f);
        this.shelfFocusGlow.setColor(-2147452161);
        this.shelfFocusGlow.setMaskFilter(new BlurMaskFilter(this.k * 12.0f, BlurMaskFilter.Blur.NORMAL));
        Paint paint14 = new Paint(1);
        this.shelfTileBg = paint14;
        paint14.setStyle(Paint.Style.FILL);
        this.shelfTileBg.setColor(-653454300);
        Paint paint15 = new Paint(1);
        this.headerActiveFill = paint15;
        paint15.setColor(-1);
        this.headerActiveFill.setStyle(Paint.Style.FILL);
        Paint paint16 = new Paint(1);
        this.headerInactiveFill = paint16;
        paint16.setColor(-1945037018);
        this.headerInactiveFill.setStyle(Paint.Style.FILL);
        Paint paint17 = new Paint(1);
        this.headerPillGlow = paint17;
        paint17.setColor(-2138350346);
        this.headerPillGlow.setMaskFilter(new BlurMaskFilter(this.k * 14.0f, BlurMaskFilter.Blur.NORMAL));
        Paint paint18 = new Paint(1);
        this.headerPillBorder = paint18;
        paint18.setStyle(Paint.Style.STROKE);
        this.headerPillBorder.setStrokeWidth(this.k * WIGGLE_DEG);
        this.headerPillBorder.setColor(788529151);
        this.headerTextActive = Ui.text(Ui.semibold, this.k * 21.0f, -15592420);
        this.headerTextInactive = Ui.text(Ui.medium, this.k * 21.0f, -1);
        Paint paint19 = new Paint(1);
        this.inputsRowActiveFill = paint19;
        paint19.setColor(-1);
        this.inputsRowActiveFill.setStyle(Paint.Style.FILL);
        Paint paint20 = new Paint(1);
        this.inputsRowGlow = paint20;
        paint20.setColor(-1718919946);
        this.inputsRowGlow.setMaskFilter(new BlurMaskFilter(this.k * 16.0f, BlurMaskFilter.Blur.NORMAL));
        Paint paint21 = new Paint(1);
        this.inputsRowBorder = paint21;
        paint21.setStyle(Paint.Style.STROKE);
        this.inputsRowBorder.setStrokeWidth(this.k * WIGGLE_DEG);
        this.inputsRowBorder.setColor(-3885571);
        Paint paint22 = new Paint(1);
        this.inputsCircleActive = paint22;
        paint22.setColor(-14539208);
        this.inputsCircleActive.setStyle(Paint.Style.FILL);
        Paint paint23 = new Paint(1);
        this.inputsCircleInactive = paint23;
        paint23.setColor(858997077);
        this.inputsCircleInactive.setStyle(Paint.Style.FILL);
        this.inputsTextActive = Ui.text(Ui.semibold, this.k * TILE_RADIUS, -15656921);
        this.inputsTextInactive = Ui.text(Ui.medium, this.k * TILE_RADIUS, -1);
        this.inputsChevronActive = Ui.text(Ui.semibold, this.k * 24.0f, -15656921);
        this.inputsChevronInactive = Ui.text(Ui.medium, this.k * 24.0f, -2137742408);
        Paint paint24 = new Paint(1);
        this.inputsDivider = paint24;
        paint24.setColor(352321535);
        this.inputsDivider.setStrokeWidth(this.k * 1.0f);
    }

    private static void measure(View view, int i, int i2) {
        view.measure(View.MeasureSpec.makeMeasureSpec(i, 1073741824), View.MeasureSpec.makeMeasureSpec(i2, 1073741824));
    }

    private static int mix(int i, int i2, float f) {
        float f2 = 1.0f - f;
        return Math.round(((i & 255) * f2) + ((i2 & 255) * f)) | (-16777216) | (Math.round((((i >> 16) & 255) * f2) + (((i2 >> 16) & 255) * f)) << 16) | (Math.round((((i >> WIDGETS) & 255) * f2) + (((i2 >> WIDGETS) & 255) * f)) << WIDGETS);
    }

    private void move(int i, int i2) {
        int i3;
        if (this.sheetOpen) {
            moveGrid(i, i2);
            return;
        }
        if (moveLight(i, i2)) {
            return;
        }
        int i4 = this.zone;
        if (i4 != 0) {
            if (i4 != 1) {
                if (i4 != 2) {
                    if (i4 == WIDGETS) {
                        List<Integer> listWidgets = widgets();
                        int iIndexOf = listWidgets.indexOf(Integer.valueOf(this.widgetIndex));
                        if (i2 < 0 || iIndexOf < 0) {
                            this.zone = 3;
                        } else if (i == 0 || (i3 = iIndexOf + i) < 0 || i3 >= listWidgets.size()) {
                            return;
                        } else {
                            this.widgetIndex = listWidgets.get(i3).intValue();
                        }
                    } else if (i != 0) {
                        int iMax = Math.max(0, Math.min(this.drawerItems.size() - 1, this.drawerIndex + i));
                        if (iMax == this.drawerIndex) {
                            return;
                        } else {
                            this.drawerIndex = iMax;
                        }
                    } else if (i2 < 0) {
                        closeDrawer();
                    } else {
                        if (!talkBack() || widgets().isEmpty()) {
                            return;
                        }
                        this.zone = WIDGETS;
                        this.widgetIndex = widgets().get(0).intValue();
                    }
                } else if (i != 0) {
                    int iMax2 = Math.max(0, Math.min(this.shelf.size() - 1, this.shelfIndex + i));
                    if (iMax2 == this.shelfIndex) {
                        return;
                    } else {
                        this.shelfIndex = iMax2;
                    }
                } else if (i2 < 0) {
                    Hero hero = this.hero;
                    if (hero != null && hero.button) {
                        this.zone = 1;
                    } else {
                        if (this.statusItems.isEmpty()) {
                            return;
                        }
                        this.zone = 0;
                        this.statusIndex = this.shelf.isEmpty() ? 0 : nearest(this.statusRects, this.tileRects[this.shelfIndex].centerX());
                    }
                } else if (this.drawerItems.isEmpty()) {
                    return;
                } else {
                    openDrawer();
                }
            } else if (i != 0) {
                if (!browse(i)) {
                    return;
                }
            } else if (i2 >= 0) {
                this.zone = 2;
            } else {
                if (this.statusItems.isEmpty()) {
                    return;
                }
                this.zone = 0;
                this.statusIndex = 0;
            }
        } else if (i != 0) {
            int iMax3 = Math.max(0, Math.min(this.statusItems.size() - 1, this.statusIndex + i));
            if (iMax3 == this.statusIndex) {
                return;
            } else {
                this.statusIndex = iMax3;
            }
        } else {
            if (i2 <= 0) {
                return;
            }
            Hero hero2 = this.hero;
            if (hero2 == null || !hero2.button) {
                this.zone = 2;
                if (!this.shelf.isEmpty()) {
                    this.shelfIndex = nearest(this.tileRects, this.statusRects[this.statusIndex].centerX());
                }
            } else {
                this.zone = 1;
            }
        }
        retarget(false);
        this.click.move();
    }

    private void moveGrid(int i, int i2) {
        int size = this.others.size();
        if (size == 0) {
            return;
        }
        int iMin = this.gridIndex;
        int i3 = iMin / 5;
        int i4 = iMin % 5;
        int i5 = (size + 4) / 5;
        if (i != 0) {
            int i6 = i + iMin;
            if (i6 >= 0 && i6 < size && i6 / 5 == i3) {
                iMin = i6;
            }
        } else {
            int i7 = i3 + i2;
            if (i7 >= 0 && i7 < i5) {
                iMin = Math.min(size - 1, (i7 * 5) + i4);
            }
        }
        if (iMin == this.gridIndex) {
            return;
        }
        this.gridIndex = iMin;
        retargetGrid(false);
        this.click.move();
        this.gridDirty = true;
    }

    private boolean moveLight(int i, int i2) {
        int i3 = this.zone;
        if (i3 != 2) {
            if (i3 != 4) {
                if (i3 != 5) {
                    if (i3 != 6) {
                        if (i3 != 7) {
                            return false;
                        }
                        if (i2 < 0) {
                            int i4 = this.inputsIndex;
                            if (i4 > 0) {
                                this.inputsIndex = i4 - 1;
                            } else {
                                this.zone = 4;
                                this.topIndex = 3;
                            }
                        } else if (i2 > 0) {
                            int i5 = this.inputsIndex;
                            if (i5 < 6) {
                                this.inputsIndex = i5 + 1;
                            } else {
                                this.zone = 2;
                                this.inputsMenuOpen = false;
                            }
                        } else {
                            if (i <= 0) {
                                return true;
                            }
                            this.zone = 4;
                            this.topIndex = 4;
                            this.inputsMenuOpen = false;
                        }
                    } else if (i != 0) {
                        int iMax = Math.max(0, Math.min(4, this.bottomIndex + i));
                        if (iMax == this.bottomIndex) {
                            return true;
                        }
                        this.bottomIndex = iMax;
                    } else {
                        if (i2 >= 0) {
                            return true;
                        }
                        this.zone = 2;
                        if (!this.shelf.isEmpty()) {
                            this.shelfIndex = nearest(this.tileRects, this.shelf.size(), this.bottomSectionRects[this.bottomIndex].centerX());
                        }
                    }
                } else if (i != 0) {
                    int iMax2 = Math.max(0, Math.min(this.cards.size() - 1, this.cardIndex + i));
                    if (iMax2 == this.cardIndex) {
                        return true;
                    }
                    this.cardIndex = iMax2;
                } else if (i2 < 0) {
                    this.zone = 4;
                    this.topIndex = this.tab;
                } else {
                    this.zone = 2;
                    if (!this.shelf.isEmpty()) {
                        RectF[] rectFArr = this.tileRects;
                        this.shelfIndex = nearest(rectFArr, rectFArr.length, this.cardRects[this.cardIndex].centerX());
                    }
                }
            } else if (i != 0) {
                int iMax3 = Math.max(3, Math.min(4, this.topIndex + i));
                if (iMax3 == this.topIndex) {
                    return true;
                }
                this.topIndex = iMax3;
                this.inputsMenuOpen = false;
            } else {
                if (i2 <= 0) {
                    return true;
                }
                if (this.topIndex == 3 && this.inputsMenuOpen) {
                    this.zone = 7;
                    this.inputsIndex = 0;
                } else {
                    this.zone = 2;
                    this.inputsMenuOpen = false;
                    if (!this.shelf.isEmpty()) {
                        this.shelfIndex = nearest(this.tileRects, this.shelf.size(), this.headerPillRects[this.topIndex - 3].centerX());
                    }
                }
            }
        } else if (i2 > 0) {
            this.zone = 6;
            this.bottomIndex = nearest(this.bottomSectionRects, 5, this.tileRects[this.shelfIndex].centerX());
        } else {
            if (i2 >= 0 || this.shelf.isEmpty()) {
                return false;
            }
            this.zone = 4;
            this.topIndex = nearest(this.headerPillRects, 2, this.tileRects[this.shelfIndex].centerX()) + 3;
            this.inputsMenuOpen = false;
        }
        retarget(false);
        this.click.move();
        return true;
    }

    private static int nearest(RectF[] rectFArr, float f) {
        float f2 = Float.MAX_VALUE;
        int i = 0;
        for (int i2 = 0; i2 < rectFArr.length; i2++) {
            float fAbs = Math.abs(rectFArr[i2].centerX() - f);
            if (fAbs < f2) {
                i = i2;
                f2 = fAbs;
            }
        }
        return i;
    }

    private static int nearest(RectF[] rectFArr, int i, float f) {
        float f2 = Float.MAX_VALUE;
        int i2 = 0;
        for (int i3 = 0; i3 < Math.min(i, rectFArr.length); i3++) {
            float fAbs = Math.abs(rectFArr[i3].centerX() - f);
            if (fAbs < f2) {
                i2 = i3;
                f2 = fAbs;
            }
        }
        return i2;
    }

    private void neutralGlass() {
        int iBlend = blend(-1315856, -15461354, this.night);
        Arrays.fill(this.neutralFrostPx, iBlend);
        Arrays.fill(this.neutralGlassPx, iBlend);
        this.scene.setFrost(this.neutralFrostPx);
        this.scene.setGlassImage(this.neutralGlassPx);
        this.nightPair = false;
    }

    private void nightChanged() {
        Backdrop backdrop;
        if (this.bgFadeAt == 0 && (backdrop = this.bgTo) != null && backdrop.lightGlass != null) {
            this.scene.setFrost(frostOf(this.bgTo));
            if (this.nightAt == 0 || this.bgTo.nightGlass == null) {
                this.scene.setGlassImage(glassOf(this.bgTo));
                this.nightPair = false;
            } else {
                if (!this.nightPair) {
                    this.scene.setGlassImages(this.bgTo.lightGlass, this.bgTo.nightGlass);
                    this.nightPair = true;
                }
                this.scene.setGlassMix(this.night);
            }
        } else if (this.bgFadeAt == 0 && this.bgTo == null) {
            neutralGlass();
        }
        this.drawerDirty = true;
        this.tilesDirty = true;
        this.statusDirty = true;
        this.heroDirty = true;
        this.sky.invalidate();
        this.platter.invalidate();
    }

    private void openDrawer() {
        if (this.drawerItems.isEmpty()) {
            return;
        }
        this.drawerOpen = true;
        this.drawer.target = 1.0f;
        this.zone = 3;
        int i = 0;
        this.drawerIndex = this.shelf.isEmpty() ? 0 : nearest(this.drawerRects, this.tileRects[this.shelfIndex].centerX());
        while (true) {
            Spring[] springArr = this.drawerFocus;
            if (i >= springArr.length) {
                this.drawerDirty = true;
                return;
            } else {
                springArr[i].snap(i == this.drawerIndex ? 1.0f : 0.0f);
                i++;
            }
        }
    }

    private void openSheet() {
        this.sheetOpen = true;
        this.gridIndex = 0;
        this.scroll.snap(0.0f);
        retargetGrid(true);
        retarget(false);
        this.sheet.target = 1.0f;
        this.gridDirty = true;
    }

    private void performCacheClean() {
        final ProgressDialog progressDialog = new ProgressDialog(this.activity, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        progressDialog.setTitle(Ui.tr("Otimizando TV…", "Optimizing TV…", "Optimizando TV…"));
        progressDialog.setMessage(Ui.tr("Liberando memória e limpando cache…", "Freeing memory and clearing cache…", "Liberando memoria y limpiando caché…"));
        progressDialog.setIndeterminate(true);
        progressDialog.setCancelable(false);
        try {
            progressDialog.show();
        } catch (Exception unused) {
        }
        LOADER.execute(new Runnable() { // from class: io.freemytv.HomeView.13
            @Override // java.lang.Runnable
            public final void run() {
                HomeView.this.m10lambda$performCacheClean$3$iofreemytvHomeView(progressDialog);
            }
        });
    }

    /** Closes the apps left in the background and drops this screen's spare caches; says how much it really freed. */
    private void performRamOptimize() {
        LOADER.execute(() -> {
            long freed = freeMemory(activity, askDebugging());
            handler.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                updateSystemStats();
                tilesDirty = true;
                invalidate();
                showToast(freedText(freed, -1));
            });
        });
    }

    /**
     * Asks Android to close the apps sitting in the background (only cached ones: never the one on screen, playing
     * music or running a service; their settings and data stay). Returns the memory that became available, in bytes.
     */
    static long freeMemory(Context c, Adb.Approval approval) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        if (am == null) return 0;
        ActivityManager.MemoryInfo before = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(before);
        PackageManager pm = c.getPackageManager();
        Set<String> seen = new HashSet<>();
        for (String category : new String[] {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(category), 0)) {
                String pkg = ri.activityInfo.packageName;
                if (pkg.equals(c.getPackageName()) || !seen.add(pkg)) continue;
                try {
                    am.killBackgroundProcesses(pkg);
                } catch (RuntimeException e) {
                    AppLog.w("could not close " + pkg + ": " + e.getMessage());
                }
            }
        }
        // Since Android 14 killBackgroundProcesses only reaches this app's own processes: the TV's ADB (the same
        // connection the mode switch uses) closes the cached ones. The app on screen and any music keep running.
        try (Adb adb = Adb.connect(c, 60_000, approval)) {
            adb.shell("am kill-all");
        } catch (IOException e) {
            AppLog.w("am kill-all: " + e.getMessage());
        }
        HomeApps.trimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW);
        Recs.get(c).trim(false);
        try {
            Thread.sleep(400);   // the system reports the memory once the processes are gone
        } catch (InterruptedException ignored) {
        }
        ActivityManager.MemoryInfo after = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(after);
        return Math.max(0, after.availMem - before.availMem);
    }

    /** The first time, the TV asks to allow this app's debugging key: say so on screen. */
    private Adb.Approval askDebugging() {
        return () -> handler.post(() -> showToast(Ui.tr("Aceite “Permitir depuração” na TV (marque “Sempre permitir”).",
                "Accept “Allow USB debugging?” on the TV (tick “Always allow”).")));
    }

    /** "Freed 312 MB of RAM" (and the cache, when it was cleaned: cacheBytes >= 0). */
    private static String freedText(long ramBytes, long cacheBytes) {
        long ram = ramBytes / (1024 * 1024), cache = cacheBytes < 0 ? -1 : cacheBytes / (1024 * 1024);
        String line = ram >= 10 ? Ui.tr("✓ " + ram + " MB de RAM liberados", "✓ Freed " + ram + " MB of RAM", "✓ " + ram + " MB de RAM liberados")
                : Ui.tr("✓ A memória já estava livre", "✓ Memory was already free", "✓ La memoria ya estaba libre");
        if (cache >= 0) line += "\n" + Ui.tr("Cache: " + cache + " MB apagados", "Cache: " + cache + " MB cleared", "Caché: " + cache + " MB borrados");
        return line;
    }

    private static String pickText(Recs.Pick pick) {
        if (pick == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(pick.title != null ? pick.title : "");
        if (pick.meta != null && !pick.meta.isEmpty()) {
            sb.append(", ");
            sb.append(pick.meta);
        }
        String strServiceName = Recs.serviceName(pick);
        if (strServiceName != null && !strServiceName.isEmpty()) {
            sb.append(". App: ");
            sb.append(strServiceName);
        }
        return sb.toString();
    }

    private boolean picksOn() {
        return Recs.hasKey(getContext());
    }

    private static void place(View view, int i, int i2) {
        view.layout(i, i2, view.getMeasuredWidth() + i, view.getMeasuredHeight() + i2);
    }

    private String quotesText() {
        StringBuilder sb = new StringBuilder(Ui.tr("Cotações", "Crypto"));
        String strStaleness = HomeData.staleness(this.data.pricesAt, 300000L);
        sb.append(", ");
        sb.append(strStaleness.isEmpty() ? Ui.tr("variação em 24 h", "24h change") : Ui.tr("de ", "", "de ") + strStaleness);
        sb.append('.');
        for (int i : HomeData.active()) {
            sb.append(' ');
            sb.append(HomeData.coinName(i));
            sb.append(' ');
            sb.append(HomeData.brl(this.data.prices[i]));
            if (!Double.isNaN(this.data.changes[i])) {
                sb.append(", ");
                sb.append(HomeData.change(this.data.changes[i]));
            }
            sb.append('.');
        }
        return sb.toString();
    }

    private void refreshDrawerText() {
        String str;
        HomeData.Weather weather = this.data.weather;
        boolean z = (Prefs.version == this.textPrefs && Ui.language.equals(this.textLanguage)) ? false : true;
        this.textPrefs = Prefs.version;
        this.textLanguage = Ui.language;
        if (weather != this.textWeather || z) {
            this.textWeather = weather;
            this.weatherTitle = Prefs.city().isEmpty() ? Ui.tr("Clima", "Weather") : Prefs.city();
            this.nowTemp = HomeData.degrees(weather.temp);
            if (Ui.ru) {
                str = "Макс. " + HomeData.degrees(weather.max) + "   Мин. " + HomeData.degrees(weather.min);
            } else if (Ui.en) {
                str = "H:" + HomeData.degrees(weather.max) + "   L:" + HomeData.degrees(weather.min);
            } else if (Ui.de) {
                str = "H:" + HomeData.degrees(weather.max) + "   T:" + HomeData.degrees(weather.min);
            } else {
                str = "Máx. " + HomeData.degrees(weather.max) + "   Mín. " + HomeData.degrees(weather.min);
            }
            this.highLow = str;
            for (int i = 0; i < weather.hours.size() && i < 6; i++) {
                this.hourText[i] = HomeData.hour(weather.hours.get(i).longValue());
                this.hourTempText[i] = HomeData.degrees(weather.hourTemp.get(i).doubleValue());
            }
            this.sunriseText = Ui.tr("Nascer ", "Sunrise ") + Ui.time(weather.sunrise);
            this.sunsetText = Ui.tr("Pôr do sol ", "Sunset ") + Ui.time(weather.sunset);
        }
        long jCurrentTimeMillis = System.currentTimeMillis() / 60000;
        if (this.data.pricesAt == this.textPricesAt && jCurrentTimeMillis == this.textMinute && !z) {
            return;
        }
        this.textPricesAt = this.data.pricesAt;
        this.textMinute = jCurrentTimeMillis;
        String strStaleness = HomeData.staleness(this.data.pricesAt, 300000L);
        this.staleText = strStaleness.isEmpty() ? Ui.tr("variação em 24 h", "24h change") : Ui.tr("de ", "", "de ") + strStaleness;
        for (int i2 = 0; i2 < HomeData.COINS.length; i2++) {
            this.priceText[i2] = HomeData.brl(this.data.prices[i2]);
            this.changeText[i2] = HomeData.change(this.data.changes[i2]);
        }
    }

    private void refreshHero(boolean z) {
        Hero heroMakeHero = makeHero();
        if (heroMakeHero.sameText(this.hero) && this.hero.dots == heroMakeHero.dots && this.hero.dot == heroMakeHero.dot && this.hero.button == heroMakeHero.button) {
            return;
        }
        Hero hero = this.hero;
        boolean z2 = (hero == null || (hero.clock == heroMakeHero.clock && this.hero.title.equals(heroMakeHero.title))) ? false : true;
        if (z && z2) {
            this.heroFrom = this.hero;
            this.heroFadeAt = SystemClock.uptimeMillis();
        }
        Hero hero2 = this.hero;
        boolean z3 = hero2 == null || hero2.clock != heroMakeHero.clock;
        this.hero = heroMakeHero;
        this.heroDirty = true;
        if (z3) {
            layoutStatus();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reload() {
        final Context applicationContext = getContext().getApplicationContext();
        LOADER.execute(new Runnable() { // from class: io.freemytv.HomeView.10
            @Override // java.lang.Runnable
            public final void run() {
                HomeView.this.m12lambda$reload$9$iofreemytvHomeView(applicationContext);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reloadSoon() {
        this.handler.removeCallbacks(this.reloadSoon);
        this.handler.postDelayed(this.reloadSoon, HOLD_MS);
    }

    private boolean reorderKey(KeyEvent keyEvent, boolean z) {
        int keyCode = keyEvent.getKeyCode();
        if (keyCode == 4) {
            if (!z) {
                if (this.backDown && !keyEvent.isCanceled()) {
                    cancelReorder(false);
                    this.click.move();
                }
                this.backDown = false;
            } else if (keyEvent.getRepeatCount() == 0) {
                this.backDown = true;
            }
            return true;
        }
        if (keyCode != 66 && keyCode != 160) {
            switch (keyCode) {
                case 21:
                case 22:
                    if (z) {
                        shiftReorder(keyEvent.getKeyCode() == 21 ? -1 : 1);
                        break;
                    }
                case 19:
                case 20:
                    return true;
                case 23:
                    break;
                default:
                    return false;
            }
        }
        if (z && keyEvent.getRepeatCount() == 0) {
            this.okHeld = false;
            this.okDown = false;
            dropReorder();
        } else if (!z) {
            this.okHeld = false;
            this.okDown = false;
        }
        return true;
    }

    /* JADX WARN: Code duplicated, block: B:47:0x0079  */
    private void retarget(boolean z) {
        int i = -1;
        boolean zAim = aim(this.tileFocus, (this.sheetOpen || this.zone != 2) ? -1 : this.shelfIndex, z);
        boolean zAim2 = aim(this.statusFocus, (this.sheetOpen || this.zone != 0) ? -1 : this.statusIndex, z);
        int i2 = 3;
        boolean zAim3 = aim(this.drawerFocus, (this.sheetOpen || this.zone != 3) ? -1 : this.drawerIndex, z);
        float f = this.heroFocus.target;
        boolean z2 = this.sheetOpen;
        boolean z3 = f != ((float) ((z2 || this.zone != 1) ? 0 : 1));
        this.heroFocus.target = (z2 || this.zone != 1) ? 0.0f : 1.0f;
        if (z) {
            Spring spring = this.heroFocus;
            spring.snap(spring.target);
        }
        if (this.sheetOpen) {
            i2 = -1;
        } else {
            int i3 = this.zone;
            if (i3 != 7) {
                if (i3 == 4) {
                    i2 = this.topIndex;
                } else {
                    i2 = -1;
                }
            }
        }
        boolean zAim4 = aim(this.topFocus, i2, z);
        boolean zAim5 = z3 | aim(this.cardFocus, (this.sheetOpen || this.zone != 5) ? -1 : this.cardIndex, z) | zAim4;
        boolean zAim6 = zAim2 | zAim4 | aim(this.inputsRowFocus, (this.sheetOpen || this.zone != 7) ? -1 : this.inputsIndex, z);
        Spring[] springArr = this.bottomFocus;
        if (!this.sheetOpen && this.zone == 6) {
            i = this.bottomIndex;
        }
        this.tilesDirty = (z || zAim || aim(springArr, i, z)) | this.tilesDirty;
        this.statusDirty |= z || zAim6;
        this.heroDirty |= z || zAim5;
        this.drawerDirty |= z || zAim3;
        this.spoken.focusMoved();
    }

    private void retargetGrid(boolean z) {
        int i = 0;
        while (true) {
            Spring[] springArr = this.gridFocus;
            float f = 0.0f;
            if (i >= springArr.length) {
                break;
            }
            Spring spring = springArr[i];
            if (this.sheetOpen && i == this.gridIndex) {
                f = 1.0f;
            }
            spring.target = f;
            if (z) {
                Spring spring2 = this.gridFocus[i];
                spring2.snap(spring2.target);
            }
            i++;
        }
        int iMax = Math.max(1, (this.others.size() + 4) / 5);
        int iMin = Math.min(iMax, 2);
        int i2 = this.gridIndex / 5;
        float f2 = this.scroll.target;
        float f3 = i2;
        if (f3 < f2) {
            f2 = f3;
        } else if (f3 > (iMin + f2) - 1.0f) {
            f2 = (i2 - iMin) + 1;
        }
        this.scroll.target = Math.max(0.0f, Math.min(iMax - iMin, f2));
        if (z) {
            Spring spring3 = this.scroll;
            spring3.snap(spring3.target);
        }
        this.spoken.focusMoved();
    }

    private void roundImage(Canvas canvas, Bitmap bitmap, RectF rectF, float f) {
        if (!Ui.LEGACY) {
            this.clip.reset();
            this.clip.addRoundRect(rectF, f, f, Path.Direction.CW);
            canvas.save();
            canvas.clipPath(this.clip);
            canvas.drawBitmap(bitmap, (Rect) null, rectF, this.bitmapPaint);
            canvas.restore();
            return;
        }
        BitmapShader bitmapShader = this.imageShaders.get(bitmap);
        if (bitmapShader == null) {
            bitmapShader = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            this.imageShaders.put(bitmap, bitmapShader);
        }
        this.imageMatrix.setScale(rectF.width() / bitmap.getWidth(), rectF.height() / bitmap.getHeight());
        this.imageMatrix.postTranslate(rectF.left, rectF.top);
        bitmapShader.setLocalMatrix(this.imageMatrix);
        this.imageFill.setShader(bitmapShader);
        canvas.drawRoundRect(rectF, f, f, this.imageFill);
        this.imageFill.setShader(null);
    }

    private static boolean samePicks(List<Recs.Pick> list, List<Recs.Pick> list2) {
        if (list.size() != list2.size()) {
            return false;
        }
        for (int i = 0; i < list.size(); i++) {
            if (!Recs.key(list.get(i)).equals(Recs.key(list2.get(i)))) {
                return false;
            }
        }
        return true;
    }

    private void selectTab(int i) {
        if (i == this.tab) {
            return;
        }
        this.tab = i;
        updateCards();
        this.heroDirty = true;
    }

    private void setDrawerItems(List<HomeApps.Item> list) {
        int i = 0;
        while (i < list.size() && (list.get(i).kind == 2 || list.get(i).kind == 1)) {
            i++;
        }
        boolean z = list.size() == this.drawerItems.size();
        for (int i2 = 0; z && i2 < list.size(); i2++) {
            z = list.get(i2).key.equals(this.drawerItems.get(i2).key) && list.get(i2).connected == this.drawerItems.get(i2).connected;
        }
        this.drawerItems = list;
        this.drawerInputs = i;
        if (this.drawerFocus.length != list.size()) {
            this.drawerFocus = new Spring[list.size()];
            this.drawerRects = new RectF[list.size()];
            int i3 = 0;
            while (true) {
                Spring[] springArr = this.drawerFocus;
                if (i3 >= springArr.length) {
                    break;
                }
                springArr[i3] = new Spring(0.28f, 0.85f, 0.0f);
                this.drawerRects[i3] = new RectF();
                i3++;
            }
            this.drawerIndex = Math.min(this.drawerIndex, Math.max(0, list.size() - 1));
            retarget(true);
        }
        layoutDrawer();
        if (z) {
            return;
        }
        this.drawerDirty = true;
    }

    private void setOthers(List<HomeApps.Item> list) {
        Spring[] springArr;
        if (list == null) {
            return;
        }
        List<HomeApps.Item> list2 = this.others;
        if (list2 != null && list2.size() == list.size() && (springArr = this.gridFocus) != null && springArr.length == list.size()) {
            int i = 0;
            while (true) {
                if (i >= list.size()) {
                    this.others = list;
                    return;
                }
                HomeApps.Item item = list.get(i);
                HomeApps.Item item2 = this.others.get(i);
                if (item == null || item2 == null || !Objects.equals(item.key, item2.key) || !Objects.equals(item.label, item2.label)) {
                    break;
                } else {
                    i++;
                }
            }
        }
        this.others = list;
        this.gridFocus = new Spring[list.size()];
        int i2 = 0;
        while (true) {
            Spring[] springArr2 = this.gridFocus;
            if (i2 >= springArr2.length) {
                this.gridLabels = null;
                this.gridIndex = Math.min(this.gridIndex, Math.max(0, list.size() - 1));
                retargetGrid(true);
                this.gridDirty = true;
                return;
            }
            springArr2[i2] = new Spring(0.3f, 0.82f, 0.0f);
            i2++;
        }
    }

    private void setShelf(List<HomeApps.Item> list) {
        wake();
        cancelReorder(true);
        this.tileShaders = new LinearGradient[0];
        boolean zEquals = list.size() == this.shelf.size();
        for (int i = 0; zEquals && i < list.size(); i++) {
            zEquals = list.get(i).key.equals(this.shelf.get(i).key);
        }
        this.shelf = list;
        if (!zEquals || this.tileFocus.length != list.size()) {
            this.tileFocus = new Spring[list.size()];
            this.tileSlide = new Spring[list.size()];
            this.tileRects = new RectF[list.size()];
            int i2 = 0;
            while (true) {
                Spring[] springArr = this.tileFocus;
                if (i2 >= springArr.length) {
                    break;
                }
                springArr[i2] = new Spring(0.34f, 0.74f, 0.0f);
                this.tileSlide[i2] = new Spring(0.32f, 0.86f, 0.0f);
                this.tileRects[i2] = new RectF();
                i2++;
            }
            this.shelfIndex = Math.min(this.shelfIndex, Math.max(0, list.size() - 1));
            retarget(true);
            layoutShelf();
        }
        this.tilesDirty = true;
        this.platter.invalidate();
    }

    private void setStatusItems(List<HomeApps.Item> list) {
        int i = 0;
        boolean zEquals = list.size() == this.statusItems.size();
        for (int i2 = 0; zEquals && i2 < list.size(); i2++) {
            zEquals = list.get(i2).key.equals(this.statusItems.get(i2).key);
        }
        String str = this.statusIndex < this.statusItems.size() ? this.statusItems.get(this.statusIndex).key : null;
        this.statusItems = list;
        if (!zEquals || this.statusFocus.length != list.size()) {
            this.statusFocus = new Spring[list.size()];
            this.statusRects = new RectF[list.size()];
            int iMin = Math.min(this.statusIndex, Math.max(0, list.size() - 1));
            while (true) {
                Spring[] springArr = this.statusFocus;
                if (i >= springArr.length) {
                    break;
                }
                springArr[i] = new Spring(0.26f, 0.85f, 0.0f);
                this.statusRects[i] = new RectF();
                if (list.get(i).key.equals(str)) {
                    iMin = i;
                }
                i++;
            }
            this.statusIndex = iMin;
            if (this.zone == 0 && list.isEmpty()) {
                this.zone = 2;
            }
            aim(this.statusFocus, this.zone == 0 ? this.statusIndex : -1, true);
            this.statusDirty = true;
        }
        layoutStatus();
    }

    private void shiftReorder(int i) {
        int i2 = this.shelfIndex;
        int i3 = i + i2;
        if (i3 < 0 || i3 >= this.shelf.size() || this.shelf.get(i3).kind != 0) {
            return;
        }
        HomeApps.Item item = this.shelf.get(i2);
        List<HomeApps.Item> list = this.shelf;
        list.set(i2, list.get(i3));
        this.shelf.set(i3, item);
        Spring[] springArr = this.tileFocus;
        Spring spring = springArr[i2];
        springArr[i2] = springArr[i3];
        springArr[i3] = spring;
        Spring[] springArr2 = this.tileSlide;
        Spring spring2 = springArr2[i2];
        springArr2[i2] = springArr2[i3];
        springArr2[i3] = spring2;
        float f = this.tileRects[i2].left - this.tileRects[i3].left;
        this.tileSlide[i3].value += f;
        this.tileSlide[i2].value -= f;
        if (this.tileShaders.length == this.shelf.size()) {
            LinearGradient[] linearGradientArr = this.tileShaders;
            LinearGradient linearGradient = linearGradientArr[i2];
            linearGradientArr[i2] = linearGradientArr[i3];
            linearGradientArr[i3] = linearGradient;
        }
        this.liftIndex = i3;
        this.shelfIndex = i3;
        this.reorderAnim = true;
        wake();
        retarget(false);
        this.click.move();
    }

    private static void show(View view, float f, float f2) {
        view.setAlpha(f);
        view.setTranslationY(f2);
        view.setVisibility(f > 0.002f ? 0 : 4);
    }

    private void showBackdrop(Backdrop backdrop) {
        // A movie's image is never behind the glass on this design: the wallpaper is.
        if (this.wallBackdrop != null) backdrop = this.wallBackdrop;
        if (backdrop == this.bgTo) {
            return;
        }
        long jUptimeMillis = SystemClock.uptimeMillis();
        long j = this.bgFadeAt;
        if (j == 0 || fadeEase(j, jUptimeMillis) >= 0.5f) {
            this.bgFrom = this.bgTo;
        }
        this.bgTo = backdrop;
        this.bgFadeAt = jUptimeMillis;
        this.nightPair = false;
        if (backdrop == null || glassOf(backdrop) == null) {
            return;
        }
        Backdrop backdrop2 = this.bgFrom;
        if (backdrop2 != null && glassOf(backdrop2) != null) {
            this.scene.setGlassImages(glassOf(this.bgFrom), glassOf(backdrop));
        } else {
            this.scene.setFrost(frostOf(backdrop));
            this.scene.setGlassImage(glassOf(backdrop));
        }
    }

    private void showCleanCacheDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.activity, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        builder.setTitle(Ui.tr("Otimizar TV", "Optimize TV", "Optimizar TV"));
        builder.setMessage(Ui.tr("Deseja liberar a memória RAM e limpar os arquivos temporários de cache para melhorar o desempenho?", "Do you want to free RAM memory and clear temporary cache files to improve performance?", "¿Deseas liberar la memoria RAM y limpiar los archivos temporales de caché para mejorar el rendimiento?"));
        builder.setPositiveButton(Ui.tr("Otimizar", "Optimize", "Optimizar"), new DialogInterface.OnClickListener() { // from class: io.freemytv.HomeView.14
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                HomeView.this.m13lambda$showCleanCacheDialog$1$iofreemytvHomeView(dialogInterface, i);
            }
        });
        builder.setNegativeButton(Ui.tr("Cancelar", "Cancel", "Cancelar"), (DialogInterface.OnClickListener) null);
        builder.show();
    }

    private boolean showInfo() {
        Hero hero = this.hero;
        return (hero == null || hero.clock) ? false : true;
    }

    private static float smoothstep(float f, float f2, float f3) {
        float fClamp = Ui.clamp((f3 - f) / (f2 - f));
        return fClamp * fClamp * (3.0f - (fClamp * 2.0f));
    }

    private void startReorder() {
        this.handler.removeCallbacks(this.holdStart);
        this.holdArmed = false;
        if (this.reordering || !canReorder()) {
            return;
        }
        wake();
        this.okHeld = true;
        this.reorderAnim = true;
        this.reordering = true;
        this.reorderOrigin = new ArrayList(this.shelf);
        this.liftIndex = this.shelfIndex;
        this.reorderAt = SystemClock.uptimeMillis();
        this.moveLift.target = 1.0f;
        this.click.open();
        showToast(Ui.tr("← → para mover · OK para soltar · Voltar para cancelar", "← → to move · OK to drop · Back to cancel"));
        retarget(false);
    }

    private static List<HomeApps.Item> statusList(Context context) {
        ArrayList arrayList = new ArrayList();
        arrayList.addAll(HomeApps.shortcuts(context));
        arrayList.add(HomeApps.settings());
        return arrayList;
    }

    private static boolean step(Spring[] springArr, float f) {
        boolean zStep = false;
        for (Spring spring : springArr) {
            zStep |= spring.step(f);
        }
        return zStep;
    }

    private boolean stepReorder(float f, long j) {
        boolean zStep = this.moveLift.step(f) | step(this.tileSlide, f);
        if (this.reordering || this.moveLift.value > 0.001f) {
            this.wiggle = ((float) Math.sin((j - this.reorderAt) * 0.020943951023931952d)) * WIGGLE_DEG;
            zStep = true;
        } else {
            this.wiggle = 0.0f;
        }
        this.reorderAnim = zStep;
        return zStep;
    }

    private float sunItem(Canvas canvas, String str, String str2, float f, float f2) {
        float f3 = this.k * TILE_RADIUS;
        float fWidth = Symbols.width(getContext(), str, f3);
        Symbols.draw(getContext(), canvas, str, f + (fWidth / 2.0f), f2 - Ui.halfCap(this.cardDim), f3, tone(L_DIM, -1275068417));
        float f4 = f + fWidth;
        canvas.drawText(str2, (this.k * 10.0f) + f4, f2, this.cardDim);
        return f4 + (this.k * 10.0f) + this.cardDim.measureText(str2);
    }

    private static String[] tabs() {
        if (Ui.ru) {
            return TABS_RU;
        }
        if (Ui.es) {
            return TABS_ES;
        }
        if (Ui.de) {
            return TABS_DE;
        }
        return Ui.en ? TABS_EN : TABS;
    }

    private boolean talkBack() {
        AccessibilityManager accessibilityManager = (AccessibilityManager) getContext().getSystemService("accessibility");
        return (accessibilityManager == null || !accessibilityManager.isEnabled() || accessibilityManager.getEnabledAccessibilityServiceList(1).isEmpty()) ? false : true;
    }

    private static void text(Canvas canvas, String str, float f, float f2, Paint paint, int i, float f3) {
        if (str == null || str.isEmpty()) {
            return;
        }
        paint.setColor(Ui.alpha(i, f3));
        canvas.drawText(str, f, f2, paint);
    }

    private boolean tickBackgroundFade(long j) {
        Backdrop backdrop;
        int[] iArr;
        long j2 = this.bgFadeAt;
        int i = 0;
        if (j2 == 0) {
            return false;
        }
        float fFadeEase = fadeEase(j2, j);
        if (this.bgTo != null && (backdrop = this.bgFrom) != null && glassOf(backdrop) != null && glassOf(this.bgTo) != null) {
            if (this.drawerLayer.getVisibility() == 0 || this.toast != null) {
                int[] iArrFrostOf = frostOf(this.bgFrom);
                int[] iArrFrostOf2 = frostOf(this.bgTo);
                while (true) {
                    iArr = this.frostMix;
                    if (i >= iArr.length) {
                        break;
                    }
                    iArr[i] = mix(iArrFrostOf[i], iArrFrostOf2[i], fFadeEase);
                    i++;
                }
                this.scene.setFrost(iArr);
            }
            this.scene.setGlassMix(fFadeEase);
        }
        if (fFadeEase < 1.0f) {
            return true;
        }
        this.bgFadeAt = 0L;
        this.bgFrom = null;
        Backdrop backdrop2 = this.bgTo;
        if (backdrop2 == null) {
            neutralGlass();
            return true;
        }
        this.scene.setFrost(frostOf(backdrop2));
        if (glassOf(this.bgTo) == null) {
            return true;
        }
        this.scene.setGlassImage(glassOf(this.bgTo));
        return true;
    }

    private boolean tickHeroFade(long j) {
        long j2 = this.heroFadeAt;
        if (j2 == 0) {
            return false;
        }
        if (fadeEase(j2, j) < 1.0f) {
            return true;
        }
        this.heroFadeAt = 0L;
        this.heroFrom = null;
        return true;
    }

    private boolean tickNight(long j) {
        long j2 = this.nightAt;
        if (j2 == 0) {
            return false;
        }
        float fClamp = Ui.clamp((j - j2) / NIGHT_MS);
        float f = this.nightTarget ? 1.0f : 0.0f;
        float f2 = this.nightFrom;
        this.night = f2 + ((f - f2) * fClamp * fClamp * (3.0f - (2.0f * fClamp)));
        if (fClamp >= 1.0f) {
            this.night = f;
            this.nightAt = 0L;
        }
        nightChanged();
        return true;
    }

    private boolean tickToast(long j) {
        String strPoll;
        if (this.toast != null && j - this.toastAt > TOAST_MS) {
            this.toast = null;
            this.toastLayer.invalidate();
        }
        if (this.toast == null && this.toastPaint != null && (strPoll = this.toasts.poll()) != null) {
            this.toast = layout(strPoll);
            this.toastAt = j;
        }
        if (this.toast == null) {
            return false;
        }
        long j2 = j - this.toastAt;
        boolean z = j2 < 350 || j2 > 5550;
        if (z) {
            this.toastLayer.invalidate();
        }
        return z;
    }

    private float tone(float f, float f2) {
        return f + ((f2 - f) * dark());
    }

    private int tone(int i, int i2) {
        return blend(i, i2, dark());
    }

    /* JADX WARN: Code duplicated, block: B:73:0x012a  */
    private void tuneInput(int i) {
        String id = null;
        Intent intentLiveTv;
        TvInputManager tvInputManager = (TvInputManager) this.activity.getSystemService("tv_input");
        if (tvInputManager != null) {
            try {
                List<TvInputInfo> tvInputList = tvInputManager.getTvInputList();
                ArrayList arrayList = new ArrayList();
                TvInputInfo tvInputInfo = null;
                TvInputInfo tvInputInfo2 = null;
                TvInputInfo tvInputInfo3 = null;
                TvInputInfo tvInputInfo4 = null;
                for (TvInputInfo tvInputInfo5 : tvInputList) {
                    if (tvInputInfo5 != null) {
                        int type = tvInputInfo5.getType();
                        String lowerCase = tvInputInfo5.getId() != null ? tvInputInfo5.getId().toLowerCase(Locale.ROOT) : "";
                        CharSequence charSequenceLoadLabel = tvInputInfo5.loadLabel(this.activity);
                        String lowerCase2 = charSequenceLoadLabel != null ? charSequenceLoadLabel.toString().toLowerCase(Locale.ROOT) : "";
                        if (type == 1007) {
                            if (tvInputInfo5.getParentId() == null) {
                                arrayList.add(tvInputInfo5);
                            }
                        } else if (type == 0) {
                            if (lowerCase.contains("dtv") || lowerCase2.contains("dtv") || lowerCase2.contains("digital")) {
                                tvInputInfo = tvInputInfo5;
                            } else if (lowerCase.contains("atv") || lowerCase2.contains("atv") || lowerCase2.contains("anal")) {
                                tvInputInfo2 = tvInputInfo5;
                            } else if (tvInputInfo4 == null) {
                                tvInputInfo4 = tvInputInfo5;
                            }
                        } else if (type == 1001 || type == 1004) {
                            tvInputInfo3 = tvInputInfo5;
                        }
                    }
                }
                Collections.sort(arrayList, new Comparator() { // from class: io.freemytv.HomeView.6
                    @Override // java.util.Comparator
                    public final int compare(Object obj, Object obj2) {
                        return HomeView.lambda$tuneInput$12((TvInputInfo) obj, (TvInputInfo) obj2);
                    }
                });
                switch (i) {
                    case 0:
                        if (tvInputInfo != null) {
                            id = tvInputInfo.getId();
                        } else if (tvInputInfo4 != null) {
                            id = tvInputInfo4.getId();
                        } else {
                            id = null;
                        }
                        break;
                    case 1:
                        if (tvInputInfo2 != null) {
                            id = tvInputInfo2.getId();
                        } else if (tvInputInfo4 != null) {
                            id = tvInputInfo4.getId();
                        } else {
                            id = null;
                        }
                        break;
                    case 2:
                        if (tvInputInfo3 != null) {
                            id = tvInputInfo3.getId();
                        } else {
                            id = null;
                        }
                        break;
                    case 3:
                        if (arrayList.size() >= 1) {
                            id = ((TvInputInfo) arrayList.get(0)).getId();
                        } else {
                            id = null;
                        }
                        break;
                    case 4:
                        if (arrayList.size() >= 2) {
                            id = ((TvInputInfo) arrayList.get(1)).getId();
                        } else {
                            id = null;
                        }
                        break;
                    case 5:
                        if (arrayList.size() >= 3) {
                            id = ((TvInputInfo) arrayList.get(2)).getId();
                        } else {
                            id = null;
                        }
                        break;
                    case 6:
                        if (arrayList.size() >= 4) {
                            id = ((TvInputInfo) arrayList.get(3)).getId();
                        } else {
                            id = null;
                        }
                        break;
                    default:
                        id = null;
                        break;
                }
            } catch (Exception unused) {
            }
        } else {
            id = null;
        }
        if (id != null) {
            try {
                try {
                    Intent intent = new Intent("android.intent.action.VIEW", TvContract.buildChannelUriForPassthroughInput(id));
                    intent.addFlags(268435456);
                    this.activity.startActivity(intent);
                    return;
                } catch (Exception unused2) {
                }
            } catch (Exception unused3) {
                Intent intent2 = new Intent("android.intent.action.VIEW", TvContract.buildChannelsUriForInput(id));
                intent2.addFlags(268435456);
                this.activity.startActivity(intent2);
                return;
            }
        }
        if ((i == 0 || i == 1) && (intentLiveTv = HomeApps.liveTv(this.activity)) != null) {
            intentLiveTv.addFlags(268435456);
            try {
                this.activity.startActivity(intentLiveTv);
                return;
            } catch (Exception unused4) {
            }
        }
        showToast(new String[]{"DTV", "ATV", Ui.tr("Compósito", "Composite", "Compuesto"), "HDMI 1", "HDMI 2", "HDMI 3", "HDMI 4"}[i] + " " + Ui.tr("não conectado", "not connected", "no conectado"));
    }

    private void updateCards() {
        List<Recs.Pick> listNow = this.recs.now(TAB_KIND[this.tab]);
        if (!samePicks(listNow, this.cards)) {
            this.cards = listNow;
            this.cardIndex = Math.min(this.cardIndex, Math.max(0, listNow.size() - 1));
            if (this.zone == 5 && listNow.isEmpty()) {
                this.zone = 2;
                retarget(false);
            }
        }
        Iterator<Recs.Pick> it = this.recs.wanted().iterator();
        while (it.hasNext()) {
            this.recs.backdrop(it.next());
        }
        Backdrop backdrop = this.cards.isEmpty() ? null : this.recs.backdrop(this.cards.get(0));
        if (this.cards.isEmpty() || backdrop != null) {
            showBackdrop(backdrop);
        }
        this.heroDirty = true;
        this.spoken.focusMoved();
    }

    private boolean updateClock() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        long j = jCurrentTimeMillis / 60000;
        if (j == this.clockMinute || this.clockPaint == null) {
            return false;
        }
        this.clockMinute = j;
        this.clockText = Ui.clock(jCurrentTimeMillis);
        this.dateText = Ui.date(jCurrentTimeMillis);
        return true;
    }

    private void updateMotion() {
        float f = this.drawer.value;
        float fClamp = Ui.clamp(f);
        float fClamp2 = Ui.clamp(this.sheet.value);
        float f2 = 1.0f - fClamp2;
        float fSmoothstep = (1.0f - smoothstep(0.0f, 0.32f, fClamp)) * f2;
        float f3 = this.k * SHIFT;
        float f4 = (-f) * f3;
        show(this.heroLayer, fSmoothstep, f4);
        show(this.status, fSmoothstep, f4);
        show(this.platter, f2, f4);
        show(this.tiles, f2, f4);
        float fSmoothstep2 = f2 * smoothstep(0.1f, 0.6f, fClamp);
        this.drawerLayer.setTranslationY((1.0f - f) * f3);
        this.drawerLayer.setAlpha(fSmoothstep2);
        int i = 0;
        this.drawerLayer.setVisibility(fSmoothstep2 > 0.002f ? 0 : 4);
        Layer layer = this.sheetLayer;
        if (fClamp2 <= 0.001f && !this.sheetOpen) {
            i = 4;
        }
        layer.setVisibility(i);
        this.sheetLayer.setAlpha(fClamp2);
        float f5 = 1.04f - (fClamp2 * 0.04f);
        this.sheetLayer.setScaleX(f5);
        this.sheetLayer.setScaleY(f5);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePalette() {
        HomeData.Weather weather = this.data.weather;
        Shaders.sky(this.scene.palette, System.currentTimeMillis(), weather.sunrise, weather.sunset);
        this.scene.applyPalette();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updatePicks() {
        if (this.labelPaint == null) {
            return;
        }
        updateCards();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateSystemStats() {
        this.cleanTitle = Ui.tr("Otimizar TV", "Optimize TV", "Optimizar TV");
        this.cleanSub = Ui.tr("Libera memória e cache", "Free memory and cache", "Libera memoria y caché");
        try {
            this.storageTitle = Ui.tr("Armazenamento", "Storage", "Almacenamiento");
            StatFs statFs = new StatFs(Environment.getDataDirectory().getPath());
            long blockSizeLong = statFs.getBlockSizeLong();
            long blockCountLong = statFs.getBlockCountLong() * blockSizeLong;
            float availableBlocksLong = blockCountLong - (statFs.getAvailableBlocksLong() * blockSizeLong);
            this.storageRatio = Math.max(0.0f, Math.min(1.0f, availableBlocksLong / Math.max(1L, blockCountLong)));
            this.storageText = String.format(Locale.US, "%.1f GB / %.0f GB", Float.valueOf(availableBlocksLong / 1.07374182E9f), Float.valueOf(blockCountLong / 1.07374182E9f));
        } catch (Exception unused) {
            this.storageRatio = 0.4f;
            this.storageText = Ui.tr("Disponível", "Available", "Disponible");
        }
        try {
            this.ramTitle = Ui.tr("Memória RAM", "RAM Memory", "Memoria RAM");
            ActivityManager activityManager = (ActivityManager) this.activity.getSystemService("activity");
            if (activityManager != null) {
                ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
                activityManager.getMemoryInfo(memoryInfo);
                long j = memoryInfo.totalMem;
                float f = j - memoryInfo.availMem;
                this.ramRatio = Math.max(0.0f, Math.min(1.0f, f / Math.max(1L, j)));
                this.ramText = String.format(Locale.US, "%.1f GB / %.1f GB", Float.valueOf(f / 1.07374182E9f), Float.valueOf(j / 1.07374182E9f));
            }
        } catch (Exception unused2) {
            this.ramRatio = 0.5f;
            this.ramText = Ui.tr("Disponível", "Available", "Disponible");
        }
    }

    private ColorFilter veil(float f, int i) {
        if (f <= 0.002f) {
            return null;
        }
        float fRound = Math.round(f * 255.0f) / 255.0f;
        if (fRound == this.veilAmount && i == this.veilColor) {
            return this.veilFilter;
        }
        this.veilAmount = fRound;
        this.veilColor = i;
        float f2 = 1.0f - fRound;
        ColorMatrixColorFilter colorMatrixColorFilter = new ColorMatrixColorFilter(new float[]{f2, 0.0f, 0.0f, 0.0f, ((i >> 16) & 255) * fRound, 0.0f, f2, 0.0f, 0.0f, ((i >> WIDGETS) & 255) * fRound, 0.0f, 0.0f, f2, 0.0f, (i & 255) * fRound, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f});
        this.veilFilter = colorMatrixColorFilter;
        return colorMatrixColorFilter;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void wake() {
        if (this.running && this.idle) {
            this.idle = false;
            this.lastNanos = 0L;
            Choreographer.getInstance().removeFrameCallback(this);
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    private String weatherText() {
        StringBuilder sb = new StringBuilder(Prefs.city().isEmpty() ? Ui.tr("Clima", "Weather") : Prefs.city());
        HomeData.Weather weather = this.data.weather;
        if (Double.isNaN(weather.temp)) {
            sb.append(". ");
            sb.append(Ui.tr("Sem dados do clima agora.", "No weather data right now."));
            return sb.toString();
        }
        sb.append(". ");
        sb.append(HomeData.degrees(weather.temp));
        sb.append(", ");
        sb.append(HomeData.condition(weather.code, weather.isDay));
        sb.append(Ui.tr(". Máxima ", ". High "));
        sb.append(HomeData.degrees(weather.max));
        sb.append(Ui.tr(", mínima ", ", low "));
        sb.append(HomeData.degrees(weather.min));
        sb.append('.');
        int iMin = Math.min(6, weather.hours.size());
        if (iMin > 0) {
            sb.append(Ui.tr(" Próximas horas: ", " Next hours: "));
        }
        int i = 0;
        while (i < iMin) {
            sb.append(HomeData.hour(weather.hours.get(i).longValue()));
            sb.append(' ');
            sb.append(HomeData.degrees(weather.hourTemp.get(i).doubleValue()));
            sb.append(i < iMin + (-1) ? ", " : ".");
            i++;
        }
        if (weather.sunrise != 0) {
            sb.append(Ui.tr(" Nascer do sol ", " Sunrise "));
            sb.append(Ui.time(weather.sunrise));
            sb.append('.');
        }
        if (weather.sunset != 0) {
            sb.append(Ui.tr(" Pôr do sol ", " Sunset "));
            sb.append(Ui.time(weather.sunset));
            sb.append('.');
        }
        return sb.toString();
    }

    private List<Integer> widgets() {
        ArrayList arrayList = new ArrayList();
        if (this.drawerOpen && Prefs.quotes() && HomeData.active().length > 0) {
            arrayList.add(1);
        }
        return arrayList;
    }

    void destroy() {
        pause();
        this.click.release();
        int i = 0;
        while (true) {
            Bitmap[] bitmapArr = this.bottomIcons;
            if (i >= bitmapArr.length) {
                return;
            }
            Bitmap bitmap = bitmapArr[i];
            if (bitmap != null && !bitmap.isRecycled()) {
                this.bottomIcons[i].recycle();
                this.bottomIcons[i] = null;
            }
            i++;
        }
    }

    @Override // android.view.Choreographer.FrameCallback
    public void doFrame(long j) {
        if (this.running) {
            long j2 = this.lastNanos;
            float fMin = j2 == 0 ? 0.016666668f : Math.min(0.05f, (j - j2) / 1.0E9f);
            this.lastNanos = j;
            long jUptimeMillis = SystemClock.uptimeMillis();
            boolean zStep = step(this.tileFocus, fMin) | step(this.bottomFocus, fMin);
            if (this.reorderAnim) {
                zStep |= stepReorder(fMin, jUptimeMillis);
            }
            boolean zStep2 = step(this.statusFocus, fMin);
            boolean zStep3 = this.heroFocus.step(fMin);
            boolean zStep4 = step(this.topFocus, fMin) | step(this.inputsRowFocus, fMin);
            boolean zStep5 = step(this.cardFocus, fMin);
            if (zStep4) {
                this.status.invalidate();
            }
            boolean z = zStep3 | zStep4 | zStep5;
            boolean zStep6 = step(this.drawerFocus, fMin);
            boolean zStep7 = step(this.gridFocus, fMin) | this.scroll.step(fMin);
            boolean zStep8 = this.drawer.step(fMin);
            boolean zStep9 = this.sheet.step(fMin);
            boolean zTickToast = tickToast(jUptimeMillis);
            boolean zTickHeroFade = tickHeroFade(jUptimeMillis);
            boolean zTickBackgroundFade = tickBackgroundFade(jUptimeMillis);
            boolean zTickNight = tickNight(jUptimeMillis);
            if (zStep8 || zStep9 || this.motionDirty) {
                updateMotion();
            }
            if (zStep || this.tilesDirty) {
                this.tiles.invalidate();
            }
            if (zStep2 || this.statusDirty || zTickBackgroundFade) {
                this.status.invalidate();
            }
            if (z || this.heroDirty || zTickHeroFade) {
                this.heroLayer.invalidate();
            }
            if (zStep6 || this.drawerDirty || zTickBackgroundFade) {
                this.drawerLayer.invalidate();
            }
            if (zStep7 || this.gridDirty) {
                this.sheetLayer.invalidate();
            }
            if (zStep8 || zTickBackgroundFade) {
                this.sky.invalidate();
            }
            if (zTickBackgroundFade || (this.drawerWasMoving && !zStep8)) {
                this.platter.invalidate();
            }
            this.drawerWasMoving = zStep8;
            this.motionDirty = false;
            this.gridDirty = false;
            this.drawerDirty = false;
            this.heroDirty = false;
            this.statusDirty = false;
            this.tilesDirty = false;
            if (updateClock()) {
                layoutStatus();
                this.status.invalidate();
                Hero hero = this.hero;
                if (hero != null && hero.clock) {
                    refreshHero(false);
                }
                this.heroLayer.invalidate();
            }
            boolean z2 = zStep || zStep2 || z || zStep6 || zStep7 || zStep8 || zStep9 || zTickToast || zTickHeroFade || zTickBackgroundFade || zTickNight || this.sheetOpen || this.sheet.value > 0.001f || this.drawerOpen || this.drawer.value > 0.001f || this.toast != null || !this.toasts.isEmpty();
            this.idle = !z2;
            if (z2) {
                Choreographer.getInstance().postFrameCallback(this);
            } else {
                Choreographer.getInstance().postFrameCallbackDelayed(this, 1000L);
            }
        }
    }

    @Override // android.view.View
    public AccessibilityNodeProvider getAccessibilityNodeProvider() {
        return this.spoken;
    }

    /* JADX INFO: renamed from: lambda$checkNotices$6$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m3lambda$checkNotices$6$iofreemytvHomeView(List list) {
        Iterator it = list.iterator();
        while (it.hasNext()) {
            showToast((String) it.next());
        }
    }

    /* JADX INFO: renamed from: lambda$checkNotices$7$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m4lambda$checkNotices$7$iofreemytvHomeView(Context context) {
        JSONArray jSONArrayOptJSONArray = HomeMode.state(context).optJSONArray("notices");
        if (jSONArrayOptJSONArray == null) {
            return;
        }
        long j = this.ui.getLong("seenNotice", 0L);
        long jCurrentTimeMillis = System.currentTimeMillis() - 86400000;
        final ArrayList arrayList = new ArrayList();
        long jMax = j;
        for (int length = jSONArrayOptJSONArray.length() - 1; length >= 0; length--) {
            JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(length);
            if (jSONObjectOptJSONObject != null) {
                long jOptLong = jSONObjectOptJSONObject.optLong("at");
                if (jOptLong > j && jOptLong >= jCurrentTimeMillis) {
                    arrayList.add(jSONObjectOptJSONObject.optString("text"));
                    jMax = Math.max(jMax, jOptLong);
                }
            }
        }
        if (jMax > j) {
            this.ui.edit().putLong("seenNotice", jMax).apply();
        }
        if (arrayList.isEmpty()) {
            return;
        }
        this.handler.post(new Runnable() { // from class: io.freemytv.HomeView.5
            @Override // java.lang.Runnable
            public final void run() {
                HomeView.this.m3lambda$checkNotices$6$iofreemytvHomeView(arrayList);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$dropReorder$11$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m7lambda$dropReorder$11$iofreemytvHomeView(Context context, List list) {
        List<String> listShelfPackages = HomeApps.shelfPackages(context);
        ArrayList<String> order = new ArrayList<>(listShelfPackages);
        int i = 0;
        for (int i2 = 0; i2 < order.size() && i < list.size(); i2++) {
            if (list.contains(order.get(i2))) {
                order.set(i2, (String) list.get(i));
                i++;
            }
        }
        if (i < list.size()) {
            order = new ArrayList<>((List<String>) list);
            for (String str : listShelfPackages) {
                if (!list.contains(str)) {
                    order.add(str);
                }
            }
        }
        final ArrayList<String> arrayList = order;
        this.handler.post(new Runnable() { // from class: io.freemytv.HomeView.8
            @Override // java.lang.Runnable
            public final void run() {
                Prefs.setShelf(arrayList);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$new$0$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m8lambda$new$0$iofreemytvHomeView() {
        if (this.okDown && this.holdArmed) {
            startReorder();
        }
    }

    /* JADX INFO: renamed from: lambda$performCacheClean$2$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m9lambda$performCacheClean$2$iofreemytvHomeView(ProgressDialog progressDialog, long ram, long cache) {
        if (this.activity.isFinishing() || this.activity.isDestroyed()) {
            return;
        }
        try {
            progressDialog.dismiss();
        } catch (Exception unused) {
        }
        updateSystemStats();
        this.tilesDirty = true;
        this.statusDirty = true;
        invalidate();
        showToast(freedText(ram, cache));
    }

    /* JADX INFO: renamed from: lambda$performCacheClean$3$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m10lambda$performCacheClean$3$iofreemytvHomeView(final ProgressDialog progressDialog) {
        // Only this app's caches (pictures and logos come back from the network). Not the code cache: wiping it
        // only makes the home screen slower until Android compiles it again.
        File[] dirs = {this.activity.getCacheDir(), this.activity.getExternalCacheDir()};
        long before = 0, after = 0;
        for (File d : dirs) before += getDirSize(d);
        for (File d : dirs) cleanDir(d);
        for (File d : dirs) after += getDirSize(d);
        final long cache = Math.max(0, before - after);
        Recs.get(this.activity).trim(true);
        final long ram = freeMemory(this.activity, askDebugging());
        this.handler.post(() -> m9lambda$performCacheClean$2$iofreemytvHomeView(progressDialog, ram, cache));
    }

    /* JADX INFO: renamed from: lambda$reload$8$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m11lambda$reload$8$iofreemytvHomeView(List list, List list2, List list3, List list4) {
        if (isAttachedToWindow()) {
            setShelf(list);
            setStatusItems(list2);
            setDrawerItems(list3);
            if (this.sheetOpen) {
                return;
            }
            setOthers(list4);
        }
    }

    /* JADX INFO: renamed from: lambda$reload$9$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m12lambda$reload$9$iofreemytvHomeView(Context context) {
        final List<HomeApps.Item> listShelf = HomeApps.shelf(context, true);
        final List<HomeApps.Item> listStatusList = statusList(context);
        final List<HomeApps.Item> listDrawerList = drawerList(context);
        final List<HomeApps.Item> listOthers = HomeApps.others(context);
        this.handler.post(new Runnable() { // from class: io.freemytv.HomeView.0
            @Override // java.lang.Runnable
            public final void run() {
                HomeView.this.m11lambda$reload$8$iofreemytvHomeView(listShelf, listStatusList, listDrawerList, listOthers);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$showCleanCacheDialog$1$io-freemytv-HomeView, reason: not valid java name */
    /* synthetic */ void m13lambda$showCleanCacheDialog$1$iofreemytvHomeView(DialogInterface dialogInterface, int i) {
        performCacheClean();
    }

    @Override // io.freemytv.HomeData.Listener
    public void onData() {
        wake();
        updatePalette();
        checkNight(true);
        layoutStatus();
        this.drawerDirty = true;
        this.statusDirty = true;
        this.heroDirty = true;
        this.platter.invalidate();
    }

    boolean onKey(KeyEvent keyEvent) {
        wake();
        boolean z = keyEvent.getAction() == 0;
        if (this.reordering) {
            return reorderKey(keyEvent, z);
        }
        int keyCode = keyEvent.getKeyCode();
        if (z && keyCode != 23 && keyCode != 66 && keyCode != 160) {
            this.holdArmed = false;
            this.handler.removeCallbacks(this.holdStart);
        }
        if (keyCode == 4) {
            if (!z) {
                if (this.backDown && !keyEvent.isCanceled()) {
                    back();
                }
                this.backDown = false;
            } else if (keyEvent.getRepeatCount() == 0) {
                this.backDown = true;
            }
            return true;
        }
        if (keyCode != 66 && keyCode != 160) {
            switch (keyCode) {
                case 19:
                    if (z) {
                        move(0, -1);
                    }
                    return true;
                case 20:
                    if (z) {
                        move(0, 1);
                    }
                    return true;
                case 21:
                    if (z) {
                        move(-1, 0);
                    }
                    return true;
                case 22:
                    if (z) {
                        move(1, 0);
                    }
                    return true;
                case 23:
                    break;
                default:
                    return false;
            }
        }
        if (!z) {
            this.holdArmed = false;
            this.handler.removeCallbacks(this.holdStart);
            if (this.okDown && !this.okHeld && !keyEvent.isCanceled() && this.spoken.keyClick()) {
                activate();
            }
            this.okHeld = false;
            this.okDown = false;
        } else if (keyEvent.getRepeatCount() == 0) {
            this.okDown = true;
            this.okHeld = false;
            this.handler.removeCallbacks(this.holdStart);
            boolean zCanReorder = canReorder();
            this.holdArmed = zCanReorder;
            if (zCanReorder) {
                this.handler.postDelayed(this.holdStart, HOLD_MS);
            }
        } else if (this.okDown && this.holdArmed && keyEvent.isLongPress()) {
            startReorder();
        }
        return true;
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int i5 = i3 - i;
        int i6 = i4 - i2;
        this.sky.layout(0, 0, i5, i6);
        place(this.heroLayer, 0, 0);
        place(this.status, 0, 0);
        place(this.platter, 0, 0);
        place(this.tiles, 0, 0);
        place(this.drawerLayer, 0, 0);
        this.sheetLayer.layout(0, 0, i5, i6);
        this.sheetLayer.setPivotX(i5 / 2.0f);
        this.sheetLayer.setPivotY(i6 / 2.0f);
        place(this.toastLayer, 0, 0);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int size = View.MeasureSpec.getSize(i);
        int size2 = View.MeasureSpec.getSize(i2);
        measure(this.sky, size, size2);
        measure(this.heroLayer, size, size2);
        measure(this.status, size, size2);
        measure(this.platter, size, size2);
        measure(this.tiles, size, size2);
        measure(this.drawerLayer, size, size2);
        measure(this.sheetLayer, size, size2);
        measure(this.toastLayer, size, size2);
        setMeasuredDimension(size, size2);
    }

    @Override // io.freemytv.Recs.Listener
    public void onRecs() {
        wake();
        updatePicks();
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        this.w = i;
        this.h = i2;
        this.k = i / 1920.0f;
        this.screen.set(0.0f, 0.0f, i, i2);
        this.scene.setSize(this.w, this.h);
        makePaints();
        this.gridLabels = null;
        this.clockMinute = -1L;
        updateClock();
        layoutShelf();
        layoutStatus();
        layoutDrawer();
        layoutLight();
        this.hero = null;
        this.heroFrom = null;
        updatePicks();
        this.motionDirty = true;
        wake();
    }

    void pause() {
        if (this.running) {
            this.running = false;
            cancelReorder(true);
            this.handler.removeCallbacks(this.holdStart);
            this.holdArmed = false;
            this.okHeld = false;
            Choreographer.getInstance().removeFrameCallback(this);
            this.handler.removeCallbacks(this.tick);
            this.handler.removeCallbacks(this.reloadSoon);
            this.data.removeListener(this);
            this.recs.removeListener(this);
            TvInputManager tvInputManager = this.tvInputs;
            if (tvInputManager != null) {
                tvInputManager.unregisterCallback(this.inputCallback);
            }
            Wallpaper.release();
            this.wallpaperIndex = -1;   // loads again (with its glass) when the screen comes back
        }
    }

    void reset(boolean z) {
        wake();
        cancelReorder(!z);
        this.zone = 2;
        this.shelfIndex = 0;
        this.bottomIndex = 0;
        this.inputsIndex = 0;
        this.inputsMenuOpen = false;
        this.sheetOpen = false;
        this.drawerOpen = false;
        Spring spring = this.sheet;
        if (z) {
            spring.target = 0.0f;
            this.drawer.target = 0.0f;
        } else {
            spring.snap(0.0f);
            this.drawer.snap(0.0f);
        }
        if (this.pickIndex != 0 && !this.picks.isEmpty()) {
            this.pickIndex = 0;
            updatePicks();
        }
        if (this.tab != 0) {
            selectTab(0);
        }
        retarget(!z);
        this.motionDirty = true;
    }

    void resume() {
        if (this.running) {
            return;
        }
        this.running = true;
        checkNight(false);
        this.resumedAt = SystemClock.uptimeMillis();
        this.lastNanos = 0L;
        this.lastStep = 0L;
        this.data.addListener(this);
        this.recs.addListener(this);
        this.data.refreshIfStale();
        this.recs.refreshIfStale();
        TvInputManager tvInputManager = this.tvInputs;
        if (tvInputManager != null) {
            tvInputManager.registerCallback(this.inputCallback, this.handler);
        }
        this.handler.postDelayed(this.tick, 15000L);
        checkNotices();
        reload();
        updatePalette();
        updatePicks();
        updateSystemStats();
        if (this.sheetOpen) {
            closeSheet();
        }
        Spring spring = this.sheet;
        spring.snap(spring.target);
        this.motionDirty = true;
        invalidateAll();
        this.idle = false;
        Choreographer.getInstance().postFrameCallback(this);
        this.spoken.readAgain();
    }

    void showToast(String str) {
        this.toasts.add(str);
        announceForAccessibility(str);
        wake();
    }
}
