from pathlib import Path
import json,math,copy,base64,runpy,shutil
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice';j=r/'src/main/java/net/satinmeat750112/armsandarmistice'
m=json.loads((r.parent/'GAZ-64.bbmodel').read_text(encoding='utf-8'));shutil.copy2(r.parent/'GAZ-64.bbmodel',a/'geo/gaz64.bbmodel')
g={v['uuid']:v for v in m['groups']};els={v['uuid']:v for v in m['elements']}
helper=(r/'tools/export_panzer_iv_hitboxes.py').read_text(encoding='utf-8');ns={'math':math};exec(helper[helper.index('def rotate'):helper.index('rows=[]')],ns);around=ns['around']
points={};seats={}
def walk(nodes,parents=[]):
 for n in nodes:
  if isinstance(n,dict):walk(n.get('children',[]),parents+[g[n['uuid']]]);continue
  e=els[n]
  if e['type']=='locator':
   p=e['position']
   for b in parents[::-1]:p=around(p,b)
   seats[e['name']]=p;continue
  for c in range(8):
   p=[e['to' if c&(1<<i) else 'from'][i] for i in range(3)]
   for b in [e]+parents[::-1]:p=around(p,b)
   for b in parents:points.setdefault(b['name'],[]).append(p)
walk(m['outliner'])
allp=points['gaz64'];center=[(min(p[i] for p in allp)+max(p[i] for p in allp))/2 for i in range(3)];center[1]=min(p[1] for p in points['wheels'])
def shift(p):return [p[i]-center[i] for i in range(3)]
def world(p):p=shift(p);return [p[0]/16,p[1]/16,-p[2]/16]
# Rear wheels share an axle; keep the front axle fixed and animate only its steering wheels.
for name in ['wheel_set1','left_front_wheel','right_front_wheel']:
 pts=points[name];next(v for v in m['groups'] if v['name']==name)['origin']=[(min(p[i] for p in pts)+max(p[i] for p in pts))/2 for i in range(3)]
locators={e['uuid'] for e in m['elements'] if e['type']!='cube'}
def strip(nodes):return [dict(n,children=strip(n.get('children',[]))) if isinstance(n,dict) else n for n in nodes if isinstance(n,dict) or n not in locators]
m['outliner']=strip(m['outliner']);m['elements']=[e for e in m['elements'] if e['type']=='cube']
for e in m['elements']:
 for k in ['from','to','origin']:
  if k in e:e[k]=shift(e[k])
for b in m['groups']:b['origin']=shift(b['origin'])
runpy.run_path(str(r/'tools/export_t34_57.py'))['export'](m,'gaz64')
(a/'textures/entity/gaz64.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
animations={'idle':{'loop':True,'animation_length':1,'bones':{}}}
for name,sign in [('forward',-1),('reverse',1)]:
 animations[name]={'loop':True,'animation_length':1,'bones':{b:{'rotation':{'0':[0,0,0],'0.5':[sign*180,0,0],'1':[sign*360,0,0]}} for b in ['wheel_set1','left_front_wheel','right_front_wheel']}}
(a/'animations/gaz64.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':animations},indent=2),encoding='utf-8')
def box(name):
 pts=[world(p) for p in points[name]];return [min(p[i] for p in pts) for i in range(3)]+[max(p[i] for p in pts) for i in range(3)]
h=box('hull');w=box('wheels');left=box('left_front_wheel');right=box('right_front_wheel');rear=box('wheel_set1')
boxes={'HULL':[h[0],max(.12,h[1]),h[2],h[3],.65,h[5]],'ENGINE':[-.65,.65,.65,.65,1.15,h[5]],'FRONT_BODY':[h[0],.65,.65,h[3],1.15,h[5]],'LEFT_SIDE':[h[0],.65,h[2],h[0]+.12,1.1,.65],'RIGHT_SIDE':[h[3]-.12,.65,h[2],h[3],1.1,.65],'WINDSHIELD':[-1,1.1,.6,1,1.9,.7], 'FRONT_LEFT_WHEEL':left,'FRONT_RIGHT_WHEEL':right,'REAR_LEFT_WHEEL':[rear[0],rear[1],rear[2],left[3],rear[4],rear[5]],'REAR_RIGHT_WHEEL':[right[0],rear[1],rear[2],rear[3],rear[4],rear[5]]}
seatdata=[shift(seats[x]) for x in ['driver','passenger','passenger2','passenger3']]

(a/'hitboxes/gaz64_components.json').write_text(json.dumps({'seats':seatdata,'boxes':boxes},indent=2),encoding='utf-8')
