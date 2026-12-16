package dev.lanefield.api.support;

import java.security.SecureRandom;

/** Prefixed random ids ("shp_9kQ2mX7aLp3VzR1c"): the prefix tells the type, 96+ bits of randomness. */
public final class Ids {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

    private Ids() {}

    public static String random(int length) {
        char[] out = new char[length];
        for (int i = 0; i < length; i++) out[i] = ALPHABET[RANDOM.nextInt(ALPHABET.length)];
        return new String(out);
    }

    public static String of(String prefix) {
        return prefix + "_" + random(18);
    }
}
