package kz.regullar.shortener.url;

import java.net.URI;
import java.util.*;

public class UrlNormalizer {

    private static final Set<String> SKIP_PARAMS = Set.of(
            "utm_source", "utm_medium", "utm_campaign",
            "utm_term", "utm_content",
            "fbclid", "gclid", "yclid"
    );

    public static String normalize(String url) throws Exception {
        URI uri = new URI(url);
        StringBuilder sb = new StringBuilder();

        sb.append("https://").append(uri.getHost().toLowerCase());

        int port = uri.getPort();
        if (port != -1 && port != 80 && port != 443) {
            sb.append(':').append(port);
        }

        String path = uri.getPath();
        if (path == null || path.isEmpty()) {
            sb.append('/');
        } else {
            if (path.length() > 1 && path.endsWith("/")) {
                path = path.substring(0, path.length() - 1);
            }
            sb.append(path);
        }

        String query = uri.getQuery();
        if (query != null && !query.isEmpty()) {
            Map<String, String> sortedParams = extractSortedParams(query);
            if (!sortedParams.isEmpty()) {
                sb.append('?');
                for (Map.Entry<String, String> param : sortedParams.entrySet()) {
                    sb.append(param.getKey())
                            .append('=')
                            .append(param.getValue())
                            .append('&');
                }
                sb.setLength(sb.length() - 1);
            }
        }

        return sb.toString();
    }

    private static Map<String, String> extractSortedParams(String query) {
        Map<String, String> params = new TreeMap<>();

        for (String pair : query.split("&")) {
            int eqIndex = pair.indexOf('=');
            String key = eqIndex < 0 ? pair : pair.substring(0, eqIndex);

            if (SKIP_PARAMS.contains(key)) {
                continue;
            }

            String value = eqIndex < 0 ? "" : pair.substring(eqIndex + 1);
            params.put(key, value);
        }

        return params;
    }
}