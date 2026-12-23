"""모드 모델의 setupAnim(Java)을 JavaScript 로 옮겨 node 로 실행 → 프레임별 부위 회전/위치/크기 값.
원본 애니메이션 수식을 그대로 씀."""
import re, json, subprocess, os
import models as Mo

SRC = Mo.SRC

def extract_block(src, start):
    i = src.index('{', start); depth = 0
    for j in range(i, len(src)):
        if src[j] == '{': depth += 1
        elif src[j] == '}':
            depth -= 1
            if depth == 0: return src[i + 1:j], j
    raise ValueError

def java2js(code):
    code = re.sub(r'//[^\n]*', '', code)
    code = re.sub(r'/\*.*?\*/', '', code, flags=re.S)
    code = re.sub(r'(\d+\.\d*|\d*\.\d+|\d+)(?:[eE]([-+]?\d+))?[fFdD]\b', lambda m: m.group(1) + ('e' + m.group(2) if m.group(2) else ''), code)
    code = re.sub(r'com\.example\.[\w.]+\(\)', 'false', code)
    code = re.sub(r'[\w.()]+\.getAllParts\(\)\.forEach\(ModelPart::resetPose\);', '', code)
    code = re.sub(r'\bfor\s*\(\s*(?:final\s+)?\w+(?:\[\])?\s+(\w+)\s*:\s*', r'for (const \1 of ', code)
    code = re.sub(r'\bnew\s+ModelPart\[\]\s*\{([^}]*)\}', r'[\1]', code)
    code = re.sub(r'\bModelPart\[\]\s+(\w+)\s*=\s*\{([^}]*)\}', r'let \1 = [\2]', code)
    code = re.sub(r'(\w+\s*=\s*)\{([^{};]*)\}', r'\1[\2]', code)
    code = re.sub(r'\bnew\s+float\[\]\s*\{([^}]*)\}', r'[\1]', code)
    code = re.sub(r'\bnew\s+(?:float|int|double)\[([^\]]+)\]', r'new Array(\1).fill(0)', code)
    code = re.sub(r'\b(?:final\s+)?(?:float|int|double|boolean|long|var|ModelPart)\s*(\[\])?\s+(\w+)\s*(=|;|,)', lambda m: 'let ' + m.group(2) + ' ' + m.group(3), code)
    code = re.sub(r'\((?:float|double)\)\s*', '', code)
    code = re.sub(r'\(int\)\s*\(', 'Math.trunc(', code)
    code = re.sub(r'\(int\)\s*([\w.]+(?:\([^()]*\))?)', r'Math.trunc(\1)', code)
    code = code.replace('Mth.', 'Mth.')
    return code

def field_map(src, model):
    """this.field = this.parent.getChild("x") / root.getChild("x") → part key"""
    keys = {}
    for m in re.finditer(r'this\.(\w+)\s*=\s*(?:this\.(\w+)|(\w+))\.getChild\("(\w+)"\)', src):
        f, pf, rootv, name = m.groups()
        if pf and pf in keys: keys[f] = keys[pf] + '/' + name
        else: keys[f] = name
    return keys

HARNESS = r'''
const Mth = {sin: Math.sin, cos: Math.cos, abs: Math.abs, sqrt: Math.sqrt, PI: Math.PI, HALF_PI: Math.PI/2, TWO_PI: Math.PI*2,
  DEG_TO_RAD: Math.PI/180, RAD_TO_DEG: 180/Math.PI,
  lerp: (d, a, b) => a + d * (b - a), clamp: (v, a, b) => Math.min(Math.max(v, a), b), floor: Math.floor,
  wrapDegrees: (d) => { d = d % 360; if (d >= 180) d -= 360; if (d < -180) d += 360; return d; },
  atan2: Math.atan2, square: (x) => x*x, cosFromSin: (s, a) => Math.cos(a), frac: (x) => x - Math.floor(x), fastInvSqrt: (x)=>1/Math.sqrt(x)};
const Curve = {ease: function(t, ...kv) {
  if (t <= kv[0]) return kv[1];
  for (let i = 2; i < kv.length; i += 2) { if (t <= kv[i]) { const a = kv[i-2], b = kv[i]; let s = (t - a) / Math.max(1e-4, b - a); s = s*s*(3-2*s); return kv[i-1] + (kv[i+1]-kv[i-1])*s; } }
  return kv[kv.length-1]; }};
const Float = {MAX_VALUE: 3.4e38};
function deep() { const f = function() { return deep(); };
  return new Proxy(f, {get(_, k) { if (k === Symbol.toPrimitive) return () => 0; if (k === 'valueOf') return () => 0; return deep(); }, apply() { return deep(); }}); }
function mkEntity(p) {
  return new Proxy({}, {get(_, k) {
    if (typeof k === 'symbol') return undefined;
    if (k in p) { const v = p[k]; return (typeof v === 'number') ? (k.startsWith('get') || k.startsWith('is') ? (() => v) : v) : v; }
    if (k === 'tickCount' || k === 'hurtTime' || k === 'deathTime') return p[k] || 0;
    if (k.startsWith('get') || k.startsWith('is') || k.startsWith('has')) return (...a) => { const kk = k + (a.length > 1 || (a.length === 1 && Number.isInteger(a[0]) && k.match(/T$/)) ? '_' + a[0] : ''); return (kk in p) ? p[kk] : 0; };
    return deep(); }});
}
'''

