package com.example.encroach.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 사람 관절 (요구 #242 · #243 · #248, 관절 v2 2026-12-23 택기어) — 관절 23개 · 부모 계층 (사람 몸 일반 구조: 골반 · 허리 · 가슴 · 목 · 어깨 · 위팔 · 아래팔 · 손목 · 허벅지 · 정강이).
 * v2: 0~19번은 번호 · 이름 그대로, 새 관절은 뒤에 붙임 — 20 Pelvis(골반, 엉덩이 12) · 21 Wrist_R · 22 Wrist_L(손목, 팔꿈치 3px 아래).
 *   Root 는 발바닥(24)으로 옮겨 위치만 맡음 — Root 에 준 회전은 예전처럼 골반 자리에서 돎(기존 동작 그대로).
 *   Tool(손잡이)은 Wrist 아래, 주먹 가운데(팔꿈치 5px 아래).
 * 관절 위치는 바닐라 플레이어 상자 치수에서 직접 잼 (모델 px, y 아래 + · 목 = 0): 엉덩이 12 · 허리 11 · 가슴 6(스킨 경계) · 어깨 2 · 팔꿈치 6 · 무릎 18,
 *   팔은 상자 가운데(±6, 마른 팔 ±5.5) · 다리는 바닐라 회전 중심(±1.9).
 *
 * 계층:
 *   Root ─ Pelvis ─ Thigh_R ─ Leg_R / Knee_R        Pelvis ─ Thigh_L ─ Leg_L / Knee_L
 *                 └ Torso ─ Chest ─ Head
 *                                ├ Shoulder_R ─ Arm_R ─ Hand_R ─ Wrist_R ─ Tool_R / Elbow_R
 *                                └ Shoulder_L ─ Arm_L ─ Hand_L ─ Wrist_L ─ Tool_L / Elbow_L
 * 관절마다 부모 기준 회전(local) → 순운동학(fk)으로 세계 위치 · 회전 → 모델 부위에 씀(apply) · 살 메시 스키닝(SkinnedBody).
 * 부위 ← 관절: 몸통 윗덩어리 ← Chest · 몸통 아랫덩어리 ← Torso · 머리 ← Head · 위팔 ← Arm · 아래팔 ← Hand · 허벅지 ← Thigh · 정강이 ← Leg.
 *   살 메시(SkinnedBody)에서는 손(팔꿈치 3px 아래부터)이 Wrist 를 따름 — 팔꿈치처럼 ±2px 줄에 무게를 섞음(rig/body_*.json).
 * 회전: 모델 축 기준 Z·Y·X (ModelPart 와 같음).
 */
public final class HumanRig {
    private HumanRig() {}
    public static final String LOWER = "lower";

    // ---------------------------------------------------------------- 관절표
    public static final int ROOT = 0, THIGH_R = 1, LEG_R = 2, KNEE_R = 3, THIGH_L = 4, LEG_L = 5, KNEE_L = 6, TORSO = 7, CHEST = 8, HEAD = 9,
            SHOULDER_R = 10, ARM_R = 11, HAND_R = 12, TOOL_R = 13, ELBOW_R = 14, SHOULDER_L = 15, ARM_L = 16, HAND_L = 17, TOOL_L = 18, ELBOW_L = 19,
            PELVIS = 20, WRIST_R = 21, WRIST_L = 22, N = 23;
    public static final String[] NAME = {"Root", "Thigh_R", "Leg_R", "Knee_R", "Thigh_L", "Leg_L", "Knee_L", "Torso", "Chest", "Head",
            "Shoulder_R", "Arm_R", "Hand_R", "Tool_R", "Elbow_R", "Shoulder_L", "Arm_L", "Hand_L", "Tool_L", "Elbow_L",
            "Pelvis", "Wrist_R", "Wrist_L"};
    public static final int[] PARENT = {-1, PELVIS, THIGH_R, THIGH_R, PELVIS, THIGH_L, THIGH_L, PELVIS, TORSO, CHEST,
            CHEST, SHOULDER_R, ARM_R, WRIST_R, ARM_R, CHEST, SHOULDER_L, ARM_L, WRIST_L, ARM_L,
            ROOT, HAND_R, HAND_L};
    /** 순운동학 순서(부모 먼저) — v2 에서 새 관절이 뒤 번호라 관절표 순서와 다름 */
    public static final int[] ORDER = {ROOT, PELVIS, THIGH_R, LEG_R, KNEE_R, THIGH_L, LEG_L, KNEE_L, TORSO, CHEST, HEAD,
            SHOULDER_R, ARM_R, HAND_R, WRIST_R, TOOL_R, ELBOW_R, SHOULDER_L, ARM_L, HAND_L, WRIST_L, TOOL_L, ELBOW_L};
    /** 쉼 자세 관절 위치 (모델 px) — v2: Root 발바닥(24) · Pelvis 엉덩이(12) · Wrist 팔꿈치 3px 아래(9) · Tool 주먹 가운데(11) */
    public static final float[][] REST = {
            {0, 24, 0}, {-1.9F, 12, 0}, {-1.9F, 18, 0}, {-1.9F, 18, 0},
            {1.9F, 12, 0}, {1.9F, 18, 0}, {1.9F, 18, 0},
            {0, 11, 0}, {0, 6, 0}, {0, 0, 0},
            {0, 0, 0}, {-6, 2, 0}, {-6, 6, 0}, {-6, 11, 0}, {-6, 6, 0},
            {0, 0, 0}, {6, 2, 0}, {6, 6, 0}, {6, 11, 0}, {6, 6, 0},
            {0, 12, 0}, {-6, 9, 0}, {6, 9, 0}};
    /** 마른 팔(3px) 스킨: 팔 쪽 x 만 다름 (상자 가운데) */
    public static final float SLIM_ARM_R = -5.5F, SLIM_ARM_L = 5.5F;
    public static final float TORSO_Y = 11F;
    public static float[] rest(int j, boolean slim) {
        float[] p = REST[j];
        if (slim && (j == ARM_R || j == HAND_R || j == WRIST_R || j == TOOL_R || j == ELBOW_R)) return new float[]{SLIM_ARM_R, p[1], p[2]};
        if (slim && (j == ARM_L || j == HAND_L || j == WRIST_L || j == TOOL_L || j == ELBOW_L)) return new float[]{SLIM_ARM_L, p[1], p[2]};
        return p;
    }

    /** 바닐라 부위 틀 원점(쉼 자세, 모델 px): 스킨 · 갑옷 상자가 이 원점 기준으로 놓임 */
    static final float[] V_HEAD = {0, 0, 0}, V_BODY = {0, 0, 0}, V_BODY_LO = {0, 6, 0},
            V_ARM_R = {-5, 2, 0}, V_ARM_L = {5, 2, 0}, V_ARM_LO_R = {-5, 6, 0}, V_ARM_LO_L = {5, 6, 0},
            V_LEG_R = {-1.9F, 12, 0}, V_LEG_L = {1.9F, 12, 0}, V_LEG_LO_R = {-1.9F, 18, 0}, V_LEG_LO_L = {1.9F, 18, 0};

    /** 채널 수: 머리 0-2 · 허리(Torso) 3-5 · 팔 6-11 · 다리 12-17 · 루트 18-22 · 팔꿈치 23-24 · 무릎 25-26 · 가슴(Chest) 27-29 ·
     *  어깨(Shoulder) 30-33 = 오른 올림° · 오른 앞으로° · 왼 올림° · 왼 앞으로° */
    public static final int CH = 34;
    /** 몸통 위 · 아래를 한 덩어리로 그림 (장비 호환) */
    public static boolean RIGID_TORSO = true;
    public static final int CH_CHEST = 27, CH_SHOULDER_R = 30, CH_SHOULDER_L = 32;

    // ---------------------------------------------------------------- 뼈대 (관절 회전 → 순운동학)
    public static final class Skeleton {
        public final boolean slim;
        /** 관절마다 부모 기준 회전 행렬(3x3, 행 우선) */
        public final float[][] local = new float[N][];
        /** 루트 위치(모델 px) — 기본은 쉼 자세 */
        public final float[] root;
        final float[][] wR = new float[N][], wP = new float[N][];

        public Skeleton(boolean slim) {
            this.slim = slim;
            for (int j = 0; j < N; j++) local[j] = I();
            root = REST[ROOT].clone();
        }
        /** 관절 회전(도, 부모 기준 X·Y·Z) */
        public Skeleton set(int j, float x, float y, float z) { local[j] = rot(x * Mth.DEG_TO_RAD, y * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD); return this; }
        /** 관절 회전을 더함(도): 지금 회전 뒤에 곱함 */
        public Skeleton add(int j, float x, float y, float z) { local[j] = mm(local[j], rot(x * Mth.DEG_TO_RAD, y * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD)); return this; }

        /** 관절 회전을 사원수(x, y, z, w)로 */
        public float[] quat(int j) { return toQuat(local[j]); }
        public void quat(int j, float[] q) { local[j] = fromQuat(q); }
        /** 관절을 몸(모델) 축 기준으로 더 돌림(도) — 부모가 어떻게 돌아가 있든 모델 X(숙임) · Y(돎) · Z 축으로 */
        public void addWorld(int j, float x, float y, float z) {
            fk();
            int p = PARENT[j];
            float[] P = p < 0 ? I() : wR[p];
            local[j] = mm(mm(mm(tr(P), rot(x * Mth.DEG_TO_RAD, y * Mth.DEG_TO_RAD, z * Mth.DEG_TO_RAD)), P), local[j]);
        }

        /** 순운동학: 부모 → 자식 순서(ORDER).
         *  Root 는 위치만 옮김 — Pelvis 자리는 Root 회전과 상관없이 Root 위치 + 쉼 거리, Root 회전은 Pelvis 자리에서 돎(v1 과 같은 결과) */
        public void fk() {
            for (int j : ORDER) {
                int p = PARENT[j];
                if (p < 0) { wR[j] = local[j]; wP[j] = root.clone(); continue; }
                float[] a = rest(j, slim), b = rest(p, slim);
                wR[j] = mm(wR[p], local[j]);
                float[] off = p == ROOT ? new float[]{a[0] - b[0], a[1] - b[1], a[2] - b[2]} : mul(wR[p], a[0] - b[0], a[1] - b[1], a[2] - b[2]);
                wP[j] = add3(wP[p], off);
            }
        }
        /** 관절 세계 위치 · 회전 (fk 뒤) */
        public float[] pos(int j) { return wP[j]; }
        public float[] rotm(int j) { return wR[j]; }

        /** 관절 j 에 붙은 부위 틀(쉼 원점 v)의 세계 위치 · 회전 */
        float[][] frame(int j, float[] v) {
            float[] a = rest(j, slim);
            return new float[][]{add3(wP[j], mul(wR[j], v[0] - a[0], v[1] - a[1], v[2] - a[2])), wR[j]};
        }

        /**
         * 결과를 모델 부위에 씀. 위팔 · 허벅지 · 몸통의 자식 "lower" 는 부모 부위 기준으로 바꿔 적음. null 부위는 건너뜀.
         */
        public void apply(ModelPart head, ModelPart body, ModelPart rArm, ModelPart lArm, ModelPart rLeg, ModelPart lLeg) {
            fk();
            put(head, null, frame(HEAD, V_HEAD));
            float[][] fb = frame(CHEST, V_BODY);
            put(body, null, fb);
            // 몸통 아랫덩어리: 가슴과 한 덩어리로 (RIGID_TORSO) — 갑옷 · 조끼 · Curios 장비는 몸통을 12px 한 상자로 그려서
            // 아랫덩어리만 따로 돌면 장비 아래쪽이 허리 밖으로 삐져나옴. 꺼 두면 아랫덩어리는 허리(Torso) 관절을 따름
            if (body != null) put(lower(body), fb, RIGID_TORSO ? new float[][]{add3(fb[0], mul(fb[1], V_BODY_LO[0], V_BODY_LO[1], V_BODY_LO[2])), fb[1]} : frame(TORSO, V_BODY_LO));
            limb(rArm, frame(ARM_R, V_ARM_R), frame(HAND_R, V_ARM_LO_R));
            limb(lArm, frame(ARM_L, V_ARM_L), frame(HAND_L, V_ARM_LO_L));
            limb(rLeg, frame(THIGH_R, V_LEG_R), frame(LEG_R, V_LEG_LO_R));
            limb(lLeg, frame(THIGH_L, V_LEG_L), frame(LEG_L, V_LEG_LO_L));
        }
        private static void limb(ModelPart up, float[][] fu, float[][] fl) {
            if (up == null) return;
            put(up, null, fu);
            put(lower(up), fu, fl);
        }
        private static void put(ModelPart p, float[][] parent, float[][] f) {
            if (p == null) return;
            if (parent == null) { p.setPos(f[0][0], f[0][1], f[0][2]); HumanRig.set(p, f[1]); return; }
            float[] t = tr(parent[1]);
            float[] o = mul(t, f[0][0] - parent[0][0], f[0][1] - parent[0][1], f[0][2] - parent[0][2]);
            p.setPos(o[0], o[1], o[2]);
            HumanRig.set(p, mm(t, f[1]));
        }

        /**
         * 채널(도, PmcPose 34채널) → 관절 회전. 루트 채널(18-22)은 렌더러가 몸 전체에 적용.
         */
        public static Skeleton fromChannels(float[] ch, boolean slim) {
            Skeleton s = new Skeleton(slim);
            s.set(TORSO, ch[3], ch[4], ch[5]);
            s.set(HEAD, ch[0], ch[1], ch[2]);
            s.set(ARM_R, ch[6], ch[7], ch[8]); s.set(ARM_L, ch[9], ch[10], ch[11]);
            s.set(THIGH_R, ch[12], ch[13], ch[14]); s.set(THIGH_L, ch[15], ch[16], ch[17]);
            s.set(HAND_R, -ch[23], 0, 0); s.set(HAND_L, -ch[24], 0, 0);
            s.set(LEG_R, ch[25], 0, 0); s.set(LEG_L, ch[26], 0, 0);
            if (ch.length >= CH) {
                s.set(CHEST, ch[27], ch[28], ch[29]);
                s.set(SHOULDER_R, 0, -ch[31], ch[30]);                 // 오른 어깨: 올림 = +Z, 앞으로 = −Y
                s.set(SHOULDER_L, 0, ch[33], -ch[32]);
            }
            return s;
        }

        /**
         * 다른 코드(바닐라 · 파쿠르 · 담배 · TaCZ 등)가 잡은 부위 각도 → 관절 회전. 세계 각도는 그대로 두고 위치만 계층에서 나옴.
         * 루트 = 두 허벅지 위치의 가운데(발이 땅에 붙은 채), 허리 = 몸통 각도, 머리 · 팔 = 부모(허리 · 가슴 · 어깨) 기준으로 바꿈.
         */
        public static Skeleton fromModel(ModelPart head, ModelPart body, ModelPart rArm, ModelPart lArm, ModelPart rLeg, ModelPart lLeg, boolean slim) {
            Skeleton s = new Skeleton(slim);
            s.root[0] = (rLeg.x + lLeg.x) * 0.5F + REST[ROOT][0] - (V_LEG_R[0] + V_LEG_L[0]) * 0.5F;
            s.root[1] = (rLeg.y + lLeg.y) * 0.5F + REST[ROOT][1] - V_LEG_R[1];
            s.root[2] = (rLeg.z + lLeg.z) * 0.5F + REST[ROOT][2] - V_LEG_R[2];
            s.local[THIGH_R] = rot(rLeg.xRot, rLeg.yRot, rLeg.zRot); s.local[THIGH_L] = rot(lLeg.xRot, lLeg.yRot, lLeg.zRot);
            s.local[LEG_R] = lowerRot(rLeg); s.local[LEG_L] = lowerRot(lLeg);
            s.local[TORSO] = rot(body.xRot, body.yRot, body.zRot);
            float[] up = s.local[TORSO];                                     // 가슴 · 어깨 = 곧게
            s.local[HEAD] = mm(tr(up), rot(head.xRot, head.yRot, head.zRot));
            s.local[ARM_R] = mm(tr(up), rot(rArm.xRot, rArm.yRot, rArm.zRot));
            s.local[ARM_L] = mm(tr(up), rot(lArm.xRot, lArm.yRot, lArm.zRot));
            s.local[HAND_R] = lowerRot(rArm); s.local[HAND_L] = lowerRot(lArm);
            return s;
        }
        private static float[] lowerRot(ModelPart p) { ModelPart lo = lower(p); return lo == null ? I() : rot(lo.xRot, lo.yRot, lo.zRot); }
    }

    // ---------------------------------------------------------------- 모델: 몸통을 위 · 아래 두 덩어리로
    private static final float FILL = 0.05F, FILL_UP = 0.08F, INSET = 0.02F;
    /** 몸통(또는 겉옷 층)을 스킨 6px 경계에서 나눔: 윗덩어리(Chest 관절) + 자식 "lower"(Torso 관절). 2px 채움 상자로 굽힐 때 틈을 메움 */
    public static void splitBody(PartDefinition root, String name, int u, int v, CubeDeformation g) {
        PartDefinition up = root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-4, 0, -2, 8, 6, 4, g)
                .texOffs(u, v + 6).addBox(-4, 6, -2, 8, 2, 4, g.extend(-FILL_UP, -FILL, -FILL)), PartPose.ZERO);
        up.addOrReplaceChild(LOWER, CubeListBuilder.create().texOffs(u, v + 6).addBox(-4, 0, -2, 8, 6, 4, g.extend(-INSET, 0, 0))
                .texOffs(u, v + 4).addBox(-4, -2, -2, 8, 2, 4, g.extend(-FILL)), PartPose.offset(0, 6, 0));
    }
    public static ModelPart lower(ModelPart p) { return p != null && p.hasChild(LOWER) ? p.getChild(LOWER) : null; }

    /** 아래팔 관절(Hand_*) → 그 손목 관절(Wrist_*) */
    public static int wristOf(int hand) { return hand == HAND_L ? WRIST_L : WRIST_R; }
    /** 쉼 자세에서 관절 a → b 거리(모델 px, 쉼 축) — 붙는 기준을 Hand 에서 Wrist 로 옮길 때 값 보정용 */
    public static float[] restDelta(int a, int b, boolean slim) {
        float[] p = rest(a, slim), q = rest(b, slim);
        return new float[]{q[0] - p[0], q[1] - p[1], q[2] - p[2]};
    }

    /** 손잡이(Tool) — 아래팔 부위 틀(바닐라 팔꿈치 원점) 기준 px. 총 · 아이템 붙는 점 */
    public static float[] grip(boolean right, boolean slim) {
        int t = right ? TOOL_R : TOOL_L;
        float[] a = rest(t, slim), v = right ? V_ARM_LO_R : V_ARM_LO_L;
        return new float[]{a[0] - v[0], a[1] - v[1], a[2] - v[2]};
    }

    // ---------------------------------------------------------------- 사원수 ↔ 행렬
    public static float[] fromQuat(float[] q) {
        float x = q[0], y = q[1], z = q[2], w = q[3];
        return new float[]{1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w),
                2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w),
                2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)};
    }
    public static float[] toQuat(float[] m) {
        float tr = m[0] + m[4] + m[8], x, y, z, w;
        if (tr > 0) { float s = (float) Math.sqrt(tr + 1) * 2; w = 0.25F * s; x = (m[7] - m[5]) / s; y = (m[2] - m[6]) / s; z = (m[3] - m[1]) / s; }
        else if (m[0] > m[4] && m[0] > m[8]) { float s = (float) Math.sqrt(1 + m[0] - m[4] - m[8]) * 2; w = (m[7] - m[5]) / s; x = 0.25F * s; y = (m[1] + m[3]) / s; z = (m[2] + m[6]) / s; }
        else if (m[4] > m[8]) { float s = (float) Math.sqrt(1 + m[4] - m[0] - m[8]) * 2; w = (m[2] - m[6]) / s; x = (m[1] + m[3]) / s; y = 0.25F * s; z = (m[5] + m[7]) / s; }
        else { float s = (float) Math.sqrt(1 + m[8] - m[0] - m[4]) * 2; w = (m[3] - m[1]) / s; x = (m[2] + m[6]) / s; y = (m[5] + m[7]) / s; z = 0.25F * s; }
        return new float[]{x, y, z, w};
    }
    /** 사원수 섞기 (짧은 쪽으로, 정규화 선형 보간) */
    public static float[] nlerp(float[] a, float[] b, float t) {
        float d = a[0] * b[0] + a[1] * b[1] + a[2] * b[2] + a[3] * b[3], s = d < 0 ? -1 : 1;
        float[] r = new float[4];
        for (int i = 0; i < 4; i++) r[i] = a[i] + (b[i] * s - a[i]) * t;
        float n = (float) Math.sqrt(r[0] * r[0] + r[1] * r[1] + r[2] * r[2] + r[3] * r[3]);
        for (int i = 0; i < 4; i++) r[i] /= n;
        return r;
    }

    // ---------------------------------------------------------------- 3x3 회전 (ModelPart 와 같은 Z·Y·X 순서)
    static float[] I() { return new float[]{1, 0, 0, 0, 1, 0, 0, 0, 1}; }
    static float[] rot(float x, float y, float z) {
        float cx = Mth.cos(x), sx = Mth.sin(x), cy = Mth.cos(y), sy = Mth.sin(y), cz = Mth.cos(z), sz = Mth.sin(z);
        return new float[]{
                cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx,
                sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx,
                -sy, cy * sx, cy * cx};
    }
    static float[] mm(float[] a, float[] b) {
        float[] r = new float[9];
        for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++)
            r[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j];
        return r;
    }
    static float[] tr(float[] a) { return new float[]{a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]}; }
    static float[] mul(float[] m, float x, float y, float z) {
        return new float[]{m[0] * x + m[1] * y + m[2] * z, m[3] * x + m[4] * y + m[5] * z, m[6] * x + m[7] * y + m[8] * z};
    }
    static float[] add3(float[] a, float[] b) { return new float[]{a[0] + b[0], a[1] + b[1], a[2] + b[2]}; }
    /** 회전 행렬 → ModelPart 각도 (R = Rz·Ry·Rx) */
    static void set(ModelPart p, float[] R) {
        float sy = Mth.clamp(-R[6], -1, 1);
        p.yRot = (float) Math.asin(sy);
        if (Math.abs(sy) < 0.9999F) { p.xRot = (float) Mth.atan2(R[7], R[8]); p.zRot = (float) Mth.atan2(R[3], R[0]); }
        else { p.xRot = (float) Mth.atan2(-R[5], R[4]); p.zRot = 0; }
    }
}
