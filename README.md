# jParty

Real‑time PC audio streaming over LAN using Spring Boot and WebSockets.

This app captures your computer’s audio, encodes it to WAV chunks, and streams it to connected clients in your local network. Open the web UI from phones, tablets, or other PCs to listen in sync.

## Features
- Captures system audio via Java Sound API
- Streams audio to browsers over WebSocket (`/audio-stream`)
- Simple web UI at `/` to play/pause and control volume
- Admin page at `/admin` with status info
- Status API: `GET /api/status` returns capture state and connected client count

## Prerequisites
- Java 17+ (verify with `java -version`)
- Maven 3.9+ (or use the included Maven Wrapper `mvnw/mvnw.cmd`)

## Run (Fastest)
Use the Maven Wrapper to run without installing Maven globally:

Windows PowerShell:
```
./mvnw.cmd spring-boot:run
```

macOS/Linux:
```
./mvnw spring-boot:run
```

Then open:
- Local: http://localhost:8080
- Network: http://<your_LAN_IP>:8080 (shown in startup logs)

## Build a JAR and Run
Build the executable JAR:

Windows PowerShell:
```
./mvnw.cmd -DskipTests package
```

macOS/Linux:
```
./mvnw -DskipTests package
```

Run the JAR:
```
java -jar target/jParty-0.0.1-SNAPSHOT.jar
```

## How it works
- `AudioCaptureService` captures PCM audio (44.1kHz, 16‑bit, stereo)
- `WavEncoder` wraps PCM frames into WAV format
- `AudioStreamWebSocketHandler` broadcasts WAV chunks to all connected clients over `/audio-stream`
- `index.html` web UI connects, buffers, and plays the stream
- `WebController` serves UI and exposes `/api/status`

## Configuration
Default port is `8080` (see `src/main/resources/application.yaml`). Override with an env var or JVM arg, e.g.:
```
java -Dserver.port=9090 -jar target/jParty-0.0.1-SNAPSHOT.jar
```

## Access points
- UI: `/`
- Admin: `/admin`
- Status API: `/api/status`
- WebSocket: `ws://<host>:8080/audio-stream`

## Notes & Troubleshooting
- Audio device: If capture fails, ensure a recording device is available and not exclusively locked by other apps.
- Permissions: On first run, your OS may ask to allow microphone/audio access—grant it.
- Firewall: Allow inbound connections on the chosen port (default 8080) to access from other devices.
- LAN IP: The app logs your local network URL at startup; use that from phones/tablets on the same Wi‑Fi.

## Development
Run with live reload (DevTools included):
```
./mvnw spring-boot:run
```

Project entrypoint: `com.jParty.jParty.JPartyApplication`
