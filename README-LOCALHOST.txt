SECURE BANKING NETWORK SYSTEM - LOCALHOST WEB VERSION

Folder layout:
cnip/
  src/   -> your Java classes + WebServer.java
  web/   -> index.html, style.css, app.js

PowerShell commands (run from the cnip folder):

1) Compile all Java source files:
   javac -encoding UTF-8 -d src src\*.java

2) Start the localhost server:
   java -cp src WebServer

3) Open in Chrome:
   http://localhost:8080

4) Stop server:
   Ctrl+C

If you edit Java code, compile again before starting the server.
Do not close the terminal while the server is running.
