package tr.kolay.namazvakti;

import android.content.Context;

/**
 * Ezan istemeyenler için hazır bildirim sesleri. Hepsi tools/bildirim_sesleri_uret.py ile
 * sıfırdan sentezlendi (kayıt veya örnek kullanılmadı); telif sorunu yoktur.
 *
 * Her sesin kalıcı bir numarası (no) vardır; dosya adı bu numaraya bağlıdır (bildirim_NO.ogg).
 * 3.7'den itibaren hazır sesi bildirim kanalı değil uygulamanın kendisi çalar (bkz. Notifier):
 * bazı telefonlar (ör. bazı Xiaomi modelleri) kanala verilen uygulama içi sesi çalmıyordu.
 * Kayıtlı seçim 0 ise veya listede yoksa telefonun kendi bildirim sesi çalar.
 */
final class Bildirimler {
    private Bildirimler() {}

    static final class Ses {
        final int no;
        final String dosya, ad;

        Ses(int no, String ad) {
            this.no = no;
            this.dosya = "bildirim_" + no;
            this.ad = ad;
        }

        String uri(Context c) {
            return "android.resource://" + c.getPackageName() + "/raw/" + dosya;
        }
    }

    static final Ses[] LISTE = {
        new Ses(1, "Zil"),
        new Ses(2, "Üç nota"),
        new Ses(3, "Damla"),
        new Ses(4, "Kuş cıvıltısı"),
        new Ses(5, "Rüzgâr çanı"),
        new Ses(6, "Arp"),
        new Ses(7, "Kristal"),
        new Ses(8, "Guguk kuşu"),
        new Ses(9, "Bülbül"),
    };

    /** Eski sürümlerin sesli kanalları ("vakit_NO"); 3.7'de silinir, yerine sessiz "vakit_hazir" gelir. */
    static final int[] ESKI_KANAL_NO = {1, 2, 3, 4, 5, 6, 7};

    /** Hazır sesin kaynak numarası (R.raw...); bulunamazsa 0. */
    static int kaynak(Context c, Ses s) {
        return c.getResources().getIdentifier(s.dosya, "raw", c.getPackageName());
    }

    static Ses bul(int no) {
        for (Ses s : LISTE) if (s.no == no) return s;
        return null;
    }

    /** Seçili hazır bildirim sesi; null: telefonun kendi sesi. */
    static Ses secili(Context c) { return bul(Prefs.notifSound(c)); }

    static String seciliAd(Context c) {
        Ses s = secili(c);
        return s == null ? "Telefonun bildirim sesi" : s.ad;
    }
}
