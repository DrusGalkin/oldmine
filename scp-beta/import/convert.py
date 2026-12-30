# Convert constant Techne cuboids without executing any of the archived classes.
import re,zipfile,struct,pathlib
from pathlib import Path
src=zipfile.ZipFile("minecraft.jar")
out=Path('../out/scpb'); out.mkdir(parents=True,exist_ok=True)
def tex(name,file):
 data=src.read("SCPCraft/textures/"+name+".png")
 (out/(file+'.png')).write_bytes(data)
 return struct.unpack('>II',data[16:24])
for file in ['SCPItems','SCPblox','SCPPearls']:tex(file,file)
skins={'019n2':'019-2','594UnSheered':'594Unsheered','096Cry':'096Crying','096Aggro':'096Mad','096Docile':'096Crying','131':'131A','682':'Bosses/682/682','Real682':'Bosses/682/682','538':'SCP538','966':'966Infrared','629':'629Armed'}
skins.update({'217'+kind:'SCP217/SCP'+kind for kind in 'Cow Pig Creeper Spider Zombie Testificate'.split()})
for chunk in open('models').read().split('public class SCPCraft.models.SCPModel')[1:]:
 name=chunk.split()[0]
 try: width,height=tex('mobs/'+skins.get(name,name),'SCP'+name[3:] if name.startswith('217') else name)
 except KeyError:continue
 body=chunk.split('Code:',1)[1].split('return',1)[0]
 parts={}; values=[]; label='';uv=[]
 for line in body.splitlines():
  m=re.search(r'(?:bipush +|sipush +|iconst_|fconst_|// float )([-\d.E]+)',line)
  if m:values.append(m[1])
  if name=='999' and 'iload_1' in line:values.append('16')
  if 'Method ayf."<init>"' in line: uv=values[-2:];values=[]
  m=re.search(r'Field (\w+):Layf;',line)
  if m:
   label=m[1]
   if 'putfield' in line:parts[label]=[uv,[],[0]*3,[0]*3,0]
   values=[]
  if not label:continue
  p=parts[label]
  if 'Method ayf.a:(FFFIII' in line:p[1]=values+([0] if len(values)==6 else [])
  if 'Method ayf.a:(FFF)V' in line:p[2]=values
  if 'Method setRotation:' in line:p[3]=values
  if 'Field ayf.i:Z' in line:p[4]=values[-1]
  if 'Method ' in line or 'putfield' in line:values=[]
 rows=[]
 for label,(uv,box,origin,rot,mirror) in parts.items():
  row=[label,width,height,*uv,*box,*origin,*rot,mirror]
  if len(row)!=19: print('skip',name,label,row);continue
  rows.append(' '.join(map(str,row)))
 if rows:(out/(name+'.model')).write_text('\n'.join(rows)+'\n')
 print(name,width,height,len(rows),len(parts))
for name in ['infrared_1','SCPPosters']+['mobs/'+s for s in '151 131B 513 513B 966Invis 629UnArmed 50AEJ MrDeeds'.split()]+['mobs/Bosses/015/015BossPhase'+s for s in ('Half','Dead')]+['mobs/SCP217/SCP'+s for s in 'Cow Pig Creeper Spider Zombie Testificate'.split()]:
 tex(name,name.split('/')[-1])
