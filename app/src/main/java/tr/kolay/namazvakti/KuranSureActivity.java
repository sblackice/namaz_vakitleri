package tr.kolay.namazvakti;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import java.util.List;

/** Bir sure: her ayet için Arapça, Türkçe okunuş ve meal. */
public class KuranSureActivity extends Activity {
    static final String EXTRA_SURE = "sure";
    private float scale;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Tema.uygula(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sure);
        Ui.edgeToEdge(this);
        int no = getIntent().getIntExtra(EXTRA_SURE, 0);
        List<Kuran.Sure> sureler = Kuran.sureler(this);
        if (no < 1 || no > sureler.size()) {
            finish();
            return;
        }
        Kuran.Sure s = sureler.get(no - 1);
        sureAdi = s.ad;
        scale = Prefs.textScale(this);
        View page = findViewById(R.id.sure_page);
        Ui.header(page, getString(R.string.menu_kuran), no + ". " + s.ad + " Sûresi");
        Ui.headerAction(page, R.drawable.ic_back, "Geri", new View.OnClickListener() {
            @Override public void onClick(View v) { finish(); }
        });
        Ui.scaleText(page.findViewById(R.id.header), scale);
        final List<Kuran.Ayet> ayetler = Kuran.ayetler(this, no);
        ListView lv = (ListView) findViewById(R.id.ayet_list);
        TextView foot = (TextView) getLayoutInflater().inflate(R.layout.view_note, lv, false);
        foot.setText(Kuran.KAYNAK);
        Ui.scaleText(foot, scale);
        lv.addFooterView(foot, null, false);
        String bes = Kuran.besmele(this, no);
        if (!bes.isEmpty()) {
            // Besmele ayet sayılmaz; okunuş ve meali Fâtiha 1. ayetten (aynı kaynaklar) gösterilir.
            Kuran.Ayet f = Kuran.ayetler(this, 1).get(0);
            View h = getLayoutInflater().inflate(R.layout.item_ayet, lv, false);
            h.setId(R.id.sure_besmele);
            ((TextView) h.findViewById(R.id.ayet_no)).setText("Besmele");
            ((TextView) h.findViewById(R.id.ayet_arapca)).setText(bes);
            ((TextView) h.findViewById(R.id.ayet_okunus)).setText(f.okunus);
            ((TextView) h.findViewById(R.id.ayet_meal)).setText(f.meal);
            h.findViewById(R.id.ayet_dipnot).setVisibility(View.GONE);
            h.findViewById(R.id.paylas).setVisibility(View.GONE);
            Ui.scaleText(h, scale);
            lv.addHeaderView(h, null, false);
        }
        lv.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return ayetler.size(); }
            @Override public Object getItem(int i) { return ayetler.get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override public View getView(int i, View v, ViewGroup parent) {
                if (v == null) {
                    v = getLayoutInflater().inflate(R.layout.item_ayet, parent, false);
                    Ui.scaleText(v, scale);
                }
                Kuran.Ayet a = ayetler.get(i);
                ((TextView) v.findViewById(R.id.ayet_no)).setText(a.no + ". ayet");
                ((TextView) v.findViewById(R.id.ayet_arapca)).setText(a.arapca);
                ((TextView) v.findViewById(R.id.ayet_okunus)).setText(a.okunus);
                ((TextView) v.findViewById(R.id.ayet_meal)).setText(a.meal);
                TextView d = (TextView) v.findViewById(R.id.ayet_dipnot);
                d.setText(a.dipnot);
                d.setVisibility(a.dipnot.isEmpty() ? View.GONE : View.VISIBLE);
                final String paylasMetni = ayetMetni(sureAdi, a);
                v.findViewById(R.id.paylas).setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View x) { Ui.paylas(KuranSureActivity.this, paylasMetni); }
                });
                return v;
            }
        });
    }

    private String sureAdi = "";

    /** Paylaşılacak ayet metni: sûre ve ayet no, Arapçası, okunuşu ve meali. */
    static String ayetMetni(String sure, Kuran.Ayet a) {
        return sure + " Sûresi, " + a.no + ". ayet\n\n" + a.arapca + "\n\nOkunuşu: " + a.okunus
                + "\n\nMeali: " + a.meal + Ui.PAYLAS_IMZA;
    }
}
