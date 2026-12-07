package tr.kolay.namazvakti;

import android.content.Context;
import android.content.SharedPreferences;

/** Kullanıcı ayarları (yalnızca telefonda saklanır, hiçbir yere gönderilmez). */
final class Prefs {
    private Prefs() {}

    static final String DEFAULT_TZ = "Europe/Istanbul";
    static final int[] REMIND_CHOICES = {0, 10, 15, 30, 45};
    static final float[] SCALE_CHOICES = {1.0f, 1.2f, 1.4f};

    static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("ayarlar", Context.MODE_PRIVATE);
    }

    static boolean hasLocation(Context c) { return sp(c).contains("lat"); }

    static String placeName(Context c) { return sp(c).getString("place", ""); }

    static double lat(Context c) { return Double.longBitsToDouble(sp(c).getLong("lat", 0)); }

    static double lon(Context c) { return Double.longBitsToDouble(sp(c).getLong("lon", 0)); }

    static String tzId(Context c) { return sp(c).getString("tz", DEFAULT_TZ); }

    static void setLocation(Context c, String name, double lat, double lon, String tzId) {
        sp(c).edit()
                .putString("place", name)
                .putLong("lat", Double.doubleToRawLongBits(lat))
                .putLong("lon", Double.doubleToRawLongBits(lon))
                .putString("tz", tzId)
                .apply();
    }

    /** Otomatik konum: uygulama her açıldığında bulunulan yere göre güncellensin mi? */
    static boolean autoLocation(Context c) { return sp(c).getBoolean("autoLoc", false); }

    static void setAutoLocation(Context c, boolean on) {
        sp(c).edit().putBoolean("autoLoc", on).apply();
    }

    /** Bu vakit girince ezan/bildirim olsun mu? Güneş bir namaz vakti değildir, varsayılanı kapalı. */
    static boolean adhanOn(Context c, int i) {
        return sp(c).getBoolean("adhan" + i, i != PrayerCalc.GUNES);
    }

    static void setAdhanOn(Context c, int i, boolean on) {
        sp(c).edit().putBoolean("adhan" + i, on).apply();
    }

    /**
     * Çalınacak ezan sesi. Hiç seçim yapılmadıysa uygulamanın içindeki ilk hazır ezan.
     * null: kullanıcı "telefonun bildirim sesi" seçmiş (veya hazır ezan yok).
     */
    static String adhanUri(Context c) {
        if (!sp(c).contains("adhanUri")) {
            java.util.List<Ezanlar.Ezan> h = Ezanlar.mevcut(c);
            return h.isEmpty() ? null : h.get(0).uri(c);
        }
        String v = sp(c).getString("adhanUri", "");
        return v.length() == 0 ? null : v;
    }

    static String adhanName(Context c) {
        if (!sp(c).contains("adhanUri")) {
            java.util.List<Ezanlar.Ezan> h = Ezanlar.mevcut(c);
            return h.isEmpty() ? "" : h.get(0).ad;
        }
        // Hazır ezanlarda ad her zaman güncel listeden alınır (sürüm güncellenince eski ad kalmasın).
        String uri = sp(c).getString("adhanUri", "");
        for (Ezanlar.Ezan e : Ezanlar.LISTE) {
            if (e.uri(c).equals(uri)) return e.ad;
        }
        return sp(c).getString("adhanName", "");
    }

    static void setAdhanSound(Context c, String uri, String name) {
        sp(c).edit().putString("adhanUri", uri).putString("adhanName", name).apply();
    }

    /** Ezan yerine telefonun bildirim sesi çalsın. */
    static void clearAdhanSound(Context c) {
        sp(c).edit().putString("adhanUri", "").remove("adhanName").apply();
    }

    /**
     * Ezan yerine bildirim sesi çalınırken kullanılacak ses: 0 = telefonun kendi bildirim sesi,
     * 1..3 = uygulamadaki hazır sesler (Bildirimler.LISTE).
     */
    static int notifSound(Context c) { return sp(c).getInt("notifSes", 0); }

    static void setNotifSound(Context c, int i) { sp(c).edit().putInt("notifSes", i).apply(); }

    /** Telefon sessiz veya titreşimdeyken ezan sesi çalınmasın mı? */
    static boolean quietWhenSilent(Context c) { return sp(c).getBoolean("quietSilent", true); }

    static void setQuietWhenSilent(Context c, boolean on) {
        sp(c).edit().putBoolean("quietSilent", on).apply();
    }

    static int remindBefore(Context c) { return sp(c).getInt("remind", 0); }

    static void setRemindBefore(Context c, int min) { sp(c).edit().putInt("remind", min).apply(); }

    static float textScale(Context c) { return sp(c).getFloat("scale", 1.0f); }

    static void setTextScale(Context c, float s) { sp(c).edit().putFloat("scale", s).apply(); }

    static int[] offsets(Context c) {
        int[] o = new int[PrayerCalc.COUNT];
        for (int i = 0; i < o.length; i++) o[i] = sp(c).getInt("off" + i, 0);
        return o;
    }

    static void setOffset(Context c, int i, int min) {
        sp(c).edit().putInt("off" + i, Math.max(-30, Math.min(30, min))).apply();
    }

    /** Renk teması (Tema.ADLAR sırası). */
    static int theme(Context c) { return sp(c).getInt("tema", Tema.VARSAYILAN); }

    static void setTheme(Context c, int i) { sp(c).edit().putInt("tema", i).apply(); }

    // ---- Zikirmatik ----
    static final int[] ZIKIR_HEDEFLERI = {33, 99, 100, 500, 1000};

    static int zikirCount(Context c) { return sp(c).getInt("zikir", 0); }

    static void setZikirCount(Context c, int n) {
        sp(c).edit().putInt("zikir", Math.max(0, Math.min(999999, n))).apply();
    }

    /** Hedefe ulaşıldıktan sonra "devam" onayının verildiği sayı (o sayıda sayaç kilitli değildir). */
    static int zikirOnay(Context c) { return sp(c).getInt("zikirOnay", -1); }

    static void setZikirOnay(Context c, int n) { sp(c).edit().putInt("zikirOnay", n).apply(); }

    static int zikirTarget(Context c) { return sp(c).getInt("zikirHedef", 33); }

    static void setZikirTarget(Context c, int n) {
        sp(c).edit().putInt("zikirHedef", Math.max(1, Math.min(99999, n))).apply();
    }

    static boolean askedFirstRun(Context c) { return sp(c).getBoolean("firstRun", false); }

    static void setAskedFirstRun(Context c) { sp(c).edit().putBoolean("firstRun", true).apply(); }
}
