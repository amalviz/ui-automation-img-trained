package com.intimgdr.mvp.config;

import com.intimgdr.mvp.actions.ActionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StepsLoader {

    private static final Logger log = LoggerFactory.getLogger(StepsLoader.class);

    public static List<StepConfig> load(Path testCaseFolder) throws IOException {
        Path yamlFile = testCaseFolder.resolve("steps.yaml");
        if (!Files.exists(yamlFile)) {
            throw new IllegalArgumentException("steps.yaml not found in: " + testCaseFolder.toAbsolutePath());
        }

        Yaml yaml = new Yaml();
        List<StepConfig> steps = new ArrayList<>();

        try (InputStream in = Files.newInputStream(yamlFile)) {
            Map<String, Object> root = yaml.load(in);
            if (!root.containsKey("steps")) {
                throw new IllegalArgumentException("steps.yaml must contain a top-level 'steps' key");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> rawSteps = (List<Map<String, Object>>) root.get("steps");

            for (int i = 0; i < rawSteps.size(); i++) {
                Map<String, Object> raw = rawSteps.get(i);

                if (!raw.containsKey("image")) {
                    throw new IllegalArgumentException("Step " + (i + 1) + " is missing 'image' field");
                }
                if (!raw.containsKey("action")) {
                    throw new IllegalArgumentException("Step " + (i + 1) + " is missing 'action' field");
                }

                String imageName = (String) raw.get("image");
                String actionStr = (String) raw.get("action");

                ActionType actionType;
                try {
                    actionType = ActionType.valueOf(actionStr);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Unknown action '" + actionStr + "' in step " + (i + 1)
                                    + ". Valid values: CLICK, DOUBLE_CLICK, RIGHT_CLICK, HOLD, RELEASE");
                }

                Path imageFile = testCaseFolder.resolve(imageName);
                if (!Files.exists(imageFile)) {
                    throw new IllegalArgumentException(
                            "Image file not found for step " + (i + 1) + ": " + imageFile.toAbsolutePath());
                }

                StepConfig step = new StepConfig();
                step.setImage(imageName);
                step.setAction(actionType);
                steps.add(step);

                log.debug("Loaded step {}: image={} action={}", i + 1, imageName, actionType);
            }
        }

        return steps;
    }
}
