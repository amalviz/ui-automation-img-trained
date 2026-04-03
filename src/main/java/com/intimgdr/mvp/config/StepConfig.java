package com.intimgdr.mvp.config;

import com.intimgdr.mvp.actions.ActionType;

public class StepConfig {

    private String image;
    private ActionType action;

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public ActionType getAction() {
        return action;
    }

    public void setAction(ActionType action) {
        this.action = action;
    }

    @Override
    public String toString() {
        return "StepConfig{image='" + image + "', action=" + action + '}';
    }
}
