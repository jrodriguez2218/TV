package io.freemytv;

import android.content.Context;
import android.os.Build;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Original / Free My TV. The selected launcher and screensaver are managed through explicit user choices.
 * Package state is never changed by this app.
 *
 * It all goes through the TV's own ADB (Adb, 127.0.0.1:5555), which you allow once on the TV. Jobs run in the main process.
 */
final class HomeMode {
    private HomeMode() {}

    static final String PKG = "io.freemytv";
    static final String HOME_ACTIVITY = PKG + "/" + PKG + ".HomeActivity";
    static final String SETTINGS_ACTIVITY = PKG + "/" + PKG + ".SettingsActivity";
    /** Our screensaver: on Android 11 the copy that runs in the main process (ScreensaverAlone, #10). */
    static final String DREAM = PKG + "/" + PKG + (Build.VERSION.SDK_INT == 30 ? ".ScreensaverAlone" : ".Screensaver");
    static final String FREE = "free", ORIGINAL = "original";

    /** Classic Android TV's home screen; its recommendations service crashes on the screensaver while it's off (#11). */
    static final String TV_LAUNCHER = "com.google.android.tvlauncher";
    static final String TV_RECOMMENDATIONS = "com.google.android.tvrecommendations";
    /** Google TV's home screen: the fallback when the TV's own one wasn't recorded. */
    static final String GOOGLE_HOME = "com.google.android.apps.tv.launcherx/.home.HomeActivity";
    /**
     * Google TV has a RecoveryActivity that would take over the home screen without its launcher. Older Android TV
     * (Android 9) has the same setup app without a home screen: there it is left alone.
     */
    static final String GOOGLE_SETUP = "com.google.android.tungsten.setupwraith";

    /** Legacy package list retained for compatibility. Package states are not changed by this app. */
    static final String[] DEBLOAT = {};

    /** Legacy assistant list retained for compatibility; the Android app does not disable these packages. */
    static final String[] ASSISTANT = {"com.google.android.katniss", "com.android.hotwordenrollment.okgoogle"};

/** Legacy protected-package list retained unchanged; package state is not modified by this app. */
private static final Set<String> PROTECTED = new HashSet<>(Arrays.asList(
    "com.tcl.ttvs", "com.tvos", "com.tcl.systemserver", "com.tcl.systemui.plugin", "com.tcl.tv", "com.tcl.tvinput",
    "com.tcl.hearaid", "com.dolby.android.audio.service", "com.tcl.globalkeyoverlay", "com.tcl.autopair",
    "com.tcl.UpdatePeripheral", "com.tcl.dashboard", "com.tcl.suspension", "com.tcl.providers.config",
    "com.tcl.gamebar", "com.tcl.airplay2", "com.mirakulo.astrotv.service", "com.tcl.initsetup",
    "com.tcl.useragreement", "com.tcl.factory.view", "com.tcl.guard", "com.tcl.t_solo",
    "com.google.android.gms", "com.google.android.gsf", "com.android.vending", "com.google.android.apps.mediashell",
    "com.google.android.tv.remote.service", "com.google.android.inputmethod.latin", "com.google.android.webview",
    "com.google.android.tvlauncher", "com.google.android.tvrecommendations",
    "com.google.android.backdrop",
    "com.android.tv.settings", "com.android.systemui", "android", PKG,
    // Philips (TP Vision) and MediaTek: system, Ambilight, live TV and inputs, setup, factory menu (#11)
    "org.droidtv", "org.droidtv.ambisvc", "org.droidtv.ui.strings", "org.droidtv.tv.packageinfo", "org.droidtv.icp",
    "org.droidtv.gel", "org.droidtv.eum", "com.mediatek.tv.service", "com.mediatek.tvinput", "com.mediatek.network",
    "com.mediatek.wwtv.tvcenter", "com.mediatek.wwtv.setupwizard", "com.mediatek.tv.factory",
    "mediatek.factorymenu.ui", "com.tpv.xmic.ots.cms.client",
    // Multilaser (Expressluck / CVTE): remote pairing and keys, live TV, media player, factory menus
    "com.express.bt.autopair", "com.mediatek.autopair", "com.mediatek.hotkey.dispatcher",
    "com.mediatek.android.tv.globalkeyoverlay", "com.cltv.fast", "com.mediatek.wwtv.mediaplayer",
    "com.mediatek.androidbox", "com.expressluck.facmenu", "com.express.at.factory.factorymanager",
    "com.at.factory.androidtvaidlservice", "com.cvte.tv.at", "com.cvte.tv.fac.aging", "com.express.fac.test",
    // Philco (Homwee/Changhong, MediaTek): picture tests, overlays, updates, factory menu (pairing is above)
    "com.mediatek.tv.factorykey", "com.mediatek.testpq", "com.mediatek.overlay.tvcenter",
    "com.mediatek.overlay.tvsettings", "com.homwee.overlay.tvservice", "com.homwee.synckey", "com.homwee.upgrade",
    "com.homwee.dmt.upgrade", "com.homwee.factory", "com.homwee.chinstallapk", "com.homwee.chtvmanager",
    "com.mstar.android.tv.disclaimercustomization",
    // Xiaomi (MediaTek): system service, remote pairing, live TV, quick settings, child lock, updates, casting
    "mitv.service", "com.mi.bluetooth", "com.mitv.livetv.ci_mediatek", "com.xiaomi.tvqs.overseas",
    "com.mitv.tvlock", "com.xiaomi.mitv.updateservice", "com.xiaomi.android.tvsetup.partnercustomizer",
    "com.mitv.overseaservice", "com.xiaomi.mitv.tvmanager", "com.xiaomi.wfdsinkhelperservice",
    "com.mitv.milinkservice", "com.xiaomi.mitv.smartshare", "android.autoinstalls.config.xiaomi.amelie",

    "app.aksports.live",
    "com.disney.disneyplus",
    "com.google.android.youtube.tv",
    "com.amazon.amazonvideo.livingroom",
    "com.netflix.ninja",
    "com.univision.prendetv"));
       
