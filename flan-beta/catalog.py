"""Translate item properties from the seven historical packs into a compact Beta registry."""
from pathlib import Path
from collections import Counter
import re
root=Path('/tmp/oldflandefs/jars/Flan')
parts='''Глиняно-песчаная смесь|Стекловолокно|Батарейка D|Пена|Пластик|Пружина|Ствол зенитки|Крыло биплана|Бомбоотсек|Гусеница|Звено гусеницы|Канистра топлива|Металлическая кабина|Металлический винт|Металлический хвост|Секция крыла|Малое металлическое крыло|Пассажирский отсек|Поршень двигателя|Ротативный двигатель|Шасси автомобиля|Ствол танка|Корпус танка|Башня танка|Крыло триплана|Двигатель V4|Двигатель V6|Двигатель V8|Колесо|Деревянная кабина|Деревянный винт|Деревянный хвост|Деревянное крыло'''.split('|')
teams=['Морпех','Спецназ','Синие','Красные','США','Британия','Британия • пустыня','Германия','Германия • пустыня','Япония','СССР']
def title(d):
 n=d['Name'];k=d['Kind'];p=d['Pack']
 if k=='parts':return names[d['ShortName']]
 if k=='armorFiles':
  t={'Helmet':0,'Hat':0,'Chest':1,'Body':1,'Legs':2,'Pants':2,'Boots':3}[d['Type']]
  d['Slot']=str(t)
  idx=['marine','spetsnaz','blue','red','american','british','britishDesert','german','germanDesert','japanese','russian']
  d['Team']=str(max(i for i,s in enumerate(idx) if d['ShortName'].startswith(s)))
  return ['Шлем','Бронежилет','Штаны','Ботинки'][t]+' · '+teams[int(d['Team'])]
 if k=='boxes':return 'Оружейный ящик · '+dict(modern='Modern',nerf='Nerf',american='США',british='Британия',german='Германия',japanese='Япония',russian='СССР')[d['ShortName']]
 if k=='guns' and n in ['Binoculars','Knife']:return ('Бинокль' if n=='Binoculars' else 'Нож')+' · '+p
 n={'Large Bomb':'Большая бомба','Small Bomb':'Малая бомба','Tank Shell':'Танковый снаряд','Napalm':'Напалм','Crossbow':'Арбалет','Crossbow Bolt':'Арбалетный болт','Biplane':'Биплан','Two Seat Biplane':'Двухместный биплан','Axe':'Топор Quake','Shotgun Shells':'Патроны Quake','Shotgun':'Дробовик Quake','Double Barrelled Shotgun':'Двустволка Quake','Gold Desert Eagle':'Золотой Desert Eagle','Ak47':'АК-47','AK74':'АК-74','Nerf Clip System Dart':'Дротик Nerf','Nerf Whistler Dart':'Свистящий дротик Nerf'}.get(n,n)
 if ' Ammo' in n:n='Боеприпасы '+n.split(' Ammo')[0]+' ×'+d.get('RoundsPerItem','1')
 return n.replace(' AA Gun',' · зенитка').replace(' Bomber',' · бомбардировщик').replace(' Dart Drum',' · барабан').replace(' Dart Belt',' · лента').replace(' Dart Clip',' · магазин')
rows=[];recipes=[];trades=[]
for kind in ['guns','bullets','armorFiles','parts','boxes','aaguns','planes','vehicles']:
 for f in sorted(root.glob('*/'+kind+'/*.txt')):
  d=dict(Kind=kind,Pack=f.parents[1].name[:-5])
  lines=f.read_text(encoding='latin1').splitlines()
  for i,s in enumerate(lines):
   a=s.split()
   if len(a)<2 or a[0].startswith('//'):continue
   key=a[0];value=' '.join(a[1:])
   if key in ['AddCollisionBox','WheelPosition']:
    value=','.join(a[2:5]+[a[5] if key=='AddCollisionBox' else '5'])
    d['Bounds']=d.get('Bounds','')+value+';'
    continue
   if key=='Ammo'  and key in d:value=d[key]+','+value
   if key in ['AddGun','AddAmmo']:
    trades.append((d['ShortName'],a[1],a[2:]));continue
   if key=='Recipe':
    grid=lines[i+1:i+4]
    grid=[l for l in grid if l.strip() and not l.startswith('//') and len(l)<=3]
    recipes.append((d,grid,a[1:]))
   if key in ['SmeltableFrom','ShapelessRecipe']:recipes.append((d,[key],a[1:]))
   d[key]=value
  rows.append(d)
