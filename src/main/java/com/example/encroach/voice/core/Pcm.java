package com.example.encroach.voice.core;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** WAV 를 16비트 모노 PCM 으로 읽고, 16비트 다채널 PCM 을 모노로 합침. 마인크래프트 소리 엔진(OpenAL)은 모노여야 거리 감쇠가 됨. */
public final class Pcm {
    private Pcm() {}

    /** 16비트 모노(리틀엔디언) 소리 한 덩어리. */
    public record Mono16(int sampleRate, short[] samples) {}

    public static Mono16 readWav(byte[] b) throws IOException {
        ByteBuffer in = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN);
        if (b.length < 12 || in.getInt(0) != 0x46464952 /*RIFF*/ || in.getInt(8) != 0x45564157 /*WAVE*/) throw new IOException("WAV 가 아님");
        int pos = 12, fmtTag = -1, ch = 0, rate = 0, bits = 0, dataOff = -1, dataLen = 0;
        while (pos + 8 <= b.length) {
            int id = in.getInt(pos), len = in.getInt(pos + 4), body = pos + 8;
            if (len < 0 || body + (long) len > b.length) len = b.length - body;   // 길이가 잘못 적힌 파일 — 끝까지
            if (id == 0x20746d66 /*fmt */) {
                fmtTag = in.getShort(body) & 0xffff;
                ch = in.getShort(body + 2) & 0xffff;
                rate = in.getInt(body + 4);
                bits = in.getShort(body + 14) & 0xffff;
                if (fmtTag == 0xFFFE && len >= 26) fmtTag = in.getShort(body + 24) & 0xffff;   // WAVE_FORMAT_EXTENSIBLE → 하위 형식
            } else if (id == 0x61746164 /*data*/) {
                dataOff = body; dataLen = len; break;
            }
            pos = body + len + (len & 1);
        }
        if (fmtTag < 0 || dataOff < 0) throw new IOException("WAV 안에 fmt · data 가 없음");
        if (ch < 1 || ch > 8 || rate < 4000 || rate > 192000) throw new IOException("WAV 채널 · 샘플레이트가 이상함: " + ch + "ch " + rate + "Hz");
        boolean pcm = fmtTag == 1, flt = fmtTag == 3;
        if (!(pcm && (bits == 8 || bits == 16 || bits == 24 || bits == 32)) && !(flt && bits == 32))
            throw new IOException("지원하지 않는 WAV 형식(형식 " + fmtTag + ", " + bits + "비트) — PCM 8/16/24/32 · 32비트 실수만");
        int bps = bits / 8, frame = bps * ch, frames = dataLen / frame;
        short[] out = new short[frames];
        for (int i = 0; i < frames; i++) {
            double sum = 0;
            for (int c = 0; c < ch; c++) {
                int o = dataOff + i * frame + c * bps;
                double v;
                if (flt) v = in.getFloat(o);
                else if (bits == 8) v = ((b[o] & 0xff) - 128) / 128.0;
                else if (bits == 16) v = in.getShort(o) / 32768.0;
                else if (bits == 24) v = (((b[o] & 0xff) | ((b[o + 1] & 0xff) << 8) | (b[o + 2] << 16))) / 8388608.0;
                else v = in.getInt(o) / 2147483648.0;
                sum += v;
            }
            out[i] = clip(sum / ch);
        }
        return new Mono16(rate, out);
    }

    /** 16비트 다채널(리틀엔디언) 버퍼를 모노로 합친 새 버퍼(다이렉트 · 리틀엔디언). channels==1 이면 그대로. */
    public static ByteBuffer downmix16(ByteBuffer src, int channels) {
        if (channels <= 1) return src;
        ByteBuffer s = src.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        int frames = s.remaining() / (2 * channels);
        ByteBuffer out = ByteBuffer.allocateDirect(frames * 2).order(ByteOrder.LITTLE_ENDIAN);
        int base = s.position();
        for (int i = 0; i < frames; i++) {
            int sum = 0;
            for (int c = 0; c < channels; c++) sum += s.getShort(base + (i * channels + c) * 2);
            out.putShort((short) (sum / channels));
        }
        out.flip();
        return out;
    }

    static short clip(double v) {
        long x = Math.round(v * 32767.0);
        return (short) Math.max(-32768, Math.min(32767, x));
    }
}
