from pathlib import Path
import json, base64, importlib.util
ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/arms_and_armistice'
m=json.loads((ROOT/'tools/blockbench/flak_88/flak_88.bbmodel').read_text())
SCALE=3.5
# Lift the authored feet onto ground level; preserve the carriage's rotation axis.
def point(v): return [v[0]*SCALE,(v[1]+.05)*SCALE,v[2]*SCALE]
for e in m['elements']:
    for k in ('from','to','origin'):
        if k in e:e[k]=point(e[k])
    if 'inflate' in e:e['inflate']*=SCALE
for g in m['groups']:g['origin']=point(g['origin'])
spec=importlib.util.spec_from_file_location('ex',ROOT/'tools/export_panzer_2c.py')
ex=importlib.util.module_from_spec(spec);spec.loader.exec_module(ex);ex.export(m,'flak_88')
(A/'textures/entity/flak_88.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
# No authored animation clips: aiming uses the existing GeckoLib bone controller.
animations={name:{'loop':True,'animation_length':1,'bones':{}} for name in ('idle_animation','forward_animation','reverse_animation')}
(A/'animations/flak_88.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':animations},indent=2))
print('Exported Flak 88: '+str(len(m['elements']))+' cubes, embedded texture and idle clips.')
