package tr.kolay.namazvakti;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.TextView;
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

/** Namaz Nasıl Kılınır: hareketler (erkek/kadın), beş vakit ve rekât rekât anlatım. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class NamazTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        TestUtil.setCity(app, "Ankara");
        Clock.fixedNow = TestUtil.istanbul(2026, 10, 15, 12, 0);
        NamazPage.erkek = true;
    }

    @After
    public void tearDown() { Clock.fixedNow = 0; NamazPage.erkek = true; }

    private static int rekat(NamazRehberi.Vakit v) {
        int t = 0;
        for (NamazRehberi.Kisim k : v.kisimlar) t += k.rekat;
        return t;
    }

    @Test
    public void rekatSayilariDiyanetIleAyni() {
        NamazRehberi.Vakit[] v = NamazRehberi.VAKITLER;
        assertEquals(6, v.length);
        int[] beklenen = {4, 10, 8, 5, 10, 3};
        for (int i = 0; i < v.length; i++) {
            assertEquals(v[i].ad, beklenen[i], rekat(v[i]));
            for (NamazRehberi.Kisim k : v[i].kisimlar) {
                assertEquals(k.ad, k.rekat, NamazRehberi.rekatlar(k, true).size());
            }
        }
    }

    @Test
    public void rekatlardaOkunanlarDogru() {
        // Öğlenin ilk sünneti (müekked): 2. oturuşta yalnız Ettehiyyâtü, 3. rekât Sübhâneke'siz.
        List<String> m = NamazRehberi.rekatlar(NamazRehberi.VAKITLER[1].kisimlar[0], true);
        assertTrue(m.get(1).contains("sadece Ettehiyyâtü"));
        assertTrue(m.get(2).startsWith("Ayakta sırasıyla Besmele, Fâtiha ve bir sûre"));
        // İkindinin sünneti (gayr-i müekked): Salli-Bârik ve 3. rekâtta Sübhâneke.
        List<String> g = NamazRehberi.rekatlar(NamazRehberi.VAKITLER[2].kisimlar[0], true);
        assertTrue(g.get(1).contains("Ettehiyyâtü, Allâhümme Salli ve Allâhümme Bârik"));
        assertTrue(g.get(2).startsWith("Ayakta sırasıyla Sübhâneke"));
        // Farzın 3. ve 4. rekâtı yalnız Fâtiha; erkek için ikamet, kadın için yok.
        NamazRehberi.Kisim farz = NamazRehberi.VAKITLER[1].kisimlar[1];
        List<String> f = NamazRehberi.rekatlar(farz, true);
        assertTrue(f.get(0).startsWith("İkamet getirilir."));
        assertTrue(f.get(2).startsWith("Ayakta Besmele ile Fâtiha okunur (sûre okunmaz)"));
        assertTrue(f.get(3).contains("Rabbenâ Âtinâ ve Rabbenâğfirlî"));
        assertFalse(NamazRehberi.rekatlar(farz, false).get(0).contains("İkamet"));
        // Vitir: 3. rekâtta Kunut; yatsı ve vitir niyetinde "bu gecenin".
        List<String> vt = NamazRehberi.rekatlar(NamazRehberi.VAKITLER[5].kisimlar[0], true);
        assertTrue(vt.get(2).contains("Kunut"));
        assertTrue(vt.get(0).contains("bu gecenin vitir namazını"));
        assertTrue(NamazRehberi.VAKITLER[4].kisimlar[1].niyet.contains("bu gecenin yatsı namazının farzını"));
        assertTrue(NamazRehberi.VAKITLER[0].kisimlar[0].niyet.contains("bugünkü sabah namazının sünnetini"));
    }

    @Test
    public void menudenAcilirErkekKadinDegisir() throws Exception {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        a.findViewById(R.id.tab_menu).performClick();
        a.findViewById(R.id.menu_namaz).performClick();
        assertEquals(MainActivity.NAMAZ, a.currentTab());
        ShadowLooper.idleMainLooper();
        LinearLayout list = (LinearLayout) a.findViewById(R.id.namaz_list);
        // başlık + 7 hareket + başlık + ipucu + 6 vakit + dualar bağlantısı
        assertEquals(1 + 7 + 1 + 1 + 6 + 1, list.getChildCount());
        TextView ilk = (TextView) list.getChildAt(2).findViewById(R.id.adim_metin);
        assertTrue(ilk.getText().toString().contains("göbeğin altında"));
        TestUtil.screenshot(a, "19-namaz-erkek");

        a.findViewById(R.id.namaz_kadin).performClick();
        assertFalse(NamazPage.erkek);
        assertTrue(ilk.getText().toString().contains("göğüs üzerinde"));
        TestUtil.screenshot(a, "20-namaz-kadin");

        list.getChildAt(1 + 7 + 2 + 1).performClick(); // Öğle
        Intent it = shadowOf(a).getNextStartedActivity();
        assertEquals(1, it.getIntExtra(NamazVakitActivity.EXTRA_VAKIT, -1));
        assertFalse(it.getBooleanExtra(NamazVakitActivity.EXTRA_ERKEK, true));

        a.findViewById(R.id.namaz_dualar).performClick();
        assertEquals(MainActivity.DUAS, a.currentTab());
    }

    @Test
    public void vakitSayfasiRekatRekatGosterir() throws Exception {
        Intent it = new Intent(app, NamazVakitActivity.class)
                .putExtra(NamazVakitActivity.EXTRA_VAKIT, 1).putExtra(NamazVakitActivity.EXTRA_ERKEK, true);
        NamazVakitActivity s = Robolectric.buildActivity(NamazVakitActivity.class, it).setup().get();
        LinearLayout list = (LinearLayout) s.findViewById(R.id.namaz_list);
        int kart = 0;
        for (int i = 0; i < list.getChildCount(); i++) {
            if (list.getChildAt(i).findViewById(R.id.adim_baslik) != null) kart++;
        }
        assertEquals(10, kart);
        TestUtil.screenshot(s, "21-namaz-ogle");
    }
}
