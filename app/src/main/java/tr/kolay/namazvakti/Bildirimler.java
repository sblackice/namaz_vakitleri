package tr.kolay.namazvakti;

import android.content.Context;

/**
 * Ezan istemeyenler için hazır bildirim sesleri. Üçü de tools/bildirim_sesleri_uret.py ile
 * sıfırdan sentezlendi (kayıt veya örnek kullanılmadı); telif sorunu yoktur.
 * Seçim 0 ise telefonun kendi bildirim sesi çalar.
 */
final class Bildirimler {
    private Bildirimler() {}

    static final class Ses {
        final String dosya, ad;

        Ses(String dosya, String ad) {
            this.dosya = dosya;
            this.ad = ad;
        }

        String uri(Context c) {
            return "android.resource://" + c.getPackageName() + "/raw/" + dosya;
        }
    }

    static final Ses[] LISTE = {
        new Ses("bildirim_1", "Çan"),
        new Ses("bildirim_2", "Üç nota"),
        new Ses("bildirim_3", "Damla"),
    };

    /** Seçili bildirim sesi (1..3) veya 0: telefonun kendi sesi. */
    static Ses secili(Context c) {
        int i = Prefs.notifSound(c);
        return i >= 1 && i <= LISTE.length ? LISTE[i - 1] : null;
    }

    static String seciliAd(Context c) {
        Ses s = secili(c);
        return s == null ? "Telefonun bildirim sesi" : s.ad;
    }
}
