"""Generates every JSON resource of the mod. Edit the tables below and run: python tools/gen_data.py"""
import json, pathlib, shutil
ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src/main/resources'
D, A = ROOT / 'data', ROOT / 'assets/geneticengineering'
P = 'geneticengineering:'
for d in (D, A / 'items', A / 'models', A / 'blockstates', A / 'lang'): shutil.rmtree(d, ignore_errors=True)

def put(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False) + '\n', encoding='utf-8', newline='\n')

def opt(i):  # anything outside vanilla is optional, so the mod also loads without ATM11
    vanilla = i.startswith(('minecraft:', P)) or i in SAFE_TAGS
    return i if vanilla else {'id': i, 'required': False}
SAFE_TAGS = {'#c:ingots/iron', '#c:ingots/copper', '#c:ingots/gold', '#c:ingots/netherite', '#c:gems/diamond', '#c:gems/emerald',
             '#c:gems/lapis', '#c:gems/quartz', '#c:gems/amethyst', '#c:dusts/redstone', '#c:dusts/glowstone', '#c:foods', '#c:crops', '#c:leathers'}

# ---------------------------------------------------------------- extraction: family -> yield -> items or tags
EXTRACT = {
 'structural': {
  1: ['#c:ingots/iron', '#c:ingots/tin', '#c:ingots/zinc', '#c:ingots/lead', '#c:ingots/aluminum', '#c:ingots/nickel', 'minecraft:bone', 'minecraft:flint'],
  2: ['#c:ingots/steel', '#c:ingots/bronze', '#c:ingots/brass', '#c:ingots/invar', '#c:ingots/constantan', '#c:ingots/osmium', '#c:ingots/uranium',
      'twilightforest:ironwood_ingot', 'undergarden:cloggrum_ingot', 'undergarden:froststeel_ingot', 'enderio:dark_steel_ingot', 'thaumaturge:ingot_thaumium'],
  4: ['#c:ingots/titanium', '#c:ingots/tungsten', '#c:ingots/platinum', '#c:ingots/iridium', '#c:ingots/iesnium', 'twilightforest:knightmetal_ingot',
      'aether_ii:gravitite_plate', 'oritech:adamant_ingot', 'oritech:biosteel_ingot', 'iceandfire:dragonbone', 'silentgear:crimson_iron_ingot'],
  8: ['#c:ingots/netherite', 'oritech:duratium_ingot', 'forbidden_arcanus:stygian_steel_ingot', 'justdirethings:eclipsealloy_ingot']},
 'conductive': {
  1: ['#c:ingots/copper', '#c:dusts/redstone', '#c:ingots/silver', 'evilcraft:dark_gem'],
  2: ['#c:ingots/gold', '#c:ingots/electrum', '#c:ingots/signalum', 'ae2:silicon', '#c:silicon', 'enderio:redstone_alloy_ingot', 'powah:steel_energized', 'enderio:conductive_alloy_ingot',
      'enderio:energetic_alloy_ingot', 'forbidden_arcanus:deorum_ingot'],
  4: ['ae2:fluix_crystal', 'ae2:fluix_dust', 'enderio:vibrant_crystal', 'enderio_endergy:vivid_alloy_ingot', 'oritech:fluxite', 'oritech:energite_ingot', 'powah:crystal_niotic', 'enderio:vibrant_alloy_ingot', 'powah:uraninite'],
  8: ['powah:crystal_spirited', 'oritech:prometheum_ingot'],
  16: ['powah:crystal_nitro']},
 'organic': {
  1: ['#c:foods', '#c:crops', '#c:leathers', 'minecraft:rotten_flesh', 'minecraft:kelp', 'minecraft:bone_meal', 'minecraft:slime_ball', 'mysticalagriculture:inferium_essence'],
  2: ['minecraft:honeycomb', 'minecraft:nautilus_shell', 'mysticalagriculture:prudentium_essence', 'occultism:datura', 'twilightforest:steeleaf_ingot'],
  4: ['mysticalagriculture:tertium_essence', 'mysticalagriculture:nature_essence', 'the_bumblezone:royal_jelly_bottle', 'oritech:raw_biopolymer'],
  8: ['mysticalagriculture:imperium_essence', 'twilightforest:naga_scale'],
  16: ['mysticalagriculture:supremium_essence'],
  32: ['mysticalagradditions:insanium_essence']},
 'crystalline': {
  1: ['#c:gems/lapis', '#c:gems/quartz', '#c:gems/amethyst', 'minecraft:prismarine_crystals', 'mysticalagriculture:prosperity_shard', '#c:gems/salt'],
  2: ['ae2:certus_quartz_crystal', 'ae2:charged_certus_quartz_crystal', 'ae2:certus_quartz_dust', 'enderio_endergy:crystalline_alloy_ingot', '#c:gems/ruby', '#c:gems/sapphire', '#c:gems/peridot', '#c:gems/fluorite', '#c:gems/cinnabar', 'aether_ii:zanite_gemstone',
      'apotheosis:gem_dust', 'theurgy:mercury_crystal'],
  4: ['#c:gems/diamond', '#c:gems/emerald', 'forbidden_arcanus:arcane_crystal', 'undergarden:utherium_crystal', 'occultism:spirit_attuned_gem'],
  8: ['undergarden:regalium_crystal', 'justdirethings:celestigem']},
 'volatile': {
  1: ['#c:dusts/glowstone', 'minecraft:blaze_powder', 'minecraft:nether_wart', 'minecraft:magma_cream', 'minecraft:fire_charge', '#c:dusts/sulfur', 'aether_ii:ambrosium_shard'],
  2: ['minecraft:blaze_rod', 'enderio:soularium_ingot', 'mysticalagriculture:nether_essence', 'mysticalagriculture:fire_essence', 'justdirethings:blazegold_ingot'],
  4: ['minecraft:ghast_tear', 'minecraft:breeze_rod', 'powah:crystal_blazing', 'twilightforest:fiery_ingot', 'minecraft:wither_rose'],
  16: ['iceandfire:fire_dragon_blood', 'iceandfire:ice_dragon_blood', 'iceandfire:lightning_dragon_blood', 'minecraft:wither_skeleton_skull']},
 'ender': {
  1: ['minecraft:chorus_fruit', 'minecraft:popped_chorus_fruit', '#c:dusts/ender_pearl'],
  2: ['minecraft:ender_pearl', 'enderio:pulsating_alloy_ingot', 'enderio:end_steel_ingot', 'theurgy:mercury_shard'],
  4: ['minecraft:shulker_shell', 'minecraft:dragon_breath', 'minecraft:echo_shard', '#c:ingots/enderium', 'enderio:ender_crystal', 'enderio_endergy:melodic_alloy_ingot', 'thaumaturge:ingot_void'],
  16: ['allthetweaks:dragon_soul', 'minecraft:dragon_head']},
 'stellar': {
  1: ['#c:nuggets/allthemodium'],
  2: ['#c:nuggets/vibranium'],
  4: ['#c:nuggets/unobtainium', 'enderio_endergy:stellar_alloy_ingot'],
  8: ['minecraft:nether_star'],
  12: ['#c:ingots/allthemodium'],
  24: ['#c:ingots/vibranium'],
  48: ['#c:ingots/unobtainium'],
  64: ['allthetweaks:atm_star_shard', 'allthemodium:piglich_heart']}}
