package ru.pizzamenu.share;

import java.util.Random;

import org.junit.Test;

public class ShareWireTest {
    @Test(expected = IllegalArgumentException.class)
    public void rejectsMalformedShareJsonAsAnInputError() {
        ShareData.parse("{\"slots\":[");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsTransfersLargerThanTheReceiverPartLimit() {
        Random random = new Random(12);
        StringBuilder text = new StringBuilder(900000);
        for (int i = 0; i < 900000; i++) text.append((char) (' ' + random.nextInt(90)));
        ShareWire.split(text.toString());
    }
}
