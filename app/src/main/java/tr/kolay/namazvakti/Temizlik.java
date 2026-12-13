package tr.kolay.namazvakti;

/**
 * Abdest, gusül ve teyemmüm (Hanefî mezhebine göre).
 * Kaynak: Diyanet İşleri Başkanlığı, İslam İlmihali (Yayın No: 334, 2019), "Abdest", "Teyemmüm"
 * ve "Gusül" bölümleri. Metin kaynaktaki sıra ve ifadeler izlenerek sadeleştirildi.
 */
final class Temizlik {
    private Temizlik() {}

    static final String KAYNAK = "Kaynak (Hanefî mezhebine göre): Diyanet İşleri Başkanlığı, İslam "
            + "İlmihali, Diyanet Yayınları No: 334 (2019), “Abdest”, “Teyemmüm” ve “Gusül” "
            + "bölümleri — diniyayinlar.diyanet.gov.tr\nGörseller anlatımı kolaylaştırmak için yapay "
            + "zekâ ile çizilmiştir; ayrıntıda yazılı açıklama esastır.";

    /** Bir adım: başlık, anlatım ve (varsa) görsel. */
    static final class Adim {
        final String ad, metin;
        final int resim;

        Adim(String ad, int resim, String metin) {
            this.ad = ad;
            this.resim = resim;
            this.metin = metin;
        }
    }

    static final String[] ABDEST_FARZLARI = {
        "Yüzü bir kere yıkamak (alnın üstünde saçın bittiği yerden çene altına, iki kulak yumuşağı "
                + "arasına kadar).",
        "Elleri ve kolları dirseklerle beraber bir kere yıkamak.",
        "Başın dörtte birini mesh etmek (ıslak elle sıvamak).",
        "Ayakları topuklarla beraber bir kere yıkamak.",
    };

    static final Adim[] ABDEST = {
        new Adim("1. Niyet ve eller", R.drawable.abdest_1_eller,
                "Kollar dirseklerin yukarısına kadar sıvanır; mümkünse kıbleye dönülür. “Niyet ettim "
                        + "Allah rızası için abdest almaya” diye niyet edilir. “Eûzü billâhi "
                        + "mine'ş-şeytâni'r-racîm. Bismillâhi'r-Rahmâni'r-Rahîm” denerek eller "
                        + "bileklere kadar üç kere yıkanır. Parmak araları ovulur; yüzük varsa "
                        + "oynatılarak altı yıkanır."),
        new Adim("2. Ağza su vermek", R.drawable.abdest_2_agiz,
                "Sağ avuçla ağza üç kere su alınır, her defasında iyice çalkalanır."),
        new Adim("3. Burna su vermek", R.drawable.abdest_3_burun,
                "Sağ avuçla buruna üç kere su çekilir; her defasında sol elle sümkürülerek burun "
                        + "temizlenir."),
        new Adim("4. Yüzü yıkamak", R.drawable.abdest_4_yuz,
                "Alnın üst tarafından başlanarak yüzün her tarafı üç kere yıkanır. Sakal varsa "
                        + "parmaklarla aralanır; seyrekse suyun deriye ulaşması sağlanır."),
        new Adim("5. Kolları yıkamak", R.drawable.abdest_5_kollar,
                "Önce sağ kol, sonra sol kol dirseklerle beraber üçer kere yıkanır. Parmak "
                        + "uçlarından dirseklere doğru yıkamak sünnettir."),
        new Adim("6. Başı mesh etmek", R.drawable.abdest_6_bas,
                "Eller ıslatılır; sağ elin içi başın üzerine konularak başın en az dörtte biri "
                        + "mesh edilir. Başın tamamını mesh etmek isteyen, ıslak iki elini başın "
                        + "önünden arkasına doğru götürür. Kulaklardan aşağı sarkan saçların "
                        + "üzerine mesh edilmez."),
        new Adim("7. Kulakları ve boynu mesh etmek", R.drawable.abdest_7_kulak,
                "Şehadet parmaklarıyla kulakların içi, başparmaklarla dışı mesh edilir. Sonra iki "
                        + "elin arkasıyla boyun mesh edilir."),
        new Adim("8. Ayakları yıkamak", R.drawable.abdest_8_ayak,
                "Önce sağ, sonra sol ayak topuklarla beraber üçer kere yıkanır. Yıkamaya parmak "
                        + "uçlarından başlanır; parmak araları sağ ayağın küçük parmağından "
                        + "başlanıp sol ayağın küçük parmağında bitirilerek temizlenir. Sonra kıbleye "
                        + "karşı Kelime-i Şehadet getirilir."),
    };

    static final String[] GUSUL_FARZLARI = {
        "Ağza su alıp çalkalamak.",
        "Buruna su çekip yıkamak.",
        "Bütün vücudu yıkamak.",
    };

    static final String[] GUSUL = {
        "Besmele okunarak “Niyet ettim cünüplükten temizlenmek için yıkanmaya” diye niyet edilir.",
        "Eller bileklere kadar yıkanır; bedende pislik varsa temizlenir, sonra edep yerleri yıkanır.",
        "Namaz abdesti gibi abdest alınır.",
        "Önce başa, sonra sağ omuza, sonra sol omuza, daha sonra vücudun diğer taraflarına üçer "
                + "defa su dökülür. Her döküşte su bedenin her tarafına ulaştırılıp ovulur; iğne "
                + "ucu kadar kuru yer kalmaz.",
        "Suyun saç diplerine, sakal, bıyık ve kaşların altına, göbek boşluğuna, kulakların içine ve "
                + "küpe deliklerine ulaşması sağlanır. Sık yüzükler oynatılır; dişlerin arasındaki "
                + "yemek artıkları temizlenir; suyun bedene ulaşmasına engel olan şeyler giderilir.",
    };

    static final String GUSUL_NOT = "Gusül yaparken dua okunmaz, edep yerleri örtülü değilse "
            + "kıbleye dönülmez ve gereksiz yere konuşulmaz.\n\nGusül şu hâllerde farzdır: erkek ve "
            + "kadının cünüp olması, kadınlarda âdet (aybaşı) hâlinin ve lohusalığın sona ermesi.";

    static final String[] TEYEMMUM_FARZLARI = {
        "Niyet etmek.",
        "Elleri temiz toprağa veya toprak cinsinden bir şeye vurup birinci vuruşta yüzü, ikinci "
                + "vuruşta kolları mesh etmek.",
    };

    static final String TEYEMMUM_NOT = "Abdest almak veya gusletmek için su bulunmadığı ya da "
            + "bulunduğu hâlde kullanılması mümkün olmadığı durumlarda, abdest ve gusül yerine "
            + "teyemmüm edilir. Abdest ile gusül için yapılan teyemmüm aynıdır.";

    static final String[] TEYEMMUM = {
        "Kollar dirseklerin yukarısına kadar sıvanır. Ne için teyemmüm edilecekse ona niyet edilir.",
        "Parmaklar açık hâlde eller temiz toprağa veya toprak cinsinden bir şeyin üzerine konur; "
                + "önce ileri sürülür, sonra geri çekilerek kaldırılır, birbirine hafifçe vurularak "
                + "silkelenir ve ellerin içiyle yüzün tamamı bir kere mesh edilir.",
        "Eller ikinci defa toprağa vurulur; sol elin içiyle sağ kol, sağ elin içiyle sol kol "
                + "dirseklerle beraber bir kere mesh edilir.",
    };
}
