package com.intimgdr.mvp.vision;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.AWTException;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ScreenCapture {

    private static final Logger log = LoggerFactory.getLogger(ScreenCapture.class);

    public static Mat capture() {
        try {
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            Robot robot = new Robot();
            BufferedImage screenshot = robot.createScreenCapture(new Rectangle(screenSize));

            File temp = File.createTempFile("screenshot_", ".png");
            temp.deleteOnExit();
            ImageIO.write(screenshot, "png", temp);

            Mat mat = Imgcodecs.imread(temp.getAbsolutePath());
            temp.delete();

            log.debug("Screenshot captured: {}x{}", mat.cols(), mat.rows());
            return mat;
        } catch (AWTException | IOException e) {
            throw new RuntimeException("Failed to capture screenshot", e);
        }
    }
}
