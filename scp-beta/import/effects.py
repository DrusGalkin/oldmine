from pathlib import Path
import zipfile,sys
z=zipfile.ZipFile(sys.argv[1])
folder=Path('../../1.8.1/data/.minecraft/resources/newsound/scpb')
folder.mkdir(exist_ok=True)
for path in z.namelist():
 if path.startswith('SCPCraft/sounds/') and path.lower().endswith('.wav') and path.count('/')==2:
  (folder/path.split('/')[-1].lower()).write_bytes(z.read(path))
for skin in ['classd_1','classd_2','912_1','912_2']:
 Path('../out/scpb/'+skin+'.png').write_bytes(z.read('SCPCraft/textures/'+skin+'.png'))
