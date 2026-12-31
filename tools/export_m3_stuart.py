from pathlib import Path
import json,base64,importlib.util
ROOT=Path(__file__).resolve().parents[1];A=ROOT/'src/main/resources/assets/arms_and_armistice'
m=json.loads((ROOT/'tools/blockbench/m3_stuart/m3_stuart.bbmodel').read_text())
SCALE=2.24*16/47.856
CENTER=(-.69744,.14780813,26.545654325)
def point(v):return [(x-c)*SCALE for x,c in zip(v,CENTER)]
for e in m['elements']:
    for k in ('from','to','origin'):
        if k in e:e[k]=point(e[k])
    if 'inflate' in e:e['inflate']*=SCALE
for g in m['groups']:g['origin']=point(g['origin'])
spec=importlib.util.spec_from_file_location('ex',ROOT/'tools/export_panzer_2c.py');ex=importlib.util.module_from_spec(spec);spec.loader.exec_module(ex);ex.export(m,'m3_stuart')
p=A/'geo/m3_stuart.geo.json';geo=json.loads(p.read_text());bones=geo['minecraft:geometry'][0]['bones']
for b in bones:
    if 'parent' not in b:b['parent']='m3_stuart_root'
gun=next(b for b in bones if b['name']=='gun')
bones.insert(0,{'name':'m3_stuart_root','pivot':[0,0,0]});p.write_text(json.dumps(geo,indent=2))
(A/'textures/entity/m3_stuart.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
animations={}
for a in m['animations']:
    ab={}
    for animator in a.get('animators',{}).values():
        ch={}
        for k in sorted(animator.get('keyframes',[]), key=lambda frame: float(frame['time'])):
            if k['channel'] not in ('position','rotation','scale'):continue
            v=[float(k['data_points'][0].get(x,0)) for x in ('x','y','z')]
            if k['channel']=='position':v=[x*SCALE for x in v]
            ch.setdefault(k['channel'],{})[str(k['time'])]={'vector':v}
        if ch:ab[animator['name']]=ch
    animations[a['name'].replace('.animation','_animation')]={'loop':True,'animation_length':max(1,a['length']),'bones':ab}
(A/'animations/m3_stuart.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':animations},indent=2))
print('gun physics', [gun['pivot'][0]/16,gun['pivot'][1]/16,-gun['pivot'][2]/16]);print('muzzle',-point([0,0,-14.88623])[2]/16);print('turret',[(b['pivot'][0]/16,b['pivot'][1]/16,-b['pivot'][2]/16) for b in bones if b['name']=='turret'])

tan=json.loads((ROOT/'tools/blockbench/m3_stuart/m3_stuart_tan.bbmodel').read_text());(A/'textures/entity/m3_stuart_tan.png').write_bytes(base64.b64decode(tan['textures'][0]['source'].split(',',1)[1]))
