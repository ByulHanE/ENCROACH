"""갱단 애니메이션 (12/11, 잿빛 이빨부터 갱단 공통) — 키프레임 · 자세 정의, 미리보기(갱단 스킨 · 장비 · 대충 그린 손 무기), Java 표 덧붙이기.
채널은 PmcPose 와 같음 (34개: 머리 0-2, 허리 3-5, 오른팔 6-8, 왼팔 9-11, 오른다리 12-14, 왼다리 15-17, 루트 18-22, 팔꿈치 23-24, 무릎 25-26, 가슴 27-29, 어깨 30-33).
 - 동작(PmcAction, 한 번 · 반복): GANG_THREATEN 위협 · GANG_SKYSHOT 공중 사격 · GANG_LOOT 뒤지기 · GANG_POINT 지목 ·
   GANG_CHOP 내려치기 · GANG_SWING 가로 휘두르기 · GANG_STAB 찌르기 · GANG_HEAVY 두 손 내려치기(오함마)
 - 자세(PmcPose.base 의 stance, 걸음과 같이): spray 난사(허리 높이, 반동 흔들림) · melee 근접 대기 · charge 달려들기 · flee 흩어짐(뒤돌아 전력 질주)
쓰기: python3 gang_anim.py preview <출력폴더>   /   python3 gang_anim.py java"""
import math, os, sys, re
import numpy as np
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
ROOT = os.path.abspath(os.path.join(HERE, "../../.."))
import ash_teeth_design as D

CH = 34
NAMES = ["head_x", "head_y", "head_z", "body_x", "body_y", "body_z", "rarm_x", "rarm_y", "rarm_z", "larm_x", "larm_y", "larm_z",
         "rleg_x", "rleg_y", "rleg_z", "lleg_x", "lleg_y", "lleg_z", "root_pitch", "root_roll", "root_up", "root_fwd", "root_yaw",
         "relbow", "lelbow", "rknee", "lknee", "chest_x", "chest_y", "chest_z", "rsh_up", "rsh_fwd", "lsh_up", "lsh_fwd"]
IDX = {n: i for i, n in enumerate(NAMES)}
CROUCH = dict(root_up=-5.1, rleg_x=-72, lleg_x=-72, rknee=108, lknee=108, rleg_z=7, lleg_z=-7, body_x=14)
ARMS_OFF = dict(rarm_x=None, rarm_y=None, rarm_z=None, relbow=None, larm_x=None, larm_y=None, larm_z=None, lelbow=None)

