package tr.kolay.namazvakti;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/** Kur'an-ı Kerim: 114 surenin sırayla listesi; arama kutusu; dokununca sure sayfası açılır. */
final class KuranPage extends Page {
    private final LinearLayout list;
    private final View[] rows;
    private final String[] keys;

    KuranPage(final MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, "Menü", a.getString(R.string.menu_kuran));
        ((TextView) view.findViewById(R.id.list_intro)).setText(R.string.kuran_intro);
        LayoutInflater inf = a.getLayoutInflater();
        EditText search = (EditText) inf.inflate(R.layout.view_search, (ViewGroup) view.findViewById(R.id.list_top), false);
        search.setId(R.id.kuran_search);
        ((ViewGroup) view.findViewById(R.id.list_top)).addView(search);
        list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.kuran_list);
        List<Kuran.Sure> sureler = Kuran.sureler(a);
        rows = new View[sureler.size()];
        keys = new String[sureler.size()];
        for (int i = 0; i < sureler.size(); i++) {
            final Kuran.Sure s = sureler.get(i);
            View row = inf.inflate(R.layout.item_sure, list, false);
            ((TextView) row.findViewById(R.id.sure_no)).setText(String.valueOf(s.no));
            ((TextView) row.findViewById(R.id.sure_ad)).setText(s.ad + " Sûresi");
            ((TextView) row.findViewById(R.id.sure_bilgi)).setText(
                    s.ayetSayisi + " ayet · " + (s.mekki ? "Mekke" : "Medine"));
            ((TextView) row.findViewById(R.id.sure_arapca)).setText(s.arapcaAd);
            row.setContentDescription(s.no + ". " + s.ad + " Sûresi");
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    a.startActivity(new Intent(a, KuranSureActivity.class)
                            .putExtra(KuranSureActivity.EXTRA_SURE, s.no));
                }
            });
            rows[i] = row;
            keys[i] = CityActivity.simplify(s.no + " " + s.ad);
            list.addView(row);
        }
        ((TextView) view.findViewById(R.id.list_note)).setText(Kuran.KAYNAK);
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a1, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a1, int b, int c) {}
            @Override public void afterTextChanged(Editable e) { filter(e.toString()); }
        });
    }

    void filter(String q) {
        String k = CityActivity.simplify(q);
        for (int i = 0; i < rows.length; i++) {
            rows[i].setVisibility(k.isEmpty() || keys[i].contains(k) ? View.VISIBLE : View.GONE);
        }
    }
}
