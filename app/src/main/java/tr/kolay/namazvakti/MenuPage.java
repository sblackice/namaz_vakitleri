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
    static final int[] IDS = {R.id.menu_kuran, R.id.menu_namaz, R.id.menu_abdest, R.id.menu_farz, R.id.menu_imsakiye, R.id.menu_cami, R.id.menu_esma, R.id.menu_zikir, R.id.menu_tema};
    static final int[] PAGES = {MainActivity.KURAN, MainActivity.NAMAZ, MainActivity.ABDEST, MainActivity.FARZ,
            MainActivity.IMSAKIYE, MainActivity.CAMI, MainActivity.ESMA, MainActivity.ZIKIR,
            MainActivity.TEMA};
    private static final int[] LABELS = {R.string.menu_kuran, R.string.menu_namaz, R.string.menu_abdest,
            R.string.menu_farz, R.string.menu_imsakiye, R.string.menu_cami, R.string.menu_esma,
            R.string.menu_zikir, R.string.menu_tema};
    private static final int[] ICONS = {R.drawable.ic_kuran, R.drawable.ic_namaz, R.drawable.ic_abdest,
            R.drawable.ic_farz, R.drawable.ic_imsakiye, R.drawable.ic_cami, R.drawable.ic_esma,
            R.drawable.ic_zikir, R.drawable.ic_tema};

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
            ((TextView) item.findViewById(R.id.menu_label)).setText(LABELS[i]);
            item.setContentDescription(a.getString(LABELS[i]));
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { a.select(page); }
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
}
