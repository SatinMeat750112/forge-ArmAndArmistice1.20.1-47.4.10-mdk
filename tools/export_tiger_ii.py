from pathlib import Path
import json,math,re,shutil,runpy,copy,base64
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
source=r.parent/'Tiger II (H).bbmodel';m=json.loads(source.read_text(encoding='utf-8'));shutil.copy2(source,a/'geo/tiger_ii.bbmodel')
# Convert the small authored model to the heavy tank scale and normalize side names.
for v in m['elements']+m['groups']:
 for k in ('origin','from','to'):
  if k in v:v[k]=[x*3 for x in v[k]]
 if 'inflate' in v:v['inflate']*=3
for v in m['groups']:
 n=v['name'].replace('right','TEMP').replace('left','right').replace('TEMP','left')
 v['name']=n.replace('rt_','lt') if n.startswith('rt_') else n.replace('lt_','rt') if n.startswith('lt_') else n
# Both halves of the barrel share one elevation pivot.
def merge(nodes):
 byname={g['uuid']:g['name'] for g in m['groups']}
 children={byname[n['uuid']]:n for n in nodes if isinstance(n,dict)}
 if 'gun2' in children:
  children['gun']['children'].extend(children['gun2']['children'])
  nodes.remove(children['gun2'])
 for n in nodes:
  if isinstance(n,dict):merge(n['children'])
merge(m['outliner'])
# Close both loops in spatial order. Remove overlapping links on the return bend and bottom.
order={'rt':[2,3,4,5,6,1]+list(range(7,34))+list(range(35,46)),
       'lt':[i for i in range(1,47) if i not in (5,35)]}
removed=set()
for g in m['groups']:
 for side,sequence in order.items():
  if re.fullmatch(side+r'[0-9]+',g['name']):
   index=int(g['name'][2:])
   if index in sequence:g['name']=side+str(sequence.index(index)+1)
   else:removed.add(g['uuid'])
def prune(nodes):
 for node in nodes[:]:
  if isinstance(node,dict):
   if node['uuid'] in removed:
    removed.update(node['children'])
    nodes.remove(node)
   else:prune(node['children'])
prune(m['outliner'])
m['elements']=[v for v in m['elements'] if v['uuid'] not in removed]
# Reuse the exact element transform conventions of the existing hitbox exporters.
helper=(r/'tools/export_panzer_iv_hitboxes.py').read_text(encoding='utf-8')
ns={"math":math};exec(helper[helper.index('def rotate'):helper.index('rows=[]')],ns);around=ns['around']
g={v['uuid']:v for v in m['groups']};e={v['uuid']:v for v in m['elements']};rows=[];trackCorners=[]
def scan(nodes,parents=[]):
 for n in nodes:
  if isinstance(n,dict):scan(n.get('children',[]),parents+[g.get(n['uuid'],n)]);continue
  v=e[n]
  if v.get('type')!='cube' or not v.get('export',True):continue
  def transform(p):
   for b in [v]+parents[::-1]:p=around(p,b)
   return p
  names=[b['name'] for b in parents];center=transform([(v['from'][i]+v['to'][i])/2 for i in range(3)])
  axes=[]
  for i in range(3):
   p=[(v['from'][k]+v['to'][k])/2 for k in range(3)];p[i]+=1;t=transform(p);axes.append([t[k]-center[k] for k in range(3)])
  motion='gun' if 'gun' in names else 'turret' if 'turret' in names else 'hull';part='GUN' if motion=='gun' else 'TURRET' if motion=='turret' else 'HULL'
  if 'mg34' in names:motion='roof_mg'
  if v['name']=='internal_turret_hull_machine_gun':motion='gun'
  if 'tracks' in names:
   part='RIGHT_TRACK' if center[0]>0 else 'LEFT_TRACK'
   for corner in range(8):trackCorners.append(transform([v['to' if corner&(1<<i) else 'from'][i] for i in range(3)]))
  rows.append(dict(name=v['name'],uuid=n,motion=motion,part=part,mm=20 if part in ('GUN','LEFT_TRACK','RIGHT_TRACK') else 120 if part=='TURRET' else 100,center=center,axes=axes,half=[abs(v['to'][i]-v['from'][i])/32+v.get('inflate',0)/16+.01 for i in range(3)]))
scan(m['outliner'])
off=[-(min(p[0] for p in trackCorners)+max(p[0] for p in trackCorners))/2,-min(p[1] for p in trackCorners),-(min(p[2] for p in trackCorners)+max(p[2] for p in trackCorners))/2]
def world(p):return [(p[0]+off[0])/16,(p[1]+off[1])/16,-(p[2]+off[2])/16]
for row in rows:
 row['center']=world(row['center']);row['axes']=[[v[0],v[1],-v[2]] for v in row['axes']]
(a/'hitboxes/tiger_ii.json').write_text(json.dumps(rows,indent=2),encoding='utf-8')
# The motion generator below expects this conventional resource name.

shifted=copy.deepcopy(m)
for v in shifted['elements']:
 for key in ('from','to','origin'):
  if key in v:v[key]=[v[key][i]+off[i] for i in range(3)]
