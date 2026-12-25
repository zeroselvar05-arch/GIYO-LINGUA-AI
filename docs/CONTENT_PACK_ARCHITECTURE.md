# GIYO Content Pack Architecture

## Objective

Move GIYO from opaque bundled datasets toward versioned, inspectable, offline-capable content packs without breaking the existing app or weakening license compliance.

## Boundaries

- **Application:** Kotlin/Compose screens, repositories, learning logic, database migrations, pack manager, and attribution UI.
- **Original content:** lessons and exercises authored by GIYO with explicit ownership and review records.
- **Third-party packs:** independently versioned data with source-specific license and attribution metadata.
- **Optional intelligence assets:** speech and language models, each with its own runtime/model license review and device benchmark.

A runtime/library license does not grant rights to its dictionary, model weights, voice, or training data.

## Manifest contract

The initial contract is `docs/content-packs/manifest.schema.json`. Every pack must declare:
- stable `packId` and semantic `packVersion`;
- language and content type;
- upstream source URL, version/release, optional commit, and retrieval date;
- license identifier, license URL, exact attribution, ShareAlike flag, and redistribution status;
- delivery mode and offline availability;
- SHA-256 checksum;
- optional quality metrics and validation notes.

The example manifest is deliberately marked blocked and contains placeholders. It is not a distributable pack.

## Pack lifecycle

`discovered → provenance-reviewed → normalized → quality-validated → approved → installed → superseded/rolled-back`

A pack cannot advance to approved unless:
1. source and exact version are reproducible;
2. license evidence supports the intended distribution mode;
3. required attribution and modification notices are present;
4. schema and content validation pass;
5. checksum is verified;
6. a rollback target exists.

## Storage and offline behaviour

- Keep the current bundled TSV loaders working during migration.
- Store optional packs under app-private storage, never executable code locations.
- Use atomic install: download to a temporary file, verify checksum and manifest, validate records, then rename into the active pack directory.
- Keep the last known-good version until the new pack passes validation.
- Core lessons and already-installed packs remain available offline.
- No background downloads. Pack downloads are explicit user actions.
- Never fetch remote content merely to render an ordinary lesson.

## Canonical data model direction

Use typed records with stable IDs rather than positional TSV columns:
- Vocabulary: surface form, reading, romanization (optional), meaning, language, level, tags, examples.
- Kanji: character, readings, meanings, grade/JLPT metadata, stroke metadata only when sourced.
- Grammar: pattern, explanation, language, level, examples, prerequisites.
- Example sentence: source text, translation, reading, difficulty, audio reference only when separately licensed.
- Dictionary entry: headword, reading, part of speech, senses, tags, source entry ID.

Do not normalize or combine third-party records until their license terms and attribution requirements are recorded. Preserve original source IDs and provenance per record or per source-homogeneous pack.

## Immediate implementation sequence

1. Inventory current runtime readers and all content-bearing Kotlin files.
2. Complete source/license provenance for every existing collection.
3. Select clean, explicitly licensed replacements where needed (for example, EDRDG JMdict/KANJIDIC or OpenJLPT after exact release review).
4. Add a pack parser/validator and tests while retaining legacy asset support.
5. Add pack installation, integrity checks, and rollback.
6. Add in-app Sources & Licenses and content update controls.
7. Migrate screens one data family at a time only after parity tests pass.

## Explicit non-goals for this change

- No unverified dataset download or import.
- No deletion of current content.
- No runtime loader changes before schema and source mappings are tested.
- No claim that a legal audit is complete.
- No claim that an Android build has passed unless a workflow result proves it.