# foods that already belong to another family
seen, values = {}, {}
for amino, ys in EXTRACT.items():
    for n, items in ys.items():
        for i in items:
            assert i not in seen, f'{i} listed twice: {seen[i]} and {amino}'
            seen[i] = amino
        put(D / f'geneticengineering/tags/item/extract/{amino}_{n}.json', {'values': [opt(i) for i in items]})
        values[f'#{P}extract/{amino}_{n}'] = {'amino': amino, 'amount': n}
# also members of #c:foods or #c:crops, so the item entry must win
for item, amino in (('minecraft:chorus_fruit', 'ender'), ('minecraft:nether_wart', 'volatile')):
    values[item] = {'replace': True, 'value': {'amino': amino, 'amount': 1}}
put(D / 'geneticengineering/data_maps/item/extraction.json', {'values': values})

# ---------------------------------------------------------------- proteins
S, C, O, K, V, E, X = 'structural', 'conductive', 'organic', 'crystalline', 'volatile', 'ender', 'stellar'
def attr(a, n, mul=False, scales=True):
    r = {'attribute': a if ':' in a else 'minecraft:' + a, 'amount': n}
    if mul: r['multiply'] = True
    if not scales: r['scales'] = False
    return r
def eff(e, a=0): return {'effect': 'minecraft:' + e, 'amplifier': a} if a else {'effect': 'minecraft:' + e}
# name: tier, color, sources, sequence, instability, seconds, effects, attributes, abilities, (pt, en, desc pt, desc en)
PROTEINS = {
 'ferritin': (1, 0x9AAAB8, ['minecraft:iron_block'], {S: 16, O: 4}, 20, 1200, [], [attr('armor', 4)], [],
    ('Ferritina', 'Ferritin', 'Endurece a pele: +4 de armadura.', 'Hardens the skin: +4 armor.')),
 'sucrase': (1, 0xFFB3C1, ['minecraft:sugar'], {O: 12, C: 6}, 15, 1200, [], [attr('movement_speed', .15, True)], [],
    ('Sucrase', 'Sucrase', 'Metabolismo rápido: +15% de velocidade.', 'Fast metabolism: +15% speed.')),
 'keratin': (1, 0x9C6BD6, ['minecraft:amethyst_shard'], {K: 8, S: 8}, 20, 1200, [], [attr('block_break_speed', .25, True)], [],
    ('Queratina', 'Keratin', 'Unhas de cristal: mineração 25% mais rápida.', 'Crystal claws: 25% faster mining.')),
 'opsin': (1, 0x5CF0D0, ['minecraft:glow_ink_sac'], {K: 8, C: 8}, 10, 1800, [eff('night_vision')], [], [],
    ('Opsina', 'Opsin', 'Retina reforçada: visão noturna.', 'Enhanced retina: night vision.')),
 'myoglobin': (1, 0x3F7FD0, ['minecraft:pufferfish', 'minecraft:turtle_scute'], {O: 16, C: 4}, 15, 1200, [eff('water_breathing')], [attr('neoforge:swim_speed', .5, True)], [],
    ('Mioglobina', 'Myoglobin', 'Guarda oxigênio: respira embaixo da água e nada mais rápido.', 'Stores oxygen: water breathing and faster swimming.')),
 'enderin': (2, 0x2E9E83, ['minecraft:ender_pearl'], {C: 12, K: 8, V: 4}, 30, 900, [], [], ['teleport'],
    ('Enderina', 'Enderin', 'Pressione a tecla de expressão (V) para teleportar até a mira.', 'Press the express key (V) to blink to your crosshair.')),
 'ignase': (2, 0xF7A32B, ['minecraft:blaze_rod'], {V: 12, S: 8}, 25, 900, [eff('fire_resistance')], [], ['hydrophobic'],
    ('Ignase', 'Ignase', 'Imune a fogo e lava, mas a água machuca.', 'Immune to fire and lava, but water hurts.')),
 'lacrimin': (2, 0xA9D8F5, ['minecraft:ghast_tear'], {O: 24, V: 8}, 30, 900, [], [], ['regeneration'],
    ('Lacrimina', 'Lacrimin', 'Regenera vida o tempo todo.', 'Constantly regenerates health.')),
 'ferromagnetin': (2, 0xD04848, ['minecraft:compass'], {S: 16, C: 16}, 15, 1800, [], [], ['magnet'],
    ('Ferromagnetina', 'Ferromagnetin', 'Atrai itens próximos. Agache para pausar.', 'Pulls nearby items. Sneak to pause.')),
 'photosynthase': (2, 0x6FCF4A, ['minecraft:glow_berries', 'mysticalagriculture:nature_essence'], {O: 32, K: 8}, 20, 1800, [], [], ['photosynthesis'],
    ('Fotossintase', 'Photosynthase', 'A luz do sol alimenta você.', 'Sunlight feeds you.')),
 'necrosin': (3, 0x6E6A86, ['minecraft:wither_skeleton_skull'], {V: 24, S: 24}, 35, 900, [], [attr('attack_damage', 4)], ['cleansing'],
    ('Necrosina', 'Necrosin', '+4 de dano; limpa Decomposição, Veneno e Escuridão.', '+4 damage; clears Wither, Poison and Darkness.')),
 'levitin': (3, 0xC59BD6, ['minecraft:shulker_shell'], {E: 16, O: 16}, 30, 900, [], [attr('safe_fall_distance', 8), attr('jump_strength', .3, True), attr('step_height', .5, False, False)], ['no_fall'],
    ('Levitina', 'Levitin', 'Sem dano de queda, pulo alto e passos de um bloco.', 'No fall damage, higher jumps and full-block steps.')),
 'draconin': (3, 0xD63FA8, ['minecraft:dragon_breath'], {E: 24, V: 24}, 40, 900, [], [attr('attack_damage', 6), attr('attack_speed', .2, True)], [],
    ('Draconina', 'Draconin', '+6 de dano e golpes 20% mais rápidos.', '+6 damage and 20% faster attacks.')),
 'fluixin': (3, 0x7A5AD0, ['ae2:fluix_crystal', 'minecraft:end_rod'], {E: 16, C: 32}, 30, 1200, [], [attr('block_interaction_range', 3), attr('entity_interaction_range', 1)], [],
    ('Fluixina', 'Fluixin', 'Alcance maior: +3 para blocos, +1 para criaturas.', 'Longer reach: +3 for blocks, +1 for creatures.')),
 'sonarin': (3, 0x1D6C78, ['minecraft:echo_shard'], {E: 16, K: 24}, 25, 1200, [], [], ['sonar', 'cleansing'],
    ('Sonarina', 'Sonarin', 'Revela monstros através das paredes e limpa Escuridão.', 'Reveals monsters through walls and clears Darkness.')),
 'modin': (4, 0xF2C230, ['#c:ingots/allthemodium'], {X: 24, S: 48, V: 32}, 60, 1200, [eff('fire_resistance')], [attr('max_health', 20), attr('armor', 6)], [],
    ('Modina', 'Modin', '+10 corações, +6 de armadura e imunidade a fogo.', '+10 hearts, +6 armor and fire immunity.')),
 'netherin': (4, 0x9A6B58, ['minecraft:netherite_block'], {X: 16, S: 64}, 50, 1200, [], [attr('armor_toughness', 8), attr('knockback_resistance', .5, False, False)], [],
    ('Netherina', 'Netherin', '+8 de resistência e 50% menos repulsão.', '+8 toughness and 50% knockback resistance.')),
 'vibranin': (5, 0x36C7B0, ['#c:ingots/vibranium'], {X: 64, C: 64, E: 48}, 75, 1200, [], [attr('movement_speed', .4, True), attr('attack_damage', 14), attr('attack_speed', .4, True), attr('block_break_speed', 1.0, True)], ['no_fall'],
    ('Vibranina', 'Vibranin', 'Corpo cinético: velocidade, dano e mineração muito maiores, sem dano de queda.', 'Kinetic body: far higher speed, damage and mining, no fall damage.')),
 'unobtin': (6, 0xB455E8, ['#c:ingots/unobtainium'], {X: 64, E: 64, K: 64, O: 64}, 110, 1800, [], [attr('neoforge:creative_flight', 1, False, False), attr('max_health', 40), attr('armor_toughness', 12)], ['regeneration', 'cleansing'],
    ('Unobtina', 'Unobtin', 'Voo criativo, +20 corações, +12 de resistência e regeneração.', 'Creative flight, +20 hearts, +12 toughness and regeneration.')),
}
for name, (tier, color, src, seq, inst, sec, effs, attrs, abil, _) in PROTEINS.items():
    assert max(seq.values()) <= 64 and len(seq) <= 6
    put(D / f'geneticengineering/tags/item/source/{name}.json', {'values': [opt(i) for i in src]})
    o = {'tier': tier, 'color': color, 'source': f'{P}source/{name}', 'sequence': seq, 'instability': inst, 'seconds': sec}
    if effs: o['effects'] = effs
    if attrs: o['attributes'] = attrs
    if abil: o['abilities'] = abil
    put(D / f'geneticengineering/geneticengineering/protein/{name}.json', o)