for v in shifted['groups']:v['origin']=[v['origin'][i]+off[i] for i in range(3)]
def shift(ns):
 for n in ns:
  if isinstance(n,dict):
   if 'origin' in n:n['origin']=[n['origin'][i]+off[i] for i in range(3)]
   shift(n.get('children',[]))
shift(shifted['outliner'])
exporter=runpy.run_path(str(r/'tools/export_t34_57.py'));exporter['export'](shifted,'tiger_ii')
(a/'textures/entity/tiger_ii.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
(a/'animations/tiger_ii.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{v+'_animation':{'loop':True,'animation_length':1,'bones':{}} for v in ['idle','forward','reverse']}}),encoding='utf-8')
pivots={name:world(next(v for v in m['groups'] if v['name']==group)['origin']) for name,group in [('root','tiger_ii_h'),('turret','turret'),('gun','gun')]}
(a/'hitboxes/tiger_ii_pivots.json').write_text(json.dumps(pivots,indent=2),encoding='utf-8')
print('Offset',off,'pivots',pivots)
# Generate common motion metadata in hitbox coordinates from the complete authored hierarchy.
groups={g['uuid']:g for g in m['groups']};els={e['uuid']:e for e in m['elements']};motion={};membership={}
def rot(v,angle):
 x,y,z=v;c=math.cos(angle);s=math.sin(angle);return [x,y*c-z*s,y*s+z*c]
def around(p,b):
 o=b.get('origin',[0,0,0]);x,y,z=[p[i]-o[i] for i in range(3)]
 for axis,deg in enumerate(b.get('rotation',[0,0,0])):
  c=math.cos(math.radians(deg));ss=math.sin(math.radians(deg))
  if axis==0:y,z=y*c-z*ss,y*ss+z*c
  elif axis==1:x,z=x*c+z*ss,-x*ss+z*c
  else:x,y=x*c-y*ss,x*ss+y*c
 return [x+o[0],y+o[1],z+o[2]]

def world(p):return [(p[0]+off[0])/16,(p[1]+off[1])/16,-(p[2]+off[2])/16]
def descendants(ns):
 for n in ns:
  if isinstance(n,dict):yield from descendants(n.get('children',[]))
  else:yield els[n]
def walk(ns,parents=[]):
 for n in ns:
  if not isinstance(n,dict):continue
  g=groups[n['uuid']];name=g['name'];link=re.fullmatch(r'(rt|lt)([1-9]|[1-4][0-9]|5[0-4])',name);wheel=any(t in name for t in ('wheel','sprocket','drive'))
  if link or wheel:
   points=[]
   for e in descendants(n.get('children',[])):
    membership[e['uuid']]=name
   # A link's center is obtained from the actual transformed cube centers, not arbitrary editor pivots.
   def collect(ns,chain):
    for v in ns:
     if isinstance(v,dict):collect(v.get('children',[]),chain+[groups[v['uuid']]])
     else:
      e=els[v]
      for corner in range(8):
       p=[e['to' if corner&(1<<i) else 'from'][i] for i in range(3)]
       for b in [e]+chain[::-1]:p=around(p,b)
       points.append(world(p))
   collect(n.get('children',[]),parents+[g])
   if not points:continue
   center=[sum(p[i] for p in points)/len(points) for i in range(3)]
   pivot=g['origin'][:]
   for b in parents[::-1]:pivot=around(pivot,b)
   # Nested half-turn wrappers are used for links 30 onward.
   child=n.get('children',[])[0];angle=g.get('rotation',[0,0,0])[0]
   while isinstance(child,dict) and child.get('children'):
    angle+=groups[child['uuid']].get('rotation',[0,0,0])[0];child=child.get('children',[])[0]
   motion[name]=dict(center=center,pivot=world(pivot),angle=-math.radians(angle),base=-math.radians(g.get('rotation',[0,0,0])[0]),side='right' if (link and link[1]=='rt') or (wheel and center[0]>0) else 'left',link=bool(link),radius=max(.1,(max(p[1] for p in points)-min(p[1] for p in points))/2))
  walk(n.get('children',[]),parents+[g])
walk(m['outliner'])
assert all(f'{side}{i}' in motion for side in ('rt','lt') for i in range(1,45))
(a/'hitboxes/tiger_ii_motion.json').write_text(json.dumps(motion,indent=2),encoding='utf-8')

p=a/'hitboxes/tiger_ii.json';boxes=json.loads(p.read_text(encoding='utf-8'))
for b in boxes:
 if b['uuid'] in membership:
  b['motion']=membership[b['uuid']];b['part']='RIGHT_TRACK' if motion[b['motion']]['side']=='right' else 'LEFT_TRACK'
p.write_text(json.dumps(boxes,indent=2),encoding='utf-8')
# Old timeline animations must not fight movement-driven link transforms.
p=a/'animations/tiger_ii.animation.json';d=json.loads(p.read_text(encoding='utf-8'))
for anim in d['animations'].values():
 anim['bones']={};anim['loop']=True;anim['animation_length']=1
p.write_text(json.dumps(d,indent=2),encoding='utf-8')
print('Imported',len(motion),'moving bones;',sum(b['motion'] in motion for b in boxes),'moving element hitboxes')


