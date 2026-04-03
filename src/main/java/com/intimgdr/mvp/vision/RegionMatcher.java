package com.intimgdr.mvp.vision;

import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.imgproc.Imgproc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.geom.AffineTransform;

public class RegionMatcher {

    private static final Logger log = LoggerFactory.getLogger(RegionMatcher.class);

    private static final double MATCH_THRESHOLD = 0.55;

    /**
     * Finds the reference crop inside the full screenshot and returns the
     * absolute logical screen coordinate of the green marker.
     *
     * macOS screenshots are saved at the display's physical pixel density
     * (e.g. 2× on Retina). Robot.createScreenCapture returns pixels at the
     * LOGICAL resolution. We use the display's AffineTransform to detect the
     * scale and convert the reference to logical pixels before matching.
     */
    public static Point match(Mat reference, double cx, double cy, Mat screenshot) {

        // Detect display scale (2.0 on Retina, 1.0 on standard displays)
        AffineTransform tx = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice()
                .getDefaultConfiguration()
                .getDefaultTransform();
        double displayScaleX = tx.getScaleX();
        double displayScaleY = tx.getScaleY();

        log.info("Reference: {}x{}, Screenshot: {}x{}, Display scale: {}×{}",
                reference.cols(), reference.rows(),
                screenshot.cols(), screenshot.rows(),
                displayScaleX, displayScaleY);

        // The reference PNG is at physical pixels; scale it down to logical pixels
        // so it matches what Robot captures (logical resolution).
        Mat tmpl = new Mat();
        double logicalW = reference.cols() / displayScaleX;
        double logicalH = reference.rows() / displayScaleY;
        Imgproc.resize(reference, tmpl, new Size((int) logicalW, (int) logicalH));

        double logicalCx = cx / displayScaleX;
        double logicalCy = cy / displayScaleY;

        log.debug("Template scaled to logical {}x{}, marker at ({}, {})",
                tmpl.cols(), tmpl.rows(), (int) logicalCx, (int) logicalCy);

        // Guard: template must fit inside screenshot
        if (tmpl.cols() >= screenshot.cols() || tmpl.rows() >= screenshot.rows()) {
            throw new RuntimeException(String.format(
                    "Template (%dx%d) does not fit inside screenshot (%dx%d) — " +
                    "the reference image may be larger than the screen",
                    tmpl.cols(), tmpl.rows(), screenshot.cols(), screenshot.rows()));
        }

        // Search for the reference crop inside the full screenshot
        Mat result = new Mat();
        Imgproc.matchTemplate(screenshot, tmpl, result, Imgproc.TM_CCOEFF_NORMED);
        Core.MinMaxLocResult mmr = Core.minMaxLoc(result);

        log.debug("Match score: {} at logical ({}, {})",
                String.format("%.3f", mmr.maxVal), (int) mmr.maxLoc.x, (int) mmr.maxLoc.y);

        if (mmr.maxVal < MATCH_THRESHOLD) {
            throw new RuntimeException(String.format(
                    "Reference image match score %.2f is below threshold %.2f " +
                    "— ensure the reference image region is visible on screen",
                    mmr.maxVal, MATCH_THRESHOLD));
        }

        // top-left of match + marker offset within the crop = absolute logical position
        int screenX = (int) (mmr.maxLoc.x + logicalCx);
        int screenY = (int) (mmr.maxLoc.y + logicalCy);

        log.info("Crop found at logical({}, {}), marker offset({}, {}) → click at ({}, {})",
                (int) mmr.maxLoc.x, (int) mmr.maxLoc.y,
                (int) logicalCx, (int) logicalCy,
                screenX, screenY);
        return new Point(screenX, screenY);
    }
}
