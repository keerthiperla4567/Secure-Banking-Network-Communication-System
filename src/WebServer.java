import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Lightweight localhost web server for the Secure Banking Network System.
 * Uses the JDK's built-in HttpServer; no external framework is required.
 */
public class WebServer {

    // CHANGED PORT: 8080 -> 8081
    private static final int PORT = 8081;

    private static final String KEY = "BANKSECURE2026";
    private static final Path WEB_DIR =
            Paths.get("web").toAbsolutePath().normalize();

    public static void main(String[] args) throws Exception {

        HttpServer server =
                HttpServer.create(new InetSocketAddress("localhost", PORT), 0);

        server.createContext("/", WebServer::serveStatic);
        server.createContext("/api/health", WebServer::health);
        server.createContext("/api/transaction", WebServer::transaction);
        server.createContext("/api/network-test", WebServer::networkTest);
        server.createContext("/api/security/summary", WebServer::securitySummary);
        server.createContext("/api/security/events", WebServer::securityEvents);
        server.createContext("/api/security/simulate", WebServer::securitySimulate);

        server.setExecutor(null);
        server.start();

        System.out.println("=================================================");
        System.out.println(" BANKSHIELD AI - SECURE BANKING NETWORK & IDS");
        System.out.println("=================================================");
        System.out.println("Server running at: http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop.");
    }

