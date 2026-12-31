from pathlib import Path
import json, copy, shutil, sys, re
R=Path(__file__).resolve().parents[1]
J=R/'src/main/java/net/satinmeat750112/armsandarmistice'
A=R/'src/main/resources/assets/arms_and_armistice'
def put(p,s):
    p.parent.mkdir(parents=True,exist_ok=True); p.write_text(s,encoding='utf-8')
def js(p,d): put(p,json.dumps(d,indent=2)+'\n')
def edit(p,a,b):
    s=p.read_text(); assert a in s,(p,a); put(p,s.replace(a,b))
sys.path.insert(0,str(R/'tools'))
import export_model10 as ex
src=R/'tools/blockbench/kar98k/Kar98k_with_scope.bbmodel'

m=json.loads(src.read_text())
# Translate the modeling origin to the grip; a parent bone turns the barrel forward.
for obj in m['elements']+m['groups']:
    for key in ('from','to','origin'):
        if key in obj: obj[key]=[v+d for v,d in zip(obj[key],[3.75,-9.5,12.5])]
ex.export(m,'kar98k_scoped')
g=json.loads((A/'geo/kar98k_scoped.geo.json').read_text())
bones=g['minecraft:geometry'][0]['bones']
for b in bones:
    if 'parent' not in b: b['parent']='kar98k_orientation'
bones[:0]=[{'name':'kar98k_root','pivot':[0,4,2.5]}, {'name':'kar98k_orientation','parent':'kar98k_root','pivot':[0,0,0],'rotation':[0,180,0]}]
# Separate the projectile tip so firing ejects the empty case, not a complete live round.
chamber = next(b for b in bones if b['name']=='bullet_in_chamber')
bones.append({'name':'cartridge_tip','parent':'bullet_in_chamber','pivot':chamber['pivot'][:], 'cubes':chamber.pop('cubes',[])})
js(A/'geo/kar98k_scoped.geo.json',g)
plain=copy.deepcopy(g); removed={'scope'}
for b in bones:
    if b.get('parent') in removed: removed.add(b['name'])
plain['minecraft:geometry'][0]['bones']=[b for b in plain['minecraft:geometry'][0]['bones'] if b['name'] not in removed]
plain['minecraft:geometry'][0]['description']['identifier']='geometry.kar98k'
js(A/'geo/kar98k.geo.json',plain)
# Reuse the author's cartridge geometry for ammunition and the in-flight projectile.
ammo=copy.deepcopy(g); ab=ammo['minecraft:geometry'][0]['bones']; keep={'bullet_in_chamber'}
for b in ab:
    if b.get('parent') in keep: keep.add(b['name'])
ab[:]=[b for b in ab if b['name'] in keep]
ab[0].pop('parent',None)
offset=ab[0]['pivot'][:]
for b in ab:
    b['pivot']=[v-offset[i] for i,v in enumerate(b['pivot'])]
    for c in b.get('cubes',[]):
        for key in ('origin','pivot'):
            if key in c: c[key]=[v-offset[i] for i,v in enumerate(c[key])]
ammo['minecraft:geometry'][0]['description']['identifier']='geometry.round_792_mauser'
js(A/'geo/round_792_mauser.geo.json',ammo)
def frames(items): return {str(t):v for t,v in items}
cycle=next(a for a in m['animations'] if a['name']=='cycle.animation')
bolt={}
for animator in cycle['animators'].values():
    if animator['name']!='bolt': continue
    for k in sorted(animator.get('keyframes',[]),key=lambda k:k['time']):
        bolt.setdefault(k['channel'],{})[str(k['time'])]=[float(k['data_points'][0][a]) for a in 'xyz']