# ---------------------------------------------------------------- recipes
R = D / 'geneticengineering/recipe'
def has(tag): return {'type': 'neoforge:not', 'value': {'type': 'neoforge:tag_empty', 'tag': tag}}
def empty(tag): return {'type': 'neoforge:tag_empty', 'tag': tag}
def shaped(name, pattern, key, result, count=1, cond=None):
    o = {'neoforge:conditions': [cond]} if cond else {}
    used = set(''.join(pattern)) - {' '}
    assert used == set(key), name
    o |= {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern, 'key': key, 'result': {'id': P + result, 'count': count}}
    put(R / f'{name}.json', o)
am = lambda a: f'{P}{a}_amino'
IRON, COPPER, GOLD, RED, GLASS = '#c:ingots/iron', '#c:ingots/copper', '#c:ingots/gold', '#c:dusts/redstone', '#c:glass_blocks'
shaped('extractor', ['IGI', 'CFC', 'IRI'], {'I': IRON, 'G': GLASS, 'C': COPPER, 'F': 'minecraft:furnace', 'R': RED}, 'extractor')
shaped('sequencer', ['IGI', 'AKA', 'IRI'], {'I': IRON, 'G': GLASS, 'A': '#c:gems/amethyst', 'K': am('crystalline'), 'R': RED}, 'sequencer')
shaped('synthesizer', ['IBI', 'OCS', 'IRI'], {'I': IRON, 'B': 'minecraft:glass_bottle', 'O': am('organic'), 'C': 'minecraft:cauldron', 'S': am('structural'), 'R': RED}, 'synthesizer')
shaped('blank_template', ['PPP', 'PKP', 'PPP'], {'P': 'minecraft:paper', 'K': am('crystalline')}, 'blank_template', 4)
shaped('matrix_1', ['SRS', 'CKC', 'SRS'], {'S': am('structural'), 'R': RED, 'C': am('conductive'), 'K': '#c:gems/amethyst'}, 'matrix_1')
shaped('matrix_2', ['VGV', 'QMQ', 'VGV'], {'V': am('volatile'), 'G': GOLD, 'Q': '#c:gems/quartz', 'M': P + 'matrix_1'}, 'matrix_2')
shaped('matrix_3', ['EDE', 'NMN', 'EDE'], {'E': am('ender'), 'D': '#c:gems/diamond', 'N': 'minecraft:netherite_scrap', 'M': P + 'matrix_2'}, 'matrix_3')
for t, mat, alt, a in ((4, 'allthemodium', 'minecraft:nether_star', 'stellar'), (5, 'vibranium', 'minecraft:netherite_block', 'stellar'), (6, 'unobtainium', 'minecraft:dragon_egg', 'stellar')):
    tag = f'c:ingots/{mat}'
    key = {'X': am(a), 'M': f'{P}matrix_{t-1}'}
    shaped(f'matrix_{t}', ['XIX', 'IMI', 'XIX'], key | {'I': '#' + tag}, f'matrix_{t}', cond=has(tag))
    shaped(f'matrix_{t}_without_atm', ['XXX', 'XIX', 'XMX'], key | {'I': alt}, f'matrix_{t}', cond=empty(tag))
