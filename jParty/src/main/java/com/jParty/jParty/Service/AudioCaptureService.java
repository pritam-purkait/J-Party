package com.jParty.jParty.Service;



import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.sound.sampled.*;
import java.util.function.Consumer;

@Service
public class AudioCaptureService {

    private static final Logger logger = LoggerFactory.getLogger(AudioCaptureService.class);

    // Audio format settings
    private static final float SAMPLE_RATE = 44100.0f;
    private static final int SAMPLE_SIZE_IN_BITS = 16;
    private static final int CHANNELS = 2; // Stereo
    private static final boolean SIGNED = true;
    private static final boolean BIG_ENDIAN = false;

    private TargetDataLine targetLine;
    private Thread captureThread;
    @Getter
    private volatile boolean isCapturing = false;


    public synchronized void startCapture(Consumer<byte[]> audioDataConsumer) {
        if (isCapturing) {
            logger.warn("Audio capture already running");
            return;
        }

        try {
            AudioFormat format = new AudioFormat(
                    SAMPLE_RATE,
                    SAMPLE_SIZE_IN_BITS,
                    CHANNELS,
                    SIGNED,
                    BIG_ENDIAN
            );

            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

            if (!AudioSystem.isLineSupported(info)) {
                logger.error("Audio line not supported");
                throw new LineUnavailableException("Audio line not supported");
            }

            targetLine = (TargetDataLine) AudioSystem.getLine(info);
            targetLine.open(format);
            targetLine.start();

            isCapturing = true;
            logger.info("Audio capture started - Sample Rate: {}, Channels: {}", SAMPLE_RATE, CHANNELS);

            captureThread = new Thread(() -> captureAudio(audioDataConsumer));
            captureThread.setName("AudioCaptureThread");
            captureThread.start();

        } catch (LineUnavailableException e) {
            logger.error("Failed to start audio capture: {}", e.getMessage());
            isCapturing = false;
        }
    }

     //Capture audio data and send to consumers

    private void captureAudio(Consumer<byte[]> audioDataConsumer) {
        byte[] buffer = new byte[4096]; // Buffer size

        while (isCapturing && targetLine != null) {
            try {
                int bytesRead = targetLine.read(buffer, 0, buffer.length);

                if (bytesRead > 0) {
                    byte[] audioChunk = new byte[bytesRead];
                    System.arraycopy(buffer, 0, audioChunk, 0, bytesRead);
                    audioDataConsumer.accept(audioChunk);
                }
            } catch (Exception e) {
                if (isCapturing) {
                    logger.error("Error reading audio data: {}", e.getMessage());
                }
                break;
            }
        }

        logger.info("Audio capture thread stopped");
    }


    public synchronized void stopCapture() {
        if (!isCapturing) {
            return;
        }

        logger.info("Stopping audio capture");
        isCapturing = false;

        if (targetLine != null) {
            targetLine.stop();
            targetLine.close();
            targetLine = null;
        }

        if (captureThread != null) {
            try {
                captureThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            captureThread = null;
        }

        logger.info("Audio capture stopped");
    }


    public void listAvailableAudioDevices() {
        logger.info("Available Audio Devices:");
        Mixer.Info[] mixers = AudioSystem.getMixerInfo();
        for (Mixer.Info mixerInfo : mixers) {
            logger.info("- {}", mixerInfo.getName());
            Mixer mixer = AudioSystem.getMixer(mixerInfo);

            Line.Info[] targetLineInfo = mixer.getTargetLineInfo();
            if (targetLineInfo.length > 0) {
                logger.info("  (Capture device)");
            }
        }
    }

}