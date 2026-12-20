package tr.kolay.namazvakti;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.media.AudioManager;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Ana pencere. En altta 6 menü düğmesi vardır:
 * Ana Sayfa, Ezan (ve izinler), Dini Günler, Kıble, Dualar ve en sağda Menü.
 * Menü düğmesi tam sayfa bir menü açar (MenuPage): En Yakın Cami, Esmâ-ül Hüsnâ,
 * Zikirmatik, Renk Teması. Bu sayfalardan "geri" ile Menü'ye dönülür.
 */
public class MainActivity extends Activity {
    static final String NOTIF_PERMISSION = "android.permission.POST_NOTIFICATIONS";
    static final String EXTRA_TAB = "tab";
    static final int HOME = 0, ADHAN = 1, DAYS = 2, QIBLA = 3, DUAS = 4;
    /** Menü sayfasından açılan sayfalar ve Menü sayfasının kendisi. */
    static final int CAMI = 5, ESMA = 6, ZIKIR = 7, TEMA = 8, MENU = 9, KURAN = 10, NAMAZ = 11,
            ABDEST = 12, FARZ = 13, IMSAKIYE = 14, KAZA = 15, ZEKAT = 16;
    static final int PAGE_COUNT = 17;
    static final int TAB_COUNT = 5;

    static final int[] TAB_IDS = {R.id.tab_home, R.id.tab_adhan, R.id.tab_days, R.id.tab_qibla,
            R.id.tab_duas};
    private static final int[] TAB_LABELS = {R.string.tab_home, R.string.tab_adhan,
            R.string.tab_days, R.string.tab_qibla, R.string.tab_duas};
    /** 3 boyutlu görünümlü menü simgeleri (tools/menu_simgeleri_uret.py ile çizilir). */
    private static final int[] TAB_ICONS = {R.drawable.tab3d_home, R.drawable.tab3d_adhan,
            R.drawable.tab3d_days, R.drawable.tab3d_qibla, R.drawable.tab3d_duas};

