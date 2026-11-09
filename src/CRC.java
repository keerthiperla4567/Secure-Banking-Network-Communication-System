public class CRC {

    public static String calculateCRC(String data) {

        long crc = 0xFFFFFFFFL;

        for (byte b : data.getBytes()) {

            crc ^= (b & 0xFF);

            for (int i = 0; i < 8; i++) {

                if ((crc & 1) != 0) {
                    crc = (crc >>> 1) ^ 0xEDB88320L;
                } else {
                    crc >>>= 1;
                }
            }
        }

        crc ^= 0xFFFFFFFFL;

        return String.format("%08X", crc);
    }

    public static boolean verifyCRC(
            String data,
            String receivedCRC) {

        String calculatedCRC = calculateCRC(data);

        return calculatedCRC.equals(receivedCRC);
    }
}