shaped('chaperone_1', ['SCS', 'OAO', 'KCK'], {'S': am(S), 'C': am(C), 'O': am(O), 'K': am(K), 'A': 'minecraft:golden_apple'}, 'chaperone_1')
shaped('chaperone_2', ['VCV', 'OAO', 'VCV'], {'V': am(V), 'C': am(C), 'O': am(O), 'A': 'minecraft:ghast_tear'}, 'chaperone_2')
shaped('chaperone_3', ['EVE', 'OAO', 'EVE'], {'V': am(V), 'E': am(E), 'O': am(O), 'A': 'minecraft:dragon_breath'}, 'chaperone_3')
for t, mat, alt in ((4, 'allthemodium', 'minecraft:nether_star'), (5, 'vibranium', 'minecraft:netherite_block'), (6, 'unobtainium', 'minecraft:enchanted_golden_apple')):
    tag = f'c:ingots/{mat}'
    for suffix, item, cond in (('', '#' + tag, has(tag)), ('_without_atm', alt, empty(tag))):
        shaped(f'chaperone_{t}{suffix}', ['XOX', 'EAE', 'XOX'], {'X': am(X), 'O': am(O), 'E': am(E), 'A': item}, f'chaperone_{t}', cond=cond)
PROMOTERS = {'low_health': ('minecraft:golden_carrot', 'Vida baixa', 'Low health', 'a vida está abaixo de 35%', 'health is below 35%'),
 'falling': ('minecraft:feather', 'Queda', 'Falling', 'você está caindo', 'you are falling'),
 'burning': ('minecraft:magma_cream', 'Queimadura', 'Burning', 'você está pegando fogo', 'you are on fire'),
 'combat': ('minecraft:spider_eye', 'Combate', 'Combat', 'você lutou nos últimos 10 segundos', 'you fought in the last 10 seconds'),
 'sneaking': ('minecraft:rabbit_foot', 'Furtivo', 'Sneaking', 'você está agachado', 'you are sneaking'),
 'night': ('minecraft:phantom_membrane', 'Noturno', 'Nocturnal', 'está escuro lá fora', 'it is dark outside'),
 'underwater': ('minecraft:ink_sac', 'Subaquático', 'Underwater', 'você está embaixo da água', 'you are underwater')}
