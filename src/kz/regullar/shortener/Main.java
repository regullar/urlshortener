package kz.regullar.shortener;

import kz.regullar.shortener.url.UrlNormalizer;
import kz.regullar.shortener.util.Base62Encoder;
import kz.regullar.shortener.util.MurmurHash;
import kz.regullar.shortener.util.XxHash;
import kz.regullar.shortener.util.Utils;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class Main {

    public static void main(String[] args) throws Exception {
        String rawUrl;
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter URL: ");
            rawUrl = scanner.nextLine();
        }

        String normalized = UrlNormalizer.normalize(rawUrl);
        byte[] normBytes = normalized.getBytes(StandardCharsets.UTF_8);

        final int WARMUP = 10_000;
        final int ITERATIONS = 100_000;

        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] shaDigest = sha256.digest(normBytes);
        long shaValue = Utils.bytesToUnsignedLong(shaDigest);
        String shaId = Base62Encoder.encode(shaValue);

        long sink = 0;
        for (int i = 0; i < WARMUP; i++) {
            sink ^= Base62Encoder.encode(Utils.bytesToUnsignedLong(sha256.digest(normBytes))).hashCode();
        }

        long start = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            byte[] d = sha256.digest(normBytes);
            sink ^= Base62Encoder.encode(Utils.bytesToUnsignedLong(d)).hashCode();
        }
        double shaTime = (System.nanoTime() - start) / 1_000_000.0;

        long[] murmurOut = new long[2];
        MurmurHash.hash128To(normBytes, 0, murmurOut);
        long murmurValue = murmurOut[0];
        String murmurId = Base62Encoder.encode(murmurValue);

        for (int i = 0; i < WARMUP; i++) {
            MurmurHash.hash128To(normBytes, 0, murmurOut);
            sink ^= Base62Encoder.encode(murmurOut[0]).hashCode();
        }

        start = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            MurmurHash.hash128To(normBytes, 0, murmurOut);
            sink ^= Base62Encoder.encode(murmurOut[0]).hashCode();
        }
        double murmurTime = (System.nanoTime() - start) / 1_000_000.0;

        long murmur32Value = MurmurHash.hash32(normBytes);
        String murmur32Id = Base62Encoder.encode(murmur32Value);

        for (int i = 0; i < WARMUP; i++) {
            sink ^= Base62Encoder.encode(MurmurHash.hash32(normBytes)).hashCode();
        }

        start = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            long h = MurmurHash.hash32(normBytes);
            sink ^= Base62Encoder.encode(h).hashCode();
        }
        double murmur32Time = (System.nanoTime() - start) / 1_000_000.0;

        long xxHashValue = XxHash.hash64(normBytes);
        String xxHashId = Base62Encoder.encode(xxHashValue);

        for (int i = 0; i < WARMUP; i++) {
            sink ^= Base62Encoder.encode(XxHash.hash64(normBytes)).hashCode();
        }

        start = System.nanoTime();
        for (int i = 0; i < ITERATIONS; i++) {
            long h = XxHash.hash64(normBytes);
            sink ^= Base62Encoder.encode(h).hashCode();
        }
        double xxHashTime = (System.nanoTime() - start) / 1_000_000.0;

        System.out.println("\nNormalized : " + normalized);
        System.out.printf("SHA-256    : %s | %7.2f ms | %d ops/s%n",
                shaId, shaTime, (long) (ITERATIONS / (shaTime / 1000)));
        System.out.printf("Murmur3-128: %s | %7.2f ms | %d ops/s%n",
                murmurId, murmurTime, (long) (ITERATIONS / (murmurTime / 1000)));
        System.out.printf("Murmur3-32 : %s | %7.2f ms | %d ops/s%n",
                murmur32Id, murmur32Time, (long) (ITERATIONS / (murmur32Time / 1000)));
        System.out.printf("XxHash64   : %s | %7.2f ms | %d ops/s%n",
                xxHashId, xxHashTime, (long) (ITERATIONS / (xxHashTime / 1000)));

        System.out.printf("Speedup (XxHash vs SHA-256)   : %.1fx%n", shaTime / xxHashTime);
        System.out.printf("Speedup (XxHash vs Murmur3-128): %.1fx%n", murmurTime / xxHashTime);
        System.out.printf("Speedup (XxHash vs Murmur3-32) : %.1fx%n", murmur32Time / xxHashTime);

        System.out.println("(sink: " + sink + ")");

        final int N = 1_000_000;

        Set<Long> shaSet = new HashSet<>();
        Set<Long> murmurSet = new HashSet<>();
        Set<Long> murmur32Set = new HashSet<>();
        Set<Long> xxHashSet = new HashSet<>();

        int shaCollisions = 0;
        int murmurCollisions = 0;
        int murmur32Collisions = 0;
        int xxHashCollisions = 0;

        MessageDigest sha = MessageDigest.getInstance("SHA-256");

        System.out.println("\nRunning collision stress test for " + N + " samples...");
        long t0 = System.nanoTime();

        for (int i = 0; i < N; i++) {
            String url = "https://site.com/page?id=" + i;
            String norm = UrlNormalizer.normalize(url);
            byte[] normB = norm.getBytes(StandardCharsets.UTF_8);

            long shaHash = Utils.bytesToUnsignedLong(sha.digest(normB));
            if (!shaSet.add(shaHash)) shaCollisions++;

            MurmurHash.hash128To(normB, 0, murmurOut);
            if (!murmurSet.add(murmurOut[0])) murmurCollisions++;

            long murmur32Hash = MurmurHash.hash32(normB);
            if (!murmur32Set.add(murmur32Hash)) murmur32Collisions++;

            long xxHash = XxHash.hash64(normB);
            if (!xxHashSet.add(xxHash)) xxHashCollisions++;
        }

        double t = (System.nanoTime() - t0) / 1_000_000.0;

        System.out.println("\n=== COLLISION TEST ===");
        System.out.println("Samples: " + N);
        System.out.println("Time   : " + t + " ms");

        System.out.println("SHA-256 collisions    : " + shaCollisions);
        System.out.println("Murmur3-128 collisions: " + murmurCollisions);
        System.out.println("Murmur3-32 collisions : " + murmur32Collisions);
        System.out.println("XxHash64 collisions   : " + xxHashCollisions);
    }
}