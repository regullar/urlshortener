package kz.regullar.shortener.util;

public class Utils {
    public static long bytesToUnsignedLong(byte[] bytes) {
        long value = 0L;
        int limit = Math.min(8, bytes.length);
        for (int i = 0; i < limit; i++) {
            value = (value << 8) | (bytes[i] & 0xFF);
        }
        value <<= (8 - limit) * 8;
        return value;
    }
}
