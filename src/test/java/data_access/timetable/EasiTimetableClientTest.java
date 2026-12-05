package data_access.timetable;

import com.sun.net.httpserver.HttpServer;
import entity.timetable.CourseOffering;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import testutil.JsonFixtures;
import use_case.build_timetable.TimetableFetch;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EasiTimetableClientTest {
    private static final String PATH = "/ttb/getCoursesByCodeAndSectionCode/";

    private final Map<String, Deque<Reply>> replies = new HashMap<>();
    private final List<String> requested = Collections.synchronizedList(new ArrayList<>());
    private final List<String> accepts = Collections.synchronizedList(new ArrayList<>());
    private HttpServer server;
    private EasiTimetableClient client;

    private static final class Reply {
        final int status;
        final String body;

        Reply(int status, String body) {
            this.status = status;
            this.body = body;
        }
    }

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(PATH, exchange -> {
            String code = exchange.getRequestURI().getPath().substring(PATH.length());
            requested.add(code);
            accepts.add(exchange.getRequestHeaders().getFirst("Accept"));
            Reply reply = replies.getOrDefault(code, new ArrayDeque<>()).poll();
            if (reply == null) {
                reply = new Reply(code.equals("ABC123H1") ? 404 : 200, fixture(code));
            }
            byte[] bytes = reply.body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(reply.status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
            exchange.close();
        });
        server.start();
        client = new EasiTimetableClient("http://127.0.0.1:" + server.getAddress().getPort() + "/ttb",
                new TtbJsonMapper());
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    private static String fixture(String code) {
        return JsonFixtures.read("ttb/" + code + ".json");
    }

    private static List<CourseOffering> parsed(String code) {
        return new TtbJsonMapper().parse(fixture(code));
    }

    private void replyOnce(String code, int status, String body) {
        replies.computeIfAbsent(code, c -> new ArrayDeque<>()).add(new Reply(status, body));
    }

    @Test
    void fetchesAndParses() {
        TimetableFetch fetch = client.fetch(List.of("CSC148H1", "ANT100Y1"));

        assertEquals(parsed("CSC148H1"), fetch.offeringsFor("CSC148H1"));
        assertEquals(parsed("ANT100Y1"), fetch.offeringsFor("ANT100Y1"));
        assertEquals(Set.of(), fetch.getFailedCodes());
    }

    @Test
    void sendsAcceptJson() {
        client.fetch(List.of("CSC148H1"));

        assertEquals(List.of("application/json"), accepts);
    }

    @Test
    void cachesBetweenCalls() {
        client.fetch(List.of("CSC148H1"));
        TimetableFetch second = client.fetch(List.of("CSC148H1", "CSC110Y1"));

        assertEquals(List.of("CSC148H1", "CSC110Y1"), requested);
        assertEquals(parsed("CSC148H1"), second.offeringsFor("CSC148H1"));
        assertEquals(parsed("CSC110Y1"), second.offeringsFor("CSC110Y1"));
    }

    @Test
    void noResultsIsEmptyNotFailed() {
        TimetableFetch fetch = client.fetch(List.of("ABC123H1"));

        assertEquals(List.of(), fetch.offeringsFor("ABC123H1"));
        assertEquals(Set.of(), fetch.getFailedCodes());
    }

    @Test
    void notFoundWithOtherStatusIsFailedCode() {
        replyOnce("CSC148H1", 404, "{\"payload\": null, \"status\": [{\"code\": 5000, \"message\": \"error\"}]}");

        assertEquals(Set.of("CSC148H1"), client.fetch(List.of("CSC148H1")).getFailedCodes());
    }

    @Test
    void serverErrorIsFailedCode() {
        replyOnce("CSC148H1", 500, "");

        TimetableFetch fetch = client.fetch(List.of("CSC148H1"));

        assertEquals(Set.of("CSC148H1"), fetch.getFailedCodes());
        assertEquals(List.of(), fetch.offeringsFor("CSC148H1"));
    }

    @Test
    void unparseableBodyIsFailedCode() {
        replyOnce("CSC148H1", 200, "<html>maintenance</html>");

        assertEquals(Set.of("CSC148H1"), client.fetch(List.of("CSC148H1")).getFailedCodes());
    }

    @Test
    void oneFailureDoesntFailOthers() {
        replyOnce("CSC148H1", 500, "");

        TimetableFetch fetch = client.fetch(List.of("CSC148H1", "CSC110Y1"));

        assertEquals(Set.of("CSC148H1"), fetch.getFailedCodes());
        assertEquals(parsed("CSC110Y1"), fetch.offeringsFor("CSC110Y1"));
    }

    @Test
    void failedCodeIsRetried() {
        replyOnce("CSC148H1", 500, "");
        client.fetch(List.of("CSC148H1"));

        TimetableFetch second = client.fetch(List.of("CSC148H1"));

        assertEquals(List.of("CSC148H1", "CSC148H1"), requested);
        assertEquals(Set.of(), second.getFailedCodes());
        assertEquals(parsed("CSC148H1"), second.offeringsFor("CSC148H1"));
    }

    @Test
    void unreachableServerIsFailedCode() throws IOException {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }
        EasiTimetableClient offline = new EasiTimetableClient("http://127.0.0.1:" + port + "/ttb",
                new TtbJsonMapper());

        TimetableFetch fetch = offline.fetch(List.of("CSC148H1"));

        assertEquals(Set.of("CSC148H1"), fetch.getFailedCodes());
        assertTrue(fetch.offeringsFor("CSC148H1").isEmpty());
    }
}
