import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * BankShield AI - Rule-based Intrusion Detection System (IDS) & Security Monitor
 *
 * Implements sliding-window detection for:
 * 1. Brute-force Login: >= 5 failed logins from same source within 60 seconds (HIGH severity).
 * 2. Port Scanning: >= 8 distinct destination ports from same source within 30 seconds (MEDIUM/HIGH severity).
 * 3. Traffic Flooding: > 100 requests from same source within 10 seconds (HIGH severity).
 * 4. Normal Activity: Benign events do not trigger attack alerts.
 *
 * Prevents duplicate alerts within active detection windows and provides
 * controlled synthetic simulation for educational localhost testing.
 */
public class SecurityMonitor {

    private static final SecurityMonitor INSTANCE = new SecurityMonitor();

    public static SecurityMonitor getInstance() {
        return INSTANCE;
    }

    private static final DateTimeFormatter ISO_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    .withZone(ZoneId.systemDefault());

    // Window constants in milliseconds
    public static final long BRUTE_FORCE_WINDOW_MS = 60_000L; // 60 seconds
    public static final int BRUTE_FORCE_THRESHOLD = 5;

    public static final long PORT_SCAN_WINDOW_MS = 30_000L; // 30 seconds
    public static final int PORT_SCAN_THRESHOLD = 8;

    public static final long TRAFFIC_FLOOD_WINDOW_MS = 10_000L; // 10 seconds
    public static final int TRAFFIC_FLOOD_THRESHOLD = 100;

    private static final int MAX_HISTORY_EVENTS = 2000;
    private static final int MAX_HISTORY_ALERTS = 500;

    private final AtomicLong eventIdSeq = new AtomicLong(1000);
    private final AtomicLong alertIdSeq = new AtomicLong(1000);

    // Stored events and alerts history
    private final List<SecurityEvent> eventHistory = new ArrayList<>();
    private final List<SecurityAlert> alertHistory = new ArrayList<>();

    // Per-source sliding window tracking: source -> deque of recent events
    private final Map<String, Deque<SecurityEvent>> sourceWindows = new HashMap<>();

    // Duplicate alert suppression: "source:ATTACK_TYPE" -> last alert timestamp
    private final Map<String, Long> lastAlertTimestamps = new HashMap<>();

    // Running aggregate counters
    private int totalAttacks = 0;
    private int criticalSeverityCount = 0;
    private int highSeverityCount = 0;
    private int mediumSeverityCount = 0;
    private int lowSeverityCount = 0;

    public SecurityMonitor() {
        // Initial state
    }

    public String nextEventId() {
        return "EVT-" + eventIdSeq.incrementAndGet();
    }

    public String nextAlertId() {
        return "ALT-" + alertIdSeq.incrementAndGet();
    }

    public static String formatTime(long epochMillis) {
        return ISO_FORMATTER.format(Instant.ofEpochMilli(epochMillis));
    }

    // =========================================================
    // EVENT DATA STRUCTURES
    // =========================================================

    public static class SecurityEvent {
        private final String eventId;
        private final long timestamp;
        private final String formattedTime;
        private final String source;
        private final String destination;
        private final int destinationPort;
        private final String eventType;
        private final String details;

        private String detectionStatus; // "NORMAL", "FLAGGED"
        private String alertSeverity;   // "NONE", "LOW", "MEDIUM", "HIGH", "CRITICAL"
        private String alertDescription;

        public SecurityEvent(String eventId, long timestamp, String source,
                             String destination, int destinationPort,
                             String eventType, String details) {
            this.eventId = eventId;
            this.timestamp = timestamp;
            this.formattedTime = formatTime(timestamp);
            this.source = source != null ? source.trim() : "UNKNOWN";
            this.destination = destination != null ? destination.trim() : "CENTRAL_SERVER";
            this.destinationPort = destinationPort;
            this.eventType = eventType != null ? eventType.trim().toUpperCase(Locale.ROOT) : "REQUEST";
            this.details = details != null ? details : "";
            this.detectionStatus = "NORMAL";
            this.alertSeverity = "NONE";
            this.alertDescription = "Normal activity; no threat detected";
        }

