package tr.kolay.namazvakti;

import android.content.Context;

/**
 * Ezan istemeyenler için hazır bildirim sesleri. İkisi de tools/bildirim_sesleri_uret.py ile
 * sıfırdan sentezlendi (kayıt veya örnek kullanılmadı); telif sorunu yoktur.
 *
 * Her sesin kalıcı bir numarası (no) vardır; dosya adı ve bildirim kanalı bu numaraya bağlıdır
 * (bildirim_NO.mp3, kanal "vakit_NO"). Bir ses listeden çıkarılsa bile diğerlerinin numarası değişmez;
 * böylece daha önce oluşmuş bildirim kanalları yanlış sesi çalmaz. (1 numara eskiden "Çan"dı, kaldırıldı.)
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
        new Ses(2, "Üç nota"),
        new Ses(3, "Damla"),
    };

    /** Çıkarılmış eski sesin bildirim kanalı (varsa silinir). */
    static final int[] KALDIRILAN_NO = {1};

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
