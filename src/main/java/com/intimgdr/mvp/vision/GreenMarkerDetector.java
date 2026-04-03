package com.intimgdr.mvp.vision;

import nu.pattern.OpenCV;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.MatOfPoint;
import org.opencv.core.Rect;
import org.opencv.core.Scalar;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class GreenMarkerDetector {

    private static final Logger log = LoggerFactory.getLogger(GreenMarkerDetector.class);

    private static final Scalar HSV_GREEN_LOWER = new Scalar(40, 50, 50);
    private static final Scalar HSV_GREEN_UPPER = new Scalar(80, 255, 255);
    private static final double MIN_CONTOUR_AREA = 1.0;

    static {
        load();
    }

    public static void load() {
        OpenCV.loadLocally();
    }

    public static MarkerResult detect(Path imagePath) {
        String pathStr = imagePath.toAbsolutePath().toString();
        log.debug("Loading image: {}", pathStr);

        Mat src = Imgcodecs.imread(pathStr);
        if (src.empty()) {
            throw new IllegalArgumentException("Cannot load image: " + pathStr);
        }

        Mat hsv = new Mat();
        Imgproc.cvtColor(src, hsv, Imgproc.COLOR_BGR2HSV);

        Mat mask = new Mat();
        Core.inRange(hsv, HSV_GREEN_LOWER, HSV_GREEN_UPPER, mask);

        List<MatOfPoint> contours = new ArrayList<>();
        Mat hierarchy = new Mat();
        Imgproc.findContours(mask, contours, hierarchy, Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE);

        MatOfPoint largest = null;
        double largestArea = 0;
        for (MatOfPoint contour : contours) {
            double area = Imgproc.contourArea(contour);
            if (area >= MIN_CONTOUR_AREA && area > largestArea) {
                largestArea = area;
                largest = contour;
            }
        }

        if (largest == null) {
            throw new MarkerNotFoundException(pathStr);
        }

        Rect bounds = Imgproc.boundingRect(largest);
        double cx = bounds.x + bounds.width / 2.0;
        double cy = bounds.y + bounds.height / 2.0;

        log.debug("Marker centroid in image coords: ({}, {})", cx, cy);

        int imageWidth = src.cols();
        int imageHeight = src.rows();
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        int screenX = (int) (cx * screenSize.width / imageWidth);
        int screenY = (int) (cy * screenSize.height / imageHeight);

        log.debug("Mapped to screen coords: ({}, {})", screenX, screenY);
        return new MarkerResult(cx, cy, screenX, screenY, src);
    }
}
