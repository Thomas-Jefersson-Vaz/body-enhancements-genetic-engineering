"""Runs the AE2, Pipez, Ender IO and JEI checks inside a real pack, through Prism Launcher on Windows.

    python tools/pack_test.py                          the default instance
    python tools/pack_test.py "Another instance"       any instance with AE2, Pipez, Ender IO, Powah and JEI

It builds the release jar and a small test mod, opens the game, plays the checks in a new flat world and closes the game.
Afterwards the instance is as it was before: mods, options and worlds. The game must be closed, and takes about 5 minutes.
"""
import json, os, pathlib, shutil, subprocess, sys, time

NAME = sys.argv[1] if len(sys.argv) > 1 else 'ATM11 - Project Genetics'
PRISM = pathlib.Path(os.environ['APPDATA'], 'PrismLauncher', 'instances')
EXE = pathlib.Path(os.environ['LOCALAPPDATA'], 'Programs', 'PrismLauncher', 'prismlauncher.exe')
ROOT = pathlib.Path(__file__).resolve().parent.parent
PACK = PRISM / NAME / 'minecraft'
MODS, OPTIONS, LOG = PACK / 'mods', PACK / 'options.txt', PACK / 'logs/latest.log'
BACKUP = PRISM / NAME / 'geneticengineering-packtest-backup'
WORLD = PACK / 'saves/geneticengineering_packtest'  # same names as in PackTest.java
FLAG = PACK / 'geneticengineering_packtest.run'
TIMEOUT = 15 * 60


def game():
    """Process ids of this instance: its path is in the command line."""
    out = subprocess.run(['powershell', '-NoProfile', '-Command', 'Get-CimInstance Win32_Process -Filter "Name like \'java%\'" | Select-Object ProcessId, CommandLine | ConvertTo-Json'],
                         capture_output=True, text=True, encoding='utf8', errors='replace').stdout
    found = json.loads(out or '[]')
    key = f'instances/{NAME}/'.lower()
    return [p['ProcessId'] for p in (found if isinstance(found, list) else [found]) if key in (p['CommandLine'] or '').replace('\\', '/').lower()]


def backup():
    BACKUP.mkdir()
    if OPTIONS.exists(): shutil.copy2(OPTIONS, BACKUP)
    for jar in MODS.glob('geneticengineering-*.jar'): shutil.copy2(jar, BACKUP)
    (BACKUP / 'complete').touch()


def restore():
    FLAG.unlink(missing_ok=True)
    if WORLD.exists(): shutil.rmtree(WORLD)
    if not BACKUP.exists(): return
    if (BACKUP / 'complete').exists():
        for jar in MODS.glob('geneticengineering-*.jar'): jar.unlink()
        for jar in BACKUP.glob('*.jar'): shutil.copy2(jar, MODS)
        if (BACKUP / 'options.txt').exists(): shutil.copy2(BACKUP / 'options.txt', OPTIONS)
    shutil.rmtree(BACKUP)


def options():
    """A window that keeps running while you use the computer."""
    want = {'fullscreen': 'false', 'pauseOnLostFocus': 'false', 'lang': 'en_us'}
    lines = OPTIONS.read_text('utf8').splitlines() if OPTIONS.exists() else []
    OPTIONS.write_text('\n'.join([l for l in lines if l.split(':')[0] not in want] + [f'{k}:{v}' for k, v in want.items()]) + '\n', 'utf8')


def results():
    """Our lines, and whether the game crashed: a crashed game can stay open on its error window."""
    if not LOG.exists() or LOG.stat().st_mtime < started: return [], False
    log = LOG.read_text('utf8', 'replace')
    return [l.split('PACKTEST ', 1)[1].strip() for l in log.splitlines() if 'PACKTEST ' in l], 'Preparing crash report' in log


if not MODS.is_dir(): sys.exit(f'No instance at {PACK}')
if not EXE.exists(): sys.exit(f'Prism Launcher not found at {EXE}')
if game(): sys.exit('Close the game first.')
restore()  # an earlier run may have been interrupted

subprocess.run([str(ROOT / 'gradlew.bat'), 'build', 'packtestJar', f'-PpackDir={PACK.as_posix()}', '--console=plain', '-q'], cwd=ROOT, check=True)
version = next(l.split('=')[1].strip() for l in (ROOT / 'gradle.properties').read_text('utf8').splitlines() if l.startswith('mod_version='))
release = next((ROOT / 'build/libs').glob(f'geneticengineering-neoforge-*-{version}.jar'))

lines, done, crashed = [], False, False
backup()
try:
    for jar in MODS.glob('geneticengineering-*.jar'): jar.unlink()
    shutil.copy2(release, MODS)
    shutil.copy2(ROOT / 'build/packtest/geneticengineering-packtest.jar', MODS)
    options()
    FLAG.touch()
    started = time.time()
    subprocess.Popen([str(EXE), '--launch', NAME], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    print(f'Testing {release.name} in {NAME}. The game opens and closes by itself.', flush=True)
    seen = False
    while time.time() - started < TIMEOUT and not done and not crashed:
        time.sleep(3)
        new, crashed = results()
        for line in new[len(lines):]: print(' ', line, flush=True)
        lines = new
        done = any(l.startswith('DONE') for l in lines)
        running = bool(game())
        seen |= running
        if seen and not running: break  # closed or crashed
finally:
    for _ in range(20 if done else 0):  # let it save and close
        if not game(): break
        time.sleep(3)
    for pid in game(): subprocess.run(['taskkill', '/F', '/PID', str(pid)], capture_output=True)
    time.sleep(2)
    restore()

bad = [l for l in lines if l.startswith('FAIL')]
if not any(l.startswith('DONE') for l in lines): sys.exit(f'The game {"crashed" if crashed else "closed or timed out"} before the end. See {LOG}')
if bad: sys.exit(f'{len(bad)} FAILED')
print(f'OK: {sum(l.startswith("PASS") for l in lines)} checks passed')
