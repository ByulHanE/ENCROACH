package com.example.encroach.compat.create.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * 기기 종류별 전기 값 · 단자 자리 (12/8). 단자 좌표 = 북쪽을 보고 놓였을 때 블록 안 px (0~16), face = 그 단자가 붙은 면(북쪽 기준).
 * 놓인 방향(facing)에 맞춰 돌려서 씀 — 위 · 아래를 보는 Create 기기(발전기 · 모터)도 같은 규칙.
 */
public record Spec(String id, int capacity, int maxIn, int maxOut, boolean feIn, boolean feOut, List<Port> inPorts, List<Port> outPorts) {
    public int ins() { return inPorts.size(); }
    public int outs() { return outPorts.size(); }
    public Port inPort(int i) { return inPorts.get(i); }
    public Port outPort(int i) { return outPorts.get(i); }

    public record Port(double x, double y, double z, Direction face) {
        public Vec3 world(BlockPos pos, Direction facing) {
            Vec3 d = rot(new Vec3(x / 16 - 0.5, y / 16 - 0.5, z / 16 - 0.5), facing);
            return new Vec3(pos.getX() + 0.5 + d.x, pos.getY() + 0.5 + d.y, pos.getZ() + 0.5 + d.z);
        }
        public Direction worldFace(Direction facing) {
            Vec3 n = rot(new Vec3(face.getStepX(), face.getStepY(), face.getStepZ()), facing);
            return Direction.getNearest(n.x, n.y, n.z);
        }
    }
    /** 북쪽 기준 → facing 기준 (앞(-z)이 facing 을 보게) */
    public static Vec3 rot(Vec3 v, Direction f) {
        return switch (f) {
            case SOUTH -> new Vec3(-v.x, v.y, -v.z);
            case WEST -> new Vec3(v.z, v.y, -v.x);
            case EAST -> new Vec3(-v.z, v.y, v.x);
            case UP -> new Vec3(v.x, -v.z, v.y);
            case DOWN -> new Vec3(v.x, v.z, -v.y);
            default -> v;
        };
    }

    public static Port p(double x, double y, double z, Direction face) { return new Port(x, y, z, face); }
    static final Direction N = Direction.NORTH, S = Direction.SOUTH, W = Direction.WEST, E = Direction.EAST, U = Direction.UP, D = Direction.DOWN;

    public static final Spec KINETIC_GEN = new Spec("kinetic_generator", 2000, 0, 512, false, true, List.of(), List.of(p(8, 8, 16.6, S)));
    public static final Spec GAS_GEN = new Spec("gas_generator", 4000, 0, 256, false, true, List.of(), List.of(p(8, 9, 16, S)));
    public static final Spec WIND = new Spec("wind_turbine", 2000, 0, 256, false, true, List.of(), List.of(p(8, 3, 11, S)));
    public static final Spec SOLAR = new Spec("solar_panel", 1000, 0, 128, false, true, List.of(), List.of(p(8, 3, 15, S)));
    public static final Spec CAR_BATTERY = new Spec("car_battery", 120000, 256, 256, true, true, List.of(p(4.5, 10, 8, U)), List.of(p(11.5, 10, 8, U)));
    public static final Spec ACCUMULATOR = new Spec("accumulator", 1200000, 1024, 1024, true, true, List.of(p(-0.5, 8, 8, W)), List.of(p(16.5, 8, 8, E)));
    public static final Spec COMBINER = new Spec("combiner", 1000, 4096, 4096, false, false, List.of(p(4, 8, 14, S), p(8, 8, 14, S), p(12, 8, 14, S)), List.of(p(8, 8, 2, N)));
    public static final Spec SPLITTER = new Spec("splitter", 1000, 4096, 4096, false, false, List.of(p(8, 8, 14, S)), List.of(p(4, 8, 2, N), p(8, 8, 2, N), p(12, 8, 2, N)));
    public static final Spec SWITCH = new Spec("power_switch", 500, 4096, 4096, false, false, List.of(p(3, 8, 13, W)), List.of(p(13, 8, 13, E)));
    public static final Spec FE_TERMINAL = new Spec("fe_terminal", 10000, 1024, 1024, true, true, List.of(p(4.5, 16, 8, U)), List.of(p(11.5, 16, 8, U)));
    public static final Spec LAMP = new Spec("electric_lamp", 200, 64, 0, true, false, List.of(p(8, 16, 14.5, U)), List.of());     // 천장 · 벽 모두 위쪽 뒤 (12/8)
    /** 지중 단자함 (12/8): 위 빨강 = 받아서 땅속 전선으로, 위 파랑 = 땅속에서 받아 내보냄 */
    public static final Spec JUNCTION = new Spec("cable_junction", 4000, 1024, 1024, true, true, List.of(p(5, 14.6, 8, U)), List.of(p(11, 14.6, 8, U)));
    public static final Spec FLOODLIGHT = new Spec("floodlight", 400, 64, 0, true, false, List.of(p(8, 2, 13, S)), List.of());
    /** 울타리 발전기 (12/8 · 44): 전기 울타리 칸에 일체형으로 설치 (함은 기둥 앞쪽) · 저장 없음 — 64 는 한 틱에 지나가는 양(펄스 한 번 40)뿐 · 단자는 함 아래 */
    public static final Spec FENCE_ENERGIZER = new Spec("fence_energizer", 64, 64, 0, true, false, List.of(p(8, 1.4, 3.6, D)), List.of());
    public static final Spec CHARGER = new Spec("charger", 4000, 512, 0, true, false, List.of(p(8, 4, 14, S)), List.of());
    public static final Spec RANGE = new Spec("electric_range", 2000, 256, 0, true, false, List.of(p(8, 2, 16, S)), List.of());
    public static final Spec SIREN = new Spec("alarm_siren", 400, 64, 0, true, false, List.of(p(8, 4, 13, S)), List.of());

