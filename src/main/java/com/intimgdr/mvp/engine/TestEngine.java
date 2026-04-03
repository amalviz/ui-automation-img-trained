package com.intimgdr.mvp.engine;

import com.intimgdr.mvp.actions.MouseDispatcher;
import com.intimgdr.mvp.config.StepConfig;
import com.intimgdr.mvp.config.StepsLoader;
import com.intimgdr.mvp.vision.GreenMarkerDetector;
import com.intimgdr.mvp.vision.MarkerResult;
import com.intimgdr.mvp.vision.RegionMatcher;
import com.intimgdr.mvp.vision.ScreenCapture;
import org.opencv.core.Mat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Point;
import java.nio.file.Path;
import java.util.List;

public class TestEngine {

    private static final Logger log = LoggerFactory.getLogger(TestEngine.class);

    private final MouseDispatcher dispatcher;

    public TestEngine() throws Exception {
        this.dispatcher = new MouseDispatcher();
    }

    public TestEngine(int postActionDelayMs) throws Exception {
        this.dispatcher = new MouseDispatcher(postActionDelayMs);
    }

    public void run(Path testCaseFolder) throws Exception {
        List<StepConfig> steps = StepsLoader.load(testCaseFolder);
        log.info("Loaded {} step(s) from {}", steps.size(), testCaseFolder.toAbsolutePath());

        for (int i = 0; i < steps.size(); i++) {
            StepConfig step = steps.get(i);
            Path imagePath = testCaseFolder.resolve(step.getImage());
            int stepNum = i + 1;

            try {
                // Stage 1 — detect green marker in reference image
                log.info("[STEP {}][STAGE 1] Detecting green marker in '{}'", stepNum, step.getImage());
                MarkerResult marker = GreenMarkerDetector.detect(imagePath);
                log.info("[STEP {}][STAGE 1] DONE — marker at image({}, {}), initial screen({}, {})",
                        stepNum, (int) marker.imageCx, (int) marker.imageCy, marker.screenX, marker.screenY);

                // Stage 2 — screenshot + region match around marker
                log.info("[STEP {}][STAGE 2] Capturing screen and matching region around marker", stepNum);
                Mat screenshot = ScreenCapture.capture();
                Point confirmedPoint = RegionMatcher.match(
                        marker.referenceImage, marker.imageCx, marker.imageCy, screenshot);
                log.info("[STEP {}][STAGE 2] DONE — region matched, confirmed screen({}, {})",
                        stepNum, confirmedPoint.x, confirmedPoint.y);

                // Stage 3 — perform action at confirmed location
                log.info("[STEP {}][STAGE 3] Performing {} at ({}, {})",
                        stepNum, step.getAction(), confirmedPoint.x, confirmedPoint.y);
                dispatch(step, confirmedPoint);
                log.info("[STEP {}][STAGE 3] DONE", stepNum);

            } catch (Exception e) {
                log.error("[STEP {}][FAIL] image={} — {}", stepNum, step.getImage(), e.getMessage());
                throw new StepExecutionException(step.getImage(), i, e);
            }
        }
    }

    private void dispatch(StepConfig step, Point point) {
        switch (step.getAction()) {
            case CLICK        -> dispatcher.click(point);
            case DOUBLE_CLICK -> dispatcher.doubleClick(point);
            case RIGHT_CLICK  -> dispatcher.rightClick(point);
            case HOLD         -> dispatcher.hold(point);
            case RELEASE      -> dispatcher.release(point);
        }
    }
}