# 동작: 이름 → (길이, 반복, mark(쏘는 · 맞히는 틱), [(틱, {채널: 값})])
ACTIONS = {
    # 위협: 총을 한 손으로 상대에게 겨누고 흔들며 턱을 치켜듦, 왼손은 '거기 서' 손바닥
    "GANG_THREATEN": (44, False, -1, [
        (0, {}),
        (6, dict(rarm_x=-84, rarm_y=-6, relbow=6, larm_x=-58, larm_y=24, larm_z=-10, lelbow=20, head_x=-8, chest_x=-4)),
        (12, dict(rarm_y=8, rarm_z=-6)), (17, dict(rarm_y=-10, rarm_z=4)), (22, dict(rarm_y=6, rarm_z=-4)),
        (28, dict(rarm_x=-76, rarm_y=-2, larm_x=-64, lelbow=14, chest_x=4, head_x=-4)),          # 한 걸음 숙이며 다그침
        (34, dict(rarm_x=-86, chest_x=-2)),
        (44, dict(ARMS_OFF, head_x=None, chest_x=None))]),
    # 공중 사격: 총구를 하늘로 들어 두 발 (mark 14 첫 발 · 22 둘째 발은 서버가 같이 쏨)
    "GANG_SKYSHOT": (38, False, 14, [
        (0, {}),
        (8, dict(rarm_x=-168, rarm_y=-8, rarm_z=6, relbow=8, larm_x=-20, lelbow=10, head_x=-14, chest_x=-6)),
        (14, dict(rarm_x=-160, relbow=16)), (16, dict(rarm_x=-168, relbow=8)),                    # 반동
        (22, dict(rarm_x=-158, relbow=18)), (24, dict(rarm_x=-168, relbow=8)),
        (30, dict(rarm_x=-120, relbow=20, head_x=-4)),
        (38, dict(ARMS_OFF, head_x=None, chest_x=None))]),
    # 뒤지기 (반복): 쪼그려 앉아 두 손으로 번갈아 헤집고, 가끔 고개를 들어 주위를 봄
    "GANG_LOOT": (60, True, -1, [
        (0, dict(CROUCH, chest_x=20, head_x=24, rarm_x=-36, rarm_y=-10, relbow=46, larm_x=-30, larm_y=12, lelbow=40)),
        (8, dict(rarm_x=-24, relbow=30, larm_x=-40, lelbow=56)), (16, dict(rarm_x=-40, relbow=56, larm_x=-24, lelbow=30)),
        (24, dict(rarm_x=-26, rarm_y=-24, relbow=34, larm_x=-38, lelbow=50)), (32, dict(rarm_x=-38, rarm_y=-6, relbow=52, larm_x=-26, lelbow=34)),
        (38, dict(head_x=-2, head_y=-34, chest_x=10)), (44, dict(head_y=30)), (50, dict(head_x=24, head_y=0, chest_x=20)),   # 두리번
        (60, dict(rarm_x=-36, rarm_y=-10, relbow=46, larm_x=-30, lelbow=40))]),
    # 지목: 왼손 검지로 상대(가방)를 콕 찍어 가리킴, 고개를 비스듬히
    "GANG_POINT": (32, False, 12, [
        (0, {}),
        (8, dict(larm_x=-82, larm_y=8, larm_z=-4, lelbow=4, head_z=-8, head_x=-4, chest_x=4)),
        (12, dict(larm_x=-74, lelbow=10, chest_x=8)), (15, dict(larm_x=-84, lelbow=2, chest_x=4)),   # 콕 · 콕
        (18, dict(larm_x=-74, lelbow=10, chest_x=8)), (22, dict(larm_x=-82, lelbow=4)),
        (32, dict(larm_x=None, larm_y=None, larm_z=None, lelbow=None, head_z=None, head_x=None, chest_x=None))]),
    # 근접무기는 바닐라 칼처럼 손에서 앞(-z)으로 — 팔을 내리면 앞, 팔을 들면 위를 향함
    # 내려치기 (각목 · 장도리 · 파이프렌치 · 중식도 · 마체테): 머리 뒤로 들었다 앞으로 (mark 8 맞음)
    "GANG_CHOP": (18, False, 8, [
        (0, {}),
        (5, dict(rarm_x=-170, rarm_z=8, relbow=80, chest_x=-10, body_x=-4, larm_x=-30, lelbow=30)),
        (8, dict(rarm_x=-24, rarm_z=0, relbow=22, chest_x=16, body_x=10, larm_x=-14)),
        (11, dict(rarm_x=-14, relbow=26, chest_x=12)),
        (18, dict(ARMS_OFF, chest_x=None, body_x=None))]),
    # 가로 휘두르기 (마체테 · 파이프렌치): 오른쪽 뒤로 감았다 왼쪽으로 (mark 8)
    "GANG_SWING": (18, False, 8, [
        (0, {}),
        (5, dict(rarm_x=-86, rarm_y=-70, relbow=40, body_y=-30, chest_y=-14, larm_x=-24, larm_y=20, lelbow=30, head_y=10)),
        (8, dict(rarm_x=-80, rarm_y=46, relbow=10, body_y=24, chest_y=14, head_y=-6)),
        (11, dict(rarm_y=60, relbow=20, body_y=30)),
        (18, dict(ARMS_OFF, body_y=None, chest_y=None, head_y=None))]),
    # 찌르기 (커터칼 · 사시미): 옆구리로 당겼다 앞으로 (mark 6)
    "GANG_STAB": (14, False, 6, [
        (0, {}),
        (3, dict(rarm_x=14, rarm_y=-6, relbow=70, chest_x=-4, body_y=-14, larm_x=-50, lelbow=40)),      # 옆구리로 당김
        (6, dict(rarm_x=-30, rarm_y=4, relbow=0, chest_x=14, body_y=10, root_fwd=1.5)),                  # 아래에서 앞으로 쑤심 (칼끝 앞 · 살짝 위)
        (9, dict(rarm_x=-22, relbow=20, chest_x=8, root_fwd=0.5)),
        (14, dict(ARMS_OFF, chest_x=None, body_y=None, root_fwd=None))]),
    # 두 손 내려치기 (오함마): 두 손으로 높이 들었다가 온몸으로 (mark 14)
    "GANG_HEAVY": (28, False, 14, [
        (0, {}),
        (9, dict(rarm_x=-172, rarm_y=14, relbow=50, larm_x=-172, larm_y=-14, lelbow=50, chest_x=-14, body_x=-6, head_x=-10)),
        (14, dict(rarm_x=-26, rarm_y=6, relbow=10, larm_x=-30, larm_y=-6, lelbow=14, chest_x=14, body_x=12, head_x=8, root_up=-1.0, rknee=20, lknee=20)),
        (20, dict(rarm_x=-22, larm_x=-26, chest_x=10, body_x=8)),
        (28, dict(ARMS_OFF, chest_x=None, body_x=None, head_x=None, root_up=None, rknee=None, lknee=None))]),
    # ---- 까마귀 우편 (정보상, 싸우지 않음) — 단말기를 드는 구간은 CROW_HELD 표 ----
    # 걸어 나옴: 그늘에서 나와 멈추고, 왼손으로 가방끈을 고쳐 쥐고, 고개를 갸웃하며 상대를 봄
    "GANG_CROW_ARRIVE": (40, False, -1, [
        (0, {}),
        (8, dict(larm_x=-18, larm_y=34, larm_z=6, lelbow=82, head_x=8)),           # 왼팔 y+ = 몸 안쪽
        (14, dict(larm_x=-22, lelbow=90, chest_x=3)), (18, dict(larm_x=-18, lelbow=82, chest_x=0)),     # 끈을 툭 당김
        (26, dict(head_x=-6, head_z=9, chest_x=-3)), (34, dict(head_z=6)),
        (40, dict(larm_x=None, larm_y=None, larm_z=None, lelbow=None, head_x=None, head_z=None, chest_x=None))]),
    # 단말기 확인 → 쪽지 건넴: 오른손으로 단말기를 들어 내려다보며 왼손으로 톡톡 → 힐끗 → 단말기 내리고
    #   왼손으로 허리 가방에서 쪽지를 꺼내 앞으로 내밈 (mark 48 = 건넴)
    "GANG_CROW_CHECK": (64, False, 48, [
        (0, {}),
        (6, dict(rarm_x=-22, rarm_y=-20, relbow=72, larm_x=-26, larm_y=34, lelbow=64, head_x=26, chest_x=8)),   # 단말기를 가슴 앞에 눕혀 들고 내려다봄   # 오른팔 y− = 몸 안쪽
        (12, dict(larm_x=-30, lelbow=72)), (15, dict(larm_x=-26, lelbow=64)), (18, dict(larm_x=-30, lelbow=72)), (21, dict(larm_x=-26, lelbow=64)),
        (28, dict(head_x=12, head_y=-12, chest_x=2)),                                                      # 힐끗 상대를 봄
        (34, dict(rarm_x=-18, rarm_y=-4, relbow=28, larm_x=12, larm_y=-6, larm_z=-4, lelbow=34, head_x=18, head_y=0)),   # 단말기 내림 · 가방으로
        (40, dict(larm_x=-30, larm_y=8, lelbow=56, head_x=6)),                                            # 쪽지를 꺼냄
        (48, dict(larm_x=-80, larm_y=10, larm_z=0, lelbow=6, chest_x=6, head_x=2)),                        # 내밈
        (56, dict(larm_x=-78, chest_x=4)),
        (64, dict(ARMS_OFF, head_x=None, head_y=None, chest_x=None))]),
    # 값 받기: 왼손을 내밀어 받고 (mark 14), 가방에 넣고, 고개를 한 번 끄덕
    "GANG_CROW_TAKE": (36, False, 14, [
        (0, {}),
        (8, dict(larm_x=-70, larm_y=10, larm_z=-4, lelbow=14, chest_x=6, head_x=10)),
        (14, dict(larm_x=-64, lelbow=24)),
        (22, dict(larm_x=8, larm_y=-8, lelbow=34, chest_x=2, head_x=14)),
        (28, dict(head_x=20)), (31, dict(head_x=4)),
        (36, dict(larm_x=None, larm_y=None, larm_z=None, lelbow=None, chest_x=None, head_x=None))]),
    # 연막 · 사라짐: 오른손으로 발밑에 연막을 던지고 (mark 10) 한 발 물러나며 몸을 돌림 — 연기 속에서 사라짐(서버)
    "GANG_CROW_VANISH": (30, False, 10, [
        (0, {}),
        (5, dict(rarm_x=-104, rarm_y=-6, relbow=62, chest_x=-6, head_x=-2)),
        (10, dict(rarm_x=-28, rarm_y=0, relbow=10, chest_x=18, body_x=8, head_x=16)),
        (16, dict(rarm_x=-8, relbow=20, chest_x=8, body_x=4, larm_x=18, root_fwd=-1.6, head_x=6)),
        (22, dict(root_fwd=-3.2, root_yaw=70, head_y=-34, rarm_x=14, larm_x=-14, chest_x=10)),
        (30, dict(root_fwd=-4.0, root_yaw=110, head_y=-20))]),
    # 기다림 (반복): 고개를 갸웃, 왼손가락으로 가방을 톡톡, 가끔 단말기를 힐끗 (40~60틱 손에 듦)
    "GANG_CROW_WAIT": (80, True, -1, [
        (0, dict(larm_x=-14, larm_y=10, larm_z=4, lelbow=34, head_z=6)),
        (6, dict(lelbow=44)), (10, dict(lelbow=34)), (14, dict(lelbow=44)), (18, dict(lelbow=34)),
        (30, dict(head_z=-4, head_y=12)),
        (40, dict(rarm_x=-20, rarm_y=-18, relbow=70, head_x=24, head_y=0, head_z=0)),
        (54, dict(rarm_x=-18, head_x=22)),
        (62, dict(rarm_x=None, rarm_y=None, relbow=None, head_x=None, head_z=6)),
        (80, dict(larm_x=-14, larm_y=10, larm_z=4, lelbow=34, head_z=6))]),
    # ---- 녹슨 바퀴 (도로 갈취단, 12/12) — 오른손엔 늘 무기(총 · 공구), 신호 · 손짓은 왼손 ----
    # 막아서기 · 통행료 요구: 왼손바닥을 앞으로 '거기 서' → 고개 까딱 → 왼팔을 옆으로 뻗어 바리케이드(통로)를 가리킴 → 다시 손바닥
    "GANG_WHEEL_BLOCK": (56, False, -1, [
        (0, {}),
        (7, dict(larm_x=-92, larm_y=6, larm_z=-6, lelbow=4, chest_x=-3, head_x=-6, rarm_x=-24, relbow=18)),          # 손바닥 앞으로
        (12, dict(larm_x=-88, head_x=2)), (16, dict(larm_x=-92, head_x=-6)),                                          # 까딱
        (26, dict(larm_x=-84, larm_y=-58, larm_z=-8, lelbow=6, head_y=26, chest_y=10)),                             # 옆 바리케이드를 가리킴
        (30, dict(larm_y=-64)), (34, dict(larm_y=-56)),
        (42, dict(larm_x=-90, larm_y=6, larm_z=-6, lelbow=4, head_y=0, chest_y=0)),
        (56, dict(ARMS_OFF, head_x=None, head_y=None, chest_x=None, chest_y=None))]),
    # 흥정 (반복, 대화 중): 고개를 기울이고 왼손가락을 하나씩 접어 셈 → 턱을 문지름 → 다시 셈
    "GANG_WHEEL_HAGGLE": (72, True, -1, [
        (0, dict(larm_x=-58, larm_y=24, larm_z=-4, lelbow=64, head_z=8, head_x=4, rarm_x=-14, relbow=12)),
        (8, dict(lelbow=74, larm_x=-62)), (14, dict(lelbow=64, larm_x=-58)), (20, dict(lelbow=74, larm_x=-62)), (26, dict(lelbow=64, larm_x=-58)),
        (36, dict(larm_x=-112, larm_y=36, lelbow=118, head_z=-4, head_x=8)),                                       # 턱 문지름
        (40, dict(larm_y=28)), (44, dict(larm_y=38)), (48, dict(larm_y=30)),
        (58, dict(larm_x=-58, larm_y=24, lelbow=64, head_z=10, head_x=2)),
        (72, dict(larm_x=-58, larm_y=24, larm_z=-4, lelbow=64, head_z=8, head_x=4, rarm_x=-14, relbow=12))]),
    # 통과 손짓: 왼팔을 앞에서 옆으로 크게 두 번 휘저음 '지나가'
    "GANG_WHEEL_WAVE": (34, False, -1, [
        (0, {}),
        (5, dict(larm_x=-80, larm_y=34, lelbow=20, head_y=-8)),
        (11, dict(larm_x=-70, larm_y=-70, lelbow=10, head_y=16, chest_y=-6)),
        (16, dict(larm_x=-80, larm_y=30, lelbow=20, chest_y=0)),
        (22, dict(larm_x=-68, larm_y=-74, lelbow=10, head_y=18)),
        (34, dict(ARMS_OFF, head_y=None, chest_y=None))]),
    # 일제 사격 신호 (대장, 거부했을 때): 왼팔을 하늘로 쭉 → 멈춤 → 앞으로 내리꽂음 (mark 20 = 모두 쏘기 시작)
    "GANG_WHEEL_SIGNAL": (32, False, 20, [
        (0, {}),
        (7, dict(larm_x=-172, larm_y=6, larm_z=-4, lelbow=4, head_x=-10, chest_x=-6, rarm_x=-30, relbow=20)),
        (16, dict(larm_x=-176, head_x=-12)),
        (20, dict(larm_x=-62, larm_y=4, lelbow=6, chest_x=10, head_x=4)),                                          # 내리꽂음
        (24, dict(larm_x=-56, chest_x=8)),
        (32, dict(ARMS_OFF, head_x=None, chest_x=None))]),
    # 차 뒤 엄폐 사격: 쪼그려 숨음 → 일어나 두 손으로 겨눔(mark 32 부터 서버가 몇 발) → 다시 숨음
    "GANG_WHEEL_COVER": (72, False, 32, [
        (0, dict(CROUCH, chest_x=18, head_x=10, rarm_x=-36, relbow=40, larm_x=-34, larm_y=20, lelbow=50)),
        (16, dict(head_x=-4, head_y=-14)), (22, dict(head_y=10)),                                                  # 차 너머 힐끗
        (28, dict(root_up=0, rleg_x=0, lleg_x=0, rknee=0, lknee=0, rleg_z=0, lleg_z=0, body_x=4, chest_x=0, head_x=0, head_y=0,
                  rarm_x=-88, rarm_y=-8, relbow=4, larm_x=-86, larm_y=30, lelbow=24)),                              # 일어나 겨눔
        (34, dict(rarm_x=-96, larm_x=-94)), (36, dict(rarm_x=-88, larm_x=-86)), (40, dict(rarm_x=-96, larm_x=-94)), (42, dict(rarm_x=-88, larm_x=-86)),
        (48, dict(rarm_x=-96, larm_x=-94)), (50, dict(rarm_x=-88, larm_x=-86)),
        (58, dict(CROUCH, chest_x=18, head_x=10, rarm_x=-36, rarm_y=0, relbow=40, larm_x=-34, larm_y=20, lelbow=50)),
        (72, dict(CROUCH, chest_x=18, head_x=10, rarm_x=-36, relbow=40, larm_x=-34, larm_y=20, lelbow=50))]),
    # 저격 (무릎 쏴): 오른무릎을 꿇고 왼무릎 세움 → 두 손으로 겨눔 → 쏨(mark 22) → 오른손으로 노리쇠 들어 당기고 밀어 → 다시 겨눔
    "GANG_WHEEL_SNIPE": (84, False, 22, [
        (0, {}),
        (10, dict(root_up=-5.0, rleg_x=-8, rknee=96, lleg_x=-78, lknee=80, lleg_z=-4, body_x=6,
                  rarm_x=-88, rarm_y=-12, relbow=6, larm_x=-82, larm_y=34, lelbow=26, head_x=4, head_y=-4)),
        (20, dict(head_x=6)),
        (22, dict(rarm_x=-100, larm_x=-94, chest_x=-6, head_x=0)), (26, dict(rarm_x=-88, larm_x=-82, chest_x=0, head_x=6)),   # 반동
        (32, dict(rarm_x=-84, rarm_y=-20, relbow=26, head_x=8)),                                                      # 손이 노리쇠로 (총은 어깨에 둔 채)
        (36, dict(rarm_x=-80, rarm_y=-24, relbow=46, chest_y=-4)), (42, dict(rarm_x=-84, rarm_y=-20, relbow=24, chest_y=0)),   # 당김 · 밂
        (50, dict(rarm_x=-88, rarm_y=-12, relbow=6)),
        (70, dict(head_x=6)),
        (84, dict(ARMS_OFF, root_up=None, rleg_x=None, rknee=None, lleg_x=None, lknee=None, lleg_z=None, body_x=None, head_x=None, head_y=None, chest_x=None, chest_y=None))]),
    # 차 손보기 (반복, 버릇): 쪼그려 앉아 오른손 렌치를 돌리고 왼손은 차를 짚음, 가끔 이마를 훔침
    "GANG_WHEEL_FIX": (64, True, -1, [
        (0, dict(CROUCH, chest_x=24, head_x=26, rarm_x=-52, rarm_y=-6, relbow=40, larm_x=-64, larm_y=18, lelbow=24)),
        (6, dict(rarm_x=-44, rarm_y=-22)), (12, dict(rarm_x=-58, rarm_y=-6)), (18, dict(rarm_x=-44, rarm_y=-22)), (24, dict(rarm_x=-58, rarm_y=-6)),
        (30, dict(rarm_x=-44, rarm_y=-22)),
        (38, dict(larm_x=-150, larm_y=30, lelbow=110, head_x=6)),                                                   # 이마 훔침
        (44, dict(larm_y=12)), (48, dict(larm_x=-64, larm_y=18, lelbow=24, head_x=26)),
        (56, dict(rarm_x=-58, rarm_y=-6)),
        (64, dict(CROUCH, chest_x=24, head_x=26, rarm_x=-52, rarm_y=-6, relbow=40, larm_x=-64, larm_y=18, lelbow=24))]),
    # ---- 굶주린 송곳니 (교외 사냥꾼, 12/12) — 오른손엔 무기(창 · 쇠스랑 · 왜낫 · 샷건), 뿔나팔 · 깡통은 왼손 ----
    # 뿔나팔 (우두머리, 사냥 시작): 왼손으로 뿔을 입에 → 고개를 젖히며 길게 붊(mark 14 = 소리) → 내림. 6~50틱 동안 뿔은 왼손에 (FangGearLayer)
    "GANG_FANG_HORN": (60, False, 14, [
        (0, {}),
        (8, dict(larm_x=-80, larm_y=85, larm_z=0, lelbow=125, head_x=-4, rarm_x=-22, relbow=18)),       # 뿔 끝을 입에 (뿔은 옆 · 위로)
        (14, dict(larm_x=-94, lelbow=125, head_x=-22, chest_x=-10)),                                   # 고개를 젖히며 붊
        (28, dict(larm_x=-96, head_x=-24, chest_x=-12)), (40, dict(larm_x=-95, head_x=-23, chest_x=-11)),
        (48, dict(larm_x=-80, lelbow=125, head_x=-6, chest_x=0)),
        (60, dict(ARMS_OFF, head_x=None, chest_x=None))]),
    # 몰이 걸음 (반복, 몰이꾼): 왼손에 든 깡통 · 냄비를 오른손 무기 자루로 두 번 두드림 (4 · 16틱 = 땡 — 소리는 서버), 고개를 좌우로
    "GANG_FANG_DRIVE": (24, True, -1, [
        (0, dict(larm_x=-38, larm_y=26, lelbow=46, rarm_x=-62, rarm_y=8, relbow=62, head_y=-8)),         # 왼손 깡통은 배 앞 · 오른손 자루를 치켜듦
        (4, dict(rarm_x=-30, relbow=34)), (9, dict(rarm_x=-64, relbow=62)),                              # 땡
        (16, dict(rarm_x=-30, relbow=34, head_y=8)), (21, dict(rarm_x=-64, relbow=62)),
        (24, dict(larm_x=-38, larm_y=26, lelbow=46, rarm_x=-62, rarm_y=8, relbow=62, head_y=-8))]),
    # 창 겨누기 압박 (반복, 둘러쌀 때): 무릎을 굽히고 창 · 쇠스랑을 두 손으로 낮게 겨눔 → 찌를 듯 두 번 들썩
    "GANG_FANG_PRESS": (32, True, -1, [
        (0, dict(dict(root_up=-1.4, rleg_x=-26, lleg_x=-26, rknee=44, lknee=44), chest_x=10, head_x=-4, rarm_x=-8, rarm_y=-4, relbow=8, larm_x=-46, larm_y=26, lelbow=22)),      # 오른손은 허리 · 자루가 앞으로 눕게, 왼손이 자루 앞을 받침
        (8, dict(rarm_x=-26, relbow=2, larm_x=-60, lelbow=8, chest_x=16, root_fwd=1.0)),                                  # 찌를 듯
        (13, dict(rarm_x=-8, relbow=8, larm_x=-46, lelbow=22, chest_x=10, root_fwd=0)),
        (22, dict(rarm_x=-24, relbow=2, larm_x=-58, lelbow=8, chest_x=15, root_fwd=0.8)),
        (27, dict(rarm_x=-8, relbow=8, larm_x=-46, lelbow=22, chest_x=10, root_fwd=0)),
        (32, dict(dict(root_up=-1.4, rleg_x=-26, lleg_x=-26, rknee=44, lknee=44), chest_x=10, head_x=-4, rarm_x=-8, rarm_y=-4, relbow=8, larm_x=-46, larm_y=26, lelbow=22))]),
    # 창 던지기 (우두머리 · 몰이꾼): 오른팔을 뒤로 크게 젖히고 왼팔로 겨눔 → 몸을 틀며 던짐 (mark 16 = 창이 손을 떠남)
    "GANG_FANG_THROW": (30, False, 16, [
        (0, {}),
        (8, dict(rarm_x=-158, rarm_y=-10, relbow=40, larm_x=-72, larm_y=20, lelbow=10, chest_y=-20, body_y=-10, head_y=12, lleg_x=-20, rleg_x=14)),
        (14, dict(rarm_x=-172, relbow=62, chest_y=-26)),
        (16, dict(rarm_x=-72, relbow=4, chest_y=18, body_y=8, chest_x=10, larm_x=-24, lelbow=20, root_fwd=1.4)),
        (20, dict(rarm_x=-42, chest_x=14)),
        (30, dict(ARMS_OFF, chest_x=None, chest_y=None, body_y=None, head_y=None, lleg_x=None, rleg_x=None, root_fwd=None))]),
    # 덫 놓기 (덫꾼): 쪼그려 두 손으로 집게를 벌려 놓음 → 발판을 맞춤 → 오른손으로 풀을 쓸어 덮음 (mark 50 = 덫이 놓임)
    "GANG_FANG_SET_TRAP": (70, False, 50, [
        (0, {}),
        (10, dict(CROUCH, chest_x=26, head_x=30, rarm_x=-40, relbow=50, larm_x=-40, larm_y=10, lelbow=50)),
        (20, dict(rarm_x=-34, rarm_y=-20, larm_x=-34, larm_y=30)),
        (28, dict(rarm_y=-28, larm_y=38, relbow=40, lelbow=40)), (34, dict(rarm_y=-26, larm_y=36)),
        (40, dict(rarm_x=-30, rarm_y=-10, larm_x=-30, larm_y=10, relbow=46, lelbow=46)),
        (46, dict(rarm_y=-32, relbow=20)), (50, dict(rarm_y=12)), (54, dict(rarm_y=-30)), (58, dict(rarm_y=8)),
        (70, dict(ARMS_OFF, root_up=None, rleg_x=None, lleg_x=None, rknee=None, lknee=None, rleg_z=None, lleg_z=None, body_x=None, chest_x=None, head_x=None))]),
    # 숨어 기다리기 (반복, 처음 · 덫꾼): 낮게 웅크려 무기를 낮추고 고개만 천천히 좌우 · 가끔 고개를 들어 귀 기울임
    "GANG_FANG_LURK": (80, True, -1, [
        (0, dict(CROUCH, chest_x=20, head_x=-6, head_y=-22, rarm_x=-40, relbow=40, larm_x=-36, larm_y=22, lelbow=50)),
        (20, dict(head_y=20)), (40, dict(head_y=20, head_x=-14)), (50, dict(head_y=0, head_x=-12)), (64, dict(head_y=-22, head_x=-6)),
        (80, dict(CROUCH, chest_x=20, head_x=-6, head_y=-22, rarm_x=-40, relbow=40, larm_x=-36, larm_y=22, lelbow=50))]),
    # 불빛에 움찔 (횃불 · 신호탄): 왼팔로 눈을 가리고 고개를 돌리며 뒷걸음
    "GANG_FANG_FLINCH": (26, False, -1, [
        (0, {}),
        (4, dict(larm_x=-150, larm_y=50, larm_z=-20, lelbow=120, head_x=12, head_y=-30, chest_x=8, rarm_x=-20, relbow=30, root_fwd=-1.0)),
        (12, dict(root_fwd=-1.6, head_y=-36)), (18, dict(larm_x=-122, lelbow=100)),
        (26, dict(ARMS_OFF, head_x=None, head_y=None, chest_x=None, root_fwd=None))]),
    # ---- 비질리아 (종말 이교도, 12/12) — 사제는 오른손에 큰 초(VigiliaGearLayer, 팔과 같이 움직임) · 목에 종 · 신도는 허리에 피 병 ----
    # 맞이 손짓 (인도자): 두 팔을 낮게 벌려 손바닥을 보임 → 오른팔로 안쪽(제 왼편 뒤)을 쓸어 가리킴 · 고개를 두 번 끄덕임
    "GANG_VIGIL_WELCOME": (48, False, -1, [
        (0, {}),
        (8, dict(rarm_x=-34, rarm_z=28, relbow=14, larm_x=-34, larm_z=-28, lelbow=14, head_x=6, chest_x=4)),
        (16, dict(rarm_x=-62, rarm_y=34, rarm_z=6, relbow=8, head_y=18, head_x=10)),                 # 안쪽을 가리킴
        (22, dict(head_x=-2)), (27, dict(head_x=12)), (32, dict(head_x=0)),                           # 끄덕끄덕
        (38, dict(rarm_x=-40, rarm_y=10, rarm_z=20, head_y=0, head_x=6)),
        (48, dict(ARMS_OFF, rarm_z=None, larm_z=None, head_x=None, head_y=None, chest_x=None))]),
    # 기도 (반복): 무릎 꿇고 고개 숙여 두 손을 가슴 앞에 모음 · 몸을 천천히 앞뒤로
    "GANG_VIGIL_PRAY": (60, True, -1, [
        (0, dict(dict(root_up=-6.0, rleg_x=-4, lleg_x=-4, rknee=88, lknee=88), chest_x=6, head_x=24, rarm_x=-44, rarm_y=-28, relbow=78, larm_x=-44, larm_y=28, lelbow=78)),
        (30, dict(chest_x=16, head_x=30)),
        (60, dict(dict(root_up=-6.0, rleg_x=-4, lleg_x=-4, rknee=88, lknee=88), chest_x=6, head_x=24, rarm_x=-44, rarm_y=-28, relbow=78, larm_x=-44, larm_y=28, lelbow=78))]),
    # 설교 (반복, 사제): 큰 초를 든 오른손을 가슴 앞으로 들어 올리고(초는 똑바로 선 채), 왼손을 하늘로 들었다 앞으로 내밀며 말함
    "GANG_VIGIL_PREACH": (64, True, -1, [
        (0, dict(rarm_x=-38, rarm_y=-14, relbow=0, larm_x=-150, larm_y=-10, larm_z=-12, lelbow=14, head_x=-14, chest_x=-6)),
        (16, dict(rarm_x=-44, larm_x=-80, larm_y=-6, larm_z=0, lelbow=6, head_x=-2, chest_x=4)),          # 앞으로 손을 뻗음
        (32, dict(rarm_x=-36, larm_x=-160, larm_y=-14, larm_z=-14, lelbow=12, head_x=-18, chest_x=-8)),   # 하늘을 가리킴
        (48, dict(rarm_x=-42, larm_x=-72, larm_y=-24, larm_z=0, lelbow=14, head_x=2, head_y=-14, chest_x=2)),
        (64, dict(rarm_x=-38, rarm_y=-14, relbow=0, larm_x=-150, larm_y=-10, larm_z=-12, lelbow=14, head_x=-14, chest_x=-6, head_y=0))]),
    # 종 치기 (사제, 거부했을 때): 왼손으로 목에 건 종을 잡아 세게 흔듦(● 8틱 = 종소리 시작) · 초를 든 오른손은 위로
    "GANG_VIGIL_BELL": (40, False, 8, [
        (0, {}),
        (6, dict(larm_x=-58, larm_y=48, lelbow=96, rarm_x=-40, rarm_y=-12, head_x=-6)),
        (8, dict(larm_z=-14, chest_y=-6)), (11, dict(larm_z=10, chest_y=6)), (14, dict(larm_z=-14, chest_y=-6)), (17, dict(larm_z=10, chest_y=6)),
        (20, dict(larm_z=-14, chest_y=-6)), (23, dict(larm_z=10, chest_y=6)), (26, dict(larm_z=-12, chest_y=-4)), (29, dict(larm_z=6, chest_y=2)),
        (40, dict(ARMS_OFF, larm_z=None, chest_y=None, head_x=None))]),
    # 사슬 풀기 (사슬지기): 쪼그려 두 손으로 자물쇠를 돌림 → 일어서며 사슬을 뒤로 잡아당김(● 40틱 = 사슬이 풀림)
    "GANG_VIGIL_UNCHAIN": (60, False, 40, [
        (0, {}),
        (8, dict(CROUCH, chest_x=22, head_x=26, rarm_x=-60, relbow=40, larm_x=-60, larm_y=16, lelbow=40)),
        (14, dict(rarm_y=-22, rarm_z=12)), (19, dict(rarm_y=6, rarm_z=-6)), (24, dict(rarm_y=-22, rarm_z=12)), (29, dict(rarm_y=6, rarm_z=-6)),   # 자물쇠를 비틀어 돌림
        (34, dict(root_up=-1.6, rleg_x=-30, lleg_x=-30, rknee=48, lknee=48, rleg_z=3, lleg_z=-3, body_x=6, chest_x=10, head_x=8, rarm_x=-70, rarm_y=0, rarm_z=0, relbow=8, larm_x=-70, larm_y=0, lelbow=8)),
        (40, dict(root_up=0, rleg_x=10, lleg_x=-18, rknee=10, lknee=20, rleg_z=0, lleg_z=0, body_x=0, chest_x=-12, head_x=-4, rarm_x=-24, relbow=64, larm_x=-24, lelbow=64, root_fwd=-1.2)),   # 잡아당김
        (46, dict(chest_x=-8, rarm_x=-30, larm_x=-30, root_fwd=-1.4)),
        (60, dict(ARMS_OFF, root_up=None, rleg_x=None, lleg_x=None, rknee=None, lknee=None, rleg_z=None, lleg_z=None, body_x=None, chest_x=None, head_x=None, root_fwd=None))]),
    # 피 병 던지기 (신도 · 사제): 허리의 병을 쥐어 오른팔을 뒤로 젖힘 → 위로 크게 휘둘러 던짐 (● 12틱 = 병이 손을 떠남)
    "GANG_VIGIL_THROW": (26, False, 12, [
        (0, {}),
        (5, dict(rarm_x=-150, rarm_y=-12, relbow=56, larm_x=-50, larm_y=18, lelbow=16, chest_y=-16, body_y=-6, head_y=8, chest_x=-6)),
        (9, dict(rarm_x=-168, relbow=70, chest_y=-20, chest_x=-8)),
        (12, dict(rarm_x=-86, relbow=10, chest_y=12, body_y=6, chest_x=8, larm_x=-20, root_fwd=0.8)),
        (16, dict(rarm_x=-50, relbow=6, chest_x=10)),
        (26, dict(ARMS_OFF, chest_x=None, chest_y=None, body_y=None, head_y=None, root_fwd=None))]),
    # 축복 (내려놓았을 때): 왼손바닥을 상대 쪽으로 천천히 뻗어 잠시 멈췄다 거둠 · 고개를 숙임 (사제는 오른손 초를 가슴 앞에)
    "GANG_VIGIL_BLESS": (48, False, -1, [
        (0, {}),
        (10, dict(larm_x=-84, larm_y=-4, lelbow=4, rarm_x=-40, rarm_y=-20, relbow=60, head_x=14, chest_x=6)),
        (30, dict(larm_x=-88, head_x=18, chest_x=8)),
        (38, dict(larm_x=-50, lelbow=40, head_x=6)),
        (48, dict(ARMS_OFF, head_x=None, chest_x=None))]),
    # 무너짐 (반복, 사제가 쓰러지면): 털썩 무릎 꿇고 두 손으로 머리를 감싸 쥠 · 몸을 숙여 떨며 흔들림
    "GANG_VIGIL_COLLAPSE": (40, True, -1, [
        (0, dict(dict(root_up=-6.0, rleg_x=-4, lleg_x=-4, rknee=88, lknee=88), chest_x=30, head_x=24, rarm_x=-168, rarm_y=-28, relbow=118, larm_x=-168, larm_y=28, lelbow=118)),
        (5, dict(chest_y=-4)), (10, dict(chest_y=4)), (15, dict(chest_y=-4)),
        (20, dict(chest_x=36, head_x=28, chest_y=0)), (25, dict(chest_y=4)), (30, dict(chest_y=-4)),
        (40, dict(dict(root_up=-6.0, rleg_x=-4, lleg_x=-4, rknee=88, lknee=88), chest_x=30, head_x=24, rarm_x=-168, rarm_y=-28, relbow=118, larm_x=-168, larm_y=28, lelbow=118, chest_y=0))]),
    # ---- 비질리아 전투 (12/12 · 2판: 매복 · 기습 · 총 · 자폭) ----
    # 튀어나오기: 엎드린 채(땅에 붙은 팔) → 팔로 땅을 밀며 한쪽 무릎을 당김 → 낮게 웅크려 일어섬 (● 8틱 = 두 발로 섬, 바로 찌를 수 있음)
    "GANG_VIGIL_RISE": (14, False, 8, [
        (0, dict(root_pitch=86, root_up=4.4, rleg_x=0, lleg_x=0, rleg_z=7, lleg_z=-7, rknee=0, lknee=0, body_x=0, chest_x=-6, head_x=-62, rarm_x=-158, rarm_y=-12, relbow=70, larm_x=-160, larm_y=14, lelbow=78)),
        (4, dict(root_pitch=62, root_up=4.6, chest_x=-12, head_x=-40, rarm_x=-62, rarm_y=-6, relbow=8, larm_x=-62, larm_y=6, lelbow=8, rleg_x=-46, rknee=70, lleg_x=-4, lknee=10, rleg_z=4, lleg_z=-4)),
        (8, dict(root_pitch=18, root_up=-2.6, rleg_x=-70, lleg_x=-34, rknee=104, lknee=70, rleg_z=5, lleg_z=-5, body_x=22, chest_x=8, head_x=-14, rarm_x=-34, rarm_y=-8, relbow=84, larm_x=-58, larm_y=18, lelbow=30)),
        (14, dict(ARMS_OFF, root_pitch=None, root_up=None, rleg_x=None, lleg_x=None, rknee=None, lknee=None, rleg_z=None, lleg_z=None, body_x=None, chest_x=None, head_x=None))]),
    # 기습 찌르기: 낮게 몸을 감았다가(칼은 허리 뒤 · 왼손 앞으로) 튀어 나가며 왼손으로 붙잡고 칼을 아래에서 위로 찔러 올림 → 비틀어 뽑음 (● 7틱 = 찌름)
    "GANG_VIGIL_LUNGE": (16, False, 7, [
        (0, {}),
        (3, dict(root_up=-1.6, rleg_x=-30, lleg_x=12, rknee=56, lknee=40, body_x=20, chest_x=8, head_x=-10, rarm_x=-14, rarm_y=-6, rarm_z=20, relbow=92, larm_x=-74, larm_y=22, lelbow=24)),
        (7, dict(root_up=0, root_fwd=3.2, rleg_x=-44, lleg_x=30, rknee=22, lknee=12, body_x=12, chest_x=14, head_x=4, rarm_x=-98, rarm_y=-12, rarm_z=0, relbow=12, larm_x=-92, larm_y=34, lelbow=56)),
        (10, dict(rarm_y=10, chest_y=-12, relbow=24, root_fwd=3.0)),
        (16, dict(ARMS_OFF, root_up=None, root_fwd=None, rleg_x=None, lleg_x=None, rknee=None, lknee=None, body_x=None, chest_x=None, chest_y=None, head_x=None))]),
    # 총 꺼내기 (공격 · 위협을 받으면): 오른손을 어깨 너머 등으로 뻗어 멘 총을 잡음 → 앞으로 크게 돌려 내림 · 왼손이 총몸을 받침 → 견착 (● 12틱 = 쏠 수 있음)
    "GANG_VIGIL_DRAW": (18, False, 12, [
        (0, {}),
        (5, dict(rarm_x=-168, rarm_y=-18, rarm_z=22, relbow=118, larm_x=-30, larm_y=10, lelbow=30, chest_y=-14, head_y=-10, chest_x=-4)),
        (9, dict(rarm_x=-96, rarm_y=-20, rarm_z=6, relbow=44, larm_x=-74, larm_y=34, lelbow=36, chest_y=-4, head_y=0, chest_x=2)),
        (12, dict(rarm_x=-62, rarm_y=-14, rarm_z=0, relbow=32, larm_x=-78, larm_y=38, lelbow=18, chest_y=0, head_x=4, chest_x=2)),
        (18, dict(ARMS_OFF, rarm_z=None, chest_y=None, head_y=None, head_x=None, chest_x=None))]),
    # 자폭 (보스, 혼자 남았을 때): 왼손으로 가슴 주머니의 폭약을 뽑음 → 오른손으로 핀을 잡아 뺌 → 두 손으로 머리 위에 받쳐 들었다가 →
    #   제 발밑에 내리꽂음 → 두 팔을 활짝 벌리고 고개를 젖힌 채 받아들임 (● 40틱 = 폭발)
    "GANG_VIGIL_SELFDESTRUCT": (44, False, 40, [
        (0, {}),
        (6, dict(larm_x=-40, larm_y=40, larm_z=0, lelbow=104, rarm_x=-30, relbow=40, head_x=14, chest_x=6)),
        (12, dict(larm_x=-62, larm_y=20, lelbow=70, rarm_x=-64, rarm_y=24, relbow=56, rarm_z=-6, head_x=10)),
        (14, dict(rarm_x=-44, rarm_y=-6, rarm_z=24, relbow=20)),                                                   # 핀을 홱 뽑음
        (20, dict(larm_x=-172, larm_y=10, lelbow=16, rarm_x=-172, rarm_y=-10, rarm_z=0, relbow=16, head_x=-30, chest_x=-14, body_x=-4)),   # 머리 위로 받쳐 듦
        (24, dict(larm_x=-30, larm_y=8, lelbow=10, rarm_x=-30, rarm_y=-8, relbow=10, head_x=26, chest_x=26, body_x=18, root_up=-1.2, rknee=30, lknee=30)),   # 발밑에 내리꽂음
        (30, dict(larm_x=-20, larm_y=0, larm_z=-72, lelbow=8, rarm_x=-20, rarm_y=0, rarm_z=72, relbow=8, head_x=-36, chest_x=-12, body_x=-2, root_up=0, rknee=0, lknee=0)),   # 두 팔을 벌림
        (40, dict(larm_z=-80, rarm_z=80, head_x=-42, chest_x=-16)),
        (44, dict(larm_z=-80, rarm_z=80, head_x=-42, chest_x=-16))]),
    # ---- 단독 보스 '비다' (12/13 애니메이션 단계 · tools/mobdocs/boss_mall/비다_프롬프트.md §3) — 기본 자세 vida_low 위에
    # 어깨 풀기: 고개를 좌우로 꺾고 어깨를 하나씩 들었다 내리고, 가슴을 펴며 두 어깨를 뒤로 돌림 (총은 오른손에 그대로)
    "GANG_VIDA_SHRUG": (46, False, -1, [
        (0, {}),
        (8, dict(rsh_up=1.3, head_z=16, head_x=6)),
        (16, dict(rsh_up=0, lsh_up=1.3, head_z=-16)),
        (24, dict(lsh_up=0, head_z=0, head_x=-4, chest_x=-7, rsh_fwd=-0.9, lsh_fwd=-0.9)),
        (32, dict(chest_x=5, rsh_fwd=0.7, lsh_fwd=0.7, rsh_up=0.5, lsh_up=0.5, head_x=4)),
        (40, dict(chest_x=None, rsh_fwd=None, lsh_fwd=None, rsh_up=None, lsh_up=None, head_x=None, head_z=None)),
        (46, {})]),
    # 재장전 (60발 6L31 · 숨지 않고 선 채로): 총을 굴려 탄창이 보이게 → 빈 탄창 뽑아 버림 → 허리 주머니에서 새 탄창 → 끼우고 손바닥으로 탁
    #   → 왼손이 총 아래로 돌아 오른쪽 장전 손잡이를 당겼다 놓음 (● 66 = 장전 완료) — TaCZ 빈 재장전 4.2초와 같은 길이
    "GANG_VIDA_RELOAD": (84, False, 66, [
        (0, {}),
        (8, dict(rarm_x=-40, rarm_y=-8, rarm_z=-18, relbow=60, larm_x=-38, larm_y=22, larm_z=0, lelbow=70, head_x=20, chest_x=6)),
        (14, dict(larm_x=-30, larm_y=18, lelbow=50)),                                                      # 탄창을 잡아 뽑음
        (22, dict(larm_x=12, larm_y=8, larm_z=-12, lelbow=26)),                                            # 옆으로 내던짐
        (30, dict(larm_x=24, larm_y=-12, larm_z=-22, lelbow=64, head_x=14)),                               # 허리 뒤 주머니로
        (38, dict(larm_x=22, larm_y=-10, larm_z=-20, lelbow=70)),
        (46, dict(larm_x=-28, larm_y=24, larm_z=-2, lelbow=76, head_x=20)),                                # 새 탄창을 총 밑으로
        (54, dict(larm_x=-40, larm_y=22, lelbow=66)),                                                      # 끼움
        (58, dict(larm_x=-47, lelbow=56, chest_x=9)),                                                      # 손바닥으로 탁
        (62, dict(larm_x=-56, larm_y=48, larm_z=10, lelbow=84, rarm_z=-8, chest_x=6)),                    # 총 아래로 돌아 오른쪽 장전 손잡이
        (66, dict(larm_y=38, lelbow=104, chest_x=3)),                                                      # 당김 ●
        (70, dict(larm_x=-46, larm_y=34, lelbow=74)),                                                      # 놓음
        (78, dict(rarm_x=None, rarm_y=None, rarm_z=None, relbow=None, larm_x=None, larm_y=None, larm_z=None, lelbow=None, head_x=None, chest_x=None)),
        (84, {})]),
    # 데스슬라이딩 (12/13 사용자): 멀리서 뛰어와 사격 거리에 들면 앉으며 미끄러져 조준 사격 — 앞다리를 뻗고 뒷다리를 접어 깔고 상체는 조금 젖혀 버팀
    #   팔 · 고개는 기본 자세 vida_slide (견착 · 표적 따라감) 그대로, 다리 · 허리 · 몸 높이만 키. 3~16틱 미끄러짐 · 4~18틱 사격 (Vida.Brain)
    "GANG_VIDA_SLIDE": (26, False, 6, [
        (0, {}),
        (3, dict(root_up=-3.0, rleg_x=-42, rknee=44, lleg_x=-8, lknee=74, body_x=10, chest_x=2)),
        (6, dict(root_up=-7.2, rleg_x=-84, rknee=8, rleg_z=4, lleg_x=12, lknee=120, lleg_z=-10, body_x=-12, chest_x=4)),
        (12, dict(root_up=-7.4, rleg_x=-86, rknee=6, lleg_x=14, lknee=122, body_x=-14, chest_x=5)),
        (17, dict(root_up=-7.0, rleg_x=-80, rknee=12, lleg_x=10, lknee=116, body_x=-8, chest_x=4)),
        (22, dict(root_up=-5.4, rleg_x=-78, rknee=88, rleg_z=0, lleg_x=-4, lknee=92, lleg_z=0, body_x=6, chest_x=2)),   # 앞다리를 세우고 뒷무릎을 꿇음 → 앉아 쏴
        (26, dict(root_up=None, rleg_x=None, rknee=None, rleg_z=None, lleg_x=None, lknee=None, lleg_z=None, body_x=None, chest_x=None))]),
    # 수류탄 각폭 (12/13 사용자): 총을 오른 어깨 너머 등에 멤(9●) → 오른손으로 왼가슴 주머니에서 꺼냄(18) → 왼손 손가락으로 핀을 뽑음(26●)
    #   → 오른팔을 머리 뒤로 젖히고 왼팔로 상대를 가리킴 (30 안전손잡이 튐 · 쿠킹 1.2초) → 54 ● 위로 던짐 → 어깨 너머 총을 잡아(64●) 다시 듦
    #   다리는 기본 자세(앉아 쏴 · 대기) 그대로
    "GANG_VIDA_NADE": (76, False, 54, [
        (0, {}),
        (5, dict(rarm_x=-110, rarm_y=-10, rarm_z=16, relbow=70, larm_x=-40, larm_y=30, larm_z=0, lelbow=40, head_x=6)),               # 총을 들어 올림 (왼손 받침)
        (9, dict(rarm_x=-170, rarm_y=-20, rarm_z=20, relbow=120, larm_x=-20, larm_y=10, lelbow=20)),                                   # 오른 어깨 너머 등으로 ●
        (13, dict(rarm_x=-30, rarm_y=10, rarm_z=0, relbow=40, larm_x=-10, larm_y=0, lelbow=10)),
        (17, dict(rarm_x=-46, rarm_y=40, rarm_z=-4, relbow=118, head_x=18, chest_x=6)),                                                 # 왼가슴 주머니
        (20, dict(rarm_x=-40, rarm_y=30, relbow=100)),                                                                                  # 꺼냄 (18틱부터 손에)
        (24, dict(rarm_x=-56, rarm_y=18, relbow=84, larm_x=-56, larm_y=-24, larm_z=0, lelbow=84, head_x=12)),                         # 가슴 앞 · 왼손가락을 고리에
        (27, dict(larm_x=-44, larm_y=-8, larm_z=-18, lelbow=40)),                                                                      # 핀 뽑음 ● (26)
        (32, dict(rarm_x=-142, rarm_y=14, rarm_z=-26, relbow=50, larm_x=-84, larm_y=-14, larm_z=0, lelbow=10, chest_y=-18, body_y=-10, chest_x=-4, head_x=-2)),   # 젖힘 · 왼팔로 겨눔
        (40, dict(rarm_x=-148, relbow=58)), (48, dict(rarm_x=-144, relbow=52, chest_y=-20)),                                            # 잡고 기다림 (쿠킹)
        (54, dict(rarm_x=-92, rarm_y=-6, rarm_z=4, relbow=8, chest_y=16, body_y=8, chest_x=10, larm_x=-30, larm_y=10, lelbow=20, head_x=2)),   # 던짐 ●
        (58, dict(rarm_x=-46, rarm_y=6, relbow=16, chest_y=8, body_y=4, chest_x=6)),
        (62, dict(rarm_x=-168, rarm_y=-20, rarm_z=20, relbow=118, chest_y=0, body_y=0, chest_x=0, larm_x=-20, larm_y=10, lelbow=20)),   # 어깨 너머 총을 잡음 (64 ● 손에)
        (68, dict(rarm_x=-100, rarm_y=-10, rarm_z=14, relbow=60, larm_x=-40, larm_y=30, lelbow=40)),                                   # 내려 들고 왼손으로 다시 받침
        (76, dict(ARMS_OFF, head_x=None, chest_x=None, chest_y=None, body_y=None))]),
    # 쓰러짐 (죽음 · 20틱 안에 끝 — 바닐라는 20틱 뒤 없앰): 무릎이 꺾이고 → 무릎 꿇고 → 앞으로 엎어짐 (헬멧 그대로 · 바닐라 옆으로 넘어짐은 끔)
    "GANG_VIDA_FALL": (26, False, -1, [
        (0, {}),
        (4, dict(rknee=64, lknee=56, root_up=-2.6, body_x=16, head_x=12, rarm_x=-14, relbow=30, larm_x=-8, lelbow=20)),
        (9, dict(root_pitch=26, root_up=-5.2, rleg_x=-34, lleg_x=-30, rknee=96, lknee=92, body_x=24, head_x=16, rarm_x=-4, larm_x=-2)),
        (15, dict(root_pitch=70, root_up=-1.0, rleg_x=-12, lleg_x=-10, rknee=40, lknee=36, body_x=10, head_x=-20, rarm_x=-150, relbow=60, larm_x=-140, lelbow=70)),
        (19, dict(root_pitch=88, root_up=3.8, rleg_x=0, lleg_x=0, rknee=6, lknee=4, body_x=0, head_x=-58, head_y=24, rarm_x=-168, relbow=20, rarm_z=8, larm_x=-176, lelbow=10, larm_z=-6)),
        (26, dict(root_pitch=88, root_up=3.8))]),
}
# 시작할 때 기본 자세에서 섞지 않고 바로 첫 키로 (엎드린 채로 시작해야 하는 동작) — PmcAnimTable.SNAP
SNAP = {"GANG_VIGIL_RISE"}
# 비질리아 보스가 폭약을 손에 쥐는 구간 · 발밑에 놓인 구간 (VigiliaGearLayer 에서 그림) — [시작, 끝)
VIGIL_CHARGE_HAND = (6, 24); VIGIL_CHARGE_FLOOR = (24, 44)
# 굶주린 송곳니 우두머리가 뿔나팔을 왼손에 드는 구간 — FangGearLayer.HORN_HELD 와 같음
FANG_HORN_HELD = (6, 50)
# 단말기를 손에 드는 구간 (동작 → [시작 틱, 끝 틱]) — CrowTerminalLayer.HELD 와 같음
CROW_HELD = {"GANG_CROW_CHECK": (3, 36), "GANG_CROW_WAIT": (38, 60)}
# 왼손에 쪽지를 쥐는 구간 — CrowTerminalLayer.NOTE 와 같음
CROW_NOTE = {"GANG_CROW_CHECK": (38, 60)}
# 자세 (PmcPose.base 와 같은 식 — Java 로도 그대로 옮김)
def stance(state, ls, la, age, hy=0.0, hp=0.0):
    b = [0.0] * CH
    rl = math.degrees(math.cos(ls * 0.6662) * 1.4 * la); bob = math.sin(age * 0.067) * 2.5
    b[0] = hp; b[1] = hy; b[12] = rl; b[15] = -rl
    b[25] = la * 50 * max(0, math.sin(ls * 0.6662)); b[26] = la * 50 * max(0, -math.sin(ls * 0.6662))
    if state == "spray":                                   # 허리 높이로 총을 들고 흔들며 갈김 (조준 자세 없음)
        k = math.sin(age * 0.21) * 2.5 + math.sin(age * 0.53) * 1.2        # 12/12: 느린 흔들림 (예전 값은 손이 덜덜 떨림)
        b[4] = hy * 0.3; b[1] = hy * 0.7; b[3] = 6
        b[6] = -34 + k + hp * 0.7; b[7] = -16 + hy * 0.6 + k * 0.6; b[23] = 64
        b[9] = -46 + k * 0.8 + hp * 0.7; b[10] = 30 + hy * 0.6; b[24] = 58
        b[27] = 4 + k * 0.4; b[29] = math.sin(age * 0.17) * 2
    elif state == "melee":                                 # 근접 대기: 무기를 어깨 위로, 왼팔 앞으로 막음
        b[4] = hy * 0.3; b[1] = hy * 0.7
        b[6] = -58 + bob; b[7] = -14; b[8] = 12; b[23] = 104
        b[9] = -36 - rl * 0.1; b[10] = 18; b[24] = 44; b[3] = 8
    elif state == "charge":                                # 달려들기: 무기를 머리 위로 치켜들고 숙여 뜀
        b[3] = 18; b[0] = -8
        b[6] = -150 + bob * 2; b[7] = -10; b[8] = 10; b[23] = 46
        b[9] = rl * 1.2 - 10; b[11] = -12; b[24] = 60
    elif state == "aim":                                   # 견착 (PmcPose aim 과 같음)
        b[4] = hy * 0.3; b[1] = hy * 0.7
        b[6] = -62 + hp; b[7] = -14 + hy * 0.7; b[23] = 32
        b[9] = -78 + hp; b[10] = 38 + hy * 0.7; b[24] = 18
    elif state == "prone":                                 # 비질리아 매복: 땅에 엎드림 (팔꿈치로 받친 두 손에 칼 · 고개만 들어 지켜봄 · 숨 쉬듯 · 움직이면 기어감)
        cr = rl * 0.25
        b[18] = 86; b[20] = 4.4; b[1] = hy * 0.6; b[0] = -62 + hp * 0.3
        b[12] = cr; b[15] = -cr; b[14] = 7; b[17] = -7; b[25] = max(0, cr) * 1.2; b[26] = max(0, -cr) * 1.2
        b[6] = -158 + cr * 0.8; b[7] = -12; b[23] = 70; b[9] = -160 - cr * 0.8; b[10] = 14; b[24] = 78
        b[27] = -6 + math.sin(age * 0.08) * 1.5
    elif state == "slink":                                 # 비질리아 우회 질주: 낮게 숙여 소리 없이 빠르게 · 칼은 오른손에 거꾸로 쥐어 허리 뒤 · 왼팔만 크게 흔듦
        st = rl * 1.15
        b[12] = st - 14; b[15] = -st - 14; b[25] += 26; b[26] += 26; b[20] = -1.1
        b[3] = 22; b[27] = 6; b[0] = -20 + hp * 0.4; b[1] = hy * 0.8
        b[6] = 14 - st * 0.2; b[8] = 10; b[23] = 50
        b[9] = st * 0.7 - 20; b[11] = -6; b[24] = 70
    elif state == "vida_kneel":                            # 앉아 쏴 (주 사격 · 12/13 사용자): 오른 무릎을 꿇고 왼다리를 세워 버팀 · 견착 정조준 · 숨 쉬듯 조금 흔들림
        k = math.sin(age * 0.21) * 0.8 + math.sin(age * 0.53) * 0.4
        b[12] = -4; b[25] = 92; b[15] = -78; b[26] = 92; b[14] = 4; b[17] = -6
        b[20] = -5.4; b[3] = 6; b[27] = 3 + k * 0.3; b[4] = hy * 0.3; b[1] = hy * 0.7
        b[6] = -62 + hp + k; b[7] = -14 + hy * 0.7; b[23] = 32
        b[9] = -78 + hp + k; b[10] = 38 + hy * 0.7; b[24] = 18
    elif state == "vida_slide":                            # 데스슬라이딩 중 팔 · 고개: 견착 + 표적 따라감 (다리는 GANG_VIDA_SLIDE 키)
        b[4] = hy * 0.3; b[1] = hy * 0.7
        b[6] = -62 + hp; b[7] = -14 + hy * 0.7; b[23] = 32
        b[9] = -78 + hp; b[10] = 38 + hy * 0.7; b[24] = 18
    elif state in ("vida_low", "vida_rush", "vida_rushfire", "vida_aim"):   # 단독 보스 비다 (12/13): RPK-16 을 든 자세 4가지
        if state == "vida_low":                            # 대기 · 걷기: 총을 허리 아래 45° (어깨 풀기 동작이 위에 얹힘)
            st = rl; b[12] = st; b[15] = -st
            b[4] = hy * 0.35; b[1] = hy * 0.65
            b[6] = -30 + rl * 0.08; b[7] = -14; b[8] = 6 + bob; b[23] = 40
            b[9] = -40 - rl * 0.08; b[10] = 32; b[11] = -bob; b[24] = 40
        elif state in ("vida_rush", "vida_rushfire"):      # 달려듦: 상체를 숙이고 총을 허리에 붙여 성큼 뜀 (고개는 들어 앞을 봄) · 사격 = 느린 흔들림 + 총구 들림
            st = rl * 1.05; b[12] = st - 4; b[15] = -st - 4
            b[25] = la * 70 * max(0, math.sin(ls * 0.6662)) + 8; b[26] = la * 70 * max(0, -math.sin(ls * 0.6662)) + 8
            b[20] = -abs(math.sin(ls * 0.6662)) * la * 0.8
            b[3] = 14; b[27] = 6; b[0] = -16 + hp * 0.5; b[1] = hy * 0.7; b[4] = hy * 0.3
            k = (math.sin(age * 0.21) * 2.5 + math.sin(age * 0.53) * 1.2) if state == "vida_rushfire" else 0.0
            up = 4.0 if state == "vida_rushfire" else 0.0
            b[6] = -40 - up + k + rl * 0.06 + hp * 0.6; b[7] = -14 + hy * 0.5 + k * 0.6; b[23] = 66
            b[9] = -50 - up + k * 0.8 - rl * 0.06 + hp * 0.6; b[10] = 30 + hy * 0.5; b[24] = 58
            b[29] = math.sin(ls * 0.6662) * 3 * la
        else:                                              # 서서 견착: 다리를 벌려 버티고 상체를 앞으로 기대 반동을 받음
            k = math.sin(age * 0.21) * 1.2 + math.sin(age * 0.53) * 0.6
            b[14] = 6; b[17] = -6; b[25] += 10; b[26] += 10; b[20] = -0.4
            b[3] = 8; b[27] = 4 + k * 0.3; b[4] = hy * 0.3; b[1] = hy * 0.7
            b[6] = -62 + hp + k; b[7] = -14 + hy * 0.7; b[23] = 32
            b[9] = -78 + hp + k; b[10] = 38 + hy * 0.7; b[24] = 18
    elif state == "flee":                                  # 흩어짐: 뒤돌아 전력 질주, 팔을 크게 휘두르며 어깨너머로 돌아봄
        b[3] = 20; b[0] = -4; b[1] = 34 * math.sin(age * 0.09)
        b[6] = -rl * 1.5; b[8] = 8; b[23] = 84
        b[9] = rl * 1.5; b[11] = -8; b[24] = 84
    else:
        b[6] = -rl * 0.7; b[8] = 3 + bob; b[9] = rl * 0.7; b[11] = -3 - bob; b[23] = 12; b[24] = 12
    return b

