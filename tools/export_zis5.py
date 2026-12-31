from pathlib import Path
import json,copy,shutil,importlib.util
ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/'src/main/resources/assets/arms_and_armistice'
spec=importlib.util.spec_from_file_location('kubel_export',ROOT/'tools/export_kubelwagen.py'); exporter=importlib.util.module_from_spec(spec);spec.loader.exec_module(exporter)
SOURCE=ROOT/'tools/blockbench/zis5/ZIS-5.bbmodel'
CENTER=(1.25,-.08072,39.275)
def translated(v):return [round(v[i]-CENTER[i],6) for i in range(3)]
def main():
 original=json.loads(SOURCE.read_text(encoding='utf8'));m=copy.deepcopy(original)
 locators={e['uuid'] for e in m['elements'] if e['type']!='cube'}
 m['elements']=[e for e in m['elements'] if e['type']=='cube']
 def clean(node):
  if isinstance(node,str):return None if node in locators else node
  node['children']=[v for n in node.get('children',[]) if (v:=clean(n)) is not None];return node
 m['outliner']=[v for n in m['outliner'] if (v:=clean(n)) is not None]
 for e in m['elements']:
  for k in ('from','to','origin'):
   if k in e:e[k]=translated(e[k])
 for g in m['groups']:g['origin']=translated(g['origin'])
 exporter.export(m,'zis5')
 path=ASSETS/'geo/zis5.geo.json';geo=json.loads(path.read_text());desc=geo['minecraft:geometry'][0]['description'];desc.update(visible_bounds_width=11,visible_bounds_height=6,visible_bounds_offset=[0,2,0]);exporter.write_json(path,geo)
 # Preserve authored forward/reverse direction; complete the static rear axle and seamless reverse loop.
 # Front axle rotation belongs on each wheel so steering rotates around the wheel's own upright axis.
 animations={}
 for name,angle in [('forward',-360),('reverse',360)]:
  bones={bone:{'rotation':{'0':[0,0,0],'1':[angle,0,0]}} for bone in ('left_front_wheel','right_front_wheel','back_wheel_set')}
  animations[name]={'loop':True,'animation_length':1,'bones':bones}
 animations['idle']={'loop':True,'animation_length':1,'bones':{}}
 exporter.write_json(ASSETS/'animations/zis5.animation.json',{'format_version':'1.8.0','animations':animations})
 seats={e['name']:translated(e['position']) for e in original['elements'] if e['type']=='locator'}
 exporter.write_json(ROOT/'tools/blockbench/zis5/seat_positions.json',seats)
 print('Seat markers:',seats)
if __name__=='__main__':main()
