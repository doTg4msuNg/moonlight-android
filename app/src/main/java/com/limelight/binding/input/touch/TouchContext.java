package com.limelight.binding.input.touch;

public interface TouchContext {
    @FunctionalInterface
    interface RelativeMouseMoveListener {
        void onRelativeMouseMove(short deltaX, short deltaY, boolean viewCoordinates);
    }

    int getActionIndex();
    void setPointerCount(int pointerCount);
    boolean touchDownEvent(int eventX, int eventY, long eventTime, boolean isNewFinger);
    boolean touchMoveEvent(int eventX, int eventY, long eventTime);
    void touchUpEvent(int eventX, int eventY, long eventTime);
    void cancelTouch();
    boolean isCancelled();
}
