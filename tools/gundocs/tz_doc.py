"""TaCZ 기본 총기 팩 원거리 무기 70종 — 수집 데이터(collect.json) → 잠식 원거리무기 데이터 · 모델링 · 3면도 · 데이터 프롬프트 문서 (요구 #296).
  python3 -I tz_doc.py <collect.json> <출력 md>
요약하지 않고 원작 수치를 전부 표로 적음. 원작 모델 · 텍스처 · 동작 · 소리는 복사하지 않음 (CC BY-NC-ND 4.0)."""
import sys, json, math, re, collections

CJ, OUT = sys.argv[1:3]
D = json.load(open(CJ)); G = D['guns']; AM = D['ammo']; INFO = D['info']
CAT = [('pistol', '권총'), ('smg', '기관단총'), ('rifle', '소총 (돌격 · 전투)'), ('dmr', '지정사수 소총'), ('sniper', '저격소총'),
       ('shotgun', '산탄총'), ('mg', '기관총'), ('rpg', '발사기 (로켓 · 유탄)')]
CATKO = dict(CAT)
L = []
def w(*a): L.extend(a)

def f(v):
    if isinstance(v, float):
        s = f'{v:.4f}'.rstrip('0').rstrip('.'); return s if s not in ('-0', '') else '0'
    if v is None: return '—'
    if isinstance(v, (list, dict)): return '`' + json.dumps(v, ensure_ascii=False).replace('|', '\\|') + '`'
    return str(v).replace('|', '\\|')
