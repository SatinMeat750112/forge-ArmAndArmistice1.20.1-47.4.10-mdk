"""Bake Blockbench cubes into static Forge OBJ meshes, preserving group transforms."""
import json,base64,math,shutil
from pathlib import Path
import numpy as np
ROOT=Path(__file__).resolve().parents[1] if 'tools' in str(Path(__file__).parent) else Path('work/obstacles-update')
ASSETS=ROOT/'src/main/resources/assets/arms_and_armistice'
SOURCES=ROOT/'tools/blockbench/obstacles'
SPECS={'barbed_wire':'barbed wire with support.bbmodel','barbed_wire_without_support':'barbed wire without support.bbmodel','barbed_wire_end':'barbed wire with support end piece.bbmodel','czech_hedgehog':'Czech Hedge Hog.bbmodel'}
def write(path,data):
 path.parent.mkdir(parents=True,exist_ok=True);path.write_text(json.dumps(data,indent=2)+'\n',encoding='utf-8')
def matrix(p,r):
 p=np.array(p);x,y,z=np.radians(r);cx,sx=np.cos(x),np.sin(x);cy,sy=np.cos(y),np.sin(y);cz,sz=np.cos(z),np.sin(z)
 m=np.eye(4);m[:3,:3]=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]]);m[:3,3]=p-m[:3,:3]@p;return m
FACES={'north':[1,0,3,2],'south':[4,5,6,7],'west':[0,4,7,3],'east':[5,1,2,6],'up':[3,7,6,2],'down':[0,1,5,4]}
for name,file in SPECS.items():
 d=json.loads((SOURCES/file).read_text(encoding='utf-8'));groups={g['uuid']:g for g in d.get('groups',[])};elements={e['uuid']:e for e in d['elements']};quads=[]
 def cube(e,m,cross):
  if not e.get('export',True) or not e.get('visibility',True):return
  assert e['type']=='cube'
  lo=np.array(e['from'])-e.get('inflate',0);hi=np.array(e['to'])+e.get('inflate',0);x,y,z=lo;X,Y,Z=hi
  pts=np.array([(x,y,z),(X,y,z),(X,Y,z),(x,Y,z),(x,y,Z),(X,y,Z),(X,Y,Z),(x,Y,Z)])
  m=m@matrix(e.get('origin',[0,0,0]),e.get('rotation',[0,0,0]));pts=np.array([(m@[*p,1])[:3] for p in pts])
  for side,ids in FACES.items():
   f=e['faces'][side]
   if f.get('texture') is None:continue
   u,v,U,V=f['uv'];uv=[(u,V),(U,V),(U,v),(u,v)]
   if side=='up':uv=[(u,v),(u,V),(U,V),(U,v)]
   if side=='down':uv=[(u,V),(U,V),(U,v),(u,v)]
   rot=int(f.get('rotation',0)/90)%4;uv=uv[-rot:]+uv[:-rot] if rot else uv
   uv=np.array(uv)/[d['resolution']['width'],d['resolution']['height']]
   quads.append((pts[ids],uv,cross))
 def walk(nodes,m=np.eye(4),cross=False):
  for node in nodes:
   if isinstance(node,str):cube(elements[node],m,cross)
   else:
    g=groups.get(node['uuid'],node)
    if not g.get('export',True) or not g.get('visibility',True):continue
    walk(node.get('children',[]),m@matrix(g.get('origin',[0,0,0]),g.get('rotation',[0,0,0])),cross or g.get('name','').lower()=='cross')
 walk(d['outliner']);allpts=np.concatenate([q[0] for q in quads]);lo=allpts.min(0);hi=allpts.max(0);offset=np.array([-(lo[0]+hi[0])/2,-lo[1],-(lo[2]+hi[2])/2]);print(name,'size in blocks',((hi-lo)/16).round(3),'cross quads',sum(q[2] for q in quads))
 tex=ASSETS/'textures/block'/f'{name}.png';tex.parent.mkdir(parents=True,exist_ok=True);tex.write_bytes(base64.b64decode(d['textures'][0]['source'].split(',',1)[1]))
 folder=ASSETS/'models/block/obstacles';folder.mkdir(parents=True,exist_ok=True)
 (folder/f'{name}.mtl').write_text(f'newmtl obstacle\nKd 1 1 1\nd 1\nmap_Kd arms_and_armistice:block/{name}\n')
 supported=name in ('barbed_wire','barbed_wire_end');variants={}
 for show in ([True,False] if supported else [True]):
  for rotation in range(8):
   mesh=f'{name}_{rotation}'+('_no_cross' if not show else '');lines=[f'mtllib {name}.mtl','o obstacle','usemtl obstacle'];index=1
   turn=matrix([0,0,0],[0,-rotation*11.25,0])[:3,:3]
   for points,uv,cross in quads:
    if cross and not show:continue
    points=((points+offset)/16)@turn.T+[.5,0,.5]
    for point in points:lines.append('v '+' '.join(f'{v:.6f}' for v in point))
    for point in uv:lines.append('vt '+' '.join(f'{v:.6f}' for v in point))
    lines.append('f '+' '.join(f'{k}/{k}' for k in range(index,index+4)));index+=4
   (folder/f'{mesh}.obj').write_text('\n'.join(lines)+'\n')
   write(folder/f'{mesh}.json',{'loader':'forge:obj','model':f'arms_and_armistice:models/block/obstacles/{mesh}.obj','automatic_culling':False,'shade_quads':True,'flip_v':False,'emissive_ambient':False,'ambientocclusion':False,'render_type':'minecraft:cutout','textures':{'particle':f'arms_and_armistice:block/{name}'}})
   for quadrant in range(4):
    step=rotation+quadrant*8
    key=f'rotation={step//2},half_step={str(bool(step%2)).lower()}'+(f',cross={str(show).lower()}' if supported else '')
    variants[key]={'model':f'arms_and_armistice:block/obstacles/{mesh}','y':quadrant*90}
 write(ASSETS/'blockstates'/f'{name}.json',{'variants':variants})
 write(ASSETS/'models/item'/f'{name}.json',{'parent':f'arms_and_armistice:block/obstacles/{name}_0','display':{'gui':{'rotation':[30,225,0],'translation':[0,0,0],'scale':[.35,.35,.35]},'ground':{'translation':[0,3,0],'scale':[.25,.25,.25]},'fixed':{'scale':[.4,.4,.4]},'thirdperson_righthand':{'rotation':[75,45,0],'translation':[0,2.5,0],'scale':[.3,.3,.3]},'firstperson_righthand':{'rotation':[0,45,0],'scale':[.35,.35,.35]}}})
 write(ROOT/'src/main/resources/data/arms_and_armistice/loot_tables/blocks'/f'{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'arms_and_armistice:'+name}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
