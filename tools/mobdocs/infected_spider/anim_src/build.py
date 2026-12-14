"""anims.py → InfectedSpiderAnimations.java · .bbmodel 애니메이션 · 애니메이션 표(md) · 동작 그림(anim/*.png) · 미리보기 영상 프레임"""
import sys, json, math, uuid, os
import numpy as np
sys.path.insert(0, '/tmp/cine/spider_anim')
import anims as A, fk
from PIL import Image, ImageDraw
OUT = sys.argv[1] if len(sys.argv) > 1 else '/tmp/cine/spider_anim/out'
os.makedirs(OUT + '/anim', exist_ok=True)
ORDER = ['IDLE', 'WALK', 'RUN', 'CLIMB', 'BITE', 'STAB', 'SHOOT_WEB', 'HOIST', 'COCOON', 'HURT', 'DEATH']
KR = {'IDLE': '대기', 'WALK': '걷기', 'RUN': '달리기', 'CLIMB': '벽·천장 타기', 'BITE': '4갈래 입 물기', 'STAB': '앞다리 찍기', 'SHOOT_WEB': '거미줄 쏘기',
      'HOIST': '천장 끌어올리기', 'COCOON': '고치 감싸기', 'HURT': '피격', 'DEATH': '사망'}
def times(a):
    L = a['ticks']
    return (list(range(0, L + 1)), 'LINEAR') if L <= 24 else (list(range(0, L + 1, 2)), 'CATMULLROM')
def sample(name):
    a = A.A[name]; ts, interp = times(a)
    prev = None; frames = []
    if a['loop']:          # 반복은 한 바퀴 돌려 IK 초기값을 맞춘 뒤 기록
        for t in ts: _, prev = A.evaluate(name, t, prev)
    for t in ts:
        p, prev = A.evaluate(name, t, prev); frames.append(p)
    if a['loop']: frames[-1] = frames[0]
    return ts, interp, frames
def channels(ts, frames):
    bones = sorted({b for f in frames for b in f})
    ch = {}
    for b in bones:
        R = np.array([np.degrees(f.get(b, {}).get('r', (0, 0, 0))) for f in frames])
        Pp = np.array([f.get(b, {}).get('p', (0, 0, 0)) for f in frames]) * np.array([1, -1, 1])   # posVec(x, y, z) → Java (x, -y, z)
        Sc = np.array([f.get(b, {}).get('s', (1, 1, 1)) for f in frames])
        c = {}
        if np.abs(R).max() > 0.05: c['rotation'] = np.round(R, 3)
        if np.abs(Pp).max() > 0.02: c['position'] = np.round(Pp, 3)
        if np.abs(Sc - 1).max() > 0.002: c['scale'] = np.round(Sc, 4)
        if c: ch[b] = c
    return ch
FMT = lambda v: ('%.3f' % v).rstrip('0').rstrip('.').replace('-0', '-0') if abs(v) >= 0.0005 else '0'
def jf(v): s = FMT(v); return (s if s != '-0' else '0') + 'F'
data = {}
for n in ORDER:
    ts, interp, frames = sample(n)
    data[n] = dict(ts=ts, interp=interp, frames=frames, ch=channels(ts, frames))
    print(n, len(ts), 'keys', len(data[n]['ch']), 'bones', flush=True)
# ── Java
J = ['package com.example.encroach.client.animation;', '',
     'import net.minecraft.client.animation.AnimationChannel;', 'import net.minecraft.client.animation.AnimationDefinition;',
     'import net.minecraft.client.animation.Keyframe;', 'import net.minecraft.client.animation.KeyframeAnimations;', '',
     '/**', ' * 조로구모(infected_spider) 애니메이션 %d개.' % len(ORDER),
     ' * 자동 생성 — 동작 그림(anim/*.png)·틱 표(조로구모_애니메이션.md)·.bbmodel 애니메이션과 같은 원본 데이터(tools/mobdocs/infected_spider/anim_src). 손으로 고치지 말 것.',
     ' * 값은 모델 기본 자세에 \'더하는\' 값. 다리는 발끝이 땅에 붙어 있도록 IK 로 푼 값. *_TICK 상수 = 서버에서 판정·발사를 넣을 틱(애니메이션 시작 기준).', ' */',
     'public final class InfectedSpiderAnimations {', '\tprivate InfectedSpiderAnimations() {}', '']
for n in ORDER: J.append('\tpublic static final int %s_LENGTH_TICKS = %d;' % (n, A.A[n]['ticks']))
for n in ORDER:
    for k, v in A.A[n]['marks'].items(): J.append('\tpublic static final int %s = %d;' % (k, v))
J.append('')
methods = []
for n in ORDER:
    d = data[n]; a = A.A[n]; bones = list(d['ch'])
    chunks = [bones[i:i + 8] for i in range(0, len(bones), 8)]
    expr = 'AnimationDefinition.Builder.withLength(%sF)%s' % (FMT(a['ticks'] / 20), '.looping()' if a['loop'] else '')
    for i in range(len(chunks)): expr = '%s_%d(%s)' % (n.lower(), i, expr)
    J.append('\t/** %s */' % a['desc'])
    J.append('\tpublic static final AnimationDefinition %s = %s.build();' % (n, expr)); J.append('')
    for i, cb in enumerate(chunks):
        m = ['\tprivate static AnimationDefinition.Builder %s_%d(AnimationDefinition.Builder b) {' % (n.lower(), i), '\t\treturn b']
        for b in cb:
            for chn, tgt, fn in (('rotation', 'ROTATION', 'degreeVec'), ('position', 'POSITION', 'posVec'), ('scale', 'SCALE', 'scaleVec')):
                if chn not in d['ch'][b]: continue
                V = d['ch'][b][chn]
                kf = ['\t\t\t\tnew Keyframe(%sF, KeyframeAnimations.%s(%s, %s, %s), AnimationChannel.Interpolations.%s)' % ((FMT(t / 20), fn) + tuple(jf(x) for x in V[k]) + (d['interp'],)) for k, t in enumerate(d['ts'])]
                m.append('\t\t\t.addAnimation("%s", new AnimationChannel(AnimationChannel.Targets.%s,\n%s))' % (b, tgt, ',\n'.join(kf)))
        m[-1] += ';'; m.append('\t}'); methods.append('\n'.join(m))
