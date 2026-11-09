public class Packet {

    private int sequenceNumber;
    private String data;
    private String crc;
    private boolean acknowledged;
    private boolean lost;

    public Packet(
            int sequenceNumber,
            String data,
            String crc) {

        this.sequenceNumber = sequenceNumber;
        this.data = data;
        this.crc = crc;

        this.acknowledged = false;
        this.lost = false;
    }

    public int getSequenceNumber() {
        return sequenceNumber;
    }

    public String getData() {
        return data;
    }

    public String getCRC() {
        return crc;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void setAcknowledged(boolean acknowledged) {
        this.acknowledged = acknowledged;
    }

    public boolean isLost() {
        return lost;
    }

    public void setLost(boolean lost) {
        this.lost = lost;
    }
}
