package kz.regullar.shortener.util;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class MurmurHash {

    private static final VarHandle INT_LE =
            MethodHandles.byteArrayViewVarHandle(int[].class, ByteOrder.LITTLE_ENDIAN);
    private static final VarHandle LONG_LE =
            MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.LITTLE_ENDIAN);

    public static long hash32(String data) {
        return hash32(data.getBytes(StandardCharsets.UTF_8));
    }

    public static long hash32(byte[] data) {
        int length = data.length;
        final int c1 = 0xcc9e2d51;
        final int c2 = 0x1b873593;
        int h1 = 0;

        int nblocks = length / 4;

        for (int i = 0; i < nblocks; i++) {
            int idx = i * 4;
            int k1 = (int) INT_LE.get(data, idx);

            k1 *= c1;
            k1 = Integer.rotateLeft(k1, 15);
            k1 *= c2;

            h1 ^= k1;
            h1 = Integer.rotateLeft(h1, 13);
            h1 = h1 * 5 + 0xe6546b64;
        }

        int tailIdx = nblocks * 4;
        int k1 = 0;

        switch (length & 3) {
            case 3:
                k1 ^= ((data[tailIdx + 2] & 0xff) << 16);
            case 2:
                k1 ^= ((data[tailIdx + 1] & 0xff) << 8);
            case 1:
                k1 ^= (data[tailIdx] & 0xff);
                k1 *= c1;
                k1 = Integer.rotateLeft(k1, 15);
                k1 *= c2;
                h1 ^= k1;
        }

        h1 ^= length;
        h1 ^= h1 >>> 16;
        h1 *= 0x85ebca6b;
        h1 ^= h1 >>> 13;
        h1 *= 0xc2b2ae35;
        h1 ^= h1 >>> 16;

        return h1 & 0xFFFFFFFFL;
    }

    public static long[] hash128(String data) {
        return hash128(data.getBytes(StandardCharsets.UTF_8), 0);
    }

    public static long[] hash128(byte[] data) {
        return hash128(data, 0);
    }

    public static long[] hash128(String data, long seed) {
        return hash128(data.getBytes(StandardCharsets.UTF_8), seed);
    }

    public static long[] hash128(byte[] data, long seed) {
        long[] out = new long[2];
        hash128To(data, seed, out);
        return out;
    }

    public static void hash128To(byte[] data, long seed, long[] out) {
        int length = data.length;
        int nblocks = length / 16;

        long h1 = seed;
        long h2 = seed;

        final long c1 = 0x87c37b91114253d5L;
        final long c2 = 0x4cf5ad432745937fL;

        for (int i = 0; i < nblocks; i++) {
            int idx = i * 16;
            long k1 = (long) LONG_LE.get(data, idx);
            long k2 = (long) LONG_LE.get(data, idx + 8);

            k1 *= c1;
            k1 = Long.rotateLeft(k1, 31);
            k1 *= c2;
            h1 ^= k1;

            h1 = Long.rotateLeft(h1, 27);
            h1 += h2;
            h1 = h1 * 5 + 0x52dce729;

            k2 *= c2;
            k2 = Long.rotateLeft(k2, 33);
            k2 *= c1;
            h2 ^= k2;

            h2 = Long.rotateLeft(h2, 31);
            h2 += h1;
            h2 = h2 * 5 + 0x38495ab5;
        }

        int tailIdx = nblocks * 16;
        long k1 = 0;
        long k2 = 0;

        switch (length & 15) {
            case 15: k2 ^= (long)(data[tailIdx + 14] & 0xff) << 48;
            case 14: k2 ^= (long)(data[tailIdx + 13] & 0xff) << 40;
            case 13: k2 ^= (long)(data[tailIdx + 12] & 0xff) << 32;
            case 12: k2 ^= (long)(data[tailIdx + 11] & 0xff) << 24;
            case 11: k2 ^= (long)(data[tailIdx + 10] & 0xff) << 16;
            case 10: k2 ^= (long)(data[tailIdx + 9] & 0xff) << 8;
            case 9:  k2 ^= (long)(data[tailIdx + 8] & 0xff);
                k2 *= c2;
                k2 = Long.rotateLeft(k2, 33);
                k2 *= c1;
                h2 ^= k2;
            case 8:  k1 ^= (long)(data[tailIdx + 7] & 0xff) << 56;
            case 7:  k1 ^= (long)(data[tailIdx + 6] & 0xff) << 48;
            case 6:  k1 ^= (long)(data[tailIdx + 5] & 0xff) << 40;
            case 5:  k1 ^= (long)(data[tailIdx + 4] & 0xff) << 32;
            case 4:  k1 ^= (long)(data[tailIdx + 3] & 0xff) << 24;
            case 3:  k1 ^= (long)(data[tailIdx + 2] & 0xff) << 16;
            case 2:  k1 ^= (long)(data[tailIdx + 1] & 0xff) << 8;
            case 1:  k1 ^= (long)(data[tailIdx] & 0xff);
                k1 *= c1;
                k1 = Long.rotateLeft(k1, 31);
                k1 *= c2;
                h1 ^= k1;
        }

        h1 ^= length;
        h2 ^= length;
        h1 += h2;
        h2 += h1;

        h1 = fmix64(h1);
        h2 = fmix64(h2);
        h1 += h2;
        h2 += h1;

        out[0] = h1;
        out[1] = h2;
    }

    private static long fmix64(long k) {
        k ^= k >>> 33;
        k *= 0xff51afd7ed558ccdL;
        k ^= k >>> 33;
        k *= 0xc4ceb9fe1a85ec53L;
        k ^= k >>> 33;
        return k;
    }
}