        public String getEventId() { return eventId; }
        public long getTimestamp() { return timestamp; }
        public String getFormattedTime() { return formattedTime; }
        public String getSource() { return source; }
        public String getDestination() { return destination; }
        public int getDestinationPort() { return destinationPort; }
        public String getEventType() { return eventType; }
        public String getDetails() { return details; }
        public String getDetectionStatus() { return detectionStatus; }
        public void setDetectionStatus(String detectionStatus) { this.detectionStatus = detectionStatus; }
        public String getAlertSeverity() { return alertSeverity; }
        public void setAlertSeverity(String alertSeverity) { this.alertSeverity = alertSeverity; }
        public String getAlertDescription() { return alertDescription; }
        public void setAlertDescription(String alertDescription) { this.alertDescription = alertDescription; }
    }

    public static class SecurityAlert {
        private final String alertId;
        private final long timestamp;
        private final String formattedTime;
        private final String source;
        private final String attackType; // "BRUTE_FORCE", "PORT_SCAN", "TRAFFIC_FLOOD"
        private final String severity;   // "MEDIUM", "HIGH", "CRITICAL"
        private final String description;
        private final String triggerEventId;

        public SecurityAlert(String alertId, long timestamp, String source,
                             String attackType, String severity,
                             String description, String triggerEventId) {
            this.alertId = alertId;
            this.timestamp = timestamp;
            this.formattedTime = formatTime(timestamp);
            this.source = source;
            this.attackType = attackType;
            this.severity = severity;
            this.description = description;
            this.triggerEventId = triggerEventId;
        }

        public String getAlertId() { return alertId; }
        public long getTimestamp() { return timestamp; }
        public String getFormattedTime() { return formattedTime; }
        public String getSource() { return source; }
        public String getAttackType() { return attackType; }
        public String getSeverity() { return severity; }
        public String getDescription() { return description; }
        public String getTriggerEventId() { return triggerEventId; }
    }

    public static class SimulationResult {
        public String scenario;
        public String source;
        public List<SecurityEvent> events = new ArrayList<>();
        public List<SecurityAlert> alerts = new ArrayList<>();
        public SecurityEvent primaryEvent;
        public boolean attackDetected;
        public String alertSeverity = "NONE";
        public String alertDescription = "Normal traffic simulation; no threats detected";
    }

    // =========================================================
    // DETECTION ENGINE - PROCESS SINGLE EVENT
    // =========================================================

    /**
     * Feeds an event through the rule-based IDS engine.
     * Evaluates sliding time windows and updates detection status.
     * Prevents duplicate alerts within active detection windows.
     */
    public synchronized SecurityAlert processEvent(SecurityEvent event) {
        String source = event.getSource();
        long now = event.getTimestamp();

        // 1. Maintain sliding window deque for this source
        Deque<SecurityEvent> window = sourceWindows.computeIfAbsent(source, s -> new ArrayDeque<>());
        window.addLast(event);

        // Prune events older than the maximum window (60s) relative to current event timestamp
        long oldestAllowed = now - BRUTE_FORCE_WINDOW_MS;
        while (!window.isEmpty() && window.peekFirst().getTimestamp() < oldestAllowed) {
            window.pollFirst();
        }

        // Add to global event history (capped)
        eventHistory.add(event);
        if (eventHistory.size() > MAX_HISTORY_EVENTS) {
            eventHistory.remove(0);
        }

        // 2. Evaluate Rule A: Brute-Force Login (>= 5 failed logins within 60s)
        SecurityAlert alert = checkBruteForce(source, now, window, event);

        // 3. Evaluate Rule B: Port Scanning (>= 8 distinct ports within 30s)
        if (alert == null) {
            alert = checkPortScan(source, now, window, event);
        }

        // 4. Evaluate Rule C: Traffic Flooding (> 100 requests within 10s)
        if (alert == null) {
            alert = checkTrafficFlood(source, now, window, event);
        }

        // If an alert was generated by one of the rules:
        if (alert != null) {
            event.setDetectionStatus("FLAGGED");
            event.setAlertSeverity(alert.getSeverity());
            event.setAlertDescription(alert.getDescription());

            alertHistory.add(alert);
            if (alertHistory.size() > MAX_HISTORY_ALERTS) {
                alertHistory.remove(0);
            }

            totalAttacks++;
            switch (alert.getSeverity()) {
                case "CRITICAL" -> criticalSeverityCount++;
                case "HIGH" -> highSeverityCount++;
                case "MEDIUM" -> mediumSeverityCount++;
                case "LOW" -> lowSeverityCount++;
            }
        }

        return alert;
    }

