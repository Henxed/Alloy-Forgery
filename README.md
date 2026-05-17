# Alloy Forgery (NeoForge 1.21.1 Fork)

Native NeoForge fork of Alloy Forgery **3.0.7** for **Minecraft 1.21.1**.

This fork is based on upstream NeoForge 3.0.7 and backported to NeoForge 21.1.x without Sinytra Connector.

## Upstream Repository

Original project: [wisp-forest/alloy-forgery](https://github.com/wisp-forest/alloy-forgery)

## Scope

- Minecraft: `1.21.1`
- Loader: `NeoForge` (`21.1.x`)
- Mod version lineage: `3.0.7`
- Runtime dependency: `owo-lib` for NeoForge 1.21

## What Was Ported / Fixed

- Native backport from NeoForge 1.21.4 APIs to NeoForge 1.21.1 APIs.
- Restored alloy forge controller definition loading on NeoForge 1.21.1.
- Fixed controller block/item registration timing for 1.21.1 registry events.
- Fixed controller crafting recipe injection and 1.21.1 shaped-recipe key format.
- Fixed ingredient decoding compatibility for 1.21.1 recipe JSON formats.
- Added/updated JEI and EMI integration for Alloy Forge recipes.
- Added GUI fuel tooltip (`current / capacity`) in Alloy Forge screen.
- Updated creative tab buttons (single GitHub button for this fork).
- Added item model compatibility files for controller items on 1.21.1.

See full technical notes in [`PORTING_NOTES.md`](./PORTING_NOTES.md).

## Keeping Fork Updated (Upstream Sync)

This repository is prepared for regular upstream updates:

```bash
git remote -v
# origin   -> https://github.com/Henxed/Alloy-Forgery.git
# upstream -> https://github.com/wisp-forest/alloy-forgery.git

git fetch upstream
git checkout main
git merge upstream/main
# resolve conflicts (usually in common/neoforge ported files)
```

Recommended strategy:
- Keep 1.21.1-specific backport fixes isolated and documented in `PORTING_NOTES.md`.
- After each upstream merge, run `./gradlew :neoforge:build` on Java 21.

## Build

Use Java 21:

```bash
./gradlew :neoforge:build
```

Output jar:

`neoforge/build/libs/alloy-forgery-neoforge-3.0.7+1.21.1.jar`

## GitHub Actions

- `build.yml`: CI build on push/PR.
- `release.yml`: creates a GitHub Release on tag push and uploads NeoForge jars.

Release notes source:
- `RELEASE_NOTES.md` (EN + RU, editable before tagging).

## Russian README

Russian version: [`README.ru.md`](./README.ru.md)
