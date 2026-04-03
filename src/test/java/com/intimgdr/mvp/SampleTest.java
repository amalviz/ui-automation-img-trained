package com.intimgdr.mvp;

import com.intimgdr.mvp.engine.TestEngine;
import com.intimgdr.mvp.vision.GreenMarkerDetector;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

public class SampleTest {

    @BeforeAll
    static void loadOpenCV() {
        GreenMarkerDetector.load();
    }

    @Test
    void runTC001() throws Exception {
        TestEngine engine = new TestEngine();
        engine.run(Path.of("test-cases/TC001_sample"));
    }
}
