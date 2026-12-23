"""12/8 · 36 — Create 10종 · 전기 10종(+수신기) · 철 셔터 모델. build.py 가 불러 씀 (M · P 에 등록)."""
import math
from models_v2 import *

def register(M, P, B, led_el, screen, LED_G, LED_R, LED_B, AND, BRA, COP, IRON):
    def model(fn): M[fn.__name__] = fn; return fn
    def partial(fn): P[fn.__name__] = fn; return fn
    STEEL = C("8a9298"); DARK = C("2a2c30"); YEL = C("e8b820"); EBLUE = C("2a5ab8")
    def frame_box(b, x0, y0, z0, x1, y1, z1, face):                     # 전기 기기 공통 몸통: 진회색 + 파란 띠
        b.el((x0, y0, z0), (x1, y1, z1), {"all": then(mat(C("3a3e44"), 0.04, grime=0.15), bolts(C("6a6e72"))), "north": face})
    def eplate(f, k):                                                    # 앞판: 번개 표시 + 파란 띠
        mat(C("4a5056"), 0.03)(f, k); f.rect(0, 0, f.w, 2, EBLUE); f.rect(0, 1, f.w, 1, mul(EBLUE, 1.3))
        bolt_icon(f.w - 5, 3, C("f2c21e"))(f, k)

    # ═══════════════ Create 10종
    @model
    def meat_grinder(on):
        b = B("meat_grinder_on" if on else "meat_grinder")
        b.el((1, 0, 1), (15, 8, 15), {"all": AND})
        body = mat(C("c8ccd0"), 0.04, vgrad=0.2)
        rounded(b, 4, 8, 4, 12, 13, 12, body, r=1)                                          # 분쇄 몸통 (스테인리스)
        b.el((5, 13, 5), (11, 15.5, 11), {"all": body, "up": lambda f, k: (f.fill(C("3a3e44")), f.rect(1, 1, f.w - 2, f.h - 2, C("1a1b1e")))})   # 투입구
        b.el((3.5, 15.5, 3.5), (12.5, 16, 12.5), mat(C("b8bec4")))
        b.el((6, 9, 0.5), (10, 12, 4), body)                                                # 나오는 관 (앞)
        def plate(f, k):
            f.fill(C("8a9298"))
            for (x, y) in ((1, 1), (2, 1), (1, 2), (2, 2)): f.px(x, y, C("1a1b1e"))
        b.el((6.3, 9.3, 0.1), (9.7, 11.7, 0.5), plate)                                      # 구멍 판
        b.el((5.5, 8.5, 0.6), (10.5, 9, 3), mat(C("8a2a24"), 0.06))                          # 갈린 고기
        b.el((2, 5, 0.6), (14, 8, 1), hazard_band(0, 2))
        led_el(b, (12.5, 2, 0.85), (13.5, 3, 1), on)
        term(b, 8, 3, 16.6, True); b.particle = "create:block/andesite_casing"; return b

    @model
    def dough_mixer(on):
        b = B("dough_mixer_on" if on else "dough_mixer")
        b.el((0.5, 0, 0.5), (15.5, 5, 15.5), {"all": AND})
        bowl = then(mat(C("d0d4d8"), 0.03, vgrad=0.3), only(("north", "east", "west", "south"), lambda f, k: f.row(1, C("e8ecf0"))))
        rounded(b, 2, 5, 2, 14, 11, 14, bowl, r=1.5)                                        # 반죽 그릇
        b.el((3, 10.5, 3), (13, 10.8, 13), {"all": mat(C("e8d8b0")), "up": lambda f, k: [f.px(x, y, C("e8d8b0") if (x * y) % 5 else C("d8c090")) for x in range(f.w) for y in range(f.h)]})   # 반죽
        for x in (0.5, 13.5): b.el((x, 5, 6.5), (x + 2, 15, 9.5), {"all": BRA})              # 기둥 (황동)
        b.el((0.5, 13, 6), (15.5, 16, 10), {"all": BRA})                                    # 위 가로대
        b.el((6, 12, 6), (10, 13, 10), mat(C("3a3e44")))
        glass = then(lambda f, k: f.fill(C("b8d8e8", 140)), lambda f, k: f.rect(0, f.h // 2, f.w, f.h - f.h // 2, C("3f76e4", 190)))
        b.el((14, 5, 11), (15.8, 11, 15), glass)                                            # 물통
        led_el(b, (2, 2.5, 0.35), (3, 3.5, 0.5), on)
        b.translucent = True
        term(b, 8, 3, 16.6, True); b.particle = "create:block/andesite_casing"; return b
    @partial
    def dough_mixer_whisk():
        b = B("dough_mixer_whisk")
        b.el((7.4, 7, 7.4), (8.6, 12, 8.6), mat(C("8a9298")))
        for ang in (0, 45):
            r = ((8, 8.5, 8), "y", ang) if ang else None
            b.el((4, 6.5, 7.6), (12, 10, 8.4), mat(C("c8ccd0"), 0.02, bevel=False), rot=r)
        return b

    @model
    def noodle_maker(on):
        b = B("noodle_maker_on" if on else "noodle_maker")
        b.el((1, 0, 2), (15, 6, 14), {"all": AND})
        body = then(mat(C("d8dcd8"), 0.03, vgrad=0.15), only(("east", "west"), lambda f, k: f.rect(2, 2, f.w - 4, 2, C("2e8e8a"))))
        b.el((2, 6, 4), (14, 12, 12), body)                                                  # 롤러 몸통
        rol = lambda f, k: [f.px(x, y, mul(C("b8bec4"), 1.2 if (y % 2) else 0.85)) for x in range(f.w) for y in range(f.h)]
        b.el((2.5, 12, 6), (13.5, 13.5, 8), rol); b.el((2.5, 12, 8.4), (13.5, 13.5, 10.4), rol)   # 위 롤러 2개
        b.el((0.5, 8, 7), (2, 9.5, 9), mat(C("3a3e44"))); b.el((0, 9.5, 7.5), (1, 14, 8.5), mat(C("2a2c30")))   # 손잡이
        tray = mat(C("c8a060"), 0.06)
        b.el((3, 6, 0.5), (13, 6.6, 4), tray)                                                # 앞 받침 (나무)
        for x in range(4, 13, 2): b.el((x, 6.6, 0.8), (x + 0.6, 6.9, 4), mat(C("f2e6b8")))   # 면 가닥
        led_el(b, (12, 3, 1.85), (13, 4, 2), on)
        term(b, 8, 3, 14.6, True); b.particle = "create:block/andesite_casing"; return b

    @model
    def ice_maker(on):
        b = B("ice_maker_on" if on else "ice_maker")
        b.el((1, 0, 1), (15, 14, 15), {"all": COP, "north": then(mat(C("e0e8f0"), 0.03), lambda f, k: f.rect(1, f.h - 3, f.w - 2, 2, C("2a2c30")))})
        b.el((3, 4, 0.5), (13, 11, 1), {"all": mat(C("8a9298")), "north": lambda f, k: (f.fill(C("1a2a3a")), [f.rect(x, y, 2, 2, C("c8f0ff")) for x in range(1, f.w - 2, 3) for y in range(1, f.h - 2, 3)])})   # 얼음 칸 창
        b.el((12, 11.5, 0.6), (13.5, 13, 1), mat(LED_B if on else C("1e2e3a")), glow=on)
        b.el((0.5, 14, 0.5), (15.5, 15, 15.5), mat(C("c8ccd0")))
        b.el((4, 15, 4), (12, 15.8, 12), then(mat(C("3a3e44")), lambda f, k: [f.rect(1, y, f.w - 2, 1, C("1a1b1e")) for y in range(1, f.h - 1, 2)]))
        term(b, 8, 3, 15.6, True); b.particle = "create:block/copper_casing"; return b

    @model
    def compost_press(on):
        b = B("compost_press_on" if on else "compost_press")
        b.el((1, 0, 1), (15, 10, 15), {"all": mat(C("4a6a34"), 0.06, grime=0.3), "north": then(mat(C("4a6a34"), 0.05), lambda f, k: f.rect(2, 2, f.w - 4, 4, C("2a2c30")))})
        b.el((0.5, 10, 0.5), (15.5, 11, 15.5), mat(C("3a3e44")))
        for x in (1.5, 12.5): b.el((x, 11, 6), (x + 2, 16, 10), {"all": AND})
        b.el((1.5, 14.5, 5.5), (14.5, 16, 10.5), {"all": AND})
        b.el((4, 12, 4), (12, 13.5, 12), mat(C("6a6e72"), 0.04))                               # 누르개
        b.el((3, 11, 3), (13, 11.6, 13), {"all": mat(C("3a3e44")), "up": lambda f, k: [f.px(x, y, C("5a4a2a") if hn(x, y, 9) > 0 else C("3a5a24")) for x in range(f.w) for y in range(f.h)]})   # 퇴비
        led_el(b, (12, 7, 0.85), (13, 8, 1), on)
        term(b, 8, 3, 15.6, True); b.particle = "create:block/andesite_casing"; return b

    # ═══════════════ 전기 10종 (+ 수신기 · 셔터 판)
    @model
    def electric_pump(on):
        b = B("electric_pump_on" if on else "electric_pump")
        body = then(mat(C("2a5ab8"), 0.04, vgrad=0.15), only(("east", "west"), lambda f, k: [f.rect(1, y, f.w - 2, 1, mul(C("2a5ab8"), 0.7)) for y in range(1, f.h - 1, 2)]))
        rounded(b, 3, 2, 3, 13, 13, 13, body, r=1.5)                                          # 펌프 모터 (파랑)
        b.el((2, 0, 2), (14, 2, 14), then(mat(DARK), bolts()))
        flange = mat(C("8a9298"), 0.03)
        b.el((4, 4, 0), (12, 12, 3), flange); b.el((5, 5, -0.2), (11, 11, 0), mat(C("1a1b1e")))  # 앞 (내보냄)
        b.el((4, 4, 13), (12, 12, 16), flange); b.el((5, 5, 16), (11, 11, 16.2), mat(C("1a1b1e")))   # 뒤 (빨아들임)
        def arrow(f, k):
            mat(C("e8e8e0"), bevel=False)(f, k)
            cx = f.w // 2
            for y in range(1, f.h - 1): f.px(cx, y, C("2a2c30"))
            f.px(cx - 1, 2, C("2a2c30")); f.px(cx + 1, 2, C("2a2c30"))
        b.el((6, 13, 5), (10, 13.4, 11), arrow)                                               # 흐름 방향 (앞으로)
        term(b, 8, 14.6, 8, True, "U"); return b

    @model
    def power_meter(on):
        b = B("power_meter_on" if on else "power_meter")
        def face(f, k):
            mat(C("3a3e44"), 0.03)(f, k); f.rect(0, 0, f.w, 1, EBLUE)
            f.rect(2, 2, f.w - 4, f.h - 5, C("0e1a14"))
            if on:
                for x in range(3, f.w - 3):
                    h = 1 + int(2.5 + 2 * math.sin(x * 0.9))
                    f.rect(x, f.h - 4 - h, 1, h, C("3aff8a"))
            f.rect(2, f.h - 2, 3, 1, C("d0342c")); f.rect(f.w - 5, f.h - 2, 3, 1, C("2c6ad8"))
        b.el((1, 0, 3), (15, 12, 13), {"all": then(mat(C("3a3e44"), 0.04), bolts()), "north": face}, glow=False)
        if on: b.el((3, 4, 2.9), (13, 10, 3), screen(True, C("3aff8a"), C("0e1a14")), glow=True)
        term(b, -0.5, 6, 8, True, "W"); term(b, 16.5, 6, 8, False, "E"); return b

    def antenna(b, red, on):
        b.el((3, 0, 3), (13, 8, 13), {"all": then(mat(C("3a3e44"), 0.04), bolts()), "north": eplate})
        b.el((7, 8, 7), (9, 14, 9), mat(STEEL, 0.03))
        for y in (10, 12.5): b.el((5.5, y, 7.6), (10.5, y + 0.6, 8.4), mat(C("c8ccd0")))           # 안테나 가지
        b.el((7.2, 14, 7.2), (8.8, 15.6, 8.8), mat(C("ff4a3a") if (on and red) else C("4ad8ff") if on else C("3a3e44")), glow=on)
        term(b, 8, 2.5, 15.6, red, "S")
