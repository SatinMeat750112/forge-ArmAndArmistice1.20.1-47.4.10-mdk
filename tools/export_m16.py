from pathlib import Path
import json,copy,shutil,sys
R=Path(__file__).resolve().parents[1];A=R/'src/main/resources/assets/arms_and_armistice';src=R/'tools/blockbench/m16/M16.bbmodel'
sys.path.insert(0,str(R/'tools'));import export_model10 as ex
m=json.loads(src.read_text());ex.export(m,'m16')
def put(p,d):p.write_text(json.dumps(d,indent=2)+'\n')
p=A/'geo/m16.geo.json';g=json.loads(p.read_text());bones=g['minecraft:geometry'][0]['bones']
for b in bones:
 if 'parent' not in b:b['parent']='m16_orientation'
bones[:0]=[{'name':'m16_root','pivot':[0,0,0]},{'name':'m16_orientation','parent':'m16_root','pivot':[0,0,0],'rotation':[0,90,0]}];put(p,g)
# Preserve the author's bolt clip and retime the motion to the firing cadence.
anims={}
for clip in m.get('animations',[]):
 out={}
 for animator in clip['animators'].values():
  channels={}
  for k in sorted(animator.get('keyframes',[]),key=lambda x:x['time']):
   if k['channel'] not in ['position','rotation','scale']:continue
   channels.setdefault(k['channel'],{})[str(k['time'])]=[float(k['data_points'][0][axis]) for axis in 'xyz']
  if channels:out[animator['name']]=channels
 anims[clip['name']]={'loop':False,'animation_length':clip['length'],'bones':out}
def frames(*args):return {str(t):v for t,v in args}
def add(name,length,b,loop=False):anims['animation.m16.'+name]={'loop':loop,'animation_length':length,'bones':b}
add('holding',0,{},True);add('display',0,{},True)
add('stowed',0,{'m16_root':{'rotation':[28,0,-8],'position':[0,-4,1]}},True)
for name,rev in [('stow',False),('draw',True)]:
 vals=[[0,0,0],[28,0,-8]];pos=[[0,0,0],[0,-4,1]]
 if rev:vals.reverse();pos.reverse()
 add(name,.4,{'m16_root':{'rotation':frames((0,vals[0]),(.4,vals[1])),'position':frames((0,pos[0]),(.4,pos[1]))}})
for name in ['fire','fire_last']:
 bolt=copy.deepcopy(anims['cyclebolt.animation']['bones']['m16_bolt']);bolt={ch:{str(float(t)*.2):v for t,v in fs.items()} for ch,fs in bolt.items()}
 if name=='fire_last':bolt['position']['0.1']=[1,0,.03]
 add(name,.1,{'m16_bolt':bolt,'m16_root':{'position':frames((0,[0,0,0]),(.035,[0,0,.35]),(.1,[0,0,0]))},'m16_trigger':{'rotation':frames((0,[0,0,0]),(.025,[0,0,-8]),(.1,[0,0,0]))}})
for name,length in [('reload_empty',2.4),('reload_tactical',1.8)]:
 add(name,length,{'m16_root':{'rotation':frames((0,[0,0,0]),(.25,[0,0,-18]),(length-.25,[0,0,-18]),(length,[0,0,0]))},'m16_mag':{'position':frames((0,[0,0,0]),(.25,[0,0,0]),(.65,[0,-7,0]),(length-.6,[0,-7,0]),(length-.3,[0,0,0]),(length,[0,0,0]))},'m16_bolt':{'position':frames((0,[0,0,0]),(length-.35,[1,0,0]),(length-.15,[0,0,0]),(length,[0,0,0]))}})
put(A/'animations/m16.animation.json',{'format_version':'1.8.0','animations':anims})
# Author's cartridge subtree, centered for inventory and projectile rendering.
ammo=copy.deepcopy(g);bs=ammo['minecraft:geometry'][0]['bones'];keep={'m16_shell_behind_bolt'}
for b in bs:
 if b.get('parent') in keep:keep.add(b['name'])
bs[:]=[b for b in bs if b['name'] in keep];bs[0].pop('parent',None)
cubes=[c for b in bs for c in b.get('cubes',[])];lo=[min(c['origin'][i] for c in cubes) for i in range(3)];hi=[max(c['origin'][i]+c['size'][i] for c in cubes) for i in range(3)];center=[(x+y)/2 for x,y in zip(lo,hi)]
for b in bs:
 b['pivot']=[v-center[i] for i,v in enumerate(b['pivot'])]
 for c in b.get('cubes',[]):
  for key in ['origin','pivot']:
   if key in c:c[key]=[v-center[i] for i,v in enumerate(c[key])]
ammo['minecraft:geometry'][0]['description']['identifier']='geometry.round_556';put(A/'geo/round_556.geo.json',ammo)
item=json.loads((A/'models/item/kar98k.json').read_text());item['textures']['particle']='arms_and_armistice:entity/m16';put(A/'models/item/m16.json',item)
item=json.loads((A/'models/item/round_792_mauser.json').read_text().replace('kar98k_scoped','m16').replace('round_792_mauser','round_556'));put(A/'models/item/round_556.json',item)
print('Exported M16 geometry, author bolt animation, handling clips, and cartridge.')
