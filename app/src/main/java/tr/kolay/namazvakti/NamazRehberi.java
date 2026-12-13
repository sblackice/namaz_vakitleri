package tr.kolay.namazvakti;

import java.util.ArrayList;
import java.util.List;

/**
 * Namaz kılınışı rehberi (Hanefî mezhebine göre, Diyanet kaynaklarından).
 *
 * K1: Diyanet İşleri Başkanlığı, Namaz İlmihali (Diyanet Yayınları No: 703).
 * K2: Diyanet İşleri Başkanlığı, İslam İlmihali (Yayın No: 334, 2019), "Beş Vakit Namazın Kılınışı".
 * K3: Din İşleri Yüksek Kurulu fetvası, "Kılınış bakımından kadınların namazı ile erkeklerin namazı".
 *
 * Rekât rekât anlatım K2'deki metnin sırası ve sözleri izlenerek yazıldı; erkek-kadın farkları
 * K2 ve K3'ten alındı.
 */
final class NamazRehberi {
    private NamazRehberi() {}

    static final String KAYNAK = "Kaynaklar (Hanefî mezhebine göre):\n"
            + "• Diyanet İşleri Başkanlığı, İslam İlmihali, Diyanet Yayınları No: 334 (2019), "
            + "“Beş Vakit Namazın Kılınışı” bölümü — diniyayinlar.diyanet.gov.tr\n"
            + "• Diyanet İşleri Başkanlığı, Namaz İlmihali, Diyanet Yayınları No: 703\n"
            + "• Din İşleri Yüksek Kurulu, “Kılınış bakımından kadınların namazı ile erkeklerin "
            + "namazı” fetvası — kurul.diyanet.gov.tr\n"
            + "Görseller anlatımı kolaylaştırmak için yapay zekâ ile çizilmiştir; ayrıntıda yazılı "
            + "açıklama esastır.";

    /** Namazın bir hareketi: erkek ve kadın için görsel ve anlatım. */
    static final class Hareket {
        final String ad, erkek, kadin, okunan;
        final int resimErkek, resimKadin;

        Hareket(String ad, int resimErkek, int resimKadin, String erkek, String kadin, String okunan) {
            this.ad = ad;
            this.resimErkek = resimErkek;
            this.resimKadin = resimKadin;
            this.erkek = erkek;
            this.kadin = kadin;
            this.okunan = okunan;
        }
    }