def rows(name):
    L, loop, mark, keys = ACTIONS[name]; cur = [1e9] * CH; out = []
    for t, d in keys:
        for k, v in d.items(): cur[IDX[k]] = 1e9 if v is None else float(v)
        out.append([float(t)] + list(cur))
    return out
def smooth(x): return x * x * (3 - 2 * x)
def sample(name, t, base):
    L, loop, mark, _ = ACTIONS[name]; R = rows(name)
    raw = max(0, t); tt = t % L if loop else t; tt = max(0, min(L, tt)); i = 0
    while i + 1 < len(R) and R[i + 1][0] <= tt: i += 1
    a, b = R[i], R[min(i + 1, len(R) - 1)]
    f = 0 if b[0] == a[0] else smooth((tt - a[0]) / (b[0] - a[0])); w = 1.0
    if raw < 4 and name not in SNAP: w = smooth(raw / 4)
    if not loop and L - tt < 4: w = min(w, smooth(max(0, L - tt) / 4))
    out = []
    for k in range(CH):
        bv = base[k]; va = bv if a[k + 1] >= 1e8 else a[k + 1]; vb = bv if b[k + 1] >= 1e8 else b[k + 1]
        out.append(bv + ((va + (vb - va) * f) - bv) * w)
    return out

# ---------------------------------------------------------------- 리그 · 그리기 (caravan_anim.py 와 같은 계산)
def T(x, y, z): m = np.eye(4); m[:3, 3] = (x, y, z); return m
def RX(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1.0]])
def RY(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1.0]])
def RZ(d): a = math.radians(d); c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1.0]])
def R3(x, y, z): return RZ(z) @ RY(y) @ RX(x)
def about(p, M): return T(*p) @ M @ T(-p[0], -p[1], -p[2])
def frames(b):
    root = T(0, -b[20], -b[21]) @ about((0, 24, 0), RY(b[22]) @ RX(b[18]))     # 12/12: 넘어짐(엎드림 +) — PmcRenderer.setupRotations 와 같음
    waist = root @ about((0, 12, 0), R3(b[3], b[4], b[5])); chest = waist @ about((0, 6, 0), R3(b[27], b[28], b[29])); head = chest @ R3(b[0], b[1], b[2])
    ra = chest @ T(-5, 2 - b[30], -b[31]) @ R3(b[6], b[7], b[8]); ral = ra @ T(0, 4, 0) @ RX(-b[23])
    la = chest @ T(5, 2 - b[32], -b[33]) @ R3(b[9], b[10], b[11]); lal = la @ T(0, 4, 0) @ RX(-b[24])
    rl = root @ T(-1.9, 12, 0) @ R3(b[12], b[13], b[14]); rll = rl @ T(0, 6, 0) @ RX(b[25])
    ll = root @ T(1.9, 12, 0) @ R3(b[15], b[16], b[17]); lll = ll @ T(0, 6, 0) @ RX(b[26])
    return dict(root=root, waist=waist, chest=chest, head=head, ra=ra, ral=ral, la=la, lal=lal, rl=rl, rll=rll, ll=ll, lll=lll)
