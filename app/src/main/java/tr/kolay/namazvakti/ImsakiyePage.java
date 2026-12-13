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
            @Override public void onClick(View v) {
                int[] b = bugun();
                yil = b[0];
                ay = b[1];
                ramazan = false;
                build();
            }
        });
        btnRamazan.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                int[] b = bugun();
                ramazanSatir = yaklasanRamazan(Times.epochDay(b[0], b[1], b[2]));
                ramazan = true;
                build();
            }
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

        // Çizgili çizelge: zemin çizgi rengi, hücreler 1dp aralıklı (Diyanet imsakiyesi gibi).
        LinearLayout tablo = new LinearLayout(activity);
        tablo.setId(R.id.imsakiye_tablo);
        tablo.setOrientation(LinearLayout.VERTICAL);
        tablo.setBackgroundColor(Ui.color(activity, R.attr.colBorder));
        int cizgi = Math.max(1, Ui.dp(activity, 1));
        tablo.setPadding(cizgi, cizgi, cizgi, 0);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(activity, 6);
        list.addView(tablo, tlp);
        genislik = activity.getResources().getDisplayMetrics().widthPixels - Ui.dp(activity, 32) - 9 * cizgi;

        tablo.addView(satir(new String[] {ramazan ? "#" : "Gün", "Tarih", "İmsak", "Güneş", "Öğle",
                "İkindi", ramazan ? "İftar" : "Akşam", "Yatsı"}, BASLIK));
        Calendar u = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"));
        int[] ofs = Prefs.offsets(activity);
        double lat = Prefs.lat(activity), lon = Prefs.lon(activity);
        for (long g = bas; g < bit; g++) {
            u.setTimeInMillis(g * 86400000L);
            int y = u.get(Calendar.YEAR), m = u.get(Calendar.MONTH) + 1, d = u.get(Calendar.DAY_OF_MONTH);
            long[] v = PrayerCalc.compute(lat, lon, y, m, d, ofs);
            String[] h = new String[8];
            h[0] = ramazan ? String.valueOf(g - bas + 1) : KISA_GUN[u.get(Calendar.DAY_OF_WEEK) - 1];
            h[1] = d + " " + KISA_AY[m - 1];
            for (int i = 0; i < 6; i++) h[i + 2] = Times.hhmm(activity, v[i]);
            if (ramazan && g - bas + 1 == 26) { // Türkiye'de Kadir Gecesi: 26 Ramazan akşamı (27. gece)
                TextView bar = hucre("Kadir Gecesi (" + d + " " + DaysPage.AYLAR[m - 1] + " akşamı)",
                        8f, KADIR_BAR);
                bar.setPadding(0, Ui.dp(activity, 6), 0, Ui.dp(activity, 6));
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                blp.bottomMargin = cizgi;
                tablo.addView(bar, blp);
            }
            View row = satir(h, g == bugunGun ? BUGUN : NORMAL);
            row.setContentDescription(Times.longDate(y, m, d) + ": İmsak " + h[2] + ", Güneş " + h[3]
                    + ", Öğle " + h[4] + ", İkindi " + h[5] + (ramazan ? ", İftar " : ", Akşam ") + h[6]
                    + ", Yatsı " + h[7]);
            tablo.addView(row);
        }
    }

    private static final int BASLIK = 0, NORMAL = 1, BUGUN = 2, KADIR_BAR = 3;
    private static final float[] AGIRLIK = {0.62f, 1.28f, 1, 1, 1, 1, 1, 1};
    private static final float TOPLAM_AGIRLIK = 7.9f;
    private int genislik;

    private LinearLayout satir(String[] h, int tur) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Math.max(1, Ui.dp(activity, 1));
        row.setLayoutParams(lp);
        for (int i = 0; i < h.length; i++) {
            TextView tv = hucre(h[i], AGIRLIK[i], tur);
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.MATCH_PARENT, AGIRLIK[i]);
            if (i < h.length - 1) clp.rightMargin = Math.max(1, Ui.dp(activity, 1));
            tv.setLayoutParams(clp);
            if (tur != BASLIK && (i == 2 || i == 6)) tv.setTypeface(Typeface.DEFAULT_BOLD);
            if (ramazan && i == 6) iftarVurgusu(tv, tur);
            row.addView(tv);
        }
        return row;
    }

    /** Ramazan'da İftar sütunu: tema renginde zemin, kalın ve renkli yazı. */
    private void iftarVurgusu(TextView tv, int tur) {
        if (tur == BUGUN) return; // bugünün satırı zaten tam renkli
        int vurgu = Ui.color(activity, R.attr.colAccent);
        if (tur == BASLIK) {
            tv.setBackgroundColor(vurgu);
            tv.setTextColor(Ui.color(activity, R.attr.colOnAccent));
        } else {
            tv.setBackgroundColor(karistir(Ui.color(activity, R.attr.colSurface), vurgu, 0.30f));
            tv.setTextColor(Ui.color(activity, R.attr.colAccentText));
        }
        tv.setTypeface(Typeface.DEFAULT_BOLD);
    }

    static int karistir(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = Math.round(((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Tek satırlık hücre; yazı boyu sütuna sığacak kadar küçültülür (harfler taşmaz, kaymaz). */
    private TextView hucre(String metin, float agirlik, int tur) {
        TextView tv = new TextView(activity);
        tv.setText(metin);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setIncludeFontPadding(false);
        int dikey = Ui.dp(activity, tur == BASLIK ? 9 : 8);
        tv.setPadding(Ui.dp(activity, 1), dikey, Ui.dp(activity, 1), dikey);
        int bg, renk;
        switch (tur) {
            case BASLIK: bg = R.attr.colAccentSoft; renk = R.attr.colAccentText; break;
            case BUGUN: bg = R.attr.colAccent; renk = R.attr.colOnAccent; break;
            case KADIR_BAR: bg = R.attr.colAccentDark; renk = 0; break;
            default: bg = R.attr.colSurface; renk = R.attr.colText; break;
        }
        tv.setBackgroundColor(Ui.color(activity, bg));
        tv.setTextColor(renk == 0 ? 0xFFFFFFFF : Ui.color(activity, renk));
        if (tur != NORMAL) tv.setTypeface(Typeface.DEFAULT_BOLD);
        // Yazı boyu: sistemin yazı büyütmesinden bağımsız (dp), sütun genişliğine göre sığdırılır.
        float sutun = genislik * agirlik / TOPLAM_AGIRLIK - Ui.dp(activity, 3);
        float boy = activity.getResources().getDisplayMetrics().density * 16 * Math.min(scale(), 1.15f);
        android.graphics.Paint p = new android.graphics.Paint(tv.getPaint());
        p.setTypeface(tv.getTypeface() == null ? Typeface.DEFAULT_BOLD
                : Typeface.create(tv.getTypeface(), Typeface.BOLD));
        p.setTextSize(boy);
        float w = p.measureText(metin);
        if (w > sutun && sutun > 0) boy = boy * sutun / w;
        tv.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, boy);
        return tv;
    }
}
