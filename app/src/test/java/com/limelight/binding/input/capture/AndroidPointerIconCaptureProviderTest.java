package com.limelight.binding.input.capture;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Looper;
import android.view.PointerIcon;
import android.view.View;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {33})
public class AndroidPointerIconCaptureProviderTest {
    @Test
    public void restoresHostShapeAfterHideAndShow() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        View target = new View(activity);
        AndroidPointerIconCaptureProvider provider =
                new AndroidPointerIconCaptureProvider(activity, target);
        Bitmap cursor = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);

        assertTrue(provider.setCustomCursor(cursor, 3, 4));
        provider.showCursor();

        assertTrue(provider.supportsCustomCursor());
        assertTrue(provider.isCursorVisible());
        PointerIcon visibleHostCursor = target.getPointerIcon();
        assertNotNull(visibleHostCursor);

        provider.hideCursor();
        assertNotNull(target.getPointerIcon());
        assertNotSame(visibleHostCursor, target.getPointerIcon());

        provider.showCursor();
        assertSame(visibleHostCursor, target.getPointerIcon());

        provider.clearCustomCursor();
        assertNull(target.getPointerIcon());
    }

    @Test
    public void nativeCaptureReleaseReappliesHostShape() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        View target = new View(activity);
        AndroidNativePointerCaptureProvider provider =
                new AndroidNativePointerCaptureProvider(activity, target);
        Bitmap cursor = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);

        assertTrue(provider.setCustomCursor(cursor, 2, 5));
        provider.showCursor();
        PointerIcon visibleHostCursor = target.getPointerIcon();
        assertNotNull(visibleHostCursor);

        provider.hideCursor();
        provider.showCursor();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertTrue(provider.isCursorVisible());
        assertSame(visibleHostCursor, target.getPointerIcon());
    }

    @Test
    public void graphicSuppressionDoesNotChangePointerCaptureState() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        View target = new View(activity);
        AndroidPointerIconCaptureProvider provider =
                new AndroidPointerIconCaptureProvider(activity, target);
        Bitmap cursor = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888);

        assertTrue(provider.setCustomCursor(cursor, 3, 4));
        provider.showCursor();
        PointerIcon visibleHostCursor = target.getPointerIcon();

        provider.suppressCursorGraphic();
        assertTrue(provider.isCursorVisible());
        assertNotSame(visibleHostCursor, target.getPointerIcon());

        provider.restoreCursorGraphic();
        assertTrue(provider.isCursorVisible());
        assertSame(visibleHostCursor, target.getPointerIcon());
    }
}
