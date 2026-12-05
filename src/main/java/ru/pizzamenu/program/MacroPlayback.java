package ru.pizzamenu.program;

import java.util.List;
import java.util.function.IntPredicate;

final class MacroPlayback {
    private final List<MacroProgram.Step> steps;
    private int position, delay, held, pausedKey, waitingKey;
    private boolean waitWasDown, inputPaused, finished;

    MacroPlayback(List<MacroProgram.Step> steps) {
        this.steps = steps;
    }

    MacroProgram.Step advance(boolean menuPaused, boolean paused, IntPredicate keyDown, KeyState output) {
        if (waitingKey != 0) {
            boolean down = keyDown.test(waitingKey);
            if (!menuPaused && !inputPaused && down && !waitWasDown) waitingKey = 0;
            waitWasDown = down;
        }
        if (paused) {
            inputPaused = true;
            if (held != 0) pausedKey = held;
            release(keyDown,output);
            return null;
        }
        inputPaused = false;
        if (waitingKey != 0) return null;
        if (pausedKey != 0) {
            if (delay > 0) {
                held = pausedKey;
                output.set(held,true);
            }
            pausedKey = 0;
        }
        if (delay > 0) {
            if (--delay > 0) return null;
            release(keyDown,output);
        }
        if (position >= steps.size()) {
            finished = true;
            return null;
        }
        MacroProgram.Step step = steps.get(position++);
        delay = step.ticks;
        return step;
    }

    void release(IntPredicate keyDown, KeyState output) {
        if (held != 0) {
            output.set(held,keyDown.test(held));
            held = 0;
        }
    }

    void jump(int offset) { position += offset; }

    void waitForKey(int key, boolean down) {
        waitingKey = key;
        waitWasDown = down;
    }

    void hold(int key) { held = key; }

    boolean finished() { return finished; }

    interface KeyState {
        void set(int key, boolean down);
    }
}
