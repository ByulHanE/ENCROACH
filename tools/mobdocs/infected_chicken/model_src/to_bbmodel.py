"""Java 모델(Mo.load) → Blockbench .bbmodel (modded_entity, 박스 UV) — 텍스처 포함"""
import sys, json, uuid, base64, io, math, numpy as np
sys.path.insert(0, '/tmp/cine')
import models as Mo
from PIL import Image
J, TEX, OUT, NAME = sys.argv[1:5]
m = Mo.load(J); P = m['parts']
def U(): return str(uuid.uuid4())
els = []; outl = []
def conv(v): return [round(-v[0], 4), round(24 - v[1], 4), round(v[2], 4)]
def group(key, pabs):
    p = P[key]; ab = pabs + p.off
    g = dict(name=key.split('/')[-1], origin=conv(ab), rotation=[round(-math.degrees(p.rot[0]), 4), round(-math.degrees(p.rot[1]), 4), round(math.degrees(p.rot[2]), 4)],
             color=0, uuid=U(), export=True, mirror_uv=False, isOpen=False, locked=False, visibility=True, autouv=0, children=[])
    for i, c in enumerate(p.cubes):
        lo = ab + c['min']; hi = lo + c['size']
        fr = [round(-hi[0], 4), round(24 - hi[1], 4), round(lo[2], 4)]; to = [round(-lo[0], 4), round(24 - lo[1], 4), round(hi[2], 4)]
        e = dict(name='%s_%d' % (g['name'], i), box_uv=True, rescale=False, locked=False, render_order='default', allow_mirror_modeling=True,
                 **{'from': fr}, to=to, autouv=0, color=1, inflate=float(c['infl'][0]), origin=g['origin'], uv_offset=[int(c['u']), int(c['v'])],
                 mirror_uv=bool(c.get('mirror', False)), faces={k: dict(uv=[0, 0, 0, 0], texture=0) for k in ('north', 'east', 'south', 'west', 'up', 'down')},
                 type='cube', uuid=U())
        els.append(e); g['children'].append(e['uuid'])
    for ch in p.children: g['children'].append(group(ch, ab))
    return g
for k, p in P.items():
    if p.parent is None: outl.append(group(k, np.zeros(3)))
img = Image.open(TEX); buf = io.BytesIO(); img.save(buf, 'PNG')
bb = dict(meta=dict(format_version='4.10', model_format='modded_entity', box_uv=True), name=NAME, model_identifier=NAME, modded_entity_version='Mojang', modded_entity_flip_y=True,
          visible_box=[1, 1, 0], variable_placeholders='', variable_placeholder_buttons=[], timeline_setups=[], unhandled_root_fields={},
          resolution=dict(width=m['tw'], height=m['th']), elements=els, outliner=outl,
          textures=[dict(path='', name=NAME + '.png', folder='', namespace='', id='0', width=img.width, height=img.height, uv_width=m['tw'], uv_height=m['th'],
                         particle=False, render_mode='default', render_sides='auto', frame_time=1, frame_order_type='loop', frame_order='', frame_interpolate=False,
                         visible=True, internal=True, saved=True, uuid=U(), relative_path='textures/' + NAME + '.png', source='data:image/png;base64,' + base64.b64encode(buf.getvalue()).decode())],
          animations=[])
json.dump(bb, open(OUT, 'w'), ensure_ascii=False, indent=1)
print('bones', sum(1 for _ in P), 'cubes', len(els))