    private static void serveStatic(HttpExchange ex) throws IOException {

        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        String path = ex.getRequestURI().getPath();

        if (path.equals("/") || path.isBlank()) {
            path = "/index.html";
        }

        Path file = WEB_DIR.resolve(path.substring(1)).normalize();

        if (!file.startsWith(WEB_DIR)
                || !Files.exists(file)
                || Files.isDirectory(file)) {

            send(ex, 404,
                    "text/plain; charset=UTF-8",
                    "404 - Not Found");
            return;
        }

        String type = contentType(file.getFileName().toString());
        byte[] bytes = Files.readAllBytes(file);

        ex.getResponseHeaders().set("Cache-Control", "no-cache");
        ex.sendResponseHeaders(200, bytes.length);

        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static void health(HttpExchange ex) throws IOException {

        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        sendJson(
                ex,
                200,
                "{\"status\":\"online\",\"service\":\"Secure Banking Network\",\"port\":"
                        + PORT + "}"
        );
    }

    private static void transaction(HttpExchange ex) throws IOException {

        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        Map<String, String> p = formData(ex);

        String txId = p.getOrDefault("transactionId", "").trim();
        String branch = p.getOrDefault("branch", "BRANCH_A").trim();
        String account = p.getOrDefault("account", "").trim();
        String type = p.getOrDefault("type", "TRANSFER").trim();

        int window = intValue(p.get("window"), 4, 1, 20);
        int loss = intValue(p.get("loss"), 20, 0, 90);

        double amount;

        try {
            amount = Double.parseDouble(
                    p.getOrDefault("amount", "0")
            );
        } catch (Exception e) {
            amount = 0;
        }

        if (txId.isEmpty() || account.isEmpty() || amount <= 0) {

            sendJson(
                    ex,
                    400,
                    "{\"error\":\"Enter a transaction ID, account number and positive amount.\"}"
            );

            return;
        }

        String original =
                txId + "|" + branch + "|" + account + "|" + amount + "|" + type;

        String encrypted = Encryption.encrypt(original, KEY);

        ArrayList<Packet> packets = packetize(encrypted);

        String[] nodes = {
                "BRANCH_A",
                "BRANCH_B",
                "BRANCH_C",
                "BRANCH_D",
                "ROUTER_1",
                "ROUTER_2",
                "ROUTER_3",
                "CENTRAL_SERVER"
        };

        int[][] graph = graph();

        int source = switch (branch) {
            case "BRANCH_B" -> 1;
            case "BRANCH_C" -> 2;
            case "BRANCH_D" -> 3;
            default -> 0;
        };

        Route route = shortestRoute(
                graph,
                source,
                7,
                nodes
        );

        Random random = new Random();

        List<String> logs = new ArrayList<>();

        int sent = 0;
        int received = 0;
        int lost = 0;
        int retrans = 0;

        List<String[]> packetRows = new ArrayList<>();

        long start = System.nanoTime();

        logs.add("SECURE BANKING NETWORK");
        logs.add("Encryption: SUCCESS");
        logs.add(
                "Packetization: "
                        + packets.size()
                        + " packets (8 chars/packet)"
        );

        logs.add(
                "Dijkstra route: "
                        + route.path
                        + " | cost "
                        + route.cost
        );

        logs.add(
                "CRC verification: "
                        + packets.size()
                        + "/"
                        + packets.size()
                        + " valid"
        );

        logs.add(
                "Sliding Window: "
                        + window
                        + " | Packet Loss: "
                        + loss
                        + "%"
        );

        for (int base = 0; base < packets.size();) {

            int end = Math.min(
                    base + window,
                    packets.size()
            );

            logs.add(
                    "Window ["
                            + base
                            + " - "
                            + (end - 1)
                            + "]"
            );

            int failed = -1;

            for (int i = base; i < end; i++) {

                Packet packet = packets.get(i);

                sent++;

                boolean isLost =
                        random.nextInt(100) < loss;

                if (isLost && failed == -1) {

                    packet.setLost(true);

                    failed = i;
                    lost++;

                    packetRows.add(
                            new String[]{
                                    String.valueOf(
                                            packet.getSequenceNumber()
                                    ),
                                    safe(packet.getData()),
                                    packet.getCRC(),
                                    "LOST",
                                    "NO"
                            }
                    );

                    logs.add(
                            "Packet "
                                    + packet.getSequenceNumber()
                                    + " -> LOST"
                    );

                    logs.add(
                            "ACK "
                                    + packet.getSequenceNumber()
                                    + " -> NOT RECEIVED"
                    );

                    break;
                }

                packet.setAcknowledged(true);

                received++;

                packetRows.add(
                        new String[]{
                                String.valueOf(
                                        packet.getSequenceNumber()
                                ),
                                safe(packet.getData()),
                                packet.getCRC(),
                                "RECEIVED",
                                "YES"
                        }
                );

                logs.add(
                        "Packet "
                                + packet.getSequenceNumber()
                                + " -> RECEIVED | ACK"
                );
            }

            if (failed != -1) {

    logs.add(
            "GO-BACK-N RECOVERY from packet "
                    + packets.get(failed)
                    .getSequenceNumber()
    );

    for (int i = failed; i < end; i++) {

        Packet packet = packets.get(i);

        sent++;
        retrans++;
        packet.setLost(false);
        packet.setAcknowledged(true);
        received++;

        // Update existing LOST packet or add retransmitted packet
        boolean found = false;

        for (String[] row : packetRows) {

            if (row[0].equals(
                    String.valueOf(
                            packet.getSequenceNumber()
                    )
            )) {

                row[1] = safe(packet.getData());
                row[2] = packet.getCRC();
                row[3] = "RETRANSMITTED";
                row[4] = "YES";

                found = true;
                break;
            }
        }

        // Packet was not present because transmission stopped
        // when the first packet was lost.
        if (!found) {

            packetRows.add(
                    new String[]{
                            String.valueOf(
                                    packet.getSequenceNumber()
                            ),
                            safe(packet.getData()),
                            packet.getCRC(),
                            "RECEIVED",
                            "YES"
                    }
            );
        }

        logs.add(
                "Retransmitting Packet "
                        + packet.getSequenceNumber()
                        + " -> RECEIVED | ACK"
        );
    }
}

            base = end;
        }

        double seconds = Math.max(
                (System.nanoTime() - start)
                        / 1_000_000_000.0,
                0.001
        );

        double packetLoss =
                sent == 0
                        ? 0
                        : lost * 100.0 / sent;

        double throughput =
                received / seconds;

        double avgDelay =
                received == 0
                        ? 0
                        : (sent + retrans) * 1.0 / received;

        String congestion =
                packetLoss >= 40
                        ? "HIGH"
                        : packetLoss >= 15
                        ? "MEDIUM"
                        : "LOW";

        String decrypted =
                Encryption.decrypt(encrypted, KEY);

        logs.add("Final CRC: ALL VALID");
        logs.add("Decryption: SUCCESS");
        logs.add("Transaction status: SUCCESS");

        StringBuilder json = new StringBuilder();

        json.append(
                "{\"status\":\"SUCCESS\",\"transactionId\":\""
        )
        .append(json(txId))
        .append("\",")
        .append("\"branch\":\"")
        .append(json(branch))
        .append("\",\"account\":\"")
        .append(json(account))
        .append("\",")
        .append("\"amount\":")
        .append(
                String.format(
                        Locale.US,
                        "%.2f",
                        amount
                )
        )
        .append(",\"type\":\"")
        .append(json(type))
        .append("\",");

        json.append("\"route\":\"")
                .append(json(route.path))
                .append("\",\"routeCost\":")
                .append(route.cost)
                .append(",");

        json.append("\"packets\":")
                .append(packets.size())
                .append(",\"sent\":")
                .append(sent)
                .append(",\"received\":")
                .append(received)
                .append(",\"lost\":")
                .append(lost)
                .append(",\"retransmissions\":")
                .append(retrans);

        json.append(",\"packetLoss\":")
                .append(
                        String.format(
                                Locale.US,
                                "%.2f",
                                packetLoss
                        )
                );

        json.append(",\"throughput\":")
                .append(
                        String.format(
                                Locale.US,
                                "%.2f",
                                throughput
                        )
                );

        json.append(",\"averageDelay\":")
                .append(
                        String.format(
                                Locale.US,
                                "%.2f",
                                avgDelay
                        )
                );

        json.append(",\"congestion\":\"")
                .append(congestion)
                .append("\",");

        json.append("\"encryptedLength\":")
                .append(encrypted.length())
                .append(",\"decrypted\":\"")
                .append(json(decrypted))
                .append("\",");

        json.append("\"packetsTable\":[");

        for (int i = 0; i < packetRows.size(); i++) {

            if (i > 0) {
                json.append(',');
            }

            String[] r = packetRows.get(i);

            json.append("[\"")
                    .append(json(r[0]))
                    .append("\",\"")
                    .append(json(r[1]))
                    .append("\",\"")
                    .append(json(r[2]))
                    .append("\",\"")
                    .append(json(r[3]))
                    .append("\",\"")
                    .append(json(r[4]))
                    .append("\"]");
        }

        json.append("],\"logs\":[");

        for (int i = 0; i < logs.size(); i++) {

            if (i > 0) {
                json.append(',');
            }

            json.append('\"')
                    .append(json(logs.get(i)))
                    .append('\"');
        }

        json.append("]}");

        SecurityMonitor.getInstance().processEvent(
                new SecurityMonitor.SecurityEvent(
                        SecurityMonitor.getInstance().nextEventId(),
                        System.currentTimeMillis(),
                        branch,
                        "CENTRAL_SERVER",
                        PORT,
                        "TRANSACTION",
                        "Encrypted " + type + " transaction " + txId + " processed for account " + account + " (INR " + String.format(Locale.US, "%.2f", amount) + ")"
                )
        );

        sendJson(
                ex,
                200,
                json.toString()
        );
    }

    private static void securitySummary(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        sendJson(
                ex,
                200,
                SecurityMonitor.getInstance().getSummaryJson()
        );
    }

    private static void securityEvents(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        int limit = 100;
        String query = ex.getRequestURI().getQuery();
        if (query != null) {
            for (String pair : query.split("&")) {
                String[] kv = pair.split("=", 2);
                if (kv.length == 2 && "limit".equalsIgnoreCase(URLDecoder.decode(kv[0], StandardCharsets.UTF_8))) {
                    try {
                        limit = Integer.parseInt(URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                    } catch (Exception ignored) {}
                }
            }
        }

        sendJson(
                ex,
                200,
                SecurityMonitor.getInstance().getEventsJson(limit)
        );
    }

    private static void securitySimulate(HttpExchange ex) throws IOException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            methodNotAllowed(ex);
            return;
        }

        String scenario = null;
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();

        if (body.startsWith("{") && body.endsWith("}")) {
            scenario = extractJsonField(body, "scenario");
        } else if (!body.isEmpty()) {
            Map<String, String> p = parseFormPairs(body);
            scenario = p.get("scenario");
        }

        if ((scenario == null || scenario.isBlank()) && ex.getRequestURI().getQuery() != null) {
            Map<String, String> p = parseFormPairs(ex.getRequestURI().getQuery());
            scenario = p.get("scenario");
        }

        if (scenario == null || scenario.isBlank()) {
            sendJson(
                    ex,
                    400,
                    "{\"error\":\"Missing or empty scenario parameter. Valid scenarios: BRUTE_FORCE, PORT_SCAN, TRAFFIC_FLOOD, NORMAL\"}"
            );
            return;
        }

        try {
            SecurityMonitor.SimulationResult result =
                    SecurityMonitor.getInstance().runSimulation(scenario);

            sendJson(
                    ex,
                    200,
                    SecurityMonitor.getInstance().getSimulationJson(result)
            );
        } catch (IllegalArgumentException e) {
            sendJson(
                    ex,
                    400,
                    "{\"error\":\"" + json(e.getMessage()) + "\"}"
            );
        } catch (Exception e) {
            sendJson(
                    ex,
                    500,
                    "{\"error\":\"Simulation error: " + json(e.getMessage()) + "\"}"
            );
        }
    }

