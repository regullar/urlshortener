package kz.regullar.shortener.util;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class XxHash {

    private static final VarHandle INT_LE =
            MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.LITTLE_ENDIAN);
    private static final VarHandle LONG_LE =
            MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.LITTLE_ENDIAN);

    private static final long PRIME64_1 = 0x9E3779B185EBCA87L;
    private static final long PRIME64_2 = 0xC2B2AE3D27D4EB4FL;
    private static final long PRIME64_3 = 0x165667B19E3779F9L;
    private static final long PRIME64_4 = 0x85EBCA77C2B2AE63L;
    private static final long PRIME64_5 = 0x27D4EB2F165667C5L;

    private XxHash() {}

    public static long hash64(String data) {
        Objects.requireNonNull(data, "data must not be null");
        return hash64(data.getBytes(StandardCharsets.UTF_8));
    }

    public static long hash64(byte[] data) {
        Objects.requireNonNull(data, "data must not be null");
        return hash64(data, data.length, 0);
    }

    public static long hash64(byte[] data, final int len, final long seed) {
        Objects.requireNonNull(data, "data must not be null");
        Objects.checkFromIndexSize(0, len, data.length);

        int index = 0;
        long h64;

        if (len >= 32) {
            long v1 = seed + PRIME64_1 + PRIME64_2;
            long v2 = seed + PRIME64_2;
            long v3 = seed;
            long v4 = seed - PRIME64_1;

            final int limit = len - 32;

            while (index <= limit) {
                final long k1 = (long) LONG_LE.get(data, index);
                v1 = round(v1, k1);

                final long k2 = (long) LONG_LE.get(data, index + 8);
                v2 = round(v2, k2);

                final long k3 = (long) LONG_LE.get(data, index + 16);
                v3 = round(v3, k3);

                final long k4 = (long) LONG_LE.get(data, index + 24);
                v4 = round(v4, k4);

                index += 32;
            }

            h64 = Long.rotateLeft(v1, 1)
                    + Long.rotateLeft(v2, 7)
                    + Long.rotateLeft(v3, 12)
                    + Long.rotateLeft(v4, 18);

            h64 = mergeRound(h64, v1);
            h64 = mergeRound(h64, v2);
            h64 = mergeRound(h64, v3);
            h64 = mergeRound(h64, v4);
        } else {
            h64 = seed + PRIME64_5;
        }

        h64 += len;

        final int limit8 = len - 8;
        while (index <= limit8) {
            long k1 = round(0, (long) LONG_LE.get(data, index));
            h64 ^= k1;
            h64 = Long.rotateLeft(h64, 27) * PRIME64_1 + PRIME64_4;
            index += 8;
        }

        if (index <= len - 4) {
            h64 ^= ((int) INT_LE.get(data, index) & 0xFFFFFFFFL) * PRIME64_1;
            h64 = Long.rotateLeft(h64, 23) * PRIME64_2 + PRIME64_3;
            index += 4;
        }

        while (index < len) {
            h64 ^= (data[index++] & 0xFF) * PRIME64_5;
            h64 = Long.rotateLeft(h64, 11) * PRIME64_1;
        }

        h64 ^= h64 >>> 33;
        h64 *= PRIME64_2;
        h64 ^= h64 >>> 29;
        h64 *= PRIME64_3;
        h64 ^= h64 >>> 32;

        return h64;
    }

    private static long round(long acc, long val) {
        acc += val * PRIME64_2;
        acc = Long.rotateLeft(acc, 31);
        acc *= PRIME64_1;
        return acc;
    }

    private static long mergeRound(long acc, long val) {
        val = round(0, val);
        acc ^= val;
        acc = acc * PRIME64_1 + PRIME64_4;
        return acc;
    }

}