    /** One switch at a time (jobs can overlap: a boot check and a button press). */
    private static final Object RUN = new Object();
    private static final Object FILE_LOCK = new Object();

    // MARK: - Requests (from any process)

    /** Asks the main process to switch (the settings screen calls this). */
    static void request(Context c, String mode) {
        JSONObject s = state(c);
        try { s.put("requestedMode", mode); } catch (JSONException ignored) {}
        save(c, s);
        ModeJob.schedule(c, ModeJob.APPLY, mode, 0);
    }

    /** After the TV boots: wait for the system to settle and check the selected HOME state. */
    static void bootCheck(Context c) {
        ModeJob.schedule(c, ModeJob.VERIFY, null, 45_000);
    }

    /** After an update of this app: check the selected HOME state without changing it. */
    static void verify(Context c) {
        ModeJob.schedule(c, ModeJob.VERIFY, null, 0);
    }

    /**
     * The remote's app buttons (RemoteKeys) need an accessibility service that only filters those keys. It is on only
     * on TCL and Vestel TVs in Free My TV mode, and goes off with Original. Android turns it off when this app is updated, so the
     * boot check and an update turn it back on.
     */
    static void ensureRemoteService(Context c, long delayMs) {
        if (RemoteKeys.supported()) ModeJob.schedule(c, ModeJob.REMOTE, null, delayMs);
    }

    static void ensureRemoteServiceNow(Context app) {
        if (!RemoteKeys.supported() || !FREE.equals(state(app).optString("mode"))) return;
        try (Adb adb = Adb.connect(app, 10_000, null)) {
            remoteService(app, adb, true);
        } catch (IOException e) {
            AppLog.w("remote buttons service: " + e.getMessage());
        }
    }

    private static final String REMOTE_SERVICE = PKG + "/" + PKG + ".RemoteKeyService";
    private static final Pattern SERVICE = Pattern.compile("[\\w.]+/[\\w.$]+");

    /** Adds ours to the enabled accessibility services (keeping the others, like TalkBack), or takes it out. */
    private static void remoteService(Context c, Adb adb, boolean on) throws IOException {
        String current = adb.shell("settings get secure enabled_accessibility_services").trim();
        if (current.equals("null")) current = "";
        List<String> others = new ArrayList<>();
        for (String one : current.split(":")) {
            if (one.isEmpty() || one.equals(REMOTE_SERVICE)) continue;
            // Only plain component names go back into the shell command; anything else is left alone.
            if (!SERVICE.matcher(one).matches()) {
                AppLog.w("accessibility services left as they are: unexpected entry");
                return;
            }
            others.add(one);
        }
        if (on == current.contains(REMOTE_SERVICE)) return;
        List<String> list = new ArrayList<>(others);
        if (on) {
            JSONObject s = state(c);
            try { s.put("accessibilityWasOff", !"1".equals(adb.shell("settings get secure accessibility_enabled").trim())); }
            catch (JSONException ignored) {}
            save(c, s);
            list.add(REMOTE_SERVICE);
        }
        adb.shell(list.isEmpty() ? "settings delete secure enabled_accessibility_services"
                : "settings put secure enabled_accessibility_services '" + String.join(":", list) + "'");
        if (on) adb.shell("settings put secure accessibility_enabled 1");
        else if (list.isEmpty() && state(c).optBoolean("accessibilityWasOff")) adb.shell("settings put secure accessibility_enabled 0");
        AppLog.w("remote buttons service " + (on ? "on" : "off"));
    }

