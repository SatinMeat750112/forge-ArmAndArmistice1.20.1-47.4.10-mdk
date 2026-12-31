from pathlib import Path
import json,math,re,runpy,base64,shutil
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
source=Path.home()/'OneDrive/Desktop/Tanks For Armistice Craft/Mark V Tank.bbmodel'
m=json.loads(source.read_text(encoding='utf-8'));root={'name':'mark_v_root','uuid':'generated-mark-v-root','origin':[0,0,0],'rotation':[0,0,0]};m['groups'].append(root);m['outliner']=[dict(root,children=m['outliner'])];g={b['uuid']:b for b in m['groups']};els={e['uuid']:e for e in m['elements']}
helper=(r/'tools/export_panzer_iv_hitboxes.py').read_text(encoding='utf-8');ns={'math':math};exec(helper[helper.index('def rotate'):helper.index('rows=[]')],ns);around=ns['around']
def points(nodes,chain):
 out=[]
 for n in nodes:
  if isinstance(n,dict):out+=points(n.get('children',[]),chain+[g[n['uuid']]])
  else:
   e=els[n]
   if e.get('type')!='cube' or not e.get('export',True):continue
   for c in range(8):
    p=[e['to' if c&(1<<i) else 'from'][i] for i in range(3)]
    for b in [e]+chain[::-1]:p=around(p,b)
    out.append(p)
 return out
# Resolve wheel axle centers from their geometry rather than stale editor pivots.
def fix_wheels(nodes):
 for node in nodes:
  if not isinstance(node,dict):continue
  bone=g[node['uuid']]
  if 'wheel' in bone['name'] and bone['name'] not in ('wheels','steering_wheel'):
   assert not any(bone.get('rotation',[0,0,0])),bone['name']
   pts=points(node.get('children',[]),[])
   bone['origin']=[(min(p[i] for p in pts)+max(p[i] for p in pts))/2 for i in range(3)]
  fix_wheels(node.get('children',[]))
# Collect editor references separately from the visible hierarchy.
internal=set()
def visible(nodes,hidden=False):
 result=[]
 for n in nodes:
  if isinstance(n,dict):
   hide=hidden or 'internal' in g[n['uuid']]['name'].lower()
   children=visible(n['children'],hide)
   if not hide:result.append(dict(n,children=children))
  elif hidden or 'internal' in els[n]['name'].lower():internal.add(n)
  else:result.append(n)
 return result
render_nodes=visible(m['outliner'])
fix_wheels(render_nodes)
allpoints=points(render_nodes,[]);dy=-min(p[1] for p in allpoints)
for e in m['elements']:
 for k in ('from','to','origin'):
  if k in e:e[k][1]+=dy
for b in m['groups']:b['origin'][1]+=dy
def world(p):return [p[0]/16,p[1]/16,-p[2]/16]
motion={}
def walk(nodes,parents=[]):
 for n in nodes:
  if not isinstance(n,dict):continue
  b=g[n['uuid']];name=b['name'];link=re.fullmatch(r'(rt|lt)([0-9]+)',name);wheel='wheel' in name and name not in ('wheels','steering_wheel')
  if link or wheel:
   pts=points(n.get('children',[]),parents+[b]);pivot=b['origin'][:]
   for parent in parents[::-1]:pivot=around(pivot,parent)
   center=world([sum(p[i] for p in pts)/len(pts) for i in range(3)])
   motion[name]={'center':center,'pivot':world(pivot),'angle':-math.radians(sum(x.get('rotation',[0,0,0])[0] for x in parents+[b])),'base':-math.radians(b.get('rotation',[0,0,0])[0]),'side':'right' if (link and link[1]=='rt') or (wheel and center[0]>0) else 'left','link':bool(link),'radius':max(.1,(max(p[1] for p in pts)-min(p[1] for p in pts))/32)}
  walk(n.get('children',[]),parents+[b])
walk(m['outliner']);assert all(f'{s}{i}' in motion for s in ('lt','rt') for i in range(1,70))
runpy.run_path(str(r/'tools/export_t34_57.py'))['export'](dict(m,outliner=render_nodes,elements=[e for e in m['elements'] if e['uuid'] not in internal]),'mark_v')
geo_path=a/'geo/mark_v.geo.json';geo=json.loads(geo_path.read_text());next(b for b in geo['minecraft:geometry'][0]['bones'] if b['name']=='mark_v_root')['pivot']=[0,0,0]
bones=geo['minecraft:geometry'][0]['bones']
if not any(b['name']=='british_markings' for b in bones):
 bones.extend(json.loads((r/'tools/mark_v_markings.json').read_text()))
geo_path.write_text(json.dumps(geo,separators=(',',':')),encoding='utf-8')
(a/'textures/entity/mark_v.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
(a/'hitboxes/mark_v_motion.json').write_text(json.dumps(motion,indent=2),encoding='utf-8')
(a/'animations/mark_v.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{n:{'loop':True,'animation_length':1,'bones':{}} for n in ('forward','reverse','idle')}},indent=2),encoding='utf-8')
shutil.copy2(source,a/'geo/mark_v.geo.bbmodel')
pts=points(m['outliner'],[]);print('Motion bones',len(motion),'offset Y',dy,'world bounds', [min(world(p)[i] for p in pts) for i in range(3)],[max(world(p)[i] for p in pts) for i in range(3)])

# Element armor/collision follows exactly the same gun and track transforms.
rows=[];systems=[];mounts={}
def boxes(nodes,parents=[]):
 for node in nodes:
  if isinstance(node,dict):
   b=g[node['uuid']]
   if 'gun' in b['name']:mounts[b['name']]=world(b['origin'])
   boxes(node.get('children',[]),parents+[b]);continue
  e=els[node]
  if e.get('type')!='cube' or not e.get('export',True):continue
  def transform(p):
   for b in [e]+parents[::-1]:p=around(p,b)
   return world(p)
  raw=[(e['from'][i]+e['to'][i])/2 for i in range(3)];center=transform(raw);axes=[]
  for i in range(3):
   p=raw[:];p[i]+=16;q=transform(p);axes.append([q[k]-center[k] for k in range(3)])
  name=next((b['name'] for b in parents[::-1] if b['name'] in motion or b['name'].startswith(('mark_v_gun','mark_v_machinegun','gun_noz'))),'hull')
  part=('RIGHT_TRACK' if motion[name]['side']=='right' else 'LEFT_TRACK') if name in motion else 'GUN' if 'gun' in name else 'HULL'
  (systems if node in internal else rows).append({'name':e['name'],'motion':name,'part':part,'mm':8 if 'TRACK' in part else 12,'center':center,'axes':axes,'half':[abs(e['to'][i]-e['from'][i])/32+e.get('inflate',0)/16+.01 for i in range(3)]})
boxes(m['outliner'])
# GeckoLib negates the exported X before applying its 180-degree entity rotation.
# Use the rendered side for both halves of each sponson assembly.
for row in rows:
 if row['motion'].startswith(('mark_v_gun_', 'gun_noz')):
  row['center'][0]*=-1
  for axis in row['axes']:axis[0]*=-1
for name,pivot in mounts.items():
 if name.startswith(('mark_v_gun_', 'gun_noz')):pivot[0]*=-1
assert len(systems)==5
(a/'hitboxes/mark_v_internal.json').write_text(json.dumps(systems,indent=2),encoding='utf-8')
(a/'hitboxes/mark_v.json').write_text(json.dumps(rows,indent=2),encoding='utf-8')
(a/'hitboxes/mark_v_mounts.json').write_text(json.dumps(mounts,indent=2),encoding='utf-8');print(mounts)