    static final Hareket[] HAREKETLER = {
        new Hareket("1. İftitah tekbiri", R.drawable.namaz_erkek_1_tekbir, R.drawable.namaz_kadin_1_tekbir,
                "Kıbleye dönülüp niyet edilir. Eller kaldırılır; başparmaklar kulak yumuşaklarına "
                        + "değer, avuç içleri kıbleye bakar. “Allâhu Ekber” diyerek namaza başlanır.",
                "Kıbleye dönülüp niyet edilir. Eller, parmak uçları omuz hizasına gelecek şekilde "
                        + "kaldırılır. “Allâhu Ekber” diyerek namaza başlanır.",
                "Niyet, sonra “Allâhu Ekber”."),
        new Hareket("2. Kıyam (ayakta duruş)", R.drawable.namaz_erkek_2_kiyam, R.drawable.namaz_kadin_2_kiyam,
                "Eller göbeğin altında bağlanır: sağ elin başparmağı ve küçük parmağı ile sol elin "
                        + "bileği kavranır.",
                "Eller göğüs üzerinde bağlanır: sağ el sol elin üzerine konur, bilek kavranmaz.",
                "Birinci rekâtta Sübhâneke, Eûzü Besmele, Fâtiha ve bir sûre; diğer rekâtlarda "
                        + "Besmele, Fâtiha (ve gereken rekâtlarda bir sûre)."),
        new Hareket("3. Rükû", R.drawable.namaz_erkek_3_ruku, R.drawable.namaz_kadin_3_ruku,
                "“Allâhu Ekber” diyerek eğilinir. Sırt ve baş düz bir hizada olur, dizler dik "
                        + "tutulur; eller parmaklar açık olarak dizleri kavrar.",
                "“Allâhu Ekber” diyerek eğilinir. Sırt biraz eğik, dizler hafifçe bükük olur; eller "
                        + "parmaklar bitişik olarak dizlerin üzerine konur, dizler kavranmaz.",
                "Üç kere “Sübhâne Rabbiye'l-azîm”."),
        new Hareket("4. Kavme (rükûdan doğrulma)", R.drawable.namaz_erkek_4_kavme, R.drawable.namaz_kadin_4_kavme,
                "“Semiallâhü limen hamideh” diyerek rükûdan doğrulunur ve tam dik durulur.",
                "“Semiallâhü limen hamideh” diyerek rükûdan doğrulunur ve tam dik durulur.",
                "Kalkarken “Semiallâhü limen hamideh”, ayakta “Rabbenâ leke'l-hamd”."),
        new Hareket("5. Secde", R.drawable.namaz_erkek_5_secde, R.drawable.namaz_kadin_5_secde,
                "“Allâhu Ekber” diyerek önce dizler, sonra eller, sonra alın ve burun yere konur. "
                        + "Karın uyluklardan, dirsekler yanlardan uzak tutulur; kollar yere "
                        + "yapıştırılmaz. “Allâhu Ekber” diyerek oturulur, yine “Allâhu Ekber” "
                        + "diyerek ikinci secdeye varılır.",
                "“Allâhu Ekber” diyerek önce dizler, sonra eller, sonra alın ve burun yere konur. "
                        + "Kollar yanlara bitişik, karın uyluklara yapışık tutulur; vücut yere "
                        + "yakın ve toplu durur. “Allâhu Ekber” diyerek oturulur, yine “Allâhu "
                        + "Ekber” diyerek ikinci secdeye varılır.",
                "Her secdede üç kere “Sübhâne Rabbiye'l-âlâ”."),
        new Hareket("6. Oturuş (ka'de)", R.drawable.namaz_erkek_6_oturus, R.drawable.namaz_kadin_6_oturus,
                "Sol ayak yere yatırılıp üzerine oturulur; sağ ayak dik tutulur, parmakları kıbleye "
                        + "bakar. Eller uylukların üzerine konur. Kelime-i şehadette “lâ ilâhe” "
                        + "denirken şehadet parmağı kaldırılır, “illallâh” denirken indirilir.",
                "Ayaklar sağ taraftan dışarı çıkarılarak sol kalça üzerine oturulur. Eller "
                        + "uylukların üzerine konur. Kelime-i şehadette “lâ ilâhe” denirken şehadet "
                        + "parmağı kaldırılır, “illallâh” denirken indirilir.",
                "İlk oturuşta Ettehiyyâtü (bazı sünnetlerde Salli ve Bârik de); son oturuşta "
                        + "Ettehiyyâtü, Allâhümme Salli, Allâhümme Bârik, Rabbenâ Âtinâ ve "
                        + "Rabbenâğfirlî."),
        new Hareket("7. Selam", R.drawable.namaz_erkek_7_selam, R.drawable.namaz_kadin_7_selam,
                "Son oturuştaki dualardan sonra baş önce sağa çevrilir, sonra sola çevrilir.",
                "Son oturuştaki dualardan sonra baş önce sağa çevrilir, sonra sola çevrilir.",
                "Her iki tarafa “Esselâmü aleyküm ve rahmetullâh”."),
    };

    static final String KADIN_NOTU = "Kadınlar ezan okumaz ve kamet getirmez (K2).";

    // Kılınış biçimleri (K2).
    static final int IKI = 0;           // 2 rekât (sabahın sünneti/farzı, öğle-akşam-yatsı son sünnetleri)
    static final int UC_FARZ = 1;       // akşamın farzı
    static final int DORT_FARZ = 2;     // öğle, ikindi, yatsı farzı
    static final int DORT_MUEKKED = 3;  // öğlenin ilk sünneti
    static final int DORT_GAYRI = 4;    // ikindinin sünneti, yatsının ilk sünneti
    static final int VITIR = 5;

    /** Bir vaktin bir bölümü (ör. öğlenin ilk sünneti). */
    static final class Kisim {
        final String ad, niyet, sonra;
        final int rekat, bicim;
        final boolean farz;

        Kisim(String ad, int rekat, int bicim, boolean farz, String niyet, String sonra) {
            this.ad = ad;
            this.rekat = rekat;
            this.bicim = bicim;
            this.farz = farz;
            this.niyet = niyet;
            this.sonra = sonra;
        }
    }

    static final class Vakit {
        final String ad, ozet;
        final Kisim[] kisimlar;

        Vakit(String ad, String ozet, Kisim... kisimlar) {
            this.ad = ad;
            this.ozet = ozet;
            this.kisimlar = kisimlar;
        }
    }

