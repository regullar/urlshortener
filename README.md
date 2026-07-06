# urlshortener

Small Java 21 toolkit for a URL shortener's ID-generation path: normalize a
URL, hash it, and encode the hash as a short Base62 string.

## Components

- `url.UrlNormalizer` — canonicalizes a URL: lowercases the host, strips the
  default port, drops a trailing slash, removes tracking params
  (`utm_*`, `fbclid`, `gclid`, `yclid`), and sorts the remaining query params
  so equivalent URLs normalize to the same string.
- `util.Base62Encoder` — encodes a `long` to/from a `[0-9a-zA-Z]` string.
- `util.MurmurHash` — MurmurHash3, both the 32-bit (`hash32`) and 128-bit
  x64 (`hash128` / allocation-free `hash128To`) variants.
- `util.XxHash` — xxHash64.
- `util.Utils` — turns a digest's leading bytes into an unsigned `long`.
- `Main` — reads a URL, normalizes it, and:
  1. benchmarks SHA-256, Murmur3-128, Murmur3-32, and XxHash64 throughput
     (with JIT warmup) on the normalized URL, and
  2. runs a 1,000,000-sample collision test across all four hashes to
     compare their real-world collision rates.

## Why these hashes

SHA-256 is cryptographically strong but overkill (and slow) for generating
short IDs from URLs that aren't adversarial input. Murmur3 and xxHash are
much faster non-cryptographic hashes; the benchmark exists to make that
trade-off (speed vs. collision rate) visible instead of assumed. A 32-bit
hash space collides fast at scale (birthday bound ~2^16 items) — the
collision test's job is to show that concretely rather than argue about it.

## Build & run

No build tool — plain `javac`/`java` against `src/`.

```
javac -d out $(find src -name "*.java")
java -cp out kz.regullar.shortener.Main
```

Then enter a URL when prompted.
