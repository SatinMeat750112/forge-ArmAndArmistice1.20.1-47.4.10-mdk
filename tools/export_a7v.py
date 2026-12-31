from pathlib import Path
import json,math,re,runpy,base64,shutil
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
source=Path.home()/'OneDrive/Documents/A7V  Sturmpanzerwagen.bbmodel'
m=json.loads(source.read_text(encoding='utf-8'));root={'name':'a7v_root','uuid':'generated-mark-v-root','origin':[0,0,0],'rotation':[0,0,0]};m['groups'].append(root);m['outliner']=[dict(root,children=m['outliner'])];g={b['uuid']:b for b in m['groups']};els={e['uuid']:e for e in m['elements']}
# Source is a miniature (~0.87 m wide); fit a usable full-sized hull (~3.03 m).
SCALE=3.5
for element in m['elements']:
 for key in ('from','to','origin'):
  if key in element:element[key]=[v*SCALE for v in element[key]]
 if 'inflate' in element:element['inflate']*=SCALE
for bone in m['groups']:bone['origin']=[v*SCALE for v in bone['origin']]
# The saved right belt is labeled lt38..lt74; normalize the exported names only.
for bone in m['groups']:
 match=re.fullmatch(r'lt(\d+)',bone['name'])
 if match and int(match[1])>37:bone['name']='rt'+str(int(match[1])-37)
MG_NAMES=['back_machine_gun_left','back_machine_gun_right','machine_gun_left4','machine_gun_right','machine_gun_left2','machine_gun_right4']
def wrap_mounts(nodes):
 for index,node in enumerate(nodes):
  if not isinstance(node,dict):continue
  b=g[node['uuid']]
  if b['name'] in MG_NAMES:
   i=MG_NAMES.index(b['name']);origin=b['origin'][:]
   if i>=4:origin[0]=(-1 if i==4 else 1)*4.375*SCALE
   wrapper={'name':'a7v_mg_'+str(i),'uuid':'a7v-mount-'+str(i),'origin':origin,'rotation':[0,0,0]}
   m['groups'].append(wrapper);g[wrapper['uuid']]=wrapper;nodes[index]=dict(wrapper,children=[node])
  else:wrap_mounts(node.get('children',[]))
wrap_mounts(m['outliner'])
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
# Several editor groups contain multiple physical axles. Keep each circular
# assembly on its authored cube-rotation axis rather than averaging their bounds.
def split_axles(nodes):
 result=[]
 for node in nodes:
  if not isinstance(node,dict):result.append(node);continue
  bone=g[node['uuid']]
  if ('wheel' in bone['name'] or 'sprocket' in bone['name']):
   assert not any(bone.get('rotation',[0,0,0])),bone['name']
   buckets={}
   for child in node.get('children',[]):
    assert isinstance(child,str),('Nested running gear needs explicit transform',bone['name'])
    element=els[child];assert 'origin' in element,(bone['name'],child)
    key=tuple(round(v,7) for v in element['origin'])
    buckets.setdefault(key,[]).append(child)
   for index,(axis,children) in enumerate(buckets.items()):
    name=bone['name'] if index==0 else bone['name']+'_axle'+str(index+1)
    split=dict(bone,name=name,uuid=bone['uuid']+'-axle-'+str(index),origin=list(axis))
    m['groups'].append(split);g[split['uuid']]=split;result.append(dict(split,children=children))
  else:
   split_axles(node.get('children',[]));result.append(node)
 nodes[:]=result
split_axles(m['outliner'])
allpoints=points(m['outliner'],[]);dy=-min(p[1] for p in allpoints)
for e in m['elements']:
 for k in ('from','to','origin'):
  if k in e:e[k][1]+=dy
