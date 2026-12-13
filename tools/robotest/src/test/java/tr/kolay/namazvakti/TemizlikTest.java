package tr.kolay.namazvakti;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.widget.LinearLayout;
import android.widget.TextView;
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

/** Abdest ve Gusül, 32 Farz ve İmsakiye sayfaları. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TemizlikTest {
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

    @Test
    public void farzSayilariIlmihalIleAyni() {
        assertEquals(4, Temizlik.ABDEST_FARZLARI.length);
        assertEquals(3, Temizlik.GUSUL_FARZLARI.length);
        assertEquals(2, Temizlik.TEYEMMUM_FARZLARI.length);
        assertEquals(8, Temizlik.ABDEST.length);
        int[] beklenen = {6, 5, 6, 6, 4, 3, 2};
        for (int i = 0; i < beklenen.length; i++) {
            assertEquals(Farzlar.GRUPLAR[i].ad, beklenen[i], Farzlar.GRUPLAR[i].maddeler.length);
        }
        assertEquals(32, Farzlar.toplam());
    }

    @Test
    public void abdestSayfasiGorselliAcilir() throws Exception {
        MainActivity a = ac(R.id.menu_abdest, MainActivity.ABDEST);
        LinearLayout list = (LinearLayout) a.findViewById(R.id.abdest_list);
        // Abdest: başlık + farzlar + 8 adım; Gusül: başlık + 3 kart; Teyemmüm: başlık + 3 kart
        assertEquals(1 + 1 + 8 + 1 + 3 + 1 + 3, list.getChildCount());
        assertNotNull(((android.widget.ImageView) list.getChildAt(2).findViewById(R.id.adim_resim)).getDrawable());
        TestUtil.screenshot(a, "22-abdest");
    }

    @Test
    public void farzSayfasiAcilir() throws Exception {
        MainActivity a = ac(R.id.menu_farz, MainActivity.FARZ);
        LinearLayout list = (LinearLayout) a.findViewById(R.id.farz_list);
        assertEquals(7, list.getChildCount());
        TestUtil.screenshot(a, "23-32-farz");
    }

    @Test
    public void imsakiyeAylikVeRamazan() throws Exception {
        MainActivity a = ac(R.id.menu_imsakiye, MainActivity.IMSAKIYE);
        LinearLayout tablo = (LinearLayout) a.findViewById(R.id.imsakiye_tablo);
        assertEquals(1 + 31, tablo.getChildCount()); // Ekim 2026
        LinearLayout bas = (LinearLayout) tablo.getChildAt(0);
        assertEquals("Akşam", ((TextView) bas.getChildAt(6)).getText().toString());
        // 15 Ekim satırı ana ekrandaki vakitlerle aynı
        LinearLayout r = (LinearLayout) tablo.getChildAt(15);
        long[] v = Times.forDay(app, Clock.now(), 0);
        for (int i = 0; i < 6; i++) {
            assertEquals(Times.hhmm(app, v[i]), ((TextView) r.getChildAt(i + 2)).getText().toString());
        }
        assertEquals("15 Eki", ((TextView) r.getChildAt(1)).getText().toString());
        assertEquals("Per", ((TextView) r.getChildAt(0)).getText().toString());
        // Yazılar tek satır ve sütuna sığar (harfler birbirine girmez)
        TestUtil.layout(a);
        for (int i = 0; i < bas.getChildCount(); i++) {
            TextView c = (TextView) bas.getChildAt(i);
            float w = c.getPaint().measureText(c.getText().toString());
            assertTrue(c.getText() + " sığmalı", w <= c.getWidth() - c.getPaddingLeft() - c.getPaddingRight() + 1);
            assertEquals(1, c.getLineCount());
        }
        TestUtil.screenshot(a, "24-imsakiye");

        a.findViewById(R.id.imsakiye_sonraki).performClick();
        tablo = (LinearLayout) a.findViewById(R.id.imsakiye_tablo);
        assertEquals(1 + 30, tablo.getChildCount()); // Kasım
        a.findViewById(R.id.imsakiye_ramazan).performClick();
        tablo = (LinearLayout) a.findViewById(R.id.imsakiye_tablo);
        // Ramazan 1448: 8 Şubat - 8 Mart 2027 (Diyanet), 29 gün + Kadir Gecesi satırı (5 Mart)
        assertEquals(1 + 29 + 1, tablo.getChildCount());
        assertEquals("İftar", ((TextView) ((LinearLayout) tablo.getChildAt(0)).getChildAt(6)).getText().toString());
        assertTrue(((TextView) a.findViewById(R.id.imsakiye_baslik)).getText().toString().startsWith("Ramazan 1448"));
        assertEquals("8 Şub", ((TextView) ((LinearLayout) tablo.getChildAt(1)).getChildAt(1)).getText().toString());
        assertTrue(((TextView) tablo.getChildAt(26)).getText().toString().startsWith("Kadir Gecesi (5 Mart"));
        // DiniGunler'deki Kadir Gecesi tarihiyle aynı
        boolean bulundu = false;
        for (DiniGunler.Gun g : DiniGunler.LISTE) {
            if (g.tur == DiniGunler.KADIR && g.yil == 2027) { assertEquals(3, g.ay); assertEquals(5, g.gun); bulundu = true; }
        }
        assertTrue(bulundu);
        assertEquals("26", ((TextView) ((LinearLayout) tablo.getChildAt(27)).getChildAt(0)).getText().toString());
        TestUtil.screenshot(a, "25-imsakiye-ramazan");
        a.findViewById(R.id.imsakiye_onceki).performClick();
        tablo = (LinearLayout) a.findViewById(R.id.imsakiye_tablo);
        assertTrue(((TextView) a.findViewById(R.id.imsakiye_baslik)).getText().toString().startsWith("Ramazan 1447"));
        assertEquals(1 + 29 + 1, tablo.getChildCount()); // 19 Şubat - 19 Mart 2026, Kadir 16 Mart
        // Ramazan düğmesine yeniden basınca sıradaki Ramazan'a döner
        a.findViewById(R.id.imsakiye_ramazan).performClick();
        assertTrue(((TextView) a.findViewById(R.id.imsakiye_baslik)).getText().toString().startsWith("Ramazan 1448"));
    }

    @Test
    public void imsakiyeKonumYoksaSehirSectirir() {
        Prefs.sp(app).edit().clear().commit();
        MainActivity a = ac(R.id.menu_imsakiye, MainActivity.IMSAKIYE);
        LinearLayout list = (LinearLayout) a.findViewById(R.id.imsakiye_list);
        assertEquals(2, list.getChildCount());
    }
}
