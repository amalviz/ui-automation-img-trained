package com.intimgdr.mvp.vision;

import org.opencv.core.Mat;

import java.awt.Point;

public class MarkerResult {

    public final double imageCx;
    public final double imageCy;
    public final int screenX;
    public final int screenY;
    public final Mat referenceImage;

    public MarkerResult(double imageCx, double imageCy, int screenX, int screenY, Mat referenceImage) {
        this.imageCx = imageCx;
        this.imageCy = imageCy;
        this.screenX = screenX;
        this.screenY = screenY;
        this.referenceImage = referenceImage;
    }

    public Point screenPoint() {
        return new Point(screenX, screenY);
    }
}
