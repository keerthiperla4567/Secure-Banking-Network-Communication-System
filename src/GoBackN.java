import java.util.ArrayList;

public class GoBackN {

    private int windowSize;

    public GoBackN(int windowSize) {
        this.windowSize = windowSize;
    }

    /*
     * Retransmit packets starting from the lost packet.
     * This represents the Go-Back-N ARQ mechanism.
     */
    public int retransmit(
            ArrayList<Packet> packets,
            int lostIndex) {

        int retransmitted = 0;

        System.out.println();
        System.out.println("========== GO-BACK-N ==========");

        System.out.println(
                "Packet "
                + packets.get(lostIndex).getSequenceNumber()
                + " was lost."
        );

        System.out.println(
                "Timeout occurred."
        );

        System.out.println(
                "Starting Go-Back-N retransmission..."
        );

        for (int i = lostIndex; i < packets.size(); i++) {

            Packet packet = packets.get(i);

            packet.setLost(false);
            packet.setAcknowledged(true);

            retransmitted++;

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

        System.out.println(
                "Go-Back-N retransmission completed."
        );

        return retransmitted;
    }

    public int getWindowSize() {
        return windowSize;
    }
}