package tr.kolay.namazvakti;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.widget.EditText;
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

/** Kaza Namazı Takibi, Zekât Hesaplama ve En Yakın Cami yenilikleri. */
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

    // ---- Zekât ----

    @Test
    public void zekatHesabiDiyanetOlcusuyle() {
        // Gram altın 3000 TL ise nisap 80,18 × 3000 = 240.540 TL.
        double[] r = ZekatPage.hesapla(3000, 300000, 20000);
        assertEquals(280000, r[0], 0.001);
        assertEquals(240540, r[1], 0.001);
        assertEquals(7000, r[2], 0.001); // kırkta bir
        // Nisabın altında: zekât yok
        assertEquals(0, ZekatPage.hesapla(3000, 240000, 0)[2], 0);
        // Fiyat girilmemiş: zekât yok
        assertEquals(0, ZekatPage.hesapla(0, 1000000, 0)[2], 0);
        // Borç varlıktan çoksa net 0
        assertEquals(0, ZekatPage.hesapla(3000, 1000, 5000)[0], 0);
    }

    @Test
    public void sayiYazimlari() {
        assertEquals(1234.5, ZekatPage.sayi("1.234,5"), 1e-9);
        assertEquals(1234.5, ZekatPage.sayi("1234.5"), 1e-9);
        assertEquals(1234.5, ZekatPage.sayi("1234,5"), 1e-9);
        assertEquals(300000, ZekatPage.sayi("300.000"), 1e-9);
        assertEquals(1500000, ZekatPage.sayi("1.500.000"), 1e-9);
        assertEquals(0, ZekatPage.sayi(""), 0);
        assertEquals(0, ZekatPage.sayi("abc"), 0);
        assertEquals(0, ZekatPage.sayi("-5"), 0);
    }

    @Test
    public void zekatSayfasi() throws Exception {
        MainActivity a = ac(R.id.menu_zekat, MainActivity.ZEKAT);
        TextView sonuc = (TextView) a.findViewById(R.id.zekat_sonuc);
        assertTrue(sonuc.getText().toString().contains("gram altın"));
        android.view.View list = a.findViewById(R.id.zekat_list);
        ((EditText) list.findViewWithTag("zkGram")).setText("3000");
        ((EditText) list.findViewWithTag("zkNakit")).setText("300.000");
        ((EditText) list.findViewWithTag("zkBorc")).setText("20000");
        assertTrue(sonuc.getText().toString(), sonuc.getText().toString().contains("7.000,00 TL"));
        TestUtil.screenshot(a, "27-zekat");
    }

    // ---- Kaza ----

    @Test
    public void kazaSayaci() throws Exception {
        MainActivity a = ac(R.id.menu_kaza, MainActivity.KAZA);
        android.view.View list = a.findViewById(R.id.kaza_list);
        TextView toplam = (TextView) a.findViewById(R.id.kaza_toplam);
        assertTrue(toplam.getText().toString().contains("kayıtlı değil"));
        list.findViewWithTag("kaza_arti_0").performClick();
        list.findViewWithTag("kaza_arti_0").performClick();
        list.findViewWithTag("kaza_eksi_0").performClick();
        assertEquals(1, KazaPage.sayi(a, 0));
        KazaPage.topluEkle(a, 365);
        assertEquals(366, KazaPage.sayi(a, 0));
        assertEquals(365, KazaPage.sayi(a, 5));
        assertEquals(366 + 365 * 5, KazaPage.toplam(a));
        // 0'ın altına inmez
        for (int i = 0; i < 400; i++) KazaPage.degistir(a, 5, -1);
        assertEquals(0, KazaPage.sayi(a, 5));
        a.recreate();
        assertEquals(366, KazaPage.sayi(app, 0));
        KazaPage.ayarla(app, 5, 365);
        TestUtil.screenshot(ac(R.id.menu_kaza, MainActivity.KAZA), "26-kaza");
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
