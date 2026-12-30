"""Draws every texture and synthesizes every sound. Needs Pillow, numpy and ffmpeg. Run: python tools/gen_assets.py"""
import pathlib, subprocess, tempfile, wave
import numpy as np
from PIL import Image, ImageDraw
A = pathlib.Path(__file__).resolve().parent.parent / 'src/main/resources'
T = A / 'assets/geneticengineering/textures'; SND = A / 'assets/geneticengineering/sounds'
rgb = lambda h: ((h >> 16) & 255, (h >> 8) & 255, h & 255)
def mix(c, k): return tuple(max(0, min(255, int(v * k))) for v in c)
def save(img, name):
    p = T / f'{name}.png'; p.parent.mkdir(parents=True, exist_ok=True); img.save(p); return img
OUT = (22, 26, 34)
def sprite(rows, pal):
    """16 rows of 16 characters; '.' is transparent."""
    im = Image.new('RGBA', (16, 16))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r.ljust(16, '.')):
            if ch != '.': im.putpixel((x, y), tuple(pal[ch]) + ((255,) if len(pal[ch]) == 3 else ()))
    return im

AMINO = dict(structural=0x9FB2C4, conductive=0xE0563F, organic=0x7CC25B, crystalline=0x5CC8E6, volatile=0xF39A2B, ender=0x9A63D8, stellar=0xF6DE6B)
# each family has its own molecule layout: atoms (x, y, radius) and bonds between them
SHAPES = dict(
 structural=([(4, 4, 2), (11, 4, 2), (4, 11, 2), (11, 11, 2)], [(0, 1), (1, 3), (3, 2), (2, 0)]),
 conductive=([(3, 12, 2), (6, 6, 2), (10, 10, 1), (13, 3, 2)], [(0, 1), (1, 2), (2, 3)]),
 organic=([(8, 8, 3), (3, 4, 1), (13, 5, 1), (4, 13, 1), (12, 13, 1)], [(0, 1), (0, 2), (0, 3), (0, 4)]),
 crystalline=([(8, 2, 1), (13, 5, 1), (13, 11, 1), (8, 14, 1), (3, 11, 1), (3, 5, 1), (8, 8, 2)], [(0, 1), (1, 2), (2, 3), (3, 4), (4, 5), (5, 0)]),
 volatile=([(8, 11, 3), (5, 5, 1), (9, 3, 2), (13, 6, 1)], [(0, 1), (0, 2), (0, 3)]),
 ender=([(8, 8, 2), (8, 2, 1), (13, 9, 1), (7, 14, 1), (2, 7, 1)], [(1, 2), (2, 3), (3, 4), (4, 1)]),
 stellar=([(8, 8, 3), (8, 1, 0), (15, 8, 0), (8, 15, 0), (1, 8, 0), (4, 4, 0), (12, 4, 0), (4, 12, 0), (12, 12, 0)], [(0, i) for i in range(1, 9)]))
for name, h in AMINO.items():
    c = rgb(h); im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im); atoms, bonds = SHAPES[name]
    for a, b in bonds: d.line([atoms[a][:2], atoms[b][:2]], fill=mix(c, .55), width=1)
    for x, y, r in atoms:
        if r >= 2: d.ellipse([x - r, y - r, x + r, y + r], fill=c, outline=mix(c, .42)); d.point((x - 1, y - 1), fill=mix(c, 1.45))
        elif r == 1: d.rectangle([x - 1, y - 1, x + 1, y + 1], fill=mix(c, .75)); d.point([(x, y), (x - 1, y - 1)], fill=mix(c, 1.3))
        else: d.point((x, y), fill=mix(c, 1.2))
    save(im, f'item/{name}_amino')
for level in (2, 3):  # one pip per level, top left: the game writes the stack count at the bottom right
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 3 * level, 3], fill=OUT)
    for i in range(level): d.rectangle([1 + 3 * i, 1, 2 + 3 * i, 2], fill=(255, 214, 92) if level == 3 else (222, 230, 238))
    save(im, f'item/level_{level}')

