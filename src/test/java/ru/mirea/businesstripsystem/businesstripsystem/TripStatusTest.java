package ru.mirea.businesstripsystem.businesstripsystem;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import ru.mirea.businesstripsystem.businesstripsystem.model.TripStatus;

import java.util.Set;

class TripStatusTest {
    @Test
    void exactTransitionMatrix() {
        var allowed =
                Set.of(
                        "PLANNED:APPROVED",
                        "PLANNED:CANCELLED",
                        "APPROVED:IN_PROGRESS",
                        "APPROVED:CANCELLED",
                        "IN_PROGRESS:COMPLETED");
        for (var source : TripStatus.values()) {
            assertFalse(source.canTransitionTo(null));
            for (var target : TripStatus.values())
                assertEquals(
                        allowed.contains(source.name() + ":" + target.name()),
                        source.canTransitionTo(target));
        }
    }
}
