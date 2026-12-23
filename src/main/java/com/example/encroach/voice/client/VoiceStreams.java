package com.example.encroach.voice.client;

import com.example.encroach.voice.core.Pcm;
import com.example.encroach.voice.core.VoicePack;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;

import javax.sound.sampled.AudioFormat;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;

/** 외부 파일 → 마인크래프트 소리 스트림. 항상 모노로 바꿔 줌(OpenAL 은 모노만 거리 감쇠). */
final class VoiceStreams {
    /** 끝을 알리는 빈 버퍼 — 바닐라 OGG 스트림(JOrbis)도 끝에서 빈 버퍼를 돌려줌(null 은 쓰지 않음). */
    private static ByteBuffer end() { return ByteBuffer.allocateDirect(0); }

    private VoiceStreams() {}

    static AudioStream open(VoicePack.Entry e) throws IOException {
        if (e.format() == VoicePack.Format.WAV) return new PcmStream(Pcm.readWav(Files.readAllBytes(e.file())));
        InputStream in = new BufferedInputStream(Files.newInputStream(e.file()));
        try {
            return new MonoStream(new JOrbisAudioStream(in));
        } catch (IOException | RuntimeException ex) {
            in.close();
            throw ex;
        }
    }

    /** 실패했을 때 넣는 빈 스트림 — 채널이 바로 멈춰 정리됨. */
    static final class Silent implements AudioStream {
        @Override public AudioFormat getFormat() { return new AudioFormat(22050f, 16, 1, true, false); }
        @Override public ByteBuffer read(int size) { return end(); }
        @Override public void close() {}
    }

    /** 미리 읽은 16비트 모노 PCM. */
    static final class PcmStream implements AudioStream {
        private final Pcm.Mono16 pcm;
        private int pos;

        PcmStream(Pcm.Mono16 pcm) { this.pcm = pcm; }

        @Override public AudioFormat getFormat() { return new AudioFormat(pcm.sampleRate(), 16, 1, true, false); }

        @Override
        public ByteBuffer read(int size) {
            short[] s = pcm.samples();
            int n = Math.min(Math.max(size / 2, 1), s.length - pos);
            if (n <= 0) return end();
            ByteBuffer b = ByteBuffer.allocateDirect(n * 2).order(ByteOrder.LITTLE_ENDIAN);
            for (int i = 0; i < n; i++) b.putShort(s[pos + i]);
            pos += n;
            b.flip();
            return b;
        }

        @Override public void close() {}
    }

    /** 다른 스트림(OGG)을 감싸 16비트 스테레오면 모노로 합침. */
    static final class MonoStream implements AudioStream {
        private final AudioStream inner;
        private final int channels;
        private final AudioFormat format;

        MonoStream(AudioStream inner) {
            this.inner = inner;
            AudioFormat f = inner.getFormat();
            this.channels = f.getSampleSizeInBits() == 16 ? f.getChannels() : 1;
            this.format = channels > 1 ? new AudioFormat(f.getSampleRate(), 16, 1, true, false) : f;
        }

        @Override public AudioFormat getFormat() { return format; }

        @Override
        public ByteBuffer read(int size) throws IOException {
            ByteBuffer b = inner.read(size * Math.max(channels, 1));
            if (b == null || !b.hasRemaining()) return end();
            return Pcm.downmix16(b, channels);
        }

        @Override public void close() throws IOException { inner.close(); }
    }
}