for n, (item, *_) in PROMOTERS.items():
    shaped(f'promoter_{n}', [' R ', 'KTK', ' I '], {'R': RED, 'K': am(K), 'T': P + 'blank_template', 'I': item}, f'promoter_{n}', 2)
shaped('graft_vector', ['XEX', 'OTO', 'XEX'], {'X': am(X), 'E': am(E), 'O': am(O), 'T': P + 'blank_template'}, 'graft_vector')
shaped('stabilizer', [' O ', 'OHO', ' O '], {'O': am(O), 'H': 'minecraft:honey_bottle'}, 'stabilizer', 2)
shaped('genome_purge', [' V ', 'VSV', ' F '], {'V': am(V), 'S': P + 'stabilizer', 'F': 'minecraft:fermented_spider_eye'}, 'genome_purge')

# ---------------------------------------------------------------- blocks
MACHINES = ('extractor', 'sequencer', 'synthesizer')
for m in MACHINES:
    put(D / f'geneticengineering/loot_table/blocks/{m}.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P + m}],
        'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    put(A / f'blockstates/{m}.json', {'variants': {f'facing={f},lit={l}': {'model': f'{P}block/{m}' + ('_on' if l == 'true' else '')} | ({'y': y} if y else {})
        for f, y in rot.items() for l in ('false', 'true')}})
    for s in ('', '_on'):
        put(A / f'models/block/{m}{s}.json', {'parent': 'minecraft:block/orientable', 'textures': {'front': f'{P}block/{m}_front{s}', 'side': f'{P}block/machine_side', 'top': f'{P}block/{m}_top'}})
    put(A / f'items/{m}.json', {'model': {'type': 'minecraft:model', 'model': f'{P}block/{m}'}})
for t in ('mineable/pickaxe', 'needs_stone_tool'):
    put(D / f'minecraft/tags/block/{t}.json', {'values': [P + m for m in MACHINES]})

# ---------------------------------------------------------------- items
AMINOS = {S: ('Aminoácido Estrutural', 'Structural Amino Acid', 'Metais e ossos.', 'Metals and bones.'),
 C: ('Aminoácido Condutivo', 'Conductive Amino Acid', 'Redstone, cobre, ouro e cristais de energia.', 'Redstone, copper, gold and energy crystals.'),
 O: ('Aminoácido Orgânico', 'Organic Amino Acid', 'Comida, plantas e essências.', 'Food, plants and essences.'),
 K: ('Aminoácido Cristalino', 'Crystalline Amino Acid', 'Quartzo, lápis-lazúli e gemas.', 'Quartz, lapis and gems.'),
 V: ('Aminoácido Volátil', 'Volatile Amino Acid', 'Materiais do Nether.', 'Nether materials.'),
 E: ('Aminoácido do End', 'Ender Amino Acid', 'Pérolas, chorus e shulkers.', 'Pearls, chorus and shulkers.'),
 X: ('Aminoácido Estelar', 'Stellar Amino Acid', 'Estrela do Nether, Allthemodium, Vibranium e Unobtainium.', 'Nether stars, Allthemodium, Vibranium and Unobtainium.')}
simple = [f'{a}_amino' for a in AMINOS] + ['blank_template', 'sequence', 'graft_vector', 'stabilizer', 'genome_purge'] \
    + [f'matrix_{t}' for t in range(1, 7)] + [f'chaperone_{t}' for t in range(1, 7)] + [f'promoter_{p}' for p in PROMOTERS]
for i in simple:
    put(A / f'models/item/{i}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{P}item/{i}'}})
    put(A / f'items/{i}.json', {'model': {'type': 'minecraft:model', 'model': f'{P}item/{i}'}})
put(A / 'models/item/ampoule.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{P}item/ampoule', 'layer1': f'{P}item/ampoule_liquid'}})
put(A / 'items/ampoule.json', {'model': {'type': 'minecraft:model', 'model': f'{P}item/ampoule', 'tints': [
    {'type': 'minecraft:constant', 'value': -1}, {'type': 'minecraft:custom_model_data', 'index': 0, 'default': -1}]}})
put(A / 'sounds.json', {s: {'subtitle': f'subtitles.geneticengineering.{s}', 'sounds': [P + s]} for s in ('inject', 'machine_hum', 'synthesis_complete', 'blink', 'rejection')})

