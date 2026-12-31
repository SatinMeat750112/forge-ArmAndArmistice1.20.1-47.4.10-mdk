from pathlib import Path
import hashlib
root=Path(r'C:/Users/Nicholas/OneDrive/Documents/forge-ArmsAndArmistice1.20.1-47.4.10-mdk')
models=root/'src/main/resources/assets/arms_and_armistice/models/block/ship'
floors={str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in models.glob('floor_hatch*') if p.is_file()}
count=0
for path in models.glob('hatch*.obj'):
 lines=path.read_text().splitlines();vt=[];active='';faces=[]
 for i,line in enumerate(lines):
  if line.startswith('vt '):vt.append(i)
  elif line.startswith('usemtl '):active=line.split()[1]
  elif line.startswith('f ') and active=='wheel_0':faces.append([int(v.split('/')[1])-1 for v in line.split()[1:]])
 for face in faces:
  uv=[list(map(float,lines[vt[i]].split()[1:])) for i in face];us=[p[0] for p in uv];vs=[p[1] for p in uv]
  for i,(u,v) in zip(face,uv):
   # This source atlas has a solid 32x32 gray patch; stay eight pixels from transparency.
   uu=(8+16*(u-min(us))/max(1e-10,max(us)-min(us)))/128
   vv=1-(8+16*(max(vs)-v)/max(1e-10,max(vs)-min(vs)))/128
   lines[vt[i]]=f'vt {uu:.9f} {vv:.9f}'
 path.write_text('\n'.join(lines)+'\n');mtl=path.with_suffix('.mtl');rows=mtl.read_text().splitlines();active=''
 for i,line in enumerate(rows):
  if line.startswith('newmtl '):active=line.split()[1]
  elif active=='wheel_0' and line.startswith('Kd '):rows[i]='Kd %.9f %.9f %.9f'%(66/79,61/75,61/75)
 mtl.write_text('\n'.join(rows)+'\n');count+=1
assert all(hashlib.sha256(Path(p).read_bytes()).hexdigest()==h for p,h in floors.items())
print('Corrected wall hatch models:',count,'; floor hatch files unchanged:',len(floors))
