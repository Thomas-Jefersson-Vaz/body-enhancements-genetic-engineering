"""Generates every JSON resource of the mod. Edit the tables below and run: python tools/gen_data.py"""
import json, math, pathlib, shutil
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
  8: ['minecraft:recovery_compass', 'powah:crystal_spirited', 'oritech:prometheum_ingot'],
  16: ['minecraft:conduit', 'powah:crystal_nitro']},
 'organic': {
  1: ['#c:foods', '#c:crops', '#c:leathers', 'minecraft:rotten_flesh', 'minecraft:kelp', 'minecraft:bone_meal', 'minecraft:slime_ball', 'mysticalagriculture:inferium_essence'],
  2: ['minecraft:honeycomb', 'minecraft:nautilus_shell', 'mysticalagriculture:prudentium_essence', 'occultism:datura', 'twilightforest:steeleaf_ingot'],
  4: ['mysticalagriculture:tertium_essence', 'mysticalagriculture:nature_essence', 'the_bumblezone:royal_jelly_bottle', 'oritech:raw_biopolymer', 'twilightforest:naga_scale'],
  8: ['minecraft:sniffer_egg', 'mysticalagriculture:imperium_essence'],
  16: ['minecraft:enchanted_golden_apple', 'mysticalagriculture:supremium_essence'],
  32: ['mysticalagradditions:insanium_essence']},
 'crystalline': {
  1: ['#c:gems/lapis', '#c:gems/quartz', '#c:gems/amethyst', 'minecraft:prismarine_crystals', 'mysticalagriculture:prosperity_shard', '#c:gems/salt'],
  2: ['ae2:certus_quartz_crystal', 'ae2:charged_certus_quartz_crystal', 'ae2:certus_quartz_dust', 'enderio_endergy:crystalline_alloy_ingot', '#c:gems/ruby', '#c:gems/sapphire', '#c:gems/peridot', '#c:gems/fluorite', '#c:gems/cinnabar', 'aether_ii:zanite_gemstone',
      'apotheosis:gem_dust', 'theurgy:mercury_crystal'],
  4: ['#c:gems/diamond', '#c:gems/emerald', 'forbidden_arcanus:arcane_crystal', 'undergarden:utherium_crystal', 'occultism:spirit_attuned_gem'],
  8: ['minecraft:end_crystal', 'undergarden:regalium_crystal', 'justdirethings:celestigem']},
 'volatile': {
  1: ['#c:dusts/glowstone', 'minecraft:blaze_powder', 'minecraft:nether_wart', 'minecraft:magma_cream', 'minecraft:fire_charge', '#c:dusts/sulfur', 'aether_ii:ambrosium_shard'],
  2: ['minecraft:blaze_rod', 'enderio:soularium_ingot', 'mysticalagriculture:nether_essence', 'mysticalagriculture:fire_essence', 'justdirethings:blazegold_ingot'],
  4: ['minecraft:ghast_tear', 'minecraft:breeze_rod', 'powah:crystal_blazing', 'twilightforest:fiery_ingot', 'minecraft:wither_rose'],
  16: ['iceandfire:fire_dragon_blood', 'iceandfire:ice_dragon_blood', 'iceandfire:lightning_dragon_blood', 'minecraft:wither_skeleton_skull']},
 'ender': {
  1: ['minecraft:chorus_fruit', 'minecraft:popped_chorus_fruit', '#c:dusts/ender_pearl'],
  2: ['minecraft:ender_pearl', 'enderio:pulsating_alloy_ingot', 'enderio:end_steel_ingot', 'theurgy:mercury_shard'],
  4: ['minecraft:shulker_shell', 'minecraft:echo_shard', '#c:ingots/enderium', 'enderio:ender_crystal', 'enderio_endergy:melodic_alloy_ingot', 'thaumaturge:ingot_void'],
  8: ['minecraft:dragon_breath'],
  16: ['allthetweaks:dragon_soul', 'minecraft:dragon_head']},
 'stellar': {
  1: ['#c:nuggets/allthemodium'],
  2: ['#c:nuggets/vibranium'],
  3: ['enderio_endergy:stellar_alloy_ingot'],
  4: ['#c:nuggets/unobtainium'],
  8: ['minecraft:nether_star'],
  12: ['#c:ingots/allthemodium'],
  24: ['#c:ingots/vibranium'],
  32: ['allthemodium:piglich_heart'],
  48: ['#c:ingots/unobtainium'],
  64: ['allthetweaks:atm_star_shard']}}
# the level of the amino acid follows the material: 1 per item is raw (I), 2 to 7 is refined (II), 8 or more is on par with netherite (III)
STELLAR_LEVEL = {1: 1, 8: 1, 12: 1, 2: 2, 3: 2, 24: 2, 32: 2, 4: 3, 48: 3, 64: 3}  # Allthemodium, Vibranium, Unobtainium
def amino_level(amino, n): return STELLAR_LEVEL[n] if amino == 'stellar' else 1 if n == 1 else 2 if n < 8 else 3
def extraction(amino, n, level): return {'amino': amino, 'amount': n} | ({'level': level} if level > 1 else {})
# foods that already belong to another family
seen, values = {}, {}
for amino, ys in EXTRACT.items():
    for n, items in ys.items():
        for i in items:
            assert i not in seen, f'{i} listed twice: {seen[i]} and {amino}'
            seen[i] = amino
        put(D / f'geneticengineering/tags/item/extract/{amino}_{n}.json', {'values': [opt(i) for i in items]})
        values[f'#{P}extract/{amino}_{n}'] = extraction(amino, n, amino_level(amino, n))
# also members of #c:foods or #c:crops, so the item entry must win
for item, amino, n in (('minecraft:chorus_fruit', 'ender', 1), ('minecraft:nether_wart', 'volatile', 1), ('minecraft:enchanted_golden_apple', 'organic', 16)):
    values[item] = {'replace': True, 'value': extraction(amino, n, amino_level(amino, n))}
