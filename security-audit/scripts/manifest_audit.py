from pathlib import Path
import struct,zipfile,hashlib,json,sys
NO=0xffffffff

def u16(b,p):return struct.unpack_from('<H',b,p)[0]
def u32(b,p):return struct.unpack_from('<I',b,p)[0]
def len8(b,p):
    n=b[p];return (((n&127)<<8)|b[p+1],p+2) if n&128 else (n,p+1)
def len16(b,p):
    n=u16(b,p);return (((n&0x7fff)<<16)|u16(b,p+2),p+4) if n&0x8000 else (n,p+2)
def string_pool(b,o):
    hs=u16(b,o+2);n=u32(b,o+8);flags=u32(b,o+16);base=o+u32(b,o+20)
    rows=[]
    for i in range(n):
        p=base+u32(b,o+hs+i*4)
        if flags&0x100:
            _,p=len8(b,p);size,p=len8(b,p);rows.append(b[p:p+size].decode('utf-8'))
        else:
            size,p=len16(b,p);rows.append(b[p:p+size*2].decode('utf-16le'))
    return rows

def parse_manifest(data):
    pool=[];o=u16(data,2);nodes=[];stack=[]
    while o+8<=len(data):
        kind,hs,size=struct.unpack_from('<HHI',data,o)
        if size<8 or o+size>len(data):raise ValueError('Invalid binary XML chunk')
        if kind==1:pool=string_pool(data,o)
        if kind==0x102:
            name=pool[u32(data,o+20)];start=u16(data,o+24);stride=u16(data,o+26);count=u16(data,o+28);attrs={};offsets={}
            for i in range(count):
                p=o+16+start+i*stride;key=pool[u32(data,p+4)];raw=u32(data,p+8);typ=data[p+15];value=u32(data,p+16)
                if typ==0x12:actual=value!=0
                elif typ==3:actual=pool[value]
                elif typ in (0x10,0x11):actual=value
                elif raw!=NO:actual=pool[raw]
                else:actual={'type':typ,'data':value}
                attrs[key]=actual;offsets[key]={'type':typ,'value_offset':p+16,'raw_offset':p+8}
            row={'tag':name,'parent':stack[-1] if stack else None,'attrs':attrs,'attribute_offsets':offsets};nodes.append(row);stack.append(len(nodes)-1)
        elif kind==0x103:
            if stack:stack.pop()
        o+=size
    return nodes

def inspect(path):
    path=Path(path)
    with zipfile.ZipFile(path) as z:
        data=z.read('AndroidManifest.xml');nodes=parse_manifest(data);names=z.namelist()
        manifest=next(n for n in nodes if n['tag']=='manifest');app=next(n for n in nodes if n['tag']=='application')
        components=[{'kind':n['tag'],'attrs':n['attrs']} for n in nodes if n['tag'] in ('activity','activity-alias','service','receiver','provider')]
        permissions=[n['attrs']['name'] for n in nodes if n['tag'] in ('uses-permission','uses-permission-sdk-23')]
        result={'path':str(path),'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'bytes':path.stat().st_size,'package':manifest['attrs'].get('package'),'versionName':manifest['attrs'].get('versionName'),'versionCode':manifest['attrs'].get('versionCode'),'sdk':[n['attrs'] for n in nodes if n['tag']=='uses-sdk'],'application':app['attrs'],'permissions':permissions,'components':components,'native_libraries':[n for n in names if n.startswith('lib/') and n.endswith('.so')],'dex':[n for n in names if n.endswith('.dex')],'nested_executable_candidates':[n for n in names if n.lower().endswith(('.apk','.jar','.exe','.sh','.jsc'))],'entry_count':len(names),'manifest_sha256':hashlib.sha256(data).hexdigest()}
        return result

if __name__=='__main__':
    out=Path(sys.argv[1]);paths=sys.argv[2:];rows=[inspect(p) for p in paths]
    out.write_text(json.dumps(rows,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    for r in rows:
        print(json.dumps({k:r[k] for k in ('path','sha256','package','versionName','versionCode','application','permissions','native_libraries','nested_executable_candidates','entry_count')},ensure_ascii=False,indent=2))
    if len(paths)==2:
        with zipfile.ZipFile(paths[0]) as a,zipfile.ZipFile(paths[1]) as b:
            ah={n:hashlib.sha256(a.read(n)).hexdigest() for n in a.namelist()};bh={n:hashlib.sha256(b.read(n)).hexdigest() for n in b.namelist()}
            delta={'changed':[n for n in ah if n in bh and ah[n]!=bh[n]],'added':[n for n in bh if n not in ah],'removed':[n for n in ah if n not in bh]}
        out.with_name('apk-entry-diff.json').write_text(json.dumps(delta,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
        print('DIFF',json.dumps(delta,ensure_ascii=False))
