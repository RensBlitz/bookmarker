package com.example.bookmarkintel.util;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;

public class UrlNormalizer {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source","utm_medium","utm_campaign","utm_term","utm_content",
            "utm_id","utm_referrer","gclid","fbclid","msclkid","mc_eid","_hsenc","_hsmi"
    ));

    public static String normalize(String inputUrl) {
        try {
            URL url = new URL(inputUrl);
            String protocol = url.getProtocol().toLowerCase(Locale.ROOT);
            String host = url.getHost().toLowerCase(Locale.ROOT);

            // Canonicalize x.com -> twitter.com
            if (host.equals("x.com") || host.equals("www.x.com")) {
                host = "twitter.com";
            }

            int port = url.getPort();
            boolean isDefaultPort = (port == -1) || (protocol.equals("http") && port == 80) || (protocol.equals("https") && port == 443);

            String path = Optional.ofNullable(url.getPath()).orElse("");
            // Trim trailing slash if not root
            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }

            // Filter query params
            Map<String, List<String>> queryParams = splitQuery(url);
            StringBuilder queryBuilder = new StringBuilder();
            boolean first = true;
            for (Map.Entry<String, List<String>> entry : queryParams.entrySet()) {
                String key = entry.getKey();
                if (key == null) continue;
                if (TRACKING_PARAMS.contains(key.toLowerCase(Locale.ROOT))) continue;
                for (String value : entry.getValue()) {
                    if (!first) queryBuilder.append("&");
                    queryBuilder.append(encodeComponent(key)).append("=").append(encodeComponent(value));
                    first = false;
                }
            }
            String query = queryBuilder.toString();

            StringBuilder sb = new StringBuilder();
            sb.append(protocol).append("://").append(host);
            if (!isDefaultPort) {
                sb.append(":").append(port);
            }
            if (!path.isEmpty()) sb.append(path);
            if (!query.isEmpty()) sb.append("?").append(query);
            String normalized = sb.toString();
            // Validate URI syntax
            new URI(normalized);
            return normalized;
        } catch (MalformedURLException | URISyntaxException e) {
            return inputUrl.trim();
        }
    }

    public static String extractDomain(String inputUrl) {
        try {
            URL url = new URL(inputUrl);
            String host = url.getHost().toLowerCase(Locale.ROOT);
            if (host.equals("x.com") || host.equals("www.x.com")) {
                host = "twitter.com";
            }
            return host;
        } catch (MalformedURLException e) {
            return "";
        }
    }

    private static Map<String, List<String>> splitQuery(URL url) {
        Map<String, List<String>> queryPairs = new LinkedHashMap<>();
        String query = url.getQuery();
        if (query == null || query.isEmpty()) return queryPairs;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            String key = idx > 0 ? decodeComponent(pair.substring(0, idx)) : decodeComponent(pair);
            String value = idx > 0 && pair.length() > idx + 1 ? decodeComponent(pair.substring(idx + 1)) : "";
            queryPairs.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        }
        return queryPairs;
    }

    private static String decodeComponent(String s) {
        return s.replace("+", "%20");
    }

    private static String encodeComponent(String s) {
        return s.replace(" ", "%20");
    }
}