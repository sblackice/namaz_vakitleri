package tr.kolay.namazvakti;

import android.content.Context;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Kur'an-ı Kerim verisi (assets/kuran, tools/kuran_tam_uret.py ile üretilir).
 * Arapça: Tanzil Projesi (Uthmani 1.1). Okunuş: Tanzil tr.transliteration (Muhammet Abay).
 * Meal: QuranEnc.com Rowwad Tercüme Merkezi (turkish_rwwad 1.0.4). Metinler değiştirilmez.
 */
final class Kuran {
    private Kuran() {}

    static final String KAYNAK =
            "Arapça metin: Tanzil Projesi (tanzil.net), Uthmani metin 1.1, CC BY 3.0; değiştirilmeden kullanılmıştır.\n"
            + "Türkçe okunuş: \"Çeviriyazı\", Muhammet Abay (Tanzil, tr.transliteration).\n"
            + "Meal: QuranEnc.com, Rowwad Tercüme Merkezi Türkçe çevirisi (sürüm 1.0.4).";

    static final class Sure {
        final int no, ayetSayisi;
        final String ad, arapcaAd;
        final boolean mekki;
        Sure(int no, String ad, String arapcaAd, int ayetSayisi, boolean mekki) {
            this.no = no; this.ad = ad; this.arapcaAd = arapcaAd;
            this.ayetSayisi = ayetSayisi; this.mekki = mekki;
        }
    }

    static final class Ayet {
        final int no;
        final String arapca, okunus, meal, dipnot;
        Ayet(int no, String arapca, String okunus, String meal, String dipnot) {
            this.no = no; this.arapca = arapca; this.okunus = okunus; this.meal = meal; this.dipnot = dipnot;
        }
    }

    private static List<Sure> sureler;

    static synchronized List<Sure> sureler(Context c) {
        if (sureler == null) {
            List<Sure> l = new ArrayList<>();
            for (String[] p : satirlar(c, "sureler.txt", null)) {
                l.add(new Sure(Integer.parseInt(p[0]), p[1], p[2], Integer.parseInt(p[3]),
                        "makkah".equals(p[4])));
            }
            sureler = l;
        }
        return sureler;
    }

    /** Bir surenin ayetleri (Arapça, okunuş, meal ve varsa dipnot). */
    static List<Ayet> ayetler(Context c, int sure) {
        String on = sure + "|";
        List<String[]> ar = satirlar(c, "arapca.txt", on), tl = satirlar(c, "okunus.txt", on),
                ml = satirlar(c, "meal.txt", on), dn = satirlar(c, "dipnot.txt", on);
        List<Ayet> l = new ArrayList<>(ar.size());
        for (int i = 0; i < ar.size(); i++) {
            String not = "";
            for (String[] d : dn) {
                if (d[1].equals(ar.get(i)[1])) not = d[2];
            }
            l.add(new Ayet(Integer.parseInt(ar.get(i)[1]), ar.get(i)[2], tl.get(i)[2], ml.get(i)[2], not));
        }
        return l;
    }

    /** Surenin başındaki besmele (Fâtiha ve Tevbe'de yoktur; Fâtiha'da 1. ayettir). */
    static String besmele(Context c, int sure) {
        List<String[]> l = satirlar(c, "besmele.txt", sure + "|");
        return l.isEmpty() ? "" : l.get(0)[2];
    }

    /** Dosyadaki "#" ile başlamayan satırları "|" ile böler; önek verilirse yalnız o sure. */
    private static List<String[]> satirlar(Context c, String dosya, String onek) {
        List<String[]> l = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                c.getAssets().open("kuran/" + dosya), StandardCharsets.UTF_8))) {
            String line;
            boolean bulundu = false;
            while ((line = r.readLine()) != null) {
                if (line.isEmpty() || line.charAt(0) == '#') continue;
                if (onek != null) {
                    if (!line.startsWith(onek)) {
                        if (bulundu) break; // sureler sıralı: o sure bitti
                        continue;
                    }
                    bulundu = true;
                }
                String[] p = line.split("\\|", onek == null ? -1 : 3);
                if (onek != null) p[2] = coz(p[2]);
                l.add(p);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Kur'an verisi okunamadı: " + dosya, e);
        }
        return l;
    }

    /** Dosyada \n olarak saklanan satır sonlarını geri çevirir. */
    static String coz(String t) {
        if (t.indexOf('\\') < 0) return t;
        StringBuilder b = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (ch == '\\' && i + 1 < t.length()) {
                char n = t.charAt(++i);
                b.append(n == 'n' ? '\n' : n);
            } else {
                b.append(ch);
            }
        }
        return b.toString();
    }
}
