"""Export the US and Soviet Blockbench uniforms, omitting non-export mannequin cubes."""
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
        assert e['type'] == 'cube', 'Unexpected uniform geometry'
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
    # Bind authored leg panels to GeckoLib's canonical moving armor bones.
    # Reparenting leaves their rest-position cube coordinates intact.
    by_name = {bone['name']: bone for bone in bones}
    for side in ('Left', 'Right'):
        armor = by_name.get(f'armor{side}Leg')
        biped = by_name.get(f'biped{side}Leg')
        if armor and biped:
            armor['pivot'] = biped['pivot'][:]
        for bone in bones:
            if bone['name'].startswith(f'armor{side}Leg') and bone['name'] != f'armor{side}Leg':
                bone['parent'] = f'armor{side}Leg'
    # Make the cape follow the renderer's animated torso.
    if 'cape' in by_name and 'armorBody' in by_name:
        by_name['cape']['parent'] = 'armorBody'
    resolution = model['resolution']
    out = {'format_version': '1.12.0', 'minecraft:geometry': [{'description': {
        'identifier': f'geometry.{stage}',
        'texture_width': resolution['width'], 'texture_height': resolution['height'],
        'visible_bounds_width': 3, 'visible_bounds_height': 3, 'visible_bounds_offset': [0, 1, 0]
    }, 'bones': bones}]}
    write_json(GEO / f'{stage}.geo.json', out)
    texture(model, f'armor/{stage}')
    print(f'Stage {stage}: {len(seen)} cubes, {len(bones)} bones')

def texture(model, name):
    assert len(model['textures']) == 1
    source = model['textures'][0]['source']
    assert source.startswith('data:image/png;base64,')
    path = ASSETS / f'textures/{name}.png'
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(base64.b64decode(source.split(',', 1)[1]))

if __name__ == '__main__':
    export(read('m1943 US uniform.bbmodel'), 'm1943_us_uniform')
    export(read('494th Infafntry Regiment (USSR) uniform.bbmodel'), 'ussr_494th_infantry_uniform')

    export(read('56th guards reconnaisance company ussr.bbmodel'), 'ussr_56th_guards_uniform')
