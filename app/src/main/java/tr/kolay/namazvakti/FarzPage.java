package tr.kolay.namazvakti;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 32 Farz: imanın, İslam'ın, namazın, abdestin, guslün ve teyemmümün farzları. */
final class FarzPage extends Page {

    FarzPage(MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.tab_menu), a.getString(R.string.menu_farz));
        ((TextView) view.findViewById(R.id.list_intro)).setText(R.string.farz_intro);
        LinearLayout list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.farz_list);
        LayoutInflater inf = a.getLayoutInflater();
        for (Farzlar.Grup g : Farzlar.GRUPLAR) {
            AbdestPage.kart(inf, list, g.ad, 0, AbdestPage.numarali(g.maddeler));
        }
        ((TextView) view.findViewById(R.id.list_note)).setText(Farzlar.KAYNAK);
    }
}
