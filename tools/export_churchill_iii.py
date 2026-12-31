from pathlib import Path
import json,base64,importlib.util
ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/arms_and_armistice'
m=json.loads((ROOT/'tools/blockbench/churchill_iii/churchill_iii.bbmodel').read_text())
SCALE=1.0 # Authored Blockbench units: 16 units per Minecraft block.
CENTER=[-2.56, -0.38566, -11.091665675]
def point(v):return [(x-c)*SCALE for x,c in zip(v,CENTER)]
# Wheel pivots in the author file are remote from their mesh. Center each axle.
es={e['uuid']:e for e in m['elements']};gs={g['uuid']:g for g in m['groups']}
def fix(nodes):
 for n in nodes:
  if not isinstance(n,dict):continue
  g=gs[n['uuid']]
  if g['name'].startswith('wheel_set'):
   cubes=[es[c] for c in n['children'] if isinstance(c,str)]
   if cubes:g['origin']=[(min(e['from'][i] for e in cubes)+max(e['to'][i] for e in cubes))/2 for i in range(3)]
  fix(n.get('children',[]))
fix(m['outliner'])
for e in m['elements']:
 for k in ('from','to','origin'):
  if k in e:e[k]=point(e[k])
 if 'inflate' in e:e['inflate']*=SCALE
for g in m['groups']:g['origin']=point(g['origin'])
spec=importlib.util.spec_from_file_location('ex',ROOT/'tools/export_panzer_2c.py');ex=importlib.util.module_from_spec(spec);spec.loader.exec_module(ex);ex.export(m,'churchill_iii')
(A/'textures/entity/churchill_iii.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
# Preserve the authored animation channels and names expected by the shared controller.
anims={}
for animation in m.get('animations',[]):
 bones={}
 for animator in animation.get('animators',{}).values():
  channels={}
  for k in sorted(animator.get('keyframes',[]),key=lambda k:k['time']):
   channel=k['channel']
   if channel not in ('position','rotation','scale'):continue
   v=[float(k['data_points'][0].get(axis,0)) for axis in ('x','y','z')]
   if channel=='position':v=[x*SCALE for x in v]
   value={'vector':v}
   if k.get('interpolation')=='catmullrom':value['easing']='catmullrom'
   channels.setdefault(channel,{})[str(k['time'])]=value
  if channels:bones[animator['name']]=channels
 name=animation['name'].replace('animation.','')+'_animation'
 anims[name]={'loop':True,'animation_length':max(1,animation['length']),'bones':bones}
assert {'forward_animation','reverse_animation','idle_animation'}<=anims.keys()
(A/'animations/churchill_iii.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':anims},indent=2))
print('Imported authored animations',list(anims))
