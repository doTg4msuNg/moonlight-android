package com.limelight.binding.input.capture;

import android.graphics.Bitmap;
import android.view.MotionEvent;

public abstract class InputCaptureProvider {
    protected boolean isCapturing;
    protected boolean isCursorVisible;

    public void enableCapture() {
        isCapturing = true;
        hideCursor();
    }
    public void disableCapture() {
        isCapturing = false;
        showCursor();
    }

    public void destroy() {}

    public boolean isCapturingEnabled() {
        return isCapturing;
    }

    public boolean isCapturingActive() {
        return isCapturing;
    }

    public boolean isCursorVisible() {
        return isCursorVisible;
    }

    public void showCursor() {
        isCursorVisible = true;
    }

    public void hideCursor() {
        isCursorVisible = false;
    }

    /**
     * Returns whether this provider can render a host-supplied cursor bitmap
     * using Android's native system pointer path.
     */
    public boolean supportsCustomCursor() {
        return false;
    }

    /**
     * Installs a host-supplied cursor shape for subsequent showCursor() calls.
     * Providers without native pointer icon support intentionally ignore it.
     */
    public boolean setCustomCursor(Bitmap bitmap, int hotspotX, int hotspotY) {
        return false;
    }

    /** Restores the platform's default pointer icon. */
    public void clearCustomCursor() {}

    /** Hides only the cursor graphic without changing pointer capture state. */
    public void suppressCursorGraphic() {}

    /** Restores the cursor graphic after suppressCursorGraphic(). */
    public void restoreCursorGraphic() {}

    public boolean eventHasRelativeMouseAxes(MotionEvent event) {
        return false;
    }

    public float getRelativeAxisX(MotionEvent event, int pointerIndex) {
        return 0;
    }

    public float getRelativeAxisX(MotionEvent event) {
        return getRelativeAxisX(event, 0);
    }

    public float getRelativeAxisY(MotionEvent event, int pointerIndex) {
        return 0;
    }

    public float getRelativeAxisY(MotionEvent event) {
        return getRelativeAxisY(event, 0);
    }

    public void onWindowFocusChanged(boolean focusActive) {}
}
