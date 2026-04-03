package com.intimgdr.mvp.actions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.AWTException;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Robot;
import java.awt.event.InputEvent;

public class MouseDispatcher {

    private static final Logger log = LoggerFactory.getLogger(MouseDispatcher.class);

    private final Robot robot;
    private final int postActionDelayMs;

    private static final int SMOOTH_STEPS = 20;
    private static final int SMOOTH_STEP_DELAY_MS = 15;
    private static final int PRESS_RELEASE_DELAY_MS = 100;
    private static final int DOUBLE_CLICK_INTERVAL_MS = 80;

    public MouseDispatcher() throws AWTException {
        this(400);
    }

    public MouseDispatcher(int postActionDelayMs) throws AWTException {
        this.robot = new Robot();
        this.postActionDelayMs = postActionDelayMs;
    }

    public void click(Point p) {
        moveMouseSmoothly(p);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(PRESS_RELEASE_DELAY_MS);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(postActionDelayMs);
    }

    public void doubleClick(Point p) {
        moveMouseSmoothly(p);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(PRESS_RELEASE_DELAY_MS);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(DOUBLE_CLICK_INTERVAL_MS);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(PRESS_RELEASE_DELAY_MS);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(postActionDelayMs);
    }

    public void rightClick(Point p) {
        moveMouseSmoothly(p);
        robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
        robot.delay(PRESS_RELEASE_DELAY_MS);
        robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
        robot.delay(postActionDelayMs);
    }

    public void hold(Point p) {
        moveMouseSmoothly(p);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(postActionDelayMs);
    }

    public void release(Point p) {
        moveMouseSmoothly(p);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
        robot.delay(postActionDelayMs);
    }

    private void moveMouseSmoothly(Point target) {
        Point current = MouseInfo.getPointerInfo().getLocation();
        int startX = current.x;
        int startY = current.y;

        for (int i = 1; i <= SMOOTH_STEPS; i++) {
            int x = startX + (target.x - startX) * i / SMOOTH_STEPS;
            int y = startY + (target.y - startY) * i / SMOOTH_STEPS;
            robot.mouseMove(x, y);
            robot.delay(SMOOTH_STEP_DELAY_MS);
        }
        // Ensure final position is exact
        robot.mouseMove(target.x, target.y);
    }
}
