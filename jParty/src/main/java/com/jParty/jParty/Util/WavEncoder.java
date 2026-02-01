package com.jParty.jParty.Util;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Utility class to encode raw PCM audio data to WAV format
 */
public class WavEncoder {

    private static final int SAMPLE_RATE = 44100;
    private static final int CHANNELS = 2;
    private static final int BITS_PER_SAMPLE = 16;
    private static final int BYTE_RATE = SAMPLE_RATE * CHANNELS * BITS_PER_SAMPLE / 8;
    private static final int BLOCK_ALIGN = CHANNELS * BITS_PER_SAMPLE / 8;

    /**
     * Encode raw PCM audio data to WAV format
     * @param rawAudioData Raw PCM audio bytes
     * @return Complete WAV file as byte array
     */
    public static byte[] encodeToWav(byte[] rawAudioData) {
        int subChunk2Size = rawAudioData.length;
        int chunkSize = 36 + subChunk2Size;

        ByteBuffer buffer = ByteBuffer.allocate(44 + subChunk2Size);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        // RIFF header
        buffer.put(new byte[]{'R', 'I', 'F', 'F'});
        buffer.putInt(chunkSize);
        buffer.put(new byte[]{'W', 'A', 'V', 'E'});

        // fmt subchunk
        buffer.put(new byte[]{'f', 'm', 't', ' '});
        buffer.putInt(16); // Subchunk1Size (16 for PCM)
        buffer.putShort((short) 1); // AudioFormat (1 for PCM)
        buffer.putShort((short) CHANNELS);
        buffer.putInt(SAMPLE_RATE);
        buffer.putInt(BYTE_RATE);
        buffer.putShort((short) BLOCK_ALIGN);
        buffer.putShort((short) BITS_PER_SAMPLE);

        // data subchunk
        buffer.put(new byte[]{'d', 'a', 't', 'a'});
        buffer.putInt(subChunk2Size);
        buffer.put(rawAudioData);

        return buffer.array();
    }
}