# ---------------------------------------------------------------- advancements
ADV = [('root', None, 'extractor', ['extractor'], 'task', 'Genetic Engineering', 'Genetic Engineering', 'Construa um Extrator: a biologia começa na mineração.', 'Build an Extractor: biology starts in the mine.'),
 ('aminos', 'root', 'organic_amino', ['organic_amino', 'structural_amino', 'conductive_amino', 'crystalline_amino'], 'task', 'Blocos da vida', 'Building blocks', 'Extraia as quatro famílias básicas de aminoácidos.', 'Extract the four basic amino acid families.'),
 ('sequence', 'aminos', 'sequence', ['sequence'], 'task', 'Lendo o código', 'Reading the code', 'Sequencie um material no Sequenciador.', 'Sequence a material in the Sequencer.'),
 ('ampoule', 'sequence', 'ampoule', ['ampoule'], 'task', 'Dobradura', 'Folding', 'Sintetize sua primeira proteína.', 'Synthesize your first protein.'),
 ('nether', 'ampoule', 'volatile_amino', ['matrix_2'], 'task', 'Química volátil', 'Volatile chemistry', 'Crie a Matriz II com materiais do Nether.', 'Craft Matrix II from Nether materials.'),
 ('ender', 'nether', 'ender_amino', ['matrix_3'], 'goal', 'Além do portal', 'Beyond the portal', 'Crie a Matriz III com materiais do End.', 'Craft Matrix III from End materials.'),
 ('graft', 'ender', 'graft_vector', ['graft_vector'], 'goal', 'Parte de mim', 'Part of me', 'Crie um Vetor de Enxerto e torne uma proteína permanente.', 'Craft a Graft Vector and make a protein permanent.'),
 ('modium', 'ender', 'matrix_4', ['matrix_4'], 'goal', 'Genética estelar', 'Stellar genetics', 'Crie a Matriz IV.', 'Craft Matrix IV.'),
 ('vibranium', 'modium', 'matrix_5', ['matrix_5'], 'goal', 'Ressonância', 'Resonance', 'Crie a Matriz V.', 'Craft Matrix V.'),
 ('apex', 'vibranium', 'matrix_6', ['matrix_6'], 'challenge', 'Ápice evolutivo', 'Evolutionary apex', 'Crie a Matriz VI.', 'Craft Matrix VI.')]