    /** Eski testler ve kodla uyum için: menüdeki satırların kimlikleri. */
    static final int[] MENU_IDS = MenuPage.IDS;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Page[] pages = new Page[PAGE_COUNT];
    private final View[] tabs = new View[TAB_COUNT + 1];
    private FrameLayout content;
    private int current = -1;
    private boolean resumed;
    private float appliedScale;
    private int appliedTheme;
    private AutoLocation autoLocation;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            long now = Clock.now();
            if (current >= 0) pages[current].onTick(now);
            handler.postDelayed(this, 1000 - (System.currentTimeMillis() % 1000) + 5);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Tema.uygula(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Ui.edgeToEdge(this);
        appliedScale = Prefs.textScale(this);
        appliedTheme = Tema.secili(this);
        content = (FrameLayout) findViewById(R.id.content);
        autoLocation = new AutoLocation(getApplicationContext(), new AutoLocation.Listener() {
            @Override public void onPlaceChanged(String placeName) { placeChanged(placeName); }
        });

        LinearLayout nav = (LinearLayout) findViewById(R.id.bottom_nav);
        LayoutInflater inf = getLayoutInflater();
        for (int i = 0; i <= TAB_COUNT; i++) {
            final int idx = i;
            boolean menu = i == TAB_COUNT;
            View t = inf.inflate(R.layout.item_tab, nav, false);
            int label = menu ? R.string.tab_menu : TAB_LABELS[i];
            t.setId(menu ? R.id.tab_menu : TAB_IDS[i]);
            ((ImageView) t.findViewById(R.id.tab_icon)).setImageResource(
                    menu ? R.drawable.tab3d_menu : TAB_ICONS[i]);
            ((TextView) t.findViewById(R.id.tab_label)).setText(label);
            t.setContentDescription(getString(label));
            t.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    select(idx == TAB_COUNT ? MENU : idx);
                }
            });
            tabs[i] = t;
            nav.addView(t);
        }

        int start = savedInstanceState != null ? savedInstanceState.getInt(EXTRA_TAB, HOME)
                : getIntent().getIntExtra(EXTRA_TAB, HOME);
        select(start);
        askNotificationPermission();
    }

    /** Menü sayfası veya ondan açılan bir sayfa mı? (alttaki Menü düğmesi seçili görünür) */
    static boolean inMenu(int idx) { return idx >= TAB_COUNT; }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.hasExtra(EXTRA_TAB)) select(intent.getIntExtra(EXTRA_TAB, HOME));
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putInt(EXTRA_TAB, current);
    }

    /** Sayfayı ilk gerektiğinde oluşturur (harita gibi ağır sayfalar açılışı yavaşlatmasın). */
    Page page(int idx) {
        if (pages[idx] == null) {
            Page p;
            switch (idx) {
                case HOME: p = new HomePage(this, content); break;
                case ADHAN: p = new AdhanPage(this, content); break;
                case DAYS: p = new DaysPage(this, content); break;
                case QIBLA: p = new QiblaPage(this, content); break;
                case DUAS: p = new DuasPage(this, content); break;
                case CAMI: p = new CamiPage(this, content); break;
                case ESMA: p = new EsmaPage(this, content); break;
                case ZIKIR: p = new ZikirPage(this, content); break;
                case MENU: p = new MenuPage(this, content); break;
                case KURAN: p = new KuranPage(this, content); break;
                case NAMAZ: p = new NamazPage(this, content); break;
                case ABDEST: p = new AbdestPage(this, content); break;
                case FARZ: p = new FarzPage(this, content); break;
                case IMSAKIYE: p = new ImsakiyePage(this, content); break;
                case KAZA: p = new KazaPage(this, content); break;
                case ZEKAT: p = new ZekatPage(this, content); break;
                default: p = new TemaPage(this, content); break;
            }
            Ui.scaleText(p.view, appliedScale);
            p.view.setVisibility(View.GONE);
            content.addView(p.view);
            pages[idx] = p;
        }
        return pages[idx];
    }

    /** Alt menüden veya Menü panelinden bir sayfa seçer. */
    void select(int idx) {
        if (idx < 0 || idx >= PAGE_COUNT) idx = HOME;
        if (idx == current) return;
        Page next = page(idx);
        if (current >= 0) {
            if (resumed) pages[current].onHide();
            pages[current].view.setVisibility(View.GONE);
        }
        current = idx;
        next.view.setVisibility(View.VISIBLE);
        for (int i = 0; i < TAB_COUNT; i++) styleTab(tabs[i], i == idx);
        styleTab(tabs[TAB_COUNT], inMenu(idx));
        if (resumed) next.onShow();
        updateBackCallback();
    }

    int currentTab() { return current; }

    private void styleTab(View t, boolean selected) {
        t.setBackgroundResource(selected ? R.drawable.nav_selected : R.drawable.nav_normal);
        t.setSelected(selected);
        ((TextView) t.findViewById(R.id.tab_label)).setTextColor(
                Ui.color(this, selected ? R.attr.colAccentText : R.attr.colText));
    }

    /** Otomatik konum yeni bir yer buldu: açık sayfayı yeniler ve kullanıcıya haber verir. */
    void placeChanged(String placeName) {
        if (resumed && current >= 0) {
            pages[current].onHide();
            pages[current].onShow();
        }
        String where = AutoLocation.OWN_PLACE.equals(placeName) ? "bulunduğunuz yere"
                : placeName + " konumuna";
        Toast.makeText(this, "Konumunuz güncellendi. Vakitler " + where + " göre gösteriliyor.",
                Toast.LENGTH_LONG).show();
    }

    AutoLocation autoLocation() { return autoLocation; }

    void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(NOTIF_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {NOTIF_PERMISSION}, AdhanPage.REQ_NOTIF);
        }
    }

    /** Renk teması veya yazı boyutu değiştiyse pencereyi yeniden kurar. */
    void applySettingsIfChanged() {
        if (appliedScale != Prefs.textScale(this) || appliedTheme != Tema.secili(this)) {
            recreate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (appliedScale != Prefs.textScale(this) || appliedTheme != Tema.secili(this)) {
            recreate();
            return;
        }
        if (!Prefs.hasLocation(this) && !Prefs.askedFirstRun(this)) {
            Prefs.setAskedFirstRun(this);
            startActivity(new Intent(this, CityActivity.class));
        }
        resumed = true;
        pages[current].onShow();
        handler.removeCallbacks(tick);
        handler.post(tick);
        AlarmScheduler.schedule(this);
        NextPrayerWidget.updateAll(this);
        autoLocation.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        resumed = false;
        autoLocation.stop();
        handler.removeCallbacks(tick);
        if (current >= 0) pages[current].onHide();
    }

    @Override
    protected void onDestroy() {
        for (Page p : pages) {
            if (p != null) p.onDestroy();
        }
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        for (Page p : pages) {
            if (p != null) p.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (resumed && current >= 0) pages[current].onPermissionResult(requestCode);
    }

    /**
     * Ezan veya bildirim sesi çalarken ses tuşları o sesin ayarını değiştirir (varsayılan olarak
     * medya sesini değiştirirdi; ezan alarm, bildirimler bildirim sesiyle çalar).
     */
    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.KEYCODE_VOLUME_UP || key == KeyEvent.KEYCODE_VOLUME_DOWN) {
            int stream = AdhanService.playing ? AudioManager.STREAM_ALARM
                    : pages[ADHAN] != null ? ((AdhanPage) pages[ADHAN]).playingStream() : -1;
            if (stream >= 0) {
                if (e.getAction() == KeyEvent.ACTION_DOWN) {
                    AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
                    if (am != null) {
                        try {
                            am.adjustStreamVolume(stream, key == KeyEvent.KEYCODE_VOLUME_UP
                                    ? AudioManager.ADJUST_RAISE : AudioManager.ADJUST_LOWER,
                                    AudioManager.FLAG_SHOW_UI);
                        } catch (SecurityException ignored) {
                            // Rahatsız Etmeyin açıkken bazı telefonlar izin vermez
                        }
                    }
                }
                return true;
            }
        }
        return super.dispatchKeyEvent(e);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (!handleBack()) super.onBackPressed();
    }

    /** Geri: menüden açılan sayfadan Menü'ye, diğerlerinden Ana Sayfa'ya döner. Yoksa false. */
    boolean handleBack() {
        if (inMenu(current) && current != MENU) {
            select(MENU);
            return true;
        }
        if (current != HOME) {
            select(HOME);
            return true;
        }
        return false;
    }

    /**
     * Android 13 ve sonrası için geri hareketi (Android 16'da onBackPressed artık çağrılmaz).
     * Geri ile yapılacak bir şey varken (Ana Sayfa dışında) kaydedilir; yoksa
     * kaldırılır ve sistem uygulamayı normal şekilde arka plana alır.
     */
    private Object backCallback;
    private boolean backRegistered;

    void updateBackCallback() {
        if (android.os.Build.VERSION.SDK_INT < 33 || current < 0) return;
        boolean need = current != HOME;
        android.window.OnBackInvokedDispatcher d = getOnBackInvokedDispatcher();
        if (backCallback == null) {
            backCallback = new android.window.OnBackInvokedCallback() {
                @Override public void onBackInvoked() { handleBack(); }
            };
        }
        android.window.OnBackInvokedCallback cb = (android.window.OnBackInvokedCallback) backCallback;
        if (need && !backRegistered) {
            d.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
            backRegistered = true;
        } else if (!need && backRegistered) {
            d.unregisterOnBackInvokedCallback(cb);
            backRegistered = false;
        }
    }

    boolean backCallbackRegistered() { return backRegistered; }

    /** Dinamik olarak eklenen satırların yazılarını da seçili boyuta büyütür. */
    void scale(ViewGroup v) { Ui.scaleText(v, appliedScale); }
}
