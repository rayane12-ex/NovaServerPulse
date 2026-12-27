package dev.novaserverpulse;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PulseWindowTest {
    private static PulseWindow.Sample point(double tps, double mspt) {
        return new PulseWindow.Sample(tps, mspt, 256, 1024, 3);
    }
    @Test void classificationBoundaries() {
        assertEquals(PulseWindow.State.HEALTHY, point(19.5,39.99).state());
        assertEquals(PulseWindow.State.BUSY, point(19.49,39).state());
        assertEquals(PulseWindow.State.BUSY, point(20,40).state());
        assertEquals(PulseWindow.State.BUSY, point(18,49.99).state());
        assertEquals(PulseWindow.State.OVERLOADED, point(17.99,1).state());
        assertEquals(PulseWindow.State.OVERLOADED, point(20,50).state());
    }
    @Test void sustainedAlarmAndRecovery() {
        PulseWindow w = new PulseWindow(12,3);
        for (int i=0;i<2;i++) assertEquals(PulseWindow.Transition.NONE,w.add(point(15,60)));
        assertFalse(w.alarmActive());
        assertEquals(PulseWindow.Transition.OVERLOAD_STARTED,w.add(point(15,60)));
        assertTrue(w.alarmActive());
        assertEquals(PulseWindow.Transition.NONE,w.add(point(15,60)));
        for (int i=0;i<2;i++) assertEquals(PulseWindow.Transition.NONE,w.add(point(20,15)));
        assertEquals(PulseWindow.Transition.RECOVERED,w.add(point(20,15)));
        assertFalse(w.alarmActive());
    }
    @Test void busyBreaksStreak() {
        PulseWindow w = new PulseWindow(12,3);
        w.add(point(15,60)); w.add(point(15,60)); w.add(point(19,42));
        assertEquals(PulseWindow.Transition.NONE,w.add(point(15,60)));
        assertFalse(w.alarmActive());
    }
    @Test void boundedAndImmutableHistory() {
        PulseWindow w = new PulseWindow(2,3);
        var a=point(20,10); var b=point(20,11); var c=point(20,12);
        w.add(a); w.add(b); w.add(c);
        assertEquals(java.util.List.of(b,c),w.samples()); assertEquals(c,w.latest());
        assertThrows(UnsupportedOperationException.class,()->w.samples().clear());
    }
    @Test void heapAndPeriods() {
        assertEquals(25.0,point(20,10).heapPercent());
        assertEquals(20,PulseWindow.clampPeriod(-1));
        assertEquals(100,PulseWindow.clampPeriod(100));
        assertEquals(1200,PulseWindow.clampPeriod(Long.MAX_VALUE));
    }
    @Test void invalidInputs() {
        assertThrows(IllegalArgumentException.class,()->point(Double.NaN,1));
        assertThrows(IllegalArgumentException.class,()->point(20,Double.POSITIVE_INFINITY));
        assertThrows(IllegalArgumentException.class,()->new PulseWindow.Sample(20,10,1,0,0));
        assertThrows(IllegalArgumentException.class,()->new PulseWindow(0,3));
        assertThrows(IllegalArgumentException.class,()->new PulseWindow(2,1).add(null));
    }
}
