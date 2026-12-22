package tr.kolay.namazvakti;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;

/**
 * Tesbih görünümü: ekranı çapraz geçen bir ipe dizili, parlak (üç boyutlu görünen) boncuklar.
 * Dokunuşta ya da boncukları aşağı doğru çekince bir boncuk ipte kayar ve sayı bir artar.
 * Her 33 boncukta bir, gerçek tesbihlerdeki gibi farklı renkte uzunca bir "durak" boncuğu gelir.
 * Sol üstte büyük sayı, altında hedef ve tur yazar.
 */
public class TesbihView extends View {
    /** Seçilebilen boncuk renkleri (ad, renk). */
    static final String[] RENK_ADLARI = {"Gül", "Kehribar", "Yeşim", "Lacivert", "Abanoz", "İnci"};
    static final int[] RENKLER = {0xFFB8394A, 0xFFD98A1C, 0xFF2E8B5E, 0xFF2F4F9A, 0xFF4A3426, 0xFFE9E4D8};
    /** Durak (ayraç) boncuğunun aralığı. */
    static final int DURAK = 33;

    private final Paint ip = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boncuk = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint golge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint parlak = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint yazi = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path yol = new Path();
    private final PathMeasure olcu = new PathMeasure();
    private final float[] nokta = new float[2], egim = new float[2];
    private final float density;
    private float uzunluk, rMax;
    /** Boncuk yuvalarının ipteki yeri (başlangıçtan uzaklık); ORTA numaralı yuvadaki boncuk çekilmiş olandır. */
    private float[] yuva = new float[0];
    private int orta;
    /** Dinlenirken iki boncuk arasında kalan boşluk (en büyük boncuk yarıçapının oranı). */
    static final float BOSLUK = 0.34f;
    private int count, target = 33, renk = RENKLER[0];
    private boolean locked;
    /** Kayma animasyonu: +1 → 0 (ileri sayınca), −1 → 0 (geri alınca). */
    private float faz;
    private ValueAnimator anim;
    private float downX, downY;

    public TesbihView(Context c, AttributeSet a) {
        super(c, a);
        density = getResources().getDisplayMetrics().density;
        ip.setStyle(Paint.Style.STROKE);
        ip.setStrokeCap(Paint.Cap.ROUND);
        golge.setColor(0x40000000);
        yazi.setFakeBoldText(true);
        setClickable(true);
        setFocusable(true);
    }

    void set(int count, int target, boolean locked) {
        int fark = count - this.count;
        boolean ilk = this.count == 0 && fark > 1; // ilk açılış: kaydırma yok
        this.count = count;
        this.target = Math.max(1, target);
        this.locked = locked;
        if (!ilk && (fark == 1 || fark == -1) && isAttachedToWindow()) kaydir(fark);
        setContentDescription(locked
                ? "Tesbih. Hedefe ulaşıldı: " + count + ". Devam etmek için dokunun."
                : "Tesbih. Sayı " + count + ", hedef " + this.target + ". Saymak için dokunun.");
        invalidate();
    }

    void setRenk(int c) {
        renk = c;
        invalidate();
    }

    int count() { return count; }