# Complete the author's cycle with an explicit return to battery.
bolt['position']['0.625']=[0,0,0]
# Lift, retract, feed forward, then lock: hold the handle up during bolt travel.
bolt['rotation']=frames([(0,[0,0,0]),(.125,[0,0,-90]),(.41667,[0,0,-90]),(.625,[0,0,0])])
bolt['position']=frames([(0,[0,0,0]),(.125,[0,0,0]),(.25,[0,0,-3.5]),(.34,[0,0,-3.5]),(.50,[0,0,0]),(.625,[0,0,0])])
for scoped in (False,True):
    name='kar98k_scoped' if scoped else 'kar98k'; anim={}
    def add(n,length,b,loop=False): anim['animation.kar98k.'+n]={'loop':loop,'animation_length':length,'bones':b}
    add('display',0,{'kar98k_root':{'rotation':[0,0,0]}} ,True)
    add('holding',2,{'kar98k_root':{'position':frames([(0,[0,0,0]),(1,[0,.025,0]),(2,[0,0,0])])}},True)
    add('stowed',0,{'kar98k_root':{'rotation':[28,0,-8],'position':[0,-4,1]}},True)
    add('stow',.45,{'kar98k_root':{'rotation':frames([(0,[0,0,0]),(.45,[28,0,-8])]),'position':frames([(0,[0,0,0]),(.45,[0,-4,1])])}})
    add('draw',.4,{'kar98k_root':{'rotation':frames([(0,[28,0,-8]),(.4,[0,0,0])]),'position':frames([(0,[0,-4,1]),(.4,[0,0,0])])}})
    cb=copy.deepcopy(bolt)
    add('cycle',.8,{'bolt':cb})
    fb={ch:{str(round(float(t)+.18,5)):v for t,v in f.items()} for ch,f in bolt.items()}
    for ch in fb: fb[ch]['0']=[0,0,0]
    add('fire',1.0,{'bolt':fb,'trigger':{'rotation':frames([(0,[0,0,0]),(.05,[8,0,0]),(.18,[0,0,0])])},'kar98k_root':{'position':frames([(0,[0,0,0]),(.06,[0,0,1.1]),(.18,[0,0,.2]),(1,[0,0,0])]),'rotation':frames([(0,[0,0,0]),(.06,[-3 if scoped else -5,0,0]),(.18,[-1,0,0]),(1,[0,0,0])])},'bullet_in_chamber':{'position':frames([(0,[0,0,0]),(.40,[0,0,-3]),(.48,[-2,1,-3]),(.65,[-6,-2,-3])])}})
    for n,length in [('reload_empty',2.4 if not scoped else 1.5),('reload_tactical',1.5)]:
        rb={'bolt':{'rotation':frames([(0,[0,0,0]),(.15,[0,0,-22.5]),(length-.2,[0,0,-22.5]),(length,[0,0,0])]),'position':frames([(0,[0,0,0]),(.3,[0,0,-3.5]),(length-.3,[0,0,-3.5]),(length,[0,0,0])])},'kar98k_root':{'rotation':frames([(0,[0,0,0]),(.25,[8,0,18 if scoped else 10]),(length-.25,[8,0,18 if scoped else 10]),(length,[0,0,0])])},'bullet_under_bolt':{'position':frames([(0,[-2,3,-.5]),(.4,[-2,3,-.5]),(length-.4,[0,0,0]),(length,[0,0,0])])}}
        if not scoped and n=='reload_empty':
            # The clip stays in its guide while the separate bullet stack strips downward.
            rb['clip']={'position':frames([(0,[-6.05,4,0]),(.35,[-6.05,4,0]),(.65,[-6.05,-.6,0]),(1.85,[-6.05,-.6,0]),(2.05,[-8.05,2.4,1]),(2.25,[-10.05,1.4,2])]),
                        'rotation':frames([(0,[0,0,0]),(1.85,[0,0,0]),(2.25,[15,0,45])])}
            rb['bullets']={'position':frames([(0,[0,0,0]),(.75,[0,0,0]),(1.55,[0,-2.8,0]),(length,[0,-2.8,0])])}
            # No second loose cartridge floating beside the five-round clip.
            rb['bullet_under_bolt']={'position':[0,0,0]}
        rb['bolt']['rotation']=frames([(0,[0,0,0]),(.15,[0,0,-90]),(length-.15,[0,0,-90]),(length,[0,0,0])])
        rb['bolt']['position']=frames([(0,[0,0,0]),(.15,[0,0,0]),(.3,[0,0,-3.5]),(length-.55,[0,0,-3.5]),(length-.15,[0,0,0]),(length,[0,0,0])])
        add(n,length,rb)
    # GeckoLib consumes timestamps in insertion order: zero must come first.
    for animation in anim.values():
        for bone in animation['bones'].values():
            for channel, keys in list(bone.items()):
                if isinstance(keys, dict):
                    bone[channel] = dict(sorted(keys.items(), key=lambda pair: float(pair[0])))
    js(A/f'animations/{name}.animation.json',{'format_version':'1.8.0','animations':anim})
    display=json.loads((A/'models/item/model10.json').read_text()); display['textures']['particle']='arms_and_armistice:entity/kar98k_scoped'
    js(A/f'models/item/{name}.json',display)
display=json.loads((A/'models/item/shell_12_gauge.json').read_text()); display['textures']={'particle':'arms_and_armistice:entity/kar98k_scoped'}
js(A/'models/item/round_792_mauser.json',display)
print('Exported both rifle variants, source bolt cycle, and ammunition.')