    // ---------------------------------------------------------------- 12/9 · 56 전력망 · 조명 · 장식 9종
    /** 변압기: 승압(위로)이면 변압기에게만 보냄 · 손실 3% · 한 줄로 4096 까지 */
    public static final Spec TRANSFORMER = new Spec("transformer", 4000, 4096, 4096, false, false, List.of(p(5, 16.6, 8, U)), List.of(p(11, 16.6, 8, U)));
    /** 전신주 (3칸 높이): 가로대 애자 3개 = 각각 빨강(왼쪽) · 파랑(오른쪽) 점 — 받은 전기를 그대로 넘김 · 전신주끼리 전선 64칸 */
    public static final Spec UTILITY_POLE = new Spec("utility_pole", 2000, 1024, 1024, false, false,
            List.of(p(1.6, 46.8, 8, U), p(7.2, 46.8, 8, U), p(12.8, 46.8, 8, U)), List.of(p(3.2, 46.8, 8, U), p(8.8, 46.8, 8, U), p(14.4, 46.8, 8, U)));
    /** 차단기 (벽): 아래 빨강 입력 · 위 파랑 출력 · 너무 많이 흐르면 끊김 */
    public static final Spec CIRCUIT_BREAKER = new Spec("circuit_breaker", 500, 4096, 4096, false, false, List.of(p(8, 1.4, 14, D)), List.of(p(8, 14.6, 14, U)));
    /** 자동 전환 스위치: 뒤 빨강 둘 = 주 전원(왼쪽) · 예비 전원(오른쪽), 뒤 파랑 = 출력 */
    public static final Spec TRANSFER_SWITCH = new Spec("transfer_switch", 500, 2048, 2048, false, false, List.of(p(4, 12, 16.6, S), p(12, 12, 16.6, S)), List.of(p(8, 4, 16.6, S)));
    public static final Spec BATTERY_BANK = new Spec("battery_rack", 400000, 512, 512, true, true, List.of(p(-0.6, 8, 8, W)), List.of(p(16.6, 8, 8, E)));
    /** 페달 발전기: 오른쪽 클릭을 누르고 있으면 페달 · 뒤 파랑 = 출력 */
    public static final Spec PEDAL_GEN = new Spec("pedal_generator", 600, 0, 64, false, true, List.of(), List.of(p(8, 4, 16.6, S)));   // 12/10 · 69: 작게 저장 · 새어 나감
    /** 가로등 (3칸 높이): 기둥 아래 뒤 빨강 */
    public static final Spec STREET_LAMP = new Spec("electric_street_lamp", 400, 64, 0, true, false, List.of(p(8, 3, 12.6, S)), List.of());


    // ---------------------------------------------------------------- 12/9 · 59 생활 · 생존 8종 (모두 뒤 빨강 하나)
    /** 전기 정수기: 옆 물(또는 물 양동이)로 정수 물을 만듦 */
    public static final Spec PURIFIER = new Spec("electric_purifier", 1000, 64, 0, true, false, List.of(p(8, 3, 14.6, S)), List.of());
    /** 에어컨 (벽): 아래 빨강 */
    public static final Spec AIRCON = new Spec("air_conditioner", 2000, 128, 0, true, false, List.of(p(12, 7.4, 13, D)), List.of());
    public static final Spec WASHER = new Spec("washing_machine", 2000, 128, 0, true, false, List.of(p(8, 4, 16.6, S)), List.of());
    public static final Spec MICROWAVE = new Spec("microwave", 2000, 256, 0, true, false, List.of(p(8, 3, 15.6, S)), List.of());
    public static final Spec SEALER = new Spec("vacuum_sealer", 1000, 64, 0, true, false, List.of(p(8, 2, 13.6, S)), List.of());
    public static final Spec KETTLE = new Spec("electric_kettle", 1000, 64, 0, true, false, List.of(p(8, 0.6, 12.6, S)), List.of());
    public static final Spec RADIO = new Spec("shortwave_radio", 500, 32, 0, true, false, List.of(p(8, 3, 12.6, S)), List.of());
    public static final Spec GRILL = new Spec("electric_grill", 2000, 128, 0, true, false, List.of(p(8, 2, 15.6, S)), List.of());
}
