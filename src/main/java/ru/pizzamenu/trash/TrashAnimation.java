package ru.pizzamenu.trash;

/** Time-based animation independent of render frame rate. Times are monotonic seconds. */
final class TrashAnimation {
    private double last = Double.NaN, clicked = Double.NEGATIVE_INFINITY, lid;
    void click(double now) { clicked = now; lid = 0; }
    void update(double now, boolean hover) {
        double dt = Double.isNaN(last) ? 0 : Math.max(0, Math.min(.1, now - last));
        last = now;
        double target = hover && now - clicked >= .65 ? 1 : 0;
        lid += (target - lid) * (1 - Math.exp(-dt * 16));
    }
    double lid() { return lid; }
    double activity(double now) { return Math.max(0, 1 - Math.max(0, now - clicked) / .65); }
    double shake(double now) { double active = activity(now); return active == 0 ? 0 : Math.sin((now - clicked) * 90) * active; }
}
