package tr.kolay.namazvakti;

import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Context;
import android.view.View;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.SensorEventBuilder;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSensor;

/**
 * Google Play mağaza sayfası için ekran görüntüleri: 1080 x 2340 piksel (oran 2,17; Play en fazla 2,3 kabul eder).
 * Dosyalar "play-" önekiyle yazılır; tools/play_gorselleri_uret.py bunları docs/play/ klasörüne hazırlar.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w360dp-h780dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class PlayScreenshotsTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        Clock.fixedNow = TestUtil.istanbul(2026, 12, 10, 12, 20);
        TestUtil.setCity(app, "İstanbul");
        Prefs.setAskedFirstRun(app);
        Prefs.setZikirTarget(app, 33);
        Prefs.setZikirCount(app, 21);
    }

    @After
    public void tearDown() { Clock.fixedNow = 0; }

    private MainActivity start() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        return a;
    }

    private void menu(MainActivity a, int id) {
        a.findViewById(R.id.tab_menu).performClick();
        a.findViewById(id).performClick();
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void magazaEkranGoruntuleri() throws Exception {
        MainActivity a = start();
        TestUtil.screenshot(a, "play-1-ana-sayfa");
        a.findViewById(R.id.tab_adhan).performClick();
        TestUtil.screenshot(a, "play-3-ezan");
        // Aşağı kaydırılmış hâli: ezan ve bildirim sesi seçenekleri
        android.widget.ScrollView sv = (android.widget.ScrollView) a.findViewById(R.id.adhan_page)
                .findViewById(R.id.adhan_rows).getParent().getParent();
        View title = a.findViewById(R.id.notif_title);
        TestUtil.layout(a);
        sv.scrollTo(0, ((View) title.getParent()).getTop() + title.getTop() - 460);
        TestUtil.screenshot(a, "play-3b-ezan-bildirim-sesleri");
        sv.scrollTo(0, 0);
        a.findViewById(R.id.tab_days).performClick();
        TestUtil.screenshot(a, "play-4-dini-gunler");
        a.findViewById(R.id.tab_duas).performClick();
        TestUtil.screenshot(a, "play-5-dualar");
        menu(a, R.id.menu_esma);
        TestUtil.screenshot(a, "play-6-esmaul-husna");
        menu(a, R.id.menu_zikir);
        TestUtil.screenshot(a, "play-7-zikirmatik");
    }

    @Test
    public void kibleEkranGoruntusu() throws Exception {
        SensorManager sm = (SensorManager) app.getSystemService(Context.SENSOR_SERVICE);
        Sensor rv = ShadowSensor.newInstance(Sensor.TYPE_ROTATION_VECTOR);
        shadowOf(sm).addSensor(rv);
        MainActivity a = start();
        a.findViewById(R.id.tab_qibla).performClick();
        QiblaPage page = (QiblaPage) a.page(MainActivity.QIBLA);
        // Telefon Kıble yönüne (İstanbul ~152°) yakın dönük: z ekseni etrafında dönüş.
        double h = Math.toRadians(-(151.6 - 5.8));
        page.onSensorChanged(SensorEventBuilder.newBuilder().setSensor(rv)
                .setValues(new float[] {0f, 0f, (float) Math.sin(h / 2), (float) Math.cos(h / 2)}).build());
        TestUtil.screenshot(a, "play-2-kible");
    }
}