# without AllTheModium, vanilla has to reach stellar II and III
for item, n, level in (('minecraft:beacon', 12, 2), ('minecraft:heavy_core', 16, 3)):
    values[item] = {'neoforge:conditions': [{'type': 'neoforge:not', 'value': {'type': 'neoforge:mod_loaded', 'modid': 'allthemodium'}}], 'value': extraction('stellar', n, level)}
put(D / 'geneticengineering/data_maps/item/extraction.json', {'values': values})

# ---------------------------------------------------------------- proteins
S, C, O, K, V, E, X = 'structural', 'conductive', 'organic', 'crystalline', 'volatile', 'ender', 'stellar'
def attr(a, n, mul=False, scales=True, growth=.5):
    r = {'attribute': a if ':' in a else 'minecraft:' + a, 'amount': n}
    if mul: r['multiply'] = True
    if not scales: r['scales'] = False
    if growth != .5: r['growth'] = growth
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
 'opsin': (1, 0x5CF0D0, ['minecraft:glow_ink_sac'], {K: 8, C: 8}, 10, 1800, [eff('night_vision')], [], ['clear_sight'],
    ('Opsina', 'Opsin', 'Retina reforçada: visão noturna.', 'Enhanced retina: night vision.')),
 'myoglobin': (1, 0x3F7FD0, ['minecraft:pufferfish', 'minecraft:turtle_scute'], {O: 16, C: 4}, 15, 1200, [eff('water_breathing')], [attr('neoforge:swim_speed', .5, True)], [],
    ('Mioglobina', 'Myoglobin', 'Guarda oxigênio: respira embaixo da água e nada mais rápido.', 'Stores oxygen: water breathing and faster swimming.')),
 'enderin': (2, 0x2E9E83, ['minecraft:ender_pearl'], {C: 12, K: 8, V: 4}, 30, 900, [], [], ['teleport'],
    ('Enderina', 'Enderin', 'Pressione a tecla de expressão (V) para teleportar até a mira.', 'Press the express key (V) to blink to your crosshair.')),
 'ignase': (2, 0xF7A32B, ['minecraft:blaze_rod'], {V: 12, S: 8}, 25, 900, [eff('fire_resistance')], [], ['hydrophobic', 'ignition'],
    ('Ignase', 'Ignase', 'Imune a fogo e lava, mas a água machuca.', 'Immune to fire and lava, but water hurts.')),
 'lacrimin': (2, 0xA9D8F5, ['minecraft:ghast_tear'], {O: 24, V: 8}, 30, 900, [], [], ['regeneration'],
    ('Lacrimina', 'Lacrimin', 'Regenera vida o tempo todo.', 'Constantly regenerates health.')),
 'ferromagnetin': (2, 0xD04848, ['minecraft:compass'], {S: 16, C: 16}, 15, 1800, [], [], ['magnet'],
    ('Ferromagnetina', 'Ferromagnetin', 'Atrai itens próximos. Agache para pausar.', 'Pulls nearby items. Sneak to pause.')),
 'photosynthase': (2, 0x6FCF4A, ['minecraft:glow_berries', 'mysticalagriculture:nature_essence'], {O: 32, K: 8}, 20, 1800, [], [], ['photosynthesis'],
    ('Fotossintase', 'Photosynthase', 'A luz do sol alimenta você.', 'Sunlight feeds you.')),
 'necrosin': (3, 0x6E6A86, ['minecraft:wither_skeleton_skull'], {V: 24, S: 24}, 35, 900, [], [attr('attack_damage', 4)], ['cleansing'],
    ('Necrosina', 'Necrosin', '+4 de dano; limpa Decomposição, Veneno e Escuridão.', '+4 damage; clears Wither, Poison and Darkness.')),
 'levitin': (3, 0xC59BD6, ['minecraft:shulker_shell'], {E: 16, O: 16}, 30, 900, [], [attr('jump_strength', .3, True), attr('fall_damage_multiplier', -.5, True), attr('safe_fall_distance', 8), attr('step_height', .5, False, False)], [],
    ('Levitina', 'Levitin', 'Quedas mais leves, pulo mais alto e passos de um bloco.', 'Softer falls, higher jumps and full-block steps.')),
 'draconin': (3, 0xD63FA8, ['minecraft:dragon_breath'], {E: 24, V: 24}, 40, 900, [], [attr('attack_damage', 6), attr('attack_speed', .2, True)], [],
    ('Draconina', 'Draconin', '+6 de dano e golpes 20% mais rápidos.', '+6 damage and 20% faster attacks.')),
 'fluixin': (3, 0x7A5AD0, ['ae2:fluix_crystal', 'minecraft:end_rod'], {E: 16, C: 32}, 30, 1200, [], [attr('block_interaction_range', 3), attr('entity_interaction_range', 1)], [],
    ('Fluixina', 'Fluixin', 'Alcance maior: +3 para blocos, +1 para criaturas.', 'Longer reach: +3 for blocks, +1 for creatures.')),
 'sonarin': (3, 0x1D6C78, ['minecraft:echo_shard'], {E: 16, K: 24}, 25, 1200, [], [], ['sonar', 'cleansing'],
    ('Sonarina', 'Sonarin', 'Revela monstros através das paredes e limpa Escuridão.', 'Reveals monsters through walls and clears Darkness.')),
 'salamandrin': (3, 0xFF5A1F, ['minecraft:ancient_debris'], {V: 32, O: 16}, 40, 900, [eff('fire_resistance')], [], ['fire_healing', 'hydrophobic'],
    ('Salamandrina', 'Salamandrin', 'Imune a fogo e lava, e cura você enquanto queima. A água machuca.', 'Immune to fire and lava, and heals you while you burn. Water hurts.')),
 'axolotin': (3, 0x2FC4F0, ['minecraft:axolotl_bucket', 'minecraft:heart_of_the_sea'], {O: 32, E: 16}, 35, 900, [eff('water_breathing')], [], ['water_healing'],
    ('Axolotina', 'Axolotin', 'Respira embaixo da água, e cura você enquanto está nela.', 'Breathe underwater, and heal while you are in it.')),
 'modin': (4, 0xF2C230, ['#c:ingots/allthemodium'], {X: 24, S: 48, V: 32}, 60, 1200, [eff('fire_resistance')], [attr('max_health', 20), attr('armor', 6)], [],
    ('Modina', 'Modin', '+10 corações, +6 de armadura e imunidade a fogo.', '+10 hearts, +6 armor and fire immunity.')),
 'netherin': (4, 0x9A6B58, ['minecraft:netherite_block'], {X: 16, S: 64}, 50, 1200, [], [attr('armor_toughness', 8), attr('knockback_resistance', .5, False, False)], [],
    ('Netherina', 'Netherin', '+8 de resistência e 50% menos repulsão.', '+8 toughness and 50% knockback resistance.')),
 'telomerin': (4, 0xE8C66A, ['minecraft:totem_of_undying'], {X: 16, O: 64, V: 16}, 70, 1200, [], [], ['death_save'],
    ('Telomerina', 'Telomerin', 'Salva você da morte e recarrega em 15 minutos. Não funciona durante a rejeição.', 'Saves you from death, then recharges for 15 minutes. Does not work during rejection.')),
 'camouflin': (4, 0x4E7D5B, ['minecraft:sculk_catalyst'], {X: 16, E: 32, K: 32}, 45, 1200, [], [], ['camouflage'],
    ('Camuflina', 'Camouflin', 'Monstros só notam você da metade da distância.', 'Monsters only notice you from half the distance.')),
 'fortunin': (4, 0x2FD65B, ['minecraft:emerald_block'], {X: 16, K: 48, C: 32}, 45, 1200, [], [attr('luck', 1, growth=1)], ['experience'],
    ('Fortunina', 'Fortunin', '+1 de sorte e +25% de experiência de criaturas e minérios.', '+1 luck and +25% experience from creatures and ores.')),
 'vibranin': (5, 0x36C7B0, ['#c:ingots/vibranium'], {X: 64, C: 64, E: 48}, 100, 1200, [], [attr('movement_speed', .4, True), attr('attack_damage', 14), attr('attack_speed', .4, True), attr('block_break_speed', 1.0, True)], ['no_fall'],
    ('Vibranina', 'Vibranin', 'Corpo cinético: velocidade, dano e mineração muito maiores, sem dano de queda.', 'Kinetic body: far higher speed, damage and mining, no fall damage.')),
 'hemolysin': (5, 0xB3122E, ['minecraft:nether_star'], {X: 48, O: 64, V: 48}, 80, 1200, [], [], ['lifesteal'],
    ('Hemolisina', 'Hemolysin', 'Seus golpes curam você em 5% do dano.', 'Your hits heal you for 5% of the damage.')),
 'chitinase': (5, 0xA0713C, ['minecraft:armadillo_scute'], {X: 32, S: 64, O: 32}, 60, 1200, [], [], ['reflection'],
    ('Quitinase', 'Chitinase', 'Devolve 25% do dano corpo a corpo a quem bate em você.', 'Returns 25% of melee damage to the attacker.')),
 'auxin': (5, 0x9BE03A, ['minecraft:sniffer_egg', 'mysticalagriculture:supremium_essence'], {X: 32, O: 64, K: 32}, 50, 1800, [], [], ['crop_growth'],
    ('Auxina', 'Auxin', 'As plantações a até 4 blocos crescem cerca de 4 vezes mais rápido.', 'Crops within 4 blocks grow about 4 times faster.')),
 'glidin': (5, 0xC9C3F0, ['minecraft:elytra'], {X: 48, E: 64, S: 32}, 65, 1200, [], [], ['glide'],
    ('Glidina', 'Glidin', 'Plana como com um Élitro, sem vestir um.', 'Glides like an Elytra, without wearing one.')),
 'unobtin': (6, 0xB455E8, ['#c:ingots/unobtainium'], {X: 64, E: 64, K: 64, O: 64}, 130, 1800, [], [attr('neoforge:creative_flight', 1, False, False), attr('max_health', 40), attr('armor_toughness', 12)], [],
    ('Unobtina', 'Unobtin', 'Voo criativo, +20 corações e +12 de resistência.', 'Creative flight, +20 hearts and +12 toughness.')),
 'panacein': (6, 0xFFF3C4, ['minecraft:enchanted_golden_apple'], {X: 64, O: 64, K: 64}, 100, 1200, [], [], ['immunity'],
    ('Panaceína', 'Panacein', 'Cura 1 coração por segundo e bloqueia Veneno, Decomposição e Escuridão.', 'Heals 1 heart per second and blocks Poison, Wither and Darkness.')),
 'voidin': (6, 0x3B1F6B, ['minecraft:end_crystal'], {X: 64, E: 64, C: 48}, 70, 1200, [], [], ['void_return'],
    ('Voidina', 'Voidin', 'Caiu no vazio? Volta para onde você pisava. Recarrega em 10 minutos.', 'Fell into the void? Puts you back where you stood. Recharges for 10 minutes.')),
 'titanin': (6, 0xD9772B, ['minecraft:heavy_core'], {X: 64, S: 64, O: 64}, 90, 1200, [], [attr('scale', .25, True, growth=1), attr('max_health', 20), attr('block_interaction_range', 1.5), attr('entity_interaction_range', 1)], [],
    ('Titanina', 'Titanin', '25% maior, +10 corações e mais alcance. Agache para voltar ao tamanho normal.', '25% bigger, +10 hearts and longer reach. Sneak to return to normal size.')),
 'harmonin': (6, 0x7FE8E0, ['minecraft:beacon'], {X: 64, K: 64, C: 64, O: 32}, 20, 1800, [], [], ['harmony'],
    ('Harmonina', 'Harmonin', 'Suas outras proteínas pesam 15% menos. Com um promotor, não faz nada.', 'Your other proteins weigh 15% less. Does nothing with a promoter.')),
}
assert len({i for v in PROTEINS.values() for i in v[2]}) == sum(len(v[2]) for v in PROTEINS.values()), 'one material, two proteins'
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
def am(a, level=1):  # this level or better
    if level == 1: return f'{P}{a}_amino'
    one = [{'neoforge:ingredient_type': 'neoforge:components', 'items': f'{P}{a}_amino', 'components': {P + 'level': l}} for l in range(level, 4)]
    return one[0] if len(one) == 1 else {'neoforge:ingredient_type': 'neoforge:compound', 'children': one}