    /**
     * Rule A: Brute-Force Login
     * Detects 5 or more failed login attempts from the same source within 60 seconds.
     * Severity: HIGH.
     * Duplicate prevention: suppresses repeated alerts for the same source within 60s window.
     */
    private SecurityAlert checkBruteForce(String source, long now,
                                          Deque<SecurityEvent> window, SecurityEvent currentEvent) {
        if (!"LOGIN_FAILURE".equalsIgnoreCase(currentEvent.getEventType())) {
            return null;
        }

        long windowStart = now - BRUTE_FORCE_WINDOW_MS;
        int failedCount = 0;
        for (SecurityEvent e : window) {
            if (e.getTimestamp() >= windowStart
                    && e.getTimestamp() <= now
                    && "LOGIN_FAILURE".equalsIgnoreCase(e.getEventType())) {
                failedCount++;
            }
        }

        if (failedCount >= BRUTE_FORCE_THRESHOLD) {
            String alertKey = source + ":BRUTE_FORCE";
            Long lastAlert = lastAlertTimestamps.get(alertKey);

            if (lastAlert == null || (now - lastAlert) >= BRUTE_FORCE_WINDOW_MS) {
                // New alert within window
                lastAlertTimestamps.put(alertKey, now);
                String severity = failedCount >= 15 ? "CRITICAL" : "HIGH";
                String desc = String.format(Locale.US,
                        "Brute-force login attack detected: %d failed login attempts within 60s from %s",
                        failedCount, source);

                return new SecurityAlert(nextAlertId(), now, source, "BRUTE_FORCE", severity, desc, currentEvent.getEventId());
            } else {
                // Duplicate alert suppressed for current window
                currentEvent.setDetectionStatus("FLAGGED");
                currentEvent.setAlertSeverity("NONE");
                currentEvent.setAlertDescription(String.format(Locale.US,
                        "Brute-force activity continues (%d failed attempts); duplicate alert suppressed within active 60s window",
                        failedCount));
            }
        }

        return null;
    }

    /**
     * Rule B: Port Scanning
     * Detects attempts to access 8 or more distinct destination ports from the same source within 30 seconds.
     * Severity: MEDIUM (or HIGH if >= 12 ports).
     * Duplicate prevention: suppresses repeated alerts for the same source within 30s window.
     */
    private SecurityAlert checkPortScan(String source, long now,
                                        Deque<SecurityEvent> window, SecurityEvent currentEvent) {
        if (currentEvent.getDestinationPort() <= 0) {
            return null;
        }

        long windowStart = now - PORT_SCAN_WINDOW_MS;
        Set<Integer> distinctPorts = new HashSet<>();
        for (SecurityEvent e : window) {
            if (e.getTimestamp() >= windowStart
                    && e.getTimestamp() <= now
                    && e.getDestinationPort() > 0) {
                distinctPorts.add(e.getDestinationPort());
            }
        }

        if (distinctPorts.size() >= PORT_SCAN_THRESHOLD) {
            String alertKey = source + ":PORT_SCAN";
            Long lastAlert = lastAlertTimestamps.get(alertKey);

            if (lastAlert == null || (now - lastAlert) >= PORT_SCAN_WINDOW_MS) {
                lastAlertTimestamps.put(alertKey, now);
                String severity = distinctPorts.size() >= 12 ? "HIGH" : "MEDIUM";
                String desc = String.format(Locale.US,
                        "Port scanning detected: %d distinct destination ports probed within 30s from %s (%s)",
                        distinctPorts.size(), source, formatPorts(distinctPorts));

                return new SecurityAlert(nextAlertId(), now, source, "PORT_SCAN", severity, desc, currentEvent.getEventId());
            } else {
                // Duplicate suppressed
                currentEvent.setDetectionStatus("FLAGGED");
                currentEvent.setAlertSeverity("NONE");
                currentEvent.setAlertDescription(String.format(Locale.US,
                        "Port scan probe continues (%d ports); duplicate alert suppressed within active 30s window",
                        distinctPorts.size()));
            }
        }

        return null;
    }

