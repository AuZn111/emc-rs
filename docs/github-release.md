# EMC × Refined Storage 3.6.2

**AI-created mod** — code, feature design, documentation and cover art were created and implemented by AI.

Blockless **ProjectE × Refined Storage** bridge for **Minecraft 1.20.1 / Forge**, with optional **Beyond Dimensions (超越维度)** network compatibility.

## Fixed in 3.6.2

- **JEI now sees the virtual EMC stock.** BD's JEI recipe transfer reads the raw client storage snapshot, so it previously reported materials as missing even when the BD terminal displayed an EMC-purchasable count.
- A client-side mixin appends the virtual EMC counts to the JEI transfer availability calculation. The `+` transfer and missing-ingredient highlights now match the terminal.
- JEI 15.74 + BD 0.7.30 client load verified; the mixin applies cleanly.

## Fixed in 3.6.1

- **Refined Storage is now optional.** The mod can load in a Beyond Dimensions-only modpack (ProjectE + Beyond Dimensions, no Refined Storage).
- RS-specific mixins, client events and action packets are registered only when Refined Storage is installed.
- Shared ProjectE EMC logic moved to an RS-free `EmcCore`.
- With Refined Storage installed, the RS and BD integrations both remain active.

### Verified in 3.6.1

- Dedicated server and dev client start with Beyond Dimensions 0.7.30 + ProjectE and **without** Refined Storage.
- BD functional test: locked inserts store normally; unlocked inserts auto-sell; extraction consumes 2 real iron + 1 EMC.
- With Refined Storage present, both `emc_rs.mixins.json` and `emc_rs_bd.mixins.json` apply.

## New in 3.6.0: Beyond Dimensions compatibility

- Beyond Dimensions remains **optional**; the mod loads and behaves normally without it.
- When BD is installed, its dimension network storage participates in the same EMC system:
  - Inserting eligible items into a BD network auto-converts them to the network owner's EMC.
  - Rules are shared with the RS side: transmutation-table progression gate, `sell` blacklist, NBT protection and no-EMC protection.
  - The BD terminal shows learned items' virtual EMC purchase counts; real BD stock is consumed first, and EMC covers the shortfall.
  - The BD network screen shows the current EMC balance; virtual counts refresh about once per second.
  - On first unlock of the transmutation-table gate, eligible existing BD network stock is settled once.
- BD network owner is the BD `DimensionsNet` owner; the owner must be online.
- New mixin config `emc_rs_bd.mixins.json` with a plugin that enables BD mixins only when BD is present.

### Verified

- Server test with BD 0.7.27:
  - Locked (no table): iron stored normally, knowledge recorded, EMC unchanged.
  - Unlocked: inserting iron auto-converted to EMC; extraction consumed 2 real iron + 1 EMC for a request of 3.
  - NBT enchanted sword was preserved and not auto-sold.
  - Catch-up converted 5 old iron to 1280 EMC once.
- BD 0.7.30 loads with the compatibility mixin applied; the mod also starts cleanly with BD absent.

## Existing behavior retained

- AI-created attribution in metadata/docs/cover.
- Blockless RS network EMC shop with automatic buy/sell and real-stock-first extraction.
- Live EMC balance, incremental quantity sync, buy/sell blacklists and NBT protection.
- Transmutation Table/Tablet progression gate and one-time catch-up settlement.
- Learning Bar opens the actual ProjectE Transmutation Table GUI; RS manual crafting auto-learns the output.
- No new block or item has to be crafted.

## Requirements

- Minecraft 1.20.1
- Forge 47.x
- ProjectE 1.20.1-PE1.0.1
- Refined Storage 1.12.4
- Java 17
- Optional: Beyond Dimensions 0.7.27+ (0.7.30 verified)

## Installation

Put `emc_rs-3.6.0.jar`, `refinedstorage-1.12.4.jar` and `ProjectE-1.20.1-PE1.0.1.jar` in `mods/`. Optionally add Beyond Dimensions. No new block or item has to be crafted.

## Notes

- The EMC shop is locked until the owner has obtained a Transmutation Table or Transmutation Tablet.
- Real EMC-less/NBT items still need a real RS (or BD) storage with free space.
- Single-player focused; one network uses one owner's ProjectE knowledge/EMC.
- Source: https://github.com/AuZn111/emc-rs
- License: MIT.

## Changes

- 3.6.0: optional Beyond Dimensions network compatibility (auto-sell, EMC-backed extraction, virtual terminal counts, EMC balance, catch-up).
- 3.5.1: Learning Bar opens the actual ProjectE Transmutation Table GUI.
- 3.5.0: learned-item panel (superseded), record cursor/filter items, RS crafting-terminal auto-learn.
- 3.4.0: one-time catch-up settlement of real network stock on first unlock.
- 3.3.0: Transmutation Table/Tablet progression gate.
- 3.2.2: NBT/enchantment protection; EMC-value check prevents consuming EMC-less items.
- 3.2.1: AI attribution in metadata/docs/cover.
- 3.2.0: virtual quantities sync incrementally; stable UUIDs.
- 3.1.0: live EMC balance label.
- 3.0.1: stopped rebuilding the cache on every EMC change.
- 3.0.0: blockless automatic EMC buy/sell network storage.
