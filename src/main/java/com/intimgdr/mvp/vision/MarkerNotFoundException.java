package com.intimgdr.mvp.vision;

public class MarkerNotFoundException extends RuntimeException {

    public MarkerNotFoundException(String imagePath) {
        super("No green marker found in image: " + imagePath
                + " — ensure the marker is a solid green circle using #00FF00 or #00CC00");
    }
}
