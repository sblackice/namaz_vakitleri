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
import android.view.animation.DecelerateInterpolator;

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
    private final float[] nokta = new float[2];
    private final float density;
    private float uzunluk, aralik, rMax;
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
        anim.setDuration(220);
        anim.setInterpolator(new DecelerateInterpolator());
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
        aralik = rMax * 1.62f;
        ip.setStrokeWidth(Math.max(2f, 2.2f * density));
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

        // Boncuklar: ortadaki boncuk (merkez) o an çekilen boncuktur.
        float merkez = uzunluk * 0.40f;
        int adet = (int) (uzunluk / aralik) + 3;
        int ortaIndis = Math.round(merkez / aralik);
        for (int k = adet; k >= -2; k--) { // arkadan öne: sağ üstten sol alta
            float s = merkez + (k - ortaIndis + faz) * aralik;
            if (s < -aralik || s > uzunluk + aralik) continue;
            olcu.getPosTan(Math.max(0, Math.min(uzunluk, s)), nokta, null);
            float r = rMax * olcek(s / uzunluk);
            int id = count + (k - ortaIndis);
            boolean durak = id > 0 && id % DURAK == 0;
            ciz(c, nokta[0], nokta[1], durak ? r * 0.82f : r, durak ? durakRengi() : renk, durak);
        }
    }

    private int durakRengi() {
        // Boncuk koyuysa açık, açıksa koyu durak boncuğu
        return parlaklik(renk) > 0.6f ? 0xFF5A3E2B : 0xFFE2B13C;
    }

    private void ciz(Canvas c, float x, float y, float r, int col, boolean durak) {
        float ry = durak ? r * 1.25f : r; // durak boncuğu biraz uzun (yumurta biçimi)
        c.drawOval(x - r + r * 0.12f, y - ry + r * 0.22f, x + r + r * 0.12f, y + ry + r * 0.22f, golge);
        boncuk.setShader(new RadialGradient(x - r * 0.35f, y - ry * 0.4f, r * 1.45f,
                new int[] {karistir(col, 0xFFFFFFFF, 0.55f), col, karistir(col, 0xFF000000, 0.5f)},
                new float[] {0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawOval(x - r, y - ry, x + r, y + ry, boncuk);
        parlak.setColor(Color.argb(170, 255, 255, 255));
        c.drawOval(x - r * 0.58f, y - ry * 0.66f, x - r * 0.12f, y - ry * 0.30f, parlak);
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
