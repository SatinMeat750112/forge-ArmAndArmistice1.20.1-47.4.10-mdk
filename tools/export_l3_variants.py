"""Import all L3 variants, keeping authored pivots, UVs, and animated element collision aligned."""
from pathlib import Path

def export_one(vehicle, filename):
    from pathlib import Path
    import json,math,re,shutil,runpy,copy,base64
    r=Path(__file__).resolve().parents[1];a=r/'src/main/resources/assets/arms_and_armistice'
    source=r.parent/filename;m=json.loads(source.read_text(encoding='utf-8'));shutil.copy2(source,a/f'geo/{vehicle}.bbmodel')
    
    # Keep the established L3 tankette scale; preserve authored UV coordinates.
    scale=1.4*16/39.95776
    for v in m['elements']:
     for key in ('from','to','origin'):
      if key in v:v[key]=[x*scale for x in v[key]]
     if 'inflate' in v:v['inflate']*=scale
    for v in m['groups']:v['origin']=[x*scale for x in v['origin']]
    groups0={g['uuid']:g for g in m['groups']}
    def wheel(name):return bool(re.search(r'wheel|sprocket|drive|^rw[lr]\d+$',name))
    # Detach nested rotating assemblies to avoid applying wheel rotation twice.
    detached=[]
    def detach(nodes,inside=False):
     out=[]
     for n in nodes:
      if not isinstance(n,dict):out.append(n);continue
      g=groups0[n['uuid']];moving=wheel(g['name'])
      n['children']=detach(n.get('children',[]),inside or moving)
      if inside and moving:
       assert not any(g.get('rotation',[0,0,0]))
       detached.append(n)
      else:out.append(n)
     return out
    m['outliner']=detach(m['outliner'])
    tracks=next(n for n in m['outliner'] if groups0[n['uuid']]['name']=='tracks')
    tracks['children'].extend(detached)
    gun=next(n for n in m['outliner'] if groups0[n['uuid']]['name']=='gun')
    mount={'uuid':'l3-generated-mount','name':'l3_mount','origin':groups0[gun['uuid']]['origin'][:],'rotation':[0,0,0]}
    root={'uuid':'l3-generated-root','name':'l3_root','origin':[0,0,0],'rotation':[0,0,0]}
    m['groups'].extend([root,mount])
    m['outliner']=[dict(root,children=[dict(mount,children=[n]) if n is gun else n for n in m['outliner']])]
    
    # Reuse the exact element transform conventions of the existing hitbox exporters.
    helper=(r/'tools/export_panzer_iv_hitboxes.py').read_text(encoding='utf-8')
    ns={"math":math};exec(helper[helper.index('def rotate'):helper.index('rows=[]')],ns);around=ns['around']
    g={v['uuid']:v for v in m['groups']};e={v['uuid']:v for v in m['elements']};rows=[];trackCorners=[]
    # The L3 wheel markers have stale editor pivots (notably rwl at X=0).
    # Use each detached wheel's physical axle center for BOTH GeckoLib and collision.
    def center_wheels(nodes):
     for node in nodes:
      if not isinstance(node,dict):continue
      bone=g[node['uuid']]
      if wheel(bone['name']):
       points=[]
       def corners(children,chain=[]):
        for child in children:
         if isinstance(child,dict):corners(child.get('children',[]),chain+[g[child['uuid']]])
         else:
          cube=e[child]
          if cube.get('type')!='cube' or not cube.get('export',True):continue
          for corner in range(8):
           point=[cube['to' if corner&(1<<axis) else 'from'][axis] for axis in range(3)]
           for transform in [cube]+chain[::-1]:point=around(point,transform)
           points.append(point)
       corners(node.get('children',[]))
       if points:
        assert not any(bone.get('rotation',[0,0,0])), 'Cannot recenter rotated wheel without baking its transform'
        bone['origin']=[(min(v[i] for v in points)+max(v[i] for v in points))/2 for i in range(3)]
      center_wheels(node.get('children',[]))
    center_wheels(m['outliner'])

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
      if 'tracks' in names:
       part='RIGHT_TRACK' if center[0]>0 else 'LEFT_TRACK'
       for corner in range(8):trackCorners.append(transform([v['to' if corner&(1<<i) else 'from'][i] for i in range(3)]))
      rows.append(dict(name=v['name'],uuid=n,motion=motion,part=part,mm=8 if part in ('GUN','LEFT_TRACK','RIGHT_TRACK') else 14,center=center,axes=axes,half=[abs(v['to'][i]-v['from'][i])/32+v.get('inflate',0)/16+.01 for i in range(3)]))
    scan(m['outliner'])
    off=[-(min(p[0] for p in trackCorners)+max(p[0] for p in trackCorners))/2,-min(p[1] for p in trackCorners),-(min(p[2] for p in trackCorners)+max(p[2] for p in trackCorners))/2]
    root['origin']=[-x for x in off]
    
    def world(p):return [(p[0]+off[0])/16,(p[1]+off[1])/16,-(p[2]+off[2])/16]
    for row in rows:
     row['center']=world(row['center']);row['axes']=[[v[0],v[1],-v[2]] for v in row['axes']]
    (a/f'hitboxes/{vehicle}.json').write_text(json.dumps(rows,indent=2),encoding='utf-8')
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
    exporter=runpy.run_path(str(r/'tools/export_t34_57.py'));exporter['export'](shifted,f'{vehicle}')
    (a/f'textures/entity/{vehicle}.png').write_bytes(base64.b64decode(m['textures'][0]['source'].split(',',1)[1]))
    (a/f'animations/{vehicle}.animation.json').write_text(json.dumps({'format_version':'1.8.0','animations':{v+'_animation':{'loop':True,'animation_length':1,'bones':{}} for v in ['idle','forward','reverse']}}),encoding='utf-8')
    pivots={name:world(next(v for v in m['groups'] if v['name']==group)['origin']) for name,group in [('root','l3_root'),('turret','l3_mount'),('gun','gun')]}
    (a/f'hitboxes/{vehicle}_pivots.json').write_text(json.dumps(pivots,indent=2),encoding='utf-8')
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
      g=groups[n['uuid']];name=g['name'];link=re.fullmatch(r'(rt|lt)([1-9]|[1-5][0-9]|6[0-2])',name);wheel=bool(re.search(r'wheel|sprocket|drive|^rw[lr]\d+$',name))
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
       child=next(iter(n.get('children',[])),None);angle=g.get('rotation',[0,0,0])[0]
       while isinstance(child,dict) and child.get('children'):
        angle+=groups[child['uuid']].get('rotation',[0,0,0])[0];child=child.get('children',[])[0]
       motion[name]=dict(center=center,pivot=world(pivot),angle=-math.radians(angle),base=-math.radians(g.get('rotation',[0,0,0])[0]),side='right' if (link and link[1]=='rt') or (wheel and center[0]>0) else 'left',link=bool(link),radius=max(.1,(max(p[1] for p in points)-min(p[1] for p in points))/2))
      walk(n.get('children',[]),parents+[g])
    walk(m['outliner'])
    assert all(f'{side}{i}' in motion for side in ('rt','lt') for i in range(1,63))
    (a/f'hitboxes/{vehicle}_motion.json').write_text(json.dumps(motion,indent=2),encoding='utf-8')
    
    p=a/f'hitboxes/{vehicle}.json';boxes=json.loads(p.read_text(encoding='utf-8'))
    for b in boxes:
     if b['uuid'] in membership:
      b['motion']=membership[b['uuid']];b['part']='RIGHT_TRACK' if motion[b['motion']]['side']=='right' else 'LEFT_TRACK'
    p.write_text(json.dumps(boxes,indent=2),encoding='utf-8')
    # Old timeline animations must not fight movement-driven link transforms.
    p=a/f'animations/{vehicle}.animation.json';d=json.loads(p.read_text(encoding='utf-8'))
    for anim in d['animations'].values():
     anim['bones']={};anim['loop']=True;anim['animation_length']=1
    p.write_text(json.dumps(d,indent=2),encoding='utf-8')
    print('Imported',len(motion),'moving bones;',sum(b['motion'] in motion for b in boxes),'moving element hitboxes')
    
    

if __name__ == "__main__":
    for vehicle, filename in [('l3_35', 'L3 35.bbmodel'), ('l3_33', 'L3 33.bbmodel'), ('l3_33_flamethrower', 'L3 33 (flamethrower variant.bbmodel')]:
        export_one(vehicle, filename)
