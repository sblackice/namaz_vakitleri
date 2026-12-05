package tr.kolay.namazvakti;

import android.content.Context;
import android.hardware.GeomagneticField;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Surface;
import android.view.ViewGroup;
import android.widget.TextView;

/**
 * Kıble Pusulası: seccade üzerinde Kâbe yönünü gösteren ok. İnternet gerekmez.
 *
 * Yön hesabı:
 * 1. Önce "dönüş vektörü" sensörü (jiroskoplu telefonlar), yoksa "jeomanyetik dönüş vektörü",
 *    o da yoksa ivmeölçer + manyetik alan sensörü kullanılır.
 * 2. Telefon düz, eğik veya dik tutulsa da doğru sonuç için hem ekranın üst kenarının hem de
 *    telefonun arka yüzünün baktığı yön birlikte hesaba katılır (bkz. headingFromMatrix).
 * 3. Manyetik kuzey, bulunulan yerin sapma açısıyla gerçek kuzeye çevrilir.
 *
 * Kendi kendini düzeltme (bazı telefonlarda gösterge zamanla kayıyor, uygulamayı kapatıp
 * açınca düzeliyordu):
 * - Dönüş vektörü sensörünün yönü, ivmeölçer + manyetik alan sensöründen ayrıca hesaplanan
 *   yönle sürekli karşılaştırılır. Telefon sabitken ikisi 3 saniyeden uzun süre 25°'den fazla
 *   ayrışırsa sensörler kapatılıp yeniden açılır (uygulamayı yeniden başlatmakla aynı etki).
 *   Yeniden açmadan sonra da ayrışma sürerse, manyetik alan sensörünün yönü gösterilir.
 * - 2,5 saniye boyunca hiç sensör verisi gelmezse sensörler yeniden açılır.
 * - Manyetik alan dünyanınkinden çok farklıysa (yakında mıknatıs/metal) uyarı gösterilir.
 * - "Pusulayı Yenile" düğmesi aynı sıfırlamayı elle yapar.
 */
final class QiblaPage extends Page implements SensorEventListener {
    private static final float SMOOTH = 0.25f;
    /** İki ölçüm arasında kabul edilen en büyük fark ve bu farkın sürmesi gereken süre. */
    static final float DIVERGE_DEG = 25f;
    static final long DIVERGE_MS = 3000;
    /** Telefonun "sabit" sayılması için yön bu süre boyunca 8°'den az değişmeli. */
    static final long STILL_MS = 1500;
    /** Bu kadar süre veri gelmezse sensörler yeniden açılır. */
    static final long STALL_MS = 2500;
    /** Kendiliğinden iki sıfırlama arasında en az bu kadar beklenir. */
    static final long AUTO_RESET_GAP_MS = 15000;
    /** Dünyanın manyetik alanı yaklaşık 25–65 µT; bunun dışı yakında mıknatıs/metal demektir. */
    static final float FIELD_MIN = 20f, FIELD_MAX = 75f;

    private final SensorManager sm;
    private final Sensor rotation, accel, magnetic;
    private final QiblaView qiblaView;
    private final TextView angleText, stateText, headingText;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final float[] matrix = new float[9];
    private final float[] amMatrix = new float[9];
    private final float[] gravity = new float[3];
    private final float[] geomag = new float[3];
    private boolean haveGravity, haveGeomag;
    private float qibla;
    private float declination;
    private double sx, sy;           // yumuşatılmış yön (birim vektör)
    private boolean first = true;
    private boolean visible;
    private int accuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH;
    private float field = Float.NaN; // manyetik alan şiddeti (µT)
    private long lastEventAt, divergeSince, stillSince, lastResetAt = -AUTO_RESET_GAP_MS;
    private float stillAnchor = Float.NaN;
    private boolean preferMagnetic;  // sıfırlamadan sonra da ayrışma sürdüyse
    private int resets;

    private final Runnable watchdog = new Runnable() {
        @Override public void run() {
            if (!visible) return;
            if (SystemClock.uptimeMillis() - lastEventAt > STALL_MS) restartSensors();
            handler.postDelayed(this, 1000);
        }
    };