    // MARK: - Switches (main process, from ModeJob)

    static void applyNow(Context c, String mode) {
        synchronized (RUN) {
            if (FREE.equals(mode)) applyFree(c); else applyOriginal(c);
        }
    }

    private static void applyFree(Context c) {
        JSONObject s = state(c);
        try (Adb adb = connect(c, s)) {
            String home = originalHome(s);
            if (home.isEmpty() || home.startsWith(PKG + "/")) {
                String found = currentHome(adb);
                home = found == null ? "" : realHome(found);
            }
            String dream = originalDream(s);
            if (dream.isEmpty()) dream = defaultDream(adb);
            JSONObject latest = state(c);
            latest.put("originalHome", home).put("originalDream", dream);
            String saver = adb.shell("settings get secure screensaver_components").trim();
            if (!saver.contains(PKG + "/")) latest.put("originalScreensaver", safeComponents(saver));
            String holder = homeHolder(adb), resolved = resolvedHome(adb);
            recordHomeObservation(latest, holder, resolved);
            boolean roleSelected = HomeRole.hasHolder(holder, PKG);
            if (!roleSelected || !HOME_ACTIVITY.equals(resolved)) {
                latest.put("homeVerified", false).put("homeStatus",
                        roleSelected ? "selected-routing-unconfirmed" : "not-selected");
                save(c, latest);
                String actual = resolved.isEmpty() ? "unknown" : resolved;
                notice(c, Ui.tr((roleSelected ? "Android selecionou Free My TV. O resolvedor HOME informa " : "Free My TV nao aparece como titular do papel HOME. HOME resolve para ") + actual + ".",
                        (roleSelected ? "Android selected Free My TV. The HOME resolver reports " : "Free My TV is not listed as the HOME role holder. HOME resolves to ") + actual + ".",
                        (roleSelected ? "Android selecciono Free My TV. El resolvedor HOME informa " : "Free My TV no figura como titular del rol HOME. HOME resuelve a ") + actual + "."));
                done(c, roleSelected
                        ? Ui.tr("Free My TV esta selecionado no Android; a rota HOME nao foi confirmada.",
                                "Free My TV is selected in Android; HOME routing was not confirmed.",
                                "Free My TV esta seleccionado en Android; la ruta HOME no se confirmo.")
                        : Ui.tr("Android ainda nao selecionou Free My TV como tela inicial.",
                                "Android has not selected Free My TV as the home app.",
                                "Android aun no ha seleccionado Free My TV como pantalla de inicio."));
                return;
            }
            if (metrics(latest, ORIGINAL) == null && !home.isEmpty()) {
                measureHomeTime(c, adb, ORIGINAL);
                measureMemory(c, adb, ORIGINAL);
            }
            adb.shell("settings put secure screensaver_components " + DREAM);
            latest = state(c);
            latest.put("mode", FREE).put("requestedMode", FREE).put("homeVerified", true)
                    .put("homeStatus", "confirmed").put("homeReverted", false)
                    .put("since", System.currentTimeMillis());
            save(c, latest);
            Watchdog.clear(c);
            if (RemoteKeys.supported()) {
                try { remoteService(c, adb, true); }
                catch (IOException e) { AppLog.w("remote buttons service: " + e.getMessage()); }
            }
            notice(c, Ui.tr("Free My TV esta ativa como tela inicial.",
                    "Free My TV is active as the home screen.",
                    "Free My TV est\u00e1 activa como pantalla de inicio."));
            measureHomeTime(c, adb, FREE);
            done(c, null);
            ModeJob.schedule(c, ModeJob.MEMORY, FREE, 120_000);
        } catch (Exception e) {
            done(c, Ui.tr("No se pudo activar Free My TV: ", "Couldn't activate Free My TV: ")
                    + (Ui.ru ? Russian.text(e.getMessage() == null ? "" : e.getMessage()) : e.getMessage()));
        }
    }
    private static void applyOriginal(Context c) {
        JSONObject s = state(c);
        try (Adb adb = connect(c, s)) {
            Set<String> recorded = new HashSet<>(stringList(s, "disabled"));
            Set<String> disabledNow = packages(adb, "-d");
            List<String> failed = new ArrayList<>();
            for (String pkg : sorted(recorded)) {
                if (!pkg.matches("[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+") || !disabledNow.contains(pkg)) continue;
                adb.shell("pm enable " + pkg);
                if (packages(adb, "-d").contains(pkg)) failed.add(pkg);
            }
            restoreScreensaver(adb, s);
            try { remoteService(c, adb, false); }
            catch (IOException e) { AppLog.w("remote buttons service: " + e.getMessage()); }
            String holder = homeHolder(adb), resolved = resolvedHome(adb);
            String expectedHome = originalHome(s);
            if (expectedHome.isEmpty() && !FREE.equals(s.optString("mode"))
                    && !resolved.isEmpty() && !resolved.startsWith(PKG + "/")
                    && !HomeRole.hasHolder(holder, PKG)) {
                expectedHome = resolved;
                s.put("originalHome", resolved);
            }
            boolean confirmed = !expectedHome.isEmpty() && expectedHome.equals(resolved)
                    && !resolved.startsWith(PKG + "/") && !HomeRole.hasHolder(holder, PKG);
            s = state(c);
            recordHomeObservation(s, holder, resolved);
            if (!expectedHome.isEmpty() && originalHome(s).isEmpty()) s.put("originalHome", expectedHome);
            s.put("requestedMode", ORIGINAL).put("homeVerified", confirmed)
                    .put("homeStatus", confirmed ? "confirmed" : "role-resolver-mismatch")
                    .put("disabled", new JSONArray(failed));
            if (confirmed) s.put("mode", ORIGINAL).put("since", System.currentTimeMillis()).put("homeReverted", false);
            save(c, s);
            if (!failed.isEmpty()) notice(c, Ui.tr("Nao foi possivel restaurar estes aplicativos registrados: ",
                    "Could not restore these recorded applications: ",
                    "No se pudieron restaurar estas aplicaciones registradas: ") + String.join(", ", failed));
            if (confirmed) {
                notice(c, Ui.tr("O Android confirmou a tela inicial original.", "Android confirmed the original home screen.",
                        "Android confirm\u00f3 el launcher original."));
                measureHomeTime(c, adb, ORIGINAL);
                done(c, null);
                ModeJob.schedule(c, ModeJob.MEMORY, ORIGINAL, 120_000);
            } else {
                String actual = resolved.isEmpty() ? "unknown" : resolved;
                notice(c, Ui.tr("A restauracao nao foi confirmada: papel HOME " + holder + ", atividade " + actual
                                + ". Selecione a tela inicial original nas Configuracoes de inicio.",
                        "Restore was not confirmed: HOME role " + holder + ", activity " + actual
                                + ". Select the original home app in Home settings.",
                        "No se confirm\u00f3 la restauraci\u00f3n: rol HOME " + holder + ", actividad " + actual
                                + ". Selecciona el launcher original en Ajustes de inicio."));
                done(c, Ui.tr("O Android nao confirmou a tela inicial original.",
                        "Android did not confirm the original home screen.",
                        "Android no confirm\u00f3 el launcher original."));
            }
        } catch (Exception e) {
            done(c, Ui.tr("Nao foi possivel voltar a tela inicial original: ", "Couldn't restore the original home screen: ",
                    "No se pudo volver al launcher original: ")
                    + (Ui.ru ? Russian.text(e.getMessage() == null ? "" : e.getMessage()) : e.getMessage()));
        }
    }
    /** Read-only launcher observation; automatic checks do not change package or HOME state. */
    static void verifyNow(Context app) {
        synchronized (RUN) {
            JSONObject s = state(app);
            String fingerprint = Build.FINGERPRINT;
            boolean updated = !fingerprint.equals(s.optString("fingerprint", fingerprint));
            try {
                s.put("fingerprint", fingerprint).remove("busy");
                save(app, s);
            } catch (JSONException ignored) {}
            try (Adb adb = Adb.connect(app, 10_000, null)) {
                String holder = homeHolder(adb), resolved = resolvedHome(adb);
                JSONObject latest = state(app);
                recordHomeObservation(latest, holder, resolved);
                boolean freeSelected = HomeRole.hasHolder(holder, PKG);
                boolean free = freeSelected && HOME_ACTIVITY.equals(resolved);
                String expectedHome = originalHome(latest);
                boolean canRecordBaseline = expectedHome.isEmpty()
                        && !FREE.equals(latest.optString("mode"))
                        && !FREE.equals(latest.optString("requestedMode"));
                boolean original = !resolved.isEmpty() && !resolved.startsWith(PKG + "/")
                        && !HomeRole.hasHolder(holder, PKG)
                        && (expectedHome.equals(resolved) || canRecordBaseline);
                if (original && canRecordBaseline) latest.put("originalHome", resolved);
                latest.put("homeVerified", free || original)
                        .put("homeStatus", free || original ? "confirmed"
                                : freeSelected ? "selected-routing-unconfirmed" : "role-resolver-mismatch");
                if (free) latest.put("mode", FREE);
                else if (original) latest.put("mode", ORIGINAL);
                save(app, latest);
                if (!free && !original && freeSelected) {
                    String actual = resolved.isEmpty() ? "unknown" : resolved;
                    notice(app, Ui.tr("Android selecionou Free My TV. O resolvedor HOME informa " + actual
                                    + "; o botao Inicio precisa ser verificado na TV.",
                            "Android selected Free My TV. The HOME resolver reports " + actual
                                    + "; the Home button must be checked on the TV.",
                            "Android selecciono Free My TV. El resolvedor HOME informa " + actual
                                    + "; hay que comprobar el boton Inicio en la TV."));
                } else if (!free && !original) {
                    String actual = resolved.isEmpty() ? "unknown" : resolved;
                    notice(app, Ui.tr("O papel HOME e " + holder + " e a atividade HOME e " + actual + ".",
                            "HOME role is " + holder + " and HOME activity is " + actual + ".",
                            "El rol HOME es " + holder + " y la actividad HOME es " + actual + "."));
                } else if (updated) {
                    notice(app, Ui.tr("A TV foi atualizada; a tela inicial foi verificada novamente.",
                            "The TV was updated; the home selection was checked again.",
                            "La TV se actualiz\u00f3; se volvi\u00f3 a comprobar el launcher."));
                }
            } catch (Exception e) {
                notice(app, Ui.tr("Nao foi possivel verificar a tela inicial: ", "Couldn't check the home selection: ",
                        "No se pudo comprobar el launcher: ")
                        + (Ui.ru ? Russian.text(e.getMessage() == null ? "" : e.getMessage()) : e.getMessage()));
            }
        }
    }
    private static void recordHomeObservation(JSONObject state, String holder, String resolved) throws JSONException {
        state.put("homeRoleHolder", holder).put("resolvedHome", resolved)
                .put("homeRoleSelected", HomeRole.hasHolder(holder, PKG))
                .put("homeActivityResolved", HOME_ACTIVITY.equals(resolved))
                .put("homeCheckedAt", System.currentTimeMillis());
    }

