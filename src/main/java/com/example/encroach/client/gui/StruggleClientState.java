package com.example.encroach.client.gui;

import com.example.encroach.network.StrugglePayloads;

/** 서버에서 받은 힘겨루기 상태 (클라이언트에서만 값이 바뀜). 화면은 client.StruggleHud 가 그림 */
public final class StruggleClientState {
    private StruggleClientState() {}

    public static volatile boolean active;
    public static volatile float meter, timeLeft;
    public static volatile int sinceUpdate;
    public static volatile boolean justStarted;

    public static void update(StrugglePayloads.State s) {
        if (s.active() && !active) justStarted = true;
        active = s.active();
        meter = s.meter();
        timeLeft = s.timeLeft();
        sinceUpdate = 0;
    }
}
