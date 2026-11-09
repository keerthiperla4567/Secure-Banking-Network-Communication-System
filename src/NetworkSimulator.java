import java.util.ArrayList;
import java.util.Random;

public class NetworkSimulator {

    private final Random random;

    private final int packetLossPercentage;

    private int packetsSent;
    private int packetsReceived;
    private int packetsLost;
    private int retransmissions;

    private long totalDelay;

    private int lostPacketIndex = -1;

    public NetworkSimulator(int packetLossPercentage) {

        if (packetLossPercentage < 0) {
            packetLossPercentage = 0;
        }

        if (packetLossPercentage > 100) {
            packetLossPercentage = 100;
        }

        this.packetLossPercentage =
                packetLossPercentage;

        random = new Random();

        packetsSent = 0;
        packetsReceived = 0;
        packetsLost = 0;
        retransmissions = 0;
        totalDelay = 0;
    }

    /*
     * Simulates one complete Sliding Window transmission.
     *
     * The first lost packet stops the current window.
     * Go-Back-N then retransmits that packet and all
     * following packets in the current window.
     */
    public void simulate(
            ArrayList<Packet> packets,
            int windowSize) {

        System.out.println();
        System.out.println(
                "=========================================="
        );

        System.out.println(
                "       SLIDING WINDOW TRANSMISSION"
        );

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "Packet Loss Probability: "
                + packetLossPercentage
                + "%"
        );

        System.out.println(
                "Window Size: "
                + windowSize
        );

        System.out.println();

        int base = 0;

        while (base < packets.size()) {

            int windowEnd =
                    Math.min(
                            base + windowSize,
                            packets.size()
                    );

            System.out.println(
                    "Current Window: ["
                    + base
                    + " - "
                    + (windowEnd - 1)
                    + "]"
            );

            boolean windowFailed = false;

            int failedIndex = -1;

            /*
             * Send packets in the current window.
             */
            for (int i = base;
                 i < windowEnd;
                 i++) {

                Packet packet = packets.get(i);

                packetsSent++;

                /*
                 * Simulate a small network delay.
                 */
                long start =
                        System.nanoTime();

                try {
                    Thread.sleep(2);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                long end =
                        System.nanoTime();

                long delay =
                        (end - start) / 1_000_000;

                /*
                 * Random packet loss.
                 */
                boolean lost =
                        random.nextInt(100)
                        < packetLossPercentage;

                if (lost) {

                    packet.setLost(true);
                    packet.setAcknowledged(false);

                    packetsLost++;

                    windowFailed = true;
                    failedIndex = i;

                    lostPacketIndex = i;

                    System.out.println(
                            "Packet "
                            + packet.getSequenceNumber()
                            + " -> LOST"
                    );

                    System.out.println(
                            "ACK "
                            + packet.getSequenceNumber()
                            + " -> NOT RECEIVED"
                    );

                    break;

                } else {

                    packet.setLost(false);
                    packet.setAcknowledged(true);

                    packetsReceived++;

                    totalDelay += delay;

                    System.out.println(
                            "Packet "
                            + packet.getSequenceNumber()
                            + " -> RECEIVED"
                    );

                    System.out.println(
                            "ACK "
                            + packet.getSequenceNumber()
                    );
                }
            }

            /*
             * If a packet was lost, perform Go-Back-N.
             */
            if (windowFailed) {

                System.out.println();

                System.out.println(
                        "WINDOW TRANSMISSION FAILED"
                );

                System.out.println(
                        "Lost Packet: "
                        + packets
                            .get(failedIndex)
                            .getSequenceNumber()
                );

                System.out.println(
                        "Go-Back-N recovery required."
                );

                /*
                 * Retransmit all packets from the
                 * failed packet to the end of the
                 * current window.
                 */
                for (int i = failedIndex;
                     i < windowEnd;
                     i++) {

                    Packet packet =
                            packets.get(i);

                    retransmissions++;
                    packetsSent++;

                    try {
                        Thread.sleep(3);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    packet.setLost(false);
                    packet.setAcknowledged(true);

                    packetsReceived++;

                    totalDelay += 3;

                    System.out.println(
                            "Retransmitting Packet "
                            + packet.getSequenceNumber()
                    );

                    System.out.println(
                            "Packet "
                            + packet.getSequenceNumber()
                            + " -> RECEIVED"
                    );

                    System.out.println(
                            "ACK "
                            + packet.getSequenceNumber()
                    );
                }

                /*
                 * Current window is now successfully
                 * completed.
                 */
                base = windowEnd;

            } else {

                /*
                 * All packets in the window were
                 * successfully acknowledged.
                 */
                base = windowEnd;
            }

            System.out.println();
        }

        System.out.println(
                "All packets successfully transmitted."
        );
    }

    public double getPacketLoss() {

        if (packetsSent == 0) {
            return 0.0;
        }

        return ((double) packetsLost
                / packetsSent) * 100.0;
    }

    /*
     * Throughput is calculated using successfully
     * received packets divided by total simulation
     * delay.
     */
    public double getThroughput() {

        if (totalDelay <= 0) {
            return 0.0;
        }

        return ((double) packetsReceived
                / totalDelay) * 1000.0;
    }

    public double getAverageDelay() {

        if (packetsReceived == 0) {
            return 0.0;
        }

        return (double) totalDelay
                / packetsReceived;
    }

    public int getPacketsSent() {
        return packetsSent;
    }

    public int getPacketsReceived() {
        return packetsReceived;
    }

    public int getPacketsLost() {
        return packetsLost;
    }

    public int getRetransmissions() {
        return retransmissions;
    }

    public int getLostPacketIndex() {
        return lostPacketIndex;
    }

    public String getCongestionLevel() {

        if (packetLossPercentage >= 40) {
            return "HIGH";
        }

        if (packetLossPercentage >= 20) {
            return "MEDIUM";
        }

        return "LOW";
    }

    public void printResults() {

        System.out.println();

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "       NETWORK PERFORMANCE RESULTS"
        );

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "Packets Sent       : "
                + packetsSent
        );

        System.out.println(
                "Packets Received   : "
                + packetsReceived
        );

        System.out.println(
                "Packets Lost       : "
                + packetsLost
        );

        System.out.printf(
                "Packet Loss        : %.2f %%\n",
                getPacketLoss()
        );

        System.out.println(
                "Retransmissions    : "
                + retransmissions
        );

        System.out.printf(
                "Throughput         : %.2f packets/sec\n",
                getThroughput()
        );

        System.out.printf(
                "Average Delay      : %.2f ms\n",
                getAverageDelay()
        );

        System.out.println(
                "Congestion Level   : "
                + getCongestionLevel()
        );

        System.out.println(
                "=========================================="
        );
    }
}