    /** Effective PackageManager HOME activity, independent of the HOME role holder. */
    private static String currentHome(Adb adb) throws IOException {
        String resolved = resolvedHome(adb);
        return resolved.isEmpty() || resolved.startsWith(PKG + "/") ? null : resolved;
    }

    /** Activity Android actually launches for HOME, normalized to "package/package.Activity". */
    private static String resolvedHome(Adb adb) throws IOException {
        String output = adb.shell("cmd package resolve-activity --brief --user 0 -a android.intent.action.MAIN"
                + " -c android.intent.category.HOME");
        for (String line : output.split("\\n")) {
            String[] fields = line.trim().split("\\s+", 2);
            if (fields.length == 0) continue;
            String component = fields[0];
            int slash = component.indexOf('/');
            if (slash <= 0 || component.startsWith("android/") || component.contains("ResolverActivity")) continue;
            String pkg = component.substring(0, slash);
            String activity = component.substring(slash + 1);
            if (activity.startsWith(".")) activity = pkg + activity;
            return pkg + "/" + activity;
        }
        return "";
    }
    private static String homeHolder(Adb adb) throws IOException {
        String holder = adb.shell("cmd role get-role-holders --user 0 android.app.role.HOME").trim();
        return holder.matches("[\\w.]+(;[\\w.]+)*") ? holder : "";
    }
    private static String originalHome(JSONObject s) {
        return realHome(s.optString("originalHome", ""));
    }