    private void kaydir(int yon) {
        if (anim != null) anim.cancel();
        anim = ValueAnimator.ofFloat(yon, 0f);
        anim.setDuration(300);
        anim.setInterpolator(new LinearInterpolator()); // yumuşatma kayma() içinde
        anim.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator va) {
                faz = (Float) va.getAnimatedValue();
                invalidate();
            }
        });
        anim.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (anim != null) anim.cancel();
        faz = 0;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        // İp: sol alttan girip yumuşak bir S çizerek sağ üstten çıkar.
        yol.reset();
        yol.moveTo(-0.15f * w, 0.98f * h);
        yol.cubicTo(0.30f * w, 0.98f * h, 0.62f * w, 0.30f * h, 1.15f * w, 0.18f * h);
        olcu.setPath(yol, false);
        uzunluk = olcu.getLength();
        rMax = Math.min(w * 0.115f, h * 0.10f);
        yuvalariDiz();
        ip.setStrokeWidth(Math.max(2f, 2.2f * density));
    }

    /**
     * Yuvaları ortadan iki yana dizer: komşu iki boncuğun arası, yarıçapları toplamı + boşluktur;
     * böylece boncuklar hiçbir zaman iç içe girmez.
     */
    private void yuvalariDiz() {
        java.util.ArrayList<Float> l = new java.util.ArrayList<Float>();
        float s = uzunluk * 0.42f;
        l.add(s);
        while (s < uzunluk + 3 * rMax) l.add(s = komsu(s, 1));
        s = l.get(0);
        orta = 0;
        while (s > -3 * rMax) {
            l.add(0, s = komsu(s, -1));
            orta++;
        }
        yuva = new float[l.size()];
        for (int i = 0; i < yuva.length; i++) yuva[i] = l.get(i);
    }

    private float komsu(float s, int yon) {
        float r = rMax * olcek(s / uzunluk), d = 2 * r;
        for (int i = 0; i < 6; i++) d = r + rMax * olcek((s + yon * d) / uzunluk) + BOSLUK * rMax;
        return s + yon * d;
    }

    /** Kesirli yuva numarasının ipteki yeri (iki yuva arasında kayarken). */
    private float yer(float i) {
        int a = Math.max(0, Math.min(yuva.length - 2, (int) Math.floor(i)));
        return yuva[a] + (yuva[a + 1] - yuva[a]) * (i - a);
    }

    /**
     * k. boncuğun (0: çekilen) yuvasından uzaklığı. Çekilen boncuk önce gider, sıradakiler arkadan
     * gelir: aralarında gerçek tesbihteki gibi kısa bir süre boş ip görünür. faz: 1 → 0 ileri, −1 → 0 geri.
     */
    static float kayma(float faz, int k) {
        float p = 1 - Math.abs(faz);
        boolean onde = faz >= 0 ? k <= 0 : k > 0;
        float x = Math.max(0f, Math.min(1f, onde ? p / 0.55f : (p - 0.35f) / 0.65f));
        float kalan = (1 - x) * (1 - x);
        return faz >= 0 ? kalan : -kalan;
    }

    /** Test için: verilen fazda görünen komşu boncuklar arasındaki en küçük boşluk (rMax oranı, düz çizgiyle). */
    float enAzBosluk(float f) {
        float enAz = Float.MAX_VALUE, px = 0, py = 0, pr = -1;
        for (int i = 0; i < yuva.length; i++) {
            float s = yer(i + kayma(f, i - orta));
            if (s < 0 || s > uzunluk) continue;
            olcu.getPosTan(s, nokta, null);
            float r = rMax * olcek(s / uzunluk);
            if (pr >= 0) enAz = Math.min(enAz, (float) Math.hypot(nokta[0] - px, nokta[1] - py) - r - pr);
            px = nokta[0]; py = nokta[1]; pr = r;
        }
        return enAz / rMax;
    }

    /** Boncuğun ipteki yerine göre büyüklüğü: ortadaki (çekilen) boncuk en büyük görünür. */
    static float olcek(float t) {
        float x = Math.max(0f, Math.min(1f, t));
        return 0.62f + 0.38f * (float) Math.sin(Math.PI * Math.min(1f, x * 1.25f));
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        if (w == 0 || uzunluk == 0) return;
        int metin = Ui.color(getContext(), R.attr.colText);
        int vurgu = Ui.color(getContext(), R.attr.colAccentText);

        // Sayı ve hedef (sol üst, ipin boş bıraktığı yerde)
        yazi.setTextAlign(Paint.Align.LEFT);
        yazi.setColor(metin);
        yazi.setTextSize(Math.min(w * 0.22f, h * 0.20f));
        float ust = yazi.getTextSize();
        c.drawText(String.valueOf(count), w * 0.05f, ust, yazi);
        yazi.setTextSize(Math.min(w * 0.055f, 22 * density));
        yazi.setColor(vurgu);
        int tur = count / target;
        String alt = locked ? "Hedefe ulaşıldı ✓"
                : (count % target) + " / " + target + (tur > 0 ? "   •   " + tur + ". tur tamam" : "");
        c.drawText(alt, w * 0.055f, ust + yazi.getTextSize() * 1.5f, yazi);

        // İp
        ip.setColor(karistir(renk, 0xFF000000, 0.35f));
        c.drawPath(yol, ip);

        // Boncuklar: ortadaki boncuk (k = 0) o an çekilen boncuktur.
        for (int i = yuva.length - 1; i >= 0; i--) { // arkadan öne: sağ üstten sol alta
            int k = i - orta;
            float s = yer(i + kayma(faz, k));
            if (s < 0 || s > uzunluk) continue;
            olcu.getPosTan(s, nokta, egim);
            float r = rMax * olcek(s / uzunluk);
            int id = count + k;
            boolean durak = id > 0 && id % DURAK == 0;
            ciz(c, nokta[0], nokta[1], durak ? r * 0.82f : r, durak ? durakRengi() : renk, durak);
        }
    }

    private int durakRengi() {
        // Boncuk koyuysa açık, açıksa koyu durak boncuğu
        return parlaklik(renk) > 0.6f ? 0xFF5A3E2B : 0xFFE2B13C;
    }

    private void ciz(Canvas c, float x, float y, float r, int col, boolean durak) {
        float ry = durak ? r * 1.22f : r; // durak boncuğu biraz uzun (yumurta biçimi), ip boyunca yatar
        c.save();
        if (durak) c.rotate((float) Math.toDegrees(Math.atan2(egim[1], egim[0])) + 90, x, y);
        c.drawOval(x - r + r * 0.12f, y - ry + r * 0.22f, x + r + r * 0.12f, y + ry + r * 0.22f, golge);
        boncuk.setShader(new RadialGradient(x - r * 0.35f, y - ry * 0.4f, r * 1.45f,
                new int[] {karistir(col, 0xFFFFFFFF, 0.55f), col, karistir(col, 0xFF000000, 0.5f)},
                new float[] {0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawOval(x - r, y - ry, x + r, y + ry, boncuk);
        parlak.setColor(Color.argb(170, 255, 255, 255));
        c.drawOval(x - r * 0.58f, y - ry * 0.66f, x - r * 0.12f, y - ry * 0.30f, parlak);
        c.restore();
    }

    static int karistir(int a, int b, float t) {
        int r = Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t);
        int g = Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t);
        int bl = Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t);
        return Color.rgb(r, g, bl);
    }

    static float parlaklik(int c) {
        return (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        // Dokunma ya da boncukları herhangi bir yöne çekme: bir sayım (performClick).
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = e.getX();
                downY = e.getY();
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }

    @Override
    public boolean performClick() { return super.performClick(); }
}
