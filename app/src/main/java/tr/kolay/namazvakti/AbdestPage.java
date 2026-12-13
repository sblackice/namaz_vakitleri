package tr.kolay.namazvakti;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Abdest ve Gusül: abdestin farzları, abdest adımları (görselli), gusül ve teyemmüm. */
final class AbdestPage extends Page {

    AbdestPage(MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.tab_menu), a.getString(R.string.menu_abdest));
        ((TextView) view.findViewById(R.id.list_intro)).setText(R.string.abdest_intro);
        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.abdest_list);
        LayoutInflater inf = a.getLayoutInflater();

        bolum(inf, list, "Abdest");
        kart(inf, list, "Abdestin farzları (4)", 0, numarali(Temizlik.ABDEST_FARZLARI));
        for (Temizlik.Adim ad : Temizlik.ABDEST) kart(inf, list, ad.ad, ad.resim, ad.metin);

        bolum(inf, list, "Gusül (boy abdesti)");
        kart(inf, list, "Guslün farzları (3)", 0, numarali(Temizlik.GUSUL_FARZLARI));
        kart(inf, list, "Gusül nasıl yapılır", 0, numarali(Temizlik.GUSUL));
        kart(inf, list, "Bilinmesi gerekenler", 0, Temizlik.GUSUL_NOT);

        bolum(inf, list, "Teyemmüm");
        kart(inf, list, "Teyemmüm nedir", 0, Temizlik.TEYEMMUM_NOT);
        kart(inf, list, "Teyemmümün farzları (2)", 0, numarali(Temizlik.TEYEMMUM_FARZLARI));
        kart(inf, list, "Teyemmüm nasıl yapılır", 0, numarali(Temizlik.TEYEMMUM));

        ((TextView) view.findViewById(R.id.list_note)).setText(Temizlik.KAYNAK);
    }

    static String numarali(String[] m) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < m.length; i++) {
            if (i > 0) sb.append("\n\n");
            sb.append(i + 1).append(". ").append(m[i]);
        }
        return sb.toString();
    }

    static void bolum(LayoutInflater inf, LinearLayout list, String ad) {
        TextView h = (TextView) inf.inflate(R.layout.item_section, list, false);
        h.setText(ad);
        list.addView(h);
    }

    static void kart(LayoutInflater inf, LinearLayout list, String baslik, int resim, String metin) {
        View c = inf.inflate(R.layout.item_adim, list, false);
        ((TextView) c.findViewById(R.id.adim_baslik)).setText(baslik);
        if (resim != 0) {
            ImageView iv = (ImageView) c.findViewById(R.id.adim_resim);
            iv.setVisibility(View.VISIBLE);
            iv.setImageResource(resim);
            iv.setContentDescription(baslik);
        }
        ((TextView) c.findViewById(R.id.adim_metin)).setText(metin);
        list.addView(c);
    }
}