def faces_of(img, u, v, w, h, d, r0, r1):
    out = {}
    for k, (x, y, fw, fh) in D.face_rects(u, v, w, h, d).items():
        if k == "top" and r0 != 0: continue
        if k == "bottom" and r1 != h: continue
        out[k] = img.crop((x, y, x + fw, y + fh)) if k in ("top", "bottom") else img.crop((x, y + r0, x + fw, y + r1))
    return out
def body_boxes(skin):
    return [("head", (-4, -8, -4), (4, 0, 4), 0, faces_of(skin, 0, 0, 8, 8, 8, 0, 8)), ("head", (-4, -8, -4), (4, 0, 4), 0.5, faces_of(skin, 32, 0, 8, 8, 8, 0, 8)),
            ("chest", (-4, 0, -2), (4, 6, 2), 0, faces_of(skin, 16, 16, 8, 12, 4, 0, 6)), ("waist", (-4, 6, -2), (4, 12, 2), 0, faces_of(skin, 16, 16, 8, 12, 4, 6, 12)),
            ("ra", (-3, -2, -2), (1, 4, 2), 0, faces_of(skin, 40, 16, 4, 12, 4, 0, 6)), ("ral", (-3, 0, -2), (1, 6, 2), 0, faces_of(skin, 40, 16, 4, 12, 4, 6, 12)),
            ("la", (-1, -2, -2), (3, 4, 2), 0, faces_of(skin, 32, 48, 4, 12, 4, 0, 6)), ("lal", (-1, 0, -2), (3, 6, 2), 0, faces_of(skin, 32, 48, 4, 12, 4, 6, 12)),
            ("rl", (-2, 0, -2), (2, 6, 2), 0, faces_of(skin, 0, 16, 4, 12, 4, 0, 6)), ("rll", (-2, 0, -2), (2, 6, 2), 0, faces_of(skin, 0, 16, 4, 12, 4, 6, 12)),
            ("ll", (-2, 0, -2), (2, 6, 2), 0, faces_of(skin, 16, 48, 4, 12, 4, 0, 6)), ("lll", (-2, 0, -2), (2, 6, 2), 0, faces_of(skin, 16, 48, 4, 12, 4, 6, 12))]