IRON, COPPER, GOLD, RED, GLASS = '#c:ingots/iron', '#c:ingots/copper', '#c:ingots/gold', '#c:dusts/redstone', '#c:glass_blocks'
shaped('extractor', ['IGI', 'CFC', 'IRI'], {'I': IRON, 'G': GLASS, 'C': COPPER, 'F': 'minecraft:furnace', 'R': RED}, 'extractor')
shaped('sequencer', ['IGI', 'AKA', 'IRI'], {'I': IRON, 'G': GLASS, 'A': '#c:gems/amethyst', 'K': am('crystalline'), 'R': RED}, 'sequencer')
shaped('synthesizer', ['IBI', 'OCS', 'IRI'], {'I': IRON, 'B': 'minecraft:glass_bottle', 'O': am('organic'), 'C': 'minecraft:cauldron', 'S': am('structural'), 'R': RED}, 'synthesizer')
shaped('blank_template', ['PPP', 'PKP', 'PPP'], {'P': 'minecraft:paper', 'K': am('crystalline')}, 'blank_template', 4)
shaped('matrix_1', ['SRS', 'CKC', 'SRS'], {'S': am('structural'), 'R': RED, 'C': am('conductive'), 'K': '#c:gems/amethyst'}, 'matrix_1')
shaped('matrix_2', ['VGV', 'QMQ', 'VGV'], {'V': am('volatile', 2), 'G': GOLD, 'Q': '#c:gems/quartz', 'M': P + 'matrix_1'}, 'matrix_2')
shaped('matrix_3', ['EDE', 'NMN', 'EDE'], {'E': am('ender', 3), 'D': '#c:gems/diamond', 'N': '#c:ingots/netherite', 'M': P + 'matrix_2'}, 'matrix_3')
for t, mat, alt, a in ((4, 'allthemodium', 'minecraft:nether_star', 'stellar'), (5, 'vibranium', 'minecraft:netherite_block', 'stellar'), (6, 'unobtainium', 'minecraft:dragon_egg', 'stellar')):
    tag = f'c:ingots/{mat}'
    key = {'X': am(a, t - 3), 'M': f'{P}matrix_{t-1}'}
    shaped(f'matrix_{t}', ['XIX', 'IMI', 'XIX'], key | {'I': '#' + tag}, f'matrix_{t}', cond=has(tag))
    shaped(f'matrix_{t}_without_atm', ['XXX', 'XIX', 'XMX'], key | {'I': alt}, f'matrix_{t}', cond=empty(tag))
