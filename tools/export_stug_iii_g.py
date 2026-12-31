from pathlib import Path
import json, base64, importlib.util
import numpy as np
ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/arms_and_armistice'
m=json.loads((ROOT/'tools/blockbench/stug_iii_g/stug_iii_g.bbmodel').read_text(encoding='utf-8'))
# The authored hull is approximately 111 model units wide. Scale to 2.95 metres.
SCALE=2.95*16/111.11772116
CENTER=(-.40335,-.25162945,-39.0)
def point(v): return [(x-c)*SCALE for x,c in zip(v,CENTER)]
for e in m['elements']:
    for k in ('from','to','origin'):
        if k in e:e[k]=point(e[k])
    if 'inflate' in e:e['inflate']*=SCALE
for g in m['groups']:g['origin']=point(g['origin'])
spec=importlib.util.spec_from_file_location('ex',ROOT/'tools/export_panzer_2c.py');ex=importlib.util.module_from_spec(spec);spec.loader.exec_module(ex)
ex.export(m,'stug_iii_g')
p=A/'geo/stug_iii_g.geo.json';geo=json.loads(p.read_text());bones=geo['minecraft:geometry'][0]['bones']
for b in bones:
    if 'parent' not in b:b['parent']='stug_root'
gun=next(b for b in bones if b['name']=='gun')
bones.insert(0,{'name':'stug_root','pivot':[0,0,0]})
bones.append({'name':'stug_mount','parent':gun['parent'],'pivot':gun['pivot'][:]});gun['parent']='stug_mount'
# Recenter wheel animation pivots on their meshes; source pivots are remote edit pivots.
wheels=[]
for b in bones:
    if (b['name'].startswith('road_wheels') and b['name'] not in ('road_wheels7','road_wheels8') or b['name']=='sprocket' or b['name'].startswith('roller_wheel_set')) and b.get('cubes'):
        cs=b['cubes'];lo=[min(c['origin'][i] for c in cs) for i in range(3)];hi=[max(c['origin'][i]+c['size'][i] for c in cs) for i in range(3)]
        b['pivot']=[(x+y)/2 for x,y in zip(lo,hi)];wheels.append(b['name'])
p.write_text(json.dumps(geo,indent=2))
for i,name in enumerate(('stug_iii_g','stug_iii_g_winter')):
    (A/f'textures/entity/{name}.png').write_bytes(base64.b64decode(m['textures'][i]['source'].split(',',1)[1]))
animations={'idle_animation':{'loop':True,'animation_length':1,'bones':{}}}
for name,angle in [('forward_animation',360),('reverse_animation',-360)]:
    animations[name]={'loop':True,'animation_length':1.5,'bones':{b:{'rotation':{'0':[0,0,0],'1.5':[angle,0,0]}} for b in wheels}}
(A/'animations/stug_iii_g.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':animations},indent=2))
print('Gun physics pivot',[-gun['pivot'][0]/16,gun['pivot'][1]/16,-gun['pivot'][2]/16])
print('Gun geo pivot',gun['pivot'],'muzzle Z',-point([0,0,-189.77343])[2]/16,'animated wheel groups',len(wheels))
