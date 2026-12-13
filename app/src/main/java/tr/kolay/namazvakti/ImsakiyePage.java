package tr.kolay.namazvakti;

import android.content.Intent;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Calendar;

/**
 * İmsakiye: seçili şehrin bir aylık veya bir Ramazan ayının vakit çizelgesi.
 * Vakitler uygulamanın kendi hesabıdır (ana ekrandaki vakitlerle aynı).
 */
final class ImsakiyePage extends Page {
    private static final String[] KISA_AY = {"Oca", "Şub", "Mar", "Nis", "May", "Haz", "Tem",
            "Ağu", "Eyl", "Eki", "Kas", "Ara"};
    private static final String[] KISA_GUN = {"Paz", "Pzt", "Sal", "Çar", "Per", "Cum", "Cmt"};

    private final LinearLayout list;
    private final TextView baslik, btnAylik, btnRamazan;
    private boolean ramazan;
    private int yil, ay;        // aylık görünüm
    private int ramazanSatir = -1; // HicriTablo.AY_BASLARI içindeki Ramazan satırı
    private String builtKey = "";

    ImsakiyePage(final MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_list);
        Ui.header(view, a.getString(R.string.tab_menu), a.getString(R.string.menu_imsakiye));
        view.findViewById(R.id.list_intro).setVisibility(View.GONE);
        ViewGroup top = (ViewGroup) view.findViewById(R.id.list_top);
        View k = a.getLayoutInflater().inflate(R.layout.view_imsakiye, top, false);
        top.addView(k);
        baslik = (TextView) k.findViewById(R.id.imsakiye_baslik);
        btnAylik = (TextView) k.findViewById(R.id.imsakiye_aylik);
        btnRamazan = (TextView) k.findViewById(R.id.imsakiye_ramazan);
        btnAylik.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { ramazan = false; build(); }
        });
        btnRamazan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { ramazan = true; build(); }
        });
        k.findViewById(R.id.imsakiye_onceki).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { kaydir(-1); }
        });
        k.findViewById(R.id.imsakiye_sonraki).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { kaydir(1); }
        });
        list = (LinearLayout) view.findViewById(R.id.list_items);
        list.setId(R.id.imsakiye_list);
        ((TextView) view.findViewById(R.id.list_note)).setText(R.string.imsakiye_not);

        int[] bugun = bugun();
        yil = bugun[0];
        ay = bugun[1];
        ramazanSatir = yaklasanRamazan(Times.epochDay(bugun[0], bugun[1], bugun[2]));
    }

    private int[] bugun() {
        Calendar cal = Calendar.getInstance(Times.tz(activity));
        cal.setTimeInMillis(Clock.now());
        return new int[] {cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)};
    }

    /** Bugünü içeren ya da bugünden sonraki ilk Ramazan satırı; yoksa sonuncusu. */
    static int yaklasanRamazan(long bugun) {
        int[][] t = HicriTablo.AY_BASLARI;
        int son = -1;
        for (int i = 0; i < t.length - 1; i++) {
            if (t[i][1] != 9) continue;
            son = i;
            long bitis = Times.epochDay(t[i + 1][2], t[i + 1][3], t[i + 1][4]);
            if (bitis > bugun) return i;
        }
        return son;
    }

    private void kaydir(int yon) {
        if (ramazan) {
            int[][] t = HicriTablo.AY_BASLARI;
            for (int i = ramazanSatir + yon; i >= 0 && i < t.length - 1; i += yon) {
                if (t[i][1] == 9) {
                    ramazanSatir = i;
                    break;
                }
            }
        } else {
            ay += yon;
            if (ay < 1) { ay = 12; yil--; }
            if (ay > 12) { ay = 1; yil++; }
        }
        build();
    }

    @Override
    void onTick(long now) { onShow(); }

    @Override
    void onShow() {
        int[] b = bugun();
        String key = Prefs.placeName(activity) + Prefs.lat(activity) + Prefs.lon(activity)
                + b[0] + "-" + b[1] + "-" + b[2];
        if (!key.equals(builtKey)) {
            builtKey = key;
            build();
        }
    }

    void build() {
        Ui.onOff(btnAylik, !ramazan);
        Ui.onOff(btnRamazan, ramazan);
        list.removeAllViews();
        if (!Prefs.hasLocation(activity)) {
            baslik.setText("");
            TextView t = (TextView) activity.getLayoutInflater().inflate(R.layout.item_section, list, false);
            t.setText(R.string.imsakiye_konum_yok);
            list.addView(t);
            View sec = activity.getLayoutInflater().inflate(R.layout.item_menu, list, false);
            ((android.widget.ImageView) sec.findViewById(R.id.menu_icon)).setImageResource(R.drawable.ic_pin);
            ((TextView) sec.findViewById(R.id.menu_label)).setText(R.string.imsakiye_sehir_sec);
            sec.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    activity.startActivity(new Intent(activity, CityActivity.class));
                }
            });
            list.addView(sec);
            return;
        }

        int[] b = bugun();
        long bugunGun = Times.epochDay(b[0], b[1], b[2]);
        long bas, bit;
        int[][] t = HicriTablo.AY_BASLARI;
        if (ramazan && ramazanSatir >= 0) {
            int[] r = t[ramazanSatir], s = t[ramazanSatir + 1];
            bas = Times.epochDay(r[2], r[3], r[4]);
            bit = Times.epochDay(s[2], s[3], s[4]);
            baslik.setText("Ramazan " + r[0] + "\n" + Prefs.placeName(activity));
        } else {
            bas = Times.epochDay(yil, ay, 1);
            bit = ay == 12 ? Times.epochDay(yil + 1, 1, 1) : Times.epochDay(yil, ay + 1, 1);
            baslik.setText(DaysPage.AYLAR[ay - 1] + " " + yil + "\n" + Prefs.placeName(activity));
        }

        list.addView(satir(new String[] {ramazan ? "Gün" : "Tarih", "İmsak", "Güneş", "Öğle",
                "İkindi", "Akşam", "Yatsı"}, true, false));
        Calendar u = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        int[] ofs = Prefs.offsets(activity);
        double lat = Prefs.lat(activity), lon = Prefs.lon(activity);
        for (long g = bas; g < bit; g++) {
            u.setTimeInMillis(g * 86400000L);
            int y = u.get(Calendar.YEAR), m = u.get(Calendar.MONTH) + 1, d = u.get(Calendar.DAY_OF_MONTH);
            long[] v = PrayerCalc.compute(lat, lon, y, m, d, ofs);
            String[] h = new String[7];
            String tarih = d + " " + KISA_AY[m - 1] + "\n" + KISA_GUN[u.get(Calendar.DAY_OF_WEEK) - 1];
            h[0] = ramazan ? (g - bas + 1) + ". gün\n" + d + " " + KISA_AY[m - 1] : tarih;
            for (int i = 0; i < 6; i++) h[i + 1] = Times.hhmm(activity, v[i]);
            View row = satir(h, false, g == bugunGun);
            row.setContentDescription(Times.longDate(y, m, d) + ": İmsak " + h[1] + ", Güneş " + h[2]
                    + ", Öğle " + h[3] + ", İkindi " + h[4] + ", Akşam " + h[5] + ", Yatsı " + h[6]);
            list.addView(row);
        }
        Ui.scaleText(list, Math.min(scale(), 1.2f)); // 7 sütun dar ekrana sığsın
    }

    private LinearLayout satir(String[] h, boolean baslikSatiri, boolean bugunMu) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int p = Ui.dp(activity, 4);
        row.setPadding(p, Ui.dp(activity, 7), p, Ui.dp(activity, 7));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(activity, 2);
        row.setLayoutParams(lp);
        if (bugunMu) row.setBackgroundResource(R.drawable.row_next);
        else if (!baslikSatiri) row.setBackgroundResource(R.drawable.row_normal);
        int renk = Ui.color(activity, bugunMu ? R.attr.colOnAccent
                : baslikSatiri ? R.attr.colAccentText : R.attr.colText);
        for (int i = 0; i < h.length; i++) {
            TextView tv = new TextView(activity);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                    i == 0 ? 1.35f : 1f));
            tv.setGravity(Gravity.CENTER);
            tv.setText(h[i]);
            tv.setTextColor(renk);
            tv.setTextSize(i == 0 ? 14 : 15);
            tv.setIncludeFontPadding(false);
            if (baslikSatiri || bugunMu || i == 1 || i == 5) tv.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(tv);
        }
        return row;
    }
}
