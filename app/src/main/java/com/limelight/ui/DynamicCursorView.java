package com.limelight.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

public final class DynamicCursorView extends View {
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private Bitmap bitmap;
    private int shapeSerial;
    private int hotspotX;
    private int hotspotY;
    private int cursorX;
    private int cursorY;
    private int sourceWidth;
    private int sourceHeight;
    private boolean hostVisible;
    private boolean active;
    private boolean systemPointerActive;

    public DynamicCursorView(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setWillNotDraw(false);
    }

    public void reset() {
        bitmap = null;
        shapeSerial = 0;
        hostVisible = false;
        active = false;
        systemPointerActive = false;
        invalidate();
    }

    public boolean hasShape(int serial) {
        return bitmap != null && shapeSerial == serial;
    }

    public void setShape(int serial, int width, int height, int hotspotX, int hotspotY, byte[] premultipliedBgra) {
        if (width <= 0 || height <= 0 || premultipliedBgra == null ||
                premultipliedBgra.length != width * height * 4) {
            return;
        }

        int[] argb = new int[width * height];
        for (int i = 0, p = 0; i < argb.length; i++, p += 4) {
            int b = premultipliedBgra[p] & 0xFF;
            int g = premultipliedBgra[p + 1] & 0xFF;
            int r = premultipliedBgra[p + 2] & 0xFF;
            int a = premultipliedBgra[p + 3] & 0xFF;
            if (a != 0 && a != 255) {
                r = Math.min(255, (r * 255 + a / 2) / a);
                g = Math.min(255, (g * 255 + a / 2) / a);
                b = Math.min(255, (b * 255 + a / 2) / a);
            }
            argb[i] = (a << 24) | (r << 16) | (g << 8) | b;
        }

        bitmap = Bitmap.createBitmap(argb, width, height, Bitmap.Config.ARGB_8888);
        shapeSerial = serial;
        this.hotspotX = hotspotX;
        this.hotspotY = hotspotY;
        active = false;
        invalidate();
    }

    public Bitmap getCursorBitmap() {
        return bitmap;
    }

    public int getHotspotX() {
        return hotspotX;
    }

    public int getHotspotY() {
        return hotspotY;
    }

    public void setSystemPointerActive(boolean active) {
        if (systemPointerActive != active) {
            systemPointerActive = active;
            invalidate();
        }
    }

    public void setHostState(int serial, int x, int y, int sourceWidth, int sourceHeight, boolean visible) {
        if (!hasShape(serial)) {
            return;
        }
        cursorX = x;
        cursorY = y;
        this.sourceWidth = sourceWidth;
        this.sourceHeight = sourceHeight;
        hostVisible = visible;
        if (!systemPointerActive) {
            invalidate();
        }
    }

    public void setMode(int mode, int serial) {
        setMode(mode, serial, false);
    }

    public void setMode(int mode, int serial, boolean clientAuthoritativePointer) {
        active = (mode == 2 || (clientAuthoritativePointer && mode == 1)) &&
                hasShape(serial);
        invalidate();
    }

    public void predictAbsolute(float viewX, float viewY) {
        predictAbsolute(viewX, viewY, getWidth(), getHeight());
    }

    public void predictAbsolute(float referenceX, float referenceY,
                                int referenceWidth, int referenceHeight) {
        if (!active || systemPointerActive || sourceWidth <= 0 || sourceHeight <= 0 ||
                referenceWidth <= 0 || referenceHeight <= 0) {
            return;
        }

        // Moonlight's absolute input plane uses inclusive pixel coordinates:
        // 0 through referenceSize - 1. Mirror that mapping here so the locally
        // predicted cursor and the host cursor agree at every edge.
        int hotspotSourceX = sourceCoordinateFromReference(
                referenceX, referenceWidth, sourceWidth);
        int hotspotSourceY = sourceCoordinateFromReference(
                referenceY, referenceHeight, sourceHeight);
        cursorX = hotspotSourceX - hotspotX;
        cursorY = hotspotSourceY - hotspotY;
        clampCursorToSource();
        invalidate();
    }

    public void predictRelative(float deltaX, float deltaY, boolean viewCoordinates) {
        if (!active || systemPointerActive || sourceWidth <= 0 || sourceHeight <= 0 || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        if (viewCoordinates) {
            cursorX += Math.round(deltaX * coordinateScale(getWidth(), sourceWidth));
            cursorY += Math.round(deltaY * coordinateScale(getHeight(), sourceHeight));
        } else {
            // Relative mouse packets are already expressed in host desktop
            // pixels. Host state packets quickly correct any OS acceleration.
            cursorX += Math.round(deltaX);
            cursorY += Math.round(deltaY);
        }
        clampCursorToSource();
        invalidate();
    }

    private static int sourceCoordinateFromReference(float coordinate,
                                                     int referenceSize,
                                                     int sourceSize) {
        if (referenceSize <= 1 || sourceSize <= 1) {
            return 0;
        }

        float clamped = Math.max(0, Math.min(coordinate, referenceSize - 1));
        return Math.round(clamped * (sourceSize - 1) / (referenceSize - 1));
    }

    private static float coordinateScale(int referenceSize, int sourceSize) {
        if (referenceSize <= 1 || sourceSize <= 1) {
            return 0;
        }
        return (sourceSize - 1f) / (referenceSize - 1f);
    }

    private void clampCursorToSource() {
        cursorX = Math.max(-hotspotX,
                Math.min(cursorX, sourceWidth - 1 - hotspotX));
        cursorY = Math.max(-hotspotY,
                Math.min(cursorY, sourceHeight - 1 - hotspotY));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!active || systemPointerActive || !hostVisible || bitmap == null || sourceWidth <= 0 || sourceHeight <= 0) {
            return;
        }

        float scaleX = getWidth() / (float) sourceWidth;
        float scaleY = getHeight() / (float) sourceHeight;
        float left = cursorX * scaleX;
        float top = cursorY * scaleY;
        RectF destination = new RectF(
                left,
                top,
                left + bitmap.getWidth() * scaleX,
                top + bitmap.getHeight() * scaleY
        );
        canvas.drawBitmap(bitmap, null, destination, paint);
    }
}
