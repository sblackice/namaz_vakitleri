package tr.kolay.namazvakti;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.media.AudioManager;
import android.view.KeyEvent;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Ezan/bildirim sesi çalarken ses tuşları o sesin ayarını değiştirir. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SesTusuTest {
    private Application app;
    private AudioManager am;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        TestUtil.setCity(app, "Ankara");
        am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        am.setStreamVolume(AudioManager.STREAM_ALARM, 5, 0);
        am.setStreamVolume(AudioManager.STREAM_MUSIC, 5, 0);
    }

    @After
    public void tearDown() { AdhanService.playing = false; }

    private static boolean bas(MainActivity a, int key) {
        boolean d = a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
        a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, key));
        return d;
    }

    @Test
    public void ezanCalarkenSesTusuAlarmSesiniDegistirir() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        AdhanService.playing = true;
        assertTrue(bas(a, KeyEvent.KEYCODE_VOLUME_DOWN));
        assertEquals(4, am.getStreamVolume(AudioManager.STREAM_ALARM));
        assertTrue(bas(a, KeyEvent.KEYCODE_VOLUME_UP));
        assertTrue(bas(a, KeyEvent.KEYCODE_VOLUME_UP));
        assertEquals(6, am.getStreamVolume(AudioManager.STREAM_ALARM));
        // Not: Robolectric'in adjustStreamVolume'ü bütün ses ayarlarını birlikte değiştirir;
        // gerçek telefonda yalnız verilen (alarm) ses ayarı değişir.
    }

    @Test
    public void sesCalmiyorkenTuslarNormalCalisir() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        a.findViewById(R.id.tab_adhan).performClick();
        assertEquals(-1, ((AdhanPage) a.page(MainActivity.ADHAN)).playingStream());
        bas(a, KeyEvent.KEYCODE_VOLUME_DOWN);
        assertEquals(5, am.getStreamVolume(AudioManager.STREAM_ALARM));
    }
}