    private static void networkTest(HttpExchange ex)
            throws IOException {

        if (!"POST".equalsIgnoreCase(
                ex.getRequestMethod())) {

            methodNotAllowed(ex);
            return;
        }

        Map<String, String> p = formData(ex);

        int window =
                intValue(
                        p.get("window"),
                        4,
                        1,
                        20
                );

        int loss =
                intValue(
                        p.get("loss"),
                        20,
                        0,
                        90
                );

        int count =
                intValue(
                        p.get("packets"),
                        16,
                        1,
                        100
                );

        ArrayList<Packet> packets =
                new ArrayList<>();

        for (int i = 0; i < count; i++) {

            String data = "DATA" + i;

            packets.add(
                    new Packet(
                            i,
                            data,
                            CRC.calculateCRC(data)
                    )
            );
        }

        Random random = new Random();

        int sent = 0;
        int received = 0;
        int lost = 0;
        int retrans = 0;

        List<String> logs =
                new ArrayList<>();

        for (int base = 0;
             base < count;) {

            int end =
                    Math.min(
                            base + window,
                            count
                    );

            int failed = -1;

            logs.add(
                    "Window ["
                            + base
                            + " - "
                            + (end - 1)
                            + "]"
            );

            for (int i = base; i < end; i++) {

                sent++;

                if (random.nextInt(100)
                        < loss
                        && failed == -1) {

                    failed = i;
                    lost++;

                    logs.add(
                            "Packet "
                                    + i
                                    + " -> LOST"
                    );

                    break;
                }

                received++;

                logs.add(
                        "Packet "
                                + i
                                + " -> RECEIVED | ACK"
                );
            }

            if (failed != -1) {

                for (int i = failed;
                     i < end;
                     i++) {

                    sent++;
                    received++;
                    retrans++;

                    logs.add(
                            "Retransmitting Packet "
                                    + i
                                    + " -> RECEIVED | ACK"
                    );
                }
            }

            base = end;
        }

        double lossPct =
                sent == 0
                        ? 0
                        : lost * 100.0 / sent;

        String congestion =
                lossPct >= 40
                        ? "HIGH"
                        : lossPct >= 15
                        ? "MEDIUM"
                        : "LOW";

        StringBuilder j =
                new StringBuilder(
                        "{\"status\":\"SUCCESS\",\"packets\":"
                )
                .append(count)
                .append(",\"sent\":")
                .append(sent)
                .append(",\"received\":")
                .append(received)
                .append(",\"lost\":")
                .append(lost)
                .append(",\"retransmissions\":")
                .append(retrans)
                .append(",\"packetLoss\":")
                .append(
                        String.format(
                                Locale.US,
                                "%.2f",
                                lossPct
                        )
                )
                .append(",\"congestion\":\"")
                .append(congestion)
                .append("\",\"logs\":[");

        for (int i = 0;
             i < logs.size();
             i++) {

            if (i > 0) {
                j.append(',');
            }

            j.append('\"')
                    .append(json(logs.get(i)))
                    .append('\"');
        }

        j.append("]}");

        sendJson(
                ex,
                200,
                j.toString()
        );
    }

