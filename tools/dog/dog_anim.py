"""반려견 절차 애니메이션 (Java CompanionDogModel.setupAnim 과 같은 계산 — 바꿀 때 둘 다 고칠 것)
입력 W: 자세 가중치 0~1 (sit lie belly bark growl eat drink whine sniff wary pet pant run) + 걸음(limb, amt) + 시간 age + 짖기 맥박(pulse 0~1) + 세기(lvl 0~3)
출력: 뼈마다 (rx, ry, rz, dx, dy, dz) 더하기 (라디안 · 픽셀)"""
import math
D = math.radians
S = math.sin; Cc = math.cos
TAU = math.pi * 2

LEGS = {"fl": ("front_l", 0.0), "fr": ("front_r", 0.5), "hl": ("hind_l", 0.0), "hr": ("hind_r", 0.5)}

def pose(W, limb, amt, age, look=(0.0, 0.0), breed_up=True):
    o = {}
    def add(b, rx=0.0, ry=0.0, rz=0.0, dx=0.0, dy=0.0, dz=0.0):
        a = o.setdefault(b, [0.0] * 6)
        a[0] += rx; a[1] += ry; a[2] += rz; a[3] += dx; a[4] += dy; a[5] += dz
    g = lambda k: W.get(k, 0.0)
    sit, lie, belly, bark, growl = g("sit"), g("lie"), g("belly"), g("bark"), g("growl")
    eat, drink, whine, sniff, wary, pet, pant, run = g("eat"), g("drink"), g("whine"), g("sniff"), g("wary"), g("pet"), g("pant"), g("run")
    pulse, lvl, bite = g("pulse"), g("lvl"), g("bite")
    down = max(sit, lie, belly)
    still = 1 - down
    amt = min(1.0, amt) * still

    # ───────── 걸음: 걷기(측대보 4박) → 속보(대각) → 질주(회전 갤럽)
    gal = run * min(1.0, amt * 1.5)
    walk = (1 - gal)
    trot = walk * max(0.0, min(1.0, (amt - 0.35) / 0.35))
    ph = limb * 0.105 * (1 + 0.45 * gal)                       # 주기 (limbSwing 단위)
    off_walk = {"hl": 0.0, "fl": 0.25, "hr": 0.5, "fr": 0.75}
    off_trot = {"hl": 0.0, "fr": 0.0, "hr": 0.5, "fl": 0.5}
    off_gal = {"hl": 0.0, "hr": 0.08, "fl": 0.5, "fr": 0.58}
    for k, (bone, _) in LEGS.items():
        ow = off_walk[k] * (1 - trot) + off_trot[k] * trot
        off = ow * (1 - gal) + off_gal[k] * gal
        a = TAU * (ph + off)
        front = k[0] == "f"
        amp = (D(26) if front else D(24)) * (1 + 0.5 * gal) * amt
        swing = S(a) * amp
        lift = max(0.0, Cc(a)) * amt * (1 + 0.6 * gal)          # 다리를 앞으로 내밀 때 굽힘
        if front:
            add(bone + "_upper", rx=-swing)
            add(bone + "_fore", rx=lift * D(55))
            add(bone + "_paw", rx=lift * D(35))
        else:
            add(bone + "_thigh", rx=-swing)
            add(bone + "_gaskin", rx=lift * D(30))
            add(bone + "_meta", rx=-lift * D(38))
            add(bone + "_paw", rx=lift * D(25))
    bob = abs(S(TAU * ph * 2)) * amt
    add("body", dy=-bob * (0.35 + 0.9 * gal), rz=S(TAU * ph) * D(2.5) * walk * amt)
    flex = S(TAU * ph) * gal                                     # 질주: 등이 접혔다 펴짐
    add("body", rx=flex * D(5)); add("loin", rx=-flex * D(9)); add("hips", rx=-flex * D(8))
    add("neck", rx=-flex * D(8) + bob * D(4)); add("head", rx=flex * D(6))
    add("tail1", ry=S(TAU * ph) * D(8) * amt, rx=gal * D(-10))

    # ───────── 숨 · 헥헥 · 귀 씰룩 · 꼬리
    br = S(age * 0.11)
    add("body", dy=br * 0.12)
    add("neck", rx=br * D(1.2))
    pant_open = pant * (0.6 + 0.4 * S(age * 0.9))
    add("jaw", rx=D(22) * pant_open)
    o.setdefault("tongue", [0.0] * 6)
    add("tongue", dz=-1.6 * pant, dy=0.7 * pant, rx=D(25) * pant + S(age * 0.9) * D(6) * pant)
    tw = 1.0 if (int(age) % 97) < 4 else 0.0                    # 가끔 귀 씰룩
    for s_, sg in (("r", -1), ("l", 1)):
        tw2 = tw if s_ == "r" else (1.0 if (int(age + 41) % 113) < 4 else 0.0)
        flat = max(wary, whine * 0.8, growl * 0.7, pet * 0.5)
        alert = max(bark, sniff * 0.3)
        add(f"ear_{s_}_up", rx=D(-35) * flat + D(8) * alert + D(10) * tw2 * S(age * 2), rz=sg * D(18) * flat)
        add(f"ear_{s_}_up_tip", rx=D(-10) * flat)
        add(f"ear_{s_}_flop", rz=sg * D(-12) * alert + sg * D(10) * flat, rx=D(10) * tw2 * S(age * 2) + D(-6) * amt * S(TAU * ph * 2))
        add(f"ear_{s_}_flop_tip", rx=D(-8) * amt * S(TAU * ph * 2 + 1))
    happy = max(pet, pant * 0.4)
    wag_amp = D(10) + D(30) * happy + D(6) * whine - D(14) * wary - D(8) * bark
    wag_spd = 0.25 + 0.75 * happy + 0.2 * whine
    wag = S(age * wag_spd * 2.2) * max(0.0, wag_amp)
    add("tail1", ry=wag, rx=D(-100) * wary + D(-25) * whine + D(-20) * growl + D(15) * bark)
    add("tail2", ry=wag * 0.6, rx=D(-45) * wary)
    add("tail3", ry=wag * 0.4, rx=D(-35) * wary)

    # ───────── 앉기: 엉덩이 내림 · 몸 세움 · 뒷다리 접음 · 앞다리 곧게
    add("body", rx=D(-32) * sit, dy=1.1 * sit, dz=1.0 * sit)
    add("hips", rx=D(-10) * sit)
    for s_ in "rl":
        add(f"hind_{s_}_thigh", rx=D(-38) * sit)
        add(f"hind_{s_}_gaskin", rx=D(78) * sit)
        add(f"hind_{s_}_meta", rx=D(-38) * sit)
        add(f"hind_{s_}_paw", rx=D(42) * sit)
        add(f"front_{s_}_upper", rx=D(34) * sit)
        add(f"front_{s_}_fore", rx=D(-2) * sit)
    add("neck", rx=D(-6) * sit); add("head", rx=D(32) * sit)
    add("tail1", rx=D(-40) * sit)

    # ───────── 엎드리기 (스핑크스): 몸이 땅에, 앞다리 앞으로 · 뒷다리 접음
    add("body", dy=4.9 * lie)
    for s_ in "rl":
        add(f"front_{s_}_upper", rx=D(-78) * lie)
        add(f"front_{s_}_fore", rx=D(-10) * lie)
        add(f"front_{s_}_paw", rx=D(88) * lie)
        add(f"hind_{s_}_thigh", rx=D(-62) * lie)
        add(f"hind_{s_}_gaskin", rx=D(100) * lie)
        add(f"hind_{s_}_meta", rx=D(-60) * lie)
        add(f"hind_{s_}_paw", rx=D(22) * lie)
    add("neck", rx=D(-8) * lie); add("head", rx=D(10) * lie)
    add("tail1", rx=D(-34) * lie)

    # ───────── 배 보이기: 옆으로 굴러 누움 · 다리 버둥
    add("body", rz=D(-150) * belly, dy=1.0 * belly)
    pad = S(age * 0.8)
    for s_, sg in (("r", 1), ("l", -1)):
        add(f"front_{s_}_upper", rx=D(-50) * belly + pad * D(12) * belly * sg)
        add(f"front_{s_}_fore", rx=D(70) * belly)
        add(f"hind_{s_}_thigh", rx=D(-40) * belly - pad * D(18) * belly * sg)
        add(f"hind_{s_}_gaskin", rx=D(40) * belly)
    add("neck", rx=D(-30) * belly, rz=D(30) * belly); add("head", rx=D(-10) * belly)
    add("jaw", rx=D(18) * belly); add("tongue", dz=-1.8 * belly, dy=0.6 * belly, rz=D(20) * belly)

    # ───────── 짖기: 앞다리 버팀 · 머리 앞으로 · 짖을 때마다 턱 열고 몸 반동 (세기 lvl 0~3)
    k = bark * (0.7 + 0.1 * lvl)
    p_ = pulse * bark
    add("body", rx=D(4) * k - D(5) * p_, dz=0.6 * k + 0.8 * p_, dy=0.4 * k)
    for s_, sg in (("r", -1), ("l", 1)):
        add(f"front_{s_}_upper", rx=D(-14) * k + D(6) * p_, rz=sg * D(7) * k)
        add(f"front_{s_}_fore", rx=D(10) * k)
        add(f"hind_{s_}_thigh", rx=D(-8) * k)
        add(f"hind_{s_}_gaskin", rx=D(14) * k)
        add(f"hind_{s_}_meta", rx=D(-6) * k)
    add("neck", rx=D(8) * k - D(10) * p_)
    add("head", rx=D(-10) * k + D(8) * p_)
    add("jaw", rx=D(10) * k + D(38) * p_)
    add("tongue", dy=0.3 * p_)

    # ───────── 으르렁: 자세 낮춤 · 머리 낮게 앞으로 · 턱 살짝 · 떨림
    trem = S(age * 3.1) * D(1.2) * growl
    add("body", dy=0.6 * growl, rx=D(6) * growl)
    for s_ in "rl":
        add(f"front_{s_}_upper", rx=D(-18) * growl); add(f"front_{s_}_fore", rx=D(28) * growl)
        add(f"hind_{s_}_thigh", rx=D(-18) * growl); add(f"hind_{s_}_gaskin", rx=D(34) * growl); add(f"hind_{s_}_meta", rx=D(-18) * growl)
    add("neck", rx=D(20) * growl + trem); add("head", rx=D(-14) * growl)
    add("jaw", rx=D(9) * growl + abs(trem))

    # ───────── 먹기 · 마시기: 머리를 그릇으로, 씹기 / 핥기
    dn = max(eat, drink)
    add("neck", rx=D(62) * dn); add("head", rx=D(28) * dn)
    for s_ in "rl": add(f"front_{s_}_upper", rx=D(-6) * dn)
    chew = max(0.0, S(age * 1.3)) * eat
    lap = max(0.0, S(age * 1.9)) * drink
    add("jaw", rx=D(16) * chew + D(10) * lap)
    add("tongue", dz=-1.2 * lap, dy=0.5 * lap)
    add("head", rx=D(5) * chew)

    # ───────── 낑낑: 머리 낮게, 무게 옮기기
    add("neck", rx=D(18) * whine, ry=S(age * 0.15) * D(8) * whine); add("head", rx=D(10) * whine, rz=S(age * 0.12) * D(10) * whine)
    for s_, sg in (("r", 1), ("l", -1)): add(f"front_{s_}_upper", rx=D(-6) * whine * max(0, sg * S(age * 0.3)))

    # ───────── 냄새: 코를 땅에 대고 좌우로
    add("neck", rx=D(55) * sniff, ry=S(age * 0.35) * D(16) * sniff); add("head", rx=D(30) * sniff, ry=S(age * 0.35 + 0.6) * D(10) * sniff)
    add("jaw", rx=max(0.0, S(age * 3.2)) * D(3) * sniff)

    # ───────── 경계(떠돌이): 웅크림 · 꼬리 말아 넣음 · 머리 낮게
    add("body", dy=0.8 * wary, rx=D(-4) * wary)
    for s_ in "rl":
        add(f"hind_{s_}_thigh", rx=D(-22) * wary); add(f"hind_{s_}_gaskin", rx=D(36) * wary); add(f"hind_{s_}_meta", rx=D(-14) * wary)
        add(f"front_{s_}_fore", rx=D(10) * wary)
    add("neck", rx=D(12) * wary); add("head", rx=D(4) * wary)

    # ───────── 쓰다듬기: 머리를 손 쪽으로 기울여 비빔 · 입 벌리고 혀 · 엉덩이 실룩
    rub = S(age * 0.45)
    add("neck", rx=D(-14) * pet, rz=D(12) * pet * rub)
    add("head", rz=D(22) * pet * rub, rx=D(-12) * pet)
    add("jaw", rx=D(20) * pet); add("tongue", dz=-1.4 * pet, dy=0.6 * pet)
    add("hips", ry=S(age * 0.9) * D(7) * pet); add("loin", ry=S(age * 0.9) * D(4) * pet)

    # ───────── 물기(달려들기)
    add("body", rx=D(-14) * bite, dz=-1.5 * bite, dy=-1.5 * bite)
    for s_ in "rl": add(f"front_{s_}_upper", rx=D(-40) * bite); add(f"front_{s_}_fore", rx=D(50) * bite)
    add("neck", rx=D(-10) * bite); add("head", rx=D(10) * bite); add("jaw", rx=D(42) * bite)

    # ───────── 머리 돌려 보기 (앉음 · 엎드림 · 서 있을 때)
    yaw, pit = look
    focus = 1 - max(eat, drink, sniff, belly)
    add("neck", ry=D(yaw) * 0.45 * focus)
    add("head", ry=D(yaw) * 0.55 * focus, rx=D(pit) * 0.8 * focus)
    return o
