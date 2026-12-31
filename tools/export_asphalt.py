from pathlib import Path
import json,copy,re,base64,shutil
ROOT=Path(__file__).resolve().parents[1];S=ROOT;A=S/'src/main/resources/assets/arms_and_armistice';D=S/'src/main/resources/data';srcdir=S/'tools/asphalt_sources';srcdir.mkdir(parents=True,exist_ok=True)
def dump(p,m):p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(m,indent=2)+'\n',encoding='utf-8')
files={}
for p in srcdir.glob('asphalt*.bbmodel'):
 key=re.sub(r' \(\d+\)$','',p.stem)
 if key not in files or p.stat().st_mtime>files[key].stat().st_mtime:files[key]=p
sources={}
for key,p in files.items():
 m=json.loads(p.read_text());sources[key]=m
def export(m,name):
 shift=[-min(e['from'][i] for e in m['elements']) for i in range(3)]
 els=[];res=m['resolution']
 for e in m['elements']:
  if not e.get('export',True):continue
  q={'from':[e['from'][i]+shift[i] for i in range(3)],'to':[e['to'][i]+shift[i] for i in range(3)],'faces':{}}
  assert not any(e.get('rotation',[])),name
  for side,f in e['faces'].items():
   if f.get('texture') is None:continue
   v={'texture':'#0','uv':[f['uv'][0]*16/res['width'],f['uv'][1]*16/res['height'],f['uv'][2]*16/res['width'],f['uv'][3]*16/res['height']]}
   for k in ['rotation','cullface','tintindex']:
    if k in f:v[k]=f[k]
   q['faces'][side]=v
  els.append(q)
 t=m['textures'][0];p=A/f'textures/block/{name}.png';p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(base64.b64decode(t['source'].split(',',1)[1]))
 return {'parent':'minecraft:block/block','textures':{'0':'arms_and_armistice:block/'+name,'particle':'arms_and_armistice:block/'+name},'elements':els}
models={name:export(m,name) for name,m in sources.items()}
# Crop UVs using each face's normal block-coordinate axes, preserving painted line placement.
def crop(e,lo,hi):
 q=copy.deepcopy(e);oldlo=e['from'];oldhi=e['to'];q['from']=lo;q['to']=hi
 axes={'north':(0,True,1,True),'south':(0,False,1,True),'east':(2,True,1,True),'west':(2,False,1,True),'up':(0,False,2,False),'down':(0,False,2,True)}
 for side,f in q['faces'].items():
  u0,v0,u1,v1=f['uv'];ax,rev,ay,revy=axes[side]
  def span(axis,flip):
   a=(lo[axis]-oldlo[axis])/(oldhi[axis]-oldlo[axis]);b=(hi[axis]-oldlo[axis])/(oldhi[axis]-oldlo[axis]);return (1-b,1-a) if flip else (a,b)
  x0,x1=span(ax,rev);y0,y1=span(ay,revy);f['uv']=[u0+(u1-u0)*x0,v0+(v1-v0)*y0,u0+(u1-u0)*x1,v0+(v1-v0)*y1]
  if 'cullface' in f:
   axis={'east':0,'west':0,'up':1,'down':1,'north':2,'south':2}[side]
   boundary=hi[axis] if side in ['east','up','south'] else lo[axis]
   if boundary not in [0,16]:f.pop('cullface')
 return q
for name,base,boxes in [('asphalt_slab_whiteline','asphalt_block_whiteline',[([0,0,0],[16,8,16])]),('asphalt_stair_yellowline_2','asphalt_block_yellowline_2',[([0,0,0],[16,8,16]),([8,8,0],[16,16,16])])]:
 m=copy.deepcopy(models[base]);m['elements']=[crop(m['elements'][0],lo,hi) for lo,hi in boxes];models[name]=m
