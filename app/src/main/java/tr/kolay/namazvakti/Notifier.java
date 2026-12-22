package tr.kolay.namazvakti;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

/**
 * Vakit bildirimleri.
 * - "Telefonun bildirim sesi" seçiliyse ses, bildirim kanalının sesidir (kanal "vakit").
 * - Hazır seslerden biri seçiliyse kanal sessizdir (kanal "vakit_hazir", yalnızca titreşim) ve
 *   sesi uygulama kendisi çalar. Böylece her telefonda, seçim değişince yeni kanal gerekmeden
 *   doğru ses çalar. Telefon sessiz/titreşimdeyse veya "Rahatsız Etmeyin" açıksa çalınmaz.
 */
final class Notifier {
    private Notifier() {}

    static final String CHANNEL_ID = "vakit";
    static final String CHANNEL_HAZIR = "vakit_hazir";
    static final int NOTIFICATION_ID = 1;
    /** Hatırlatmalar (Cuma, sahur …) vakit bildiriminin üstüne yazmasın diye ayrı numara. */
    static final int HATIRLATMA_ID = 2;

    static String channelId(Context c) {
        return Bildirimler.secili(c) != null ? CHANNEL_HAZIR : CHANNEL_ID;
    }

    static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null) return;
        for (int eski : Bildirimler.ESKI_KANAL_NO) nm.deleteNotificationChannel(CHANNEL_ID + "_" + eski);
        String id = channelId(c);
        if (nm.getNotificationChannel(id) != null) return;
        boolean hazir = CHANNEL_HAZIR.equals(id);
        NotificationChannel ch = new NotificationChannel(id,
                hazir ? c.getString(R.string.channel_name) + " – uygulamanın sesi"
                        : c.getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_HIGH);
        ch.enableVibration(true);
        ch.setVibrationPattern(new long[] {0, 600, 300, 600, 300, 600});
        if (hazir) {
            ch.setSound(null, null); // sesi uygulama çalar
        } else {
            ch.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build());
        }
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);
    }

    static void show(Context c, String title, String text) {
        show(c, title, text, NOTIFICATION_ID, null);
    }

    /**
     * Bildirimi gösterir; hazır ses seçiliyse sesi de çalar. bitis: ses bitince (veya hiç
     * çalınmazsa hemen) bitirilecek yayın alıcısı işi (goAsync); null olabilir.
     */
    @SuppressWarnings("deprecation")
    static void show(Context c, String title, String text, int id, BroadcastReceiver.PendingResult bitis) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null || !nm.areNotificationsEnabled()) {
            bitir(bitis);
            return;
        }
        ensureChannel(c);
        PendingIntent open = PendingIntent.getActivity(c, 0,
                new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, channelId(c))
                : legacyBuilder(c);
        b.setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setCategory(Notification.CATEGORY_REMINDER)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setColor(Ui.color(Tema.baglam(c), R.attr.colAccent))
                .setAutoCancel(true)
                .setContentIntent(open);
        nm.notify(id, b.build());
        Bildirimler.Ses ses = Bildirimler.secili(c);
        if (ses != null && sesCalinabilir(c, nm)) {
            cal(c, ses, bitis);
        } else {
            bitir(bitis);
        }
    }

    /** Telefon normal (sesli) moddaysa ve "Rahatsız Etmeyin" kapalıysa true. */
    static boolean sesCalinabilir(Context c, NotificationManager nm) {
        AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        if (am != null && am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL) return false;
        if (Build.VERSION.SDK_INT >= 23
                && nm.getCurrentInterruptionFilter() > NotificationManager.INTERRUPTION_FILTER_ALL) return false;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = nm.getNotificationChannel(CHANNEL_HAZIR);
            if (ch != null && ch.getImportance() == NotificationManager.IMPORTANCE_NONE) return false;
        }
        return true;
    }

    /** Son çalınan hazır ses (testler için). */
    static Bildirimler.Ses sonCalinan;

    /** Hazır sesi bildirim ses ayarıyla bir kez çalar; bitince bitis tamamlanır. */
    static void cal(Context c, Bildirimler.Ses ses, final BroadcastReceiver.PendingResult bitis) {
        sonCalinan = ses;
        final MediaPlayer[] mp = new MediaPlayer[1];
        try {
            mp[0] = MediaPlayer.create(c.getApplicationContext(), Bildirimler.kaynak(c, ses),
                    new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    AudioManager.AUDIO_SESSION_ID_GENERATE);
        } catch (RuntimeException e) {
            mp[0] = null;
        }
        if (mp[0] == null) {
            bitir(bitis);
            return;
        }
        final Handler h = new Handler(Looper.getMainLooper());
        final Runnable kapat = new Runnable() {
            private boolean bitti;
            @Override public void run() {
                if (bitti) return;
                bitti = true;
                try {
                    mp[0].release();
                } catch (RuntimeException ignored) {
                    // zaten kapanmış
                }
                bitir(bitis);
            }
        };
        mp[0].setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override public void onCompletion(MediaPlayer m) { h.post(kapat); }
        });
        h.postDelayed(kapat, 8000); // en uzun ses 3 sn; ne olursa olsun 8 sn'de kapanır
        try {
            mp[0].start();
        } catch (RuntimeException e) {
            h.post(kapat);
        }
    }

    private static void bitir(BroadcastReceiver.PendingResult r) {
        if (r != null) r.finish();
    }

    /** Android 7.x ve öncesi: telefonun sesi bildirime verilir; hazır sesi uygulama çalar. */
    @SuppressWarnings("deprecation")
    private static Notification.Builder legacyBuilder(Context c) {
        Notification.Builder b = new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH);
        if (Bildirimler.secili(c) == null) {
            b.setDefaults(Notification.DEFAULT_ALL);
        } else {
            b.setDefaults(Notification.DEFAULT_VIBRATE | Notification.DEFAULT_LIGHTS);
        }
        return b;
    }
}