shaped('chaperone_1', ['SCS', 'OAO', 'KCK'], {'S': am(S), 'C': am(C), 'O': am(O), 'K': am(K), 'A': 'minecraft:golden_apple'}, 'chaperone_1')
shaped('chaperone_2', ['VCV', 'OAO', 'VCV'], {'V': am(V, 2), 'C': am(C, 2), 'O': am(O, 2), 'A': 'minecraft:ghast_tear'}, 'chaperone_2')
shaped('chaperone_3', ['EVE', 'OAO', 'EVE'], {'V': am(V, 3), 'E': am(E, 3), 'O': am(O, 3), 'A': 'minecraft:dragon_breath'}, 'chaperone_3')
for t, mat, alt in ((4, 'allthemodium', 'minecraft:nether_star'), (5, 'vibranium', 'minecraft:netherite_block'), (6, 'unobtainium', 'minecraft:enchanted_golden_apple')):
    tag = f'c:ingots/{mat}'
    for suffix, item, cond in (('', '#' + tag, has(tag)), ('_without_atm', alt, empty(tag))):
        shaped(f'chaperone_{t}{suffix}', ['XOX', 'EAE', 'XOX'], {'X': am(X, t - 3), 'O': am(O, 3), 'E': am(E, 3), 'A': item}, f'chaperone_{t}', cond=cond)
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
simple = [f'{a}_amino' for a in AMINOS] + ['guide', 'blank_template', 'sequence', 'graft_vector', 'stabilizer', 'genome_purge'] \
    + [f'matrix_{t}' for t in range(1, 7)] + [f'chaperone_{t}' for t in range(1, 7)] + [f'promoter_{p}' for p in PROMOTERS]
for i in simple:
    put(A / f'models/item/{i}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{P}item/{i}'}})
    model = {'type': 'minecraft:model', 'model': f'{P}item/{i}'}
    if i.endswith('_amino'): model = {'type': 'minecraft:composite', 'models': [model, {'type': 'minecraft:select', 'property': 'minecraft:component', 'component': P + 'level',
        'cases': [{'when': l, 'model': {'type': 'minecraft:model', 'model': f'{P}item/level_{l}'}} for l in (2, 3)], 'fallback': {'type': 'minecraft:empty'}}]}
    put(A / f'items/{i}.json', {'model': model})
for l in (2, 3): put(A / f'models/item/level_{l}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{P}item/level_{l}'}})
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