    /**
     * Rule C: Traffic Flooding
     * Detects more than 100 requests from the same source within 10 seconds.
     * Severity: HIGH.
     * Duplicate prevention: suppresses repeated alerts for the same source within 10s window.
     */
    private SecurityAlert checkTrafficFlood(String source, long now,
                                            Deque<SecurityEvent> window, SecurityEvent currentEvent) {
        long windowStart = now - TRAFFIC_FLOOD_WINDOW_MS;
        int requestCount = 0;
        for (SecurityEvent e : window) {
            if (e.getTimestamp() >= windowStart && e.getTimestamp() <= now) {
                requestCount++;
            }
        }

        if (requestCount > TRAFFIC_FLOOD_THRESHOLD) {
            String alertKey = source + ":TRAFFIC_FLOOD";
            Long lastAlert = lastAlertTimestamps.get(alertKey);

            if (lastAlert == null || (now - lastAlert) >= TRAFFIC_FLOOD_WINDOW_MS) {
                lastAlertTimestamps.put(alertKey, now);
                String severity = requestCount > 250 ? "CRITICAL" : "HIGH";
                String desc = String.format(Locale.US,
                        "Traffic flood attack detected: %d requests within 10s from %s",
                        requestCount, source);

                return new SecurityAlert(nextAlertId(), now, source, "TRAFFIC_FLOOD", severity, desc, currentEvent.getEventId());
            } else {
                // Duplicate suppressed
                currentEvent.setDetectionStatus("FLAGGED");
                currentEvent.setAlertSeverity("NONE");
                currentEvent.setAlertDescription(String.format(Locale.US,
                        "Flood traffic continues (%d requests); duplicate alert suppressed within active 10s window",
                        requestCount));
            }
        }

        return null;
    }

    private static String formatPorts(Set<Integer> ports) {
        List<Integer> sorted = new ArrayList<>(ports);
        Collections.sort(sorted);
        if (sorted.size() > 8) {
            return sorted.subList(0, 8).toString() + "... (" + sorted.size() + " total)";
        }
        return sorted.toString();
    }

    // =========================================================
    // CONTROLLED ATTACK SIMULATION (LOCALHOST TESTBED)
    // =========================================================

    /**
     * Simulates synthetic traffic scenarios and feeds every event through
     * the real rule-based detection engine.
     *
     * Supported scenarios:
     * - BRUTE_FORCE
     * - PORT_SCAN
     * - TRAFFIC_FLOOD
     * - NORMAL
     */
    public synchronized SimulationResult runSimulation(String scenarioName) {
        if (scenarioName == null || scenarioName.isBlank()) {
            throw new IllegalArgumentException("Scenario name cannot be empty");
        }

        String norm = scenarioName.trim().toUpperCase(Locale.ROOT)
                .replace("-", "_").replace(" ", "_");

        SimulationResult result = new SimulationResult();
        result.scenario = norm;

        long baseTime = System.currentTimeMillis();

        switch (norm) {
            case "BRUTE_FORCE" -> simulateBruteForce(result, baseTime);
            case "PORT_SCAN" -> simulatePortScan(result, baseTime);
            case "TRAFFIC_FLOOD" -> simulateTrafficFlood(result, baseTime);
            case "NORMAL" -> simulateNormal(result, baseTime);
            default -> throw new IllegalArgumentException("Unknown scenario: " + scenarioName
                    + ". Valid scenarios: BRUTE_FORCE, PORT_SCAN, TRAFFIC_FLOOD, NORMAL");
        }

        return result;
    }

