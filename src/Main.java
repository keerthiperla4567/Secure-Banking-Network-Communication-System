import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        while (running) {

            printHeader();

            System.out.println("1. Send Transaction");
            System.out.println("2. Run Network Test");
            System.out.println("3. Exit");
            System.out.println();

            int choice = readInt(
                    scanner,
                    "Enter choice: ",
                    1,
                    3
            );

            switch (choice) {

                case 1:
                    sendTransaction(scanner);
                    break;

                case 2:
                    runNetworkTest();
                    break;

                case 3:
                    running = false;

                    System.out.println();
                    System.out.println(
                            "Thank you for using Secure Banking Network System."
                    );
                    break;
            }

            if (running) {

                System.out.println();
                System.out.println(
                        "Press ENTER to continue..."
                );

                scanner.nextLine();
            }
        }

        scanner.close();
    }


    // =========================================================
    // MAIN TRANSACTION FUNCTION
    // =========================================================

    private static void sendTransaction(
            Scanner scanner) {

        System.out.println();
        System.out.println(
                "========== SEND BANK TRANSACTION =========="
        );

        // -----------------------------------------------------
        // Transaction ID
        // -----------------------------------------------------

        System.out.print(
                "Enter Transaction ID : "
        );

        String transactionId =
                scanner.nextLine().trim();

        while (transactionId.isEmpty()) {

            System.out.print(
                    "Transaction ID cannot be empty. Enter again: "
            );

            transactionId =
                    scanner.nextLine().trim();
        }


        // -----------------------------------------------------
        // Branch Selection
        // -----------------------------------------------------

        System.out.println();
        System.out.println(
                "Select Source Branch:"
        );

        System.out.println(
                "1. BRANCH_A"
        );

        System.out.println(
                "2. BRANCH_B"
        );

        System.out.println(
                "3. BRANCH_C"
        );

        System.out.println(
                "4. BRANCH_D"
        );

        int branchChoice =
                readInt(
                        scanner,
                        "Enter branch: ",
                        1,
                        4
                );

        String branch;

        switch (branchChoice) {

            case 1:
                branch = "BRANCH_A";
                break;

            case 2:
                branch = "BRANCH_B";
                break;

            case 3:
                branch = "BRANCH_C";
                break;

            default:
                branch = "BRANCH_D";
                break;
        }


        // -----------------------------------------------------
        // Account Number
        // -----------------------------------------------------

        System.out.print(
                "Enter Account Number : "
        );

        String accountNumber =
                scanner.nextLine().trim();

        while (accountNumber.isEmpty()) {

            System.out.print(
                    "Account number cannot be empty. Enter again: "
            );

            accountNumber =
                    scanner.nextLine().trim();
        }


        // -----------------------------------------------------
        // Amount
        // -----------------------------------------------------

        double amount =
                readDouble(
                        scanner,
                        "Enter Amount          : "
                );

        while (amount <= 0) {

            System.out.println(
                    "Amount must be greater than zero."
            );

            amount =
                    readDouble(
                            scanner,
                            "Enter Amount          : "
                    );
        }


        // -----------------------------------------------------
        // Transaction Type
        // -----------------------------------------------------

        System.out.println();
        System.out.println(
                "Select Transaction Type:"
        );

        System.out.println(
                "1. TRANSFER"
        );

        System.out.println(
                "2. DEPOSIT"
        );

        System.out.println(
                "3. WITHDRAWAL"
        );

        int typeChoice =
                readInt(
                        scanner,
                        "Enter type: ",
                        1,
                        3
                );

        String transactionType;

        switch (typeChoice) {

            case 1:
                transactionType = "TRANSFER";
                break;

            case 2:
                transactionType = "DEPOSIT";
                break;

            default:
                transactionType = "WITHDRAWAL";
                break;
        }


        // -----------------------------------------------------
        // Network Parameters
        // -----------------------------------------------------

        System.out.println();

        int windowSize =
                readInt(
                        scanner,
                        "Enter Sliding Window Size : ",
                        1,
                        10
                );

        int packetLoss =
                readInt(
                        scanner,
                        "Enter Packet Loss (%)     : ",
                        0,
                        80
                );


        // -----------------------------------------------------
        // Create Transaction
        // -----------------------------------------------------

        Transaction transaction =
                new Transaction(
                        transactionId,
                        branch,
                        accountNumber,
                        amount,
                        transactionType
                );

        String originalData =
                transaction.toString();


        // -----------------------------------------------------
        // Display Transaction
        // -----------------------------------------------------

        System.out.println();
        System.out.println(
                "========== TRANSACTION DETAILS =========="
        );

        System.out.println(
                "Transaction ID : "
                + transactionId
        );

        System.out.println(
                "Source Branch  : "
                + branch
        );

        System.out.println(
                "Account        : "
                + accountNumber
        );

        System.out.println(
                "Amount         : "
                + amount
        );

        System.out.println(
                "Type           : "
                + transactionType
        );

        System.out.println(
                "Window Size    : "
                + windowSize
        );

        System.out.println(
                "Packet Loss    : "
                + packetLoss
                + "%"
        );

        System.out.println();
        System.out.println(
                "Original Transaction:"
        );

        System.out.println(originalData);


        // =====================================================
        // ENCRYPTION
        // =====================================================

        System.out.println();
        System.out.println(
                "========== ENCRYPTION =========="
        );

        String key = "BankSecureKey";

        String encryptedData =
                Encryption.encrypt(
                        originalData,
                        key
                );

        System.out.println(
                "Encryption: SUCCESS"
        );

        System.out.println(
                "Encrypted Data:"
        );

        System.out.println(
                encryptedData
        );


        // =====================================================
        // PACKETIZATION
        // =====================================================

        System.out.println();
        System.out.println(
                "========== PACKETIZATION =========="
        );

        int packetSize = 8;

        ArrayList<String> dataPackets =
                new ArrayList<>();

        for (
                int i = 0;
                i < encryptedData.length();
                i += packetSize
        ) {

            int end =
                    Math.min(
                            i + packetSize,
                            encryptedData.length()
                    );

            dataPackets.add(
                    encryptedData.substring(
                            i,
                            end
                    )
            );
        }

        System.out.println(
                "Packet Size: "
                + packetSize
                + " characters"
        );

        System.out.println(
                "Total Packets: "
                + dataPackets.size()
        );


        // =====================================================
        // PACKET CREATION + CRC
        // =====================================================

        System.out.println();
        System.out.println(
                "========== PACKET CREATION =========="
        );

        SlidingWindow slidingWindow =
                new SlidingWindow(windowSize);

        ArrayList<Packet> packets =
                new ArrayList<>();

        for (String data : dataPackets) {

            Packet packet =
                    slidingWindow.createPacket(data);

            packets.add(packet);

            System.out.println(
                    "Packet "
                    + packet.getSequenceNumber()
                    + " | Data = "
                    + packet.getData()
                    + " | CRC = "
                    + packet.getCRC()
            );
        }


        // =====================================================
        // DIJKSTRA ROUTING
        // =====================================================

        System.out.println();
        System.out.println(
                "========== DIJKSTRA ROUTING =========="
        );

        String[] nodes = {

                "BRANCH_A",
                "BRANCH_B",
                "BRANCH_C",
                "BRANCH_D",
                "Router_1",
                "Router_2",
                "Router_3",
                "Central_Server"
        };


        /*
         * Network topology:
         *
         * BRANCH_A ----2---- Router_1
         *      \              |
         *       4             3
         *        \            |
         *         Router_2 ---+
         *          |
         *          2
         *          |
         *       Router_3
         *          |
         *          2
         *          |
         *   Central_Server
         *
         * Other branches are connected to different routers.
         */

        int[][] graph = {

                // A  B  C  D  R1 R2 R3 CS

                {0, 0, 0, 0, 2, 4, 0, 0}, // A
                {0, 0, 0, 0, 0, 2, 4, 0}, // B
                {0, 0, 0, 0, 3, 0, 2, 0}, // C
                {0, 0, 0, 0, 0, 3, 2, 0}, // D
                {2, 0, 3, 0, 0, 3, 0, 0}, // R1
                {4, 2, 0, 3, 3, 0, 2, 0}, // R2
                {0, 4, 2, 2, 0, 2, 0, 2}, // R3
                {0, 0, 0, 0, 0, 0, 2, 0}  // CS
        };


        int sourceIndex =
                branchChoice - 1;

        Dijkstra.findShortestPath(
                graph,
                sourceIndex,
                7,
                nodes
        );


        // =====================================================
        // INITIAL CRC VERIFICATION
        // =====================================================

        System.out.println();
        System.out.println(
                "========== CRC VERIFICATION =========="
        );

        boolean crcValid = true;

        for (Packet packet : packets) {

            boolean valid =
                    CRC.verifyCRC(
                            packet.getData(),
                            packet.getCRC()
                    );

            if (valid) {

                System.out.println(
                        "Packet "
                        + packet.getSequenceNumber()
                        + " -> CRC VALID"
                );

            } else {

                System.out.println(
                        "Packet "
                        + packet.getSequenceNumber()
                        + " -> CRC ERROR"
                );

                crcValid = false;
            }
        }


        // =====================================================
        // NETWORK TRANSMISSION
        // =====================================================

        System.out.println();
        System.out.println(
                "========== SECURE TRANSMISSION =========="
        );

        NetworkSimulator simulator =
                new NetworkSimulator(packetLoss);

        simulator.simulate(
                packets,
                windowSize
        );


        // =====================================================
        // FINAL CRC
        // =====================================================

        System.out.println();
        System.out.println(
                "========== FINAL CRC CHECK =========="
        );

        boolean finalCRC = true;

        for (Packet packet : packets) {

            boolean valid =
                    CRC.verifyCRC(
                            packet.getData(),
                            packet.getCRC()
                    );

            if (valid) {

                System.out.println(
                        "Packet "
                        + packet.getSequenceNumber()
                        + " -> CRC VALID"
                );

            } else {

                System.out.println(
                        "Packet "
                        + packet.getSequenceNumber()
                        + " -> CRC ERROR"
                );

                finalCRC = false;
            }
        }


        // =====================================================
        // DECRYPTION
        // =====================================================

        System.out.println();
        System.out.println(
                "========== DECRYPTION =========="
        );

        String decryptedData =
                Encryption.decrypt(
                        encryptedData,
                        key
                );

        System.out.println(
                "Decrypted Transaction:"
        );

        System.out.println(
                decryptedData
        );


        // =====================================================
        // PERFORMANCE RESULTS
        // =====================================================

        simulator.printResults();


        // =====================================================
        // FINAL STATUS
        // =====================================================

        boolean success =
                crcValid
                && finalCRC
                && decryptedData.equals(
                        originalData
                );

        System.out.println();

        System.out.println(
                "=========================================="
        );

        if (success) {

            System.out.println(
                    "     TRANSACTION STATUS: SUCCESS"
            );

        } else {

            System.out.println(
                    "     TRANSACTION STATUS: FAILED"
            );
        }

        System.out.println(
                "=========================================="
        );


        // =====================================================
        // PROJECT SUMMARY
        // =====================================================

        System.out.println();
        System.out.println(
                "========== PROJECT SUMMARY =========="
        );

        System.out.println(
                "Source Branch       : "
                + branch
        );

        System.out.println(
                "Destination         : CENTRAL SERVER"
        );

        System.out.println(
                "Encryption          : "
                + (decryptedData.equals(originalData)
                        ? "SUCCESS"
                        : "FAILED")
        );

        System.out.println(
                "CRC Error Detection : "
                + (finalCRC
                        ? "SUCCESS"
                        : "FAILED")
        );

        System.out.println(
                "Sliding Window      : ACTIVE"
        );

        System.out.println(
                "Go-Back-N           : ACTIVE"
        );

        System.out.println(
                "Dijkstra Routing    : ACTIVE"
        );

        System.out.println(
                "Network Simulation  : ACTIVE"
        );

        System.out.printf(
                "Packet Loss         : %.2f %%\n",
                simulator.getPacketLoss()
        );

        System.out.println(
                "Retransmissions     : "
                + simulator.getRetransmissions()
        );

        System.out.printf(
                "Throughput          : %.2f packets/sec\n",
                simulator.getThroughput()
        );

        System.out.printf(
                "Average Delay       : %.2f ms\n",
                simulator.getAverageDelay()
        );

        System.out.println(
                "Congestion Level    : "
                + simulator.getCongestionLevel()
        );

        System.out.println(
                "=========================================="
        );
    }


    // =========================================================
    // NETWORK TEST
    // =========================================================

    private static void runNetworkTest() {

        System.out.println();
        System.out.println(
                "========== NETWORK TEST =========="
        );

        System.out.println(
                "Running default network test..."
        );

        ArrayList<Packet> packets =
                new ArrayList<>();

        SlidingWindow window =
                new SlidingWindow(4);

        String[] testData = {

                "BANKDATA",
                "SECURETX",
                "PACKET01",
                "NETWORKX",
                "SERVER01"
        };

        for (String data : testData) {

            packets.add(
                    window.createPacket(data)
            );
        }

        NetworkSimulator simulator =
                new NetworkSimulator(20);

        simulator.simulate(
                packets,
                4
        );

        simulator.printResults();
    }


    // =========================================================
    // HEADER
    // =========================================================

    private static void printHeader() {

        System.out.println();

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "     SECURE BANKING NETWORK SYSTEM"
        );

        System.out.println(
                "=========================================="
        );

        System.out.println();
    }


    // =========================================================
    // INTEGER INPUT
    // =========================================================

    private static int readInt(
            Scanner scanner,
            String message,
            int min,
            int max) {

        while (true) {

            System.out.print(message);

            String input =
                    scanner.nextLine().trim();

            try {

                int value =
                        Integer.parseInt(input);

                if (value >= min
                        && value <= max) {

                    return value;
                }

                System.out.println(
                        "Please enter a value between "
                        + min
                        + " and "
                        + max
                        + "."
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number."
                );
            }
        }
    }


    // =========================================================
    // DOUBLE INPUT
    // =========================================================

    private static double readDouble(
            Scanner scanner,
            String message) {

        while (true) {

            System.out.print(message);

            String input =
                    scanner.nextLine().trim();

            try {

                return Double.parseDouble(input);

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid amount."
                );
            }
        }
    }
}
