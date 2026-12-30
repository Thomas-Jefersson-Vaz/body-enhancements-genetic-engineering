"""Static checks: references, translations and whether the whole progression can be completed. Run: python tools/validate.py"""
import json, pathlib, re, sys
ROOT = pathlib.Path(__file__).resolve().parent.parent; R = ROOT / 'src/main/resources'; A = R / 'assets/geneticengineering'; D = R / 'data/geneticengineering'
err = []
J = {p: json.loads(p.read_text(encoding='utf-8')) for p in R.rglob('*.json')}
tex = lambda i: (A / 'textures' / (i.split(':')[1] + '.png')).exists()
for p, o in J.items():
    if 'models' in p.parts:
        for t in o.get('textures', {}).values():
            if t.startswith('geneticengineering:') and not tex(t): err.append(f'missing texture {t} in {p.name}')
    for m in re.findall(r'"model": "geneticengineering:([^"]+)"', p.read_text(encoding='utf-8')):
        if not (A / f'models/{m}.json').exists(): err.append(f'missing model {m} in {p.name}')
for s in J[A / 'sounds.json']:
    if not (A / f'sounds/{s}.ogg').exists(): err.append(f'missing sound {s}')
items = {p.stem for p in (A / 'items').glob('*.json')}
pt, en = J[A / 'lang/pt_br.json'], J[A / 'lang/en_us.json']
if pt.keys() != en.keys(): err.append('languages differ')
for k in pt:
    if pt[k].count('%s') != en[k].count('%s'): err.append(f'placeholder mismatch {k}')
java = '\n'.join(p.read_text(encoding='utf-8') for p in (ROOT / 'src/main/java').rglob('*.java'))
for k in re.findall(r'translatable\(\s*"([a-zA-Z0-9_.]+)"', java):
    if k not in pt and not k.endswith(('.', '_')): err.append(f'untranslated key {k}')
for i in items:
    if f'item.geneticengineering.{i}' not in pt and f'block.geneticengineering.{i}' not in pt: err.append(f'no name for {i}')
proteins = {p.stem: J[p] for p in (D / 'geneticengineering/protein').glob('*.json')}
recipes = {p.stem: J[p] for p in (D / 'recipe').glob('*.json')}
recipes.pop('guide')  # shapeless and only with GuideME, so not part of the progression
for n, r in recipes.items():
    if r['result']['id'].split(':')[1] not in items: err.append(f'recipe {n} makes unknown item')

# guide book: both languages have the same pages, links and items, and everything they point to exists
book = A / 'guides/geneticengineering/guide'
pages = {p.name: p.read_text(encoding='utf-8') for p in book.glob('*.md')}
refs = lambda text: sorted(re.findall(r'\]\((\w+\.md)\)|<\w+ [^>]*?id="([^"]+)"', text))
documented = {i for text in pages.values() for i in re.findall(r'^  - (\w+)$', text, re.M)}
for n, text in pages.items():
    other = book / '_pt_br' / n
    if not other.exists() or refs(other.read_text(encoding='utf-8')) != refs(text): err.append(f'guide page {n} differs between languages')
    for link, i in refs(text):
        if link and link not in pages: err.append(f'guide page {n} links to missing {link}')
        if i and ':' not in i and not i.startswith('key.') and i not in documented: err.append(f'guide page {n} shows {i}, which no page documents')
if items - documented: err.append(f'not in the guide book: {sorted(items - documented)}')

# progression: simulate the game with and without the ATM11 ores
AT = dict(structural=1, conductive=1, organic=1, crystalline=1, volatile=2, ender=3, stellar=4)
def simulate(atm):
    have, matrix = set(), 0
    metals = ('allthemodium', 'vibranium', 'unobtainium')
    def ok(ing):
        if isinstance(ing, dict):  # an amino acid of some level; the lowest accepted one decides
            one = min(ing.get('children', [ing]), key=lambda c: c['components']['geneticengineering:level'])
            family = one['items'].split(':')[1]
            return family in have and one['components']['geneticengineering:level'] <= matrix + 1
        if ing.startswith('geneticengineering:'): return ing.split(':')[1] in have
        for t, m in enumerate(metals): # Vibranium and Unobtainium live in later dimensions, not behind this mod
            if ing.endswith('/' + m): return atm
        return True
    while True:
        n = len(have)
        for name, r in recipes.items():
            c = r.get('neoforge:conditions')
            if c and (c[0]['type'] == 'neoforge:not') != atm: continue
            if all(ok(i) for i in r['key'].values()): have.add(r['result']['id'].split(':')[1])
        matrix = max([t for t in range(1, 7) if f'matrix_{t}' in have] or [0])
        if 'extractor' in have: have |= {f'{a}_amino' for a, t in AT.items() if t <= matrix + 1}
        if len(have) == n: return have, matrix
for atm in (True, False):
    have, matrix = simulate(atm); missing = items - have - {'ampoule', 'sequence', 'guide'}
    if missing or matrix != 6: err.append(f'atm={atm}: unreachable {sorted(missing)}')
for n, p in proteins.items():
    for a in p['sequence']:
        if AT[a] > p['tier']: err.append(f'{n}: tier {p["tier"]} needs {a} of tier {AT[a]}')
    if p['instability'] > 100 + 50 * p['tier']: err.append(f'{n}: alone overloads the genome')
print('\n'.join(err) or f'OK: {len(J)} JSON files, {len(items)} items, {len(proteins)} proteins, {len(recipes)} recipes; progression completes with and without ATM11')
sys.exit(bool(err))
