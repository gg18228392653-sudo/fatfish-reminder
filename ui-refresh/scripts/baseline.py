import zipfile
from build_config import BUILD_ROOT, source_apk

base = source_apk()
BUILD_ROOT.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(base) as archive:
    (BUILD_ROOT / 'classes3.dex').write_bytes(archive.read('classes3.dex'))
print('Release baseline DEX extracted from ' + str(base))
