from pathlib import Path
import json,base64,importlib.util,math
ROOT=Path(__file__).resolve().parents[1]; A=ROOT/'src/main/resources/assets/arms_and_armistice'
m=json.loads((ROOT/'tools/blockbench/panther_g/panther_g.bbmodel').read_text())
SCALE=3.27*16/61.35212; CENTER=(1.82492,-.7309819098,-8.9954635632)
def point(v):return [(x-c)*SCALE for x,c in zip(v,CENTER)]
# Authored hull MG pivot was at the hull origin. Set its pivot at the ball mount.
# Roof MG elevation pivot is lifted onto the barrel axis to avoid orbital muzzle motion.
for g in m['groups']:
    if g['name']=='hull_machine_gun':g['origin']=[12.415465,25.32786,-51.82961]
    if g['name']=='mg34':g['origin']=[-4.114255,54.352125,-3.87426]
    if g['name'].startswith('in') and g['name'][2:].isdigit() or g['name']=='in':
        idx=int(g['name'][2:] or '1'); z=[-47.090235,-23.555695,-.832685,21.565705][(idx-1)%4]
        g['origin']=[g['origin'][0],7.01961,z]
for e in m['elements']:
    for k in ('from','to','origin'):
        if k in e:e[k]=point(e[k])
    if 'inflate' in e:e['inflate']*=SCALE
for g in m['groups']:g['origin']=point(g['origin'])
spec=importlib.util.spec_from_file_location('ex',ROOT/'tools/export_panzer_2c.py');ex=importlib.util.module_from_spec(spec);spec.loader.exec_module(ex);ex.export(m,'panther_g')
p=A/'geo/panther_g.geo.json';geo=json.loads(p.read_text());bones=geo['minecraft:geometry'][0]['bones']
# Root origin matches the physics chassis origin.
next(b for b in bones if b['name']=='panther_g')['pivot']=[0,0,0]
p.write_text(json.dumps(geo,indent=2))
(A/'textures/entity/panther_g.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
wheels=[b for b in bones if (b['name'].startswith(('out','in','road_wheel')) and not b.get('parent','').startswith('road_wheel'))]
animations={'idle_animation':{'loop':True,'animation_length':1,'bones':{}}}
for name,angle in [('forward_animation',360),('reverse_animation',-360)]:
    animations[name]={'loop':True,'animation_length':1.5,'bones':{b['name']:{'rotation':{'0':[0,0,0],'1.5':[angle,0,0]}} for b in wheels}}
(A/'animations/panther_g.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':animations},indent=2))
def physics(v):
    p=point(v);return [-p[0]/16,p[1]/16,-p[2]/16]
coords={g['name']:physics([(g['origin'][i]/SCALE+CENTER[i]) for i in range(3)]) for g in m['groups'] if g['name'] in ['turret','gun','mg34','hull_machine_gun']}
for n,v in [('muzzle',[1.906075,39.643355,-94.86536]),('roof_muzzle',[-4.114255,54.352125,-18.8036]),('hull_muzzle',[12.415465,25.32786,-58.88997]),('commander',[-4.11419,50.12931,3.75418])]:coords[n]=physics(v)
(ROOT/'tools/blockbench/panther_g/coordinates.json').write_text(json.dumps(coords,indent=2))
print(coords);print('Animated wheel groups',len(wheels))
