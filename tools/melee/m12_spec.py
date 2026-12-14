"""근접무기 12종 공용 표 (요구 #305) — 2단계 연구 시트 제안값 그대로 (사용자: 제안값 그대로).
cm: 전체 길이 · 쥐는 점(오른손) · 왼손(두 손) — 모델 m12_models.py 와 같은 값. 시간 = 틱(20 = 1초)."""
CM = 1 / 2.7
# id: (이름 ko, 이름 en, 설명 ko, 설명 en, 정렬, 두손, 전체cm, 쥐는cm, 왼손cm, 공격력, 왼쪽 쿨, 왼쪽 판정, 밀침, 오른쪽 배수, 오른쪽 쿨, 오른쪽 밀침, 오른쪽 판정, 이동%, 내구도, 격자, 오른쪽 동작)
W = {
 'box_cutter': ('커터칼', 'Box Cutter', '똑딱똑딱 날을 밀어내는 커터칼. 짧지만 생각보다 깊게 벤다.', 'A snap-off utility knife. Short, but it cuts deeper than you would think.',
                30, False, 24.4, 6.0, None, 4.65, 8, ('cone', 2.5, 70), 0.1, 1.4, 18, 0.2, ('ray', 2.5, 0), 0, 80, (1, 1), 'thrust'),
 'sashimi': ('사시미', 'Sashimi Knife', '회를 뜨던 길고 얇은 외날 칼. 한 번에 길게 당겨 벤다.', 'A long, thin single-bevel slicing knife. Made to cut in one long pull.',
             31, False, 42.4, 7.0, None, 4.7, 10, ('cone', 3.2, 70), 0.1, 1.6, 24, 0.2, ('ray', 3.5, 0), 0, 120, (1, 2), 'thrust'),
 'cleaver': ('중식도', 'Chinese Cleaver', '넓고 묵직한 중식 주방 칼. 내려찍으면 뼈도 끊는다.', 'A broad, heavy kitchen cleaver. Bring it down hard and it goes through bone.',
             32, False, 33.0, 5.5, None, 5.3, 13, ('cone', 3.0, 90), 0.2, 1.6, 30, 0.3, ('cone', 3.0, 40), 0, 220, (1, 2), 'overhead'),
 'machete': ('마체테', 'Machete', '덤불 대신 다른 것을 베어 온 마체테. 칠은 벗겨졌어도 날은 살아 있다.', 'It has cut more than brush. The paint is worn, the edge is not.',
             33, False, 61.0, 7.0, None, 5.6, 14, ('cone', 3.6, 120), 0.2, 1.5, 30, 0.3, ('cone', 3.6, 45), -2, 250, (1, 3), 'overhead'),
 'claw_hammer': ('장도리', 'Claw Hammer', '못을 박고 뽑던 망치. 이제는 다른 것을 박는다.', 'Made for driving and pulling nails. Now it drives other things.',
                 34, False, 33.0, 6.0, None, 5.0, 13, ('cone', 3.0, 80), 0.35, 1.5, 28, 0.4, ('cone', 3.0, 40), 0, 300, (1, 2), 'claw'),
 'pipe_wrench': ('파이프렌치', 'Pipe Wrench', '배관공의 주철 렌치. 무겁고 절대 부러지지 않는다.', "A plumber's cast-iron wrench. Heavy, and it will never break.",
                 35, False, 46.0, 8.0, None, 5.6, 17, ('cone', 3.2, 90), 0.45, 1.5, 34, 0.6, ('cone', 3.2, 40), -4, 400, (1, 2), 'overhead'),
 'frying_pan': ('프라이팬', 'Frying Pan', '요리에도 쓰고 머리에도 쓴다. 맞으면 쾅 소리가 난다.', 'For cooking, and for heads. It rings when it connects.',
                36, False, 48.0, 6.0, None, 4.9, 15, ('cone', 3.2, 100), 0.6, 1.5, 30, 0.8, ('cone', 3.2, 50), -2, 300, (2, 3), 'overhead'),
 'sledgehammer': ('오함마', 'Sledgehammer', '8파운드 쇠머리. 느리지만 한 번 제대로 내리치면 끝난다.', 'Eight pounds of steel. Slow, but one clean overhead swing ends it.',
                  37, True, 93.0, 8.0, 30.0, 7.0, 30, ('cone', 3.6, 100), 0.8, 1.6, 46, 1.0, ('cone', 3.6, 40), -12, 500, (2, 5), 'overhead'),
 'boxing_gloves': ('권투 글러브', 'Boxing Gloves', '양손에 끼는 16온스 글러브. 죽이기보다 밀어내기에 좋다.', '16 oz gloves for both hands. Better at pushing things away than killing them.',
                   38, False, 35.6, 22.0, None, 3.0, 7, ('cone', 2.5, 60), 0.7, 1.6, 18, 1.2, ('cone', 2.5, 45), 0, 500, (2, 2), 'hook'),
 'sickle': ('왜낫', 'Sickle', '풀을 베던 얇은 낫. 안쪽 날로 걸어 당긴다.', 'A thin grass sickle. Hook with the inner edge and pull.',
            39, False, 34.0, 7.0, None, 4.8, 11, ('cone', 3.0, 120), 0.1, 1.5, 26, -0.3, ('cone', 3.0, 50), 0, 150, (1, 2), 'pull'),
 'pitchfork': ('쇠스랑', 'Pitchfork', '갈퀴 네 개짜리 쇠스랑. 멀리서 찔러 밀어낸다.', 'A four-tined fork. Keep them at the end of it.',
               40, True, 158.0, 30.0, 75.0, 5.4, 18, ('ray', 4.5, 1), 0.4, 1.5, 32, 1.0, ('ray', 4.5, 1), -8, 220, (2, 6), 'thrust'),
 'wood_spear': ('나무 창', 'Wooden Spear', '곧은 나무를 깎아 끝을 불에 그을린 창. 오른쪽을 누르고 있다 놓으면 던진다.', 'A straight pole, sharpened and fire-hardened. Hold right click, release to throw.',
                41, True, 179.5, 77.0, 55.0, 4.8, 15, ('ray', 4.5, 0), 0.3, 1.5, 24, 0.5, ('ray', 4.5, 0), -5, 60, (1, 6), 'throw'),
}
KEYS = ('ko', 'en', 'dko', 'den', 'sort', 'two', 'L', 'grip', 'left', 'D', 'cd', 'lhit', 'kb', 'R', 'rcd', 'rkb', 'rhit', 'mv', 'dur', 'grid', 'rstyle')
def get(i): return dict(zip(KEYS, W[i]))
def delay(cd, right=False): return max(3, round(cd * (0.36 if right else 0.38)))
