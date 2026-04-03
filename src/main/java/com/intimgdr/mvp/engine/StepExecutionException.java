package com.intimgdr.mvp.engine;

public class StepExecutionException extends RuntimeException {

    public StepExecutionException(String imageName, int stepIndex, Throwable cause) {
        super("Step " + (stepIndex + 1) + " failed for image '" + imageName + "': " + cause.getMessage(), cause);
    }
}
