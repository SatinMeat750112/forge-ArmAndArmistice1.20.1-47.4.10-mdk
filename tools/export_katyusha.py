from pathlib import Path
import json,math,copy,base64,runpy,uuid,io
from PIL import Image
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
truck=json.loads((r.parent/'Katyusha.bbmodel').read_text(encoding='utf-8'));rocket=json.loads((r.parent/'m13 130mm katyusha rocket.bbmodel').read_text(encoding='utf-8'))
helper=(r/'tools/export_panzer_iv_hitboxes.py').read_text(encoding='utf-8');ns={'math':math};exec(helper[helper.index('def rotate'):helper.index('rows=[]')],ns);around=ns['around']
def maps(m):return ({b['uuid']:b for b in m['groups']},{e['uuid']:e for e in m['elements']})
tg,te=maps(truck);rg,re=maps(rocket)
def collect(node,gs,es,include=True):
 out=[]
 def walk(n,chain):
  if isinstance(n,dict):
   b=gs.get(n['uuid'],n);chain=chain+[b]
   for c in n.get('children',[]):walk(c,chain)
  elif es[n]['type']=='cube':
   e=es[n]
   for corner in range(8):
    p=[e['to' if corner&(1<<i) else 'from'][i] for i in range(3)]
    for b in [e]+chain[::-1]:p=around(p,b)
    out.append(p)
 if include:walk(node,[])
 else:
  for c in node.get('children',[]):walk(c,[])
 return out
def bounds(pts):return [min(p[i] for p in pts) for i in range(3)],[max(p[i] for p in pts) for i in range(3)]
holders=[]
def find(nodes):
 for n in nodes:
  if isinstance(n,dict):
   b=tg.get(n['uuid'],n)
   if 'rocket_place_holder' in b['name']:holders.append(n)
   else:find(n.get('children',[]))
find(truck['outliner']);assert len(holders)==16
rr=rocket['outliner'][0];root=rg[rr['uuid']];lo,hi=bounds(collect(rr,rg,re,False));plo,phi=bounds(collect(holders[0],tg,te,False))
ratios=[(phi[i]-plo[i])/(hi[i]-lo[i]) for i in range(3)];scale=ratios[2]
assert max(abs(x-scale) for x in ratios)<.02,ratios
print('Placeholder scale',scale,'ratios',ratios)
# Remove every placeholder mesh from the truck. Only actual ammunition is rendered.
removed=set();removedGroups=set()
def remember(n):
 if isinstance(n,dict):
  removedGroups.add(n['uuid'])
  for c in n.get('children',[]):remember(c)
 else:removed.add(n)
for n in holders:remember(n)
def strip(nodes):return [dict(n,children=strip(n.get('children',[]))) if isinstance(n,dict) else n for n in nodes if (n['uuid'] not in removedGroups if isinstance(n,dict) else n not in removed)]
truck['outliner']=strip(truck['outliner']);truck['elements']=[e for e in truck['elements'] if e['uuid'] not in removed];truck['groups']=[g for g in truck['groups'] if g['uuid'] not in removedGroups]
def findnode(nodes,name):
 for n in nodes:
  if isinstance(n,dict):
   if tg.get(n['uuid'],n)['name']==name:return n
   result=findnode(n.get('children',[]),name)
   if result:return result
