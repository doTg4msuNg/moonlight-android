package com.limelight.binding.input.touch;

import android.content.Context;
import android.view.View;

import androidx.test.core.app.ApplicationProvider;

import com.limelight.nvstream.NvConnection;
import com.limelight.preferences.PreferenceConfiguration;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyShort;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {33})
public class TrackpadCursorPredictionTest {
    @Test
    public void naturalTrackpadPredictsTheExactSentDelta() {
        int[] sent = new int[2];
        int[] predicted = {Integer.MIN_VALUE, Integer.MIN_VALUE};
        boolean[] viewCoordinates = {true};
        NvConnection connection = mockConnection(sent);
        TrackpadContext context = new TrackpadContext(connection, 0,
                (deltaX, deltaY, usesViewCoordinates) -> {
                    predicted[0] = deltaX;
                    predicted[1] = deltaY;
                    viewCoordinates[0] = usesViewCoordinates;
                    return false;
                });

        context.setPointerCount(1);
        context.touchDownEvent(0, 0, 0, true);
        context.touchMoveEvent(40, 20, 16);

        assertTrue(predicted[0] != Integer.MIN_VALUE);
        assertArrayEquals(sent, predicted);
        assertFalse(viewCoordinates[0]);
    }

    @Test
    public void gamingTrackpadPredictsTheExactSentDelta() {
        int[] sent = new int[2];
        int[] predicted = {Integer.MIN_VALUE, Integer.MIN_VALUE};
        boolean[] viewCoordinates = {true};
        NvConnection connection = mockConnection(sent);
        PreferenceConfiguration preferences = new PreferenceConfiguration();
        preferences.absoluteMouseMode = false;
        preferences.touchPadSensitivity = 100;
        preferences.touchPadYSensitity = 100;
        Context applicationContext = ApplicationProvider.getApplicationContext();
        View target = new View(applicationContext);
        target.layout(0, 0, 200, 100);
        RelativeTouchContext context = new RelativeTouchContext(
                connection, 0, 1280, 720, target, preferences,
                (deltaX, deltaY, usesViewCoordinates) -> {
                    predicted[0] = deltaX;
                    predicted[1] = deltaY;
                    viewCoordinates[0] = usesViewCoordinates;
                    return false;
                });

        context.setPointerCount(1);
        context.touchDownEvent(0, 0, 0, true);
        context.touchMoveEvent(40, 20, 16);

        assertTrue(predicted[0] != Integer.MIN_VALUE);
        assertArrayEquals(sent, predicted);
        assertFalse(viewCoordinates[0]);
    }

    @Test
    public void handledTrackpadMoveDoesNotAlsoSendRelativePacket() {
        NvConnection connection = mock(NvConnection.class);
        boolean[] handled = {false};
        TrackpadContext context = new TrackpadContext(connection, 0,
                (deltaX, deltaY, usesViewCoordinates) -> {
                    handled[0] = true;
                    return true;
                });

        context.setPointerCount(1);
        context.touchDownEvent(0, 0, 0, true);
        context.touchMoveEvent(40, 20, 16);

        assertTrue(handled[0]);
        verify(connection, never()).sendMouseMove(anyShort(), anyShort());
    }

    private static NvConnection mockConnection(int[] sent) {
        NvConnection connection = mock(NvConnection.class);
        doAnswer(invocation -> {
            sent[0] = ((Number) invocation.getArgument(0)).intValue();
            sent[1] = ((Number) invocation.getArgument(1)).intValue();
            return null;
        }).when(connection).sendMouseMove(anyShort(), anyShort());
        return connection;
    }
}
