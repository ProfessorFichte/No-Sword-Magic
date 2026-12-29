<div align="center" style="text-align:center">
<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/No-Sword-Magic/1.21.1/.media/images/banner.png" alt="No Sword Magic (RPG Series Tweaks)">
</div>
<h1>No more magic spell casting with swords!</h1>
<a href="https://www.curseforge.com/minecraft/mc-mods/no-sword-magic"><img src="https://img.shields.io/badge/curseforge-black?style=for-the-badge&amp;logo=curseforge&amp;labelColor=black&amp;color=grey" alt="CurseForge"></a> <a href="https://modrinth.com/mod/no-sword-magic"><img src="https://img.shields.io/badge/modrinth-black?style=for-the-badge&amp;logo=modrinth&amp;labelColor=black&amp;color=grey" alt="Modrinth"></a> <a href="https://discord.com/invite/AShKd5XrTu"><img src="https://img.shields.io/discord/1209063880790376468?style=for-the-badge&amp;logo=discord&amp;label=discord&amp;labelColor=black&amp;color=grey" alt="Discord"></a> <a href="https://ko-fi.com/fichteee"><img src="https://img.shields.io/badge/donations-black?style=for-the-badge&amp;logo=kofi&amp;labelColor=black&amp;color=grey" alt="Ko-fi"></a> <a href="https://github.com/ProfessorFichte/No-Sword-Magic"><img src="https://img.shields.io/badge/github-black?style=for-the-badge&amp;logo=github&amp;labelColor=black&amp;color=grey" alt="GitHub"></a>
</div>

---

## 📂 Installation

### Required Mods

<table>
<thead><tr><th>Mod</th><th>Download</th></tr></thead>
<tbody>
<tr><td><b>Spell Engine</b> </td><td><a href="https://www.curseforge.com/minecraft/mc-mods/spell-engine"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/spell-engine"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
<tr><td><b>Fabric API</b> (Fabric only)</td><td><a href="https://www.curseforge.com/minecraft/mc-mods/fabric-api"><img src="https://img.shields.io/badge/-CurseForge-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="CurseForge"></a> <a href="https://modrinth.com/mod/fabric-api"><img src="https://img.shields.io/badge/-Modrinth-00AF5C?style=flat-square&logo=modrinth&logoColor=white" alt="Modrinth"></a></td></tr>
</tbody></table>

---

## 🕹️ Features

