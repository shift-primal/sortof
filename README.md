# Sortof

A RuneLite plugin that sorts **the bank you already have** into a clean layout, then walks you through it one drag at a time.

- **No bank fillers.** The layout is built from what you own, packed tight. Placeholders can be released (default) or kept.
- **Rules, not templates.** Pick a preset, tweak rules, press **Sort**.
- **Step-by-step guide.** The item to drag is highlighted cyan, the drop target green, with a progress bar. It re-plans after every change, so wrong drags or deposits mid-sort don't break anything.
- **Minimal drags.** Insert mode keeps the longest already-ordered run in place; swap mode is supported too.
- **Fuzzy variants.** Doses, charges, degraded, (i), (or), (t)… all count as one item and sit together, best first.

Plugins can't move items (Jagex rules), so Sortof only shows you what to drag.

## Presets

| Preset | Layout |
|---|---|
| Classic (default) | ∞ money, teleports, flex (capes, pets) · 1 combat (one column per set, best first) · 2 supplies · 3 skilling · 4 cosmetics & clues · 5 currencies & quest · 6 loot · 7 misc |
| Categories | melee, ranged, magic, supplies, teleports, tools, resources, utility & quest, clues & cosmetics |
| Combat styles | a column-per-set tab per style, then supplies, skilling, other |
| Skiller | outfits, ores & bars, logs, herblore & farming, other resources, supplies, everything else |

## Rules

Layouts are JSON (see `src/main/resources/com/sortof/presets`). Each tab has rules; an item matches a rule when its name matches one of `match` (globs, variant-aware), its category is in `category`, and nothing in `exclude` matches. Rules with `match` are checked before category-only rules.

Sort keys, applied in order: `set`, `tier`, `slot`, `style`, `value`, `price`, `name`, `quantity`, `category`, `manual`. A tab with `"flow": "columns"` reads top-to-bottom.

Categories: `COINS TELEPORT PET FLEX_CAPE GEAR_MELEE GEAR_RANGED GEAR_MAGIC AMMO GEAR_UTILITY RUNE POTION FOOD TOOL SKILLING_OUTFIT RESOURCE COSMETIC CLUE CURRENCY QUEST LOOT JUNK`.

## Development

```
./gradlew build            # full plugin build (needs repo.runelite.net)
./gradlew test -PcoreOnly  # core logic only, no RuneLite dependency
./gradlew run              # launch RuneLite with the plugin (developer mode)
```

`com.sortof.core` is pure Java (layout engine, categorizer, move planner) and is unit tested, including a bank simulator that checks the planner always converges. `com.sortof.plugin` is the RuneLite glue.

## Roadmap

- Ghost preview drawn directly over the bank (the side panel already shows an icon preview)
- Web editor served by the plugin on localhost, with import/export string fallback