for id_, parent, icon, items, frame, *_ in ADV:
    o = {'parent': f'{P}{parent}'} if parent else {}
    disp = {'icon': {'id': P + icon}, 'title': {'translate': f'advancements.geneticengineering.{id_}'}, 'description': {'translate': f'advancements.geneticengineering.{id_}.desc'}, 'frame': frame}
    if not parent: disp['background'] = 'minecraft:gui/advancements/backgrounds/adventure'
    o |= {'display': disp, 'criteria': {i: {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': P + i}]}} for i in items}}
    put(D / f'geneticengineering/advancement/{id_}.json', o)

# ---------------------------------------------------------------- languages
RN = ['', 'I', 'II', 'III', 'IV', 'V', 'VI']
T = {  # key: (pt, en)
 'itemGroup.geneticengineering': ('Genetic Engineering', 'Genetic Engineering'),
 'block.geneticengineering.extractor': ('Extrator de Aminoácidos', 'Amino Acid Extractor'),
 'block.geneticengineering.sequencer': ('Sequenciador Genético', 'Gene Sequencer'),
 'block.geneticengineering.synthesizer': ('Sintetizador de Proteínas', 'Protein Synthesizer'),
 'item.geneticengineering.blank_template': ('Molde Genético Vazio', 'Blank Genetic Template'),
 'item.geneticengineering.sequence': ('Sequência Genética', 'Genetic Sequence'), 'item.geneticengineering.sequence.of': ('Sequência: %s', 'Sequence: %s'),
 'item.geneticengineering.ampoule': ('Ampola', 'Ampoule'), 'item.geneticengineering.ampoule.of': ('Ampola de %s %s', 'Ampoule of %s %s'), 'item.geneticengineering.ampoule.short': ('%s %s', '%s %s'),
 'item.geneticengineering.graft_vector': ('Vetor de Enxerto', 'Graft Vector'), 'item.geneticengineering.graft_vector.desc': ('Torna a proteína da ampola permanente (carga +25%).', "Makes the ampoule's protein permanent (+25% load)."),
 'item.geneticengineering.stabilizer': ('Soro Estabilizador', 'Stabilizer Serum'), 'item.geneticengineering.stabilizer.desc': ('Remove as proteínas temporárias.', 'Removes temporary proteins.'),
 'item.geneticengineering.genome_purge': ('Purga Genômica', 'Genome Purge'), 'item.geneticengineering.genome_purge.desc': ('Remove tudo, inclusive enxertos. Chaperonas ficam.', 'Removes everything, grafts included. Chaperones stay.'),
 'protein.geneticengineering.de_novo': ('Proteína De Novo [%s]', 'De Novo Protein [%s]'),
 'tooltip.geneticengineering.tier': ('Tier %s', 'Tier %s'), 'tooltip.geneticengineering.reusable': ('Não é consumida pelo Sintetizador', 'Not consumed by the Synthesizer'),
 'tooltip.geneticengineering.load': ('Carga genética: %s', 'Genome load: %s'), 'tooltip.geneticengineering.when': ('Ativa quando %s', 'Active when %s'),
 'tooltip.geneticengineering.graft': ('Enxerto permanente', 'Permanent graft'), 'tooltip.geneticengineering.modifier': ('Use na mão principal com a ampola na secundária', 'Use in the main hand with the ampoule in the off hand'),
 'tooltip.geneticengineering.chaperone': ('Permanente. Genoma: %s slots, %s de capacidade', 'Permanent. Genome: %s slots, %s capacity'),
 'tooltip.geneticengineering.trait.armor': ('+%s de armadura', '+%s armor'), 'tooltip.geneticengineering.trait.speed': ('+%s de velocidade', '+%s speed'), 'tooltip.geneticengineering.trait.health': ('+%s de vida', '+%s health'),
 'tooltip.geneticengineering.trait.mining': ('+%s de mineração', '+%s mining speed'), 'tooltip.geneticengineering.trait.damage': ('+%s de dano', '+%s damage'), 'tooltip.geneticengineering.trait.reach': ('+%s de alcance', '+%s reach'),
 'tooltip.geneticengineering.trait.toughness': ('+%s de resistência', '+%s toughness'),
 'message.geneticengineering.no_slots': ('Genoma cheio: use uma Chaperona ou um Soro Estabilizador', 'Genome full: use a Chaperone or a Stabilizer Serum'),
 'message.geneticengineering.hold_ampoule': ('Segure uma ampola na mão secundária', 'Hold an ampoule in your off hand'),
 'message.geneticengineering.chaperone': ('Genoma ampliado: %s slots, %s de capacidade', 'Genome expanded: %s slots, %s capacity'),
 'message.geneticengineering.chaperone_done': ('Você já passou deste tier de Chaperona', 'You are already past this Chaperone tier'),
 'message.geneticengineering.chaperone_order': ('Use antes a Chaperona de tier %s', 'Use the tier %s Chaperone first'),
 'message.geneticengineering.rejection.1': ('Rejeição leve: seu corpo queima energia demais', 'Mild rejection: your body is burning too much energy'),
 'message.geneticengineering.rejection.2': ('Rejeição moderada: você se sente fraco', 'Moderate rejection: you feel weak'), 'message.geneticengineering.rejection.3': ('Rejeição severa: suas células estão morrendo!', 'Severe rejection: your cells are dying!'),
 'screen.geneticengineering.genome': ('Seu Genoma', 'Your Genome'), 'screen.geneticengineering.load': ('Carga %s/%s   Slots %s/%s', 'Load %s/%s   Slots %s/%s'), 'screen.geneticengineering.permanent': ('Permanente', 'Permanent'),
 'screen.geneticengineering.empty': ('Nenhuma proteína ativa', 'No active proteins'),
 'screen.geneticengineering.empty.next': ('Faça uma ampola no Sintetizador de Proteínas, pegue-a na mão e segure o botão direito.', 'Make an ampoule in the Protein Synthesizer, take it in your hand and hold right click.'),
 'screen.geneticengineering.free': ('Slot livre', 'Free slot'), 'screen.geneticengineering.weight': ('Carga %s', 'Load %s'), 'screen.geneticengineering.de_novo': ('De Novo %s', 'De Novo %s'),
 'screen.geneticengineering.level': ('Bônus no nível %s:', 'Bonuses at level %s:'),
 'screen.geneticengineering.overload': ('Carga acima da capacidade causa rejeição:', 'Load above capacity causes rejection:'), 'screen.geneticengineering.overload.1': ('Acima de 100%%: fome', 'Above 100%%: hunger'),
 'screen.geneticengineering.overload.2': ('Acima de 125%%: também fraqueza e náusea', 'Above 125%%: also weakness and nausea'), 'screen.geneticengineering.overload.3': ('Acima de 150%%: também dano', 'Above 150%%: also damage'),
 'screen.geneticengineering.overload.off': ('A rejeição está desligada neste mundo', 'Rejection is turned off in this world'), 'screen.geneticengineering.overload.more': ('Chaperonas dão mais capacidade e slots.', 'Chaperones give more capacity and slots.'),
 'screen.geneticengineering.progress': ('Trabalhando: %s%%, faltam %s s', 'Working: %s%%, %s s left'), 'screen.geneticengineering.recipes': ('Clique para ver as receitas', 'Click to see the recipes'),
 'screen.geneticengineering.cost': ('Esta operação: %s FE, %s FE/t', 'This operation: %s FE, %s FE/t'),
 'status.geneticengineering.slow': ('Sem energia: 4x mais lento', 'No power: 4x slower'), 'status.geneticengineering.empty': ('Esperando itens', 'Waiting for items'),
 'status.geneticengineering.output_full': ('Parado: as saídas estão cheias', 'Stopped: the output is full'), 'status.geneticengineering.no_power': ('Parado: energia insuficiente', 'Stopped: not enough power'),
 'status.geneticengineering.no_matrix': ('Parado: precisa de %s ou melhor', 'Stopped: needs %s or better'), 'status.geneticengineering.no_template': ('Parado: precisa de um Molde Genético Vazio', 'Stopped: needs a Blank Genetic Template'),
 'status.geneticengineering.no_sequence': ('Parado: precisa de uma Sequência ou de um molde vazio', 'Stopped: needs a Sequence or a blank template'),
 'status.geneticengineering.no_amino': ('Parado: faltam %s de %s', 'Stopped: needs %s more %s'), 'status.geneticengineering.too_few_families': ('Parado: um molde vazio precisa de duas famílias de aminoácidos', 'Stopped: a blank template needs two amino acid families'), 'screen.geneticengineering.energy': ('%s / %s FE', '%s / %s FE'),
 'screen.geneticengineering.eject': ('Ejeção automática', 'Auto-eject'), 'screen.geneticengineering.eject.on': ('Ejeção automática: ligada\nAs saídas vão para blocos vizinhos', 'Auto-eject: on\nResults go into neighbouring blocks'),
 'screen.geneticengineering.sides': ('Configurar lados: escolha o que cada face faz', 'Configure sides: choose what each face does'), 'screen.geneticengineering.sides.title': ('Lados', 'Sides'), 'screen.geneticengineering.side': ('%s: %s', '%s: %s'), 'screen.geneticengineering.side.clicks': ('Clique: %s\nBotão direito: %s', 'Click: %s\nRight click: %s'),
 'face.geneticengineering.front': ('Frente', 'Front'), 'face.geneticengineering.back': ('Trás', 'Back'), 'face.geneticengineering.left': ('Esquerda', 'Left'),
 'face.geneticengineering.right': ('Direita', 'Right'), 'face.geneticengineering.top': ('Cima', 'Top'), 'face.geneticengineering.bottom': ('Baixo', 'Bottom'),
 'side.geneticengineering.all': ('tudo liberado', 'everything'), 'side.geneticengineering.input': ('entrada de itens', 'item input'), 'side.geneticengineering.output': ('saída de itens', 'item output'),
 'side.geneticengineering.extra': ('extra (matriz e molde ou Sequência)', 'extra (matrix and template or Sequence)'), 'side.geneticengineering.energy': ('energia', 'energy'), 'side.geneticengineering.none': ('desligado', 'off'),
 'screen.geneticengineering.eject.off': ('Ejeção automática: desligada\nClique para mandar as saídas para blocos vizinhos', 'Auto-eject: off\nClick to send results into neighbouring blocks'),
 'key.geneticengineering.activate': ('Expressar proteína (teleporte)', 'Express protein (blink)'), 'key.geneticengineering.genome': ('Abrir genoma', 'Open genome'), 'key.category.geneticengineering.main': ('Genetic Engineering', 'Genetic Engineering'),
 'jei.geneticengineering.requirements': ('Tier %s, Matriz %s+, %s FE', 'Tier %s, Matrix %s+, %s FE'),
 'jei.geneticengineering.de_novo': ('Coloque um molde vazio e pelo menos duas famílias de aminoácidos no Sintetizador para inventar uma proteína. A proporção define os atributos; cada família conta até 16.', 'Put a blank template and at least two amino acid families in the Synthesizer to invent a protein. The ratio defines its traits; each family counts up to 16.'),
 'jei.geneticengineering.modifier': ('Segure a ampola na mão secundária e use este item com a principal.', 'Hold the ampoule in your off hand and use this item with the main hand.'),
 'subtitles.geneticengineering.inject': ('Injeção', 'Injection'), 'subtitles.geneticengineering.machine_hum': ('Máquina zumbe', 'Machine hums'), 'subtitles.geneticengineering.synthesis_complete': ('Operação concluída', 'Operation complete'),
 'subtitles.geneticengineering.blink': ('Teleporte', 'Blink'), 'subtitles.geneticengineering.rejection': ('Corpo rejeita proteína', 'Body rejects protein')}
CFG = {'title': ('Genetic Engineering', 'Genetic Engineering'), 'durationMultiplier': ('Duração das proteínas', 'Protein duration'), 'energyMultiplier': ('Custo de energia', 'Energy cost'), 'keepGraftsOnDeath': ('Manter enxertos ao morrer', 'Keep grafts on death'),
 'rejection': ('Rejeição genética', 'Genetic rejection'), 'teleportRange': ('Alcance do teleporte', 'Blink range'), 'machineSound': ('Som das máquinas', 'Machine sound')}
T |= {f'geneticengineering.configuration.{k}': v for k, v in CFG.items()}
for a, (pt, en, dpt, den) in AMINOS.items(): T[f'item.geneticengineering.{a}_amino'] = (pt, en); T[f'tooltip.geneticengineering.amino.{a}'] = (dpt, den)
for t in range(1, 7):
    T[f'item.geneticengineering.matrix_{t}'] = (f'Matriz de Dobramento {RN[t]}', f'Folding Matrix {RN[t]}'); T[f'item.geneticengineering.chaperone_{t}'] = (f'Chaperona {RN[t]}', f'Chaperone {RN[t]}')
for n, (_, pt, en, wpt, wen) in PROMOTERS.items():
    T[f'item.geneticengineering.promoter_{n}'] = (f'Promotor: {pt}', f'Promoter: {en}'); T[f'promoter.geneticengineering.{n}'] = (wpt, wen)
    T[f'item.geneticengineering.promoter_{n}.desc'] = (f'A proteína só age quando {wpt} (carga -40%).', f'The protein only works when {wen} (-40% load).')
for n, v in PROTEINS.items(): pt, en, dpt, den = v[-1]; T[f'protein.geneticengineering.{n}'] = (pt, en); T[f'protein.geneticengineering.{n}.desc'] = (dpt, den)
for id_, _, _, _, _, tpt, ten, dpt, den in ADV: T[f'advancements.geneticengineering.{id_}'] = (tpt, ten); T[f'advancements.geneticengineering.{id_}.desc'] = (dpt, den)
put(A / 'lang/pt_br.json', {k: v[0] for k, v in T.items()}); put(A / 'lang/en_us.json', {k: v[1] for k, v in T.items()})
print(len(PROTEINS), 'proteins,', len(seen), 'extraction sources,', len(list(R.glob('*.json'))), 'recipes,', len(T), 'translation keys')