    private void simulateBruteForce(SimulationResult result, long baseTime) {
        String source = "SIM-CLIENT-01";
        result.source = source;

        // Reset sliding window state for this simulation source to ensure clean demonstration
        sourceWindows.remove(source);
        lastAlertTimestamps.remove(source + ":BRUTE_FORCE");

        // Generate 6 synthetic failed login attempts (threshold is 5 within 60s)
        for (int i = 1; i <= 6; i++) {
            long eventTime = baseTime + (i * 300L); // 300ms apart
            SecurityEvent evt = new SecurityEvent(
                    nextEventId(),
                    eventTime,
                    source,
                    "BANK-AUTH-01",
                    8081,
                    "LOGIN_FAILURE",
                    "Simulated brute-force login attempt " + i + "/6 (target user: admin)"
            );

            SecurityAlert alert = processEvent(evt);
            result.events.add(evt);

            if (alert != null) {
                result.alerts.add(alert);
                result.attackDetected = true;
                result.alertSeverity = alert.getSeverity();
                result.alertDescription = alert.getDescription();
                result.primaryEvent = evt;
            }
        }

        if (result.primaryEvent == null && !result.events.isEmpty()) {
            result.primaryEvent = result.events.get(result.events.size() - 1);
        }
    }

    private void simulatePortScan(SimulationResult result, long baseTime) {
        String source = "SIM-SCANNER-01";
        result.source = source;

        // Reset sliding window state for this simulation source
        sourceWindows.remove(source);
        lastAlertTimestamps.remove(source + ":PORT_SCAN");

        // 10 distinct ports probed in rapid succession (threshold is 8 distinct ports within 30s)
        int[] targetPorts = {21, 22, 23, 25, 80, 443, 3306, 8080, 8081, 8443};

        for (int i = 0; i < targetPorts.length; i++) {
            int port = targetPorts[i];
            long eventTime = baseTime + (i * 200L); // 200ms apart

            SecurityEvent evt = new SecurityEvent(
                    nextEventId(),
                    eventTime,
                    source,
                    "CENTRAL_SERVER",
                    port,
                    "PORT_ACCESS",
                    "Simulated port probe probe #" + (i + 1) + " targeting port " + port
            );

            SecurityAlert alert = processEvent(evt);
            result.events.add(evt);

            if (alert != null) {
                result.alerts.add(alert);
                result.attackDetected = true;
                result.alertSeverity = alert.getSeverity();
                result.alertDescription = alert.getDescription();
                result.primaryEvent = evt;
            }
        }

        if (result.primaryEvent == null && !result.events.isEmpty()) {
            result.primaryEvent = result.events.get(result.events.size() - 1);
        }
    }

    private void simulateTrafficFlood(SimulationResult result, long baseTime) {
        String source = "SIM-FLOOD-01";
        result.source = source;

        // Reset sliding window state for this simulation source
        sourceWindows.remove(source);
        lastAlertTimestamps.remove(source + ":TRAFFIC_FLOOD");

        // Generate 105 rapid synthetic requests (threshold is > 100 within 10s)
        int totalRequests = 105;
        for (int i = 1; i <= totalRequests; i++) {
            long eventTime = baseTime + (i * 20L); // 20ms apart: 105 * 20 = 2100ms total, well inside 10s

            SecurityEvent evt = new SecurityEvent(
                    nextEventId(),
                    eventTime,
                    source,
                    "CENTRAL_SERVER",
                    8081,
                    "REQUEST",
                    "Simulated high-frequency HTTP request packet #" + i
            );

            SecurityAlert alert = processEvent(evt);
            result.events.add(evt);

            if (alert != null) {
                result.alerts.add(alert);
                result.attackDetected = true;
                result.alertSeverity = alert.getSeverity();
                result.alertDescription = alert.getDescription();
                result.primaryEvent = evt;
            }
        }

        if (result.primaryEvent == null && !result.events.isEmpty()) {
            result.primaryEvent = result.events.get(result.events.size() - 1);
        }
    }