def js(v): return json.dumps(v, ensure_ascii=False)
def cm(u): return f'{u * 2:.1f}'
def esc(s): return str(s).replace('|', '\\|').replace('\n', ' ')
def cj(o, ind=0):
    """줄 수를 줄인 json: 짧은 묶음(≤110자)은 한 줄."""
    one = json.dumps(o, ensure_ascii=False)
    if len(one) + ind <= 110 or not isinstance(o, (dict, list)) or not o: return one
    sp = '  ' * (ind // 2 + 1); end = '  ' * (ind // 2)
    if isinstance(o, dict):
        return '{\n' + ',\n'.join(f'{sp}{json.dumps(k, ensure_ascii=False)}: {cj(v, ind + 2)}' for k, v in o.items()) + '\n' + end + '}'
    return '[\n' + ',\n'.join(f'{sp}{cj(v, ind + 2)}' for v in o) + '\n' + end + ']'
def rid(x): return x.split(':', 1)[1] if isinstance(x, str) and ':' in x else x

# ── 감염 인간 기준 계산 (요구 #287 · 근접과 같은 표)
HP, ARM, HEAD, THX = 26, 2, 9.1, 18.2
def post(dmg, ai):
    a = dmg * ai; b = dmg * (1 - ai); fr = max(ARM * 0.2, ARM - b / 2)
    return a + b * (1 - fr / 25)
def hits(need, per): return '—' if per <= 0 else str(math.ceil(need / per - 1e-9))

# ── 뜻 풀이 (원작 json 의 중국어 주석 번역 + 코드 동작)
DATA_KEYS = [
    ('ammo', '쓰는 탄약 id (TaCZ 탄약 아이템)'),
    ('ammo_amount', '탄창 장탄수 (기본 탄창)'),
    ('extended_mag_ammo_amount', '확장 탄창 1 · 2 · 3 단계 장탄수 (extended_mag 부착물)'),
    ('allow_ammo_unload', '단축키로 탄 빼기 허용. 안 적으면: 스크립트 없으면 켬 / 스크립트가 unload_ammo 를 안 내보내면 끔'),
    ('bolt', '노리쇠 방식: open_bolt(열린 노리쇠 · 약실에 탄 없음 → 장탄수 그대로) · closed_bolt(닫힌 노리쇠 · 약실 +1) · manual_action(수동 장전: 볼트 · 펌프 · 레버)'),
    ('bolt_action_time', '수동 장전(manual_action) 한 번의 시간, 초'),
    ('rpm', '분당 발사 수 (최대 1200 권장)'),
    ('script / script_param', '총 동작 논리 lua (data/<ns>/scripts) 와 그 값. xmag_reload_logic = 확장 탄창 단계별 재장전 시간 표'),
    ('can_crawl', '엎드려 쏘기 허용'),
    ('can_slide', '비스듬히 쥐기 허용 (보기만)'),
    ('bullet.life', '탄이 날아가는 수명, 초'),
    ('bullet.bullet_amount', '한 번 쏠 때 나가는 탄알 수 (산탄). 피해는 damage / bullet_amount 씩 나눠 들어감. 탄약은 1발만 줄어듦'),
    ('bullet.damage', '피해 (산탄이면 모든 알 합계)'),
    ('bullet.tracer_count_interval', '예광탄 간격 (0 = 매 발 예광, 항목 없음 = 예광 없음)'),
    ('bullet.extra_damage.armor_ignore', '방어구 무시 비율 (0 ~ 1)'),
    ('bullet.extra_damage.head_shot_multiplier', '머리 맞힘 배수'),
    ('bullet.extra_damage.damage_adjust', '거리 → 피해 계단 함수. 마지막은 "infinite" 를 꼭 적음 (빼면 그 거리 너머 피해 0)'),
    ('bullet.speed', '탄속 m/s. 게임 안에서는 전체 탄속이 ×2 라 실제는 이 값의 2배'),
    ('bullet.gravity', '중력 (탄 낙차)'),
    ('bullet.knockback', '밀쳐내기'),
    ('bullet.friction', '공기 저항 (감속)'),
    ('bullet.ignite / ignite_entity_time', '불붙이기 {entity, block} · 실체 불 지속 초 (기본 2)'),
    ('bullet.pierce', '관통 수 (몇 마리까지 뚫음)'),
    ('bullet.explosion', '폭발 {explode, delay(초), radius(칸), damage, knockback, destroy_block}. 서버 설정도 켜져야 넉백 · 블록 파괴'),
    ('fire_sound', '사격 소리 전파 거리 배수 {fire_multiplier, silence_multiplier(소음기)}'),
    ('reload.type', 'magazine(탄창) · manual(한 발씩) · fuel(아이템 하나로 가득) · inventory(가방에서 바로 꺼내 씀, 재장전 없음)'),
    ('reload.infinite', '무한 예비탄 (inventory 와 같이 못 씀)'),
    ('reload.feed {empty, tactical}', '이 시각(초)에 서버가 탄 수를 채움 (빈 탄창 / 남은 탄)'),
    ('reload.cooldown {empty, tactical}', '이 시각(초)이 지나야 다시 쏘기 · 살펴보기 가능'),
    ('heat', '과열 {max, per_shot, cooling_multiplier(t초에 식는 양 = 배수 × t²), cooling_delay(ms), over_heat_time(ms), min/max_inaccuracy, min/max_rpm_mod}'),
    ('charging', '모아 쏘기 {semi/auto: type(auto · hold · delay), increase_per_tick, decrease_per_tick, decrease_on_fire, max_charge, fire_threshold}'),
    ('draw_time', '꺼내기 시간, 초 (끝나야 사격 · 살펴보기 가능)'),
    ('put_away_time', '넣기 시간, 초'),
    ('aim_time', '조준 들어가는 시간, 초'),
    ('sprint_time', '달리기 → 사격 자세 복귀 시간, 초'),
    ('weight', '무게 kg. 기본 −1.5 % 이동속도/kg (서버 설정), MULTIPLY_BASE 수식자'),
    ('movement_speed {base, aim, reload}', '추가 이동속도 보정 (MULTIPLY_TOTAL). 여러 상황이 겹치면 마지막 것만'),
    ('fire_mode', '사격 모드 목록: auto(연발) · semi(단발) · burst(점사)'),
    ('fire_mode_adjust', '모드별 더하기 보정 {auto/semi/burst: damage, rpm, speed, knockback, armor_ignore, head_shot_multiplier, aim_inaccuracy, other_inaccuracy}'),
    ('burst_data', '점사 {continuous_shoot(누르고 있으면 계속), count(발 수), bpm(점사 안 속도), min_interval(점사 사이 초)}'),
    ('crawl_recoil_multiplier', '엎드렸을 때 반동 배수'),
    ('recoil.pitch / yaw', '반동 곡선: [{time(초), value[최소, 최대]}] — 위(pitch) · 좌우(yaw) 도(°)'),
    ('recoil_push', '쏜 사람을 미는 힘 {ground/air/sneak/crawl_strength, per_projectile, projectile_multiplier}'),
    ('hurt_bob_tweak_multiplier', '맞았을 때 화면 흔들림 배수 (1 = 바닐라, 기본 0.05)'),
    ('inaccuracy {stand, move, sneak, lie, aim}', '탄 퍼짐(°): 서서 · 움직이며 · 웅크려 · 엎드려 · 조준'),
    ('melee', '개머리 · 총검 근접 {distance, cooldown, default{animation_type(melee_push = 개머리 없음 / melee_stock), distance, range_angle, cooldown, damage, knockback, prep(앞 동작 초)}}'),
    ('allow_attachment_types', '열린 부착물 칸: scope · stock · muzzle · grip · laser · extended_mag'),
    ('builtin_attachments', '원작 순정 부품 후보 {칸: {attachments[], default_attached}} — 새로 만든 총에 미리 달린 가상 부품(떼어도 안 돌려 줌)'),
    ('exclusive_attachments', '이 총에만 특정 부착물 수치를 바꿈 {부착물 id: 부착물 data 와 같은 구조}'),
    ('force_aim_exit_on_reload', '재장전하면 조준 풀기'),
]
DISP_KEYS = [
    ('model / texture', 'geo 모델 · UV 텍스처 (필수)'), ('lod {model, texture}', '멀리 있을 때 쓰는 저해상 모델'),
    ('hud / hud_empty', 'HUD 2D 그림 (빈 그림 없으면 hud 를 빨갛게)'), ('slot', '가방 칸 아이콘'),
    ('ammo_count_style', 'normal(실제 수) · percent'), ('damage_style', '툴팁 피해 표시: total · per_projectile'),
    ('animation', '1인칭 동작 파일 (animations/<이름>.animation.json)'), ('state_machine / state_machine_param', '1인칭 상태 기계 lua (assets/<ns>/scripts)'),
    ('use_default_animation', '빠진 동작을 rifle · pistol 기본 동작에서 복사'), ('third_person_animation', '3인칭 자세 (코드 고정: default · minigun …)'),
    ('player_animator_3rd', '3인칭 Player Animator 동작 (모드 있을 때)'), ('show_crosshair', '조준해도 조준선 보임'),
    ('transform.scale {thirdperson, ground, fixed}', '보기별 크기 (회전 · 위치는 모델 positioning 뼈)'),
    ('muzzle_flash', '총구 불꽃 {type(renew · default), texture, scale, smoke_scale, initial_speed_scale(연기 초속 = 6 × 값), smoke_particle_count(기본 15), smoke_directions, smoke_spread_angle}'),
    ('iron_zoom', '가늠자 확대 배수 (기본 1.2)'), ('model_fov / zoom_model_fov', '손 모델 시야각 / 조준 때'),
    ('ads_preset', '조준 연출 프리셋'), ('shell', '탄피 튀기 {initial_velocity, random_velocity, acceleration, angular_velocity, living_time(초)} (없으면 안 튐)'),
    ('ammo', '탄 연출 덮어쓰기 {tracer_color, enable_bullet_hole, hit_surface_particles, particle}'),
    ('sounds', '소리 키 → 소리 id (tacz_sounds 폴더 먼저, 없으면 같은 id 소리 이벤트). {id, volume, pitch, *_random_range} 로도 씀'),
    ('offhand_show', '보조 손 표시 {pos, rotate, scale} (기본 [-2,20,3.5] · [0,0,-30] · 0.6)'), ('hotbar_show', '단축칸별 등에 메는 표시 {"0".."8": {pos, rotate, scale}}'),
    ('text_show', '모델 위 글자 {뼈 이름: {scale, align, shadow, color, light, text}} — 잠식은 글자 금지라 안 씀'),
    ('controllable', '게임패드 진동 {semi/auto/burst: low_frequency, high_frequency, time(ms)}'), ('laser / 3rd_fixed_hand', '레이저 · 3인칭 손 고정 (원작 일부)'),
]
ANIM_KO = {
    'static_idle': '정지 기본 자세 — 손 · 총 위치 기준 (다른 동작이 여기서 시작)', 'draw': '꺼내기', 'put_away': '넣기', 'shoot': '사격 (덧입힘: 반동 · 노리쇠)',
    'reload_tactical': '탄이 남았을 때 재장전', 'reload_empty': '빈 탄창 재장전 (노리쇠 당김 · 멈치 누름 포함)', 'inspect': '살펴보기', 'inspect_empty': '빈 상태 살펴보기',
    'static_bolt_caught': '빈 상태 노리쇠 후퇴 고정 자세', 'switch_auto': '조정간 → 연발', 'switch_semi': '조정간 → 단발', 'switch_burst': '조정간 → 점사',
    'static_auto': '조정간 연발 위치 고정', 'static_semi': '조정간 단발 위치 고정', 'static_burst': '조정간 점사 위치 고정', 'bolt': '수동 장전 (볼트 · 펌프 · 레버 한 번)',
    'reload_intro': '한 발씩 넣기 — 시작', 'reload_loop': '한 발씩 넣기 — 한 발 (반복)', 'reload_end': '한 발씩 넣기 — 끝', 'reload_intro_empty': '빈 상태 한 발씩 넣기 시작',
    'shoot_last': '마지막 발 (슬라이드 · 노리쇠 멈춤)', 'static_VG': '수직 앞손잡이 단 왼손 자세', 'static_AFG': '각진 앞손잡이 단 왼손 자세',
    'crawl_start': '엎드리기 시작', 'crawl': '엎드려 기기', 'crawl_end': '엎드리기 끝', 'crawl_bipod': '양각대 펴고 엎드림', 'crawl_bipod_end': '양각대 접기',
    'crawl_handdown': '엎드려 손 내림', 'crawl_handup': '엎드려 손 올림', 'charge_in': '모아 쏘기 시작', 'charge_out': '모아 쏘기 끝', 'static_ammo_display': '탄 표시 고정',
    'spin': '총열 돌기 (미니건)', 'over_heat': '과열', 'aim_start': '조준 시작', 'aim': '조준 유지', 'aim_end': '조준 끝', 'cylinder_out': '실린더 열기', 'cock': '공이치기 젖히기',
    'cocked_shoot': '공이치기 젖힌 뒤 사격', 'melee_push': '개머리/몸통 밀치기', 'run': '달리기', 'run_start': '달리기 시작', 'run_hold': '달리기 유지', 'put_down': '내려놓기',
}
def anim_ko(n):
    if n in ANIM_KO: return ANIM_KO[n]
    m = re.match(r'(reload_tactical|reload_empty|inspect_empty|inspect)_xmag_?(\d*)$', n)
    if m: return f"{ANIM_KO[m.group(1)]} — 확장 탄창{(' ' + m.group(2) + '단계') if m.group(2) else ''}"
    for k in sorted(ANIM_KO, key=len, reverse=True):
        if n.startswith(k): return ANIM_KO[k] + ' (변형: ' + n[len(k):].strip('_') + ')'
    return '원작 고유 동작'
SND_KO = {'shoot': '1인칭 사격', 'shoot_3p': '3인칭(남이 듣는) 사격', 'silence': '소음기 사격', 'silence_3p': '소음기 3인칭', 'draw': '꺼내기', 'put_away': '넣기',
          'reload_empty': '빈 탄창 재장전', 'reload_tactical': '남은 탄 재장전', 'inspect': '살펴보기', 'inspect_empty': '빈 상태 살펴보기', 'dry_fire': '빈 총 격발',
          'fire_select': '조정간', 'head_hit': '머리 맞힘', 'flesh_hit': '몸 맞힘', 'kill': '처치', 'melee_bayonet': '총검', 'melee_push': '밀치기', 'melee_stock': '개머리 치기', 'bolt': '수동 장전'}
POS_BONES = [('root', '모델 기준 (오른손 손잡이 근처)'), ('righthand', '오른팔 붙는 점'), ('lefthand', '왼팔 붙는 점'), ('muzzle_pos', '총구 (불꽃 · 소음기 · 탄 시작)'),
             ('scope_pos', '조준경 다는 점'), ('stock_pos', '개머리 다는 점'), ('shell', '탄피 나오는 점'), ('camera', '카메라 흔들림 뼈'),
             ('idle_view', '평소 1인칭 눈 위치'), ('iron_view', '가늠자 조준 눈 위치'), ('refit_view', '개조 화면 카메라'),
             ('thirdperson_hand', '3인칭 손에 쥔 위치'), ('ground', '땅에 떨어진 모습'), ('fixed', '액자 · 진열 모습')]

# ── 부위 묶기 (round1..round12 → round# ×12)
def merge_parts(parts):
    out = collections.OrderedDict()
    for name, lo, hi, nc in parts:
        m = re.match(r'(.*) \((.*)\)$', name); ko, bn = (m.group(1), m.group(2)) if m else (name, '')
        key = (ko, re.sub(r'\d+', '#', bn))
        if key in out:
            o = out[key]; o['lo'] = [min(a, b) for a, b in zip(o['lo'], lo)]; o['hi'] = [max(a, b) for a, b in zip(o['hi'], hi)]; o['n'] += 1; o['c'] += nc; o['bones'].append(bn)
        else: out[key] = {'ko': ko, 'bn': bn, 'lo': list(lo), 'hi': list(hi), 'n': 1, 'c': nc, 'bones': [bn]}
    r = list(out.values()); r.sort(key=lambda o: o['lo'][2]); return r
def part_name(o): return f"{o['ko']} (`{o['bones'][0]}`{' 외 ' + str(o['n'] - 1) + '개' if o['n'] > 1 else ''})"

def ammo_name(aid):
    a = AM.get(rid(aid)); n = (a or {}).get('name', {}).get('ko_kr', '') if a else ''
    return re.sub(r'§.', '', n) or aid

def ordered():
    for cat, ko in CAT:
        ids = sorted([k for k, g in G.items() if g['index'].get('type') == cat], key=lambda k: (G[k]['index'].get('sort', 99), k))
        yield cat, ko, ids

# ════════════════════════════════════════════════════ 머리
N_ALL = len(G)
w(f'# 잠식 원거리 무기 — TaCZ 기본 총기 {N_ALL}종 데이터 수집 · 모델링 / 3면도 / 데이터 프롬프트', '',
  '- 작성: 2026-12-06 (요구 #296)',
  '- 목적: 원거리 무기를 만들 때 이 문서 하나만 보고 모델링 → 3면도 → 데이터를 진행할 수 있게, TaCZ 기본 총기 팩의 **원거리 무기 전부**의 수치를 줄이지 않고 그대로 적음. 총마다 ① 수집 데이터(원작 그대로) ② 모델링 프롬프트 ③ 3면도 프롬프트 ④ 데이터 프롬프트.',
  '- 같이 보는 그림 (encroach-build 폴더, 종류별 한 장 · 같은 장은 같은 축척):',
  *[f'  - `원거리_참고3면도_{c}.png` — {k} {len(i)}종' for c, k, i in ordered()],
  '- 분석 도구 (다시 뽑을 때, TaCZ jar 를 새 빈 폴더에 풀고):',
  '  - `tools/gundocs/tz_collect.py <팩 폴더> <collect.json>` — 데이터 · 표시 · 모델 치수 · 부위 · 색 · 동작 · 소리 · 제작법 · 부착물 전부',
  '  - `tools/gundocs/tz_sheets.py <팩 폴더> <collect.json> <출력 폴더>` — 종류별 참고 3면도',
  '  - `tools/gundocs/tz_doc.py <collect.json> <이 문서>` — 이 문서',
  '- 단위: 모델 1 단위 = 1/16 블록. **TaCZ 1 단위 ≈ 0.5 cm** (표의 cm = 단위 × 2). 좌표 −z = 총구 쪽(앞), +y = 위, +x = 총의 왼쪽.',
  '- 시간: 초. 각도: 도(°). 피해: 하트 반 칸 = 1.', '', '---', '')

# ════════════════════════════════════════════════════ §0
w('## 0. 출처 · 라이선스 판단 (먼저 읽을 것)', '',
  '| 항목 | 내용 |', '|---|---|',
  f"| 원작 | TaCZ (Timeless and Classics Zero) NeoForge 1.21.1 판 1.2.0-hotfix (`libs/tacz-neoforge-1_21_1-1_2_0-hotfix.jar`) 안의 기본 총기 팩 **tacz_default_gun {INFO.get('version')}** (만든 곳 {', '.join(INFO.get('authors', []))}, {INFO.get('date')}, {INFO.get('url')}) |",
  f"| 범위 | 원거리 무기(index/guns) **{N_ALL}종 전부** + 탄약 {len(AM)}종. 종류: " + ' · '.join(f'{k} {len(i)}' for c, k, i in ordered()) + ' |',
  '| 모드 코드 | neoforge.mods.toml 라이선스 "GPL3 / CC BY-NC-ND 4.0" — 코드(데이터 형식 · 규칙)는 GPL-3.0 |',
  f"| **기본 총기 팩 (모델 · 텍스처 · 동작 · 소리 · lua)** | gunpack 정보의 라이선스 **{INFO.get('license')}** = 출처 표시 · 비영리 · **변경 금지(ND)**. 따라서 원작 geo 큐브 · 텍스처 그림 · 애니메이션 키프레임 · 소리 · lua 를 **잠식에 복사하거나 고쳐서(변형) 넣지 않음** |",
  '| 참고만 하는 것 | ① 크기 · 비율 · 부위 구성(실존 총의 일반 모양), ② 게임 수치(피해 · rpm · 반동 · 시간 — 수치 · 규칙은 직접 정해 쓰면 됨), ③ 데이터 형식(GPL 코드가 정의) |',
  '| id 로 **가리키기**는 됨 | TaCZ 가 깔려 있으면 기본 팩도 항상 같이 있음 → 잠식 총 데이터에서 `tacz:556x45` 같은 **탄약**, `tacz:xmag_reload_logic` 같은 **스크립트**, `tacz:default_state_machine_v2` 같은 **상태 기계**, `use_default_animation: rifle` 같은 **기본 동작**을 id 로 지정해 쓰는 것은 복사가 아님 (파일을 잠식에 넣지 않음) |',
  '| 소리 | 원작 소리를 잠식 팩에 넣으려면 **고치지 않은 그대로 + 출처 표기 + 비영리**일 때만 (ND 는 원본 그대로 재배포는 허용). 자르기 · 섞기 · 속도 바꾸기는 변형이라 안 됨 → 잠식 자체 소리 또는 다른 허용 소리. 가장 안전한 건 `tacz:<총>/<파일>` 처럼 **id 로 가리키기** |',
  '| 이름 · 상표 | 원작은 실존 총 이름(상표 포함). **잠식 무기에는 실존 상표 · 문구 · 로고를 넣지 않음** — 이름은 지어 짓고(예: 철관 카빈, PK9), 모델 위 글자(text_show · 각인)도 넣지 않음 |',
  '| 표기 | 잠식 원거리 무기 README · 누적학습 문서에 "TaCZ 기본 총기 팩 수치 · 비율 참고, 모델 · 텍스처 · 동작 · 소리는 잠식 자체 제작" 이라고 적음. 참고 3면도 그림은 공부용(모드에 넣지 않음) |',
  '', '---', '')

# ════════════════════════════════════════════════════ §1
w('## 1. 공통 — TaCZ 총기 시스템 형식 (잠식 총기 팩 encroach_gun 도 이 형식)', '')
w('### 1-1. 파일 위치 (원작 → 잠식 팩에 같은 구조로)', '',
  '| 역할 | 원작 경로 (custom/tacz_default_gun/…) | 잠식 경로 (src/main/resources/assets/encroach/custom/encroach_gun/…) |', '|---|---|---|',
  '| 색인 (이름 · 종류 · 정렬) | `data/tacz/index/guns/<id>.json` | `data/encroach_gun/index/guns/<id>.json` |',
  '| 데이터 (수치) | `data/tacz/data/guns/<id>_data.json` | `data/encroach_gun/data/guns/<id>_data.json` |',
  '| 제작법 (총기 제작대) | `compat_1_21_1/data/tacz/recipe/gun/<id>.json` (1.21.1 판) · `data/tacz/recipes/gun/<id>.json` | 잠식은 지금까지 제작법 없음(전리품). 넣을 때 같은 구조 |',
  '| 부착물 허용 태그 | `data/tacz/tacz_tags/attachments/allow_attachments/<id>.json` | `data/encroach_gun/tacz_tags/attachments/allow_attachments/<id>.json` (없음 = `[]`) |',
  '| 논리 스크립트 | `data/tacz/scripts/<이름>.lua` | 원작 id 지정(가리키기) 또는 잠식 lua 새로 |',
  '| 표시 | `assets/tacz/display/guns/<id>_display.json` | `assets/encroach_gun/display/guns/<id>_display.json` |',
  '| 모델 | `assets/tacz/geo_models/gun/<id>_geo.json` | `assets/encroach_gun/geo_models/gun/<id>_geo.json` |',
  '| 저해상 모델 | `assets/tacz/geo_models/gun/lod/<id>.json` | `…/geo_models/gun/lod/<id>.json` |',
  '| 텍스처 | `assets/tacz/textures/gun/uv/<id>.png` · `lod/<id>.png` · `hud/<id>.png` · `slot/<id>.png` | 같은 구조 (잠식 자체 그림) |',
  '| 1인칭 동작 | `assets/tacz/animations/<id>.animation.json` | `assets/encroach_gun/animations/<id>.animation.json` |',
  '| 상태 기계 | `assets/tacz/scripts/<id>_state_machine.lua` | 원작 id 지정 또는 잠식 lua |',
  '| 3인칭 (Player Animator) | `assets/tacz/player_animator/*.player_animation.json` | 잠식은 GunAnim(3인칭) 코드로 덮어씀 |',
  '| 소리 | `assets/tacz/tacz_sounds/<id>/<파일>.ogg` → `"tacz:<id>/<파일>"` | `assets/encroach_gun/tacz_sounds/<id>/*.ogg` → `"encroach_gun:<id>/<파일>"` |',
  '| 이름 · 설명 | `assets/tacz/lang/*.json`: `tacz.gun.<id>.name` / `.desc` | 잠식 팩 lang: `encroach_gun.gun.<id>.name` / `.desc` |',
  '| 탄약 | `data/tacz/index/ammo/<id>.json` · `assets/tacz/display/ammo/<id>_display.json` | 원작 탄약 id 그대로 지정 가능 (잠식 고유 탄만 새로) |', '')
w('### 1-2. 색인 (index) 항목', '', '| 항목 | 뜻 |', '|---|---|',
  '| `name` | 이름 번역 키 |', '| `display` | 표시 파일 id (`<ns>:<id>_display`) |', '| `data` | 데이터 파일 id (`<ns>:<id>_data`) |', '| `tooltip` | 설명 번역 키 |',
  '| `type` | 창작 탭 분류: pistol · smg · rifle · dmr · sniper · shotgun · mg · rpg. **잠식 TaczSize 기본 격자 크기도 이걸로 정함** (pistol 2×1 · smg 3×2 · rifle/shotgun 4×2 · dmr/sniper/mg/rpg 5×2) |',
  '| `item_type` | 총 논리 종류, 기본 `modern_kinetic`(현대 동력 총) |', '| `sort` | 창작 탭 순서 (작을수록 앞) |', '')
w('### 1-3. 데이터 (data) 항목 — 원작 주석 번역', '', '| 항목 | 뜻 |', '|---|---|', *[f'| `{k}` | {v} |' for k, v in DATA_KEYS], '')
w('### 1-4. 표시 (display) 항목 — 원작 주석 번역', '', '| 항목 | 뜻 |', '|---|---|', *[f'| `{k}` | {v} |' for k, v in DISP_KEYS], '')

# 뼈 이름 빈도
bc = collections.Counter(b for g in G.values() for b in set(g['geo']['all_bones']))
w('### 1-5. 뼈 구조 — 원작 70종에서 자주 나오는 뼈 이름 (몇 종에 있나)', '',
  'TaCZ 는 이름으로 기능을 찾음. 아래 이름은 같은 뜻으로 그대로 씀 (잠식 누적학습 §2 뼈대 규칙과 같음).', '',
  '| 뼈 이름 | 종 수 | 쓰임 |', '|---|---|---|')
BONE_KO = {'root': '맨 위 (피벗 = 오른손 손잡이)', 'camera': '카메라 흔들림', 'positioning': '3인칭 · 땅 · 액자 위치 묶음', 'thirdperson_hand': '3인칭 손', 'ground': '땅',
           'fixed': '액자', 'constraint': '조준 때 총 고정 기준', 'righthand': '오른팔', 'righthand_pos': '오른손 닿는 점', 'lefthand': '왼팔', 'lefthand_pos': '왼손 닿는 점',
           'muzzle_flash': '총구 불꽃 위치', 'muzzle_pos': '총구', 'positioning2': '부착물 위치 묶음', 'mag_extended_1': '확장 탄창 1', 'mag_extended_2': '확장 탄창 2',
           'mag_extended_3': '확장 탄창 3', 'mag_standard': '기본 탄창', 'magazine': '탄창 (재장전 때 움직임)', 'bullet_in_mag': '탄창 안 맨 윗탄 (빈 탄창이면 숨김)',
           'bullet_in_barrel': '약실 탄 (빈 총이면 숨김)', 'additional_magazine': '재장전 때 손에 든 새 탄창', 'scope_pos': '조준경 자리', 'stock_pos': '개머리 자리',
           'shell': '탄피 나오는 점', 'views': '시점 묶음', 'idle_view': '평소 눈', 'iron_view': '가늠자 조준 눈', 'refit_view': '개조 화면', 'grip_pos': '앞손잡이 자리',
           'laser_pos': '레이저 자리', 'mag_and_bullet': '탄창 + 탄 묶음', 'bullet': '탄', 'gun_and_righthand': '총 몸통 + 오른손', 'mag_and_lefthand': '탄창 + 왼손 (재장전)',
           'iron_sight': '가늠자 · 가늠쇠 (조준경 달면 숨김 가능)', 'attachment_adapter': '부착물 받침', 'sight_illuminated': '야광 점 (빛남)', 'bolt': '노리쇠', 'slide': '슬라이드',
           'trigger': '방아쇠', 'hammer': '공이치기', 'handguard': '총열덮개', 'barrel': '총열', 'grip': '손잡이', 'stock': '개머리', 'refit_stock_view': '개조 화면 개머리 시점',
           'refit_grip_view': '개조 화면 손잡이 시점', 'refit_muzzle_view': '개조 화면 총구 시점', 'refit_scope_view': '개조 화면 조준경 시점', 'refit_mag_view': '개조 화면 탄창 시점',
           'refit_laser_view': '개조 화면 레이저 시점', 'oem_stock_light': '순정 개머리 (가벼움)', 'oem_stock_tactical': '순정 개머리 (전술)', 'oem_stock_heavy': '순정 개머리 (무거움)'}
for n, c in bc.most_common():
    if c < 8: break
    w(f'| `{n}` | {c} | {BONE_KO.get(n, "")} |')
w('')
ac = collections.Counter(a for g in G.values() for a in g.get('anims', {}))
w('### 1-6. 1인칭 동작 이름 — 몇 종이 가졌나', '', '`use_default_animation` (rifle/pistol) 이면 빠진 동작은 기본 동작에서 복사됨. 상태 기계가 이 이름으로 동작을 부름.', '',
  '| 동작 | 종 수 | 뜻 |', '|---|---|---|', *[f'| `{n}` | {c} | {anim_ko(n)} |' for n, c in ac.most_common() if c >= 2], '',
  '한 종만 가진 고유 동작: ' + ' · '.join(f'`{n}`' for n, c in sorted(ac.items()) if c == 1), '')
sc_ = collections.Counter(str(g['data'].get('script')) for g in G.values()); sm_ = collections.Counter(str(g['display'].get('state_machine')) for g in G.values())
w('### 1-7. 논리 스크립트 · 상태 기계', '', '| 데이터 `script` | 종 수 |', '|---|---|', *[f'| {"`" + k + "`" if k != "None" else "없음 (TaCZ 기본 논리)"} | {v} |' for k, v in sc_.most_common()], '',
  '| 표시 `state_machine` | 종 수 |', '|---|---|', *[f'| `{k}` | {v} |' for k, v in sm_.most_common()], '',
  '- `tacz:default_state_machine_v2` = 일반 탄창식 (꺼내기 · 사격 · 재장전 · 살펴보기 · 조정간). 총마다 lua 가 있는 건 고유 동작(확장 탄창 단계 · 앞손잡이 자세 · 엎드림 · 한 발씩 넣기 등) 때문.',
  '- 잠식에서 원작 동작 이름 규칙을 그대로 따르면 원작 상태 기계를 id 로 지정해 쓸 수 있음. 고유 동작이 없으면 `tacz:default_state_machine_v2`.', '')
skc = collections.Counter(k for g in G.values() for k in g['display'].get('sounds', {}))
w('### 1-8. 소리 키', '', '| 키 | 종 수 | 뜻 |', '|---|---|---|', *[f'| `{k}` | {v} | {SND_KO.get(k, "")} |' for k, v in skc.most_common()], '',
  '- dry_fire · fire_select · head_hit · flesh_hit · kill · melee_* 는 안 적어도 모드가 기본 소리를 붙임.',
  '- 재장전 · 살펴보기 세부 소리(탄창 빼기 · 넣기 · 노리쇠)는 **동작 파일의 sound_effects** 키프레임에서 부름 (총마다 표 "소리 파일" 참고).', '')
w('### 1-9. 잠식 피해 기준 — 감염 인간 (요구 #287 과 같은 기준)', '',
  f'- 감염 인간: 체력 {HP} · 방어 {ARM} · 부위 체력 머리 {HEAD} · 흉부 {THX}.',
  '- 방어 뒤 피해 = 방어 무시분 + 나머지 × (1 − max(0.4, 2 − 나머지/2) / 25). 나머지 = 피해 × (1 − armor_ignore). 머리는 피해 × head_shot_multiplier 를 먼저 곱함.',
  '- 산탄은 알 하나 = damage / bullet_amount 로 방어를 따로 받음 → 표의 "전탄 명중"은 모든 알이 몸에 맞았을 때.',
  '- 폭발 탄(유탄 · 로켓)은 직격 피해만 계산함. 폭발 피해 · 반경은 각 총 "탄 → 폭발" 칸을 따로 볼 것.',
  '- 총마다 ①표의 "감염 인간 기준" 은 **원작 수치를 그대로 넣었을 때** 몇 발에 머리 · 흉부 · 전체 체력이 끝나는지. 잠식 총은 이 표를 보고 조정.', '', '---', '')

# ════════════════════════════════════════════════════ §2 비교표
w('## 2. 전체 비교표 (원작)', '')
for cat, ko, ids in ordered():
    w(f'### 2-{[c for c, _ in CAT].index(cat) + 1}. {ko} ({cat}) — {len(ids)}종', '',
      '| id | 이름 | 탄약 | 장탄 | rpm | 피해 | 알 | 탄속 | 방무 | 머리× | 모드 | 노리쇠 | 무게 | 조준 | 꺼냄 | 재장전 전술/빈 (cooldown) | 길이 cm | 큐브 | 머리 · 흉부 · 체력 (가까이) |',
      '|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|')
    for k in ids:
        g = G[k]; dt = g['data']; b = dt['bullet']; ed = b.get('extra_damage', {}); rl = dt.get('reload', {})
        am = b.get('bullet_amount', 1); ai = ed.get('armor_ignore', 0); hm = ed.get('head_shot_multiplier', 1)
        per = b['damage'] / am; pb = post(per, ai) * am; ph = post(per * hm, ai) * am
        cd = rl.get('cooldown', {})
        w(f"| `{k}` | {esc(re.sub(r'§.', '', g['name'].get('ko_kr')))} | {esc(ammo_name(dt.get('ammo')))} | {f(dt.get('ammo_amount'))} | {f(dt.get('rpm'))} | {f(b['damage'])} | {am} | {f(b.get('speed'))} | {f(ai)} | {f(hm)} | {'/'.join(dt.get('fire_mode', []))} | {dt.get('bolt')} | {f(dt.get('weight'))} | {f(dt.get('aim_time'))} | {f(dt.get('draw_time'))} | {f(cd.get('tactical'))} / {f(cd.get('empty'))} | {cm(g['geo']['size_xyz'][2])} | {g['geo']['cubes']} | {hits(HEAD, ph)} · {hits(THX, pb)} · {hits(HP, pb)} |")
    w('')
w('---', '')

# ════════════════════════════════════════════════════ §3 탄약
use = collections.defaultdict(list)
for k, g in G.items(): use[rid(g['data'].get('ammo'))].append(k)
w('## 3. 탄약 25종 (원작 — 잠식 총은 이 id 를 그대로 지정해 씀)', '',
  '| id | 이름 (한/영) | 묶음 수 | 예광 색 | 탄피 모델 | 표시 크기 3인칭/땅/액자 | 쓰는 총 |', '|---|---|---|---|---|---|---|')
for aid, a in sorted(AM.items(), key=lambda x: x[1]['index'].get('sort', 99)):
    ds = a.get('display', {}); sc3 = ds.get('transform', {}).get('scale', {})
    w(f"| `tacz:{aid}` | {esc(re.sub(r'§.', '', a['name'].get('ko_kr', '')))} / {esc(re.sub(r'§.', '', a['name'].get('en_us', '')))} | {a['index'].get('stack_size')} | {ds.get('tracer_color', '—')} | {f(ds.get('shell', {}).get('model'))} | {f(sc3.get('thirdperson'))} / {f(sc3.get('ground'))} / {f(sc3.get('fixed'))} | {', '.join(sorted(use.get(aid, []))) or '—'} |")
w('', '탄약 표시의 그 밖의 항목 (원작 그대로):', '')
for aid, a in sorted(AM.items(), key=lambda x: x[1]['index'].get('sort', 99)):
    ds = {k: v for k, v in a.get('display', {}).items() if k not in ('model', 'texture', 'slot', 'transform')}
    w(f"- `tacz:{aid}`: {f(ds)}")
w('', '---', '')

# ════════════════════════════════════════════════════ §4~ 총마다
sec = 4
for cat, ko, ids in ordered():
    w(f'## {sec}. {ko} ({cat}) — {len(ids)}종', '', f'참고 그림: `원거리_참고3면도_{cat}.png`', '')
    for j, k in enumerate(ids, 1):
        g = G[k]; dt = g['data']; ds = g['display']; geo = g['geo']; b = dt['bullet']; ed = b.get('extra_damage', {})
        n = f'{sec}-{j}'; nk = re.sub(r'§.', '', g['name'].get('ko_kr', k)); ne = re.sub(r'§.', '', g['name'].get('en_us', '')); sx, sy, sz = geo['size_xyz']
        parts = merge_parts(geo.get('parts', [])); piv = geo.get('pivots', {})
        w(f'### {n}. {esc(re.sub(r"§.", "", nk))} ({esc(re.sub(r"§.", "", ne))} · `tacz:{k}`)', '')
        # ── A 수집
        w(f'#### {n}-A. 수집 데이터 — 원작 그대로', '')
        w('**기본**', '', '| 항목 | 값 |', '|---|---|',
          f"| 이름 (한 / 영 / 중) | {esc(re.sub(r'§.', '', nk))} / {esc(re.sub(r'§.', '', ne))} / {esc(re.sub(r'§.', '', g['name'].get('zh_cn', '')))} |",
          f"| 설명 (한) | {esc(re.sub(r'§.', '', g['desc'].get('ko_kr', '')))} |", f"| 설명 (영) | {esc(re.sub(r'§.', '', g['desc'].get('en_us', '')))} |",
          f"| 색인 | type `{g['index'].get('type')}` · item_type `{g['index'].get('item_type', '(기본 modern_kinetic)')}` · sort {f(g['index'].get('sort'))} · display `{g['index'].get('display')}` · data `{g['index'].get('data')}` |",
          f"| 탄약 | `{dt.get('ammo')}` ({esc(ammo_name(dt.get('ammo')))}) |",
          f"| 장탄 / 확장 탄창 1·2·3 | {f(dt.get('ammo_amount'))} / {f(dt.get('extended_mag_ammo_amount'))} |",
          f"| 노리쇠 | {dt.get('bolt')}{' · 수동 장전 ' + f(dt.get('bolt_action_time')) + '초' if 'bolt_action_time' in dt else ''} |",
          f"| rpm | {f(dt.get('rpm'))} (한 발 간격 {60 / dt['rpm']:.3f}초) |" if dt.get('rpm') else '| rpm | — |',
          f"| 사격 모드 | {' · '.join(dt.get('fire_mode', []))} |",
          f"| 점사 | {f(dt.get('burst_data'))} |", f"| 모드별 보정 | {f(dt.get('fire_mode_adjust'))} |",
          f"| 탄 빼기 · 엎드림 · 비스듬히 · 재장전 시 조준 풀기 | {f(dt.get('allow_ammo_unload'))} · {f(dt.get('can_crawl'))} · {f(dt.get('can_slide'))} · {f(dt.get('force_aim_exit_on_reload'))} |",
          (f"| 스크립트 | `{dt['script']}` · 값 {f(dt.get('script_param'))} |" if dt.get('script') else '| 스크립트 | 없음 (TaCZ 기본 논리) |'),
          f"| 과열 · 모아 쏘기 · 반동 밀림 | {f(dt.get('heat'))} · {f(dt.get('charging'))} · {f(dt.get('recoil_push'))} |",
          f"| 사격 소리 거리 | {f(dt.get('fire_sound'))} |", '')
        w('**탄**', '', '| 항목 | 값 |', '|---|---|',
          f"| 피해 / 알 수 | {f(b.get('damage'))} / {b.get('bullet_amount')}{' (알 하나 ' + f(b['damage'] / b['bullet_amount']) + ')' if b.get('bullet_amount', 1) > 1 else ''} |",
          f"| 방어 무시 · 머리 배수 | {f(ed.get('armor_ignore'))} · {f(ed.get('head_shot_multiplier'))} |",
          f"| 탄속 (게임 안 ×2) · 수명 · 최대 비행 거리 | {f(b.get('speed'))} m/s (→ {f(b.get('speed', 0) * 2)}) · {f(b.get('life'))}초 · ≈{b.get('speed', 0) * 2 * b.get('life', 0):.0f}칸 (게임 탄속 × 수명, 저항 감속 전 최대 비행 거리) |",
          f"| 중력 · 저항 · 밀쳐내기 · 관통 | {f(b.get('gravity'))} · {f(b.get('friction'))} · {f(b.get('knockback'))} · {f(b.get('pierce'))} |",
          f"| 예광 간격 | {f(b.get('tracer_count_interval'))} |", f"| 불 | {f(b.get('ignite'))} · 지속 {f(b.get('ignite_entity_time'))} |",
          f"| 폭발 | {f(b.get('explosion'))} |", '')
        da = ed.get('damage_adjust') or [{'distance': 'infinite', 'damage': b.get('damage')}]
        am = b.get('bullet_amount', 1); ai = ed.get('armor_ignore', 0); hm = ed.get('head_shot_multiplier', 1)
        w('**거리별 피해 + 감염 인간 기준 (원작 수치 그대로 넣었을 때)**', '',
          '| 거리 (칸, 이하) | 피해 | 방어 뒤 몸 (한 발) | 방어 뒤 머리 (한 발) | 머리 9.1 | 흉부 18.2 | 체력 26 |', '|---|---|---|---|---|---|---|')
        for r in da:
            dmg = r['damage']; per = dmg / am; pb = post(per, ai) * am; ph = post(per * hm, ai) * am
            w(f"| {r['distance']} | {f(dmg)}{' (알 ' + f(per) + ')' if am > 1 else ''} | {pb:.2f} | {ph:.2f} | {hits(HEAD, ph)}발 | {hits(THX, pb)}발 | {hits(HP, pb)}발 |")
        w('')
        ia = dt.get('inaccuracy', {}); mv = dt.get('movement_speed', {})
        w('**정확도 · 움직임 · 시간**', '', '| 항목 | 값 |', '|---|---|',
          f"| 탄 퍼짐 서서 / 움직이며 / 웅크려 / 엎드려 / 조준 | {f(ia.get('stand'))} / {f(ia.get('move'))} / {f(ia.get('sneak'))} / {f(ia.get('lie'))} / {f(ia.get('aim'))} |",
          f"| 무게 | {f(dt.get('weight'))} kg (기본 설정이면 이동 −{1.5 * dt.get('weight', 0):.1f} %) |",
          f"| 이동 보정 기본 / 조준 / 재장전 | {f(mv.get('base'))} / {f(mv.get('aim'))} / {f(mv.get('reload'))} |",
          f"| 꺼냄 · 넣음 · 조준 · 달리기 복귀 | {f(dt.get('draw_time'))} · {f(dt.get('put_away_time'))} · {f(dt.get('aim_time'))} · {f(dt.get('sprint_time'))} |",
          f"| 엎드림 반동 배수 · 맞을 때 흔들림 | {f(dt.get('crawl_recoil_multiplier'))} · {f(dt.get('hurt_bob_tweak_multiplier'))} |", '')
        rl = dt.get('reload', {})
        w('**재장전**', '', '| 항목 | 값 |', '|---|---|',
          f"| 방식 · 무한 | {rl.get('type')} · {f(rl.get('infinite'))} |",
          f"| 탄 채워짐 (feed) 빈 / 전술 | {f(rl.get('feed', {}).get('empty'))} / {f(rl.get('feed', {}).get('tactical'))} |",
          f"| 끝남 (cooldown) 빈 / 전술 | {f(rl.get('cooldown', {}).get('empty'))} / {f(rl.get('cooldown', {}).get('tactical'))} |")
        for kk, vv in (dt.get('script_param') or {}).items(): w(f'| 스크립트 값 `{kk}` | {f(vv)} |')
        w('')
        rc = dt.get('recoil', {})
        w('**반동 곡선** (시각 → [최소, 최대]°)', '', '| 축 | 키프레임 |', '|---|---|',
          f"| pitch (위) | {' → '.join(f'{f(x.get(chr(116) + chr(105) + chr(109) + chr(101)))}s {f(x.get(chr(118) + chr(97) + chr(108) + chr(117) + chr(101)))}' for x in rc.get('pitch', []))} |",
          f"| yaw (좌우) | {' → '.join(f'{f(x.get(chr(116) + chr(105) + chr(109) + chr(101)))}s {f(x.get(chr(118) + chr(97) + chr(108) + chr(117) + chr(101)))}' for x in rc.get('yaw', []))} |", '')
        me = dt.get('melee')
        w('**근접 · 부착물 · 제작법**', '', '| 항목 | 값 |', '|---|---|',
          f"| 근접 | {f(me)} |", f"| 열린 부착물 칸 | {', '.join(dt.get('allow_attachment_types', [])) or '없음'} |",
          f"| 순정 부품 (builtin) | {f(dt.get('builtin_attachments'))} |", f"| 전용 부착물 수치 (exclusive) | {f(dt.get('exclusive_attachments'))} |",
          f"| 허용 부착물 태그 | {', '.join('`' + x + '`' for x in g.get('allow_tag', [])) or '—'} |")
        rp = g.get('recipe')
        if rp: w(f"| 제작법 재료 | {' + '.join(str(m.get('count', 1)) + '× ' + js(m.get('item')) for m in rp.get('materials', []))} → {f(rp.get('result'))} ({rp.get('type')}) |")
        w('')
        w('**표시 (display)**', '', '| 항목 | 값 |', '|---|---|')
        for kk in ('ads_preset', 'use_default_animation', 'third_person_animation', 'player_animator_3rd', 'state_machine', 'state_machine_param', 'show_crosshair', 'ammo_count_style', 'damage_style',
                   'iron_zoom', 'model_fov', 'zoom_model_fov', 'transform', 'muzzle_flash', 'shell', 'ammo', 'offhand_show', 'hotbar_show', 'controllable', 'laser', '3rd_fixed_hand'):
            if kk in ds: w(f'| `{kk}` | {f(ds[kk])} |')
        if 'text_show' in ds: w(f"| `text_show` | 있음 (모델 위 글자 — 잠식은 안 씀): {f(ds['text_show'])} |")
        w(f"| 원작 파일 | model `{ds.get('model')}` · texture `{ds.get('texture')}` · lod {f(ds.get('lod'))} · hud `{ds.get('hud')}` · slot `{ds.get('slot')}` · animation `{ds.get('animation')}` |", '')
        w('**소리 키 (display.sounds)**', '', '| 키 | 원작 id |', '|---|---|', *[f'| `{kk}` ({SND_KO.get(kk, "")}) | {f(vv)} |' for kk, vv in ds.get('sounds', {}).items()], '')
        w(f"**소리 파일** ({len(g.get('sound_files', []))}개, 동작 키프레임에서 부르는 것 포함): " + ', '.join(f'`{x}`' for x in g.get('sound_files', [])), '')
        # 모델
        w('**모델 치수**', '', '| 항목 | 값 |', '|---|---|',
          f"| 크기 (기본 장착) 길이 × 높이 × 폭 | {sz} × {sy} × {sx} 단위 = **{cm(sz)} × {cm(sy)} × {cm(sx)} cm** |",
          f"| 범위 (x, y, z) | {f(geo['bbox_lo'])} ~ {f(geo['bbox_hi'])} |",
          f"| 뼈 / 보이는 뼈 | {geo['bones']} / {geo['bones_visible']} |",
          f"| 큐브 보이는 / 전체 (숨김 부품 포함) | {geo['cubes']} / {geo['cubes_all']} |",
          f"| 회전 큐브 · 회전 뼈 | {geo['rot_cubes']} ({100 * geo['rot_cubes'] / max(1, geo['cubes']):.0f} %) · {geo['rot_bones']} |",
          f"| inflate 값 · 가장 작은 변 | {f(geo['inflate'])} · {f(geo['min_cube'])} |",
          f"| 텍스처 선언 / 실제 px · 채움 | {f(geo['tex_decl'])} / {f(g.get('tex_px'))} · {f(g.get('tex_fill'))} % |",
          f"| 숨긴 뼈 (치수에서 뺌) | {', '.join(geo.get('hidden', []))} |", '')
        w('색 (텍스처 불투명 픽셀, 24 단계 묶음 상위 8):', '', '| 색 | 비율 % |', '|---|---|', *[f'| {c} | {p} |' for c, p in g.get('palette', [])], '')
        w('옆모습 실루엣 (총구 −z → 개머리 +z, 12 칸):', '', '| z 시작 | 아래 y | 위 y | 높이 | 폭 (x) |', '|---|---|---|---|---|',
          *[f'| {z} | {a} | {b2} | {b2 - a:.1f} | {wd} |' for z, a, b2, wd in geo.get('profile', [])], '')
        w('부위 (뼈 이름 기준, 총구 → 뒤):', '', '| 부위 (뼈) | z 앞 ~ 뒤 (길이) | y 아래 ~ 위 (높이) | x 폭 | 큐브 |', '|---|---|---|---|---|')
        for o in parts:
            lo, hi = o['lo'], o['hi']
            w(f"| {part_name(o)} | {lo[2]:.2f} ~ {hi[2]:.2f} ({hi[2] - lo[2]:.2f}) | {lo[1]:.2f} ~ {hi[1]:.2f} ({hi[1] - lo[1]:.2f}) | {hi[0] - lo[0]:.2f} | {o['c']} |")
        w('', '위치 뼈 (pivot, 원작):', '', '| 뼈 | 피벗 | 쓰임 |', '|---|---|---|', *[f'| `{bn}` | {f(piv[bn])} | {ko2} |' for bn, ko2 in POS_BONES if bn in piv], '')
        w('기능 뼈 (이름에 부품 뜻): ' + ', '.join(f'`{x}`' for x in geo.get('func_bones', [])), '')
        w('전체 뼈 순서: ' + ', '.join(f'`{x}`' for x in geo.get('all_bones', [])), '')
        an = g.get('anims', {})
        w(f'**1인칭 동작** ({len(an)}개)', '', '| 동작 | 길이 (초) | 뜻 |', '|---|---|---|', *[f'| `{a}` | {f(t)} | {anim_ko(a)} |' for a, t in an.items()], '',
          '동작이 움직이는 뼈: ' + ', '.join(f'`{x}`' for x in g.get('anim_bones', [])), '')
        # ── B 모델링
        hand = '한 손 (권총 손잡이)' if cat == 'pistol' else '두 손'
        mainparts = [o for o in parts if o['c'] > 0]
        w(f'#### {n}-B. 모델링 프롬프트 (잠식 판 — 원작 {esc(ne)} 비율 참고)', '')
        w(f"> 잠식(Encroach) 총기 팩 `encroach_gun` 용 **{ko}** 1정을 TaCZ Bedrock geo(1.12.0)로 **새로** 만든다. 원작(TaCZ 기본 팩 `tacz:{k}`, CC BY-NC-ND)의 큐브 좌표 · 텍스처 · 동작은 쓰지 않고, 아래 치수 · 비율 · 부위 구성만 맞춰 처음부터 짠다. {hand}.",
          '>', '> **이름 · 표시**: 잠식 이름은 2단계 질문에서 정함 (실존 상표 · 모델명 금지, 예: 지어낸 이름 + 일련번호). 모델 위 글자 · 각인 · 로고 없음 (원작 text_show 도 안 씀).', '>',
          '> **좌표 규칙**', '> - 앞(총구) = −z, 위 = +y, 총의 왼쪽 = +x. 1 단위 = 1/16 블록 ≈ 0.5 cm.',
          f"> - root 피벗 근처 = 오른손 손잡이. 원작 root 피벗 {f(piv.get('root'))}.", '>',
          '> **전체 크기** (원작과 ±5 % 안, 기본 장착 상태 = 기본 탄창 · 순정 부품)',
          f'> - 길이 {sz} (≈{cm(sz)} cm): z {geo["bbox_lo"][2]} (총구 끝) ~ {geo["bbox_hi"][2]} (맨 뒤)',
          f'> - 높이 {sy} (≈{cm(sy)} cm): y {geo["bbox_lo"][1]} (가장 아래 — 보통 탄창/손잡이 끝) ~ {geo["bbox_hi"][1]} (가장 위 — 가늠자/손잡이 위)',
          f'> - 폭 {sx} (≈{cm(sx)} cm): x {geo["bbox_lo"][0]} ~ {geo["bbox_hi"][0]}', '>',
          '> **옆모습 실루엣** (z 칸 시작 → 아래 y ~ 위 y, 폭): ' + ' / '.join(f'z {z}: {a}~{b2} ({wd})' for z, a, b2, wd in geo.get('profile', [])), '>',
          '> **부위** (총구 → 뒤, 원작 뼈 기준 범위 — 이 크기 · 위치를 맞춤):')
        for i2, o in enumerate(mainparts, 1):
            lo, hi = o['lo'], o['hi']
            w(f"> {i2}. **{o['ko']}** (원작 뼈 `{'`, `'.join(o['bones'][:6])}`{' …' if len(o['bones']) > 6 else ''}): z {lo[2]:.2f} ~ {hi[2]:.2f} (길이 {hi[2] - lo[2]:.2f} = {cm(hi[2] - lo[2])} cm), y {lo[1]:.2f} ~ {hi[1]:.2f} (높이 {hi[1] - lo[1]:.2f}), 폭 {hi[0] - lo[0]:.2f}, 원작 큐브 {o['c']}개.")
        w('>', '> **움직이는 부품 · 뼈 나눔** (동작이 움직이는 뼈 = 따로 뼈로):',
          '> - 원작 동작 뼈: ' + ', '.join(f'`{x}`' for x in g.get('anim_bones', [])),
          '> - 원작 기능 뼈: ' + ', '.join(f'`{x}`' for x in geo.get('func_bones', [])),
          '> - 필수: `root` → `gun_and_righthand`(총 몸통 · `righthand` → `righthand_pos`) · `mag_and_lefthand`(`lefthand` → `lefthand_pos`, `mag_and_bullet` → `magazine` → `mag_standard` / `mag_extended_1~3` · `bullet_in_mag`) · `additional_magazine` · `bullet_in_barrel` · `constraint` · `camera` · `positioning2`(`muzzle_pos` · `muzzle_flash` · `shell` · `scope_pos` · `stock_pos` …) · `views`(`idle_view` · `iron_view` · `refit_view`) · `positioning`(`thirdperson_hand` · `ground` · `fixed`).',
          '> - 위치 뼈 피벗 (원작 값, 잠식 모델에 맞게 옮김): ' + ' · '.join(f'`{bn}` {f(piv[bn])}' for bn, _ in POS_BONES if bn in piv),
          f"> - 부착물 칸 {', '.join(dt.get('allow_attachment_types', [])) or '없음'} → 칸마다 자리 뼈(`scope_pos` · `muzzle_pos` · `stock_pos` · `grip_pos` · `laser_pos`)와 조준경 달면 숨길 `iron_sight` 를 둠. 순정 부품 후보: {f(dt.get('builtin_attachments'))}.",
          f"> - 확장 탄창 {f(dt.get('extended_mag_ammo_amount'))} 이 있으면 `mag_extended_1~3` 큐브도 만듦 (기본은 숨김).", '>',
          '> **큐브 제작**',
          f"> - 원작 보이는 큐브 {geo['cubes']}개 (회전 큐브 {geo['rot_cubes']}개 = {100 * geo['rot_cubes'] / max(1, geo['cubes']):.0f} %) → 잠식은 {int(geo['cubes'] * 0.8)}~{int(geo['cubes'] * 1.2)}개 안에서. 곡면 · 경사는 큐브 회전(±5~45°)으로 잘게, 둥근 관은 원에 내접한 4상자(rbox: 반크기 (0.95,0.31)·(0.31,0.95)·(0.81,0.59)·(0.59,0.81)).",
          f"> - 겹치는 면 inflate ±0.001~0.002 (원작 값 {f(geo['inflate'])}), 가장 작은 변 ≥ {max(0.02, geo['min_cube']):.3f}.", '>',
          '> **텍스처**',
          f"> - 원작 {f(geo['tex_decl'])} 선언 · 실제 {f(g.get('tex_px'))} px (채움 {f(g.get('tex_fill'))} %). 잠식은 같은 해상도 이상, 면별 UV.",
          '> - 원작 색 분포 (참고): ' + ' · '.join(f'{c} {p}%' for c, p in g.get('palette', [])),
          '> - 픽셀 노이즈 명암 · 모서리 밝게 · 같은 무늬 복사 없음. 야광 점(`sight_illuminated`)은 밝은 색 작은 큐브.', '>',
          '> **잠식 차이** (2단계에서 사용자 확인 — 하나 고름):', '> - (가) 원작처럼 깨끗한 군용 / 민수용',
          '> - (나) 녹 · 긁힘 · 테이프 · 끈으로 고친 생존자 사용감', '> - (다) 감염 혈흔 · 잠식 균사 얼룩', '> - 다른 점은 아주 조금 (색 조금 · 작은 부품 하나 · 크기 보정).', '')
        # ── C 3면도
        dims = [('전체 길이', f'{sz} (≈{cm(sz)} cm)'), ('전체 높이', f'{sy}'), ('폭', f'{sx}')]
        for o in mainparts:
            if o['ko'] in ('총열', '개머리', '탄창', '손잡이', '총열덮개', '슬라이드', '실린더', '관', '로켓', '드럼 탄창') and o['n'] == 1:
                dims.append((f"{o['ko']} ({o['bones'][0]})", f"길이 {o['hi'][2] - o['lo'][2]:.2f} · 높이 {o['hi'][1] - o['lo'][1]:.2f}"))
        w(f'#### {n}-C. 3면도 프롬프트 (잠식 판)', '',
          f'> 잠식 총기 3면도 양식으로 **{ko} (잠식 이름)** 3면도를 만든다.',
          '> - 캔버스 1900 × 1500, 배경 (232, 228, 216) + 20 px 격자 (214, 210, 196).',
          f'> - 제목 "잠식 원거리 무기 3면도 — <잠식 이름>". 둘째 줄 출처 문구 "TaCZ 기본 팩 {esc(ne)} 비율 참고 · 잠식 자체 모델".',
          '> - 시점: ① 오른쪽 면 (총구 → 화면 오른쪽) ② 왼쪽 면 (좌우 뒤집어 총구 왼쪽) ③ 윗면 (총구 오른쪽, 위 = 총의 왼쪽) ④ 총구 쪽 정면 ⑤ 사선 (yaw 35°, pitch 20°). 같은 장 안은 한 축척.',
          '> - 빨간 치수선 (단위 · cm 같이): ' + ' · '.join(f'{a} {b2}' for a, b2 in dims),
          '> - 부위 라벨 상자 (빨간 점 + 선): ' + ' · '.join(dict.fromkeys(o['ko'] for o in mainparts)) + ' · 오른손 쥐는 점 · 왼손 쥐는 점 · 총구(muzzle_pos) · 탄피 나오는 점(shell) · 조준선(iron_view 높이).',
          f"> - 원작 대조: `원거리_참고3면도_{cat}.png` 의 `tacz:{k}` 칸과 실루엣 · 비율 비교 (같은 축척으로 겹쳐 봄).",
          '> - 순서: 3단계 = 잠식 모델을 정사영으로 그린 3면도 + "원작과 다른 점" 목록 → 승인 → 4단계 모델 넣기 뒤 모델 확인 그림.', '')
        # ── D 데이터
        sid = 'encroach_gun:' + k
        dsnd = {kk: f'encroach_gun:{k}/{k}_{kk}' for kk in ds.get('sounds', {}) if kk in ('shoot', 'shoot_3p', 'silence', 'silence_3p', 'draw', 'put_away', 'reload_empty', 'reload_tactical', 'inspect', 'inspect_empty', 'bolt')}
        disp = {'model': f'encroach_gun:gun/{k}_geo', 'texture': f'encroach_gun:gun/uv/{k}', 'lod': {'model': f'encroach_gun:gun/lod/{k}', 'texture': f'encroach_gun:gun/lod/{k}'},
                'hud': f'encroach_gun:gun/hud/{k}', 'slot': f'encroach_gun:gun/slot/{k}', 'animation': f'encroach_gun:{k}',
                'state_machine': ds.get('state_machine'), 'use_default_animation': ds.get('use_default_animation'), 'third_person_animation': ds.get('third_person_animation', 'default')}
        for kk in ('state_machine_param', 'ads_preset', 'transform', 'muzzle_flash', 'iron_zoom', 'model_fov', 'zoom_model_fov', 'shell', 'ammo', 'offhand_show', 'hotbar_show'):
            if kk in ds: disp[kk] = ds[kk]
        if disp.get('muzzle_flash', {}).get('texture', '').startswith('tacz:'): pass
        disp['sounds'] = dsnd
        idx = {'name': f'encroach_gun.gun.{k}.name', 'display': f'encroach_gun:{k}_display', 'data': f'encroach_gun:{k}_data', 'tooltip': f'encroach_gun.gun.{k}.desc',
               'type': g['index'].get('type'), 'sort': g['index'].get('sort')}
        if g['index'].get('item_type'): idx['item_type'] = g['index']['item_type']
        need = [a for a in an if a in ('static_idle', 'draw', 'put_away', 'shoot', 'reload_tactical', 'reload_empty', 'inspect', 'inspect_empty', 'static_bolt_caught', 'bolt', 'reload_intro', 'reload_loop', 'reload_end')]
        w(f'#### {n}-D. 데이터 프롬프트 (잠식 판)', '',
          f'> 잠식 총기 팩에 `{sid}` (이름은 2단계에서)을 넣는다. 원작 `tacz:{k}` 수치를 바탕으로 하고, 잠식 차이는 2단계 답대로 조정 (예: "감염 인간 머리 2발 · 흉부 3발로", "탄 적게", "내구도").', '>',
          f'> `data/encroach_gun/index/guns/{k}.json`:', '> ```json', *[f'> {x}' for x in cj(idx).split('\n')], '> ```', '>',
          f'> `data/encroach_gun/data/guns/{k}_data.json` 초안 (원작 값 그대로 — 조정할 때 이 값을 고침. 탄약 · 스크립트는 원작 id 를 가리킴):', '> ```json',
          *[f'> {x}' for x in cj(dt).split('\n')], '> ```', '>',
          f'> `assets/encroach_gun/display/guns/{k}_display.json` 초안 (그림 · 동작 · 소리는 잠식 파일로, 숫자는 원작 값):', '> ```json',
          *[f'> {x}' for x in cj(disp).split('\n')], '> ```', '>',
          '> **조정 체크**',
          f"> - 피해: 위 '감염 인간 기준' 표 → 원하는 발 수가 나오게 damage · damage_adjust · head_shot_multiplier · armor_ignore 조정.",
          f"> - 동작: 최소 {', '.join('`' + a + '`' for a in need)} (원작 길이 {', '.join(f(an[a]) for a in need)}초). 재장전 동작 길이 ↔ reload.feed/cooldown(또는 script_param) 맞춤. 고유 동작이 없으면 state_machine 을 `tacz:default_state_machine_v2` 로.",
          f"> - 소리: 위 sounds 키마다 잠식 소리 파일 (`assets/encroach_gun/tacz_sounds/{k}/`) — 또는 원작 소리 id 를 그대로 가리킴(파일 복사 X).",
          f"> - 부착물: 열 칸 {f(dt.get('allow_attachment_types'))} → `tacz_tags/attachments/allow_attachments/{k}.json` (원작 태그 {len(g.get('allow_tag', []))}개 참고). 안 열면 `[]`.",
          f"> - 격자 크기: TaczSize 기본 {CATKO[cat]} = " + {'pistol': '2×1', 'smg': '3×2', 'shotgun': '4×2', 'rifle': '4×2'}.get(cat, '5×2') + f' (길이 {cm(sz)} cm 보고 필요하면 id 별로).',
          '> - 얻는 법: 지금까지 잠식 무기처럼 전리품(드랍)만 · 제작법 없음 (원작 제작법은 위 표 참고용).',
          '> - 3인칭: GunAnim 스타일 (권총 = pistol, 나머지 = rifle; 미니건 등 특수는 따로).', '')
    sec += 1

# ════════════════════════════════════════════════════ 끝: 순서
w('---', '', f'## {sec}. 원거리 무기 제작 순서 (잠식 무기 6단계 — 단계마다 결과를 보여 주고 승인)', '',
  '1. **자료** — 사용자가 만들 총(또는 종류)을 고름 → 이 문서의 그 총 절 + 참고 3면도 칸.',
  '2. **학습 · 질문** — ①표로 원작 분석 그림(`<무기>_분석.png`) + 질문 2~4개: 잠식 이름 · 차이(가/나/다) · 피해 목표(감염 인간 몇 발) · 부착물 열지 · 얻는 법.',
  '3. **3면도** — ②모델링 프롬프트대로 잠식 모델을 짜서 정사영 3면도(③) + 원작과 다른 점 → 승인.',
  '4. **모델 넣기** — 백업 먼저 → 팩에 모델 · LOD · 텍스처 · 슬롯 · HUD · 표시/데이터/색인(④) · 이름 · 격자 → 모델 확인 그림.',
  '5. **동작 · 소리** — static_idle → draw/put_away → shoot → reload_tactical/empty → inspect(+ 고유) → 1인칭 GIF.',
  '6. **전달** — 요구사항 표 · history · pack → encroach-build → 테스트 요청 → 누적학습 §3/§4/§5 갱신.', '')
open(OUT, 'w').write('\n'.join(L) + '\n')
print(OUT, len(L), 'lines', sum(len(x) for x in L) // 1024, 'KB')