    QiblaPage(MainActivity a, ViewGroup parent) {
        super(a, parent, R.layout.page_qibla);
        qiblaView = (QiblaView) view.findViewById(R.id.qibla_view);
        angleText = (TextView) view.findViewById(R.id.qibla_angle);
        stateText = (TextView) view.findViewById(R.id.qibla_state);
        headingText = (TextView) view.findViewById(R.id.qibla_heading);
        view.findViewById(R.id.qibla_reset).setOnClickListener(new android.view.View.OnClickListener() {
            @Override public void onClick(android.view.View v) {
                preferMagnetic = false;
                restartSensors();
            }
        });
        sm = (SensorManager) a.getSystemService(Context.SENSOR_SERVICE);
        Sensor rv = null, acc = null, mag = null;
        if (sm != null) {
            rv = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
            if (rv == null) rv = sm.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR);
            mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            acc = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (rv == null && (acc == null || mag == null)) acc = mag = null;
        }
        rotation = rv;
        accel = acc;
        magnetic = mag;
    }

    boolean hasCompass() { return rotation != null || (accel != null && magnetic != null); }

    /** Kaç kez sensörler sıfırlandı (test ve tanı için). */
    int resets() { return resets; }

    boolean prefersMagnetic() { return preferMagnetic; }

    @Override
    void onShow() {
        visible = true;
        preferMagnetic = false;
        resetState();
        headingText.setText("");
        if (!Prefs.hasLocation(activity)) {
            Ui.header(view, "Kolay Namaz Vakti", "Kıble Pusulası");
            angleText.setText("Önce Ana Sayfa'dan şehrinizi seçin.");
            stateText.setText("");
            qiblaView.set(0, 0, false);
            return;
        }
        Ui.header(view, Prefs.placeName(activity), "Kıble Pusulası");
        double lat = Prefs.lat(activity), lon = Prefs.lon(activity);
        qibla = (float) PrayerCalc.qibla(lat, lon);
        declination = new GeomagneticField((float) lat, (float) lon, 0, Clock.now()).getDeclination();
        angleText.setText(Prefs.placeName(activity) + " için Kıble açısı: " + Math.round(qibla)
                + "° (kuzeyden saat yönünde)");
        qiblaView.set(qibla, 0, false);
        if (!hasCompass()) {
            stateText.setText("Telefonunuzda pusula bulunamadı. Ok, kuzey yukarıdayken geçerlidir.");
            return;
        }
        stateText.setText("Pusula hazırlanıyor…");
        register();
        handler.removeCallbacks(watchdog);
        handler.postDelayed(watchdog, 1000);
    }

    @Override
    void onHide() {
        visible = false;
        handler.removeCallbacks(watchdog);
        if (sm != null) sm.unregisterListener(this);
    }

    private void resetState() {
        first = true;
        haveGravity = haveGeomag = false;
        accuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH;
        field = Float.NaN;
        divergeSince = 0;
        stillSince = SystemClock.uptimeMillis();
        stillAnchor = Float.NaN;
        lastEventAt = SystemClock.uptimeMillis();
    }

    private void register() {
        if (rotation != null) sm.registerListener(this, rotation, SensorManager.SENSOR_DELAY_UI);
        if (accel != null) sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI);
        if (magnetic != null) sm.registerListener(this, magnetic, SensorManager.SENSOR_DELAY_UI);
    }

    /** Sensörleri kapatıp yeniden açar: uygulamayı kapatıp açmakla aynı etki. */
    void restartSensors() {
        if (sm == null || !visible || !hasCompass()) return;
        sm.unregisterListener(this);
        resetState();
        lastResetAt = SystemClock.uptimeMillis();
        resets++;
        qiblaView.set(qibla, 0, false);
        stateText.setText("Pusula yeniden ayarlanıyor…");
        register();
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        lastEventAt = SystemClock.uptimeMillis();
        int type = e.sensor.getType();
        if (type == Sensor.TYPE_ACCELEROMETER) {
            lowPass(e.values, gravity, haveGravity);
            haveGravity = true;
            if (rotation != null && !preferMagnetic) return;
            if (!haveGeomag || !SensorManager.getRotationMatrix(matrix, null, gravity, geomag)) return;
        } else if (type == Sensor.TYPE_MAGNETIC_FIELD) {
            accuracy = e.accuracy;
            field = (float) Math.sqrt(e.values[0] * e.values[0] + e.values[1] * e.values[1]
                    + e.values[2] * e.values[2]);
            lowPass(e.values, geomag, haveGeomag);
            haveGeomag = true;
            if (rotation != null && !preferMagnetic) return;
            if (!haveGravity || !SensorManager.getRotationMatrix(matrix, null, gravity, geomag)) return;
        } else {
            SensorManager.getRotationMatrixFromVector(matrix, e.values);
            if (preferMagnetic) return;
        }
        int rot = displayRotation();
        float magneticHeading = headingFromMatrix(matrix, rot);
        if (Float.isNaN(magneticHeading)) return;
        if (rotation != null && !preferMagnetic) {
            int before = resets;
            checkAgainstMagnetometer(magneticHeading, rot);
            // Bu ölçüm, sensörleri sıfırlattıysa veya manyetiğe geçirttiyse artık güvenilmez.
            if (preferMagnetic || resets != before) return;
        }
        update(magneticHeading + declination);
    }

    /** Dönüş vektörünün yönünü manyetik alan sensörüyle karşılaştırır; uzun süre ayrışırsa düzeltir. */
    private void checkAgainstMagnetometer(float rvHeading, int rot) {
        long now = SystemClock.uptimeMillis();
        if (Float.isNaN(stillAnchor) || angleDiff(rvHeading, stillAnchor) > 8f) {
            stillAnchor = rvHeading;
            stillSince = now;
        }
        if (!haveGravity || !haveGeomag || !fieldNormal()
                || accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
                || !SensorManager.getRotationMatrix(amMatrix, null, gravity, geomag)) {
            divergeSince = 0;
            return;
        }
        float am = headingFromMatrix(amMatrix, rot);
        boolean still = now - stillSince >= STILL_MS;
        if (Float.isNaN(am) || !still || angleDiff(rvHeading, am) <= DIVERGE_DEG) {
            divergeSince = 0;
            return;
        }
        if (divergeSince == 0) {
            divergeSince = now;
        } else if (now - divergeSince >= DIVERGE_MS) {
            if (now - lastResetAt >= AUTO_RESET_GAP_MS) {
                restartSensors();
            } else {
                // Yeniden açmak da düzeltmedi: manyetik alan sensörünün yönüne geçilir.
                preferMagnetic = true;
                divergeSince = 0;
                first = true; // gösterge eski yönden kaymadan yeni yöne geçsin
            }
        }
    }

    boolean fieldNormal() { return Float.isNaN(field) || (field >= FIELD_MIN && field <= FIELD_MAX); }

    static float angleDiff(float a, float b) {
        float d = Math.abs(((a - b) % 360f + 540f) % 360f - 180f);
        return d;
    }

    private static void lowPass(float[] in, float[] out, boolean have) {
        for (int i = 0; i < 3; i++) out[i] = have ? out[i] + 0.2f * (in[i] - out[i]) : in[i];
    }

    @SuppressWarnings("deprecation")
    private int displayRotation() {
        try {
            return activity.getWindowManager().getDefaultDisplay().getRotation();
        } catch (RuntimeException ex) {
            return Surface.ROTATION_0;
        }
    }

    /** Yeni ölçülen yönü (gerçek kuzeyden derece) yumuşatarak ekrana yansıtır. */
    void update(float trueHeading) {
        double a = Math.toRadians(trueHeading);
        if (first) {
            sx = Math.sin(a);
            sy = Math.cos(a);
            first = false;
        } else {
            sx += SMOOTH * (Math.sin(a) - sx);
            sy += SMOOTH * (Math.cos(a) - sy);
        }
        float h = (float) ((Math.toDegrees(Math.atan2(sx, sy)) + 360.0) % 360.0);
        qiblaView.set(qibla, h, true);
        String line = "Telefonun baktığı yön: " + Math.round(h) % 360 + "°";
        String warn = null;
        if (!fieldNormal()) {
            warn = "Yakında mıknatıs veya metal var (mıknatıslı kılıf, hoparlör, araç tutucu…). "
                    + "Pusula yanlış gösterebilir; ondan uzaklaşın.";
        } else if (accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            warn = "Pusula ayarsız olabilir: telefonu havada 8 çizer gibi birkaç kez sallayın.";
        }
        if (warn != null) {
            SpannableString w = new SpannableString(line + "\n" + warn);
            w.setSpan(new ForegroundColorSpan(Ui.color(activity, R.attr.colWarn)), line.length() + 1,
                    w.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            headingText.setText(w);
        } else {
            headingText.setText(line);
        }
        boolean ok = qiblaView.aligned();
        if (ok) {
            SpannableString s = new SpannableString("✓ Kıble yönündesiniz.");
            s.setSpan(new ForegroundColorSpan(Ui.color(activity, R.attr.colAccentText)), 0, 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            stateText.setText(s);
        } else {
            stateText.setText(turnHint(qiblaView.arrowAngle()));
        }
        stateText.setTextColor(Ui.color(activity, R.attr.colText));
    }

    /**
     * Telefonun baktığı yön (manyetik kuzeyden, saat yönünde derece).
     * R: cihaz eksenlerini dünya eksenlerine (Doğu, Kuzey, Yukarı) çeviren 3x3 matris.
     * Ekranın üst kenarının yatay izdüşümü (telefon düzken) ile telefonun arka yüzünün yatay
     * izdüşümü (telefon dikken) toplanır; eğik tutuşta ikisi aynı yönü gösterir.
     * Telefon yan çevrilmişse (ekran döndüyse) "ekranın üstü" ona göre seçilir.
     * Hesaplanamıyorsa NaN döner.
     */
    static float headingFromMatrix(float[] r, int displayRotation) {
        float ux = 0, uy = 1; // ekranın üstü, cihaz ekseninde
        switch (displayRotation) {
            case Surface.ROTATION_90: ux = 1; uy = 0; break;
            case Surface.ROTATION_180: ux = 0; uy = -1; break;
            case Surface.ROTATION_270: ux = -1; uy = 0; break;
            default: break;
        }
        double east = r[0] * ux + r[1] * uy - r[2];
        double north = r[3] * ux + r[4] * uy - r[5];
        if (Math.hypot(east, north) < 1e-3) return Float.NaN;
        return (float) ((Math.toDegrees(Math.atan2(east, north)) + 360.0) % 360.0);
    }

    /** Okun ekrandaki açısına göre: kaç derece, hangi yöne dönülmeli. */
    static String turnHint(float arrow) {
        if (arrow <= 180f) return "Sağa doğru dönün ↻ (" + Math.round(arrow) + "°)";
        return "Sola doğru dönün ↺ (" + Math.round(360f - arrow) + "°)";
    }

    @Override
    public void onAccuracyChanged(Sensor s, int acc) {
        // Bazı telefonlar dönüş sensörünün doğruluğunu hep "güvenilmez" bildirir; bu yüzden
        // yalnızca manyetik alan sensörünün ayar durumuna bakılır.
        if (s.getType() != Sensor.TYPE_MAGNETIC_FIELD) return;
        boolean wasLow = accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW;
        accuracy = acc;
        // Ayar (kalibrasyon) yeni tamamlandıysa birleşik yön eski hatayı taşıyabilir: tazele.
        if (wasLow && acc >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM && rotation != null && visible
                && SystemClock.uptimeMillis() - lastResetAt >= AUTO_RESET_GAP_MS) {
            restartSensors();
        }
    }
}
