"""Convert the supplied Flan's Mod model sources to Beta meshes without running Java."""
from pathlib import Path
import math
import re
import struct
import sys
import zipfile

models = 'BF109 Camel Fokker Lancaster BF109 Spitfire Biplane TwoSeatBiplane Jeep Kubel Panzer Sherman'.split()


def read_parts(src):
    src = re.sub(r'/\*.*?\*/|//[^\n]*', '', src, flags=re.S).split('private void translateAll')[0]
    for key, value in re.findall(r'byte (\w+) = (\d+);', src):
        src = re.sub(r'\b'+key+r'\b', value, src)

    def number(expr):
        expr = expr.replace('(float)Math.PI', str(math.pi)).replace('F', '').strip()
        if not re.fullmatch(r'[-+0-9. /]+', expr):
            raise ValueError(expr)
        return sum(math.prod(float(v) if not i else 1/float(v)
                             for i, v in enumerate(term.split('/')))
                   for term in expr.replace(' ', '').replace('-', '+-').split('+') if term)

    parts = {}
    for key, op in re.findall(r'(\w+(?:\[\d+\])+)([^;]*);', src):
        op = op.strip()
        if 'new ModelRendererTurbo(this' in op:
            parts[key] = dict(uv=list(map(int, op.split(',')[1:3])), pivot=[0]*3,
                              angles=[0]*3, mirror=[1]*3)
        elif 'makeProp(' in op:
            for i in range(3):
                parts[key+f'[{i}]'] = dict(uv=[40,345], pivot=list(map(int,re.findall('-?\\d+', op))),
                                           angles=[0]*3, mirror=[1]*3, box=[0,-32,-2,2,32,4])
        elif op.startswith('.'):
            p = parts[key]
            method = op[1:].split('(')[0].split('=')[0].strip()
            args = op[op.find('(')+1:-1].split(',')
            if method in ('addBox','addTrapezoid'):
                p['box'] = list(map(number,args[:8]))
                if len(args)>8:
                    p['face'] = args[8].split('_')[-1]
            elif method == 'addShape3D':
                # Lancaster tail panels. Shear the floor and taper the side panels to a point.
                p['box'] = [128,-65,-15,160,1,30] if key=='bodyModel[13]' else [128,-64,number(args[2]),160,16,1]
                p['tail'] = True
                p['angles'][0] = 0
            elif method in ('setRotationPoint','setPosition'):
                p['pivot'] = list(map(number,args))
            elif method.startswith('rotateAngle'):
                if 'tail' not in p:
                    p['angles']['XYZ'.index(method[-1])] = number(op.split('=')[1])
            elif method == 'doMirror':
                p['mirror'] = [-1 if a.strip()=='true' else 1 for a in args]
            elif method != 'flip':
                raise ValueError(op)
    return parts, list(map(int,re.findall(r'int texture[XY] = (\d+)',src)))


def mesh(src):
    parts,(tw,th) = read_parts(src)
    groups = {None:[]}
    for key,p in parts.items():
        x,y,z,w,h,d,expand,taper = (p['box']+[0,0])[:8]
        u,v = p['uv']
        px,py,pz = p['pivot']
        pivot = (px,-py-52 if 'makeProp(' in src else -py,-pz)
        prop = key.startswith('propeller')
        if prop:
            blades = [k for k in parts if k.startswith(key[:key.index(']')+1])]
            p['angles'][0] = math.tau*blades.index(key)/len(blades)
        vertices = groups.setdefault(pivot if prop else None,[])
        points = []
        for bits in [(0,0,0),(1,0,0),(1,1,0),(0,1,0),(0,0,1),(1,0,1),(1,1,1),(0,1,1)]:
            xyz = [a+b*s+(2*b-1)*expand for a,b,s in zip((x,y,z),bits,(w,h,d))]
            if taper:
                face = ['RIGHT','LEFT','TOP','BOTTOM','FRONT','BACK'].index(p['face'])
                if bits[face//2] == face%2:
                    for i in range(3):
                        if i != face//2:
                            xyz[i] += (2*bits[i]-1)*taper
            if 'tail' in p:
                xyz[1] = y-16*bits[0]+bits[1] if h==1 else y-16*bits[0]*bits[1]
            xyz = [a*b*c for a,b,c in zip(xyz,p['mirror'],(1,-1,-1))]
            for i,angle in enumerate(p['angles']):
                j,k = (i+1)%3,(i+2)%3
                a,b = xyz[j],xyz[k]
                c,s = math.cos(angle),math.sin(angle)
                xyz[j],xyz[k] = a*c-b*s,a*s+b*c
            points.append(xyz if prop else [a+b for a,b in zip(xyz,pivot)])
        faces = [('5126',d+w,d,d,h),('0473',0,d,d,h),('5401',d,0,w,d),
                 ('2376',d+w,0,w,d),('1032',d,d,w,h),('4567',2*d+w,d,w,h)]
        for indices,a,b,du,dv in faces:
            for index,i,j in zip(indices,(du,0,0,du),(0,0,dv,dv)):
                vertices.append((*points[int(index)],(u+a+i)/tw,(v+b+j)/th))
    base = -min(pt[1] for pt in groups[None])
    result = struct.pack('>if',len(groups),base)
    for pivot,vertices in groups.items():
        result += struct.pack('>3fi',*(pivot or (0,0,0)),len(vertices))
        result += b''.join(struct.pack('>5f',*vertex) for vertex in vertices)
    return result


with zipfile.ZipFile(sys.argv[1]) as archive:
    folder = Path('pack/rides')
    folder.mkdir(exist_ok=True)
    for item,name in enumerate(models,9022):
        path, = [f for f in archive.namelist() if f.endswith('/Model'+name+'.java')]
        data = mesh(archive.read(path).decode('latin1'))
        print(item,name,len(data))
        (folder/f'{item}.mesh').write_bytes(data)