launcher=findnode(truck['outliner'],'rocket_launcher');launchPivot=tg[launcher['uuid']]['origin'][:]
loaded=[]
for index,holder in enumerate(holders):
 hb=tg[holder['uuid']];m=copy.deepcopy(rocket);mapping={x['uuid']:str(uuid.uuid4()) for x in m['elements']+m['groups']};origin=hb['origin']
 def transform(p):return [origin[i]+scale*(p[i]-root['origin'][i]) for i in range(3)]
 for e in m['elements']:
  e['uuid']=mapping[e['uuid']]
  for key in ('from','to','origin'):
   if key in e:e[key]=transform(e[key])
  if 'inflate' in e:e['inflate']*=scale
  for f in e.get('faces',{}).values():
   if f.get('texture') is not None:f['uv']=[f['uv'][0],f['uv'][1]+512,f['uv'][2],f['uv'][3]+512];f['texture']=0
 for g in m['groups']:
  old=g['uuid'];g['uuid']=mapping[old];g['name']=f'loaded_rocket_{index}' if old==root['uuid'] else f'rocket_{index}_{g["name"]}';g['origin']=transform(g['origin'])
  if old==root['uuid']:g['rotation']=hb.get('rotation',[0,0,0])[:]
 def remap(nodes):
  return [dict(n,uuid=mapping[n['uuid']],children=remap(n.get('children',[]))) if isinstance(n,dict) else mapping[n] for n in nodes]
 nodes=remap(m['outliner']);truck['elements'].extend(m['elements']);truck['groups'].extend(m['groups']);launcher['children'].extend(nodes)
 mg,me=maps(m);pts=collect(nodes[0],mg,me);mn,mx=bounds(pts);loaded.append([(mn[i]+mx[i])/2 for i in range(3)])
# Normalize the vehicle around the wheels while keeping its authored scale.
wheelnode=findnode(truck['outliner'],'wheels');wp=collect(wheelnode,tg,te);mn,mx=bounds(wp);offset=[-(mn[0]+mx[0])/2,-mn[1],-(mn[2]+mx[2])/2]
def shift(p):return [p[i]+offset[i] for i in range(3)]
for g in truck['groups']:
 if g['name'] in ('front_wheel_set','back_wheel_set'):
  node=findnode(truck['outliner'],g['name']);mn,mx=bounds(collect(node,tg,te));g['origin']=[(mn[i]+mx[i])/2 for i in range(3)]
for e in truck['elements']:
 for key in ('from','to','origin'):
  if key in e:e[key]=shift(e[key])
for g in truck['groups']:g['origin']=shift(g['origin'])
# Both source textures use two pixels per logical UV unit.
assert truck['resolution']=={'width':512,'height':512}
assert rocket['resolution']=={'width':128,'height':128}
truck['resolution']={'width':512,'height':640}
ti=Image.open(io.BytesIO(base64.b64decode(truck['textures'][0]['source'].split(',',1)[1]))).convert('RGBA');ri=Image.open(io.BytesIO(base64.b64decode(rocket['textures'][0]['source'].split(',',1)[1]))).convert('RGBA');assert ti.size==(1024,1024) and ri.size==(256,256)
atlas=Image.new('RGBA',(1024,1280));atlas.paste(ti,(0,0));atlas.paste(ri,(0,1024));atlas.save(a/'textures/entity/katyusha.png')
ex=runpy.run_path(str(r/'tools/export_t34_57.py'))['export'];ex(truck,'katyusha')
# Projectile uses exactly the same uniform scale as its rack placeholder; nose points -Z.
for e in rocket['elements']:
 for key in ('from','to','origin'):
  if key in e:e[key]=[scale*(e[key][i]-(lo[i]+hi[i])/2) for i in range(3)]
 if 'inflate' in e:e['inflate']*=scale
for g in rocket['groups']:
 g['origin']=[scale*(g['origin'][i]-(lo[i]+hi[i])/2) for i in range(3)]
 if g['uuid']==root['uuid']:g['rotation']=[0,0,0];g['name']='m13_rocket'
ex(rocket,'m13_rocket');ri.save(a/'textures/entity/m13_rocket.png')
animations={'idle':{'loop':True,'animation_length':1,'bones':{}}}
for name,sign in [('forward',-1),('reverse',1)]:animations[name]={'loop':True,'animation_length':1,'bones':{b:{'rotation':{'0':[0,0,0],'.5':[sign*180,0,0],'1':[sign*360,0,0]}} for b in ['front_wheel_set','back_wheel_set']}}
(a/'animations/katyusha.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':animations},indent=2),encoding='utf-8')
metadata={'offset':offset,'scale':scale,'launcher':shift(launchPivot),'rockets':[shift(p) for p in loaded]}
(a/'hitboxes/katyusha_mounts.json').write_text(json.dumps(metadata,indent=2),encoding='utf-8');print(metadata)
