package tr.kolay.namazvakti;

/**
 * 32 Farz: halk arasında ve ilmihal geleneğinde bir arada öğretilen farzlar
 * (imanın şartları 6, İslam'ın şartları 5, namazın farzları 12, abdestin farzları 4,
 * guslün farzları 3, teyemmümün farzları 2).
 * Kaynak: Diyanet İşleri Başkanlığı, İslam İlmihali (Yayın No: 334, 2019): "İman Esasları"
 * (Amentü), "Hac" (İslam'ın beş esası hadisi), "Namazın Farzları", "Abdestin Farzları",
 * "Guslün Farzları", "Teyemmümün Farzları".
 */
final class Farzlar {
    private Farzlar() {}

    static final class Grup {
        final String ad;
        final String[] maddeler;

        Grup(String ad, String... maddeler) {
            this.ad = ad;
            this.maddeler = maddeler;
        }
    }

    static final Grup[] GRUPLAR = {
        new Grup("İmanın şartları (6)",
                "Allah'a inanmak.",
                "Meleklere inanmak.",
                "Kitaplara inanmak.",
                "Peygamberlere inanmak.",
                "Ahiret gününe inanmak.",
                "Kadere, hayır ve şerrin Allah'ın yaratmasıyla olduğuna inanmak."),
        new Grup("İslam'ın şartları (5)",
                "Kelime-i Şehadet getirmek: Allah'tan başka ilah olmadığına ve Muhammed'in (s.a.s.) "
                        + "Allah'ın Resulü olduğuna şahitlik etmek.",
                "Namaz kılmak.",
                "Zekât vermek (zengin olanın).",
                "Kâbe'yi haccetmek (gücü yetenin).",
                "Ramazan orucunu tutmak."),
        new Grup("Namazın farzları (12) — dışındakiler (şartları)",
                "Hadesten taharet: abdestsizlik ve cünüplükten temizlenmek (abdest almak, gerekirse "
                        + "gusletmek).",
                "Necasetten taharet: beden, elbise ve namaz kılınacak yeri pislikten temizlemek.",
                "Setr-i avret: örtülmesi gereken yerleri örtmek. Erkekte göbek altından dizkapağına "
                        + "kadar (dizkapağı dâhil); kadında yüz, eller ve ayaklar dışında bütün vücut.",
                "İstikbal-i kıble: kıbleye dönmek.",
                "Vakit: namazı kendi vaktinde kılmak.",
                "Niyet: hangi namazı kılacağını bilmek ve Allah için kılmaya niyet etmek."),
        new Grup("Namazın farzları (12) — içindekiler (rükünleri)",
                "İftitah tekbiri: namaza “Allâhu Ekber” diyerek başlamak.",
                "Kıyam: ayakta durmak.",
                "Kıraat: ayakta Kur'an okumak.",
                "Rükû: eller dizlere erişecek kadar eğilmek.",
                "Sücud: secdeye varmak.",
                "Ka'de-i ahîre: namazın sonunda Ettehiyyâtü okunacak kadar oturmak."),
        new Grup("Abdestin farzları (4)", Temizlik.ABDEST_FARZLARI),
        new Grup("Guslün farzları (3)", Temizlik.GUSUL_FARZLARI),
        new Grup("Teyemmümün farzları (2)", Temizlik.TEYEMMUM_FARZLARI),
    };

    static final String KAYNAK = "Kaynak (Hanefî mezhebine göre): Diyanet İşleri Başkanlığı, İslam "
            + "İlmihali, Diyanet Yayınları No: 334 (2019) — diniyayinlar.diyanet.gov.tr\n"
            + "“32 farz” adı ilmihal geleneğindeki bir derlemedir; maddelerin her biri kaynaktaki "
            + "ilgili bölümlerden alınmıştır.";

    static int toplam() {
        int t = 0;
        for (Grup g : GRUPLAR) t += g.maddeler.length;
        return t;
    }
}
