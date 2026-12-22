package tr.kolay.namazvakti;

import android.content.Context;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Hatırlatmalar: vakit bildirimlerinden ayrı, isteğe bağlı bildirimler.
 *  - Cuma: Cuma günü öğle vaktinden 1 saat önce.
 *  - Sahur: Ramazan'da imsaktan 45 dakika önce.
 *  - Pazartesi-Perşembe orucu: Pazar ve Çarşamba akşam vaktinde (ertesi gün Ramazan veya
 *    orucun haram olduğu bayram günüyse hatırlatılmaz).
 *  - Kandil ve dini günler: kandiller o gün öğle vaktinde ("bu akşam"); bayram gibi diğer günler
 *    bir gün önce akşam vaktinde ("yarın").
 *  - Teheccüd: gecenin son üçte biri (akşamdan imsaka kadar olan sürenin son üçte biri) başlayınca.
 * Bütün zamanlar telefonda, seçili şehrin vakitlerinden hesaplanır.
 */
final class Hatirlatmalar {
    private Hatirlatmalar() {}

    static final int CUMA = 0, SAHUR = 1, ORUC = 2, DINI_GUN = 3, TEHECCUD = 4;
    static final String[] ADLAR = {"Cuma hatırlatması", "Sahur hatırlatması",
            "Pazartesi-Perşembe orucu", "Kandil ve dini günler", "Teheccüd namazı"};
    static final String[] ACIKLAMALAR = {
            "Cuma günü öğle vaktinden 1 saat önce.",
            "Ramazan'da imsaktan 45 dakika önce.",
            "Pazar ve Çarşamba akşamı: yarın nafile oruç tutmak isteyenler için.",
            "Kandil gecelerinde o gün öğle vakti; bayram, Ramazan başlangıcı gibi günlerde bir gün önce akşam vakti.",
            "Gecenin son üçte biri başlayınca (akşamdan imsaka kadar olan sürenin son üçte biri).",
    };
    static final boolean[] VARSAYILAN = {true, true, false, true, false};

    static final long CUMA_ONCE = 60 * 60000L;
    static final long SAHUR_ONCE = 45 * 60000L;

    static boolean acik(Context c, int tur) {
        return Prefs.sp(c).getBoolean("hatirlat" + tur, VARSAYILAN[tur]);
    }

    static void ayarla(Context c, int tur, boolean acik) {
        Prefs.sp(c).edit().putBoolean("hatirlat" + tur, acik).apply();
    }

    /** Bir hatırlatma olayı. */
    static final class Olay {
        final long zaman;
        final int tur;
        final String baslik, metin;

        Olay(long zaman, int tur, String baslik, String metin) {
            this.zaman = zaman;
            this.tur = tur;
            this.baslik = baslik;
            this.metin = metin;
        }
    }

    /** now'dan sonraki ilk (açık) hatırlatma; 3 gün içinde yoksa null. */
    static Olay sonraki(Context c, long now) {
        if (!Prefs.hasLocation(c)) return null;
        Olay en = null;
        for (int gun = 0; gun <= 2; gun++) {
            for (int tur = 0; tur < ADLAR.length; tur++) {
                if (!acik(c, tur)) continue;
                Olay o = olay(c, now, gun, tur);
                if (o != null && o.zaman > now && (en == null || o.zaman < en.zaman)) en = o;
            }
        }
        return en;
    }

