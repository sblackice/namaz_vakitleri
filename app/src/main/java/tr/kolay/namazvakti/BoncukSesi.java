package tr.kolay.namazvakti;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.SoundPool;

/**
 * Tesbih çekerken çıkan boncuk sesi: iki boncuğun birbirine değmesindeki kısa "tık".
 * Sesler tools/bildirim_sesleri_uret.py ile sentezlendi (tesbih_1..3.ogg). Gerçek tesbihteki gibi
 * her tık biraz farklı olsun diye üç kayıt sırayla, hafif değişen perdeyle çalınır.
 * Telefon sessizde ya da titreşimdeyken (ör. camide) ses çıkmaz.
 */
final class BoncukSesi {
    private static final int[] KAYITLAR = {R.raw.tesbih_1, R.raw.tesbih_2, R.raw.tesbih_3};
    private static final float[] PERDE = {1f, 0.96f, 1.04f, 0.98f, 1.02f};
    /** Durak boncuğu daha iri olduğu için sesi daha toktur. */
    static final float DURAK_PERDE = 0.78f;

    /** Çalınan tık sayısı ve son perde (testler için). */
    static int sayac;
    static float sonPerde;

    private SoundPool havuz;
    private final int[] no = new int[KAYITLAR.length];
    private int sira;

    static boolean acik(Context c) { return Prefs.sp(c).getBoolean("tesbihSes", true); }

    static void ayarla(Context c, boolean acik) { Prefs.sp(c).edit().putBoolean("tesbihSes", acik).apply(); }

    /** Sesleri belleğe alır; böylece dokununca gecikmeden çalar. */
    void hazirla(Context c) {
        if (havuz != null) return;
        havuz = new SoundPool.Builder().setMaxStreams(4)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                .build();
        for (int i = 0; i < no.length; i++) no[i] = havuz.load(c, KAYITLAR[i], 1);
    }

    void cal(Context c, boolean durak) {
        if (havuz == null || !acik(c)) return;
        AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        if (am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) return;
        float perde = PERDE[sira % PERDE.length] * (durak ? DURAK_PERDE : 1f);
        havuz.play(no[sira % no.length], 1f, 1f, 1, 0, perde);
        sira++;
        sayac++;
        sonPerde = perde;
    }

    void birak() {
        if (havuz != null) havuz.release();
        havuz = null;
    }
}