J += methods; J.append('}')
open(OUT + '/InfectedSpiderAnimations.java', 'w').write('\n'.join(J) + '\n')
# ── md 표
md = ['# 조로구모 (`infected_spider`) — 애니메이ション 상세'.replace('ション', '션'), '',
      '> 표·그림(`anim/*.png`)·Java(`InfectedSpiderAnimations.java`)·`.bbmodel` 애니메이션은 같은 원본 데이터(`anim_src/anims.py`)에서 자동으로 만든 것이라 서로 똑같다.',
      '> 값은 모델 기본 자세에 더하는 값(회전 도, 위치 px, 배율) = Blockbench 키프레임 값 = Java `degreeVec`/`posVec`/`scaleVec` 인수. 다리 값은 발끝이 땅에 붙도록 IK 로 푼 결과.', '',
      '## 재생 규칙', '', '사망 → (그 외) 이동 애니메이션(걷기/달리기/벽 타기 중 하나, 걸음 기준) + 대기 + 공격·고치·피격 겹침. 천장 끌어올리기와 벽 타기는 렌더러가 몸 방향을 바꿈. 사망 중엔 바닐라 기본 사망 회전(옆으로 눕힘)을 끌 것.', '',
      '| 이름 | 길이 | 반복 | 판정 틱 |', '|---|---|---|---|']
for n in ORDER:
    a = A.A[n]; md.append('| `%s` %s | %d틱 | %s | %s |' % (n, KR[n], a['ticks'], '반복' if a['loop'] else '1회(마지막 자세 유지)', ', '.join('`%s` = %d' % kv for kv in a['marks'].items()) or '-'))
md.append('')
for n in ORDER:
    a = A.A[n]; d = data[n]
    md += ['## %s (`%s`) — %d틱%s' % (KR[n], n, a['ticks'], ' 반복' if a['loop'] else ''), '', '그림: `anim/%s.png`' % n.lower(), '', a['desc'], '',
           '| 틱 | 보간 | 뼈 → 회전 (x, y, z) / 위치 [x, y, z] / 배율 {x, y, z} |', '|---|---|---|']
    step = max(1, len(d['ts']) // 8)
    for k in list(range(0, len(d['ts']), step)) + ([len(d['ts']) - 1] if (len(d['ts']) - 1) % step else []):
        parts = []
        for b, c in d['ch'].items():
            s = []
            if 'rotation' in c and np.abs(c['rotation'][k]).max() > 0.5: s.append('(%s)' % ', '.join(FMT(x) for x in np.round(c['rotation'][k], 1)))
            if 'position' in c and np.abs(c['position'][k]).max() > 0.1: s.append('[%s]' % ', '.join(FMT(x) for x in np.round(c['position'][k], 1)))
            if 'scale' in c and np.abs(c['scale'][k] - 1).max() > 0.005: s.append('{%s}' % ', '.join(FMT(x) for x in np.round(c['scale'][k], 2)))
            if s: parts.append('`%s` %s' % (b, ' '.join(s)))
        md.append('| %d | %s | %s |' % (d['ts'][k], d['interp'].lower(), ' · '.join(parts) or '(기본 자세)'))
    md.append('')
md.append('> 표는 읽기 쉽게 키프레임 일부만 보여 준다(0.5° · 0.1px 미만 생략). 전체 값은 Java · .bbmodel 에 있다.')
open(OUT + '/조로구모_애니메이션.md', 'w').write('\n'.join(md) + '\n')
json.dump({n: dict(ts=data[n]['ts'], frames=[{b: {k: list(v) for k, v in a_.items()} for b, a_ in f.items()} for f in data[n]['frames']]) for n in ORDER},
          open(OUT + '/frames.json', 'w'))
# ── bbmodel 애니메이션
BB = sys.argv[2] if len(sys.argv) > 2 else None
if BB:
    bb = json.load(open(BB))
    gid = {}
    def walk(g):
        for c in g:
            if isinstance(c, dict): gid[c['name']] = c['uuid']; walk(c.get('children', []))
    walk(bb['outliner'])
    anims = []
    for n in ORDER:
        a = A.A[n]; d = data[n]; ani = {}
        for b, c in d['ch'].items():
            kfs = []
            for chn, V in c.items():
                for k, t in enumerate(d['ts']):
                    kfs.append(dict(channel=chn, data_points=[dict(x=float(V[k][0]), y=float(V[k][1]), z=float(V[k][2]))], uuid=str(uuid.uuid4()),
                                    time=round(t / 20, 4), color=-1, interpolation=d['interp'].lower()))
            ani[gid[b]] = dict(name=b, type='bone', keyframes=kfs)
        anims.append(dict(uuid=str(uuid.uuid4()), name='animation.infected_spider.%s' % n.lower(), loop='loop' if a['loop'] else 'hold', override=False,
                          length=a['ticks'] / 20, snapping=20, selected=False, anim_time_update='', blend_weight='', start_delay='', loop_delay='', animators=ani))
    bb['animations'] = anims
    json.dump(bb, open(BB, 'w'), ensure_ascii=False, indent=1)
    print('bbmodel animations', len(anims))