allids=[]
lang=json.loads((ROOT/'src/main/resources/assets/arms_and_armistice/lang/en_us.json').read_text(encoding='utf-8'))
for shape in ['block','slab','stair']:
 for marking in ['', '_whiteline','_yellowline']:
  for stage in range(4):
   name='asphalt_'+shape+marking+('' if stage==0 else '_'+str(stage+1));model=models[name];dump(A/f'models/block/{name}.json',model)
   full='asphalt_block'+marking+('' if stage==0 else '_'+str(stage+1))
   if shape=='slab':
    top=copy.deepcopy(model);top['elements']=[copy.deepcopy(e) for e in model['elements']]
    for e in top['elements']:
     e['from'][1]+=8;e['to'][1]+=8
     if 'down' in e['faces']:e['faces']['down'].pop('cullface',None)
     e['faces']['up']['cullface']='up'
    dump(A/f'models/block/{name}_top.json',top)
   if shape=='stair':
    upper=model['elements'][1];outer=copy.deepcopy(model);outer['elements']=[model['elements'][0],crop(upper,[8,8,8],[16,16,16])]
    inner=copy.deepcopy(model)
    # Extra quarter uses the matching full-block atlas to keep road markings continuous.
    extra=crop(models[full]['elements'][0],[0,8,8],[8,16,16]);extra['faces']={k:dict(v,texture='#full') for k,v in extra['faces'].items()}
    inner['textures']['full']=models[full]['textures']['0'];inner['elements'].append(extra)
    dump(A/f'models/block/{name}_inner.json',inner);dump(A/f'models/block/{name}_outer.json',outer)
   for waxed in [False,True]:
    block=('waxed_' if waxed else '')+name;allids.append('arms_and_armistice:'+block);variants={}
    for facing,y in [('north',180),('east',270),('south',0),('west',90)]:
     # Cubes/slabs use the authored north/south line axis. Stairs use vanilla east-facing base geometry.
     if shape=='block':variants[f'facing={facing}']={'model':'arms_and_armistice:block/'+name,'y':y}
     elif shape=='slab':
      for typ in ['bottom','top','double']:
       mod=full if typ=='double' else name+('_top' if typ=='top' else '')
       variants[f'facing={facing},type={typ}']={'model':'arms_and_armistice:block/'+mod,'y':y}
     else:
      yaw={'east':0,'south':90,'west':180,'north':270}[facing]
      for half in ['bottom','top']:
       for corner in ['straight','inner_left','inner_right','outer_left','outer_right']:
        rot=yaw-(90 if corner.endswith('left') else 0)+(90 if half=='top' and corner!='straight' else 0)
        modelname=name+('_inner' if corner.startswith('inner') else '_outer' if corner.startswith('outer') else '')
        variants[f'facing={facing},half={half},shape={corner}']={'model':'arms_and_armistice:block/'+modelname,'y':rot%360,'x':180 if half=='top' else 0}
    dump(A/f'blockstates/{block}.json',{'variants':variants});dump(A/f'models/item/{block}.json',{'parent':'arms_and_armistice:block/'+name})
    funcs=[]
    if shape=='slab':funcs.append({'function':'minecraft:set_count','count':2,'conditions':[{'condition':'minecraft:block_state_property','block':'arms_and_armistice:'+block,'properties':{'type':'double'}}]})
    funcs.append({'function':'minecraft:explosion_decay'})
    dump(D/f'arms_and_armistice/loot_tables/blocks/{block}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'arms_and_armistice:'+block,'functions':funcs}],'conditions':[]} ]})
    stageword=['Fresh','Worn','Weathered','Aged'][stage];markword={'':'','_whiteline':' White-Line','_yellowline':' Yellow-Line'}[marking];shapeword={'block':'','slab':' Slab','stair':' Stairs'}[shape]
    lang['block.arms_and_armistice.'+block]=('Waxed ' if waxed else '')+stageword+' Asphalt'+markword+shapeword
    if waxed:dump(D/f'arms_and_armistice/recipes/{block}.json',{'type':'minecraft:crafting_shapeless','ingredients':[{'item':'arms_and_armistice:'+name},{'item':'minecraft:honeycomb'}],'result':{'item':'arms_and_armistice:'+block}})
    if shape!='block':
     ingredient=('waxed_' if waxed else '')+full
     dump(D/f'arms_and_armistice/recipes/{block}_stonecutting.json',{'type':'minecraft:stonecutting','ingredient':{'item':'arms_and_armistice:'+ingredient},'result':'arms_and_armistice:'+block,'count':2 if shape=='slab' else 1})
     dump(D/f'arms_and_armistice/recipes/{block}_crafting.json',{'type':'minecraft:crafting_shaped','pattern':['###'] if shape=='slab' else ['#  ','## ','###'],'key':{'#':{'item':'arms_and_armistice:'+ingredient}},'result':{'item':'arms_and_armistice:'+block,'count':6 if shape=='slab' else 4}})
dump(A/'lang/en_us.json',lang)
for tag,values in [('mineable/pickaxe',allids),('slabs',[x for x in allids if 'slab' in x]),('stairs',[x for x in allids if 'stair' in x])]:
 rel=Path('src/main/resources/data/minecraft/tags/blocks')/(tag+'.json');original=ROOT/rel;m=json.loads(original.read_text()) if original.exists() else {'replace':False,'values':[]};m['values']=list(dict.fromkeys(m['values']+values));dump(S/rel,m)
print('Prepared 36 shapes/stages plus 36 waxed variants, models, loot and recipes')
