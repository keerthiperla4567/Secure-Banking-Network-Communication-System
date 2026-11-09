BANKSHIELD AI - SECURE BANKING NETWORK & IDS (LOCALHOST WEB VERSION)

Folder layout:
cnip/
  src/   -> Java classes + WebServer.java + SecurityMonitor.java
  web/   -> index.html, style.css, app.js

PowerShell commands (run from the bank folder):

1) Compile all Java source files:
   javac -encoding UTF-8 -d src src\*.java

2) Start the localhost server:
   java -cp src WebServer

3) Open in Chrome:
   http://localhost:8081

4) Stop server:
   Ctrl+C

If you edit Java code, compile again before starting the server.
Do not close the terminal while the server is running.
