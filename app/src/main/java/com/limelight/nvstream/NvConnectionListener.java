package com.limelight.nvstream;

public interface NvConnectionListener {
    void stageStarting(String stage);
    void stageComplete(String stage);
    boolean stageFailed(String stage, int portFlags, int errorCode);
    
    void connectionStarted();
    void connectionTerminated(int errorCode);
    void connectionStatusUpdate(int connectionStatus);
    
    void displayMessage(String message);
    void displayTransientMessage(String message);

    void rumble(short controllerNumber, short lowFreqMotor, short highFreqMotor);
    void rumbleTriggers(short controllerNumber, short leftTrigger, short rightTrigger);

    void setHdrMode(boolean enabled, byte[] hdrMetadata);

    void setMotionEventState(short controllerNumber, byte motionType, short reportRateHz);

    void setControllerLED(short controllerNumber, byte r, byte g, byte b);

    void dynamicCursorOffer(int version, int formats, int maxWidth, int maxHeight, int flags);
    void dynamicCursorShape(int serial, int width, int height, int hotspotX, int hotspotY, byte[] premultipliedBgra);
    void dynamicCursorState(int shapeSerial, int x, int y, int sourceWidth, int sourceHeight, boolean visible, int flags);
    void dynamicCursorMode(int mode, int shapeSerial);
}
