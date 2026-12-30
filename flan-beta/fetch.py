from pathlib import Path
import requests,concurrent.futures as cf
rev='ef3d34a11427c6ee539e7cc2e0902b9b289cf629'
base='https://raw.githubusercontent.com/FlansMods/FlansMod/'+rev+'/'
def fetch(path):
 f=Path('/tmp/oldflandefs')/path
 if f.exists():return
 f.parent.mkdir(parents=True,exist_ok=True)
 for i in range(3):
  try:
   r=requests.get(base+path,timeout=10);r.raise_for_status();f.write_bytes(r.content);return
  except Exception as e:err=e
 print(err)
if __name__=='__main__':
 tree=requests.get('https://api.github.com/repos/FlansMods/FlansMod/git/trees/'+rev+'?recursive=1',timeout=12).json()['tree']
 paths=[x['path'] for x in tree if x['path'].startswith('jars/Flan/') and x['path'].endswith('.txt') and len(x['path'].split('/'))==5 and x['path'].split('/')[3] not in ('teams','classes')]
 print(len(paths),flush=True)
 with cf.ThreadPoolExecutor(10) as pool:list(pool.map(fetch,paths))
