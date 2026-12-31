"""Export the Kubelwagen Blockbench model. Animation JSON is authored alongside the source project."""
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
        assert e['type'] == 'cube', 'Unexpected Colt geometry'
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
        'visible_bounds_width': 8, 'visible_bounds_height': 4, 'visible_bounds_offset': [0, 1, 0]
    }, 'bones': bones}]}
    write_json(GEO / f'{stage}.geo.json', out)
    texture(model, f'entity/{stage}')
    print(f'Stage {stage}: {len(seen)} cubes, {len(bones)} bones')

def texture(model, name):
    assert len(model['textures']) >= 1
    source = model['textures'][0]['source']
    assert source.startswith('data:image/png;base64,')
    path = ASSETS / f'textures/{name}.png'
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(base64.b64decode(source.split(',', 1)[1]))

def export_animations(model):
    animations = {}
    for animation in model.get('animations', []):
        bones = {}
        for animator in animation.get('animators', {}).values():
            channels = {}
            for keyframe in sorted((animator.get('keyframes') or []), key=lambda k: k['time']):
                channel = keyframe['channel']
                if channel not in ('position', 'rotation', 'scale'): continue
                point = keyframe['data_points'][0]
                vector = []
                for axis in ('x', 'y', 'z'):
                    value = point.get(axis, 1 if channel == 'scale' else 0)
                    try: value = float(value)
                    except (TypeError, ValueError): pass
                    vector.append(value)
                channels.setdefault(channel, {})[str(keyframe['time'])] = vector
            if channels: bones[animator['name']] = channels
        if bones:
            animations[animation['name']] = {'loop': animation.get('loop') == 'loop',
                'animation_length': animation.get('length', 0), 'bones': bones}
    write_json(ASSETS / 'animations/kubelwagen.animation.json',
               {'format_version': '1.8.0', 'animations': animations})


def prepare(model):
    model = copy.deepcopy(model)
    locators = {e['uuid'] for e in model['elements'] if e['type'] != 'cube'}
    model['elements'] = [e for e in model['elements'] if e['type'] == 'cube']
    def clean(node):
        if isinstance(node, str): return None if node in locators else node
        node['children'] = [v for c in node.get('children',[]) if (v := clean(c)) is not None]
        return node
    model['outliner'] = [v for n in model['outliner'] if (v := clean(n)) is not None]
    def transform(v): return [v[0], v[1]+.32844333, v[2]+2.90920611]
    for e in model['elements']:
        for k in ('from','to','origin'):
            if k in e: e[k]=transform(e[k])
    for g in model['groups']: g['origin']=transform(g['origin'])
    return model

if __name__ == '__main__':
    model = read('kubelwagen.bbmodel')
    export(prepare(model), 'kubelwagen')
    export_animations(model)
    path=ASSETS/'textures/entity/kubelwagen_desert.png'
    path.write_bytes(base64.b64decode(model['textures'][1]['source'].split(',',1)[1]))
    animation_path=ASSETS/'animations/kubelwagen.animation.json'
    animations=json.loads(animation_path.read_text())
    animations['animations'].setdefault('idle', {'loop':True,'animation_length':1,'bones':{}})
    write_json(animation_path,animations)