def solid(c, w, h):
    im = Image.new("RGBA", (max(1, w), max(1, h)), c + (255,))
    return im
def weapon_boxes(kind):
    """미리보기용 대충 그린 손 무기 (게임에선 실제 모드 무기 모델) — 아래팔(ral) 지역, 손 = y 5.5, 앞 = -z"""
    G, W_, M, S_ = D.C("2c2e30"), D.C("6a4a2e"), D.C("9a9ca0"), D.C("7a7a74")
    def box(f, t, c): return (f, t, 0, {k: solid(c, 4, 4) for k in ("front", "back", "right", "left", "top", "bottom")})
    if kind == "carbine":                                                    # 총: TaCZ 는 아래팔 방향(손 너머 +y)으로 총구 — PmcPose aim 과 같음
        return [box((-1.6, 5.0, -0.9), (-0.4, 16.0, 0.3), G), box((-1.6, 8.0, 0.3), (-0.4, 9.6, 2.6), G), box((-1.5, 1.0, -0.8), (-0.5, 5.0, 0.4), W_)]
    if kind == "plank": return [box((-1.8, 4.6, -16), (-0.2, 6.6, 1), W_), box((-1.9, 4.5, -1.5), (-0.1, 6.7, 0.5), S_)]
    if kind == "machete": return [box((-1.3, 4.9, -4), (-0.7, 6.1, 1), D.C("1e1e1e")), box((-1.2, 4.4, -15), (-0.8, 6.6, -4), M)]
    if kind == "knife": return [box((-1.3, 5.0, -3), (-0.7, 6.0, 1), D.C("1e1e1e")), box((-1.15, 5.1, -9), (-0.85, 5.9, -3), M)]
    if kind == "rifle": return [box((-1.6, 3.0, -0.9), (-0.4, 24.0, 0.3), G), box((-1.4, 1.0, -0.6), (-0.6, 3.0, 2.6), W_), box((-1.7, 7.0, -2.4), (-0.3, 13.0, -1.0), D.C("4a4e3a"))]
    if kind == "rpk16":                                                      # 비다 RPK-16 (미리보기용): 긴 총열 · 레일 덮개 · 휜 60발 탄창(−z = 총 아래) · 도트사이트 · 접이 개머리
        P_ = D.C("26282a")
        return [box((-1.6, 3.0, -1.0), (-0.4, 10.0, 0.5), G), box((-1.8, 10.0, -1.3), (-0.2, 17.0, 0.6), P_), box((-1.3, 17.0, -0.6), (-0.7, 25.0, 0.0), G),
                box((-1.4, 24.0, -0.8), (-0.6, 25.6, 0.2), G), box((-1.4, -2.5, -0.8), (-0.6, 3.0, 0.4), P_), box((-1.5, -3.2, -1.6), (-0.5, -2.2, 0.8), P_),
                box((-1.5, 6.5, -3.4), (-0.5, 9.0, -1.0), P_), box((-1.5, 7.6, -5.8), (-0.5, 10.2, -3.4), P_), box((-1.5, 4.2, -2.6), (-0.5, 5.8, -1.0), P_),
                box((-1.5, 5.6, 0.5), (-0.5, 8.4, 1.6), G)]
    if kind == "grenade":                                                    # 오른손 수류탄 (비다 각폭 · 미리보기용)
        return [box((-1.8, 5.4, -0.9), (-0.2, 7.4, 0.7), D.C("4a5236")), box((-1.4, 7.4, -0.5), (-0.6, 7.9, 0.3), D.C("8a8c86")), box((-2.1, 5.6, -0.3), (-1.8, 7.6, 0.1), D.C("8a8c86"))]
    if kind == "wrench": return [box((-1.3, 4.9, -9), (-0.7, 6.1, 1), M), box((-1.6, 4.4, -11), (-0.4, 6.6, -8.5), M)]
    if kind == "sledge": return [box((-1.4, 4.9, -16), (-0.6, 6.1, 3), W_), box((-2.5, 3.6, -19), (0.5, 7.4, -15), S_)]
    if kind == "hammer": return [box((-1.3, 4.9, -9), (-0.7, 6.1, 1), W_), box((-1.7, 4.2, -11), (-0.3, 6.8, -8.5), M)]
    if kind == "bottle": return [box((-1.9, 4.4, -2.2), (0.0, 7.6, 0.6), D.C("6a1a1a")), box((-1.3, 5.2, -3.6), (-0.6, 6.8, -2.2), D.C("8a7a5a"))]
    if kind == "spear": return [box((-1.3, 5.0, -24), (-0.7, 5.8, 8), W_), box((-1.4, 4.8, -27), (-0.6, 6.0, -24), D.C("8a7a5a"))]
    if kind == "pitchfork": return [box((-1.3, 5.0, -20), (-0.7, 5.8, 8), W_), box((-2.6, 4.9, -22), (0.6, 5.9, -20), M),
                                    box((-2.6, 4.9, -27), (-2.0, 5.9, -22), M), box((-1.3, 4.9, -27), (-0.7, 5.9, -22), M), box((0.0, 4.9, -27), (0.6, 5.9, -22), M)]
    if kind == "sickle": return [box((-1.3, 4.9, -4), (-0.7, 6.1, 1), W_), box((-1.2, 4.6, -9), (-0.8, 5.4, -4), M), box((-1.2, 0.6, -11), (-0.8, 4.6, -9), M)]
    return []
