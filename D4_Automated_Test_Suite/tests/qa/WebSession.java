package qa;

import registration.Registry;
import registration.WebApp;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Drives the real web interface for the end-to-end tests.
 *
 * start() runs the application's own WebApp on a free local port, exactly as Main does.
 * The session then sends the same requests a browser sends: GET the pages, POST the Add
 * and Drop forms, follow the 303 redirect, and reads the HTML page the student would see.
 * No browser, driver or internet connection is needed (N3).
 */
final class WebSession {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private final String base;
    private final HttpClient http = HttpClient.newBuilder()
            .proxy(HttpClient.Builder.NO_PROXY)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(TIMEOUT)
            .build();

    private WebSession(int port) {
        this.base = "http://localhost:" + port;
    }

    /** Starts the application on a free port with the given data, and returns a session against it. */
    static WebSession start(Registry registry) {
        int port = freePort();
        PrintStream console = System.out;
        try {
            System.setOut(new PrintStream(new ByteArrayOutputStream()));   // hide the start-up banner
            new WebApp(registry).start(port);
        } catch (IOException e) {
            throw new UncheckedIOException("The web interface did not start on port " + port, e);
        } finally {
            System.setOut(console);
        }
        return new WebSession(port);
    }

    Page home() {
        return get("/");
    }

    Page signIn(String studentId) {
        return get("/student?id=" + encode(studentId));
    }

    /** Presses Add on the offered-sections table, as the signed-in student. */
    Page add(String studentId, String sectionId) {
        return post("/add", "id=" + encode(studentId) + "&section=" + encode(sectionId));
    }

    /** Presses Drop on the schedule table, as the signed-in student. */
    Page drop(String studentId, String sectionId) {
        return post("/drop", "id=" + encode(studentId) + "&section=" + encode(sectionId));
    }

    private Page get(String path) {
        return send(HttpRequest.newBuilder(URI.create(base + path)).timeout(TIMEOUT).GET().build());
    }

    private Page post(String path, String form) {
        return send(HttpRequest.newBuilder(URI.create(base + path))
                .timeout(TIMEOUT)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build());
    }

    private Page send(HttpRequest request) {
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            return new Page(response.statusCode(), response.body());
        } catch (IOException e) {
            throw new UncheckedIOException("No response from " + request.uri(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    private static int freePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    // ------------------------------------------------------------------ what the student sees

    /** One HTML page as returned to the browser, with readers for the parts the tests check. */
    static final class Page {

        private static final Pattern NOTICE = Pattern.compile("<div class='notice (ok|error)'>(.*?)</div>");
        private static final Pattern ROW_ID = Pattern.compile("<tr><td>([^<]+)</td>");
        private static final Pattern SEATS = Pattern.compile("<td>(\\d+) of (\\d+)</td>");
        private static final Pattern CREDITS = Pattern.compile("Registered credit hours: (\\d+)");

        final int status;
        final String html;

        Page(int status, String html) {
            this.status = status;
            this.html = html;
        }

        /** The text of the green or red notice at the top of the page, or null if there is none. */
        String notice() {
            Matcher m = NOTICE.matcher(html);
            return m.find() ? unescape(m.group(2)) : null;
        }

        boolean noticeIsError() {
            Matcher m = NOTICE.matcher(html);
            return m.find() && m.group(1).equals("error");
        }

        /** Section ids in the "My schedule" table. */
        List<String> scheduledSections() {
            List<String> ids = new ArrayList<>();
            Matcher m = ROW_ID.matcher(between("<h2>My schedule</h2>", "<h2>Offered sections</h2>"));
            while (m.find()) {
                ids.add(m.group(1));
            }
            return ids;
        }

        /** Free seats shown for a section in the "Offered sections" table. */
        int seatsAvailable(String sectionId) {
            String table = between("<h2>Offered sections</h2>", "</table>");
            for (String row : table.split("<tr>")) {
                if (row.startsWith("<td>" + sectionId + "</td>")) {
                    Matcher m = SEATS.matcher(row);
                    if (m.find()) {
                        return Integer.parseInt(m.group(1));
                    }
                }
            }
            throw new AssertionError("Section " + sectionId + " is not in the offered-sections table");
        }

        int registeredCredits() {
            Matcher m = CREDITS.matcher(html);
            if (!m.find()) {
                throw new AssertionError("The page does not show the registered credit hours");
            }
            return Integer.parseInt(m.group(1));
        }

        boolean contains(String text) {
            return html.contains(text);
        }

        private String between(String start, String end) {
            int from = html.indexOf(start);
            if (from < 0) {
                return "";
            }
            int to = html.indexOf(end, from + start.length());
            return to < 0 ? html.substring(from) : html.substring(from, to);
        }

        private static String unescape(String text) {
            return text.replace("&lt;", "<").replace("&gt;", ">").replace("&amp;", "&");
        }
    }
}
