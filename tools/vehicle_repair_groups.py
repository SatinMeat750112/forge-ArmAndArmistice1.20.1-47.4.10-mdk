from pathlib import Path
import json, re
import numpy as np
from bake_vehicle_icons import matrix, assets
def groups(model):
    geo=json.loads((assets/'geo'/(model+'.geo.json')).read_text(encoding='utf8'))['minecraft:geometry'][0]
    bones={b['name']:b for b in geo['bones']}
    path=assets/'hitboxes'/(model+'.json')
    refs={}
    if path.exists():
        for h in json.loads(path.read_text()):
            if 'part' in h:
                refs[tuple(np.round(h['center'],3))]={'ENGINE':0,'RIGHT_TRACK':1,'LEFT_TRACK':2,'FRONT_ARMOR':3,'HULL':3,'GUN':4,'TURRET':5}[h['part']]
    truck=model in ('gaz64','zis5','kubelwagen','chevy_g506','katyusha','sdkfz751')
    result={}
    bay=[]
    internal=assets/'hitboxes'/(model+'_internal.json')
    engine=next((e for e in json.loads(internal.read_text()) if e['name']=='engine'),None) if internal.exists() else None
    count=total=0
    for name,bone in bones.items():
        chain=[]
        b=bone
        transform=np.eye(4)
        while b:
            chain.append(b['name'].lower())
            transform=matrix(b)@transform
            b=bones.get(b.get('parent'))
        parts=''
        for cube in bone.get('cubes',[]):
            p=np.array(cube['origin'])+np.array(cube['size'])*.5
            x,y,z=((transform@matrix(cube)@np.append(p,1))[:3]*[-1,1,-1])/16
            ref=refs.get(tuple(np.round([x,y,z],3)))
            total+=1
            if ref is not None:count+=1
            if truck:
                if any('steering' in n for n in chain):part=4
                elif any('wheel' in n or 'axle' in n or 'track_group' in n for n in chain):part=1 if z>=0 else 2
                elif any('engine' in n or 'hood' in n for n in chain):part=0
                elif any('canopy' in n or 'bed' in n or 'rocket' in n for n in chain):part=5
                elif y<.95:part=3
                elif z>.95:part=0
                elif z<-.35:part=5
                else:part=4
            elif ref is not None:part=ref
            elif any('engine' in n for n in chain):part=0
            elif any(n.startswith(('tracks','track_group','wheel','road_wheel','sprocket','drive_','roller_wheel')) for n in chain):part=1 if x>=0 else 2
            elif any(n.startswith(('main_gun','main gun','gun','mantlet','mark_v_gun','barrel')) and n!='gun_hull' for n in chain):part=4
            elif any('turret' in n or n in ('gun_hull','stug_mount','l3_mount') for n in chain):part=5
            else:part=3
            if not truck and part==3:
                bay.append((name,len(parts),x,y,z))
            parts+=str(part)
        if parts:result[name]=parts
    # If engine internals are hidden, mark the exterior bay panels as both hull and engine.
    if bay and not any('0' in v for v in result.values()) and model!='flak_88':
        aft=min(r[4] for r in bay)
        span=max(r[4] for r in bay)-aft
        for name,i,x,y,z in bay:
            if engine:
                near=abs(z-engine['center'][2])<=engine['half'][2]+.25
            else:
                near=z<=aft+.23*span
            if near:result[name]=result[name][:i]+'6'+result[name][i+1:]
    print(model,total,count,sorted(set(''.join(result.values()))))
    return result
if __name__=='__main__':
    models=[p.stem for p in (assets/'textures/item/vehicle').glob('*.png')]+['tiger_h1_var2_camo']
    output={model:groups(model) for model in models}
    (assets/'hitboxes/repair_groups.json').write_text(json.dumps(output,indent=2))
