"""Export the flag pole geometry, animations and flag texture variants."""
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
        assert e['type'] == 'cube', 'Unexpected flag pole geometry'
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
    write_json(ASSETS / 'animations/tiger_h1_var2.animation.json', {'format_version':'1.8.0', 'animations':animations})


if __name__ == '__main__':
    model = read('tiger_h1_var2.bbmodel')
    camo_source = read('tiger_h1_var2_camo_source.bbmodel')
    # Locators are authoring markers, not renderable cubes. Retain them in the source.
    for element in model['elements']:
        if element.get('type') != 'cube': element['export'] = False
    offset = [1.20966, -0.25696, 8.280460009]
    for element in model['elements']:
        for key in ('from','to','origin'):
            if key in element: element[key] = [v+d for v,d in zip(element[key],offset)]
    for group in model.get('groups',[]):
        group['origin'] = [v+d for v,d in zip(group['origin'],offset)]
    def shift(nodes):
        for node in nodes:
            if isinstance(node,dict):
                if 'origin' in node: node['origin'] = [v+d for v,d in zip(node['origin'],offset)]
                shift(node.get('children',[]))
    shift(model['outliner'])
    export(model,'tiger_h1_var2')
    for animation in model.get('animations',[]):
        if animation['name'] == 'idle.animation':
            animation['length'] = max(1,animation['length'])
            animation['loop'] = 'loop'
    export_animations(model)
    # Transfer old camouflage UVs by stable cube UUID onto the newly scaled geometry.
    camo = copy.deepcopy(model)
    old = {element['uuid']:element for element in camo_source['elements']}
    assert set(old) == {element['uuid'] for element in camo['elements'] if element.get('type') == 'cube'}
    for element in camo['elements']:
        if element.get('type') != 'cube': continue
        previous=old[element['uuid']]
        assert not previous.get('box_uv'), 'Camouflage transfer requires explicit face UVs'
        element['faces']=copy.deepcopy(previous['faces'])
        element['box_uv']=False
    camo['resolution']=camo_source['resolution']
    export(camo,'tiger_h1_var2_camo')
    for name in ('tiger_h1_var2','tiger_h1_var2_camo'):
        path=GEO/f'{name}.geo.json'
        geometry=json.loads(path.read_text(encoding='utf-8'))
        bones=geometry['minecraft:geometry'][0]['bones']
        for bone in bones:
            if 'parent' not in bone: bone['parent']='tiger_var2_root'
        bones.insert(0,{'name':'tiger_var2_root','pivot':[0,0,0]})
        write_json(path,geometry)
    textures=[('tiger_h1_var2',model['textures'][0]),
              ('tiger_h1_var2_desert',camo_source['textures'][1]),
              ('tiger_h1_var2_forest',camo_source['textures'][2])]
    for name,texture in textures:
        path=ASSETS/f'textures/entity/{name}.png'
        path.parent.mkdir(parents=True,exist_ok=True)
        path.write_bytes(base64.b64decode(texture['source'].split(',',1)[1]))