G, L, W = (196, 222, 226), (236, 248, 250), (140, 168, 178)
ampoule = ['.............oo.', '............osso', '...........ossso', '..........ooso..', '.........ogoo...', '........oghgo...', '.......oghggo...', '......ogh.go....',
           '.....ogh.go.....', '....ogh.go......', '...ogh.go.......', '...og.go........', '...oggo.........', '..oooo..........', '.oo.............', 'o...............']
save(sprite(ampoule, dict(o=OUT, s=(214, 220, 228), g=W, h=L)), 'item/ampoule')
liquid = Image.new('RGBA', (16, 16))
for x, y, k in [(9, 7, 255), (8, 8, 230), (7, 9, 255), (6, 10, 230), (5, 11, 255), (8, 7, 205), (7, 8, 205), (6, 9, 205), (5, 10, 205), (9, 6, 240), (10, 6, 220), (4, 12, 220)]:
    liquid.putpixel((x, y), (k, k, k, 255))
save(liquid, 'item/ampoule_liquid')

def card(accent, glyph=None):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.rectangle([2, 1, 13, 14], fill=(38, 50, 62), outline=OUT); d.rectangle([3, 2, 12, 3], fill=(58, 76, 92)); d.rectangle([5, 14, 10, 14], fill=(212, 176, 84))
    if accent:
        for y in range(5, 13):  # double helix
            x = 7.5 + 3 * np.sin((y - 5) * .9)
            a, b = round(x), round(15 - x)
            if (y - 5) % 2 == 0: d.line([min(a, b), y, max(a, b), y], fill=mix(accent, .5))
            d.point((a, y), fill=accent); d.point((b, y), fill=mix(accent, 1.35))
    else: d.rectangle([5, 6, 10, 11], outline=(74, 94, 112))
    return im
book = card((84, 214, 168)); d = ImageDraw.Draw(book)  # guide: the helix on a purple cover, with pages on the right
for y in range(16):
    for x in range(16):
        if book.getpixel((x, y))[:3] == (38, 50, 62): book.putpixel((x, y), (74, 48, 112, 255))
d.rectangle([3, 2, 12, 3], fill=(98, 66, 146)); d.rectangle([3, 13, 11, 13], fill=(226, 222, 204)); d.rectangle([12, 4, 12, 13], fill=(226, 222, 204)); d.line([3, 2, 3, 13], fill=(52, 32, 82)); d.rectangle([5, 14, 10, 14], fill=OUT)
save(book, 'item/guide')
save(card(None), 'item/blank_template'); save(card((84, 214, 168)), 'item/sequence')

