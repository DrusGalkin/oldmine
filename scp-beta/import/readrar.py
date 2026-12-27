import ctypes as c,os,sys
lib=c.CDLL('libarchive.so.13')
def fun(n,r,*a):
 f=getattr(lib,'archive_'+n);f.restype=r;f.argtypes=a;return f
p,s,i=c.c_void_p,c.c_char_p,c.c_int
a=fun('read_new',p)()
fun('read_support_format_rar',i,p)(a)
fun('read_open_filename',i,p,s,i)(a,os.fsencode(os.path.expanduser('~/Загрузки/SCP CRAFT by Mikael Mosh.rar')),65536)
e=p()
while fun('read_next_header',i,p,p)(a,c.byref(e))==0:
 path=os.fsdecode(fun('entry_pathname',s,p)(e))
 print(path)
 if path in sys.argv[1:]:
  with open(os.path.basename(path),'wb') as out:
   if fun('read_data_into_fd',i,p,i)(a,out.fileno())!=0:raise Exception(fun('error_string',s,p)(a))
