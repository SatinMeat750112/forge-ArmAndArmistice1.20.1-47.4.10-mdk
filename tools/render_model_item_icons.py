"""Prepare a Blockbench render sheet. Export it in Blockbench; this script does not render images. See blockbench/item_icons/README.md."""
import json,base64,uuid,math
from pathlib import Path
import numpy as np
A=Path(__file__).resolve().parents[1]/'src/main/resources/assets/arms_and_armistice'
O=Path(__file__).resolve().parent/'blockbench/item_icons'; O.mkdir(parents=True,exist_ok=True)
names=['m4_sherman','tiger_h1_var2','t34_85','t34_57','sdkfz_234','panzer_iv_f2','panzer_2c','polish_wz_37','sdkfz751','m1943_us_uniform','ussr_494th_infantry_uniform','ussr_56th_guards_uniform','m36_german_uniform']
P={'meta':{'format_version':'4.10','model_format':'free','box_uv':False},'name':'Native Blockbench item render sheet','resolution':{'width':256,'height':256},'elements':[],'outliner':[],'textures':[]}
def mat(p,r):
 p=np.array([-p[0],p[1],p[2]]);x,y,z=np.radians([-r[0],-r[1],r[2]])
 rx=np.array([[1,0,0],[0,np.cos(x),-np.sin(x)],[0,np.sin(x),np.cos(x)]]);ry=np.array([[np.cos(y),0,np.sin(y)],[0,1,0],[-np.sin(y),0,np.cos(y)]]);rz=np.array([[np.cos(z),-np.sin(z),0],[np.sin(z),np.cos(z),0],[0,0,1]])
 m=np.eye(4);m[:3,:3]=rz@ry@rx;m[:3,3]=p-m[:3,:3]@p;return m
faces={'north':[1,0,3,2],'south':[4,5,6,7],'west':[0,4,7,3],'east':[5,1,2,6],'up':[3,7,6,2],'down':[0,1,5,4]}
for ni,name in enumerate(names):
 data=json.loads((A/'geo'/f'{name}.geo.json').read_text(encoding='utf-8'))['minecraft:geometry'][0];bones={b['name']:b for b in data['bones']};cache={}
 def bm(n):
  if n not in cache:
   b=bones[n];cache[n]=(bm(b['parent']) if b.get('parent') else np.eye(4))@mat(b.get('pivot',[0,0,0]),b.get('rotation',[0,0,0]))
  return cache[n]
 tw=data['description']['texture_width'];th=data['description']['texture_height'];texture=A/'textures'/('armor' if 'uniform' in name else 'entity')/(name+'.png')
 P['textures'].append({'uuid':str(uuid.uuid4()),'name':name,'id':str(ni),'mode':'bitmap','source':'data:image/png;base64,'+base64.b64encode(texture.read_bytes()).decode(),'uv_width':256,'uv_height':256})
 mesh={'name':name,'type':'mesh','uuid':str(uuid.uuid4()),'origin':[0,0,0],'rotation':[0,0,0],'vertices':{},'faces':{}}
 for b in data['bones']:
  for c in b.get('cubes',[]):
   inf=c.get('inflate',0);x,y,z=[v-inf for v in c['origin']];w,h,d=[v+inf*2 for v in c['size']];pts=[(x,y,z),(x+w,y,z),(x+w,y+h,z),(x,y+h,z),(x,y,z+d),(x+w,y,z+d),(x+w,y+h,z+d),(x,y+h,z+d)]
   m=bm(b['name'])@mat(c.get('pivot',[0,0,0]),c.get('rotation',[0,0,0]));pts=[(m@[-p[0],p[1],p[2],1])[:3] for p in pts]
   uv=c.get('uv',{})
   if isinstance(uv,list):
    u,v=uv;cw,ch,cd=c['size'];uv={k:{'uv':p,'uv_size':s} for k,p,s in [('west',[u,v+cd],[cd,ch]),('north',[u+cd,v+cd],[cw,ch]),('east',[u+cd+cw,v+cd],[cd,ch]),('south',[u+2*cd+cw,v+cd],[cw,ch]),('up',[u+cd,v],[cw,cd]),('down',[u+cd+cw,v],[cw,cd])]}
   keys=[]
   for p in pts:
    key='v'+str(len(mesh['vertices']));keys.append(key);mesh['vertices'][key]=p.tolist()
   for side,ids in faces.items():
    if side not in uv:continue
    e=uv[side];u,v=e['uv'];du,dv=e.get('uv_size',[0,0]);coords=[(u,v+dv),(u+du,v+dv),(u+du,v),(u,v)]
    if c.get('mirror',b.get('mirror',False)):coords=[coords[i] for i in [1,0,3,2]]
    ks=[keys[i] for i in ids];mesh['faces']['f'+str(len(mesh['faces']))]={'vertices':list(reversed(ks)),'uv':{k:[a/tw*256,b/th*256] for k,(a,b) in zip(ks,coords)},'texture':ni}
 pts=np.array(list(mesh['vertices'].values()));direction=np.array([2.,2.,-10.] if 'uniform' in name else [-6.,5.,-8.]);direction/=np.linalg.norm(direction);right=np.cross([0,1,0],direction);right/=np.linalg.norm(right);up=np.cross(direction,right);basis=np.array([right,up,direction]);pts=pts@basis.T
 lo=pts.min(axis=0);hi=pts.max(axis=0);scale=54/max(hi[0]-lo[0],hi[1]-lo[1]);pts=(pts-(lo+hi)/2)*scale+np.array([-96+ni%4*64,104-ni//4*64,0])
 mesh['vertices']={k:[round(float(x),6) for x in p] for k,p in zip(mesh['vertices'],pts)};P['elements'].append(mesh);P['outliner'].append(mesh['uuid']);print(name,len(mesh['faces']))
(O/'render_sheet_front.bbmodel').write_text(json.dumps(P,separators=(',',':')),encoding='utf-8');(O/'sheet_names.json').write_text(json.dumps(names),encoding='utf-8')