    private static String niyet(String gun, String namaz) {
        return "“Niyet ettim Allah rızası için " + gun + " " + namaz + " kılmaya” diye niyet edilir.";
    }

    private static final String BUGUN = "bugünkü", GECE = "bu gecenin";
    private static final String ENTE = "Selamdan sonra “Allâhümme ente's-selâmü ve minke's-selâm. "
            + "Tebârekte yâ ze'l-celâli ve'l-ikrâm” denir ve sünnet kılınır.";

    static final Vakit[] VAKITLER = {
        new Vakit("Sabah Namazı", "2 rekât sünnet + 2 rekât farz",
                new Kisim("Sünneti", 2, IKI, false, niyet(BUGUN, "sabah namazının sünnetini"), null),
                new Kisim("Farzı", 2, IKI, true, niyet(BUGUN, "sabah namazının farzını"), null)),
        new Vakit("Öğle Namazı", "4 rekât ilk sünnet + 4 rekât farz + 2 rekât son sünnet",
                new Kisim("İlk sünneti", 4, DORT_MUEKKED, false, niyet(BUGUN, "öğle namazının ilk sünnetini"), null),
                new Kisim("Farzı", 4, DORT_FARZ, true, niyet(BUGUN, "öğle namazının farzını"), ENTE),
                new Kisim("Son sünneti", 2, IKI, false, niyet(BUGUN, "öğle namazının son sünnetini"), null)),
        new Vakit("İkindi Namazı", "4 rekât sünnet + 4 rekât farz",
                new Kisim("Sünneti", 4, DORT_GAYRI, false, niyet(BUGUN, "ikindi namazının sünnetini"), null),
                new Kisim("Farzı", 4, DORT_FARZ, true, niyet(BUGUN, "ikindi namazının farzını"), null)),
        new Vakit("Akşam Namazı", "3 rekât farz + 2 rekât sünnet",
                new Kisim("Farzı", 3, UC_FARZ, true, niyet(BUGUN, "akşam namazının farzını"), ENTE),
                new Kisim("Sünneti", 2, IKI, false, niyet(BUGUN, "akşam namazının sünnetini"), null)),
        new Vakit("Yatsı Namazı", "4 rekât ilk sünnet + 4 rekât farz + 2 rekât son sünnet",
                new Kisim("İlk sünneti", 4, DORT_GAYRI, false, niyet(GECE, "yatsı namazının sünnetini"), null),
                new Kisim("Farzı", 4, DORT_FARZ, true, niyet(GECE, "yatsı namazının farzını"), ENTE),
                new Kisim("Son sünneti", 2, IKI, false, niyet(GECE, "yatsı namazının son sünnetini"), null)),
        new Vakit("Vitir Namazı", "3 rekât vacip (yatsıdan sonra kılınır)",
                new Kisim("Vitir", 3, VITIR, false, niyet(GECE, "vitir namazını"), null)),
    };

    private static final String TEKBIR = "“Allâhu Ekber” diyerek iftitah tekbiri alınır ve eller "
            + "bağlanır.";
    private static final String KIYAM_ILK = "Ayakta sırasıyla Sübhâneke, Eûzü Besmele, Fâtiha ve "
            + "bir sûre okunur.";
    private static final String KIYAM_SURE = "Ayakta sırasıyla Besmele, Fâtiha ve bir sûre okunur.";
    private static final String KIYAM_FATIHA = "Ayakta Besmele ile Fâtiha okunur (sûre okunmaz).";
    private static final String RUKU_SECDE = "“Allâhu Ekber” diyerek rükûa varılır ve üç kere "
            + "“Sübhâne Rabbiye'l-azîm” denir. “Semiallâhü limen hamideh” diyerek kalkılır, ayakta "
            + "“Rabbenâ leke'l-hamd” denir. “Allâhu Ekber” diyerek secdeye varılır ve üç kere "
            + "“Sübhâne Rabbiye'l-âlâ” denir. “Allâhu Ekber” diyerek secdeden kalkıp oturulur. Yine "
            + "“Allâhu Ekber” diyerek ikinci secdeye varılır ve üç kere “Sübhâne Rabbiye'l-âlâ” denir.";
    private static final String OTURUS_T = "“Allâhu Ekber” diyerek oturulur; bu oturuşta sadece "
            + "Ettehiyyâtü okunur.";
    private static final String OTURUS_TSB = "“Allâhu Ekber” diyerek oturulur; bu oturuşta "
            + "Ettehiyyâtü, Allâhümme Salli ve Allâhümme Bârik okunur.";
    private static final String SON_OTURUS = "“Allâhu Ekber” diyerek oturulur. Oturuşta sırasıyla "
            + "Ettehiyyâtü, Allâhümme Salli, Allâhümme Bârik, Rabbenâ Âtinâ ve Rabbenâğfirlî okunur. "
            + "Önce başı sağa çevirerek, sonra sola çevirerek “Esselâmü aleyküm ve rahmetullâh” denir.";
    private static final String KUNUT = "Sûreden sonra “Allâhu Ekber” diyerek eller yukarıya "
            + "kaldırılır ve tekrar bağlanır; Kunut duaları okunur. (Kunut duasını bilmeyen, "
            + "“Rabbenâ âtinâ…” duasını veya üç kere “Allâhümmeğfirlî” ya da üç kere “Yâ Rabbi” der.)";