    private static String realHome(String home) { return safeComponent(home); }

    private static String originalDream(JSONObject s) {
        return safeComponent(s.optString("originalDream", ""));
    }

    // Nested classes ("Outer$Inner") are valid; every shell command that takes one quotes it, so $ stays literal.
    private static final Pattern COMPONENT = Pattern.compile("[A-Za-z][\\w.]*/[\\w.$]+");

    private static String safeComponent(String component) {
        return COMPONENT.matcher(component).matches() ? component : "";
    }

    private static String safeComponents(String components) {
        for (String one : components.split(",")) {
            if (safeComponent(one).isEmpty()) return "";
        }
        return components;
    }

    private static void restoreScreensaver(Adb adb, JSONObject s) throws IOException {
        String saver = safeComponents(s.optString("originalScreensaver", ""));
        if (saver.isEmpty()) adb.shell("settings delete secure screensaver_components");
        else adb.shell("settings put secure screensaver_components '" + saver + "'");
    }

    /** The system's default screensaver ("package/service"), or "". */
    private static String defaultDream(Adb adb) throws IOException {
        String d = adb.shell("settings get secure screensaver_default_component").trim();
        return d.contains("/") && !d.startsWith(PKG + "/") ? safeComponent(d) : "";
    }

    private static String packageOf(String component) {
        if (component == null || component.isEmpty()) return null;
        int slash = component.indexOf('/');
        return slash > 0 ? component.substring(0, slash) : component;
    }

