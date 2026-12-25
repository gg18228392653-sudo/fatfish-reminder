from pathlib import Path
import subprocess,sys,time,xml.etree.ElementTree as ET,json
ROOT=Path(__file__).resolve().parents[2]
ADB=Path(r'D:\运动世界\grok\android-sdk\platform-tools\adb.exe')
SERIAL='emulator-5556'
def adb(*args,check=True):
    result=subprocess.run([str(ADB),'-s',SERIAL,*args],capture_output=True)
    if check and result.returncode:raise RuntimeError(result.stderr.decode('utf-8','replace'))
    return result.stdout
def nodes():
    adb('shell','uiautomator','dump','/sdcard/course-test-ui.xml')
    raw=adb('exec-out','cat','/sdcard/course-test-ui.xml')
    (ROOT/'evidence/current-ui.xml').write_bytes(raw)
    return ET.fromstring(raw).iter('node')
def tap(text,contains=False):
    for n in nodes():
        value=n.attrib.get('text','')
        if value==text or (contains and text in value):
            import re
            x1,y1,x2,y2=map(int,re.findall(r'\d+',n.attrib['bounds']))
            adb('shell','input','tap',str((x1+x2)//2),str((y1+y2)//2));time.sleep(.35);return
    raise RuntimeError('UI text not found: '+text)
def dump():
    for n in nodes():
        if n.attrib.get('text') or n.attrib.get('content-desc'):print(n.attrib.get('text',''),n.attrib.get('content-desc',''),n.attrib.get('bounds',''))
def screenshot(name):
    path=ROOT/'evidence'/name
    path.write_bytes(adb('exec-out','screencap','-p'));print('screenshot',path.name)
def assert_text(text):
    if not any(text in n.attrib.get('text','') for n in nodes()):raise RuntimeError('Missing text: '+text)
def import_file(name):
    tap('导入课表');tap('导入课表文件');
    try:tap('Downloads')
    except RuntimeError:
        for n in nodes():
            if n.attrib.get('content-desc')=='Show roots':
                adb('shell','input','tap','70','190');break
        tap('Downloads')
    tap(name);assert_text('核对课表');tap('已核对课程、周次和上课时间');tap('确认导入');assert_text('导入完成');tap('完成')
if __name__=='__main__':
    action=sys.argv[1]
    if action=='dump':dump()
    elif action=='tap':tap(sys.argv[2],len(sys.argv)>3)
    elif action=='capture':screenshot(sys.argv[2])
    elif action=='import':import_file(sys.argv[2]);dump()
    elif action=='assert':assert_text(sys.argv[2]);print('PASS',sys.argv[2])
