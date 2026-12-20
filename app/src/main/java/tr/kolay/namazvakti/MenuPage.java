package tr.kolay.namazvakti;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Menü sayfası: alttaki Menü düğmesine basınca tam sayfa olarak açılır.
 * Buradaki her satır kendi sayfasını açar; o sayfada "geri" ile bu menüye dönülür.
 */
final class MenuPage extends Page {
    static final int[] IDS = {R.id.menu_kuran, R.id.menu_namaz, R.id.menu_abdest, R.id.menu_farz, R.id.menu_imsakiye, R.id.menu_kaza, R.id.menu_zekat, R.id.menu_cami, R.id.menu_esma, R.id.menu_zikir, R.id.menu_tema};
    static final int[] PAGES = {MainActivity.KURAN, MainActivity.NAMAZ, MainActivity.ABDEST, MainActivity.FARZ,
            MainActivity.IMSAKIYE, MainActivity.KAZA, MainActivity.ZEKAT, MainActivity.CAMI, MainActivity.ESMA, MainActivity.ZIKIR,
            MainActivity.TEMA};
    private static final int[] LABELS = {R.string.menu_kuran, R.string.menu_namaz, R.string.menu_abdest,
            R.string.menu_farz, R.string.menu_imsakiye, R.string.menu_kaza, R.string.menu_zekat, R.string.menu_cami, R.string.menu_esma,
            R.string.menu_zikir, R.string.menu_tema};
    private static final int[] ICONS = {R.drawable.ic_kuran, R.drawable.ic_namaz, R.drawable.ic_abdest,
            R.drawable.ic_farz, R.drawable.ic_imsakiye, R.drawable.ic_kaza, R.drawable.ic_zekat, R.drawable.ic_cami, R.drawable.ic_esma,
            R.drawable.ic_zikir, R.drawable.ic_tema};

    MenuPage(final MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.app_name), a.getString(R.string.tab_menu));
        view.findViewById(R.id.list_intro).setVisibility(View.GONE);
        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.menu_items);
        LayoutInflater inf = a.getLayoutInflater();
        for (int i = 0; i < PAGES.length; i++) {
            final int page = PAGES[i];
            View item = inf.inflate(R.layout.item_menu, list, false);
            item.setId(IDS[i]);
            ((ImageView) item.findViewById(R.id.menu_icon)).setImageResource(ICONS[i]);
            ((TextView) item.findViewById(R.id.menu_label)).setText(LABELS[i]);
            item.setContentDescription(a.getString(LABELS[i]));
            item.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { a.select(page); }
            });
            list.addView(item);
        }
        TextView note = (TextView) view.findViewById(R.id.list_note);
        note.setId(R.id.menu_version);
        note.setGravity(android.view.Gravity.CENTER);
        note.setText(Ui.versionText(a));
    }
}
