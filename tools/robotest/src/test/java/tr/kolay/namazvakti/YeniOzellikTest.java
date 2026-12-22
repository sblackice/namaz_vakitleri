package tr.kolay.namazvakti;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/** En Yakın Cami yenilikleri, ızgara menü ve tesbih görünümü. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class YeniOzellikTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        TestUtil.setCity(app, "Ankara");
        Clock.fixedNow = TestUtil.istanbul(2026, 10, 15, 12, 0);
    }

    @After
    public void tearDown() { Clock.fixedNow = 0; }

    private MainActivity ac(int menuId, int page) {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        a.findViewById(R.id.tab_menu).performClick();
        a.findViewById(menuId).performClick();
        assertEquals(page, a.currentTab());
        ShadowLooper.idleMainLooper();
        return a;
    }

    // ---- Tesbih ----

    @Test
    public void zikirmatikTesbihGorunumu() throws Exception {
        Prefs.setZikirCount(app, 31);
        MainActivity a = ac(R.id.menu_zikir, MainActivity.ZIKIR);
        android.view.View tesbih = a.findViewById(R.id.tesbih_view);
        assertEquals(android.view.View.GONE, tesbih.getVisibility());
        android.view.View gecis = ((android.view.View) a.findViewById(R.id.zikir_root).getParent())
                .findViewById(R.id.header_action);
        gecis.performClick();
        assertEquals(android.view.View.VISIBLE, tesbih.getVisibility());
        assertEquals(android.view.View.GONE, a.findViewById(R.id.zikir_view).getVisibility());
        assertTrue(ZikirPage.tesbihGorunumu(app));
        tesbih.performClick();
        assertEquals(32, Prefs.zikirCount(app));
        assertEquals(32, ((TesbihView) tesbih).count());
        android.widget.Button renk = (android.widget.Button) a.findViewById(R.id.tesbih_renk);
        assertEquals("Renk\nGül", renk.getText().toString());
        renk.performClick();
        assertEquals("Renk\nKehribar", renk.getText().toString());
        renk.performClick();
        renk.performClick();
        renk.performClick();
        renk.performClick();
        renk.performClick();
        assertEquals("Renk\nGül", renk.getText().toString());
        ShadowLooper.idleMainLooper(1000, java.util.concurrent.TimeUnit.MILLISECONDS);
        TestUtil.screenshot(a, "26-tesbih");
        // Sayaç görünümüne geri dönüş
        gecis.performClick();
        assertEquals(android.view.View.VISIBLE, a.findViewById(R.id.zikir_view).getVisibility());
        assertFalse(ZikirPage.tesbihGorunumu(app));
    }

    /** Tesbihi çekince boncuk sesi çıkar; sayaçta, ses kapalıyken ve telefon sessizdeyken çıkmaz. */
    @Test
    public void boncukSesi() {
        Prefs.setZikirCount(app, 0);
        MainActivity a = ac(R.id.menu_zikir, MainActivity.ZIKIR);
        BoncukSesi.sayac = 0;
        a.findViewById(R.id.zikir_view).performClick();
        assertEquals("sayaç görünümünde boncuk sesi yok", 0, BoncukSesi.sayac);
        ((android.view.View) a.findViewById(R.id.zikir_root).getParent())
                .findViewById(R.id.header_action).performClick();
        android.view.View tesbih = a.findViewById(R.id.tesbih_view);
        tesbih.performClick();
        assertEquals(1, BoncukSesi.sayac);
        float normal = BoncukSesi.sonPerde;
        a.findViewById(R.id.zikir_plus).performClick();
        a.findViewById(R.id.zikir_minus).performClick();
        assertEquals(3, BoncukSesi.sayac);
        // Durak boncuğu daha tok
        Prefs.setZikirCount(app, 32);
        Prefs.setZikirTarget(app, 100);
        tesbih.performClick();
        assertEquals(4, BoncukSesi.sayac);
        assertTrue(BoncukSesi.sonPerde < normal * 0.9f);
        // Telefon sessizde
        android.media.AudioManager am = (android.media.AudioManager) app.getSystemService(
                android.content.Context.AUDIO_SERVICE);
        am.setRingerMode(android.media.AudioManager.RINGER_MODE_SILENT);
        tesbih.performClick();
        assertEquals(4, BoncukSesi.sayac);
        am.setRingerMode(android.media.AudioManager.RINGER_MODE_NORMAL);
        // Düğmeyle kapatılır
        android.widget.Button ses = (android.widget.Button) a.findViewById(R.id.tesbih_ses);
        assertEquals("Ses\nAçık", ses.getText().toString());
        ses.performClick();
        assertEquals("Ses\nKapalı", ses.getText().toString());
        tesbih.performClick();
        assertEquals(4, BoncukSesi.sayac);
        ses.performClick();
        assertEquals("açılınca örnek çalar", 5, BoncukSesi.sayac);
    }

    /** Boncuklar ne dururken ne kayarken iç içe girer; çekerken araları açılır. */
    @Test
    public void boncuklarAyrik() throws Exception {
        TesbihView t = new TesbihView(Tema.baglam(app), null);
        for (int[] b : new int[][] {{752, 1100}, {720, 700}, {1000, 1700}, {600, 420}}) {
            t.layout(0, 0, b[0], b[1]);
            for (int yon = -1; yon <= 1; yon += 2) {
                for (int i = 0; i <= 20; i++) {
                    float enAz = t.enAzBosluk(yon * i / 20f);
                    assertTrue(b[0] + "x" + b[1] + " faz " + yon * i / 20f + ": " + enAz, enAz > 0.15f);
                }
            }
        }
        assertTrue("çekerken ara açılır", TesbihView.kayma(0.5f, 1) - TesbihView.kayma(0.5f, 0) > 0.5f);
        assertEquals(0f, TesbihView.kayma(0f, 0), 0f);
        assertEquals(0f, TesbihView.kayma(0f, 1), 0f);
    }

    @Test
    public void boncukBoyu() {
        assertTrue(TesbihView.olcek(0.4f) > TesbihView.olcek(0.95f));
        assertTrue(TesbihView.olcek(0f) >= 0.62f);
    }

    // ---- Cami ----

    @Test
    public void yurumeSuresiVeMesafe() {
        assertEquals("1,2 km uzakta · yürüyerek ~18 dk", CamiPage.mesafeYazisi(1200));
        assertEquals("350 m uzakta · yürüyerek ~5 dk", CamiPage.mesafeYazisi(350));
        assertEquals("7,5 km uzakta", CamiPage.mesafeYazisi(7500));
        assertEquals(1, CamiPage.yurumeDakika(5));
    }

    @Test
    public void aramaAlani() {
        assertEquals(5, CamiPage.sonrakiAlan(3));
        assertEquals(1, CamiPage.sonrakiAlan(25));
        assertEquals(3, CamiPage.gecerliAlan(7));
        assertEquals(2, CamiPage.alanlar(3).length);
        assertEquals(1, CamiPage.alanlar(25).length);
        assertEquals(25, CamiPage.alanlar(25)[0]);
    }

    @Test
    public void eksikCamiBaglantisi() {
        assertEquals("https://www.openstreetmap.org/note/new#map=18/39.92000/32.85000",
                CamiPage.eksikCamiUrl(39.92, 32.85));
    }

    @Test
    public void sonListeTelefondaSaklanir() {
        List<CamiPage.Cami> l = new ArrayList<CamiPage.Cami>();
        l.add(new CamiPage.Cami("Kocatepe Camii", 39.9167, 32.8605, 1500));
        l.add(new CamiPage.Cami("Hacı Bayram Camii", 39.9455, 32.8576, 1400));
        CamiPage.kaydet(app, l);
        // Hacı Bayram'ın yanındayken o başa geçmeli
        List<CamiPage.Cami> k = CamiPage.kayitliListe(app, 39.9450, 32.8576);
        assertNotNull(k);
        assertEquals(2, k.size());
        assertEquals("Hacı Bayram Camii", k.get(0).ad);
        assertTrue(k.get(0).metre < 100);
        // Konum yoksa kayıtlı mesafeler kullanılır
        assertEquals(1400, CamiPage.kayitliListe(app, Double.NaN, Double.NaN).get(0).metre);
        assertFalse(k.get(1).metre < 100);
    }
}
