package tr.kolay.namazvakti;

import android.app.Activity;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.TextView;

/** Ekran yardımcıları. */
final class Ui {
    private Ui() {}

    /** Bütün yazıları kullanıcının seçtiği oranda büyütür. */
    static void scaleText(View v, float scale) {
        if (scale == 1.0f) return;
        if (v instanceof TextView) {
            TextView t = (TextView) v;
            t.setTextSize(TypedValue.COMPLEX_UNIT_PX, t.getTextSize() * scale);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) scaleText(g.getChildAt(i), scale);
        }
    }

    /**
     * Android 15 ve sonrasında uygulama ekranın tamamına (durum çubuğu ve gezinme çubuğunun
     * altına) çizilir. İçeriğin bu çubukların altında kalmaması için kenarlara boşluk verir.
     */
    static void fitSystemBars(Activity activity) {
        final View content = activity.findViewById(android.R.id.content);
        content.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int l, t, r, b;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets i = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    l = i.left; t = i.top; r = i.right; b = i.bottom;
                } else {
                    l = insets.getSystemWindowInsetLeft();
                    t = insets.getSystemWindowInsetTop();
                    r = insets.getSystemWindowInsetRight();
                    b = insets.getSystemWindowInsetBottom();
                }
                v.setPadding(l, t, r, b);
                return insets;
            }
        });
        content.requestApplyInsets();
    }
}