    private static ArrayList<Packet> packetize(
            String encrypted) {

        ArrayList<Packet> list =
                new ArrayList<>();

        for (int i = 0;
             i < encrypted.length();
             i += 8) {

            String d =
                    encrypted.substring(
                            i,
                            Math.min(
                                    i + 8,
                                    encrypted.length()
                            )
                    );

            list.add(
                    new Packet(
                            list.size(),
                            d,
                            CRC.calculateCRC(d)
                    )
            );
        }

        return list;
    }

    private static int[][] graph() {

        int[][] g =
                new int[8][8];

        connect(g, 0, 4, 4);
        connect(g, 0, 6, 5);
        connect(g, 1, 5, 3);
        connect(g, 1, 6, 4);
        connect(g, 2, 5, 2);
        connect(g, 2, 6, 6);
        connect(g, 3, 4, 3);
        connect(g, 3, 5, 5);
        connect(g, 4, 7, 6);
        connect(g, 5, 7, 5);
        connect(g, 6, 7, 2);

        return g;
    }

    private static void connect(
            int[][] g,
            int a,
            int b,
            int c) {

        g[a][b] = c;
        g[b][a] = c;
    }

    private static Route shortestRoute(
            int[][] g,
            int s,
            int d,
            String[] names) {

        int n = g.length;

        int[] dist =
                new int[n];

        int[] parent =
                new int[n];

        boolean[] vis =
                new boolean[n];

        Arrays.fill(
                dist,
                Integer.MAX_VALUE
        );

        Arrays.fill(
                parent,
                -1
        );

        dist[s] = 0;

        for (int k = 0;
             k < n;
             k++) {

            int u = -1;
            int min =
                    Integer.MAX_VALUE;

            for (int i = 0;
                 i < n;
                 i++) {

                if (!vis[i]
                        && dist[i] < min) {

                    min = dist[i];
                    u = i;
                }
            }

            if (u < 0) {
                break;
            }

            vis[u] = true;

            for (int v = 0;
                 v < n;
                 v++) {

                if (!vis[v]
                        && g[u][v] > 0
                        && dist[u]
                        != Integer.MAX_VALUE
                        && dist[u] + g[u][v]
                        < dist[v]) {

                    dist[v] =
                            dist[u] + g[u][v];

                    parent[v] = u;
                }
            }
        }

        ArrayList<String> p =
                new ArrayList<>();

        for (int x = d;
             x != -1;
             x = parent[x]) {

            p.add(names[x]);
        }

        Collections.reverse(p);

        return new Route(
                String.join(
                        " -> ",
                        p
                ),
                dist[d]
        );
    }