    private void simulateNormal(SimulationResult result, long baseTime) {
        String source = "SIM-USER-01";
        result.source = source;

        sourceWindows.remove(source);

        // 5 standard benign banking events
        String[][] normalOps = {
                {"LOGIN_SUCCESS", "User john_doe authenticated via Multi-Factor Authentication", "8081"},
                {"REQUEST", "GET /api/account/balance HTTP/1.1", "8081"},
                {"TRANSACTION", "POST /api/transaction (TRANSFER INR 12,500 to ACC9871)", "8081"},
                {"REQUEST", "GET /api/security/summary HTTP/1.1", "8081"},
                {"LOGOUT", "User john_doe signed out successfully", "8081"}
        };

        for (int i = 0; i < normalOps.length; i++) {
            long eventTime = baseTime + (i * 800L);
            String type = normalOps[i][0];
            String detail = normalOps[i][1];
            int port = Integer.parseInt(normalOps[i][2]);

            SecurityEvent evt = new SecurityEvent(
                    nextEventId(),
                    eventTime,
                    source,
                    "BANK-CORE-01",
                    port,
                    type,
                    detail
            );

            SecurityAlert alert = processEvent(evt);
            result.events.add(evt);

            if (alert != null) {
                result.alerts.add(alert);
                result.attackDetected = true;
                result.alertSeverity = alert.getSeverity();
                result.alertDescription = alert.getDescription();
            }
        }

        result.attackDetected = false;
        result.alertSeverity = "NONE";
        result.alertDescription = "Normal traffic simulation complete; 0 threats detected";
        result.primaryEvent = result.events.get(result.events.size() - 1);
    }

    // =========================================================
    // JSON SERIALIZATION HELPERS
    // =========================================================

