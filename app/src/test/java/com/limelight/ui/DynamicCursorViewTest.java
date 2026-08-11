package com.limelight.ui;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {33})
public class DynamicCursorViewTest {
    private DynamicCursorView view;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        view = new DynamicCursorView(context);
        view.layout(0, 0, 200, 100);
    }

    @Test
    public void storesHostTopLeftInSourceCoordinates() throws Exception {
        view.setShape(7, 1, 1, 0, 0, opaqueWhiteBgra());
        view.setHostState(7, 10, 20, 100, 50, true);
        view.setMode(2, 7);

        assertEquals(10, getIntField("cursorX"));
        assertEquals(20, getIntField("cursorY"));
        assertEquals(100, getIntField("sourceWidth"));
        assertEquals(50, getIntField("sourceHeight"));
    }

    @Test
    public void predictsAbsolutePositionUsingHotspot() throws Exception {
        view.setShape(9, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(9, 0, 0, 100, 50, true);
        view.setMode(2, 9);
        view.predictAbsolute(100, 50);

        // View center maps to source hotspot (50, 25), so the 3x4 hotspot
        // offset places the image top-left at source coordinate (47, 21).
        assertEquals(47, getIntField("cursorX"));
        assertEquals(21, getIntField("cursorY"));
    }

    @Test
    public void absolutePredictionUsesInclusivePixelEdges() throws Exception {
        view.setShape(10, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(10, 0, 0, 100, 50, true);
        view.setMode(2, 10);

        view.predictAbsolute(200, 100);

        // Coordinates at or beyond the reference plane edge must land on the
        // final source pixel, with the cursor image offset by its hotspot.
        assertEquals(96, getIntField("cursorX"));
        assertEquals(45, getIntField("cursorY"));

        view.predictAbsolute(-5, -5);
        assertEquals(-3, getIntField("cursorX"));
        assertEquals(-4, getIntField("cursorY"));
    }

    @Test
    public void predictionDoesNotRevealHostHiddenCursor() throws Exception {
        view.setShape(12, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(12, 20, 10, 100, 50, false);
        view.setMode(2, 12);

        view.predictRelative(5, 3, false);
        assertFalse(getBooleanField("hostVisible"));

        view.predictAbsolute(100, 50);
        assertFalse(getBooleanField("hostVisible"));
    }

    @Test
    public void systemPointerPathDisablesOverlayPrediction() throws Exception {
        view.setShape(14, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(14, 20, 10, 100, 50, true);
        view.setMode(2, 14);
        view.setSystemPointerActive(true);

        view.predictRelative(30, 20, false);

        assertEquals(20, getIntField("cursorX"));
        assertEquals(10, getIntField("cursorY"));
        assertTrue(getBooleanField("systemPointerActive"));
    }

    @Test
    public void legacyModeStopsDrawing() throws Exception {
        view.setShape(11, 1, 1, 0, 0, opaqueWhiteBgra());
        view.setHostState(11, 5, 5, 100, 50, true);
        view.setMode(0, 11);

        assertFalse(getBooleanField("active"));
    }

    @Test
    public void authoritativePointerStaysReadyDuringShapeHandoff() throws Exception {
        view.setShape(15, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(15, 20, 10, 100, 50, true);

        view.setMode(1, 15, true);

        assertTrue(getBooleanField("active"));
    }

    @Test
    public void authoritativePointerIgnoresDelayedHostPositionUntilExplicitSync() throws Exception {
        view.setShape(21, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(21, 20, 10, 100, 50, true);
        view.setMode(1, 21, true);
        view.setSystemPointerActive(false);

        view.predictRelative(7, 5, false);
        assertEquals(27, getIntField("cursorX"));
        assertEquals(15, getIntField("cursorY"));

        // Delayed host states must not reconcile the locally controlled
        // native pointer back to an older position.
        view.setHostState(21, 4, 3, 100, 50, true);
        assertEquals(27, getIntField("cursorX"));
        assertEquals(15, getIntField("cursorY"));

        // Apollo transitions PREPARED (1) to ACTIVE (2). Position authority
        // must survive that handoff for the physical native-pointer mode.
        view.setMode(2, 21, true);
        view.setHostState(21, 60, 30, 100, 50, true);
        assertEquals(27, getIntField("cursorX"));
        assertEquals(15, getIntField("cursorY"));

        assertTrue(view.synchronizeToLatestHostPosition());
        assertEquals(60, getIntField("cursorX"));
        assertEquals(30, getIntField("cursorY"));
        assertEquals(63, view.getCursorHotspotSourceX());
        assertEquals(34, view.getCursorHotspotSourceY());
        assertEquals(100, view.getSourceWidth());
        assertEquals(50, view.getSourceHeight());
    }

    @Test
    public void hostTrackingTakesOverImmediatelyAndSurvivesRuntimeModeChanges() throws Exception {
        view.setShape(22, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(22, 20, 10, 100, 50, true);
        view.setMode(2, 22, true);

        view.predictRelative(7, 5, false);
        assertEquals(27, getIntField("cursorX"));
        assertEquals(15, getIntField("cursorY"));

        // The authoritative native-pointer path retains its local position,
        // but still caches the latest actual Windows position.
        view.setHostState(22, 24, 12, 100, 50, true);
        assertEquals(27, getIntField("cursorX"));
        assertEquals(15, getIntField("cursorY"));

        // Entering a trackpad mode mid-stream immediately adopts that cached
        // host position and disables local movement prediction.
        view.setHostPositionTrackingEnabled(true);
        assertEquals(24, getIntField("cursorX"));
        assertEquals(12, getIntField("cursorY"));
        view.predictRelative(30, 20, false);
        assertEquals(24, getIntField("cursorX"));
        assertEquals(12, getIntField("cursorY"));

        view.setHostState(22, 40, 21, 100, 50, true);
        assertEquals(40, getIntField("cursorX"));
        assertEquals(21, getIntField("cursorY"));

        // Leaving trackpad mode restores client-authoritative behavior.
        view.setHostPositionTrackingEnabled(false);
        view.setHostState(22, 50, 30, 100, 50, true);
        assertEquals(40, getIntField("cursorX"));
        assertEquals(21, getIntField("cursorY"));
    }

    @Test
    public void overlayClientWaitsForActiveModeDuringShapeHandoff() throws Exception {
        view.setShape(16, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(16, 20, 10, 100, 50, true);

        view.setMode(1, 16, false);

        assertFalse(getBooleanField("active"));
    }

    @Test
    public void convertsPremultipliedBgraToAndroidArgb() throws Exception {
        view.setShape(13, 1, 1, 0, 0,
                new byte[] {0, 0, (byte) 0x80, (byte) 0x80});

        Bitmap bitmap = (Bitmap) getField("bitmap");
        assertEquals(0x80FF0000, bitmap.getPixel(0, 0));
    }

    @Test
    public void systemPointerMatchesStreamDisplayScale() {
        view.setShape(17, 8, 8, 3, 4, opaqueWhiteBgra(8, 8));
        view.setHostState(17, 0, 0, 100, 50, true);

        Bitmap pointer = view.getSystemPointerBitmap();

        assertEquals(16, pointer.getWidth());
        assertEquals(16, pointer.getHeight());
        assertEquals(6, view.getSystemPointerHotspotX());
        assertEquals(8, view.getSystemPointerHotspotY());
    }

    @Test
    public void inversePixelUsesFixedHighContrastOutline() {
        byte[] shapeWithInverseMask = new byte[3 * 3 * 4 + 2];
        shapeWithInverseMask[3 * 3 * 4] = 0x10;
        view.setShape(18, 3, 3, 1, 1, shapeWithInverseMask);

        Bitmap cursor = view.getCursorBitmap();
        assertEquals(0xFF000000, cursor.getPixel(1, 1));
        assertEquals(0xFFFFFFFF, cursor.getPixel(0, 0));
        assertEquals(0xFFFFFFFF, cursor.getPixel(1, 0));

        assertTrue(view.setHostState(18, 0, 0, 100, 50, true, false));
        assertFalse(view.setHostState(18, 0, 0, 100, 50, true, true));
        assertEquals(0xFF000000, view.getCursorBitmap().getPixel(1, 1));
        assertEquals(0xFFFFFFFF, view.getCursorBitmap().getPixel(0, 0));
    }

    @Test
    public void inverseOutlineDoesNotOverwriteOrdinaryCursorPixels() {
        byte[] shapeWithInverseMask = new byte[3 * 3 * 4 + 2];
        int topCenter = 1 * 4;
        shapeWithInverseMask[topCenter + 2] = (byte) 0xFF;
        shapeWithInverseMask[topCenter + 3] = (byte) 0xFF;
        shapeWithInverseMask[3 * 3 * 4] = 0x10;

        view.setShape(20, 3, 3, 1, 1, shapeWithInverseMask);

        Bitmap cursor = view.getCursorBitmap();
        assertEquals(0xFFFF0000, cursor.getPixel(1, 0));
        assertEquals(0xFFFFFFFF, cursor.getPixel(0, 0));
        assertEquals(0xFF000000, cursor.getPixel(1, 1));
    }

    @Test
    public void ordinaryPixelDoesNotChangeWithBackgroundFlag() {
        view.setShape(19, 1, 1, 0, 0, opaqueWhiteBgra());
        view.setHostState(19, 0, 0, 100, 50, true, true);

        assertEquals(0xFFFFFFFF, view.getSystemPointerBitmap().getPixel(0, 0));
    }

    private Object getField(String name) throws Exception {
        java.lang.reflect.Field field = DynamicCursorView.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(view);
    }

    private int getIntField(String name) throws Exception {
        return (int) getField(name);
    }

    private boolean getBooleanField(String name) throws Exception {
        return (boolean) getField(name);
    }

    private static byte[] opaqueWhiteBgra() {
        return new byte[] {(byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF};
    }

    private static byte[] opaqueWhiteBgra(int width, int height) {
        byte[] pixels = new byte[width * height * 4];
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = (byte) 0xFF;
        }
        return pixels;
    }
}
