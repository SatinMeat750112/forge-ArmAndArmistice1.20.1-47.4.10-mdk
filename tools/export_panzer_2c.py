"""Export the Panzer 2C Blockbench model for GeckoLib."""
from pathlib import Path
import base64
import copy
import json

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/arms_and_armistice'
GEO = ASSETS / 'geo'

def read(name):
    return json.loads((GEO / name).read_text(encoding='utf-8'))

def write_json(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + '\n', encoding='utf-8')

def size(cube):
    return [round(b-a, 5) for a, b in zip(cube['from'], cube['to'])]

def pivot(v):
    return [-v[0], v[1], v[2]]

def rotation(v):
    return [-v[0], -v[1], v[2]]

def export(model, stage):
    elements = {e['uuid']: e for e in model['elements']}
    groups = {g['uuid']: g for g in model.get('groups', [])}
    bones, seen, names = [], set(), set()
    def cube(e):
        assert e['type'] == 'cube', 'Unexpected Panzer geometry'
        result = {'origin': [-e['to'][0], e['from'][1], e['from'][2]], 'size': size(e), 'uv': {}}
        if any(e.get('rotation', [])):
            result.update(pivot=pivot(e['origin']), rotation=rotation(e['rotation']))
        if e.get('inflate'): result['inflate'] = e['inflate']
        if e.get('box_uv'):
            result['uv'] = e.get('uv_offset', [0, 0])
            if e.get('mirror_uv'): result['mirror'] = True
            return result
        for side, face in e['faces'].items():
            if face.get('texture') is None: continue
            assert not face.get('rotation'), 'Rotated UV face needs explicit conversion'
            u, v, u2, v2 = face['uv']
            result['uv'][side] = ({'uv': [u2, v2], 'uv_size': [u-u2, v-v2]} if side in ('up', 'down')
                                  else {'uv': [u, v], 'uv_size': [u2-u, v2-v]})
        assert result['uv'], 'Untextured cube'
        return result
    def group(node, parent=None):
        g = groups.get(node['uuid'], node)
        if not g.get('export', True): return
        name = g.get('name', 'bone')
        if name in names: name += '_' + str(len(names))
        names.add(name)
        bone = {'name': name, 'pivot': pivot(g.get('origin', [0, 0, 0]))}
        if parent: bone['parent'] = parent
        if any(g.get('rotation', [])): bone['rotation'] = rotation(g['rotation'])
        children = node.get('children', [])
        cubes = []
        for child in children:
            if isinstance(child, str):
                e = elements[child]
                if e.get('export', True): cubes.append(cube(e)); seen.add(child)
        if cubes: bone['cubes'] = cubes
        bones.append(bone)
        for child in children:
            if isinstance(child, dict): group(child, name)
    loose = []
    for node in model['outliner']:
        if isinstance(node, dict): group(node)
        elif elements[node].get('export', True): loose.append(cube(elements[node])); seen.add(node)
    if loose: bones.append({'name': 'root_loose', 'pivot': [0, 0, 0], 'cubes': loose})
    assert len(seen) == sum(e.get('export', True) for e in model['elements']), 'Missing exported cubes'
    resolution = model['resolution']
    out = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
        'identifier': f'geometry.{stage}',
        'texture_width': resolution['width'], 'texture_height': resolution['height'],
        'visible_bounds_width': 14, 'visible_bounds_height': 6, 'visible_bounds_offset': [0, 2, 0]
    }, 'bones': bones}]}
    write_json(GEO / f'{stage}.geo.json', out)

    print(f'Stage {stage}: {len(seen)} cubes, {len(bones)} bones')

def export_animations(model):
    animations = {}
    for a in model.get('animations', []):
        bones = {}
        for animator in a.get('animators', {}).values():
            channels = {}
            for k in sorted((animator.get('keyframes') or []), key=lambda k: k['time']):
                if k['channel'] not in ('position', 'rotation', 'scale'): continue
                v = [float(k['data_points'][0].get(axis, 0)) for axis in ('x', 'y', 'z')]
                value = {'vector': v}
                if k.get('interpolation') == 'catmullrom': value['easing'] = 'catmullrom'
                elif k.get('easing'): value['easing'] = k['easing']
                channels.setdefault(k['channel'], {})[str(k['time'])] = value
            if channels: bones[animator['name']] = channels
        animations[a['name'].replace('.animation', '_animation')] = {'loop': 'hold_on_last_frame' if a.get('loop') == 'hold' else a.get('loop') == 'loop',
                'animation_length': a['length'], 'bones': bones}
    write_json(ASSETS / 'animations/panzer_2c.animation.json', {'format_version':'1.8.0', 'animations':animations})



if __name__ == '__main__':
    model = json.loads((ROOT / 'tools/blockbench/panzer2c.bbmodel').read_text(encoding='utf-8'))
    # Locators are reference points, not renderable cubes.
    locators = {e['uuid'] for e in model['elements'] if e.get('type') == 'locator'}
    model['elements'] = [e for e in model['elements'] if e['uuid'] not in locators]
    def strip_locators(nodes):
        return [dict(n, children=strip_locators(n.get('children', []))) if isinstance(n, dict) else n
                for n in nodes if isinstance(n, dict) or n not in locators]
    model['outliner'] = strip_locators(model['outliner'])
    # Measured rotated hull bounds: center on X/Z and place the tracks on ground.
    offset = [-1.22253, .112, -.33925]
    for element in model['elements']:
        for key in ('from', 'to', 'origin'):
            if key in element: element[key] = [v+d for v,d in zip(element[key],offset)]
    for group in model.get('groups', []):
        group['origin'] = [v+d for v,d in zip(group['origin'],offset)]
    def shift(nodes):
        for node in nodes:
            if isinstance(node, dict):
                if 'origin' in node: node['origin'] = [v+d for v,d in zip(node['origin'],offset)]
                shift(node.get('children', []))
    shift(model['outliner'])
    export(model, 'panzer_2c')
    path = GEO / 'panzer_2c.geo.json'
    geometry = json.loads(path.read_text(encoding='utf-8'))
    bones = geometry['minecraft:geometry'][0]['bones']
    for bone in bones:
        if 'parent' not in bone: bone['parent'] = 'panzer_2c_root'
    bones.insert(0, {'name':'panzer_2c_root', 'pivot':[0,0,0]})
    write_json(path, geometry)
    for animation in model.get('animations', []):
        if animation['name'] == 'idle.animation':
            animation['length'] = 1
            animation['loop'] = 'loop'
    export_animations(model)
    path = ASSETS / 'textures/entity/panzer_2c.png'
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(base64.b64decode(model['textures'][0]['source'].split(',',1)[1]))
