from pathlib import Path
import json,base64,math,shutil
r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice';src=r/'tools/blockbench/ships';dest=r/'tools/blockbench/ships';dest.mkdir(parents=True,exist_ok=True)
names={'helm':'Helm','ship_engine':'Ship_Engine','ship_battery':'Uboat Battery','ship_anchor':'Anchor','signal_light':'signal_light','ship_propeller':'propeller_block','ship_rudder_source':'rudder_source','ship_rudder':'rudder'}
names={'ship_propeller_mount':'propeller_block','ship_propeller_rotor':'propeller_block','ship_rudder_mount':'rudder_source','ship_rudder_blade':'rudder_source','ship_rudder_extension':'rudder'}
faceIndices={'west':[0,4,6,2],'east':[5,1,3,7],'down':[4,0,1,5],'up':[2,6,7,3],'north':[1,0,2,3],'south':[4,5,7,6]}
def write(p,v):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(v,indent=2)+'\n')
def transform(p,b):
 o=b.get('origin',[0,0,0]);x,y,z=[p[i]-o[i] for i in range(3)]
 for axis,deg in enumerate(b.get('rotation',[0,0,0])):
  c=math.cos(math.radians(deg));s=math.sin(math.radians(deg))
  if axis==0:y,z=y*c-z*s,y*s+z*c
  elif axis==1:x,z=x*c+z*s,-x*s+z*c
  else:x,y=x*c-y*s,x*s+y*c
 return [x+o[0],y+o[1],z+o[2]]
bounds={}
for name,filename in names.items():
 path=src/(filename+'.bbmodel');m=json.loads(path.read_text());els={e['uuid']:e for e in m['elements']};groups={g['uuid']:g for g in m.get('groups',[])};out=['mtllib '+name+'.mtl'];mtl=[];verts=[];vi=0;ti=0
 for i,t in enumerate(m['textures']):
  tex=a/f'textures/block/ship/{name}_{i}.png';tex.parent.mkdir(parents=True,exist_ok=True);tex.write_bytes(base64.b64decode(t['source'].split(',',1)[1]));mtl+=['newmtl tex'+str(i),'Kd 1.0 1.0 1.0','map_Kd arms_and_armistice:block/ship/'+name+'_'+str(i)]
 def walk(nodes,parents=[]):
  global vi,ti
  for n in nodes:
   if isinstance(n,dict):walk(n.get('children',[]),parents+[groups.get(n['uuid'],n)]);continue
   e=els[n]
   prop_mount=e['uuid']=='294b0dd2-67c9-75ad-f1b4-61f140593b54'
   rudder_mount=e['uuid']=='803409b2-3d4a-6268-23d7-735c92d594ec'
   if name=='ship_propeller_mount' and not prop_mount:continue
   if name=='ship_propeller_rotor' and prop_mount:continue
   if name=='ship_rudder_mount' and not rudder_mount:continue
   if name=='ship_rudder_blade' and rudder_mount:continue
   if not e.get('export',True):continue
   points=[]
   for bits in range(8):
    p=[e['to'][i]+e.get('inflate',0) if bits&(1<<i) else e['from'][i]-e.get('inflate',0) for i in range(3)]
    # Extend only the source mounting face to the hull cell boundary.
    # Keep the blade and its previously aligned rudder seam unchanged.
    if name=='ship_rudder_mount' and abs(e['to'][2]-7.33)<1e-6 and bits&4:p[2]=8.0
    for b in [e]+parents[::-1]:p=transform(p,b)
    p=[p[0]/16+.5,p[1]/16,(p[2]+(1.17 if name=='ship_rudder_extension' else 0))/16+.5];points.append(p);verts.append(p);out.append('v '+' '.join(str(round(v,8)) for v in p))
   for side,f in e.get('faces',{}).items():
    texture=f.get('texture')
    if texture is None:continue
    if isinstance(texture,str):texture=next((i for i,t in enumerate(m['textures']) if t.get('uuid')==texture),0)
    u,v,u2,v2=f['uv'];w=m['textures'][texture].get('uv_width',m['resolution']['width']);h=m['textures'][texture].get('uv_height',m['resolution']['height']);uvs=[(u2,v2),(u,v2),(u,v),(u2,v)]
    k=int(f.get('rotation',0)/90)%4;uvs=uvs[k:]+uvs[:k]
    out.append('usemtl tex'+str(texture))
    for u,v in uvs:out.append(f'vt {u/w} {1-v/h}')
    out.append('f '+' '.join(f'{vi+idx+1}/{ti+j+1}' for j,idx in enumerate(faceIndices[side])));ti+=4
   vi+=8
 walk(m['outliner']);folder=a/'models/block/ship';folder.mkdir(parents=True,exist_ok=True);(folder/f'{name}.obj').write_text('\n'.join(out));(folder/f'{name}.mtl').write_text('\n'.join(mtl))
 write(folder/f'{name}.json',{'render_type':'minecraft:cutout','flip_v':True,'loader':'forge:obj','model':f'arms_and_armistice:models/block/ship/{name}.obj','automatic_culling':False,'shade_quads':True,'textures':{'particle':f'arms_and_armistice:block/ship/{name}_0'}})
 write(a/f'blockstates/{name}.json',{'variants':{f'facing={d}':{'model':f'arms_and_armistice:block/ship/{name}','y':angle} for d,angle in [('north',0),('east',90),('south',180),('west',270)]}})
 write(a/f'models/item/{name}.json',{'parent':f'arms_and_armistice:block/ship/{name}','display':{'gui':{'rotation':[30,225,0],'translation':[0,-2,0],'scale':[.35,.35,.35]},'ground':{'scale':[.25,.25,.25]},'fixed':{'scale':[.4,.4,.4]},'thirdperson_righthand':{'rotation':[75,45,0],'scale':[.25,.25,.25]}}})
 bounds[name]=[min(v[i] for v in verts) for i in range(3)]+[max(v[i] for v in verts) for i in range(3)]
 write(r/f'src/main/resources/data/arms_and_armistice/loot_tables/blocks/{name}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'arms_and_armistice:'+name}],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
 print(name,len(els),'elements')
write(r/'tools/blockbench/ships/animated_bounds.json',bounds)
m=json.loads((src/'play_direction_indicator.bbmodel').read_text());p=a/'textures/gui/ship_direction.png';p.write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
