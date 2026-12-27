package dev.novaserverpulse;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** Bounded history and a sustained overload detector, independent of Paper. */
public final class PulseWindow {
    public enum State { HEALTHY, BUSY, OVERLOADED }
    public enum Transition { NONE, OVERLOAD_STARTED, RECOVERED }
    public record Sample(double tps, double mspt, long heapUsed, long heapMax, int players) {
        public Sample {
            if (!Double.isFinite(tps) || tps < 0 || !Double.isFinite(mspt) || mspt < 0
                    || heapUsed < 0 || heapMax <= 0 || players < 0) {
                throw new IllegalArgumentException("Invalid health sample");
            }
        }
        public State state() {
            if (tps < 18 || mspt >= 50) return State.OVERLOADED;
            if (tps < 19.5 || mspt >= 40) return State.BUSY;
            return State.HEALTHY;
        }
        public double heapPercent() { return 100.0 * heapUsed / heapMax; }
    }
    private final int capacity;
    private final int confirmations;
    private final Deque<Sample> history = new ArrayDeque<>();
    private int overloadedStreak, healthyStreak;
    private boolean alarm;

    public PulseWindow(int capacity, int confirmations) {
        if (capacity < 1 || confirmations < 1) throw new IllegalArgumentException("Positive limits required");
        this.capacity = capacity;
        this.confirmations = confirmations;
    }
    public Transition add(Sample sample) {
        if (sample == null) throw new IllegalArgumentException("Sample required");
        if (history.size() == capacity) history.removeFirst();
        history.addLast(sample);
        if (sample.state() == State.OVERLOADED) {
            overloadedStreak = Math.min(confirmations, overloadedStreak + 1);
            healthyStreak = 0;
            if (!alarm && overloadedStreak >= confirmations) {
                alarm = true;
                return Transition.OVERLOAD_STARTED;
            }
        } else if (sample.state() == State.HEALTHY) {
            overloadedStreak = 0;
            healthyStreak = Math.min(confirmations, healthyStreak + 1);
            if (alarm && healthyStreak >= confirmations) {
                alarm = false;
                return Transition.RECOVERED;
            }
        } else {
            overloadedStreak = healthyStreak = 0;
        }
        return Transition.NONE;
    }
    public List<Sample> samples() { return List.copyOf(history); }
    public Sample latest() { return history.peekLast(); }
    public boolean alarmActive() { return alarm; }

    public static long clampPeriod(long requested) { return Math.max(20, Math.min(1200, requested)); }
}