    private static String kalk(int rekat) {
        return "“Allâhu Ekber” diyerek ayağa (" + rekat + ". rekâta) kalkılır ve eller bağlanır.";
    }

    private static String j(String... parcalar) {
        StringBuilder b = new StringBuilder();
        for (String p : parcalar) {
            if (b.length() > 0) b.append(' ');
            b.append(p);
        }
        return b.toString();
    }

    /** Bir bölümün rekât rekât anlatımı; her öğe bir rekâttır. */
    static List<String> rekatlar(Kisim k, boolean erkek) {
        String bas = (k.farz && erkek ? "İkamet getirilir. " : "") + k.niyet + " " + TEKBIR;
        List<String> r = new ArrayList<>();
        switch (k.bicim) {
            case IKI:
                r.add(j(bas, KIYAM_ILK, RUKU_SECDE, kalk(2)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, SON_OTURUS));
                break;
            case UC_FARZ:
                r.add(j(bas, KIYAM_ILK, RUKU_SECDE, kalk(2)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, OTURUS_T, kalk(3)));
                r.add(j(KIYAM_FATIHA, RUKU_SECDE, SON_OTURUS));
                break;
            case DORT_FARZ:
                r.add(j(bas, KIYAM_ILK, RUKU_SECDE, kalk(2)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, OTURUS_T, kalk(3)));
                r.add(j(KIYAM_FATIHA, RUKU_SECDE, kalk(4)));
                r.add(j(KIYAM_FATIHA, RUKU_SECDE, SON_OTURUS));
                break;
            case DORT_MUEKKED:
                r.add(j(bas, KIYAM_ILK, RUKU_SECDE, kalk(2)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, OTURUS_T, kalk(3)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, kalk(4)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, SON_OTURUS));
                break;
            case DORT_GAYRI:
                r.add(j(bas, KIYAM_ILK, RUKU_SECDE, kalk(2)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, OTURUS_TSB, kalk(3)));
                r.add(j(KIYAM_ILK, RUKU_SECDE, kalk(4)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, SON_OTURUS));
                break;
            default: // VITIR
                r.add(j(bas, KIYAM_ILK, RUKU_SECDE, kalk(2)));
                r.add(j(KIYAM_SURE, RUKU_SECDE, OTURUS_T, kalk(3)));
                r.add(j(KIYAM_SURE, KUNUT, RUKU_SECDE, SON_OTURUS));
                break;
        }
        return r;
    }

    /** Bölümün kısa açıklaması (hangi tür, nasıl kılınır). */
    static String tur(Kisim k) {
        switch (k.bicim) {
            case DORT_MUEKKED:
                return "Müekked sünnet: ikinci rekâttaki oturuşta sadece Ettehiyyâtü okunur; üçüncü "
                        + "rekâta Sübhâneke okunmadan, Besmele ile başlanır.";
            case DORT_GAYRI:
                return "Gayr-i müekked sünnet: ikinci rekâttaki oturuşta Ettehiyyâtü, Salli ve Bârik "
                        + "okunur; üçüncü rekâta Sübhâneke ile başlanır.";
            case DORT_FARZ:
            case UC_FARZ:
                return "Farz: üçüncü ve dördüncü rekâtlarda yalnızca Besmele ile Fâtiha okunur.";
            case VITIR:
                return "Vacip: her rekâtta Fâtiha ve sûre okunur; üçüncü rekâtta Kunut duaları okunur.";
            default:
                return null;
        }
    }
}