    public synchronized String getSummaryJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"status\":\"ONLINE\",");
        sb.append("\"engine\":\"BankShield Rule-Based IDS v1.0\",");
        sb.append("\"totalEvents\":").append(eventHistory.size()).append(",");
        sb.append("\"totalAttacks\":").append(totalAttacks).append(",");
        sb.append("\"criticalSeverity\":").append(criticalSeverityCount).append(",");
        sb.append("\"highSeverity\":").append(highSeverityCount).append(",");
        sb.append("\"mediumSeverity\":").append(mediumSeverityCount).append(",");
        sb.append("\"lowSeverity\":").append(lowSeverityCount).append(",");
        sb.append("\"recentAlerts\":[");

        // Return up to last 10 alerts in reverse chronological order
        int count = 0;
        for (int i = alertHistory.size() - 1; i >= 0 && count < 10; i--, count++) {
            if (count > 0) sb.append(",");
            appendAlertJson(sb, alertHistory.get(i));
        }

        sb.append("]}");
        return sb.toString();
    }

    public synchronized String getEventsJson(int limit) {
        if (limit <= 0) limit = 100;
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"total\":").append(eventHistory.size()).append(",");
        sb.append("\"events\":[");

        int count = 0;
        // Return most recent events first
        for (int i = eventHistory.size() - 1; i >= 0 && count < limit; i--, count++) {
            if (count > 0) sb.append(",");
            appendEventJson(sb, eventHistory.get(i));
        }

        sb.append("]}");
        return sb.toString();
    }

    public synchronized String getSimulationJson(SimulationResult res) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"status\":\"SUCCESS\",");
        sb.append("\"scenario\":\"").append(escapeJson(res.scenario)).append("\",");

        SecurityEvent primary = res.primaryEvent != null && !res.events.isEmpty()
                ? res.primaryEvent
                : (!res.events.isEmpty() ? res.events.get(0) : null);

        sb.append("\"eventId\":\"").append(primary != null ? escapeJson(primary.getEventId()) : "").append("\",");
        sb.append("\"timestamp\":\"").append(primary != null ? escapeJson(primary.getFormattedTime()) : "").append("\",");
        sb.append("\"source\":\"").append(escapeJson(res.source)).append("\",");
        sb.append("\"sourceIdentifier\":\"").append(escapeJson(res.source)).append("\",");
        sb.append("\"eventType\":\"").append(primary != null ? escapeJson(primary.getEventType()) : "").append("\",");
        sb.append("\"detectionStatus\":\"").append(res.attackDetected ? "ATTACK_DETECTED" : "NORMAL").append("\",");
        sb.append("\"alertSeverity\":\"").append(escapeJson(res.alertSeverity)).append("\",");
        sb.append("\"alertDescription\":\"").append(escapeJson(res.alertDescription)).append("\",");
        sb.append("\"eventsCount\":").append(res.events.size()).append(",");
        sb.append("\"attacksDetected\":").append(res.alerts.size()).append(",");

        sb.append("\"events\":[");
        for (int i = 0; i < res.events.size(); i++) {
            if (i > 0) sb.append(",");
            appendEventJson(sb, res.events.get(i));
        }
        sb.append("],");

        sb.append("\"summary\":").append(getSummaryJson());
        sb.append("}");
        return sb.toString();
    }

    private void appendEventJson(StringBuilder sb, SecurityEvent e) {
        sb.append("{");
        sb.append("\"eventId\":\"").append(escapeJson(e.getEventId())).append("\",");
        sb.append("\"timestamp\":\"").append(escapeJson(e.getFormattedTime())).append("\",");
        sb.append("\"timestampEpoch\":").append(e.getTimestamp()).append(",");
        sb.append("\"source\":\"").append(escapeJson(e.getSource())).append("\",");
        sb.append("\"sourceIdentifier\":\"").append(escapeJson(e.getSource())).append("\",");
        sb.append("\"destination\":\"").append(escapeJson(e.getDestination())).append("\",");
        sb.append("\"destinationPort\":").append(e.getDestinationPort()).append(",");
        sb.append("\"eventType\":\"").append(escapeJson(e.getEventType())).append("\",");
        sb.append("\"details\":\"").append(escapeJson(e.getDetails())).append("\",");
        sb.append("\"detectionStatus\":\"").append(escapeJson(e.getDetectionStatus())).append("\",");
        sb.append("\"alertSeverity\":\"").append(escapeJson(e.getAlertSeverity())).append("\",");
        sb.append("\"alertDescription\":\"").append(escapeJson(e.getAlertDescription())).append("\"");
        sb.append("}");
    }

    private void appendAlertJson(StringBuilder sb, SecurityAlert a) {
        sb.append("{");
        sb.append("\"alertId\":\"").append(escapeJson(a.getAlertId())).append("\",");
        sb.append("\"timestamp\":\"").append(escapeJson(a.getFormattedTime())).append("\",");
        sb.append("\"source\":\"").append(escapeJson(a.getSource())).append("\",");
        sb.append("\"attackType\":\"").append(escapeJson(a.getAttackType())).append("\",");
        sb.append("\"severity\":\"").append(escapeJson(a.getSeverity())).append("\",");
        sb.append("\"description\":\"").append(escapeJson(a.getDescription())).append("\",");
        sb.append("\"triggerEventId\":\"").append(escapeJson(a.getTriggerEventId())).append("\"");
        sb.append("}");
    }

    public static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '"' -> sb.append("\\\"");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}