for b in m['groups']:b['origin'][1]+=dy
def world(p):return [p[0]/16,p[1]/16,-p[2]/16]
motion={}
def walk(nodes,parents=[]):
 for n in nodes:
  if not isinstance(n,dict):continue
  b=g[n['uuid']];name=b['name'];link=re.fullmatch(r'(rt|lt)([0-9]+)',name);wheel=('wheel' in name or 'sprocket' in name) and name not in ('wheels','steering_wheel')
  if link or wheel:
   pts=points(n.get('children',[]),parents+[b]);pivot=b['origin'][:]
   for parent in parents[::-1]:pivot=around(pivot,parent)
   center=world([sum(p[i] for p in pts)/len(pts) for i in range(3)])
   motion[name]={'center':center,'pivot':world(pivot),'angle':-math.radians(sum(x.get('rotation',[0,0,0])[0] for x in parents+[b])),'base':-math.radians(b.get('rotation',[0,0,0])[0]),'side':'right' if (link and link[1]=='rt') or (wheel and center[0]>0) else 'left','link':bool(link),'radius':max(.1,(max(p[1] for p in pts)-min(p[1] for p in pts))/32)}
  walk(n.get('children',[]),parents+[b])
walk(m['outliner']);assert all(f'{s}{i}' in motion for s in ('lt','rt') for i in range(1,38))
runpy.run_path(str(r/'tools/export_t34_57.py'))['export'](m,'a7v')
geo_path=a/'geo/a7v.geo.json';geo=json.loads(geo_path.read_text());next(b for b in geo['minecraft:geometry'][0]['bones'] if b['name']=='a7v_root')['pivot']=[0,0,0];geo_path.write_text(json.dumps(geo,separators=(',',':')),encoding='utf-8')
(a/'textures/entity/a7v.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
(a/'hitboxes/a7v_motion.json').write_text(json.dumps(motion,indent=2),encoding='utf-8')
(a/'animations/a7v.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{n:{'loop':True,'animation_length':1,'bones':{}} for n in ('forward','reverse','idle')}},indent=2),encoding='utf-8')
shutil.copy2(source,a/'geo/a7v.geo.bbmodel')
pts=points(m['outliner'],[]);print('Motion bones',len(motion),'offset Y',dy,'world bounds', [min(world(p)[i] for p in pts) for i in range(3)],[max(world(p)[i] for p in pts) for i in range(3)])

# Element armor/collision follows exactly the same gun and track transforms.
rows=[];mounts={}
def boxes(nodes,parents=[]):
 for node in nodes:
  if isinstance(node,dict):
   b=g[node['uuid']]
   if (b['name']=='gun' or b['name'].startswith('a7v_mg_')):mounts[b['name']]=world(b['origin'])
   boxes(node.get('children',[]),parents+[b]);continue
  e=els[node]
  if e.get('type')!='cube' or not e.get('export',True):continue
  def transform(p):
   for b in [e]+parents[::-1]:p=around(p,b)
   return world(p)
  raw=[(e['from'][i]+e['to'][i])/2 for i in range(3)];center=transform(raw);axes=[]
  for i in range(3):
   p=raw[:];p[i]+=16;q=transform(p);axes.append([q[k]-center[k] for k in range(3)])
  name=next((b['name'] for b in parents[::-1] if b['name'] in motion or (b['name']=='gun' or b['name'].startswith('a7v_mg_'))),'hull')
  part=('RIGHT_TRACK' if motion[name]['side']=='right' else 'LEFT_TRACK') if name in motion else 'GUN' if name=='gun' or name.startswith('a7v_mg_') else 'HULL'
  rows.append({'name':e['name'],'motion':name,'part':part,'mm':8 if 'TRACK' in part else 30 if center[2]>2.975 else 15,'center':center,'axes':axes,'half':[abs(e['to'][i]-e['from'][i])/32+e.get('inflate',0)/16+.01 for i in range(3)]})
boxes(m['outliner'])
(a/'hitboxes/a7v.json').write_text(json.dumps(rows,indent=2),encoding='utf-8')
(a/'hitboxes/a7v_mounts.json').write_text(json.dumps(mounts,indent=2),encoding='utf-8');print(mounts)
