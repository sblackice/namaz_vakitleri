package tr.kolay.namazvakti;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

/** Bir vaktin namazı: her bölüm (sünnet, farz...) rekât rekât, ne yapılır ve ne okunur. */
public class NamazVakitActivity extends Activity {
    static final String EXTRA_VAKIT = "vakit";
    static final String EXTRA_ERKEK = "erkek";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Tema.uygula(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page_list);
        Ui.edgeToEdge(this);
        int no = getIntent().getIntExtra(EXTRA_VAKIT, -1);
        if (no < 0 || no >= NamazRehberi.VAKITLER.length) {
            finish();
            return;
        }
        boolean erkek = getIntent().getBooleanExtra(EXTRA_ERKEK, true);
        NamazRehberi.Vakit v = NamazRehberi.VAKITLER[no];
        View page = findViewById(android.R.id.content);
        page.setBackgroundColor(Ui.color(this, R.attr.colBg));
        Ui.header(page, getString(R.string.menu_namaz), v.ad);
        Ui.headerAction(page, R.drawable.ic_back, "Geri", new View.OnClickListener() {
            @Override public void onClick(View x) { finish(); }
        });
        ((TextView) findViewById(R.id.list_intro)).setText(
                v.ozet + "\n" + (erkek ? "Erkekler için anlatım." : "Kadınlar için anlatım."));
        LinearLayout list = (LinearLayout) findViewById(R.id.list_items);
        list.setId(R.id.namaz_list);
        LayoutInflater inf = getLayoutInflater();
        for (NamazRehberi.Kisim k : v.kisimlar) {
            TextView h = (TextView) inf.inflate(R.layout.item_section, list, false);
            h.setText(v.kisimlar.length > 1 ? k.ad + " (" + k.rekat + " rekât)" : k.rekat + " rekât");
            list.addView(h);
            String tur = NamazRehberi.tur(k);
            if (tur != null) list.addView(not(inf, list, tur));
            List<String> rekatlar = NamazRehberi.rekatlar(k, erkek);
            for (int i = 0; i < rekatlar.size(); i++) {
                View c = inf.inflate(R.layout.item_adim, list, false);
                ((TextView) c.findViewById(R.id.adim_baslik)).setText((i + 1) + ". rekât");
                ((TextView) c.findViewById(R.id.adim_metin)).setText(rekatlar.get(i));
                list.addView(c);
            }
            if (k.sonra != null) list.addView(not(inf, list, k.sonra));
        }
        ((TextView) findViewById(R.id.list_note)).setText(
                (erkek ? "" : NamazRehberi.KADIN_NOTU + "\n\n") + NamazRehberi.KAYNAK);
        Ui.scaleText(page, Prefs.textScale(this));
    }

    private static TextView not(LayoutInflater inf, LinearLayout list, String s) {
        TextView t = (TextView) inf.inflate(R.layout.view_note, list, false);
        t.setPadding(0, 0, 0, Ui.dp(list.getContext(), 8));
        t.setText(s);
        return t;
    }
}
