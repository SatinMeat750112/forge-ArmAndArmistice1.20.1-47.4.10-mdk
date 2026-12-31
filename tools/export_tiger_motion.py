import json,math,re,shutil,runpy,copy
from pathlib import Path
r=Path(r"C:/Users/Nicholas/OneDrive/Documents/forge-ArmsAndArmistice1.20.1-47.4.10-mdk");a=r/'src/main/resources/assets/arms_and_armistice';j=r/'src/main/java/net/satinmeat750112/armsandarmistice'
old=json.loads((a/'geo/tiger_h1_var2.bbmodel').read_text(encoding='utf-8'));m=json.loads(Path(r"C:/Users/Nicholas/OneDrive/Documents/Tiger H1 VAR2.bbmodel").read_text(encoding='utf-8'))
camo=json.loads((a/'geo/tiger_h1_var2_camo_source.bbmodel').read_text(encoding='utf-8'));byid={e['uuid']:e for e in camo['elements']}
def uv(e):return json.dumps(e.get('faces',{}),sort_keys=True)
uvmap={uv(e):byid[e['uuid']] for e in old['elements'] if e['uuid'] in byid}
for e in m['elements']:
 if e['uuid'] not in byid:
  assert uv(e) in uvmap,'No camouflage UV mapping for '+e['uuid']
  c=copy.deepcopy(uvmap[uv(e)]);c['uuid']=e['uuid'];byid[e['uuid']]=c
camo['elements']=[byid[e['uuid']] for e in m['elements'] if e.get('type')=='cube']
(a/'geo/tiger_h1_var2_camo_source.bbmodel').write_text(json.dumps(camo),encoding='utf-8')
shutil.copy2(r.parent/'Tiger H1 VAR2.bbmodel',a/'geo/tiger_h1_var2.bbmodel')
runpy.run_path(str(r/'tools/export_tiger_var2.py'),run_name='__main__')
# Generate common motion metadata in hitbox coordinates from the complete authored hierarchy.
groups={g['uuid']:g for g in m['groups']};els={e['uuid']:e for e in m['elements']};off=[1.20966,-.25696,8.280460009];motion={};membership={}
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
  g=groups[n['uuid']];name=g['name'];link=re.fullmatch(r'(rt|lt)([1-9]|[1-4][0-9]|50)',name);wheel=re.fullmatch(r'(left|right)_wheel_(.+)',name)
  if name in ('wheel15','wheel16','wheel18'):wheel=re.fullmatch(r'(left|right)_wheel_(.+)','right_wheel_child')
  if name=='right_wheel_8':wheel=None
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
   motion[name]=dict(center=center,pivot=world(pivot),angle=-math.radians(angle),base=-math.radians(g.get('rotation',[0,0,0])[0]),side='right' if (link and link[1]=='rt') or (wheel and wheel[1]=='right') else 'left',link=bool(link),radius=max(.1,(max(p[1] for p in points)-min(p[1] for p in points))/2))
  walk(n.get('children',[]),parents+[g])
walk(m['outliner'])
assert all(f'{side}{i}' in motion for side in ('rt','lt') for i in range(1,51))
(a/'hitboxes/tiger_motion.json').write_text(json.dumps(motion,indent=2),encoding='utf-8')
runpy.run_path(str(r/'tools/export_tiger_hitboxes.py'),run_name='__main__')
p=a/'hitboxes/tiger_h1_var2.json';boxes=json.loads(p.read_text(encoding='utf-8'))
for b in boxes:
 if b['uuid'] in membership:
  b['motion']=membership[b['uuid']];b['part']='RIGHT_TRACK' if motion[b['motion']]['side']=='right' else 'LEFT_TRACK'
p.write_text(json.dumps(boxes,indent=2),encoding='utf-8')
# Old timeline animations must not fight movement-driven link transforms.
p=a/'animations/tiger_h1_var2.animation.json';d=json.loads(p.read_text(encoding='utf-8'))
for anim in d['animations'].values():
 anim['bones']={};anim['loop']=True;anim['animation_length']=1
p.write_text(json.dumps(d,indent=2),encoding='utf-8')
print('Imported',len(motion),'moving bones;',sum(b['motion'] in motion for b in boxes),'moving element hitboxes')


