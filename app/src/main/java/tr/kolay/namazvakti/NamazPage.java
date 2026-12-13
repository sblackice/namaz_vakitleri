package tr.kolay.namazvakti;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Namaz Nasıl Kılınır: Erkek / Kadın seçimi, namazın hareketleri (görselli) ve beş vakit namaz.
 * Bir vakte dokununca rekât rekât anlatım açılır (NamazVakitActivity).
 */
final class NamazPage extends Page {
    static boolean erkek = true;
    private final TextView btnErkek, btnKadin;
    private final ImageView[] resimler = new ImageView[NamazRehberi.HAREKETLER.length];
    private final TextView[] metinler = new TextView[NamazRehberi.HAREKETLER.length];

    NamazPage(final MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.tab_menu), a.getString(R.string.menu_namaz));
        ((TextView) view.findViewById(R.id.list_intro)).setText(R.string.namaz_intro);
        LayoutInflater inf = a.getLayoutInflater();
        ViewGroup top = (ViewGroup) view.findViewById(R.id.list_top);
        View secim = inf.inflate(R.layout.view_cinsiyet, top, false);
        top.addView(secim);
        btnErkek = (TextView) secim.findViewById(R.id.namaz_erkek);
        btnKadin = (TextView) secim.findViewById(R.id.namaz_kadin);
        btnErkek.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sec(true); }
        });
        btnKadin.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { sec(false); }
        });

        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.namaz_list);
        TextView h = (TextView) inf.inflate(R.layout.item_section, list, false);
        h.setText(R.string.namaz_hareketler);
        list.addView(h);
        for (int i = 0; i < NamazRehberi.HAREKETLER.length; i++) {
            NamazRehberi.Hareket hr = NamazRehberi.HAREKETLER[i];
            View c = inf.inflate(R.layout.item_adim, list, false);
            ((TextView) c.findViewById(R.id.adim_baslik)).setText(hr.ad);
            resimler[i] = (ImageView) c.findViewById(R.id.adim_resim);
            resimler[i].setVisibility(View.VISIBLE);
            metinler[i] = (TextView) c.findViewById(R.id.adim_metin);
            c.findViewById(R.id.adim_etiket).setVisibility(View.VISIBLE);
            TextView ok = (TextView) c.findViewById(R.id.adim_okunan);
            ok.setVisibility(View.VISIBLE);
            ok.setText(hr.okunan);
            list.addView(c);
        }

        h = (TextView) inf.inflate(R.layout.item_section, list, false);
        h.setText(R.string.namaz_vakitler);
        list.addView(h);
        TextView ipucu = (TextView) inf.inflate(R.layout.view_note, list, false);
        ipucu.setPadding(0, 0, 0, Ui.dp(a, 6));
        ipucu.setText(R.string.namaz_vakit_ipucu);
        list.addView(ipucu);
        for (int i = 0; i < NamazRehberi.VAKITLER.length; i++) {
            final int idx = i;
            NamazRehberi.Vakit v = NamazRehberi.VAKITLER[i];
            int toplam = 0;
            for (NamazRehberi.Kisim k : v.kisimlar) toplam += k.rekat;
            View row = inf.inflate(R.layout.item_sure, list, false);
            ((TextView) row.findViewById(R.id.sure_no)).setText(String.valueOf(i + 1));
            ((TextView) row.findViewById(R.id.sure_ad)).setText(v.ad);
            ((TextView) row.findViewById(R.id.sure_bilgi)).setText(v.ozet);
            TextView sag = (TextView) row.findViewById(R.id.sure_arapca);
            sag.setText(toplam + " rekât");
            sag.setTextSize(18);
            row.setContentDescription(v.ad);
            row.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View x) {
                    a.startActivity(new Intent(a, NamazVakitActivity.class)
                            .putExtra(NamazVakitActivity.EXTRA_VAKIT, idx)
                            .putExtra(NamazVakitActivity.EXTRA_ERKEK, erkek));
                }
            });
            list.addView(row);
        }

        View dualar = inf.inflate(R.layout.item_menu, list, false);
        dualar.setId(R.id.namaz_dualar);
        ((ImageView) dualar.findViewById(R.id.menu_icon)).setImageResource(R.drawable.ic_kuran);
        ((TextView) dualar.findViewById(R.id.menu_label)).setText(R.string.namaz_dualar);
        dualar.setContentDescription(a.getString(R.string.namaz_dualar));
        dualar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.select(MainActivity.DUAS); }
        });
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) dualar.getLayoutParams();
        lp.topMargin = Ui.dp(a, 16);
        list.addView(dualar);

        ((TextView) view.findViewById(R.id.list_note)).setText(
                NamazRehberi.KADIN_NOTU + "\n\n" + NamazRehberi.KAYNAK);
        sec(erkek);
    }

    void sec(boolean e) {
        erkek = e;
        Ui.onOff(btnErkek, e);
        Ui.onOff(btnKadin, !e);
        for (int i = 0; i < NamazRehberi.HAREKETLER.length; i++) {
            NamazRehberi.Hareket hr = NamazRehberi.HAREKETLER[i];
            resimler[i].setImageResource(e ? hr.resimErkek : hr.resimKadin);
            resimler[i].setContentDescription(hr.ad + (e ? " (erkek)" : " (kadın)"));
            metinler[i].setText(e ? hr.erkek : hr.kadin);
        }
    }
}
