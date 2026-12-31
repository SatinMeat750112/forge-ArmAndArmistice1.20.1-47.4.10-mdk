"""Bake GUI-only vehicle sprites from GeckoLib cuboids. Run after updating vehicle models."""
from pathlib import Path
import json, math
from PIL import Image
import numpy as np

assets=Path(__file__).resolve().parents[1]/'src/main/resources/assets/arms_and_armistice'
items=assets/'models/item'
dest=assets/'textures/item/vehicle'
dest.mkdir(parents=True,exist_ok=True)
faces={'north':[1,0,3,2],'south':[4,5,6,7],'west':[0,4,7,3],'east':[5,1,2,6],'up':[3,7,6,2],'down':[0,1,5,4]}
def matrix(node):
    x,y,z=np.radians(node.get('rotation',[0,0,0]))
    if not node.get('camera'): x,z=-x,-z
    sx,sy,sz=np.sin([x,y,z]);cx,cy,cz=np.cos([x,y,z])
    rot=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])@np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])@np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
    pivot=np.array(node.get('pivot',[0,0,0]))
    m=np.eye(4);m[:3,:3]=rot;m[:3,3]=pivot-rot@pivot
    return m

def bake(name):
    geo=json.loads((assets/'geo'/f'{name}.geo.json').read_text(encoding='utf8'))['minecraft:geometry'][0]
    tex=np.asarray(Image.open(assets/'textures/entity'/f'{name}.png').convert('RGBA'))
    uvscale=np.array([tex.shape[1]/geo['description']['texture_width'],tex.shape[0]/geo['description']['texture_height']])
    transforms={}
    bones={b['name']:b for b in geo['bones']}
    def pose(b):
        if b['name'] not in transforms:
            parent=pose(bones[b['parent']]) if b.get('parent') else matrix({'camera':True,'rotation':[-23,48,0]})
            transforms[b['name']]=parent@matrix(b)
        return transforms[b['name']]
    corners=np.array([[0,0,0],[1,0,0],[1,1,0],[0,1,0],[0,0,1],[1,0,1],[1,1,1],[0,1,1]])
    quads=[]
    for bone in geo['bones']:
        for cube in bone.get('cubes',[]):
            inflate=cube.get('inflate',0)
            vertices=corners*(np.array(cube['size'])+2*inflate)+cube['origin']-inflate
            m=pose(bone)@matrix(cube)
            vertices=vertices@m[:3,:3].T+m[:3,3]
            mapping=cube.get('uv',{})
            if isinstance(mapping,list):
                u,v=mapping;w,h,d=cube['size']
                mapping={k:{'uv':[u+x,v+y],'uv_size':[a,b]} for k,(x,y,a,b) in zip(
                    ['west','north','east','south','up','down'],[(0,d,d,h),(d,d,w,h),(d+w,d,d,h),(2*d+w,d,w,h),(d,0,w,d),(d+w,0,w,d)])}
            for k,face in mapping.items():
                if k not in faces:continue
                p=vertices[faces[k]]
                normal=np.cross(p[1]-p[0],p[3]-p[0])
                if normal[2]>=-1e-7:continue
                normal/=np.linalg.norm(normal)
                shade=.76+.4*max(0,normal@[-.45,.65,-.6])
                quads.append((p,face,shade))
    pts=np.array([p for p,_,_ in quads])
    center=(pts.min((0,1))+pts.max((0,1)))/2
    scale=60/np.ptp(pts[:,:,:2],axis=(0,1)).max()
    pixels=np.zeros((64,64,4),np.uint8)
    depth=np.full((64,64),np.inf)
    for p,face,shade in quads:
        p=(p-center)*[scale,-scale,1]+[32,32,0]
        start=p[0];a=p[1]-start;b=p[3]-start
        det=a[0]*b[1]-a[1]*b[0]
        x0,y0=np.floor(p.min(0)[:2]).astype(int)
        x1,y1=np.ceil(p.max(0)[:2]).astype(int)
        yy,xx=np.mgrid[y0:y1,x0:x1]
        dx=xx+.5-start[0];dy=yy+.5-start[1]
        u=(dx*b[1]-dy*b[0])/det;v=(dy*a[0]-dx*a[1])/det
        z=start[2]+a[2]*u+b[2]*v
        mask=(u>=0)&(u<=1)&(v>=0)&(v<=1)&(z<depth[yy,xx])
        if not mask.any():continue
        uv=(np.array(face['uv'])+np.stack([u[mask],1-v[mask]],axis=1)*face.get('uv_size',[1,1]))*uvscale
        colors=tex[uv[:,1].astype(int)%tex.shape[0],uv[:,0].astype(int)%tex.shape[1]]
        visible=colors[:,3]>80
        colors[:,:3]=np.minimum(colors[:,:3]*shade,255)
        idx=yy[mask][visible],xx[mask][visible]
        pixels[idx]=colors[visible];depth[idx]=z[mask][visible]
    assert (pixels[:,:,3]>0).sum()>100,name
    Image.fromarray(pixels).save(dest/f'{name}.png')
    return sum(len(b.get('cubes',[])) for b in geo['bones'])

def install(path):
    name=path.stem.removesuffix('_spawn_egg')
    count=bake(name)
    original=json.loads(path.read_text(encoding='utf8'))
    base=original.get('base',original)
    assert base.get('parent')=='builtin/entity',path
    sprite='arms_and_armistice:item/vehicle/'+name
    gui={'gui_light':'front','textures':{'icon':sprite,'particle':sprite},'elements':[{'from':[0,0,8],'to':[16,16,8],'shade':False,'faces':{'south':{'uv':[0,0,16,16],'texture':'#icon'}}}]}
    model={'loader':'forge:separate_transforms','gui_light':'front','textures':{'particle':sprite},'base':base,'perspectives':{'gui':gui}}
    path.write_text(json.dumps(model,indent=2)+'\n',encoding='utf8')
    print(name,count,flush=True)
    return count

if __name__=='__main__':
    paths=[p for p in sorted(items.glob('*_spawn_egg.json')) if (assets/'geo'/(p.stem[:-10]+'.geo.json')).exists()]
    paths.extend(items/(n+'.json') for n in ('gaz64','zis5','chevy_g506','katyusha','kubelwagen','sdkfz751'))
    from concurrent.futures import ProcessPoolExecutor
    with ProcessPoolExecutor(max_workers=3) as pool:
        print("Total cubes:",sum(pool.map(install,paths)))
