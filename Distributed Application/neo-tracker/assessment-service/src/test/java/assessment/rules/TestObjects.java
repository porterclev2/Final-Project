package assessment.rules;

import java.time.Instant;

import common.events.ObjectDetected;
import common.events.ObjectKind;

final class TestObjects {

    static final Instant WHEN = Instant.parse("2026-12-11T06:42:00Z");

    private TestObjects() {
    }

    static ObjectDetected asteroid(Double diameter, Double miss, boolean hazardous) {
        return ObjectDetected.of("3901001", ObjectKind.ASTEROID, "(2026 XA1)", WHEN, diameter, miss, 14.2, hazardous, null);
    }

    static ObjectDetected fireball(Double energy) {
        return ObjectDetected.of("FB-1", ObjectKind.FIREBALL, "Fireball 1", WHEN, null, null, 18.4, false, energy);
    }
}