    /** Packages the shell sees (all; "-d" = only the disabled ones). The app alone can't see the ones it doesn't declare. */
    private static Set<String> packages(Adb adb, String flags) throws IOException {
        Set<String> out = new HashSet<>();
        for (String line : adb.shell("pm list packages " + flags).split("\n")) {
            line = line.trim();
            if (line.startsWith("package:")) out.add(line.substring(8));
        }
        return out;
    }

    private static Adb connect(Context c, JSONObject s) throws IOException {
        busy(c, Ui.tr("Conectando…", "Connecting…"));
        Adb adb = Adb.connect(c, 120_000, () -> busy(c, Ui.tr("Aceite o aviso “Permitir depuração” na TV (marque “Sempre permitir”).",
                "Accept “Allow USB debugging?” on the TV (tick “Always allow”).")));
        if (!s.optBoolean("adbAuthorized")) {
            JSONObject latest = state(c);
            try { latest.put("adbAuthorized", true); } catch (JSONException ignored) {}
            save(c, latest);
        }
        return adb;
    }

    private static void check(String output, String expected, String error) throws IOException {
        if (!output.contains(expected)) throw new IOException(error + " (" + output.trim() + ")");
    }

    // MARK: - Measurements (without opening apps: memory and the home button)

    private static void measureHomeTime(Context c, Adb adb, String mode) throws IOException, JSONException {
        List<Integer> samples = new ArrayList<>();
        Pattern total = Pattern.compile("TotalTime: (\\d+)");
        for (int i = 0; i < 3; i++) {
            adb.shell("am start -W -n " + SETTINGS_ACTIVITY);
            SystemClock.sleep(500);
            Matcher m = total.matcher(adb.shell("am start -W -a android.intent.action.MAIN -c android.intent.category.HOME"));
            if (m.find()) samples.add(Integer.parseInt(m.group(1)));
            SystemClock.sleep(600);
        }
        adb.shell("am start -W -n " + SETTINGS_ACTIVITY);
        if (samples.isEmpty()) return;
        Collections.sort(samples);
        putMetric(c, mode, "homeMs", samples.get(samples.size() / 2));
    }

    /** Two minutes after a switch (the home screen settled, caches trimmed). */
    static void measureMemoryNow(Context c, String mode) {
        synchronized (RUN) {
            if (!mode.equals(state(c).optString("mode"))) return;
            try (Adb adb = Adb.connect(c, 10_000, null)) {
                measureMemory(c, adb, mode);
            } catch (Exception e) {
                AppLog.w("memory measurement failed: " + e.getMessage());
            }
        }
    }

