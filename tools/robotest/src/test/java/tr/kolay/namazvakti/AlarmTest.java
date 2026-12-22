package tr.kolay.namazvakti;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlarmManager;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlarmManager;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class AlarmTest {
    private Application app;
    private ShadowAlarmManager alarms;
    private NotificationManager nm;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        alarms = shadowOf((AlarmManager) app.getSystemService(Context.ALARM_SERVICE));
        nm = (NotificationManager) app.getSystemService(Context.NOTIFICATION_SERVICE);
        TestUtil.setCity(app, "Ankara");
        Prefs.clearAdhanSound(app); // eski davranış: bildirim sesi
        Clock.fixedNow = TestUtil.istanbul(2026, 10, 15, 12, 0);
    }

    @After
    public void tearDown() { Clock.fixedNow = 0; }

    private long[] today() { return Times.forDay(app, Clock.now(), 0); }

    /** Kurulu alarmı, alarm saatinde çalmış gibi tetikler. */
    private Intent fire() {
        ShadowAlarmManager.ScheduledAlarm a = alarms.peekNextScheduledAlarm();
        assertNotNull("alarm kurulmalı", a);
        Intent i = shadowOf(a.operation).getSavedIntent();
        Clock.fixedNow = a.getTriggerAtMs();
        ((AlarmManager) app.getSystemService(Context.ALARM_SERVICE)).cancel(a.operation);
        new AlarmReceiver().onReceive(app, i);
        return i;
    }

    private Notification lastNotification() {
        return shadowOf(nm).getNotification(Notifier.NOTIFICATION_ID);
    }

    @Test
    public void siradakiVakitIcinKesinAlarmKurulur() {
        AlarmScheduler.schedule(app);
        ShadowAlarmManager.ScheduledAlarm a = alarms.peekNextScheduledAlarm();
        assertEquals(today()[PrayerCalc.OGLE], a.getTriggerAtMs());
        assertEquals(AlarmManager.RTC_WAKEUP, a.getType());
        assertTrue("Doze modunda da çalmalı", a.isAllowWhileIdle());
    }

    @Test
    public void vakitGirinceBildirimGelirVeSonrakiKurulur() {
        AlarmScheduler.schedule(app);
        fire();
        Notification n = lastNotification();
        assertNotNull("bildirim gösterilmeli", n);
        String title = n.extras.getString(Notification.EXTRA_TITLE);
        System.out.println("Bildirim: " + title + " / " + n.extras.getCharSequence(Notification.EXTRA_TEXT));
        assertEquals("Öğle vakti girdi", title);
        assertEquals(Notifier.CHANNEL_ID, n.getChannelId());
        assertEquals(today()[PrayerCalc.IKINDI], alarms.peekNextScheduledAlarm().getTriggerAtMs());
    }

    @Test
    public void onceHatirlatmaCalisir() {
        Prefs.setRemindBefore(app, 15);
        AlarmScheduler.schedule(app);
        assertEquals(today()[PrayerCalc.OGLE] - 15 * 60000L,
                alarms.peekNextScheduledAlarm().getTriggerAtMs());
        fire();
        assertEquals("Öğle vaktine 15 dakika kaldı",
                lastNotification().extras.getString(Notification.EXTRA_TITLE));
    }

    @Test
    public void ezaniKapatilanVakitteBildirimYokAmaAlarmDevamEder() {
        Prefs.setAdhanOn(app, PrayerCalc.OGLE, false);
        AlarmScheduler.schedule(app);
        fire(); // öğle
        assertNull(lastNotification());
        assertNotNull(alarms.peekNextScheduledAlarm());
        fire(); // ikindi açık kaldı
        assertEquals("İkindi vakti girdi", lastNotification().extras.getString(Notification.EXTRA_TITLE));
    }

    @Test
    public void ezanDosyasiSeciliyseEzanCalarBildirimSesiCalmaz() {
        Prefs.setAdhanSound(app, "content://deneme/ezan.mp3", "ezan.mp3");
        AlarmScheduler.schedule(app);
        fire();
        Intent started = shadowOf(app).getNextStartedService();
        assertNotNull("ezan servisi başlamalı", started);
        assertEquals(AdhanService.ACTION_PLAY, started.getAction());
        assertEquals("Öğle vakti girdi", started.getStringExtra(AdhanService.EXTRA_TITLE));
        assertNull("ses kanallı bildirim gösterilmemeli", lastNotification());
    }

    @Test
    public void telefonSessizdeyseEzanCalmazSadeceBildirimGelir() {
        Prefs.setAdhanSound(app, "content://deneme/ezan.mp3", "ezan.mp3");
        ((AudioManager) app.getSystemService(Context.AUDIO_SERVICE))
                .setRingerMode(AudioManager.RINGER_MODE_SILENT);
        AlarmScheduler.schedule(app);
        fire();
        assertNull(shadowOf(app).getNextStartedService());
        assertEquals("Öğle vakti girdi", lastNotification().extras.getString(Notification.EXTRA_TITLE));

        // Kullanıcı "sessizdeyken de okunsun" derse ezan çalar.
        Prefs.setQuietWhenSilent(app, false);
        nm.cancelAll();
        fire();
        assertNotNull(shadowOf(app).getNextStartedService());
    }

    @Test
    public void imsakBildirimiSabahNamaziniSoyler() {
        Clock.fixedNow = TestUtil.istanbul(2026, 10, 15, 4, 0);
        AlarmScheduler.schedule(app);
        fire();
        String text = lastNotification().extras.getCharSequence(Notification.EXTRA_TEXT).toString();
        assertTrue(text, text.startsWith("Sabah namazının vakti başladı"));
    }

    @Test
    public void ezanServisiDosyaYoksaSesliBildirimeDoner() {
        Intent i = new Intent(app, AdhanService.class).setAction(AdhanService.ACTION_PLAY)
                .putExtra(AdhanService.EXTRA_TITLE, "Akşam vakti girdi")
                .putExtra(AdhanService.EXTRA_TEXT, "Akşam namazı vakti: 18:00");
        AdhanService svc = Robolectric.buildService(AdhanService.class, i).create()
                .startCommand(0, 1).get();
        assertTrue(shadowOf(svc).isStoppedBySelf());
        assertFalse(AdhanService.playing);
        // Sessiz "ezan" bildirimi kalmaz; onun yerine sesli normal vakit bildirimi gösterilir.
        assertTrue(shadowOf(nm).getNotification(AdhanService.NOTIFICATION_ID) == null);
        Notification n = shadowOf(nm).getNotification(Notifier.NOTIFICATION_ID);
        assertNotNull(n);
        assertEquals("Akşam vakti girdi", n.extras.getString(Notification.EXTRA_TITLE));
        assertEquals(Notifier.CHANNEL_ID, n.getChannelId());
    }

    @Test
    public void gunesVaktindeBildirimYapilmaz() {
        Clock.fixedNow = TestUtil.istanbul(2026, 10, 15, 4, 0);
        AlarmScheduler.schedule(app);
        fire(); // imsak
        assertEquals("İmsak vakti girdi", lastNotification().extras.getString(Notification.EXTRA_TITLE));
        nm.cancelAll();
        fire(); // güneş
        assertNull(lastNotification());
    }

    @Test
    public void gecKalanAlarmIcinBildirimYapilmaz() {
        AlarmScheduler.schedule(app);
        ShadowAlarmManager.ScheduledAlarm a = alarms.peekNextScheduledAlarm();
        Intent i = shadowOf(a.operation).getSavedIntent();
        Clock.fixedNow = a.getTriggerAtMs() + 30 * 60000L; // telefon yarım saat kapalı kaldı
        new AlarmReceiver().onReceive(app, i);
        assertNull(lastNotification());
    }

    @Test
    public void telefonYenidenAcilincaAlarmYenidenKurulur() {
        assertNull(alarms.peekNextScheduledAlarm());
        new BootReceiver().onReceive(app, new Intent(Intent.ACTION_BOOT_COMPLETED));
        assertEquals(today()[PrayerCalc.OGLE], alarms.peekNextScheduledAlarm().getTriggerAtMs());
    }

    @Test
    public void yatsidanSonraYarininImsakiKurulur() {
        Clock.fixedNow = TestUtil.istanbul(2026, 10, 15, 23, 0);
        AlarmScheduler.schedule(app);
        long tomorrowImsak = Times.forDay(app, Clock.now(), 1)[PrayerCalc.IMSAK];
        assertEquals(tomorrowImsak, alarms.peekNextScheduledAlarm().getTriggerAtMs());
    }

    @Test
    public void hazirEzanSesiHerZamanOkunabilir() {
        Prefs.setAdhanSound(app, "android.resource://tr.kolay.namazvakti/raw/ezan_ornek", "Hazır ezan");
        assertTrue(AdhanPage.soundFileReadable(app));
    }

    @Test
    public void kesinAlarmIzniVerilinceAlarmYenidenKurulur() {
        Intent i = new Intent("android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")
                .setPackage(app.getPackageName());
        assertTrue("izin değişikliği dinlenmeli",
                !app.getPackageManager().queryBroadcastReceivers(i, 0).isEmpty());
        new BootReceiver().onReceive(app, i);
        assertEquals(today()[PrayerCalc.OGLE], alarms.peekNextScheduledAlarm().getTriggerAtMs());
    }

    @Test
    public void ilkKurulumdaHazirEzanSecilidir() {
        app.getSharedPreferences("ayarlar", Context.MODE_PRIVATE).edit().remove("adhanUri").apply();
        String uri = Prefs.adhanUri(app);
        assertEquals("android.resource://tr.kolay.namazvakti/raw/ezan_1", uri);
        assertEquals("Ezan 1 (30 sn)", Prefs.adhanName(app));
        assertEquals(3, Ezanlar.mevcut(app).size());
        AlarmScheduler.schedule(app);
        fire();
        Intent started = shadowOf(app).getNextStartedService();
        assertNotNull("varsayılan ezan çalmalı", started);
        assertEquals(AdhanService.ACTION_PLAY, started.getAction());
        // "Telefonun bildirim sesi" seçilince ezan değil bildirim sesi çalar
        Prefs.clearAdhanSound(app);
        assertNull(Prefs.adhanUri(app));
    }

    /** 9 hazır bildirim sesi: dosyalar var; seçilince kanal sessizdir ve sesi uygulama çalar. */
    @Test
    public void hazirBildirimSesleriUygulamaTarafindanCalinir() {
        String[] adlar = {"Zil", "Üç nota", "Damla", "Kuş cıvıltısı", "Rüzgâr çanı", "Arp", "Kristal",
                "Guguk kuşu", "Bülbül"};
        assertEquals(9, Bildirimler.LISTE.length);
        for (int i = 0; i < adlar.length; i++) {
            assertEquals(adlar[i], Bildirimler.LISTE[i].ad);
            assertEquals(i + 1, Bildirimler.LISTE[i].no);
            assertTrue(Bildirimler.LISTE[i].dosya + " kaydı yok", Bildirimler.kaynak(app, Bildirimler.LISTE[i]) != 0);
        }
        // Varsayılan: telefonun kendi sesi, kanalın sesiyle
        assertNull(Bildirimler.secili(app));
        assertEquals(Notifier.CHANNEL_ID, Notifier.channelId(app));
        Notifier.ensureChannel(app);
        assertNotNull(nm.getNotificationChannel("vakit").getSound());

        // Eski sürümden kalan sesli kanal silinmeli
        nm.createNotificationChannel(new android.app.NotificationChannel("vakit_2", "eski",
                NotificationManager.IMPORTANCE_HIGH));
        for (Bildirimler.Ses ses : Bildirimler.LISTE) {
            Prefs.clearAdhanSound(app);
            Prefs.setNotifSound(app, ses.no);
            Notifier.sonCalinan = null;
            Notifier.show(app, "Öğle vakti girdi", "Öğle namazı vakti: 12:39");
            Notification n = lastNotification();
            assertNotNull(n);
            assertEquals(Notifier.CHANNEL_HAZIR, n.getChannelId());
            assertNull("hazır ses kanalı sessiz olmalı", nm.getNotificationChannel(Notifier.CHANNEL_HAZIR).getSound());
            assertEquals(ses.ad + " çalınmalı", ses, Notifier.sonCalinan);
        }
        assertNull("eski kanal silinmeli", nm.getNotificationChannel("vakit_2"));
        // Vakit alarmı da seçili sesi çalar
        Prefs.setNotifSound(app, 4);
        Notifier.sonCalinan = null;
        AlarmScheduler.schedule(app);
        fire();
        assertEquals(Notifier.CHANNEL_HAZIR, lastNotification().getChannelId());
        assertEquals("Kuş cıvıltısı", Notifier.sonCalinan.ad);
        // Telefon sessizdeyken hazır ses çalınmaz (bildirim yine gelir)
        android.media.AudioManager am = (android.media.AudioManager) app.getSystemService(android.content.Context.AUDIO_SERVICE);
        am.setRingerMode(android.media.AudioManager.RINGER_MODE_VIBRATE);
        Notifier.sonCalinan = null;
        Notifier.show(app, "x", "y");
        assertNull(Notifier.sonCalinan);
        am.setRingerMode(android.media.AudioManager.RINGER_MODE_NORMAL);
        // Telefonun kendi sesine dönülürse sesli kanal
        Prefs.setNotifSound(app, 0);
        Notifier.sonCalinan = null;
        Notifier.show(app, "x", "y");
        assertEquals("vakit", lastNotification().getChannelId());
        assertNull(Notifier.sonCalinan);
    }

    /** 3.1'de "Çan" (1) seçiliyse, güncellemeden sonra aynı ses "Zil" adıyla seçili kalır. */
    @Test
    public void eskiCanSecimiZilOlarakSurer() {
        Prefs.clearAdhanSound(app);
        Prefs.setNotifSound(app, 1);
        assertEquals("Zil", Bildirimler.secili(app).ad);
        Notifier.show(app, "Öğle vakti girdi", "Öğle namazı vakti: 12:39");
        assertEquals(Notifier.CHANNEL_HAZIR, lastNotification().getChannelId());
        for (android.app.NotificationChannel ch : nm.getNotificationChannels()) {
            assertFalse("kanal adında 'Çan' geçmemeli: " + ch.getName(), String.valueOf(ch.getName()).contains("Çan"));
        }
    }

    /** Ezan sayfasındaki düğmeler: seçince ezan kapanır, o bildirim sesi seçili olur ve sesi çalar. */
    @Test
    public void ezanSayfasindanBildirimSesiSecilir() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        a.findViewById(R.id.tab_adhan).performClick();
        AdhanPage page = (AdhanPage) a.page(MainActivity.ADHAN);
        app.getSharedPreferences("ayarlar", Context.MODE_PRIVATE).edit().remove("adhanUri").apply();
        page.refresh();
        assertNotNull("başta ezan seçili", Prefs.adhanUri(app));
        android.widget.LinearLayout box = (android.widget.LinearLayout) a.findViewById(R.id.notif_sounds);
        assertEquals(9, box.getChildCount());
        assertEquals("Bildirim 9: Bülbül", ((android.widget.Button) box.getChildAt(8)).getText().toString());
        assertEquals("Bildirim 4: Kuş cıvıltısı", ((android.widget.Button) box.getChildAt(3)).getText().toString());
        assertEquals("Bildirim 7: Kristal", ((android.widget.Button) box.getChildAt(6)).getText().toString());
        assertEquals("Bildirim 1: Zil", ((android.widget.Button) box.getChildAt(0)).getText().toString());
        assertEquals("Bildirim 2: Üç nota", ((android.widget.Button) box.getChildAt(1)).getText().toString());
        assertEquals("Bildirim 3: Damla", ((android.widget.Button) box.getChildAt(2)).getText().toString());
        box.getChildAt(0).performClick();
        assertNull("bildirim sesi seçilince ezan çalmaz", Prefs.adhanUri(app));
        assertEquals(1, Prefs.notifSound(app)); // kalıcı numara
        assertEquals("✔ Bildirim 1: Zil", ((android.widget.Button) box.getChildAt(0)).getText().toString());
        assertEquals("Bildirim 2: Üç nota", ((android.widget.Button) box.getChildAt(1)).getText().toString());
        String state = ((android.widget.TextView) a.findViewById(R.id.sound_state)).getText().toString();
        assertTrue(state, state.contains("Zil"));
        box.getChildAt(1).performClick();
        assertEquals(2, Prefs.notifSound(app));
        box.getChildAt(2).performClick();
        assertEquals(3, Prefs.notifSound(app));
        box.getChildAt(3).performClick();
        assertEquals(4, Prefs.notifSound(app));
        // Telefonun kendi sesi
        a.findViewById(R.id.btn_default_sound).performClick();
        assertEquals(0, Prefs.notifSound(app));
        state = ((android.widget.TextView) a.findViewById(R.id.sound_state)).getText().toString();
        assertTrue(state, state.contains("Telefonun bildirim sesi"));
        // Bir ezan seçilince bildirim sesi seçimi geçersiz olur
        android.widget.LinearLayout ezans = (android.widget.LinearLayout) a.findViewById(R.id.builtin_sounds);
        ezans.getChildAt(2).performClick();
        assertEquals("android.resource://tr.kolay.namazvakti/raw/ezan_3", Prefs.adhanUri(app));
    }
}