def build_js(cls):
    src = open(SRC + cls + '.java', encoding='utf-8').read()
    model = Mo.load(cls)
    fmap = field_map(src, model)
    i = src.index('public void setupAnim(')
    sig_end = src.index(')', i)
    params = [p.strip().split()[-1] for p in src[i + len('public void setupAnim('):sig_end].split(',')]
    body, end = extract_block(src, sig_end)
    helpers = []
    for m in re.finditer(r'(?:private|public|protected)?\s*static\s+(?:float|double|int|boolean|void)\s+(\w+)\s*\(([^)]*)\)\s*\{', src):
        hb, _ = extract_block(src, m.start())
        ps = ', '.join(p.strip().split()[-1] for p in m.group(2).split(',') if p.strip())
        helpers.append(f'function {m.group(1)}({ps}) {{ with (H) {{ {java2js(hb)} }} }}')
    # private non-static float helpers (instance)
    for m in re.finditer(r'private\s+(?:float|double|int|boolean|void)\s+(\w+)\s*\(([^)]*)\)\s*\{', src):
        if m.group(1) in ('setupAnim',): continue
        hb, _ = extract_block(src, m.start())
        ps = ', '.join(p.strip().split()[-1] for p in m.group(2).split(',') if p.strip())
        helpers.append(f'H.{m.group(1)} = function({ps}) {{ with (H) {{ {java2js(hb)} }} }};')
    finit = []
    for m in re.finditer(r'^[ \t]*(?:private|protected|public)[ \t]+(?:final[ \t]+)?(?:float|int|double|boolean)(?:\[\])?[ \t]+([^;(\n]*=[^;\n]*);', src, re.M):
        decl = m.group(1)
        if 'getChild' in decl: continue
        finit.append('H.' + java2js(decl).strip().replace(', ', '; H.') + ';')
    js_body = java2js(body)
    fields = set(re.findall(r'\bModelPart\s+(\w+)\s*[;,=]', src)) | set(re.findall(r'ModelPart\s+(?:\w+\s*,\s*)+(\w+)\s*;', src))
    for decl in re.findall(r'(?:private|public|protected)?\s*(?:final\s+)?ModelPart\s+([\w\s,]+);', src):
        fields |= set(x.strip() for x in decl.split(','))
    fields = {f for f in fields if f and f.isidentifier() and len(f) > 2}
    def qualify(code):
        for f in sorted(fields, key=len, reverse=True):
            code = re.sub(r'(?<![.\w])' + f + r'\b(?!\s*\()', 'H.' + f, code)
        return code
    consts = []
    for m in re.finditer(r'^[ \t]*(?:private|protected|public)?[ \t]*static[ \t]+final[ \t]+(?:float|int|double|boolean)[ \t]+([^;(\n]*=[^;\n]*);', src, re.M):
        consts.append('var ' + java2js(m.group(1)).strip() + ';')
    helpers = consts + helpers
    js_body = re.sub(r'super\.setupAnim\([^;]*;', '', js_body)
    parts = {}
    for f, k in fmap.items():
        p = model['parts'].get(k)
        if p is None: continue
        parts[f] = dict(key=k, x=p.off[0], y=p.off[1], z=p.off[2], xRot=p.rot[0], yRot=p.rot[1], zRot=p.rot[2])
    js = HARNESS + f'''
const DEF = {json.dumps(parts)};
const H = {{}};
{chr(10).join(helpers)}
function setupAnim({', '.join(params)}) {{
with (H) {{
{js_body}
}}
}}
const input = JSON.parse(require('fs').readFileSync(0, 'utf8'));
const out = [];
for (const fr of input) {{
  for (const f in DEF) {{ const d = DEF[f]; H[f] = {{x: d.x, y: d.y, z: d.z, xRot: d.xRot, yRot: d.yRot, zRot: d.zRot, xScale: 1, yScale: 1, zScale: 1, visible: true}}; }}
  H.attackTime = fr.attackTime || 0; H.young = false; H.riding = false;
  if (!H.__init) {{ {chr(10).join(finit)} H.__init = 1; }}
  for (const f in DEF) {{ const d = DEF[f]; const P = H[f]; P.resetPose = () => {{ P.x = d.x; P.y = d.y; P.z = d.z; P.xRot = d.xRot; P.yRot = d.yRot; P.zRot = d.zRot; }}; }}
  const ALL = Object.keys(DEF).map(f => H[f]);
  H.root = () => ({{getAllParts: () => ({{toList: () => ALL, forEach: (fn) => ALL.forEach(fn)}})}});
  const e = mkEntity(fr.e || {{}});
  setupAnim.call(H, e, fr.limbAngle || 0, fr.limbDistance || 0, fr.age || 0, fr.headYaw || 0, fr.headPitch || 0);
  const o = {{}};
  for (const f in DEF) {{ const p = H[f]; o[DEF[f].key] = [p.x, p.y, p.z, p.xRot, p.yRot, p.zRot, p.xScale, p.yScale, p.zScale, p.visible ? 1 : 0]; }}
  out.push(o);
}}
process.stdout.write(JSON.stringify(out));
'''
    js = js.replace('this.', 'H.')
    path = f'/tmp/cine/js/{cls}.js'; os.makedirs('/tmp/cine/js', exist_ok=True)
    open(path, 'w').write(js)
    return path

def run(cls, frames):
    path = f'/tmp/cine/js/{cls}.js'
    if not os.path.exists(path): build_js(cls)
    r = subprocess.run(['node', path], input=json.dumps(frames), capture_output=True, text=True)
    if r.returncode != 0: raise RuntimeError(r.stderr[-3000:])
    return json.loads(r.stdout)

if __name__ == '__main__':
    import sys
    for c in sys.argv[1:]:
        build_js(c)
        try:
            out = run(c, [dict(limbAngle=3.0, limbDistance=0.8, age=40.0)])
            print(c, 'ok', len(out[0]))
        except Exception as ex:
            print(c, 'ERR', str(ex)[:1500])
