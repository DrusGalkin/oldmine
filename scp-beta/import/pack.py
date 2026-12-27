from pathlib import Path
import json,re,zipfile,sys
out=Path('../out/scpb')
r=json.load(open('rooms.json'))
with zipfile.ZipFile(sys.argv[1]) as z:
 for tag,file in {'073':'073','080':'080','076':'076','273':'273','015':'Bosses/015/015BossPhase1','019n2':'019-2','538':'SCP538'}.items():
  (out/(tag+'.png')).write_bytes(z.read('SCPCraft/textures/mobs/'+file+'.png'))
classmap={n.replace('-',''):c for n,c in re.findall(r'String SCP-(\S+) Spawned.*?§.(\w+)§f',open('documents').read())}
pearls={'354':15,'096':4,'261':11,'629':22,'1000':25,'131':7,'999':24,'049':0,'087':3,'173':10,'111':6,'294':13,'019':8,'457':17,'513':19,'914':23,'106':5,'538':20,'280':12,'080':2,'409':16,'310':14,'594':21,'143':9,'058':1,'006':28,'966':36,'872':35,'789J':34,'015':29,'053':31,'073':32,'027':30,'076':33,'997':37,'079':38,'372':39,'151':41,'472':40,'273':43,'822':45,'023':44,'009':46,'002':47}
for n,block in [('261',193),('294',225)]:r[n]=[[],[[0,0,0,block,0]]]
for n,block in [('006',223),('354',224)]:
 r[n]=[[],[[x,y,z,block if y==-1 and x*x+z*z<10 else 1,0] for x in range(-4,5) for z in range(-4,5) if x*x+z*z<18 for y in [-2,-1]]]
mapping={'Locker':191,'SCP914':192,'Machinery':194,'GrateBlock':196,'KeycardSlot':200,'KeycardSlotLv2':201,'KeycardSlotLv3':202,'BloodBlock':204,'CorrodedIron':205,'Granite':206,'Flesh':207,'Bone':208,'SCP015':209,'SCP009':210,'SCP019':211,'SCP076':212,'SCP079':213,'SCP143Sapling':214,'SCP151':215,'SCP310':216,'SCP409':217,'SCP513':218,'SCP789J':219,'Toilet':220,'woodDesk':233,'woodenChair':237,109:67,113:85,124:89,130:54,140:39,7:191}
order='173 096 049 106 682 999 131 457 023 053 058 087 111 280 372 629 513 1000 1440 966'.split()
order+=sorted(set(r)-set(order));assert set(order)==set(classmap)
with (out/'rooms.txt').open('w') as f:
 for n in order:
  spawns,blocks=r[n]
  print('@',n,{'Safe':253,'Euclid':254,'Keter':255}[classmap[n]],pearls.get(n,-1),file=f)
  for kind,x,y,z in spawns:
   print('s',{'015Boss':'015','096Docile':'096','ClassD027':'ClassDGuy','594':'594Naked'}.get(kind,kind),x,y,z,file=f)
  for x,y,z,i,m in blocks:
   i=mapping.get(i,i)
   if n=="002" and (x,y,z)==(5,6,0):m=4
   if n=="002" and (x,y,z)==(5,7,0):i,m=0,0
   if i in (200,201,202):m=0
   if i==71 and n=='111':i=64
   if n=='111' and y==-1:i=191
   if n in ('143','594','872') and y==-1 and i==0:i=2
   if n=='822' and (x,y,z)==(0,0,4):i=228
   print(x,y,z,i,m,file=f)
print(len(order),'documents')
