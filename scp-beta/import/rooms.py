"""Read only placement operations and arithmetic from javap output."""
import re,operator,math,random,json,collections
from pathlib import Path
ids={}
for chunk in re.split(r'\n +\d+: new +#',open('amq').read())[1:]:
 a=re.search(r'putstatic .*Field (\w+):L',chunk)
 b=re.search(r'(?:bipush +|sipush +|iconst_)(\d+)',chunk)
 if a and b:ids['amq.'+a[1]]=int(b[1])
ids['amq.ae']=35
def parse(body):
 code={}
 for line in body.splitlines():
  m=re.match(r'\s*(\d+): (\w+)\s*(.*)',line)
  if m:code[int(m[1])]=(m[2],m[3].split('//')[0].strip(),m[3].split('//')[-1].strip().split(' ',1)[-1])
 return code,list(code)
def run(method,L):
 code,ops=methods[method];at=0;S=[];pop=S.pop;push=S.append
 for tick in range(1500000):
  pc=ops[at];at+=1
  op,arg,desc=code[pc]
  if op.endswith('return'):return
  if op=='goto':at=ops.index(int(arg))
  elif op.startswith('if'):
   b=pop();a=pop() if 'cmp' in op else b
   if 'cmp' not in op:b=0
   if getattr(operator,{'ifnull':'eq','ifnonnull':'ne'}.get(op,op[-2:]))(a,b):at=ops.index(int(arg))
  elif op=='iinc':
   i,v=map(int,arg.split(','));L[i]+=v
  elif op=='dup':push(S[-1])
  elif op=='pop':pop()
  elif op=='new':push(1)
  elif op.startswith('ldc'):push(0 if not re.fullmatch(r'[-.0-9]+[df]?',desc) else float(desc.rstrip('df')))
  elif 'const_' in op:push(int(op.split('_')[1].replace('m','-')))
  elif op in ['sipush','bipush']:push(int(arg))
  elif op=='iaload':idx=pop();push(pop()[idx])
  elif 'load' in op:push(L[int(arg or op[-1])])
  elif 'store' in op:L[int(arg or op[-1])]=pop()
  elif op in ['i2d','i2f','f2d','d2f']:pass
  elif op in ['d2i','f2i']:push(int(pop()))
  elif op[1:] in ['add','sub','mul','div','rem','and']:
   b=pop();a=pop();push(getattr(operator,{'div':'truediv','rem':'mod','and':'and_'}.get(op[1:],op[1:]))(a,b))
  elif op[1:]=='neg':push(-pop())
  elif op in ('dcmpl','dcmpg','fcmpl','fcmpg'):
   b=pop();a=pop();push((a>b)-(a<b))
  elif op=='getstatic':
   key=desc.split(':')[0]
   push({'r.b':[0,0],'r.c':[0,1],'r.d':[0,0]}.get(key,ids.get(key,key.split('.')[-1])))
  elif op=='getfield':
   obj=pop();push(obj if desc.startswith('amq.cm') else arrays.get(desc.split(':')[0],0))
  elif op=='putfield':pop();pop()
  elif op.startswith('invoke'):
   fn,sig=desc.split(':',1);types,ret=sig[1:].split(')')
   params=[pop() for _ in re.findall(r'L[^;]+;|[IFDZB]',types)][::-1]
   if op!='invokestatic':pop()
   val=1
   if fn in ['yc.e','yc.b','yc.d','yc.c'] and types in ['IIII','IIIII']:
    blocks[tuple(params[:3])]=(params[3],params[4] if len(params)>4 else 0)
   elif fn=='yc.a' and types=='III':val=blocks.get(tuple(params),(0,0))[0]
   elif fn=='tx.a' or fn.endswith('placeDoorBlock'):
    x,y,z,direction=params[1:5];blocks[x,y,z]=(71,direction);blocks[x,y+1,z]=(71,direction+8)
   elif fn in ('spawnRoom','generateStairs','generateChamber','circle','sphere'):
    run(fn,dict(enumerate(params if op=='invokestatic' else [0]+params)))
   elif fn=='java/lang/Math.floor':val=math.floor(params[0])
   elif fn=='java/lang/Math.IEEEremainder':val=math.remainder(*params)
   elif fn=='java/util/Random.nextInt':val=rng.randrange(params[0])
   elif fn=='java/util/Random.nextFloat':val=.5
   elif fn=='spawnCreature':
    if fn in methods:run(fn,{0:0,1:0,2:params[2],4:params[3],6:params[4]})
   elif types in ('DDDFF','DDD') and 'SCPEntity' in fn:spawns.append([fn.split('SCPEntity')[1].split('.')[0],*params[:3]])
   if ret!='V':push(val)
  else:raise ValueError((op,arg,desc))
 raise RuntimeError(method)
rooms={}
for c in open('documents').read().split('public class SCPCraft.items.SCPItem')[1:]:
 arrays={}
 for arr,label in re.findall(r'newarray +int(.*?)putfield.*?Field (pipes\d*):',c,re.S):
  arrays[label]=[int(x) for x in re.findall(r'iconst_(\d)\s+\d+: iastore',arr)]
 name=c.split()[0];methods={};blocks={};spawns=[];rng=random.Random(12)
 for m in re.finditer(r'^  (?:public|private|protected) (?:static )?\w+ (\w+)\((.*?)\);\n    Code:\n(.*?)(?=\n\n|\n})',c,re.S|re.M):
  if m[1]!='a' or m[2].startswith('ur, qx, yc'):methods[m[1]]=parse(m[3])
 if 'a' not in methods:continue
 try:run('a',{0:0,1:0,2:0,3:0,4:0,5:-1,6:0,7:1,8:0,9:0,10:0})
 except Exception as e:print(name,'ERROR',e);continue
 if blocks or spawns:
  print(name,len(blocks),spawns,collections.Counter(v[0] for v in blocks.values()))
  rooms[name]=[spawns,[[*xyz,*block] for xyz,block in blocks.items()]]
Path('rooms.json').write_text(json.dumps(rooms))
