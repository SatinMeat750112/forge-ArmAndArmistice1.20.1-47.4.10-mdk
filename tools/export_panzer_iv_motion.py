import json,math,re,shutil,runpy
from pathlib import Path
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
source=r.parent/'Panzer IV F2.bbmodel'
shutil.copy2(source,a/'geo/panzer_iv_f2.bbmodel')
m=json.loads(source.read_text(encoding='utf-8'))
runpy.run_path(str(r/'tools/export_panzer_iv_f2.py'),run_name='__main__')
# Generate common motion metadata in hitbox coordinates from the complete authored hierarchy.
groups={g['uuid']:g for g in m['groups']};els={e['uuid']:e for e in m['elements']};off=[.1075,.363438786884,13.8];motion={};membership={}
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
  g=groups[n['uuid']];name=g['name'];link=re.fullmatch(r'(rt|lt)([1-9]|[1-4][0-9]|50)',name);wheel=any(t in name for t in ('road_wheel','roller_wheel','sprocket','drive'))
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
assert all(f'{side}{i}' in motion for side in ('rt','lt') for i in range(1,51))
(a/'hitboxes/panzer_iv_motion.json').write_text(json.dumps(motion,indent=2),encoding='utf-8')
runpy.run_path(str(r/'tools/export_panzer_iv_hitboxes.py'),run_name='__main__')
p=a/'hitboxes/panzer_iv_f2.json';boxes=json.loads(p.read_text(encoding='utf-8'))
for b in boxes:
 if b['uuid'] in membership:
  b['motion']=membership[b['uuid']];b['part']='RIGHT_TRACK' if motion[b['motion']]['side']=='right' else 'LEFT_TRACK'
p.write_text(json.dumps(boxes,indent=2),encoding='utf-8')
# Old timeline animations must not fight movement-driven link transforms.
p=a/'animations/panzer_iv_f2.animation.json';d=json.loads(p.read_text(encoding='utf-8'))
for anim in d['animations'].values():
 anim['bones']={};anim['loop']=True;anim['animation_length']=1
p.write_text(json.dumps(d,indent=2),encoding='utf-8')
print('Imported',len(motion),'moving bones;',sum(b['motion'] in motion for b in boxes),'moving element hitboxes')