def box_faces(M, f0, t0, g, faces):
    (x0, y0, z0), (x1, y1, z1) = [a - g for a in f0], [b + g for b in t0]
    C = {"front": [(x0, y0, z0), (x1, y0, z0), (x0, y1, z0)], "back": [(x1, y0, z1), (x0, y0, z1), (x1, y1, z1)],
         "right": [(x0, y0, z1), (x0, y0, z0), (x0, y1, z1)], "left": [(x1, y0, z0), (x1, y0, z1), (x1, y1, z0)],
         "top": [(x0, y0, z1), (x1, y0, z1), (x0, y0, z0)], "bottom": [(x0, y1, z1), (x1, y1, z1), (x0, y1, z0)]}
    cen = np.array([(x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, 1]); out = []
    for k, tex in faces.items():
        p = [M @ np.array([*c, 1.0]) for c in C[k]]
        out.append((tex, p[0][:3], p[1][:3], p[2][:3], p[1][:3] + p[2][:3] - p[0][:3], (p[1][:3] + p[2][:3]) / 2, (M @ cen)[:3]))
    return out
def render(b, skin, gear, weapon, view_yaw=-35, S=8, W=300, H=320, left=None, back=None):
    F = frames(b); V = RY(view_yaw); faces = []
    for part, f0, t0, g, fs in body_boxes(skin): faces += box_faces(V @ F[part], f0, t0, g, fs)
    for part, f0, t0, fs in gear: faces += box_faces(V @ F[part], f0, t0, 0, fs)
    for f0, t0, g, fs in weapon_boxes(weapon): faces += box_faces(V @ F["ral"], f0, t0, g, fs)
    if left == "grenade":                                                    # 왼손 수류탄 (비다 각폭 · 미리보기용 단순 상자)
        def bx(f, t, c): return (f, t, 0, {k: solid(c, 4, 4) for k in ("front", "back", "right", "left", "top", "bottom")})
        for f0, t0, g, fs in [bx((0.2, 5.4, -0.9), (1.8, 7.4, 0.7), D.C("4a5236")), bx((0.6, 7.4, -0.5), (1.4, 7.9, 0.3), D.C("8a8c86")), bx((1.8, 5.6, -0.3), (2.1, 7.6, 0.1), D.C("8a8c86"))]:
            faces += box_faces(V @ F["lal"], f0, t0, g, fs)
    if back:                                                                 # 등에 멘 총 (비다 수류탄 · SlungGunLayer 와 같음): 총구는 왼쪽 어깨 위 · 옆면이 등에
        Mb = V @ F["chest"] @ T(0, 3, 2.9) @ RZ(-155) @ RY(-90) @ T(1, -11, 0)
        for f0, t0, g, fs in weapon_boxes(back): faces += box_faces(Mb, f0, t0, g, fs)
    if weapon == "sledge":                                                   # 두 손: 왼손도 자루에
        pass
    img = Image.new("RGBA", (W, H), (0, 0, 0, 0)); dr = ImageDraw.Draw(img)
    ox, oy = W / 2, H - 20 - 24 * S
    dr.ellipse((ox - 9 * S, oy + 24 * S - 9, ox + 9 * S, oy + 24 * S + 9), fill=(26, 28, 32, 255))
    vis = []
    for tex, a, bb, c, d, fc, cen in faces:
        n = np.cross(bb - a, c - a)
        if np.linalg.norm(n) < 1e-6: continue
        if n @ (fc - cen) < 0: n = -n
        if n[2] >= -1e-4: continue
        vis.append((fc[2], tex, a, bb, c, d))
    for _, tex, a, bb, c, d in sorted(vis, key=lambda e: -e[0]):
        P = [(ox + q[0] * S, oy + q[1] * S) for q in (a, bb, d, c)]
        xs = [p[0] for p in P]; ys = [p[1] for p in P]
        x0, y0 = int(math.floor(min(xs))), int(math.floor(min(ys))); x1, y1 = int(math.ceil(max(xs))) + 1, int(math.ceil(max(ys))) + 1
        if x1 - x0 < 1 or y1 - y0 < 1: continue
        tw, th = tex.size
        A = np.array([[P[1][0] - P[0][0], P[3][0] - P[0][0]], [P[1][1] - P[0][1], P[3][1] - P[0][1]]])
        if abs(np.linalg.det(A)) < 1e-6: continue
        Ai = np.linalg.inv(A); cx, cy = x0 - P[0][0], y0 - P[0][1]
        co = (Ai[0, 0] * tw, Ai[0, 1] * tw, (Ai[0, 0] * cx + Ai[0, 1] * cy) * tw, Ai[1, 0] * th, Ai[1, 1] * th, (Ai[1, 0] * cx + Ai[1, 1] * cy) * th)
        patch = tex.convert("RGBA").transform((x1 - x0, y1 - y0), Image.AFFINE, co, resample=Image.NEAREST)
        mask = Image.new("L", (x1 - x0, y1 - y0), 0); ImageDraw.Draw(mask).polygon([(p[0] - x0, p[1] - y0) for p in P], fill=255)
        mask = Image.fromarray(np.minimum(np.array(mask), np.array(patch.split()[3])))
        img.paste(patch, (x0, y0), mask)
    return img

# 장비 상자: 모델 단계 아틀라스를 그대로 (뼈 이름을 리그 틀로)
import ash_teeth_model as M
BONE = {"head": "head", "body": "chest", "rarm": "ra", "larm": "la", "rleg": "rll", "lleg": "lll"}
def gear_for(k):
    p = D.PEOPLE[k]; g = M.face_bits(k)
    for nm in p.get("guards", ()):
        if nm in M.BIT: g |= M.BIT[nm]
    out = []
    for name, bone, f, t, fn, grp in M.BOXES:
        if not g & M.BIT[grp]: continue
        w, h, d = M.dims[name]; u, v = M.uv[name]; pv = M.PIVOT[bone]
        c = [(f[i] + t[i]) / 2 - pv[i] for i in range(3)]
        if bone in ("rleg", "lleg"): c[1] += 0                                          # 아래 마디 지역 (rll · lll 원점 = 무릎)
        if bone == "rarm": c = [c[0] + 5 - 5, c[1], c[2]]
        out.append((BONE[bone], (c[0] - w / 2, c[1] - h / 2, c[2] - d / 2), (c[0] + w / 2, c[1] + h / 2, c[2] + d / 2), faces_of(M.atlas, u, v, w, h, d, 0, h)))
    return out
# 리그 지역 좌표: ra/la 원점 = 어깨(±5, 2), rll/lll 원점 = 무릎 — 모델 PIVOT 과 같으므로 그대로

def act_frame(name, t, age=None):
    return sample(name, t, stance("none", 0, 0, t if age is None else age))
def sheet(rows_, label, out, fname, view=-35, S=7, cw=250, chh=270):
    cols = max(len(r[1]) for r in rows_)
    im = Image.new("RGB", (cw * cols + 170, (chh + 26) * len(rows_) + 50), (33, 35, 41)); dr = ImageDraw.Draw(im)
    dr.text((12, 10), label, font=D.font(20), fill=(240, 220, 160))
    for r, (title, cells) in enumerate(rows_):
        y = 46 + r * (chh + 26)
        for j, line in enumerate(title.split("\n")): dr.text((12, y + chh // 2 - 20 + j * 22), line, font=D.font(15 if j == 0 else 12, j == 0), fill=(230, 230, 235) if j == 0 else (160, 164, 170))
        for c, (tag, b, k, wpn) in enumerate(cells):
            x = 170 + c * cw
            pic = render(b, M.baked[k], gear_for(k), wpn, view_yaw=view, S=S, W=cw, H=chh)
            im.paste(pic, (x, y + 18), pic); dr.text((x + 8, y), tag, font=D.font(13), fill=(200, 200, 205))
    im.save(os.path.join(out, fname))

def preview(out):
    L = lambda n: ACTIONS[n][0]
    def cells(n, ticks, k, w):
        mk = ACTIONS[n][2]
        return [("%d틱%s" % (t, " ●" if t == mk else ""), act_frame(n, t), k, w) for t in ticks]
    sheet([("위협\n총을 흔들며 겨눔", cells("GANG_THREATEN", [0, 6, 12, 17, 22, 28, 34, 44], "leader", "carbine")),
           ("공중 사격\n● = 쏘는 틱", cells("GANG_SKYSHOT", [0, 8, 14, 16, 22, 30, 38], "gunner_a", "carbine")),
           ("지목\n왼손으로 가방을 콕콕", cells("GANG_POINT", [0, 8, 12, 15, 18, 22, 32], "leader", "machete")),
           ("뒤지기 (반복)\n쪼그려 헤집고 두리번", cells("GANG_LOOT", [0, 8, 16, 24, 38, 44, 50], "gunner_b", ""))],
          "갱단 동작 ① — 위협 · 공중 사격 · 지목 · 뒤지기 (앞 3/4, 손 무기는 미리보기용 단순 모양)", out, "gang_anim_1_actions.png")
    sheet([("내려치기\n각목 · 장도리 · 렌치 · 중식도", cells("GANG_CHOP", [0, 3, 5, 7, 8, 11, 18], "gunner_c", "plank")),
           ("가로 휘두르기\n마체테 · 파이프렌치", cells("GANG_SWING", [0, 3, 5, 7, 8, 11, 18], "leader", "machete")),
           ("찌르기\n커터칼 · 사시미", cells("GANG_STAB", [0, 2, 3, 5, 6, 9, 14], "gunner_d", "knife")),
           ("두 손 내려치기\n오함마", cells("GANG_HEAVY", [0, 5, 9, 12, 14, 20, 28], "rusher_b", "sledge"))],
          "갱단 동작 ② — 근접 (● = 맞는 틱)", out, "gang_anim_2_melee.png")
    def st_cells(state, k, w, moving):
        res = []
        for i, t in enumerate([0, 3, 6, 9, 12, 15]):
            ls = t * 0.9 if moving else 0; la = 0.9 if moving else 0
            res.append(("%d틱" % t, stance(state, ls, la, t), k, w))
        return res
    sheet([("난사 (자세)\n허리 높이 · 반동 흔들림", st_cells("spray", "gunner_a", "carbine", False)),
           ("근접 대기 (자세)\n걸으며", st_cells("melee", "gunner_c", "plank", True)),
           ("달려들기 (자세)\n뛰며", st_cells("charge", "gunner_d", "machete", True)),
           ("흩어짐 (자세)\n뒤돌아 전력 질주", st_cells("flee", "gunner_b", "", True))],
          "갱단 자세 — 걸음과 함께 (난사 · 근접 대기 · 달려들기 · 흩어짐)", out, "gang_anim_3_stances.png")
    # GIF: 위협 → 공중 사격 → 내려치기 → 찌르기 → 난사
    fr = []
    seq = [("GANG_THREATEN", "leader", "carbine"), ("GANG_SKYSHOT", "gunner_a", "carbine"), ("GANG_CHOP", "gunner_c", "plank"),
           ("GANG_SWING", "leader", "machete"), ("GANG_STAB", "gunner_d", "knife"), ("GANG_HEAVY", "rusher_b", "sledge")]
    for n, k, w in seq:
        for t in range(0, L(n) + 1, 1 if L(n) < 30 else 2):
            pic = render(act_frame(n, t), M.baked[k], gear_for(k), w, S=8, W=300, H=320)
            bg = Image.new("RGB", pic.size, (33, 35, 41)); bg.paste(pic, (0, 0), pic)
            ImageDraw.Draw(bg).text((8, 6), n, font=D.font(13), fill=(220, 220, 225)); fr.append(bg.convert("P", palette=Image.ADAPTIVE))
    for t in range(0, 40):
        pic = render(stance("spray", 0, 0, t), M.baked["gunner_a"], gear_for("gunner_a"), "carbine", S=8, W=300, H=320)
        bg = Image.new("RGB", pic.size, (33, 35, 41)); bg.paste(pic, (0, 0), pic)
        ImageDraw.Draw(bg).text((8, 6), "spray (난사)", font=D.font(13), fill=(220, 220, 225)); fr.append(bg.convert("P", palette=Image.ADAPTIVE))
    fr[0].save(os.path.join(out, "gang_anim.gif"), save_all=True, append_images=fr[1:], duration=70, loop=0)

# ---------------------------------------------------------------- Java
JDIR = os.path.join(ROOT, "src/main/java/com/example/encroach")
MARK_ENUM = "    // ---- 갱단 (tools/mobdocs/gangs/gang_anim.py) ----"
MARK_KEYS = "        /* ---- 갱단 ---- */"
def jf(v): return "1e9F" if v >= 1e8 else (("%.3f" % v).rstrip("0").rstrip(".") + "F")
def write_java():
    names = list(ACTIONS)
    p = os.path.join(JDIR, "entity/npc/PmcAction.java"); s = open(p).read()
    if MARK_ENUM in s:                                                          # 다시 만들 때: 갱단 묶음을 지우고 새로
        i = s.index(MARK_ENUM); j = s.index(";", i)
        s = s[:i].rstrip().rstrip(",") + "\n" + s[j:].lstrip("\n").lstrip() if False else s[:i].rstrip().rstrip(",") + s[j:]
    j = s.index(";", s.index("    NONE("))
    head = s[:j].rstrip()
    body = ",\n" + MARK_ENUM + "\n" + ",\n".join("    %s(%d, %s, %d)" % (n, ACTIONS[n][0], "true" if ACTIONS[n][1] else "false", ACTIONS[n][2]) for n in names)
    s = head + body + s[j:]
    if "boolean gang()" not in s: s = s.replace("    public boolean throwing()", "    public boolean gang() { return name().startsWith(\"GANG_\"); }\n    public boolean throwing()")
    open(p, "w").write(s)
    enum_names = re.findall(r"^    ([A-Z0-9_]+)\(", s, re.M)
    first = enum_names.index(names[0])
    p = os.path.join(JDIR, "client/npc/PmcAnimTable.java"); s = open(p).read()
    for key, vals in (("LEN", [str(ACTIONS[n][0]) for n in names]), ("LOOP", ["true" if ACTIONS[n][1] else "false" for n in names]), ("SNAP", ["true" if n in SNAP else "false" for n in names])):
        m = re.search(r"(public static final \w+\[\] %s = \{)([^}]*)(\};)" % key, s)
        items = [x.strip() for x in m.group(2).split(",") if x.strip()][:first] + vals
        s = s[:m.start(2)] + ", ".join(items) + s[m.end(2):]
    open(p, "w").write(s)
    p = os.path.join(ROOT, "src/main/resources/assets/encroach/npc/pmc_anim_keys.txt"); s = open(p, encoding="utf-8").read()   # 12/12: 키프레임은 리소스 글 (code too large)
    if MARK_KEYS in s: s = s[:s.index(MARK_KEYS)] + s[s.index("    };", s.index(MARK_KEYS)):]
    out = [MARK_KEYS] + ["        /* %s */ {%s}," % (n, ", ".join("{" + ", ".join(jf(v) for v in r) + "}" for r in rows(n))) for n in names]
    k = s.index("    };", s.index("public static final float[][][] KEYS"))
    prev = s[:k].rstrip()
    if not prev.endswith(","): prev += ","
    s = prev + "\n" + "\n".join(out) + "\n" + s[k:]
    open(p, "w", encoding="utf-8").write(s)
    return first

if __name__ == "__main__":
    mode = sys.argv[1] if len(sys.argv) > 1 else "preview"
    if mode == "preview": preview(sys.argv[2] if len(sys.argv) > 2 else "/tmp"); print("ok")
    if mode == "java": print("java ok, first", write_java())
