package ru.pizzamenu.trash;

import static org.junit.Assert.*;
import org.junit.Test;

public class TrashAnimationTest {
    @Test public void opensOnHoverClosesAndSettlesAfterClick() {
        TrashAnimation animation = new TrashAnimation();
        animation.update(0, false);
        assertEquals(0, animation.shake(0), 0);
        for (int i = 1; i <= 30; i++) animation.update(i / 60.0, true);
        assertTrue(animation.lid() > .99);
        animation.click(.5);
        assertEquals(0, animation.lid(), 0);
        assertEquals(1, animation.activity(.5), 0);
        animation.update(.6, true);
        assertEquals(0, animation.lid(), 0);
        assertTrue(Math.abs(animation.shake(.6)) > 0);
        assertEquals(0, animation.activity(1.2), 0);
        assertEquals(0, animation.shake(1.2), 0);
        for (int i = 72; i <= 110; i++) animation.update(i / 60.0, true);
        assertTrue(animation.lid() > .99);
        for (int i = 111; i <= 150; i++) animation.update(i / 60.0, false);
        assertTrue(animation.lid() < .001);
    }

    @Test public void rapidClicksRestartTheShakeWithoutInvalidValues() {
        TrashAnimation animation = new TrashAnimation();
        animation.click(10);
        animation.click(10.2);
        assertEquals(1, animation.activity(10.2), 0);
        assertTrue(Double.isFinite(animation.shake(10.21)));
        assertEquals(0, animation.activity(11), 0);
    }
}
