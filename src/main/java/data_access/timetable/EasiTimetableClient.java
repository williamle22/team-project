package data_access.timetable;

import entity.timetable.CourseOffering;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import use_case.build_timetable.TimetableFetch;
import use_case.build_timetable.TimetableSource;

/**
 * A {@link TimetableSource} that sends {@code GET /getCoursesByCodeAndSectionCode/<code>} to the Timetable Builder, for
 * all codes in parallel. A {@code 404} response means the course has no offerings. Any other status, a response that
 * takes over 15 seconds, or a malformed body marks the code as failed. The client caches each course's offerings until
 * the app closes, so share one client.
 */
public final class EasiTimetableClient implements TimetableSource {
    private static final String ENDPOINT = "/getCoursesByCodeAndSectionCode/";

    private final String baseUrl;
    private final TtbJsonMapper mapper;
    private final HttpClient client = HttpClient.newHttpClient();
    private final Map<String, List<CourseOffering>> cache = new HashMap<>();

    /** {@code baseUrl} is the Timetable Builder's URL, such as {@code https://api.easi.utoronto.ca/ttb}. */
    public EasiTimetableClient(String baseUrl, TtbJsonMapper mapper) {
        this.baseUrl = baseUrl;
        this.mapper = mapper;
    }

    @Override
    public synchronized TimetableFetch fetch(Collection<String> courseCodes) {
        Map<String, List<CourseOffering>> result = new LinkedHashMap<>();
        Set<String> failed = new HashSet<>();
        Map<String, CompletableFuture<HttpResponse<String>>> pending = new LinkedHashMap<>();

        for (String code : courseCodes) {
            if (cache.containsKey(code)) {
                result.put(code, cache.get(code));
            } else {
                pending.put(code, request(code));
            }
        }

        for (Map.Entry<String, CompletableFuture<HttpResponse<String>>> entry : pending.entrySet()) {
            try {
                HttpResponse<String> resp = entry.getValue().join();
                if (resp.statusCode() == 200 || resp.statusCode() == 404) {
                    List<CourseOffering> offerings = mapper.parse(resp.body());
                    result.put(entry.getKey(), offerings);
                    cache.put(entry.getKey(), offerings);
                } else {
                    failed.add(entry.getKey());
                }
            } catch (RuntimeException e) {
                failed.add(entry.getKey());
            }
        }

        return new TimetableFetch(result, failed);
    }

    private CompletableFuture<HttpResponse<String>> request(String code) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(baseUrl + ENDPOINT + code))
                                              .header("Accept", "application/json")
                                              .timeout(Duration.ofSeconds(15))
                                              .GET();

        return client.sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
