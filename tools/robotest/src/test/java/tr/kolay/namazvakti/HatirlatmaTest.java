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
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlarmManager;
import org.robolectric.shadows.ShadowLooper;

/** Hatırlatmalar (Cuma, sahur, oruç, dini günler, teheccüd) ve Paylaş düğmeleri. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class HatirlatmaTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        TestUtil.setCity(app, "Ankara");
        shadowOf(app.getSystemService(NotificationManager.class)).setNotificationsEnabled(true);
    }

    @After
    public void tearDown() { Clock.fixedNow = 0; }

    private long gun(int y, int m, int d) { return TestUtil.istanbul(y, m, d, 0, 30); }

    @Test
    public void cumaOgledenBirSaatOnce() {
        long now = gun(2026, 12, 25); // Cuma
        Hatirlatmalar.Olay o = Hatirlatmalar.olay(app, now, 0, Hatirlatmalar.CUMA);
        assertNotNull(o);
        long ogle = Times.forDay(app, now, 0)[PrayerCalc.OGLE];
        assertEquals(ogle - 60 * 60000L, o.zaman);
        assertEquals("Bugün Cuma", o.baslik);
        assertTrue(o.metin, o.metin.contains(Times.hhmm(app, ogle)));
        assertNull(Hatirlatmalar.olay(app, gun(2026, 12, 24), 0, Hatirlatmalar.CUMA)); // Perşembe
    }

    @Test
    public void sahurYalnizcaRamazanda() {
        long now = gun(2027, 2, 10); // 3 Ramazan 1448
        Hatirlatmalar.Olay o = Hatirlatmalar.olay(app, now, 0, Hatirlatmalar.SAHUR);
        assertNotNull(o);
        assertEquals(Times.forDay(app, now, 0)[PrayerCalc.IMSAK] - 45 * 60000L, o.zaman);
        assertNull(Hatirlatmalar.olay(app, gun(2027, 1, 20), 0, Hatirlatmalar.SAHUR));
        assertNull(Hatirlatmalar.olay(app, gun(2027, 3, 9), 0, Hatirlatmalar.SAHUR)); // bayram
    }

    @Test
    public void pazartesiPersembeOrucu() {
        Hatirlatmalar.Olay o = Hatirlatmalar.olay(app, gun(2026, 12, 27), 0, Hatirlatmalar.ORUC); // Pazar
        assertNotNull(o);
        assertEquals("Yarın Pazartesi", o.baslik);
        assertEquals(Times.forDay(app, gun(2026, 12, 27), 0)[PrayerCalc.AKSAM], o.zaman);
        assertEquals("Yarın Perşembe",
                Hatirlatmalar.olay(app, gun(2026, 12, 30), 0, Hatirlatmalar.ORUC).baslik); // Çarşamba
        assertNull(Hatirlatmalar.olay(app, gun(2026, 12, 26), 0, Hatirlatmalar.ORUC)); // Cumartesi
        assertNull("Ramazan'da gelmez", Hatirlatmalar.olay(app, gun(2027, 2, 7), 0, Hatirlatmalar.ORUC));
        assertNull("Kurban Bayramı'nda oruç haram", Hatirlatmalar.olay(app, gun(2027, 5, 16), 0, Hatirlatmalar.ORUC));
        assertTrue(Hatirlatmalar.orucHaram(2027, 3, 9));
        assertFalse(Hatirlatmalar.orucHaram(2027, 3, 10)); // Ramazan Bayramı 2. günü
        assertTrue(Hatirlatmalar.orucHaram(2027, 5, 19)); // Kurban 4. günü
    }

    @Test
    public void kandilVeBayram() {
        long now = gun(2026, 12, 10);
        Hatirlatmalar.Olay o = Hatirlatmalar.olay(app, now, 0, Hatirlatmalar.DINI_GUN);
        assertNotNull(o);
        assertEquals("Bu akşam Regaib Kandili", o.baslik);
        assertEquals(Times.forDay(app, now, 0)[PrayerCalc.OGLE], o.zaman);
        Hatirlatmalar.Olay b = Hatirlatmalar.olay(app, gun(2027, 3, 8), 0, Hatirlatmalar.DINI_GUN);
        assertNotNull(b);
        assertEquals("Yarın: Ramazan Bayramı", b.baslik);
        assertNull(Hatirlatmalar.olay(app, gun(2026, 12, 20), 0, Hatirlatmalar.DINI_GUN));
    }

    @Test
    public void teheccudGeceninSonUcteBiri() {
        long now = gun(2026, 12, 20);
        Hatirlatmalar.Olay o = Hatirlatmalar.olay(app, now, 0, Hatirlatmalar.TEHECCUD);
        long aksam = Times.forDay(app, now, 0)[PrayerCalc.AKSAM];
        long imsak = Times.forDay(app, now, 1)[PrayerCalc.IMSAK];
        assertEquals(imsak - (imsak - aksam) / 3, o.zaman);
        assertTrue(o.zaman > aksam && o.zaman < imsak);
    }

    @Test
    public void kapaliHatirlatmaKurulmaz() {
        long now = TestUtil.istanbul(2026, 12, 25, 8, 0);
        assertEquals(Hatirlatmalar.CUMA, Hatirlatmalar.sonraki(app, now).tur);
        Hatirlatmalar.ayarla(app, Hatirlatmalar.CUMA, false);
        Hatirlatmalar.Olay o = Hatirlatmalar.sonraki(app, now);
        assertTrue(o == null || o.tur != Hatirlatmalar.CUMA || o.zaman > now + 86400000L);
    }

    @Test
    public void alarmKurulurVeBildirimGelir() {
        Clock.fixedNow = TestUtil.istanbul(2026, 12, 25, 8, 0);
        AlarmScheduler.schedule(app);
        ShadowAlarmManager sam = shadowOf((AlarmManager) app.getSystemService(Context.ALARM_SERVICE));
        Intent kurulan = null;
        for (ShadowAlarmManager.ScheduledAlarm al : sam.getScheduledAlarms()) {
            Intent i = shadowOf(al.operation).getSavedIntent();
            if (AlarmScheduler.ACTION_HATIRLAT.equals(i.getAction())) kurulan = i;
        }
        assertNotNull("hatırlatma alarmı kurulmalı", kurulan);
        assertEquals("Bugün Cuma", kurulan.getStringExtra(AlarmScheduler.EXTRA_BASLIK));
        // Alarm çalınca bildirim (vakit bildiriminden ayrı numarayla) gelir
        Clock.fixedNow = kurulan.getLongExtra(AlarmScheduler.EXTRA_TIME, 0) + 1000;
        new AlarmReceiver().onReceive(app, kurulan);
        Notification n = shadowOf(app.getSystemService(NotificationManager.class))
                .getNotification(Notifier.HATIRLATMA_ID);
        assertNotNull(n);
        assertEquals("Bugün Cuma", n.extras.getString(Notification.EXTRA_TITLE));
    }

    private MainActivity menudenAc(int id) {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        a.findViewById(R.id.tab_menu).performClick();
        a.findViewById(id).performClick();
        ShadowLooper.idleMainLooper();
        return a;
    }

    @Test
    public void hatirlatmaSayfasi() throws Exception {
        Clock.fixedNow = TestUtil.istanbul(2026, 12, 23, 12, 0);
        MainActivity a = menudenAc(R.id.menu_hatirlatma);
        assertEquals(MainActivity.HATIRLATMA, a.currentTab());
        android.view.View list = a.findViewById(R.id.hatirlatma_list);
        android.widget.Button teh = (android.widget.Button) list.findViewWithTag("hatirlat_4");
        assertTrue(teh.getText().toString().contains("KAPALI"));
        teh.performClick();
        assertTrue(Hatirlatmalar.acik(app, Hatirlatmalar.TEHECCUD));
        assertTrue(teh.getText().toString().contains("AÇIK"));
        String s = ((android.widget.TextView) a.findViewById(R.id.hatirlatma_sonraki)).getText().toString();
        assertTrue(s, s.startsWith("Sıradaki: "));
        TestUtil.screenshot(a, "27-hatirlatmalar");
    }

    // ---- Paylaş ----

    private static String paylasilan(MainActivity a) {
        Intent secici = shadowOf(a).getNextStartedActivity();
        assertNotNull("paylaşma penceresi açılmalı", secici);
        assertEquals(Intent.ACTION_CHOOSER, secici.getAction());
        Intent send = secici.getParcelableExtra(Intent.EXTRA_INTENT);
        assertEquals(Intent.ACTION_SEND, send.getAction());
        return send.getStringExtra(Intent.EXTRA_TEXT);
    }

    @Test
    public void gununHadisiPaylasilir() {
        Clock.fixedNow = TestUtil.istanbul(2026, 12, 23, 12, 0);
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        a.findViewById(R.id.hadith_paylas).performClick();
        String t = paylasilan(a);
        assertTrue(t, t.startsWith("Günün Hadisi"));
        assertTrue(t, t.contains("Kaynak: "));
        assertTrue(t, t.endsWith("Namaz Vakitleri uygulamasından paylaşıldı"));
    }

    @Test
    public void uygulamaPaylasilir() {
        MainActivity a = menudenAc(R.id.menu_paylas);
        String t = paylasilan(a);
        assertTrue(t, t.contains("play.google.com/store/apps/details?id=tr.kolay.namazvakti"));
    }

    @Test
    public void ayetVeDuaMetni() {
        String t = KuranSureActivity.ayetMetni("Fâtiha", new Kuran.Ayet(2, "ar", "ok", "meal", ""));
        assertTrue(t, t.startsWith("Fâtiha Sûresi, 2. ayet"));
        assertTrue(t.contains("Meali: meal"));
        String d = DuasPage.duaMetni(Dualar.LISTE[0]);
        assertTrue(d, d.startsWith(Dualar.LISTE[0].ad));
        assertTrue(d.contains("Kaynak: "));
    }
}
