package com.limelight.binding.input.capture;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Build;
import android.view.PointerIcon;
import android.view.View;

@TargetApi(Build.VERSION_CODES.N)
public class AndroidPointerIconCaptureProvider extends InputCaptureProvider {
    private final View targetView;
    private final Context context;
    private PointerIcon customCursor;
    private boolean cursorGraphicSuppressed;

    public AndroidPointerIconCaptureProvider(Activity activity, View targetView) {
        this.context = activity;
        this.targetView = targetView;
    }

    public static boolean isCaptureProviderSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.N;
    }

    @Override
    public boolean supportsCustomCursor() {
        return true;
    }

    @Override
    public boolean setCustomCursor(Bitmap bitmap, int hotspotX, int hotspotY) {
        if (bitmap == null || bitmap.getWidth() == 0 || bitmap.getHeight() == 0) {
            clearCustomCursor();
            return false;
        }

        float clampedHotspotX = Math.max(0, Math.min(hotspotX, bitmap.getWidth() - 1));
        float clampedHotspotY = Math.max(0, Math.min(hotspotY, bitmap.getHeight() - 1));
        try {
            customCursor = PointerIcon.create(bitmap, clampedHotspotX, clampedHotspotY);
        } catch (RuntimeException e) {
            clearCustomCursor();
            return false;
        }
        if (isCursorVisible && !cursorGraphicSuppressed) {
            targetView.setPointerIcon(customCursor);
        }
        return true;
    }

    @Override
    public void clearCustomCursor() {
        customCursor = null;
        cursorGraphicSuppressed = false;
        if (isCursorVisible) {
            targetView.setPointerIcon(null);
        }
    }

    @Override
    public void hideCursor() {
        cursorGraphicSuppressed = false;
        super.hideCursor();
        targetView.setPointerIcon(PointerIcon.getSystemIcon(context, PointerIcon.TYPE_NULL));
    }

    @Override
    public void showCursor() {
        cursorGraphicSuppressed = false;
        super.showCursor();
        applyVisibleCursor();
    }

    @Override
    public void suppressCursorGraphic() {
        if (!cursorGraphicSuppressed) {
            cursorGraphicSuppressed = true;
            targetView.setPointerIcon(PointerIcon.getSystemIcon(context, PointerIcon.TYPE_NULL));
        }
    }

    @Override
    public void restoreCursorGraphic() {
        if (cursorGraphicSuppressed) {
            cursorGraphicSuppressed = false;
            applyVisibleCursor();
        }
    }

    protected void applyVisibleCursor() {
        if (!isCursorVisible || cursorGraphicSuppressed) {
            return;
        }
        targetView.setPointerIcon(customCursor);
    }
}