No Sword Magic is a small Minecraft mod for 1.21.1 that lets modpack creators decide which [Spell Engine](https://modrinth.com/mod/spell-engine) spells need which weapon or held item.

### How it works

Restrictions are rule files in a datapack. A spell that matches a rule can only be cast while one of the rule's items is held. A weapon's own built-in skills are never blocked.

Spells that aren't in any rule just follow Spell Engine's own casting restrictions, also spells from other mods.

### Tooltips

Weapons show what they can cast, and spells show what you need to hold. The line is gray while you hold a fitting item and red if you don't.

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/No-Sword-Magic/1.21.1/.media/images/item_tooltip_requirement.png" alt="Arcane Wand tooltip with the line Allows Magic Spell Casting">
</div>

<div align="center" style="text-align:center">
<img src="https://raw.githubusercontent.com/ProfessorFichte/No-Sword-Magic/1.21.1/.media/images/spell_tooltip_requirement.png" alt="Spell tooltip with the line Requires Archery Weapon">
</div>

### Included rules

- **Magic** - spells from Wizards and Elemental Wizards, like Fire Meteor, need a staff, wand, spell blade or spell scythe
- **Melee** - skills like Mutilate, Mortal Strike, Bloody Strike and Whirl need a sword, axe, dagger, sickle, spear, double axe or glaive. Witcher swords count as melee and magic weapons.
- **Martial** - Forcemaster spells need knuckles, and knuckles don't count as melee weapon
- **Archery** - archery spells need a bow or crossbow
- **Instrument** - Crescendo, Warden's Paean, Army's Paeon and Magical Ballad from the Bards mod need a lute, a lyre or a harp crossbow

Everything else isn't touched, like Shadow Step, Vanish, the Witcher signs or Paladin spells.

### Change or turn off the included rules

<details>
<summary><b>Show details</b></summary>

**Turn everything off:** set `enabled` to `false` in `config/nsm_se/config.json` and restart the game or server. On a server only the server's setting counts.

**Turn off or change single rules:** use a datapack. A file at the same path replaces the whole rule:

```
data/nsm_se/nsm_se/restriction/magic.json
data/nsm_se/nsm_se/restriction/melee.json
data/nsm_se/nsm_se/restriction/martial.json
data/nsm_se/nsm_se/restriction/archery.json
data/nsm_se/nsm_se/restriction/instrument.json
```

- **Turn a rule off** - the file only contains `{}`
- **Change a rule** - copy the original file out of the mod jar and edit it. Nothing is merged, so everything you leave out is gone.
- **Take a single spell out of a rule** - copy the file and delete the spell from `spells`, or add it to `exclude_spells`

Run `/reload` afterwards.

If swords should cast everything, turn off `magic`.

You can also allow more without touching an included rule. This new file lets swords cast Fire Slash, and staves still work:

`data/my_pack/nsm_se/restriction/sword_fire_slash.json`

```json
{
  "group": "melee",
  "spells": ["wizards:fire_slash"],
  "items": ["#minecraft:swords"],
  "exclusive": true
}
```

This needs the default `spell_match_mode`, `ANY`.

</details>

### Several rules, exclusive weapons and spells for every class

<details>
<summary><b>Show details</b></summary>

- If a spell matches several rules, holding the item for any one of them is enough. Set `spell_match_mode` to `ALL` in the config if every rule should be needed.
- While you hold a weapon from an exclusive rule, spells from other rules are blocked, unless you also hold the item for another exclusive rule they are in. Spells without any rule are not affected.
- Spells with `"secondary_archetype": "ANY"`, like Entangling Roots, are made for every class. They ignore tag, school and archetype rules as well as exclusive weapons, so they work with whatever you are holding.

</details>

---

## For Developers

### Rule files

<details>
<summary><b>Show details</b></summary>

```
data/NAMESPACE/nsm_se/restriction/NAME.json
```

```json
{
  "group": "magic",
  "spells": ["wizards:fire_meteor", "#my_pack:frost_spells"],
  "schools": ["spell_power:arcane"],
  "archetypes": ["magic"],
  "exclude_spells": ["wizards:fire_breath"],
  "items": ["#rpg_series:weapon_type/damage_staff", "mymod:crystal_sword"],
  "exclude_items": ["mymod:wooden_staff"],
  "hand": "either",
  "exclusive": false,
  "requires_item": true
}
```

Every field is optional.

<table>
<thead><tr><th>Field</th><th>What it does</th></tr></thead>
<tbody>
<tr><td><code>spells</code></td><td>Spell ids or <code>#spell tags</code> this rule applies to. Spells with the secondary archetype <code>ANY</code> have to be listed by id</td></tr>
<tr><td><code>schools</code></td><td>Spell Power schools, e.g. <code>spell_power:fire</code></td></tr>
<tr><td><code>archetypes</code></td><td><code>magic</code>, <code>melee</code> or <code>archery</code></td></tr>
<tr><td><code>exclude_spells</code></td><td>Spells taken out again, even if they match above</td></tr>
<tr><td><code>items</code></td><td>Item ids or <code>#item tags</code> that satisfy the rule</td></tr>
<tr><td><code>main_hand_items</code></td><td>Item ids or <code>#item tags</code> that have to be in the main hand</td></tr>
<tr><td><code>off_hand_items</code></td><td>Item ids or <code>#item tags</code> that have to be in the off hand</td></tr>
<tr><td><code>exclude_items</code></td><td>Items taken out again, even if they match above</td></tr>
<tr><td><code>hand</code></td><td>Where the item from <code>items</code> has to be: <code>main_hand</code>, <code>off_hand</code>, <code>either</code> (default) or <code>both</code></td></tr>
<tr><td><code>exclusive</code></td><td>If true, holding one of these items blocks spells that are only in other rules. Spells without any rule are not affected</td></tr>
<tr><td><code>requires_item</code></td><td>Default true. If false, the rule's spells don't need the item, the rule only locks the item (use with <code>exclusive</code>)</td></tr>
<tr><td><code>group</code></td><td>A name for the tooltip and messages, like <code>magic</code>, <code>martial</code> or <code>melee</code></td></tr>
</tbody>
</table>

If a spell needs a different item in each hand, use `main_hand_items` and `off_hand_items` instead of `items`. This one needs a sword in the main hand and a shield in the off hand:

```json
{
  "group": "sword_and_shield",
  "spells": ["my_pack:shield_bash"],
  "main_hand_items": ["#minecraft:swords"],
  "off_hand_items": ["minecraft:shield"]
}
```

You can also use only one of the two lists. If you add `items` as well, that list has to match too.

A new group needs a translation `group.nsm_se.GROUP`, otherwise the group id is shown. The spell tooltip says "Requires GROUP Weapon" by default. If that doesn't fit, add `weapon.nsm_se.GROUP` with the full name, for example "Instrument".

</details>

### Config

<details>
<summary><b>Show details</b></summary>

`config/nsm_se/config.json`

<table>
<thead><tr><th>Option</th><th>Default</th><th>What it does</th></tr></thead>
<tbody>
<tr><td><code>enabled</code></td><td>true</td><td>Turns all restrictions on or off</td></tr>
<tr><td><code>hide_restricted_spells</code></td><td>true</td><td>Hide blocked spells from the spell bar. If false they stay visible and a cast shows why it's blocked</td></tr>
<tr><td><code>spell_match_mode</code></td><td>ANY</td><td><code>ANY</code>: one matching rule is enough, <code>ALL</code>: every rule is needed</td></tr>
<tr><td><code>legacy_tag_pairs</code></td><td>true</td><td>Keep the old <code>nsm_se</code> spell tag + item tag pairs working</td></tr>
<tr><td><code>creative_bypass</code></td><td>false</td><td>Creative players ignore all restrictions</td></tr>
<tr><td><code>allow_built_in_weapon_spells</code></td><td>true</td><td>A weapon's own built-in skills are never blocked</td></tr>
<tr><td><code>replace_access_tooltip</code></td><td>true</td><td>Replace the "Allows spell casting" line (client)</td></tr>
<tr><td><code>access_tooltip_source</code></td><td>EXCLUSIVE_RULES</td><td><code>EXCLUSIVE_RULES</code> or <code>ALL_RULES</code>: which rules give a weapon its tooltip group (client)</td></tr>
<tr><td><code>show_requirement_tooltip</code></td><td>true</td><td>Show the "Requires ..." line in spell tooltips (client)</td></tr>
</tbody>
</table>

The config is read when the game starts, `/reload` only reloads the rule files. The server's settings are sent to players when they join, only the three tooltip options are read from each player's own file.

</details>

---

## 🙌 Credits

<details>
<summary><b>Show credits</b></summary>

<table>
<thead><tr><th>Who</th><th>Contribution</th></tr></thead>
<tbody>
<tr><td>Daedelus</td><td>Created the amazing Spell Engine API!</td></tr>
</tbody></table>

</details>

---

<div align="center" style="text-align:center">
<h3>Check out my other RPG-themed mods!</h3>
<!-- BANNERS:own -->
<table>
<tbody>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/additional-rpg-jewelry"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/additional_jewelry_banner_275x220.png" alt="Additional RPG Jewelry"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/archers-expansion"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/archers_expansion_banner_275x220.png" alt="Archers Expansion"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/bard-more-rpg-classes"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/bard_banner_275x220.png" alt="Bard"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/berserker-rpg-class"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/berserker_banner_275x220.png" alt="Berserker"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/elemental-wizards-rpg"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/elemental_wizards_banner_275x220.png" alt="Elemental Wizards"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/forcemaster-rpg-class"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/forcemaster_banner_275x220.png" alt="Forcemaster"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/loot-n-explore"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/loot_n_explore_banner_275x220.png" alt="Loot &amp; Explore"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/witcher-rpg-class"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/witcher_banner_275x220.png" alt="Witcher"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/more-rpg-classes-skill-tree"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/mrpgc_skilltree_banner_275x220.png" alt="MRPGC Skill Tree Add-On"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/more-relics-rpg"><img src="https://raw.githubusercontent.com/ProfessorFichte/More-RPG-Library/1.21.1/.media/small_banners/more_relics_banner_275x220.png" alt="More Relics"></a></td></tr>
</tbody>
</table>
<!-- /BANNERS:own -->
</div>

<div align="center" style="text-align:center">
<h3>Discover more of the RPG Series by Daedelus</h3>
<!-- BANNERS:series -->
<table>
<tbody>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/archers"><img src="https://media.forgecdn.net/attachments/755/169/archers_full_275.png" alt="Archers"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/paladins-and-priests"><img src="https://media.forgecdn.net/attachments/755/170/paladins_full_275.png" alt="Paladins"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/wizards"><img src="https://media.forgecdn.net/attachments/755/171/wizards_full_275.png" alt="Wizards"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/rogues-and-warriors"><img src="https://media.forgecdn.net/attachments/899/332/rogues_full_bg_275.png" alt="Rogues"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/jewelry"><img src="https://media.forgecdn.net/attachments/760/387/jewelry_full_275.png" alt="Jewelry"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/relics-rpg"><img src="https://media.forgecdn.net/attachments/1103/296/relics_275-png.png" alt="Relics"></a></td></tr>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/arsenal-rpg-series"><img src="https://media.forgecdn.net/attachments/1103/295/arsenal_full_275-png.png" alt="Arsenal"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/armory-rpg-series"><img src="https://media.forgecdn.net/attachments/1311/866/armory_275-png.png" alt="Armory"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/skill-tree"><img src="https://media.forgecdn.net/attachments/1311/865/skilltree_275-png.png" alt="Skill Tree"></a></td></tr>
</tbody>
</table>
<!-- /BANNERS:series -->
</div>

<div align="center" style="text-align:center">
<h3>More RPG content by other Spell Engine devs</h3>
<!-- BANNERS:others -->
<table>
<tbody>
<tr><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/anarchy-rpg"><img src="https://media.forgecdn.net/attachments/1358/177/anarchy-png.png" alt="Anarchy"></a></td><td align="center" style="text-align:center"><a href="https://www.curseforge.com/minecraft/mc-mods/mercenaries-and-artificers"><img src="https://media.forgecdn.net/attachments/1346/857/merc_275-png.png" alt="Mercenaries and Artificers"></a></td><td align="center" style="text-align:center"><a href="https://modrinth.com/mod/death-knights"><img src="https://media.forgecdn.net/attachments/953/998/death_knights_275_2.png" alt="Death Knights"></a></td></tr>
</tbody>
</table>
<!-- /BANNERS:others -->
</div>

---

<div align="center" style="text-align:center">
<p>Questions, bugs or ideas? Join the <a href="https://discord.com/invite/AShKd5XrTu">Discord</a> or open an issue on <a href="https://github.com/ProfessorFichte/No-Sword-Magic/issues">GitHub</a>.</p>
</div>
