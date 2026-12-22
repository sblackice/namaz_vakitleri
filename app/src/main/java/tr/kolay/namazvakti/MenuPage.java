package tr.kolay.namazvakti;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Menü sayfası: alttaki Menü düğmesine basınca tam sayfa olarak açılır. Bölümler 3 sütunlu
 * kutular hâlinde dizilir (her kutuda büyük simge ve altında adı).
 * Buradaki her satır kendi sayfasını açar; o sayfada "geri" ile bu menüye dönülür.
 */
final class MenuPage extends Page {
    /** Izgaradaki sütun sayısı. */
    static final int SUTUN = 3;
    /** Sayfa değil, eylem açan kutular. */
    static final int AYARLAR = -1, PAYLAS = -2;
    static final int[] IDS = {R.id.menu_kuran, R.id.menu_namaz, R.id.menu_abdest, R.id.menu_farz, R.id.menu_imsakiye, R.id.menu_cami, R.id.menu_esma, R.id.menu_zikir, R.id.menu_hatirlatma, R.id.menu_tema, R.id.menu_ayarlar, R.id.menu_paylas};
    static final int[] PAGES = {MainActivity.KURAN, MainActivity.NAMAZ, MainActivity.ABDEST, MainActivity.FARZ,
            MainActivity.IMSAKIYE, MainActivity.CAMI, MainActivity.ESMA, MainActivity.ZIKIR,
            MainActivity.HATIRLATMA, MainActivity.TEMA, AYARLAR, PAYLAS};
    private static final int[] LABELS = {R.string.menu_kuran, R.string.menu_namaz, R.string.menu_abdest,
            R.string.menu_farz, R.string.menu_imsakiye, R.string.menu_cami, R.string.menu_esma,
            R.string.menu_zikir, R.string.menu_hatirlatma, R.string.menu_tema, R.string.menu_ayarlar,
            R.string.menu_paylas};
    private static final int[] ICONS = {R.drawable.ic_kuran, R.drawable.ic_namaz, R.drawable.ic_abdest,
            R.drawable.ic_farz, R.drawable.ic_imsakiye, R.drawable.ic_cami, R.drawable.ic_esma,
            R.drawable.ic_zikir, R.drawable.ic_hatirlatma, R.drawable.ic_tema, R.drawable.ic_ayarlar,
            R.drawable.ic_paylas};

    MenuPage(final MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.app_name), a.getString(R.string.tab_menu));
        view.findViewById(R.id.list_intro).setVisibility(View.GONE);
        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.menu_items);
        LayoutInflater inf = a.getLayoutInflater();
        int gap = Ui.dp(a, 10);
        LinearLayout row = null;
        for (int i = 0; i < PAGES.length; i++) {
            if (i % SUTUN == 0) {
                row = new LinearLayout(a);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setBaselineAligned(false);
                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) rp.topMargin = gap;
                list.addView(row, rp);
            }
            final int page = PAGES[i];
            View item = inf.inflate(R.layout.item_menu_tile, row, false);
            item.setId(IDS[i]);
            ((ImageView) item.findViewById(R.id.menu_icon)).setImageResource(ICONS[i]);
            TextView label = (TextView) item.findViewById(R.id.menu_label);
            label.setText(LABELS[i]);
            sigdir(a, label);
            item.setContentDescription(a.getString(LABELS[i]));
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (page == AYARLAR) {
                        a.startActivity(new android.content.Intent(a, SettingsActivity.class));
                    } else if (page == PAYLAS) {
                        Ui.paylas(a, Ui.UYGULAMA_TANITIM);
                    } else {
                        a.select(page);
                    }
                }
            });
            LinearLayout.LayoutParams ip = (LinearLayout.LayoutParams) item.getLayoutParams();
            if (i % SUTUN > 0) ip.setMarginStart(gap);
            row.addView(item, ip);
        }
        // Son satır eksikse boş yer tutucularla kutular aynı genişlikte kalır.
        while (row != null && row.getChildCount() < SUTUN) {
            View bos = new View(a);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, 1, 1);
            bp.setMarginStart(gap);
            row.addView(bos, bp);
        }
        TextView note = (TextView) view.findViewById(R.id.list_note);
        note.setId(R.id.menu_version);
        note.setGravity(android.view.Gravity.CENTER);
        note.setText(Ui.versionText(a));
    }

    /**
     * Kutudaki adın en uzun kelimesi tek satıra sığmazsa ("Hatırlatmalar" gibi) yazı biraz
     * küçültülür; kelime ortadan bölünmez. Yazı boyu ayarı (büyük yazı) da hesaba katılır.
     */
    static void sigdir(MainActivity a, TextView label) {
        android.util.DisplayMetrics dm = a.getResources().getDisplayMetrics();
        float scale = Prefs.textScale(a);
        float kutu = (dm.widthPixels - Ui.dp(a, 32) - 2 * Ui.dp(a, 10)) / (float) SUTUN - Ui.dp(a, 12);
        android.graphics.Paint p = new android.graphics.Paint(label.getPaint());
        String enUzun = "";
        for (String k : label.getText().toString().split(" ")) {
            p.setTextSize(1);
            if (p.measureText(k) > p.measureText(enUzun)) enUzun = k;
        }
        float sp = 18f;
        while (sp > 12f) {
            p.setTextSize(sp * scale * dm.scaledDensity);
            if (p.measureText(enUzun) <= kutu) break;
            sp -= 0.5f;
        }
        label.setTextSize(sp);
    }
}