    /** Bugünden gun gün sonraki günün bu türdeki hatırlatması (yoksa null). */
    static Olay olay(Context c, long now, int gun, int tur) {
        TimeZone tz = Times.tz(c);
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(now);
        cal.add(Calendar.DAY_OF_MONTH, gun);
        int y = cal.get(Calendar.YEAR), m = cal.get(Calendar.MONTH) + 1, d = cal.get(Calendar.DAY_OF_MONTH);
        int hafta = cal.get(Calendar.DAY_OF_WEEK);
        long[] t = Times.forDay(c, now, gun);
        switch (tur) {
            case CUMA:
                if (hafta != Calendar.FRIDAY) return null;
                return new Olay(t[PrayerCalc.OGLE] - CUMA_ONCE, CUMA, "Bugün Cuma",
                        "Cuma namazı öğle vaktinde kılınır. Öğle: " + Times.hhmm(c, t[PrayerCalc.OGLE]) + ".");
            case SAHUR:
                if (!ramazanda(y, m, d)) return null;
                return new Olay(t[PrayerCalc.IMSAK] - SAHUR_ONCE, SAHUR, "Sahur vakti",
                        "İmsaka 45 dakika kaldı. İmsak: " + Times.hhmm(c, t[PrayerCalc.IMSAK]) + ".");
            case ORUC: {
                if (hafta != Calendar.SUNDAY && hafta != Calendar.WEDNESDAY) return null;
                Calendar yarin = (Calendar) cal.clone();
                yarin.add(Calendar.DAY_OF_MONTH, 1);
                int yy = yarin.get(Calendar.YEAR), ym = yarin.get(Calendar.MONTH) + 1, yd = yarin.get(Calendar.DAY_OF_MONTH);
                if (ramazanda(yy, ym, yd) || orucHaram(yy, ym, yd)) return null;
                String gunAdi = hafta == Calendar.SUNDAY ? "Pazartesi" : "Perşembe";
                return new Olay(t[PrayerCalc.AKSAM], ORUC, "Yarın " + gunAdi,
                        "Pazartesi ve perşembe günleri nafile oruç tutmak isteyenler için hatırlatma. "
                                + "Sahura kalkmayı unutmayın.");
            }
            case DINI_GUN: {
                for (DiniGunler.Gun g : DiniGunler.LISTE) {
                    if (g.gece()) {
                        if (g.yil == y && g.ay == m && g.gun == d) {
                            return new Olay(t[PrayerCalc.OGLE], DINI_GUN, "Bu akşam " + g.ad,
                                    g.ad + " bu akşam, akşam namazıyla başlıyor.");
                        }
                    } else {
                        Calendar yarin = (Calendar) cal.clone();
                        yarin.add(Calendar.DAY_OF_MONTH, 1);
                        if (g.yil == yarin.get(Calendar.YEAR) && g.ay == yarin.get(Calendar.MONTH) + 1
                                && g.gun == yarin.get(Calendar.DAY_OF_MONTH)) {
                            return new Olay(t[PrayerCalc.AKSAM], DINI_GUN, "Yarın: " + g.ad,
                                    g.ad + " yarın (" + Times.longDate(g.yil, g.ay, g.gun) + ").");
                        }
                    }
                }
                return null;
            }
            case TEHECCUD: {
                long[] ertesi = Times.forDay(c, now, gun + 1);
                long aksam = t[PrayerCalc.AKSAM], imsak = ertesi[PrayerCalc.IMSAK];
                long bas = imsak - (imsak - aksam) / 3;
                return new Olay(bas, TEHECCUD, "Teheccüd vakti",
                        "Gecenin son üçte biri başladı. İmsak: " + Times.hhmm(c, imsak) + ".");
            }
            default:
                return null;
        }
    }

    /** Diyanet takvimine göre bu gün Ramazan ayında mı? */
    static boolean ramazanda(int y, int m, int d) {
        int[] h = Times.hijriDiyanet(y, m, d);
        return h != null && h[1] == 9;
    }

    /** Oruç tutmanın haram olduğu günler: Ramazan Bayramı'nın 1. günü, Kurban Bayramı'nın 4 günü. */
    static boolean orucHaram(int y, int m, int d) {
        long gun = Times.epochDay(y, m, d);
        for (DiniGunler.Gun g : DiniGunler.LISTE) {
            long bas = Times.epochDay(g.yil, g.ay, g.gun);
            if (g.tur == DiniGunler.RAMAZAN_BAYRAMI && gun == bas) return true;
            if (g.tur == DiniGunler.KURBAN_BAYRAMI && gun >= bas && gun < bas + Math.max(4, g.sureGun)) return true;
        }
        return false;
    }
}
