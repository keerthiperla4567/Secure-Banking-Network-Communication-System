# BankShield AI – Secure Banking Network Communication System

## Project Overview

BankShield AI is a simulated secure banking network communication system designed to demonstrate secure data transmission between multiple bank branches and a central server.

The project combines encryption, error detection, routing algorithms, reliable packet transmission, and intrusion detection to simulate secure banking communication.

## Features

1. **Encryption and Decryption** – Protects transaction information during transmission.
2. **CRC Error Detection** – Detects errors in transmitted packets using Cyclic Redundancy Check.
3. **Sliding Window Protocol** – Controls packet transmission using a defined window size.
4. **Go-Back-N ARQ** – Retransmits packets when packet loss or missing acknowledgements occur.
5. **Dijkstra's Routing Algorithm** – Finds the shortest path between bank branches and the central server.
6. **Network Simulation** – Simulates packet transmission, packet loss, and acknowledgements.
7. **Intrusion Detection System (IDS)** – Simulates security event monitoring and detection.
8. **Web Dashboard** – Provides a browser-based interface for transaction processing, network testing, packet monitoring, and security monitoring.

## Technologies Used

- Java
- HTML
- CSS
- JavaScript
- Git and GitHub

## Project Structure

```text
BankShield-AI/
│
├── src/
│   ├── BankingGUI.java
│   ├── CRC.java
│   ├── Dijkstra.java
│   ├── Encryption.java
│   ├── GoBackN.java
│   ├── Main.java
│   ├── NetworkSimulator.java
│   ├── Packet.java
│   ├── SecurityMonitor.java
│   ├── SlidingWindow.java
│   ├── Transaction.java
│   └── WebServer.java
│
├── web/
│   ├── index.html
│   ├── app.js
│   └── style.css
│
├── README.md
├── README-LOCALHOST.txt
├── .gitignore
└── start-localhost.bat
```

## Requirements

- JDK 17 or later
- Visual Studio Code (recommended)
- Web browser (Google Chrome recommended)
- Git

## How to Run the Project

### Step 1: Open the Project

Open the project folder in Visual Studio Code.

### Step 2: Open Terminal

Select Terminal → New Terminal.

### Step 3: Compile Java Files

```bash
javac -encoding UTF-8 -d src src/*.java
```

### Step 4: Start the Web Server

```bash
java -cp src WebServer
```

### Step 5: Open the Application

Open your browser and visit:

```text
http://localhost:8081
```

The BankShield AI web application will open.

### Step 6: Stop the Server

Press `Ctrl + C` in the terminal.

**Alternative:** On Windows, double-click `start-localhost.bat` to compile and start the web server.

## Applications

- Secure banking communication simulation
- Transaction data protection
- Network packet transmission
- Error detection and recovery
- Shortest-path network routing
- Network security monitoring

## Project Objective

The main objective of this project is to demonstrate how networking concepts and security techniques work together to provide reliable and secure communication in a banking network.

## Disclaimer

This project is developed for educational and demonstration purposes only. It is not a production banking application and should not be used for real financial transactions or real customer data.