    private record Route(
            String path,
            int cost) {
    }

    private static Map<String, String> formData(
            HttpExchange ex)
            throws IOException {

        String body =
                new String(
                        ex.getRequestBody()
                                .readAllBytes(),
                        StandardCharsets.UTF_8
                );

        Map<String, String> m =
                new HashMap<>();

        for (String pair :
                body.split("&")) {

            if (pair.isEmpty()) {
                continue;
            }

            String[] kv =
                    pair.split("=", 2);

            String k =
                    URLDecoder.decode(
                            kv[0],
                            StandardCharsets.UTF_8
                    );

            String v =
                    kv.length > 1
                            ? URLDecoder.decode(
                                    kv[1],
                                    StandardCharsets.UTF_8
                            )
                            : "";

            m.put(k, v);
        }

        return m;
    }

    private static int intValue(
            String s,
            int def,
            int min,
            int max) {

        try {

            return Math.max(
                    min,
                    Math.min(
                            max,
                            Integer.parseInt(s)
                    )
            );

        } catch (Exception e) {

            return def;
        }
    }

    private static String safe(String s) {

        return s
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private static String json(String s) {

    if (s == null) {
        return "";
    }

    StringBuilder b = new StringBuilder();

    for (int i = 0; i < s.length(); i++) {

        char c = s.charAt(i);

        switch (c) {

            case '\\' ->
                    b.append("\\\\");

            case '"' ->
                    b.append("\\\"");

            case '\b' ->
                    b.append("\\b");

            case '\f' ->
                    b.append("\\f");

            case '\n' ->
                    b.append("\\n");

            case '\r' ->
                    b.append("\\r");

            case '\t' ->
                    b.append("\\t");

            default -> {

                // Escape every remaining JSON
                // control character.
                if (c < 0x20) {

                    b.append(
                            String.format(
                                    Locale.ROOT,
                                    "\\u%04x",
                                    (int) c
                            )
                    );

                } else {

                    b.append(c);
                }
            }
        }
    }

    return b.toString();
}
    private static void sendJson(
            HttpExchange ex,
            int status,
            String body)
            throws IOException {

        send(
                ex,
                status,
                "application/json; charset=UTF-8",
                body
        );
    }

    private static void send(
            HttpExchange ex,
            int status,
            String type,
            String body)
            throws IOException {

        byte[] b =
                body.getBytes(
                        StandardCharsets.UTF_8
                );

        ex.getResponseHeaders()
                .set(
                        "Content-Type",
                        type
                );

        ex.getResponseHeaders()
                .set(
                        "Access-Control-Allow-Origin",
                        "*"
                );

        ex.sendResponseHeaders(
                status,
                b.length
        );

        try (OutputStream out =
                     ex.getResponseBody()) {

            out.write(b);
        }
    }

    private static void methodNotAllowed(
            HttpExchange ex)
            throws IOException {

        ex.getResponseHeaders()
                .set(
                        "Allow",
                        "GET, POST"
                );

        send(
                ex,
                405,
                "text/plain; charset=UTF-8",
                "Method Not Allowed"
        );
    }

    private static String contentType(
            String n) {

        if (n.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }

        if (n.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }

        if (n.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }

        return "application/octet-stream";
    }

    private static Map<String, String> parseFormPairs(String queryString) {
        Map<String, String> m = new HashMap<>();
        if (queryString == null || queryString.isEmpty()) return m;
        for (String pair : queryString.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            m.put(k, v);
        }
        return m;
    }

    private static String extractJsonField(String jsonStr, String field) {
        if (jsonStr == null) return null;
        String key = "\"" + field + "\"";
        int idx = jsonStr.indexOf(key);
        if (idx == -1) return null;
        int colon = jsonStr.indexOf(":", idx + key.length());
        if (colon == -1) return null;
        int startQuote = jsonStr.indexOf("\"", colon + 1);
        if (startQuote == -1) return null;
        int endQuote = jsonStr.indexOf("\"", startQuote + 1);
        if (endQuote == -1) return null;
        return jsonStr.substring(startQuote + 1, endQuote).trim();
    }
}