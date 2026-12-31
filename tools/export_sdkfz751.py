from pathlib import Path
import json,math,re,runpy,base64,shutil
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
source=Path.home()/'OneDrive/Desktop/Truck and Half Tracks for armistice/sdkfz751.geo.bbmodel'
m=json.loads(source.read_text(encoding='utf-8'));g={b['uuid']:b for b in m['groups']};els={e['uuid']:e for e in m['elements']}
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
fix_wheels(m['outliner'])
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
  b=g[n['uuid']];name=b['name'];link=re.fullmatch(r'(rt|lt)([0-9]+)',name);wheel='wheel' in name and name not in ('wheels','steering_wheel')
  if link or wheel:
   pts=points(n.get('children',[]),parents+[b]);pivot=b['origin'][:]
   for parent in parents[::-1]:pivot=around(pivot,parent)
   center=world([sum(p[i] for p in pts)/len(pts) for i in range(3)])
   motion[name]={'center':center,'pivot':world(pivot),'angle':-math.radians(sum(x.get('rotation',[0,0,0])[0] for x in parents+[b])),'base':-math.radians(b.get('rotation',[0,0,0])[0]),'side':'right' if (link and link[1]=='rt') or (wheel and center[0]>0) else 'left','link':bool(link),'radius':max(.1,(max(p[1] for p in pts)-min(p[1] for p in pts))/32)}
  walk(n.get('children',[]),parents+[b])
walk(m['outliner']);assert all(f'{s}{i}' in motion for s in ('lt','rt') for i in range(1,46))
runpy.run_path(str(r/'tools/export_t34_57.py'))['export'](m,'sdkfz751')
(a/'textures/entity/sdkfz751.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
(a/'hitboxes/sdkfz751_motion.json').write_text(json.dumps(motion,indent=2),encoding='utf-8')
(a/'animations/sdkfz751.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{n:{'loop':True,'animation_length':1,'bones':{}} for n in ('forward','reverse','idle')}},indent=2),encoding='utf-8')
shutil.copy2(source,a/'geo/sdkfz751.geo.bbmodel')
pts=points(m['outliner'],[]);print('Motion bones',len(motion),'offset Y',dy,'world bounds', [min(world(p)[i] for p in pts) for i in range(3)],[max(world(p)[i] for p in pts) for i in range(3)])