TIER = [0xA9B4BE, 0xF0913A, 0xA06BE0, 0xF2C230, 0x36C7B0, 0xB455E8]
for t, h in enumerate(TIER, 1):
    c = rgb(h); im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    for i in range(3, 13, 3): d.line([i, 0, i, 15], fill=(196, 164, 84)); d.line([0, i, 15, i], fill=(196, 164, 84))
    d.rectangle([2, 2, 13, 13], fill=(34, 42, 54), outline=OUT); d.rectangle([4, 4, 11, 11], fill=mix(c, .45), outline=mix(c, .8))
    for i in range(t): d.rectangle([5 + (i % 3) * 2, 6 + (i // 3) * 3, 5 + (i % 3) * 2, 7 + (i // 3) * 3], fill=mix(c, 1.3))
    save(im, f'item/matrix_{t}')
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)  # chaperone: a barrel that cradles a protein
    d.ellipse([2, 1, 13, 5], fill=mix(c, .9), outline=OUT); d.ellipse([2, 10, 13, 14], fill=mix(c, .6), outline=OUT); d.rectangle([2, 3, 13, 12], fill=mix(c, .7))
    d.line([2, 3, 2, 12], fill=OUT); d.line([13, 3, 13, 12], fill=OUT); d.line([4, 5, 4, 12], fill=mix(c, 1.2))
    d.ellipse([5, 5, 10, 10], fill=(28, 36, 46)); d.ellipse([6, 6, 9, 9], fill=(120, 240, 200)); d.point((7, 7), fill=(230, 255, 245)); d.line([4, 2, 10, 2], fill=mix(c, 1.35))
    save(im, f'item/chaperone_{t}')

ICON = dict(low_health=((226, 60, 70), ['.#.#.', '#####', '#####', '.###.', '..#..']), falling=((170, 210, 240), ['..#..', '..#..', '#####', '.###.', '..#..']),
 burning=((246, 140, 40), ['..#..', '.##..', '.###.', '#####', '.###.']), combat=((210, 216, 226), ['....#', '...#.', '#.#..', '.#...', '#.#..']),
 sneaking=((130, 200, 110), ['.....', '.###.', '#.#.#', '.###.', '.....']), night=((190, 170, 250), ['.##..', '##...', '##...', '##..#', '.###.']), underwater=((80, 150, 240), ['..#..', '.###.', '#####', '#####', '.###.']))
for n, (c, g) in ICON.items():
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.rounded_rectangle([1, 2, 14, 13], 3, fill=(46, 58, 72), outline=OUT); d.line([3, 3, 12, 3], fill=(78, 98, 118))
    for x in (3, 6, 9, 12): d.line([x, 14, x, 15], fill=(196, 164, 84))
    for y, r in enumerate(g):
        for x, ch in enumerate(r):
            if ch == '#': d.point((5 + x, 6 + y), fill=mix(c, 1.15 if y < 2 else .95)); 
    save(im, f'item/promoter_{n}')

vec = ['.......oo.......', '......ovvo......', '.....ovwvvo.....', '....ovwvvvvo....', '....ovvvvvdo....', '....ovvvvddo....', '.....ovvddo.....', '......oddo......', '.......ss.......', '.......ss.......',
       '....l..ss..l....', '...l.lssssl.l...', '..l...lssl...l..', '..l..l....l..l..', '.l..l......l..l.', '....l......l....']
save(sprite(vec, dict(o=OUT, v=(240, 200, 80), w=(255, 244, 190), d=(180, 130, 40), s=(150, 170, 184), l=(110, 130, 146))), 'item/graft_vector')
def bottle(c, mark):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.rectangle([6, 1, 9, 3], fill=(150, 110, 70), outline=OUT); d.rounded_rectangle([3, 4, 12, 14], 2, fill=(196, 222, 226), outline=OUT); d.rounded_rectangle([4, 7, 11, 13], 1, fill=c)
    d.line([5, 5, 5, 12], fill=(240, 250, 252)); d.line([4, 7, 11, 7], fill=mix(c, 1.3))
    for x, y in mark: d.point((x, y), fill=(255, 255, 255))
    return im
save(bottle((92, 190, 150), [(8, 9), (8, 10), (8, 11), (7, 10), (9, 10)]), 'item/stabilizer'); save(bottle((170, 60, 90), [(7, 9), (9, 9), (8, 10), (7, 11), (9, 11)]), 'item/genome_purge')

# ---- blocks
rng = np.random.default_rng(7)
def panel(base=(74, 86, 98)):
    im = Image.new('RGBA', (16, 16)); 
    for y in range(16):
        for x in range(16): im.putpixel((x, y), mix(base, 1 + rng.uniform(-.045, .045)) + (255,))
    d = ImageDraw.Draw(im); d.rectangle([0, 0, 15, 15], outline=mix(base, .55)); d.line([1, 1, 14, 1], fill=mix(base, 1.3)); d.line([1, 1, 1, 14], fill=mix(base, 1.18)); d.line([1, 14, 14, 14], fill=mix(base, .75))
    for p in ((2, 2), (13, 2), (2, 13), (13, 13)): d.point(p, fill=mix(base, 1.6))
    return im, d
im, d = panel(); 
for y in (5, 7, 9, 11): d.line([4, y, 11, y], fill=(38, 46, 56)); d.line([4, y + 1, 11, y + 1], fill=(96, 110, 124))
save(im, 'block/machine_side')
ACC = dict(extractor=(124, 194, 91), sequencer=(92, 200, 230), synthesizer=(180, 110, 235))
for m, c in ACC.items():
    im, d = panel((84, 97, 110)); d.ellipse([3, 3, 12, 12], fill=(40, 48, 58), outline=mix(c, .7)); d.ellipse([6, 6, 9, 9], fill=mix(c, .8)); save(im, f'block/{m}_top')
    for on in (False, True):
        k = 1.25 if on else .55; im, d = panel(); d.rectangle([3, 3, 12, 11], fill=(20, 26, 34), outline=(44, 54, 66))
        if m == 'extractor':  # centrifuge with tubes
            for i, x in enumerate((5, 7, 9)): d.line([x, 5, x, 9], fill=mix(c, k * (1, .8, .9)[i])); d.point((x, 4), fill=(200, 214, 222))
            d.line([4, 10, 11, 10], fill=(110, 124, 138))
        elif m == 'sequencer':  # gel electrophoresis bands
            for x, ys in ((4, (4, 7, 9)), (6, (5, 8)), (8, (4, 6, 10)), (10, (5, 9))):
                for y in ys: d.line([x, y, x + 1, y], fill=mix(c, k))
        else:  # helix chamber
            for y in range(4, 11):
                x = 7.5 + 2.6 * np.sin((y - 4) * .95); d.point((round(x), y), fill=mix(c, k)); d.point((round(15 - x), y), fill=mix(c, k * .75))
        d.point((12, 13), fill=(90, 240, 140) if on else (120, 50, 50)); d.line([4, 13, 8, 13], fill=mix(c, .8)); save(im, f'block/{m}_front' + ('_on' if on else ''))

# ---- screens: a dark lab instrument; the chamber in the middle is the progress bar and shows what each machine does
POS = [(17, 17), (35, 17), (53, 17), (17, 35), (35, 35), (53, 35), (17, 55), (53, 55), (116, 17), (116, 35), (116, 53)]
BODY, INK, EDGE = (38, 48, 58), (14, 19, 25), (82, 100, 114)
def slot(d, x, y, tint=(23, 30, 38), edge=EDGE):
    d.rectangle([x - 1, y - 1, x + 16, y + 16], fill=tint); d.line([x - 1, y - 1, x + 16, y - 1], fill=INK); d.line([x - 1, y - 1, x - 1, y + 16], fill=INK)
    d.line([x, y + 16, x + 16, y + 16], fill=edge); d.line([x + 16, y, x + 16, y + 16], fill=edge)
def well(d, x0, y0, x1, y1, fill=(29, 37, 46)):
    d.rounded_rectangle([x0, y0, x1, y1], 2, fill=fill, outline=INK); d.line([x0 + 2, y1 + 1, x1 - 2, y1 + 1], fill=(60, 74, 86))
def frame(w, h, body=BODY):
    im = Image.new('RGBA', (256, 256)); d = ImageDraw.Draw(im); d.rounded_rectangle([0, 0, w - 1, h - 1], 4, fill=body, outline=INK)
    d.rounded_rectangle([1, 1, w - 2, h - 2], 3, outline=mix(body, 1.55)); d.line([3, h - 2, w - 4, h - 2], fill=mix(body, .62)); d.line([w - 2, 3, w - 2, h - 4], fill=mix(body, .62)); return im, d
CW, CH = 36, 54  # chamber, at (75, 16) on the screen and (176, 0) lit in the sheet
def chamber(m, c, lit):
    im = Image.new('RGBA', (CW, CH)); d = ImageDraw.Draw(im); d.rectangle([0, 0, CW - 1, CH - 1], fill=(13, 19, 25), outline=INK)
    for y in range(6, CH - 2, 6): d.line([1, y, CW - 2, y], fill=(19, 27, 34))
    dim = (46, 59, 70)
    if m == 'extractor':  # three tubes that fill up
        for i, x in enumerate((5, 14, 23)):
            d.rounded_rectangle([x, 7, x + 7, 47], 3, fill=(20, 28, 36), outline=dim); d.rectangle([x - 1, 5, x + 8, 8], fill=(92, 110, 124))
            if lit:
                k = (1, .84, .68)[i]; d.rounded_rectangle([x + 1, 10, x + 6, 46], 2, fill=mix(c, k)); d.line([x + 2, 11, x + 2, 43], fill=mix(c, k * 1.4)); d.line([x + 6, 12, x + 6, 44], fill=mix(c, k * .7))
                for bx, by in ((4, 16), (5, 25), (3, 33), (5, 40)): d.point((x + bx, by + i * 2), fill=mix(c, 1.6))
            else: d.line([x + 2, 11, x + 2, 43], fill=(38, 50, 60))
    elif m == 'sequencer':  # gel lanes whose bands appear from the top
        for x, ys in ((5, (9, 17, 22, 33, 44)), (12, (7, 14, 27, 38)), (19, (11, 20, 24, 36, 47)), (26, (9, 18, 30, 42))):
            d.rectangle([x, 4, x + 4, 49], fill=(18, 26, 33))
            for j, y in enumerate(ys):
                d.rectangle([x, y, x + 4, y + 1], fill=mix(c, (1.1, .8, .95)[j % 3]) if lit else (36, 48, 58))
                if lit: d.line([x, y, x + 4, y], fill=mix(c, 1.35))
    else:  # the protein folds along a helix; rungs use the seven family colours
        fam = [rgb(v) for v in AMINO.values()]
        for y in range(3, CH - 3):
            a = 17.5 + 11 * np.sin(y * .2); b = 35 - a
            if y % 4 == 1 and abs(a - b) > 5: d.line([min(a, b) + 1, y, max(a, b) - 1, y], fill=mix(fam[y // 4 % 7], .85) if lit else (32, 42, 52))
        for y in range(3, CH - 3):
            a = 17.5 + 11 * np.sin(y * .2); b = 35 - a; front = np.cos(y * .2) > 0
            for x, f in sorted(((a, front), (b, not front)), key=lambda v: v[1]):
                k = (1.25 if f else .7) if lit else None; d.rectangle([round(x) - 1, y, round(x) + 1, y], fill=mix(c, k) if lit else (62, 77, 90) if f else (44, 56, 67))
    return im
for m, c in ACC.items():
    im, d = frame(176, 173); d.rectangle([4, 4, 5, 12], fill=c)
    well(d, 13, 13, 73, 73); well(d, 112, 13, 135, 72)
    d.line([73, 43, 75, 43], fill=c); d.line([110, 43, 112, 43], fill=c)
    for i, (x, y) in enumerate(POS):
        if i == 7 and m == 'extractor': continue
        if i == 6 and m == 'extractor': x = 35  # as in MachineMenu
        slot(d, x, y, mix(c, .2) if i >= 8 else (23, 30, 38), mix(c, .6) if i >= 8 else EDGE)
    ghost = (52, 65, 76)  # empty-slot hints: a matrix chip and a template card
    g = 18 if m == 'extractor' else 0
    d.rectangle([20 + g, 58, 29 + g, 67], outline=ghost); d.rectangle([23 + g, 61, 26 + g, 64], fill=ghost)
    for i in (22 + g, 25 + g, 28 + g): d.line([i, 56, i, 57], fill=ghost); d.line([i, 68, i, 69], fill=ghost)
    if m != 'extractor':
        d.rectangle([56, 56, 65, 69], outline=ghost); d.line([58, 58, 63, 58], fill=ghost)
        for y, a, b in ((60, 58, 63), (62, 59, 62), (64, 58, 63), (66, 59, 62)): d.line([a, y, b, y], fill=ghost)
    im.paste(chamber(m, c, False), (75, 16)); im.paste(chamber(m, c, True), (176, 0))
    d.rectangle([150, 15, 165, 70], fill=INK, outline=(60, 74, 86)); d.rectangle([152, 17, 163, 68], fill=(34, 30, 20))
    for y in range(52):  # segmented battery, in the yellow of the energy sides
        if y % 4 == 3: continue
        row = mix((244, 212, 70), .8 + .2 * (1 - y / 51)); d.line([176, 56 + y, 187, 56 + y], fill=row); d.point((177, 56 + y), fill=mix(row, 1.25)); d.line([186, 56 + y, 187, 56 + y], fill=mix(row, .75)); d.line([152, 17 + y, 163, 17 + y], fill=(50, 44, 28))
    for r in range(3):
        for q in range(9): slot(d, 8 + q * 18, 91 + r * 18)
    for q in range(9): slot(d, 8 + q * 18, 149, (28, 37, 46))
    save(im, f'gui/{m}')
BTN, WHITE = (24, 31, 39), (240, 246, 248)
def button(on, hover, c):
    im = Image.new('RGBA', (14, 14)); d = ImageDraw.Draw(im)
    d.rounded_rectangle([0, 0, 13, 13], 2, fill=c if on else BTN, outline=WHITE if hover else mix(c, 1.25) if on else (120, 140, 154)); return im, d
for on in (False, True):  # auto-eject: an arrow leaving a box; filled green when on, hollow when off
    for hover in (False, True):
        im, d = button(on, hover, (70, 190, 124)); c = INK if on else (178, 194, 204)
        d.line([6, 3, 3, 3, 3, 10, 6, 10], fill=c); d.line([5, 6, 10, 6], fill=c); d.line([5, 7, 10, 7], fill=c); d.line([8, 4, 8, 9], fill=c); d.line([9, 5, 9, 8], fill=c)
        save(im, f'gui/sprites/eject_{"on" if on else "off"}{"_hover" if hover else ""}')
for on in (False, True):  # side setup: a cube in the colours of the side modes, on a lit button while the panel is open
    for hover in (False, True):
        im, d = button(on, hover, (62, 84, 104))
        d.polygon([(7, 3), (11, 5), (7, 7), (3, 5)], fill=(244, 212, 70)); d.polygon([(3, 6), (6, 8), (6, 11), (3, 9)], fill=(74, 148, 240)); d.polygon([(11, 6), (8, 8), (8, 11), (11, 9)], fill=(242, 146, 52))
        save(im, 'gui/sprites/sides' + ('_open' if on else '') + ('_hover' if hover else ''))
im = Image.new('RGBA', (13, 12))  # warning over the chamber of a stopped machine
for y in range(12):
    h = (y + 1) // 2
    for x in range(6 - h, 7 + h): im.putpixel((x, y), INK + (255,) if x in (6 - h, 6 + h) or y in (0, 11) or x == 6 and y in (4, 5, 6, 7, 9) else (244, 197, 66, 255))
save(im, 'gui/sprites/warning')
im, d = frame(70, 80); save(im.crop((0, 0, 70, 80)), 'gui/sprites/sides_panel')
MODES = dict(all=((214, 226, 232), ['.###.', '#...#', '#...#', '#...#', '.###.']), input=((74, 148, 240), ['..#..', '..#..', '#####', '.###.', '..#..']), output=((242, 146, 52), ['..#..', '.###.', '#####', '..#..', '..#..']),
 extra=((186, 118, 240), ['..#..', '..#..', '#####', '..#..', '..#..']), energy=((244, 212, 70), ['...#.', '..#..', '.###.', '..#..', '.#...']), none=((206, 78, 78), ['#...#', '.#.#.', '..#..', '.#.#.', '#...#']))
for n, (c, glyph) in MODES.items():  # drawn over the block texture: coloured rim, plus a mark so colour is not the only cue
    im = Image.new('RGBA', (18, 18), (10, 12, 16, 190) if n == 'none' else (0, 0, 0, 0)); d = ImageDraw.Draw(im); d.rectangle([0, 0, 17, 17], outline=c)
    d.rectangle([1, 1, 16, 16], outline=mix(c, .75)); d.rectangle([9, 9, 17, 17], fill=INK, outline=c)
    for y, r in enumerate(glyph):
        for x, ch in enumerate(r):
            if ch == '#': d.point((11 + x, 11 + y), fill=mix(c, 1.2))
    save(im, f'gui/sprites/side_{n}')
im, d = frame(248, 256, (30, 40, 48)); d.rounded_rectangle([3, 3, 244, 252], 2, outline=(62, 92, 88))  # the screen cuts it to the number of slots
save(im, 'gui/genome')
logo = Image.new('RGBA', (128, 128)); d = ImageDraw.Draw(logo); d.rounded_rectangle([0, 0, 127, 127], 18, fill=(24, 32, 42))
for i in range(0, 104, 1):
    y = 12 + i; x = 64 + 30 * np.sin(i * .075); z = np.cos(i * .075)
    if i % 9 == 0:
        cs = [rgb(v) for v in AMINO.values()]; k = i // 9; d.line([x, y, 64, y], fill=cs[k % 7], width=4); d.line([64, y, 128 - x, y], fill=cs[(k + 3) % 7], width=4)
for i in range(0, 104):
    y = 12 + i; x = 64 + 30 * np.sin(i * .075); d.ellipse([x - 4, y - 4, x + 4, y + 4], fill=(84, 214, 168)); d.ellipse([128 - x - 4, y - 4, 128 - x + 4, y + 4], fill=(180, 110, 235))
logo.save(A / 'geneticengineering_logo.png')

# ---- sounds (mono, 44.1 kHz)
SR = 44100; SND.mkdir(parents=True, exist_ok=True); tt = lambda s: np.arange(int(SR * s)) / SR
def env(t, a, r): return np.clip(t / a, 0, 1) * np.exp(-np.maximum(0, t - a) / r)
def low(x, k): 
    y = np.zeros_like(x); s = 0.0
    for i, v in enumerate(x): s += k * (v - s); y[i] = s
    return y
def write(name, x):
    x = x / (np.abs(x).max() + 1e-9) * .8; f = min(400, len(x) // 8); x[-f:] *= np.linspace(1, 0, f); x[:60] *= np.linspace(0, 1, 60)
    with tempfile.TemporaryDirectory() as td:
        w = f'{td}/a.wav'
        with wave.open(w, 'wb') as h: h.setnchannels(1); h.setsampwidth(2); h.setframerate(SR); h.writeframes((x * 32767).astype('<i2').tobytes())
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', w, '-c:a', 'libvorbis', '-q:a', '4', str(SND / f'{name}.ogg')], check=True)
n = lambda t: rng.normal(size=len(t))
t = tt(.55); write('inject', low(n(t), .35) * env(t, .02, .09) + .5 * np.sin(2 * np.pi * (900 - 700 * t) * t) * env(np.maximum(0, t - .12), .01, .05) + .6 * low(n(t), .08) * env(np.maximum(0, t - .16), .05, .14))
t = tt(3.0); write('machine_hum', (np.sin(2 * np.pi * 60 * t) + .5 * np.sin(2 * np.pi * 120 * t + .4) + .2 * np.sin(2 * np.pi * 240 * t) * (1 + .5 * np.sin(2 * np.pi * 4 * t)) + 1.2 * low(n(t), .03)) * np.sin(np.pi * t / 3.0) ** .5)
t = tt(.9); write('synthesis_complete', sum(np.sin(2 * np.pi * f * t) * env(np.maximum(0, t - i * .11), .006, .22) * (t >= i * .11) for i, f in enumerate((659.3, 880, 1318.5))))
t = tt(.5); ph = 2 * np.pi * np.cumsum(300 + 1500 * (t / .5) ** 2) / SR; write('blink', (np.sin(ph) + .4 * np.sin(1.5 * ph)) * env(t, .03, .14) + .5 * low(n(t), .5) * env(t, .01, .06))
t = tt(1.0); beat = lambda s: np.sin(2 * np.pi * (70 - 22 * np.clip(t - s, 0, 1)) * (t - s)) * env(np.maximum(0, t - s), .01, .1) * (t >= s); write('rejection', beat(0) + .8 * beat(.24) + .25 * low(n(t), .04) * env(t, .1, .3))
print('assets ok')