# ---------------------------------------------------------------- guide book, only with GuideME: a gift for the first Extractor, and a recipe for a lost one
WITH_GUIDEME = {'neoforge:conditions': [{'type': 'neoforge:mod_loaded', 'modid': 'guideme'}]}
put(A / 'guideme_guides/guide.json', {'item_settings': {'display_name': {'translate': 'item.geneticengineering.guide'}, 'tooltip_lines': [{'translate': 'item.geneticengineering.guide.desc', 'color': 'gray'}]}})
put(R / 'guide.json', WITH_GUIDEME | {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'ingredients': ['minecraft:book', P + 'blank_template'], 'result': {'id': P + 'guide'}})
put(D / 'geneticengineering/loot_table/guide.json', WITH_GUIDEME | {'type': 'minecraft:advancement_reward', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': P + 'guide'}]}]})
put(D / 'geneticengineering/advancement/guide.json', WITH_GUIDEME | {'criteria': {'extractor': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': P + 'extractor'}]}}},
    'rewards': {'loot': [P + 'guide']}})

# the protein pages come from the table above; the other pages are written by hand in the same folder
MOD_SOURCES = {  # item shown for a source from another mod: (id, pt, en)
 '#c:ingots/allthemodium': ('allthemodium:allthemodium_ingot', 'Barra de Allthemodium', 'Allthemodium Ingot'), '#c:ingots/vibranium': ('allthemodium:vibranium_ingot', 'Barra de Vibranium', 'Vibranium Ingot'),
 '#c:ingots/unobtainium': ('allthemodium:unobtainium_ingot', 'Barra de Unobtainium', 'Unobtainium Ingot'), 'ae2:fluix_crystal': ('ae2:fluix_crystal', 'Cristal de Fluix (AE2)', 'Fluix Crystal (AE2)'),
 'mysticalagriculture:nature_essence': ('mysticalagriculture:nature_essence', 'Essência da Natureza (Mystical Agriculture)', 'Nature Essence (Mystical Agriculture)'),
 'mysticalagriculture:supremium_essence': ('mysticalagriculture:supremium_essence', 'Essência de Supremium (Mystical Agriculture)', 'Supremium Essence (Mystical Agriculture)')}
PAGE = {'title': ('Proteínas', 'Proteins'), 'tier': ('Tier %d, com a Matriz %s', 'Tier %d, with Matrix %s'), 'tier1': ('Tier 1, sem matriz', 'Tier 1, no matrix'),
 'intro': ('Leia o material no <ItemLink id="sequencer" /> para ter a Sequência e junte os aminoácidos no <ItemLink id="synthesizer" />. A carga é quanto a proteína pesa no seu [genoma](genome.md). O nível vem dos [aminoácidos](aminos.md) usados, e [repetir ampolas](genome.md) também sobe. Passe o mouse na ampola para ver tudo.',
           'Read the material in the <ItemLink id="sequencer" /> to get the Sequence, then add the amino acids in the <ItemLink id="synthesizer" />. The load is how much the protein weighs on your [genome](genome.md). The level comes from the [amino acids](aminos.md) you use, and [repeating ampoules](genome.md) also raises it. Hover an ampoule for the details.'),
 'line': ('- **Material:** %s\n- **Aminoácidos:** %s\n- **Duração:** %d minutos', '- **Material:** %s\n- **Amino acids:** %s\n- **Lasts:** %d minutes'),
 'levels': ('| Nível | Efeito | Carga | Feita com |\n|---|---|---|---|', '| Level | Effect | Load | Made with |\n|---|---|---|---|'), 'by': ('Aminoácidos %s, %s', 'Amino acids %s, %s'), 'no matrix': ('sem matriz', 'no matrix'), 'matrix': ('Matriz %s', 'Matrix %s'), 'or': (' ou ', ' or ')}
# what each level does, with the formulas of Balance.strength, GenomeEvents and Config.TELEPORT_RANGE
def jump(k):  # blocks, from the vanilla jump: 0.42 blocks/tick, then gravity 0.08 and drag 0.98
    v, y = .42 * k, 0
    while v > 0: y, v = y + v, (v - .08) * .98
    return y
ATTR_TEXT = {  # attribute: (pt, en, how to show the value)
 'armor': ('+%s de armadura', '+%s armor'), 'armor_toughness': ('+%s de resistência', '+%s toughness'), 'attack_damage': ('+%s de dano', '+%s damage'), 'attack_speed': ('+%s de velocidade de ataque', '+%s attack speed'),
 'movement_speed': ('+%s de velocidade', '+%s speed'), 'block_break_speed': ('+%s de velocidade de mineração', '+%s mining speed'), 'neoforge:swim_speed': ('+%s de velocidade na água', '+%s swimming speed'),
 'max_health': ('+%s corações', '+%s hearts', lambda v: v / 2), 'block_interaction_range': ('+%s de alcance para blocos', '+%s reach for blocks'), 'entity_interaction_range': ('+%s para criaturas', '+%s for creatures'),
 'knockback_resistance': ('%s%% menos repulsão', '%s%% knockback resistance', lambda v: v * 100), 'jump_strength': ('pula %s blocos', 'jumps %s blocks', lambda v: round(jump(1 + v), 1)), 'safe_fall_distance': ('cai %s blocos sem se machucar', 'falls %s blocks unharmed', lambda v: 3 + v),
 'step_height': ('sobe blocos inteiros sem pular', 'steps up full blocks'), 'neoforge:creative_flight': ('voo criativo', 'creative flight'), 'luck': ('+%s de sorte', '+%s luck'), 'scale': ('%s maior', '%s bigger')}
EFFECT_TEXT = {'night_vision': ('visão noturna', 'night vision'), 'water_breathing': ('respira embaixo da água', 'water breathing'), 'fire_resistance': ('imune a fogo e lava', 'immune to fire and lava')}
ABILITY_TEXT = {  # ability: (pt, en, value at a level); no value: every level is the same
 'regeneration': ('cura 1 coração a cada %s s', 'heals 1 heart every %s s', lambda p: round(4 / p, 1)), 'teleport': ('teleporta até %s blocos, a cada %s s', 'blinks up to %s blocks, every %s s', lambda p: (12 * (1 + .5 * (p - 1)), 3 / p)),
 'magnet': ('atrai itens a %s blocos', 'pulls items from %s blocks', lambda p: 4 + 2 * p), 'photosynthesis': ('+%s de fome a cada 5 s no sol', '+%s hunger every 5 s in the sun', lambda p: p), 'sonar': ('revela monstros a %s blocos', 'reveals monsters within %s blocks', lambda p: 12 + 6 * p),
 'fire_healing': ('cura 1 coração a cada %s s em chamas ou na lava', 'heals 1 heart every %s s on fire or in lava', lambda p: round(2 / p, 1)), 'water_healing': ('cura 1 coração a cada %s s na água', 'heals 1 heart every %s s in water', lambda p: round(2 / p, 1)),
 'hydrophobic': {1: ('a água machuca', 'water hurts'), 2: ('a água não machuca', 'water does not hurt'), 3: ('a água não machuca', 'water does not hurt')},
 'ignition': {3: ('seus golpes põem fogo nos alvos', 'your hits set targets on fire')},
 'clear_sight': {2: ('imune a Cegueira e Escuridão', 'immune to Blindness and Darkness'), 3: ('imune a Cegueira e Escuridão, revela criaturas a 12 blocos', 'immune to Blindness and Darkness, reveals creatures within 12 blocks')},
 'death_save': ('salva da morte a cada %s min', 'saves you from death every %s min', lambda p: 20 - 5 * p), 'camouflage': ('monstros notam você de %s%% mais perto', 'monsters notice you from %s%% closer', lambda p: 35 + 15 * p),
 'experience': ('+%s%% de experiência', '+%s%% experience', lambda p: 25 * p), 'lifesteal': ('seus golpes curam %s%% do dano', 'your hits heal %s%% of the damage', lambda p: 2.5 + 2.5 * p), 'reflection': ('devolve %s%% do dano corpo a corpo', 'returns %s%% of melee damage', lambda p: 12.5 + 12.5 * p),
 'crop_growth': ('plantações a até %s blocos crescem 4x mais rápido', 'crops within %s blocks grow 4x faster', lambda p: 2 + 2 * p),
 'glide': {1: ('plana como com um Élitro', 'glides like an Elytra'), 2: ('plana, e um empurrão mantém você no ar', 'glides, with a push that keeps you in the air'), 3: ('plana, com um empurrão duas vezes mais forte', 'glides, with a push twice as strong')},
 'immunity': {1: ('cura 1 coração por segundo, bloqueia Veneno, Decomposição e Escuridão', 'heals 1 heart per second, blocks Poison, Wither and Darkness'), 2: ('cura 1,5 coração por segundo, bloqueia também Fraqueza, Lentidão e Fadiga', 'heals 1.5 hearts per second, also blocks Weakness, Slowness and Mining Fatigue'),
  3: ('cura 2 corações por segundo, bloqueia todos os efeitos ruins', 'heals 2 hearts per second, blocks every harmful effect')},
 'void_return': ('volta do vazio a cada %s min', 'returns from the void every %s min', lambda p: (10, 5, 2)[p - 1]), 'harmony': ('as outras proteínas pesam %s%% menos', 'the other proteins weigh %s%% less', lambda p: 5 + 10 * p),
 'no_fall': ('sem dano de queda', 'no fall damage'), 'cleansing': ('limpa Decomposição, Veneno e Escuridão', 'clears Wither, Poison and Darkness')}
def num(v, l): s = f'{v:.2f}'.rstrip('0').rstrip('.'); return s if l else s.replace('.', ',')
def level_text(name, level, l):
    _, _, _, _, _, _, effs, attrs, abil, _ = PROTEINS[name]; out = []
    for m in attrs:
        key = m['attribute'].removeprefix('minecraft:'); v = m['amount'] * (1 + m.get('growth', .5) * (level - 1) if m.get('scales', True) else 1)
        if key == 'fall_damage_multiplier':
            out.append(('sem dano de queda', 'no fall damage')[l] if v <= -1 else ('%s%% menos dano de queda', '%s%% less fall damage')[l] % num(-v * 100, l)); continue
        if key == 'safe_fall_distance' and any(o in out for o in ('sem dano de queda', 'no fall damage')): continue
        text = ATTR_TEXT[key]
        if '%s' not in text[l]: out.append(text[l]); continue
        shown = num(text[2](v), l) if len(text) > 2 else num(v * 100, l) + '%' if m.get('multiply') else num(v, l)
        out.append(text[l] % shown)
    out += [EFFECT_TEXT[e['effect'].removeprefix('minecraft:')][l] for e in effs]
    for a in abil:
        text = ABILITY_TEXT[a]
        if isinstance(text, dict):  # a different text at each level
            if level in text: out.append(text[level][l])
            continue
        if len(text) == 2: out.append(text[l]); continue
        v = text[2](level); out.append(text[l] % tuple(num(x, l) for x in (v if isinstance(v, tuple) else (v,))))
    return ', '.join(out)
def levels(name, l):
    t, inst = PROTEINS[name][0], PROTEINS[name][4]; rows = [PAGE['levels'][l]]
    effects = [level_text(name, p, l) for p in (1, 2, 3)]
    assert len(set(effects)) == 3, f'{name}: a level that changes nothing'
    for p in (1, 2, 3):
        m = min(6, t + p - 2)  # Balance.workTier
        by = PAGE['by'][l] % ('I' * p, PAGE['matrix'][l] % ['', 'I', 'II', 'III', 'IV', 'V', 'VI'][m] if m else PAGE['no matrix'][l])
        rows.append(f"| {'I' * p} | {effects[p - 1]} | {math.ceil(inst * (1 + .5 * (p - 1)))} | {by} |")
    return '\n'.join(rows)
def protein_page(l):
    roman = ['', 'I', 'II', 'III', 'IV', 'V', 'VI']
    def source(i):
        if i not in MOD_SOURCES: return f'<ItemLink id="{i}" />'
        id_, *names = MOD_SOURCES[i]
        return f'<ItemLink id="{id_}" fallback="{names[l]}" />'
    def family(a): return AMINOS[a][l].replace('Aminoácido ', '').replace('do End', 'End').replace(' Amino Acid', '')
    out = ['---', 'navigation:', f"  title: {PAGE['title'][l]}", '  icon: ampoule', '  position: 3', '---', '', f"# {PAGE['title'][l]}", '', PAGE['intro'][l]]
    tier = 0
    for name, (t, color, src, seq, inst, sec, _, _, _, text) in PROTEINS.items():
        if t != tier: out += ['', '## ' + (PAGE['tier'][l] % (t, roman[t - 1]) if t > 1 else PAGE['tier1'][l])]; tier = t
        shown = [i for i in src if i not in MOD_SOURCES]
        icons = [f"""  <ItemIcon id="ampoule" components='geneticengineering:protein={{protein:"{P}{name}"}},custom_model_data={{colors:[{color}]}}' />"""] + [f'  <ItemIcon id="{i}" />' for i in shown]
        out += ['', f'### {text[l]}', '', '<ItemGrid>', *icons, '</ItemGrid>', '', text[2 + l], '',
                PAGE['line'][l] % (PAGE['or'][l].join(map(source, src)), ', '.join(f'{n} {family(a)}' for a, n in seq.items()), sec // 60), '', levels(name, l)]
    return '\n'.join(out) + '\n'
for l, folder in enumerate(('_pt_br', '.')):
    (A / 'guides/geneticengineering/guide' / folder / 'proteins.md').write_text(protein_page(l), encoding='utf-8', newline='\n')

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
 'item.geneticengineering.genome_purge': ('Purga Genômica', 'Genome Purge'), 'item.geneticengineering.genome_purge.desc': ('Remove tudo, inclusive enxertos. Os Expansores de Genoma ficam.', 'Removes everything, grafts included. Genome Expanders stay.'),
 'protein.geneticengineering.de_novo': ('Proteína De Novo [%s]', 'De Novo Protein [%s]'),
 'tooltip.geneticengineering.tier': ('Tier %s', 'Tier %s'), 'tooltip.geneticengineering.reusable': ('Não é consumida pelo Sintetizador', 'Not consumed by the Synthesizer'),
 'tooltip.geneticengineering.load': ('Carga genética: %s', 'Genome load: %s'), 'tooltip.geneticengineering.when': ('Ativa quando %s', 'Active when %s'),
 'tooltip.geneticengineering.graft': ('Enxerto permanente', 'Permanent graft'), 'tooltip.geneticengineering.modifier': ('Use na mão principal com a ampola na secundária', 'Use in the main hand with the ampoule in the off hand'),
 'tooltip.geneticengineering.chaperone': ('Permanente. Genoma: %s slots, %s de capacidade', 'Permanent. Genome: %s slots, %s capacity'),
 'tooltip.geneticengineering.trait.armor': ('+%s de armadura', '+%s armor'), 'tooltip.geneticengineering.trait.speed': ('+%s de velocidade', '+%s speed'), 'tooltip.geneticengineering.trait.health': ('+%s de vida', '+%s health'),
 'tooltip.geneticengineering.trait.mining': ('+%s de mineração', '+%s mining speed'), 'tooltip.geneticengineering.trait.damage': ('+%s de dano', '+%s damage'), 'tooltip.geneticengineering.trait.reach': ('+%s de alcance', '+%s reach'),
 'tooltip.geneticengineering.trait.toughness': ('+%s de resistência', '+%s toughness'),
 'message.geneticengineering.no_slots': ('Genoma cheio: use um Expansor de Genoma ou um Soro Estabilizador', 'Genome full: use a Genome Expander or a Stabilizer Serum'),
 'message.geneticengineering.hold_ampoule': ('Segure uma ampola na mão secundária', 'Hold an ampoule in your off hand'),
 'message.geneticengineering.chaperone': ('Genoma ampliado: %s slots, %s de capacidade', 'Genome expanded: %s slots, %s capacity'),
 'message.geneticengineering.chaperone_done': ('Você já usou este Expansor de Genoma', 'You already used this Genome Expander'),
 'message.geneticengineering.chaperone_order': ('Use antes o Expansor de Genoma de tier %s', 'Use the tier %s Genome Expander first'),
 'message.geneticengineering.rejection.1': ('Rejeição leve: seu corpo queima energia demais', 'Mild rejection: your body is burning too much energy'),
 'message.geneticengineering.rejection.2': ('Rejeição moderada: você se sente fraco', 'Moderate rejection: you feel weak'), 'message.geneticengineering.rejection.3': ('Rejeição severa: suas células estão morrendo!', 'Severe rejection: your cells are dying!'),
 'screen.geneticengineering.genome': ('Seu Genoma', 'Your Genome'), 'screen.geneticengineering.load': ('Carga %s/%s   Slots %s/%s', 'Load %s/%s   Slots %s/%s'), 'screen.geneticengineering.permanent': ('Permanente', 'Permanent'),
 'screen.geneticengineering.empty': ('Nenhuma proteína ativa', 'No active proteins'),
 'screen.geneticengineering.empty.next': ('Faça uma ampola no Sintetizador de Proteínas, pegue-a na mão e segure o botão direito.', 'Make an ampoule in the Protein Synthesizer, take it in your hand and hold right click.'),
 'screen.geneticengineering.free': ('Slot livre', 'Free slot'), 'screen.geneticengineering.weight': ('Carga %s', 'Load %s'), 'screen.geneticengineering.de_novo': ('De Novo %s', 'De Novo %s'),
 'screen.geneticengineering.level': ('Bônus no nível %s:', 'Bonuses at level %s:'),
 'screen.geneticengineering.overload': ('Carga acima da capacidade causa rejeição:', 'Load above capacity causes rejection:'), 'screen.geneticengineering.overload.1': ('Acima de 100%%: fome', 'Above 100%%: hunger'),
 'screen.geneticengineering.overload.2': ('Acima de 125%%: também fraqueza e náusea', 'Above 125%%: also weakness and nausea'), 'screen.geneticengineering.overload.3': ('Acima de 150%%: também dano', 'Above 150%%: also damage'),
 'screen.geneticengineering.overload.off': ('A rejeição está desligada neste mundo', 'Rejection is turned off in this world'), 'screen.geneticengineering.overload.more': ('Expansores de Genoma dão mais capacidade e slots.', 'Genome Expanders give more capacity and slots.'),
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
 'jei.geneticengineering.requirements': ('Matriz %s+, %s FE', 'Matrix %s+, %s FE'), 'jei.geneticengineering.requirements.none': ('Sem matriz, %s FE', 'No matrix, %s FE'),
 'item.geneticengineering.guide': ('Guia de Genetic Engineering', 'Genetic Engineering Guide'), 'item.geneticengineering.guide.desc': ('Das primeiras ampolas ao voo.', 'From the first ampoule to flight.'),
 'message.geneticengineering.no_guideme': ('Instale o mod GuideME para ler o guia', 'Install the GuideME mod to read the guide'),
 'message.geneticengineering.no_gain': ('Sem efeito: um enxerto só sobe com outra ampola enxertada do mesmo nível, até onde seus Expansores de Genoma permitem', 'No effect: a graft only goes up with another grafted ampoule of the same level, as far as your Genome Expanders allow'),
 'tooltip.geneticengineering.chaperone.stack': ('Duas ampolas do mesmo nível fazem o próximo, até o %s. Agache para só renovar o tempo.', 'Two ampoules of the same level make the next one, up to %s. Sneak to only renew the time.'),
 'item.geneticengineering.amino.of': ('%s %s', '%s %s'), 'tooltip.geneticengineering.amino.level': ('A proteína sai no nível do aminoácido mais fraco', 'The weakest amino acid sets the level of the protein'),
 'message.geneticengineering.death_save': ('A Telomerina salvou você. Pronta de novo em %s min', 'Telomerin saved you. Ready again in %s min'), 'message.geneticengineering.void_return': ('A Voidina tirou você do vazio. Pronta de novo em %s min', 'Voidin took you out of the void. Ready again in %s min'),
 'jei.geneticengineering.de_novo': ('Coloque um molde vazio e pelo menos duas famílias de aminoácidos no Sintetizador para inventar uma proteína. A proporção define os atributos; cada família conta até 16.', 'Put a blank template and at least two amino acid families in the Synthesizer to invent a protein. The ratio defines its traits; each family counts up to 16.'),
 'jei.geneticengineering.modifier': ('Segure a ampola na mão secundária e use este item com a principal.', 'Hold the ampoule in your off hand and use this item with the main hand.'),
 'subtitles.geneticengineering.inject': ('Injeção', 'Injection'), 'subtitles.geneticengineering.machine_hum': ('Máquina zumbe', 'Machine hums'), 'subtitles.geneticengineering.synthesis_complete': ('Operação concluída', 'Operation complete'),
 'subtitles.geneticengineering.blink': ('Teleporte', 'Blink'), 'subtitles.geneticengineering.rejection': ('Corpo rejeita proteína', 'Body rejects protein')}
CFG = {'title': ('Genetic Engineering', 'Genetic Engineering'), 'durationMultiplier': ('Duração das proteínas', 'Protein duration'), 'energyMultiplier': ('Custo de energia', 'Energy cost'), 'keepGraftsOnDeath': ('Manter enxertos ao morrer', 'Keep grafts on death'),
 'rejection': ('Rejeição genética', 'Genetic rejection'), 'teleportRange': ('Alcance do teleporte', 'Blink range'), 'machineSound': ('Som das máquinas', 'Machine sound')}
T |= {f'geneticengineering.configuration.{k}': v for k, v in CFG.items()}
for a, (pt, en, dpt, den) in AMINOS.items(): T[f'item.geneticengineering.{a}_amino'] = (pt, en); T[f'tooltip.geneticengineering.amino.{a}'] = (dpt, den)
for t in range(1, 7):
    T[f'item.geneticengineering.matrix_{t}'] = (f'Matriz de Dobramento {RN[t]}', f'Folding Matrix {RN[t]}'); T[f'item.geneticengineering.chaperone_{t}'] = (f'Expansor de Genoma {RN[t]}', f'Genome Expander {RN[t]}')  # the id is still chaperone, so nobody loses items
for n, (_, pt, en, wpt, wen) in PROMOTERS.items():
    T[f'item.geneticengineering.promoter_{n}'] = (f'Promotor: {pt}', f'Promoter: {en}'); T[f'promoter.geneticengineering.{n}'] = (wpt, wen)
    T[f'item.geneticengineering.promoter_{n}.desc'] = (f'A proteína só age quando {wpt} (carga -40%).', f'The protein only works when {wen} (-40% load).')
for n, v in PROTEINS.items(): pt, en, dpt, den = v[-1]; T[f'protein.geneticengineering.{n}'] = (pt, en); T[f'protein.geneticengineering.{n}.desc'] = (dpt, den)
for n in PROTEINS:
    for p in (2, 3): T[f'protein.geneticengineering.{n}.desc.{p}'] = tuple((t := level_text(n, p, l))[0].upper() + t[1:] + '.' for l in (0, 1))
for id_, _, _, _, _, tpt, ten, dpt, den in ADV: T[f'advancements.geneticengineering.{id_}'] = (tpt, ten); T[f'advancements.geneticengineering.{id_}.desc'] = (dpt, den)
put(A / 'lang/pt_br.json', {k: v[0] for k, v in T.items()}); put(A / 'lang/en_us.json', {k: v[1] for k, v in T.items()})
print(len(PROTEINS), 'proteins,', len(seen), 'extraction sources,', len(list(R.glob('*.json'))), 'recipes,', len(T), 'translation keys')
