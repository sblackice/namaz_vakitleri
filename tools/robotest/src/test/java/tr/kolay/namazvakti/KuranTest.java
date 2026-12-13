package tr.kolay.namazvakti;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Application;
import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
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

/** Kur'an-ı Kerim sayfası: 114 sûre, arama, sûre sayfası (Arapça, okunuş, meal). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h860dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class KuranTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        TestUtil.setCity(app, "Ankara");
        Clock.fixedNow = TestUtil.istanbul(2026, 10, 15, 12, 0);
    }

    @After
    public void tearDown() { Clock.fixedNow = 0; }

    @Test
    public void veriTamVeSirali() {
        List<Kuran.Sure> s = Kuran.sureler(app);
        assertEquals(114, s.size());
        int toplam = 0;
        for (int i = 0; i < s.size(); i++) {
            assertEquals(i + 1, s.get(i).no);
            List<Kuran.Ayet> a = Kuran.ayetler(app, s.get(i).no);
            assertEquals(s.get(i).ad, s.get(i).ayetSayisi, a.size());
            for (int k = 0; k < a.size(); k++) {
                assertEquals(k + 1, a.get(k).no);
                assertTrue(!a.get(k).arapca.isEmpty() && !a.get(k).okunus.isEmpty() && !a.get(k).meal.isEmpty());
            }
            toplam += a.size();
        }
        assertEquals(6236, toplam);
        assertEquals("Fâtiha", s.get(0).ad);
        assertEquals("Yâsîn", s.get(35).ad);
        assertEquals("Nâs", s.get(113).ad);
        assertTrue(Kuran.ayetler(app, 1).get(1).arapca.startsWith("ٱلْحَمْدُ"));
        assertTrue(Kuran.ayetler(app, 112).get(0).okunus.startsWith("ḳul hüve-llâhü eḥad"));
    }

    @Test
    public void menudenAcilirAramaVeSureSayfasi() throws Exception {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        a.findViewById(R.id.tab_menu).performClick();
        a.findViewById(R.id.menu_kuran).performClick();
        assertEquals(MainActivity.KURAN, a.currentTab());
        ShadowLooper.idleMainLooper();
        LinearLayout list = (LinearLayout) a.findViewById(R.id.kuran_list);
        assertEquals(114, list.getChildCount());
        TestUtil.screenshot(a, "17-kuran-sureler");

        ((EditText) a.findViewById(R.id.kuran_search)).setText("yasin");
        int visible = 0;
        for (int i = 0; i < 114; i++) if (list.getChildAt(i).getVisibility() == View.VISIBLE) visible++;
        assertEquals(1, visible);
        assertEquals(View.VISIBLE, list.getChildAt(35).getVisibility());

        list.getChildAt(35).performClick();
        Intent it = shadowOf(a).getNextStartedActivity();
        assertEquals(36, it.getIntExtra(KuranSureActivity.EXTRA_SURE, 0));

        a.onBackPressed();
        assertEquals(MainActivity.MENU, a.currentTab());
    }

    @Test
    public void sureSayfasiAyetleriGosterir() throws Exception {
        Intent it = new Intent(app, KuranSureActivity.class).putExtra(KuranSureActivity.EXTRA_SURE, 1);
        KuranSureActivity s = Robolectric.buildActivity(KuranSureActivity.class, it).setup().get();
        ListView lv = (ListView) s.findViewById(R.id.ayet_list);
        assertEquals(7 + 1, lv.getAdapter().getCount()); // 7 ayet + kaynak notu
        TestUtil.layout(s);
        View first = lv.getChildAt(0);
        assertEquals("1. ayet", ((TextView) first.findViewById(R.id.ayet_no)).getText().toString());
        assertTrue(((TextView) first.findViewById(R.id.ayet_meal)).getText().length() > 10);
        TestUtil.screenshot(s, "18-kuran-fatiha");
        assertEquals(null, s.findViewById(R.id.sure_besmele));
    }

    @Test
    public void besmeleAyriGosterilirTevbedeYok() {
        assertEquals("", Kuran.besmele(app, 1));
        assertEquals("", Kuran.besmele(app, 9));
        assertEquals("الٓمٓ", Kuran.ayetler(app, 2).get(0).arapca);
        assertTrue(Kuran.besmele(app, 2).startsWith("بِسْمِ"));
        Intent it = new Intent(app, KuranSureActivity.class).putExtra(KuranSureActivity.EXTRA_SURE, 112);
        KuranSureActivity s = Robolectric.buildActivity(KuranSureActivity.class, it).setup().get();
        ListView lv = (ListView) s.findViewById(R.id.ayet_list);
        assertEquals(1 + 4 + 1, lv.getAdapter().getCount()); // besmele + 4 ayet + kaynak
        it = new Intent(app, KuranSureActivity.class).putExtra(KuranSureActivity.EXTRA_SURE, 9);
        s = Robolectric.buildActivity(KuranSureActivity.class, it).setup().get();
        assertEquals(129 + 1, ((ListView) s.findViewById(R.id.ayet_list)).getAdapter().getCount());
    }
}
