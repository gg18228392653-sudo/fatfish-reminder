from pathlib import Path
import json
import os


TASK_ROOT = Path(__file__).resolve().parents[1]
WORK_ROOT = TASK_ROOT.parent
WORKSPACE = WORK_ROOT.parent.parent
BUILD_ROOT = Path(os.environ.get('FATFISH_BUILD_DIR', TASK_ROOT / 'build')).expanduser().resolve()


def source_apk(configured: str | None = None) -> Path:
    configured = configured or os.environ.get('BASE_APK')
    if configured:
        source = Path(configured).expanduser().resolve()
        if not source.is_file():
            raise FileNotFoundError('BASE_APK not found: ' + str(source))
        return source
    candidates = (
        WORK_ROOT / 'baseline/base-local.apk',
        WORK_ROOT / 'baseline/base.apk',
        Path.home() / 'Documents/DSH归档/运动世界/快照/大肥鱼提醒/OTA-GitHub/baseline/base.apk',
    )
    for candidate in candidates:
        if candidate.is_file():
            return candidate
    raise FileNotFoundError('BASE_APK not found: ' + ', '.join(str(path) for path in candidates))


def release_config() -> dict:
    path = WORK_ROOT / 'release.json'
    return json.loads(path.read_text(encoding='utf-8-sig')) if path.is_file() else {}
