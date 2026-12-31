from pathlib import Path
import json,base64,importlib.util
ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/arms_and_armistice'
m=json.loads((ROOT/'tools/blockbench/matilda_ii/matilda_ii.bbmodel').read_text())
SCALE=2.59*16/56.84
CENTER=(0,-.49,-4.10188838)
def point(v):return [(x-c)*SCALE for x,c in zip(v,CENTER)]
# Repair the gun's remote edit pivot to the barrel axis at its mounting point.
for g in m['groups']:
    if g['name']=='gun':g['origin']=[.1225,37.24,-28.175]
for e in m['elements']:
    for k in ('from','to','origin'):
        if k in e:e[k]=point(e[k])
    if 'inflate' in e:e['inflate']*=SCALE
for g in m['groups']:g['origin']=point(g['origin'])
spec=importlib.util.spec_from_file_location('ex',ROOT/'tools/export_panzer_2c.py');ex=importlib.util.module_from_spec(spec);spec.loader.exec_module(ex);ex.export(m,'matilda_ii')
p=A/'geo/matilda_ii.geo.json';geo=json.loads(p.read_text());bones=geo['minecraft:geometry'][0]['bones']
for b in bones:
    if 'parent' not in b:b['parent']='matilda_root'
bones.insert(0,{'name':'matilda_root','pivot':[0,0,0]});p.write_text(json.dumps(geo,indent=2))
(A/'textures/entity/matilda_ii.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
# Nested opposite-side wheels inherit their parent's rotation about the same axle.
wheels=[b['name'] for b in bones if b['name'].startswith(('road_wheel_set','sprocket_set')) and not b.get('parent','').startswith(('road_wheel_set','sprocket_set'))]
animations={'idle_animation':{'loop':True,'animation_length':1,'bones':{}}}
for name,angle in [('forward_animation',360),('reverse_animation',-360)]:
    animations[name]={'loop':True,'animation_length':1.5,'bones':{b:{'rotation':{'0':[0,0,0],'1.5':[angle,0,0]}} for b in wheels}}
(A/'animations/matilda_ii.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':animations},indent=2))
for name in ('turret','gun'):
    b=next(b for b in bones if b['name']==name);print(name,'physics',[b['pivot'][0]/16,b['pivot'][1]/16,-b['pivot'][2]/16])
print('muzzleZ',-point([0,0,-65.17])[2]/16,'wheels',len(wheels))
