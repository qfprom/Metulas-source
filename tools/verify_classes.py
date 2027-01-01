# Compare classes, methods and fields of the compiled port with the original disassembly.
import subprocess,re,glob,os,sys
W=sys.argv[2].rstrip('/')+'/'; C=sys.argv[1]  # compiled classes, folder with the original smali split per method
ren=lambda t:re.sub(r'Lo/([a-zA-Z]\w*);',lambda m:'Lo/'+('Lc_' if m[1][0].islower() else 'Uc_')+m[1]+';',t)
orig={}
if len(glob.glob(C+'/o/*.class'))<300: sys.exit('compile first: class files are missing')
for d in glob.glob(W+'o/*/')+glob.glob(W+'com/stormwiwormpi/metulas/*/'):
    t=open(d+'_class.smali',encoding='utf8').read(); c=ren(re.search(r'(?m)^\.class.* (L\S+;)',t)[1]); s=ren(re.search(r'(?m)^\.super (\S+)',t)[1]); i=sorted(ren(x) for x in re.findall(r'(?m)^\.implements (\S+)',t))
    f={(m[1],ren(m[2])) for m in re.finditer(r'(?m)^\.field .*?(\S+?):(\S+)',t)}; ms={}
    for p in glob.glob(d+'[0-9]*.smali'):
        h=open(p,encoding='utf8').readline().split(); m=re.match(r'(.*?)(\(.*)$',h[-1]); ms[(m[1],ren(m[2]))]='static' in h
    orig[c[1:-1]]=(s,i,f,ms)
files=[p for p in glob.glob(C+'/**/*.class',recursive=True)]; new={}
for k in range(0,len(files),150):
    o=subprocess.run(['javap','-p','-s',*files[k:k+150]],capture_output=True,text=True,encoding='utf8').stdout
    for b in re.split(r'(?m)^(?=Compiled from)',o):
        m=re.search(r'(?m)^(?:public |final |abstract |private |static )*(?:class|interface|enum) (\S+)(?: extends ([\w.$<>, ]+?))?(?: implements ([^{]+?))? \{',b)
        if not m: continue
        c=m[1].replace('.','/'); f=set(); ms={}
        for l,ds in re.findall(r'(?m)^  (.*);\n    descriptor: (\S+)',b):
            l2=re.sub(r' throws .*','',l)
            if '(' in l2: n=l2.split('(')[0].split()[-1]; n='<init>' if n.replace('.','/')==c else n; ms[(n,ds)]=' static ' in ' '+l
            elif l2=='static {}': ms[('<clinit>',ds)]=True
            else: f.add((l2.split()[-1],ds))
        new[c]=(m[2],m[3],f,ms)
bad=0
for c,(s,i,f,ms) in sorted(orig.items()):
    if c not in new: print('MISSING CLASS',c); bad+=1; continue
    ns,ni,nf,nm=new[c]
    a=[x for x in ms if x not in nm and x[0]!='<clinit>']; b=[x for x in f if x not in nf]; st=[x for x in ms if x in nm and ms[x]!=nm[x]]
    if (ns or 'java.lang.Object').split('<')[0].replace('.','/')!=s[1:-1] and not(ns is None and s=='Ljava/lang/Object;'): print(c,'SUPER',ns,s)
    if a or b or st: bad+=1; print(c,'methods missing',a,'fields missing',b[:6],'static differs',st[:4],'| extra',[x for x in nm if x not in ms and x[0][:6]!='lambda'][:6] if a else '')
print('checked',len(orig),'classes, with differences',bad)
