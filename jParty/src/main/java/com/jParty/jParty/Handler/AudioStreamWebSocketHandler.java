package com.jParty.jParty.Handler;



import com.jParty.jParty.Service.AudioCaptureService;
import com.jParty.jParty.Util.WavEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.BinaryWebSocketHandler;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AudioStreamWebSocketHandler extends BinaryWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(AudioStreamWebSocketHandler.class);
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
    private final AudioCaptureService audioCaptureService;

    public AudioStreamWebSocketHandler(AudioCaptureService audioCaptureService) {
        this.audioCaptureService = audioCaptureService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        logger.info("Client connected: {}", session.getId());
        sessions.add(session);

        // Start audio capture if this is the first client
        if (sessions.size() == 1) {
            audioCaptureService.startCapture(this::broadcastAudio);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        logger.info("Client disconnected: {}", session.getId());
        sessions.remove(session);

        // Stop audio capture if no clients are connected
        if (sessions.isEmpty()) {
            audioCaptureService.stopCapture();
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        logger.error("Transport error for session {}: {}", session.getId(), exception.getMessage());
        sessions.remove(session);
        if (session.isOpen()) {
            session.close();
        }
    }

    
    public void broadcastAudio(byte[] audioData) {
        // Encode raw PCM data to WAV format
        byte[] wavData = WavEncoder.encodeToWav(audioData);
        BinaryMessage message = new BinaryMessage(wavData);
        sessions.removeIf(session -> {
            try {
                if (session.isOpen()) {
                    session.sendMessage(message);
                    return false;
                }
                return true;
            } catch (Exception e) {
                logger.error("Error sending audio to session {}: {}", session.getId(), e.getMessage());
                return true;
            }
        });
    }

    public int getConnectedClients() {
        return sessions.size();
    }
}