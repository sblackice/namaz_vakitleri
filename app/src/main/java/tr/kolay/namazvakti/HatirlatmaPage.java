package tr.kolay.namazvakti;

import android.app.NotificationManager;
import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Hatırlatmalar: Cuma, sahur, Pazartesi-Perşembe orucu, kandiller ve teheccüd için aç/kapa. */
final class HatirlatmaPage extends Page {
    private final Button[] dugmeler = new Button[Hatirlatmalar.ADLAR.length];
    private final TextView sonraki;

    HatirlatmaPage(MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.tab_menu), a.getString(R.string.menu_hatirlatma));
        ((TextView) view.findViewById(R.id.list_intro)).setText(R.string.hatirlatma_intro);
        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.hatirlatma_list);

        sonraki = new TextView(a);
        sonraki.setId(R.id.hatirlatma_sonraki);
        sonraki.setTextSize(19);
        sonraki.setTypeface(Typeface.DEFAULT_BOLD);
        sonraki.setTextColor(Ui.color(a, R.attr.colAccentText));
        sonraki.setPadding(0, 0, 0, Ui.dp(a, 10));
        list.addView(sonraki);

        for (int i = 0; i < dugmeler.length; i++) {
            final int tur = i;
            LinearLayout kart = new LinearLayout(a);
            kart.setOrientation(LinearLayout.VERTICAL);
            kart.setBackgroundResource(R.drawable.card_item);
            int p = Ui.dp(a, 12);
            kart.setPadding(p, p, p, p);
            Button b = new Button(a, null, 0, R.style.BigButton);
            b.setTag("hatirlat_" + i);
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Hatirlatmalar.ayarla(activity, tur, !Hatirlatmalar.acik(activity, tur));
                    AlarmScheduler.schedule(activity);
                    yenile();
                }
            });
            dugmeler[i] = b;
            kart.addView(b, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView ac = new TextView(a);
            ac.setText(Hatirlatmalar.ACIKLAMALAR[i]);
            ac.setTextSize(17);
            ac.setTextColor(Ui.color(a, R.attr.colText));
            ac.setPadding(Ui.dp(a, 4), Ui.dp(a, 8), Ui.dp(a, 4), 0);
            kart.addView(ac);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Ui.dp(a, 10);
            list.addView(kart, lp);
        }
        ((TextView) view.findViewById(R.id.list_note)).setText("Sahur, Cuma ve teheccüd zamanları seçili "
                + "şehrin vakitlerinden hesaplanır. Kandil ve bayram tarihleri Diyanet İşleri Başkanlığı'nın "
                + "dini günler listesine göredir. Pazartesi-perşembe hatırlatması Ramazan'da ve orucun haram "
                + "olduğu bayram günlerinden önce gelmez.");
        yenile();
    }

    @Override
    void onShow() { yenile(); }

    void yenile() {
        for (int i = 0; i < dugmeler.length; i++) {
            boolean acik = Hatirlatmalar.acik(activity, i);
            dugmeler[i].setText((acik ? "✔ " : "") + Hatirlatmalar.ADLAR[i] + ": " + (acik ? "AÇIK" : "KAPALI"));
            Ui.onOff(dugmeler[i], acik);
        }
        NotificationManager nm = (NotificationManager) activity.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null && !nm.areNotificationsEnabled()) {
            sonraki.setText("Bildirimler kapalı. Hatırlatmaların gelmesi için Ezan sayfasından bildirim izni verin.");
            return;
        }
        Hatirlatmalar.Olay o = Hatirlatmalar.sonraki(activity, Clock.now());
        sonraki.setText(o == null ? "Açık hatırlatma yok."
                : "Sıradaki: " + o.baslik + " – " + gunSaat(o.zaman));
    }

    private String gunSaat(long t) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("d MMMM EEEE, HH:mm", Times.TR);
        f.setTimeZone(Times.tz(activity));
        return f.format(new java.util.Date(t));
    }
}
