from pathlib import Path
import json,math,shutil,collections
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
source=a/'geo/panzer_iv_f2.bbmodel';m=json.loads(source.read_text(encoding='utf-8'))
g={v['uuid']:v for v in m['groups']};e={v['uuid']:v for v in m['elements']};off=[.1075,.363438786884,13.8]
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
def world(v):return [(v[0]+off[0])/16,(v[1]+off[1])/16,-(v[2]+off[2])/16]
rows=[]
armor={'belly_armor':10,'side_hull_armor':30,'top_armor':10,'track_armor':10,'left_upper_verticle_hull_armor':30,'top_slanted_front_armor':50,'left_upper_slanted_armor':30,'verticle_front_lower_armor':50,'right_upper_verticle_armor':30,'front_turret_armor':50,'top_turret_armor':10,'turret_side_armor':30,'front_angled_turret_armor':50,'turrete_mantlet':50,'Cupola':50,'main_gun_barrel':20}
def walk(nodes,parents=[]):
 for n in nodes:
  if isinstance(n,dict): walk(n.get('children',[]),parents+[g.get(n['uuid'],n)]);continue
  v=e[n];name=v['name']
  names=[p['name'].lower().replace(' ','_') for p in parents]
  is_track='tracks' in names
  is_main_gun='main_gun' in names
  is_gun=is_main_gun or any('machine_gun' in n for n in names)
  if (name not in armor and not is_track and not is_gun) or not v.get('export',True) or v.get('type')!='cube':continue
  chain=[v]+parents[::-1]
  def transform(p):
   for b in chain:p=around(p,b)
   return world(p)
  center=[(v['from'][i]+v['to'][i])/2 for i in range(3)];c=transform(center)
  axes=[]
  for i in range(3):
   p=center[:];p[i]+=16;t=transform(p);axes.append([t[k]-c[k] for k in range(3)])
  names=[p['name'] for p in parents];motion='gun' if 'main_gun' in names else 'turret' if 'turret' in names else 'hull'
  part='GUN' if motion=='gun' else 'TURRET' if motion=='turret' else 'FRONT_ARMOR' if name in ('top_slanted_front_armor','verticle_front_lower_armor') else 'HULL'
  if is_track:part='LEFT_TRACK' if c[0]<0 else 'RIGHT_TRACK'
  elif is_gun:part='GUN'
  rows.append(dict(name=name,uuid=n,motion=motion,part=part,mm=armor.get(name,20),center=c,axes=axes,half=[abs(v['to'][i]-v['from'][i])/32+v.get('inflate',0)/16+.01 for i in range(3)]))
walk(m['outliner']);out=a/'hitboxes/panzer_iv_f2.json';out.parent.mkdir(exist_ok=True);out.write_text(json.dumps(rows,indent=2))
print('Exported',len(rows),'named element boxes')
print(collections.Counter(v['name'] for v in rows))