assert len(rows)==len(set(r['ShortName'] for r in rows))==230
names=dict(zip([r['ShortName'] for r in rows if r['Kind']=='parts'],parts,strict=True))
core=['Малый авиационный стол','Большой авиационный стол','Автомобильный стол','Жезл владения','Жезл связи','Жезл карты','Жезл удаления','Флаг','Генератор предметов','Точка появления игрока','Генератор техники']
for i,n in enumerate(core):rows.append(dict(ShortName='core'+str(i),Pack='Flan',Kind='core',Name=n))
ids=dict(iron=265,glass=20,gunpowder=289,sulphur=289,log=17,leather=334,blockIron=42,dyePowder=351,ingotGold=266,clay=337,sand=12,redstone=331,slimeball=341,wood=5,stick=280,trapdoor=96,coal=263,minecart=328,fenceIron=101,doorIron=330,flintAndSteel=259,tnt=46,string=287,feather=288,flint=318,boat=333)
def item(n):
 k,_,v=n.partition('.')
 return str(ids[k])+':'+(v or '0')
out=[]
for i,d in enumerate(rows,8804):
 d['ItemID']=str(i);ids[d['ShortName']]=i
 d['Name']=title(d)
 keys='ItemID Kind Pack Name ShortName Ammo ReloadTime Recoil Damage Accuracy ShootDelay Mode NumBullets LoadIntoGun MeleeDamage ZoomLevel RoundsPerItem MaxStackSize Explosion Slot Team StackSize Icon TopTexture SideTexture ArmourTexture Bounds Health HitBoxSize'.split()
 out.append('\t'.join(k+'='+d[k] for k in keys if k in d))
Path('pack/catalog.tsv').write_text('\n'.join(out)+'\n')
def output(d):return str(d['ItemID'])+':'+d.get('RecipeOutput','1')
data=[]
for d,g,a in recipes:
 if g[0] in ('SmeltableFrom','ShapelessRecipe'):a=list(map(item,a))
 else:a=[item(v) if i%2 else v for i,v in enumerate(a)]
 data.append(' '.join([output(d),'|'.join(g).replace(' ','_')]+a))
Path('pack/recipes.txt').write_text('\n'.join(data)+'\n')
offers=[]
for box,key,a in trades:
 assert len(a)%2==0
 offers.append(' '.join([str(ids[box]),str(ids[key])]+[item(k)+':'+n for n,k in zip(a[::2],a[1::2])]))
Path('pack/offers.txt').write_text('\n'.join(offers)+'\n')
print(Counter(d['Kind'] for d in rows),len(data),len(offers))
labels=dict(guns='Оружие и оптика',bullets='Боеприпасы',armorFiles='Броня',parts='Детали',boxes='Оружейные ящики',aaguns='Зенитки',planes='Самолёты',vehicles='Машины',core='Оборудование')
items={d['ShortName']:d for d in rows}
with open('ITEMS-RU.md','w') as f:
 print('# Каталог FlanBeta 0.4\n\nID 8800–8803 оставлены за К-12, Вектором-24 и их магазинами. Ниже перечислены 241 добавленная позиция и совместимые боеприпасы. В скобках указан ID магазина или снаряда.',file=f)
 for kind,label in labels.items():
  print('\n## '+label+'\n\n| ID | Название | Набор | Боеприпасы |\n|---:|---|---|---|',file=f)
  for d in rows:
   if d['Kind']!=kind:continue
   links=', '.join(items[x]['Name']+' ('+items[x]['ItemID']+')' for x in d.get('Ammo','').split(',') if x)
   print('| '+' | '.join([d['ItemID'],d['Name'],d['Pack'],links])+' |',file=f)
