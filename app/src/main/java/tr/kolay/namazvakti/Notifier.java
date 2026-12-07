package tr.kolay.namazvakti;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;

/** Vakit bildirimleri. Ses, kullanıcının telefonda seçtiği bildirim sesidir. */
final class Notifier {
    private Notifier() {}

    static final String CHANNEL_ID = "vakit";
    static final int NOTIFICATION_ID = 1;

    /**
     * Android 8+ bildirim sesi kanala bağlıdır ve sonradan değiştirilemez; bu yüzden her ses için
     * ayrı kanal vardır: "vakit" (telefonun sesi), "vakit_NO" (hazır sesler).
     */
    static String channelId(Context c) {
        Bildirimler.Ses ses = Bildirimler.secili(c);
        return ses != null ? CHANNEL_ID + "_" + ses.no : CHANNEL_ID;
    }

    static void ensureChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null) return;
        for (int eski : Bildirimler.KALDIRILAN_NO) nm.deleteNotificationChannel(CHANNEL_ID + "_" + eski);
        String id = channelId(c);
        if (nm.getNotificationChannel(id) != null) return;
        Bildirimler.Ses ses = Bildirimler.secili(c);
        NotificationChannel ch = new NotificationChannel(id,
                ses == null ? c.getString(R.string.channel_name)
                        : c.getString(R.string.channel_name) + " – " + ses.ad,
                NotificationManager.IMPORTANCE_HIGH);
        ch.enableVibration(true);
        ch.setVibrationPattern(new long[] {0, 600, 300, 600, 300, 600});
        ch.setSound(ses == null ? RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        : android.net.Uri.parse(ses.uri(c)),
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(ch);
    }

    @SuppressWarnings("deprecation")
    static void show(Context c, String title, String text) {
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null || !nm.areNotificationsEnabled()) return;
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
        nm.notify(NOTIFICATION_ID, b.build());
    }

    /** Android 7.x ve öncesi: ses bildirimin kendisine verilir (kanal yok). */
    @SuppressWarnings("deprecation")
    private static Notification.Builder legacyBuilder(Context c) {
        Notification.Builder b = new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH);
        Bildirimler.Ses ses = Bildirimler.secili(c);
        if (ses == null) {
            b.setDefaults(Notification.DEFAULT_ALL);
        } else {
            b.setDefaults(Notification.DEFAULT_VIBRATE | Notification.DEFAULT_LIGHTS)
                    .setSound(android.net.Uri.parse(ses.uri(c)));
        }
        return b;
    }
}