    private static void measureMemory(Context c, Adb adb, String mode) throws IOException, JSONException {
        Matcher avail = Pattern.compile("MemAvailable:\\s+(\\d+) kB").matcher(adb.shell("cat /proc/meminfo"));
        if (avail.find()) putMetric(c, mode, "memAvailableMB", Long.parseLong(avail.group(1)) / 1024);
        long pss = 0;
        String home = packageOf(originalHome(state(c)));
        String[] processes = FREE.equals(mode) ? new String[] {PKG + ":home"}
                : home == null ? new String[0] : new String[] {home, home + ":coreservices"};
        Pattern total = Pattern.compile("TOTAL PSS:\\s+(\\d+)");
        for (String p : processes) {
            Matcher m = total.matcher(adb.shell("dumpsys meminfo " + p));
            if (m.find()) pss += Long.parseLong(m.group(1));
        }
        if (pss > 0) putMetric(c, mode, "homePssMB", pss / 1024);
    }

    private static void putMetric(Context c, String mode, String key, long value) throws JSONException {
        JSONObject s = state(c);
        JSONObject metrics = s.optJSONObject("metrics");
        if (metrics == null) metrics = new JSONObject();
        JSONObject m = metrics.optJSONObject(mode);
        if (m == null) m = new JSONObject();
        m.put(key, value).put("at", System.currentTimeMillis());
        metrics.put(mode, m);
        s.put("metrics", metrics);
        save(c, s);
    }

    private static JSONObject metrics(JSONObject s, String mode) {
        JSONObject metrics = s.optJSONObject("metrics");
        return metrics == null ? null : metrics.optJSONObject(mode);
    }

    // MARK: - State (a file shared by the two processes; atomic writes)

    static JSONObject state(Context c) {
        synchronized (FILE_LOCK) {
            File f = new File(c.getFilesDir(), "home-state.json");
            if (!f.exists()) return defaults();
            try (FileInputStream in = new FileInputStream(f)) {
                byte[] data = new byte[(int) f.length()];
                int read = 0;
                while (read < data.length) {
                    int n = in.read(data, read, data.length - read);
                    if (n < 0) break;
                    read += n;
                }
                return new JSONObject(new String(data, 0, read, StandardCharsets.UTF_8));
            } catch (IOException | JSONException e) {
                return defaults();
            }
        }
    }

    private static JSONObject defaults() {
        try {
            return new JSONObject().put("mode", ORIGINAL);
        } catch (JSONException e) {
            return new JSONObject();
        }
    }

    static void save(Context c, JSONObject s) {
        synchronized (FILE_LOCK) {
            File dir = c.getFilesDir();
            File tmp = new File(dir, "home-state.json.tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(s.toString().getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            } catch (IOException e) {
                AppLog.w("could not save the state: " + e.getMessage());
                return;
            }
            if (!tmp.renameTo(new File(dir, "home-state.json"))) AppLog.w("could not replace the state file");
        }
    }

    private static void busy(Context c, String text) {
        JSONObject s = state(c);
        try { s.put("busy", text).put("busyAt", SystemClock.elapsedRealtime()).put("error", ""); } catch (JSONException ignored) {}
        save(c, s);
    }

    private static void done(Context c, String error) {
        JSONObject s = state(c);
        s.remove("busy");
        try { s.put("error", error == null ? "" : error); } catch (JSONException ignored) {}
        save(c, s);
        if (error != null) {
            AppLog.w(error);
            notice(c, error);
        }
    }

    /** A notice for the home screen (a bubble) and the settings screen. Keeps the last 20. */
    static void notice(Context c, String text) {
        AppLog.w("notice: " + text);
        JSONObject s = state(c);
        JSONArray old = s.optJSONArray("notices");
        JSONArray list = new JSONArray();
        try {
            list.put(new JSONObject().put("at", System.currentTimeMillis()).put("text", text));
            if (old != null) for (int i = 0; i < old.length() && list.length() < 20; i++) list.put(old.get(i));
            s.put("notices", list);
        } catch (JSONException ignored) {}
        save(c, s);
    }

    // MARK: - Helpers

    static List<String> stringList(JSONObject s, String key) {
        List<String> out = new ArrayList<>();
        JSONArray a = s.optJSONArray(key);
        if (a != null) for (int i = 0; i < a.length(); i++) out.add(a.optString(i));
        return out;
    }

    private static List<String> sorted(Set<String> set) {
        List<String> list = new ArrayList<>(set);
        Collections.sort(list);
        return list;
    }
}
