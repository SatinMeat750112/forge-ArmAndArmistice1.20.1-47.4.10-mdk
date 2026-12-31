from pathlib import Path
import json,math,shutil,collections
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
source=r/'tools/blockbench/churchill_iii/churchill_iii.bbmodel';m=json.loads(source.read_text(encoding='utf-8'))
g={v['uuid']:v for v in m['groups']};e={v['uuid']:v for v in m['elements']};scale=1/16; origin=[-2.56, -0.38566, -11.091665675]
def rotate(v,rot):
 x,y,z=v
 for axis,deg in enumerate(rot):
  c=math.cos(math.radians(deg));s=math.sin(math.radians(deg))
  if axis==0:y,z=y*c-z*s,y*s+z*c
  elif axis==1:x,z=x*c+z*s,-x*s+z*c
  else:x,y=x*c-y*s,x*s+y*c
 return [x,y,z]
def around(v,obj):
 o=obj.get('origin',[0,0,0]);v=rotate([v[i]-o[i] for i in range(3)],obj.get('rotation',[0,0,0]));return [v[i]+o[i] for i in range(3)]
def world(v):return [(v[0]-origin[0])*scale,(v[1]-origin[1])*scale,-(v[2]-origin[2])*scale]
rows=[]
armor={'top_track_armor':19,'hull_side_armor':76,'front_track_armor':19,'back_track_armor':19,'turret_side_and_rear_armor':76,'front_armor':89,'rear_armor':50,'front_turret_armor':89,'main_gun_elements':20,'bottom_armor':16,'front_lower_angled_armor':89,'upper_front_angled_armor':89,'top_armor':19,'front_slanted_armor':89,'main_gun_machine_gun':10}
def walk(nodes,parents=[]):
 for n in nodes:
  if isinstance(n,dict): walk(n.get('children',[]),parents+[g.get(n['uuid'],n)]);continue
  v=e[n];name=v['name']
  names=[p['name'].lower().replace(' ','_') for p in parents]
  is_track='tracks' in names
  is_main_gun='gun' in names
  is_gun=is_main_gun or any('machine_gun' in n for n in names)
  if (name not in armor and not is_track and not is_gun) or not v.get('export',True) or v.get('type')!='cube':continue
  chain=[v]+parents[::-1]
  def transform(p):
   for b in chain:p=around(p,b)
   return world(p)
  center=[(v['from'][i]+v['to'][i])/2 for i in range(3)];c=transform(center)
  axes=[]
  for i in range(3):
   p=center[:];p[i]+=1/scale;t=transform(p);axes.append([t[k]-c[k] for k in range(3)])
  names=[p['name'] for p in parents];motion='gun' if 'gun' in names else 'turret' if 'turret' in names else 'hull'
  part='GUN' if motion=='gun' else 'TURRET' if motion=='turret' else 'FRONT_ARMOR' if name in ('front_armor','front_lower_angled_armor','upper_front_angled_armor','front_slanted_armor') else 'HULL'
  if is_track:part='LEFT_TRACK' if c[0]<0 else 'RIGHT_TRACK'
  elif is_gun:part='GUN'
  rows.append(dict(name=name,uuid=n,motion=motion,part=part,mm=armor.get(name,20),center=c,axes=axes,half=[abs(v['to'][i]-v['from'][i])*scale/2+v.get('inflate',0)*scale+.01 for i in range(3)]))
walk(m['outliner']);out=a/'hitboxes/churchill_iii.json';out.parent.mkdir(exist_ok=True);out.write_text(json.dumps(rows,indent=2))
print('Exported',len(rows),'named element boxes')
print(collections.Counter(v['name'] for v in rows))

# Pivots share the model export normalization; do not infer from hitbox bounds.
pivots={name:world(next(g for g in m["groups"] if g["name"]==bone)["origin"]) for name,bone in [("root","churchill_iii"),("turret","turret"),("gun","gun")]}
(a/"hitboxes/churchill_iii_pivots.json").write_text(json.dumps(pivots,indent=2))
print(pivots)
