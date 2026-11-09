import java.util.*;

public class SlidingWindow {

    private int windowSize;
    private int base;
    private int nextSequenceNumber;

    public SlidingWindow(int windowSize) {

        this.windowSize = windowSize;
        this.base = 0;
        this.nextSequenceNumber = 0;
    }

    public boolean canSend() {

        return nextSequenceNumber <
               base + windowSize;
    }

    public Packet createPacket(String data) {

        String crc = CRC.calculateCRC(data);

        Packet packet = new Packet(
                nextSequenceNumber,
                data,
                crc
        );

        nextSequenceNumber++;

        return packet;
    }

    public void acknowledge(int sequenceNumber) {

        if (sequenceNumber >= base) {

            base = sequenceNumber + 1;
        }
    }

    public int getBase() {
        return base;
    }

    public int getWindowSize() {
        return windowSize;
    }

    public int getNextSequenceNumber() {
        return nextSequenceNumber;
    }
}
