# GIYO Resource Discovery & Integration Register

Status: **Research baseline created — resources are candidates, not yet imported into the Android app.**

Research date: 2026-12-25  
Repository: `zeroselvar05-arch/GIYO-LINGUA-AI`  
Research method: Firecrawl searches and direct source-page inspection, followed by a check of the current GIYO repository.

## 1. Executive decision

GIYO should become a modular language-learning platform, not a thin wrapper around a dictionary or an AI chat screen.

Keep the current Kotlin + Jetpack Compose Android application as the product shell, but separate the platform into:

1. **Learning Core** — placement, curriculum, lessons, activities, assessment and progress.
2. **Content Packs** — versioned, language-specific offline vocabulary, grammar, readings, examples and audio metadata.
3. **Language Intelligence** — tokenization, morphology, dictionary lookup, pronunciation metadata and text analysis.
4. **Speech** — offline speech recognition, playback, recording and feedback.
5. **Memory Engine** — spaced-repetition scheduling and mastery tracking.
6. **Tutor Layer** — optional AI explanations, conversation practice and feedback; never required for core lessons.
7. **Sync & Updates** — explicit, user-controlled content/model downloads and safe update manifests.

**Important architectural rule:** Room/local storage remains the source of truth for learning state. Network services may deliver signed/versioned content packs, but lessons and reviews must not depend on a live API.

## 2. Highest-value resources

### A. English and Japanese curriculum data

| Resource | What it provides | License / constraints | GIYO decision |
|---|---|---|---|
| [CEFR-J English profiles](https://github.com/openlanguageprofiles/olp-en-cefrj) | English vocabulary profile and grammar items tagged by CEFR-J levels; useful for building a level-aware syllabus | The repository states the CEFR-J vocabulary and grammar profiles may be used for research and commercial purposes at no charge with proper citation. Octanove C1/C2 list is CC BY-SA 4.0. | **Adopt as a curriculum reference after data validation.** Do not treat the grammar file as complete; its own README says it is only partially translated. |
| [OpenJLPT](https://github.com/evanclan/OpenJLPT) | Approximately 7,800 Japanese words, 2,400 kanji and 526 grammar points across JLPT N5–N1; JSON/CSV/SQLite and stable IDs | CC BY-SA 4.0. Cross-checks against JMdict; preserve attribution and ShareAlike terms for adapted/redistributed data. | **Strong candidate for Japanese curriculum packs.** Validate item quality, duplicates, source provenance and examples before shipping. |
| [JMdict / EDRDG](https://www.edrdg.org/edrdg/licence.html) | Japanese-English lexical database; readings, senses and related dictionary data | CC BY-SA 4.0. Attribution and source/licence links are required in app documentation/About or Sources. EDRDG also requires a procedure for regular data updates. | **Adopt as the Japanese dictionary foundation**, with a dedicated Sources screen and update manifest. Keep the dictionary data pack separately licensed. |
| [KANJIDIC / KANJIDIC2](https://www.edrdg.org/wiki/index.php/KANJIDIC_Project) | Kanji readings and character information | Covered by EDRDG licence statement; CC BY-SA 4.0, with specific conditions in the source documentation. | **Adopt after field-level audit** and attribution implementation. |
| [Tatoeba downloads](https://tatoeba.org/en/downloads) | Large sentence collection and translation links; useful for contextual examples and reading practice | Text exports are CC BY 2.0 FR; some sentences are CC0. Audio licences are selected by each contributor and must be checked per file. | **Use text only in the first content pipeline**, preserving sentence IDs, authorship/attribution metadata and licence. Do not assume all audio is reusable. |
| [Open English WordNet](https://github.com/globalwordnet/english-wordnet) | English lexical relationships, synonym sets, definitions and semantic relations | Exact licence file still needs confirmation before redistribution. | **Research-only until the licence is verified.** |
| [wordfreq](https://github.com/rspeer/wordfreq) | Frequency estimates across 40+ languages, useful for ordering vocabulary by usefulness | Code is Apache-2.0; included data has additional CC BY-SA and source-specific terms. | **Use as a ranking signal only after provenance/redistribution review.** Never label the whole data bundle Apache-2.0. |
| [CMU Pronouncing Dictionary](https://github.com/cmusphinx/cmudict) | North American English pronunciation entries in ARPABET; a base for phoneme-aware practice | BSD-style licence; include the upstream notice and verify the exact version/licence file at import time. | **Candidate for English phoneme/IPA conversion and pronunciation hints.** Not a pronunciation score by itself. |

### B. Speech recognition and pronunciation

| Resource | Verified capability | Licence / constraints | GIYO decision |
|---|---|---|---|
| [Vosk API](https://github.com/alphacep/vosk-api) and [model catalogue](https://alphacephei.com/vosk/models) | Offline ASR, Android/Java support, streaming recognition; small English model is about 40 MB and small Japanese model about 48 MB. The catalogue marks these models Apache-2.0. | Check API and each model licence independently; model size is not the same as runtime memory. Vosk documentation describes small models as mobile-oriented and typically around 300 MB runtime memory. | **Best first implementation candidate** for offline speech-to-text on Android. Download language models on demand; do not bundle both by default. |
| [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) | Apache-2.0 engine with Android support and Kotlin/Java examples; its model catalogue includes English and Japanese ASR options and offline TTS model families. | Runtime is Apache-2.0; every model and voice has its own terms and must be checked separately. | **Second engine to benchmark** against Vosk, especially for TTS and streaming options. |
| [whisper.cpp](https://github.com/ggml-org/whisper.cpp) | MIT C/C++ Whisper runtime with Android example, quantization and on-device inference support. | Runtime MIT does not automatically settle the licence of every downloaded model or third-party asset. Model size and device performance must be benchmarked. | **Optional higher-quality transcription experiment**, not the default low-resource engine. |
| [Common Voice Japanese 28.0](https://mozilladatacollective.com/datasets/cmxnwzlnc00ft07o0gn7dcb60) | 600,008 Japanese clips; 744.87 hours total, with 379.26 hours validated; intended for ASR training/evaluation and computer-aided language learning. | CC0-1.0, but the dataset page explicitly forbids re-hosting/re-sharing the dataset and forbids speaker identification or voice cloning. Current page lists 14.72 GB. | **Do not bundle or mirror it.** It may be used only through the dataset's stated permitted research/training/evaluation uses and restrictions. |
| [Google Mecari](https://github.com/google/mecari) | C++20 CPU Japanese pronunciation and Tokyo-standard pitch-accent predictor; model files are Apache-2.0. | Training data is not open-source; model licence does not make training data open. Requires a suitable lexicon/lattice integration. | **Advanced Japanese pronunciation feature candidate**, after the first speech loop works. |
| [Hanabi pitch-accent data](https://github.com/claudacate/hanabi-pitch-data) | TSV with 174,287 Japanese word/readings/accent entries. | CC BY-SA 4.0; credit Kanjium, state changes and keep redistributed adaptations under compatible ShareAlike terms. | **High-value Japanese pitch-accent content pack**, subject to integration and attribution. |

**Pronunciation-quality warning:** speech-to-text matching is not the same as a phoneme-level pronunciation assessment. A transcript match can power beginner practice feedback, but GIYO must not claim to measure accent or phoneme accuracy until a dedicated alignment/scoring method has been validated.

### C. Japanese text processing

- [Kuromoji](https://github.com/atilika/kuromoji) — Apache-2.0 Java morphological analyzer. Provides segmentation, part-of-speech tagging, lemmatization and readings. Its bundled dictionary data has third-party notices; audit the selected dictionary module, not only the library licence.
- [Sudachi](https://github.com/worksapplications/sudachi) — Apache-2.0 Japanese morphological analyzer for segmentation, POS tagging and normalization. System dictionaries are separate assets; pin a stable version and audit dictionary terms before distribution.

**Decision:** prototype Kuromoji first because it is Java-based and straightforward to evaluate inside the Android/JVM stack. Compare Sudachi only if its segmentation quality materially improves learner-facing lookups.

### D. Spaced repetition and learning systems

- [FSRS Rust implementation](https://github.com/open-spaced-repetition/fsrs-rs) — BSD 3-Clause implementation with scheduling, memory-state and optimizer APIs. Suitable as the reference implementation for a modern review scheduler. A Kotlin/JNI integration or a carefully tested Kotlin port is needed; do not add Rust complexity without a build and performance test.
- [AnkiDroid](https://github.com/ankidroid/Anki-Android) — mature Android reference for card review, statistics, import/export, TTS integration and FSRS-based scheduling. Study UX and data patterns; do not copy GPL-licensed code into the MIT GIYO core without making an explicit licence decision.
- [Learning with Texts](https://github.com/HugoFara/learning-with-texts) — reading-first language-learning system with vocabulary enrichment and review; repository states Unlicense. Useful for interaction concepts and importable reading workflows.
- [LinguaCafe](https://github.com/simjanos-dev/LinguaCafe) — self-hosted reading and vocabulary acquisition system supporting English and Japanese among many languages. It uses a GPL-3.0 codebase and dependencies with mixed licences; **use as a product/UX reference, not as code to merge into the MIT Android app** unless relicensing and dependency obligations are deliberately accepted.

## 3. Runtime and architecture references

- [Android offline-first architecture](https://developer.android.com/topic/architecture/data-layer/offline-first): local data is the canonical source of truth; repositories reconcile local and network sources; UI/domain layers should not call the network directly. This matches GIYO's offline-first product requirement.
- [llama.cpp](https://github.com/ggml-org/llama.cpp): MIT local LLM inference runtime with Android support paths. Model weights retain their own licences and hardware requirements. Keep the AI tutor optional and model-downloadable; do not make it a startup dependency.
- [MediaPipe LLM Inference](https://developers.google.com/mediapipe/solutions/genai/llm_inference/android): Android on-device LLM option, but Google's current guidance marks the Android API experimental/research-oriented and the Java API is being superseded by LiteRT-LM. Do not lock GIYO to a deprecated API.
- [Yale language-learning OER](https://cls.yale.edu/oer) and [LINCS ESL OER](https://lincs.ed.gov/federal-initiatives/esl-pro/oer-for-el-instruction): discovery catalogues for instructor-created content. Every individual lesson/resource still needs its own licence and attribution review before import.

## 4. Existing GIYO repository findings

Verified against the current `main` branch:

- The repository is public, MIT-licensed for its application code, and the current app uses Kotlin + Jetpack Compose.
- The app module currently declares `namespace/applicationId = com.nexo.kotoba`, `compileSdk = 34`, `targetSdk = 34`, `minSdk = 26`, Java/Kotlin target 17, and Compose BOM 2024.09.00. These are baseline facts to review during the next compatibility pass, not a claim that the project fails to build.
- The current app has Android TextToSpeech integration according to README. Offline voice availability depends on the speech engine and installed language packs; GIYO must not silently fall back to network TTS.
- Existing assets include `ja_en.tsv` (~15.8 MB), `gloss_ar.tsv`, `gloss_ja.tsv`, multiple other gloss tables, `kanji.tsv` and `verbs.tsv`. Their exact upstream provenance and licence are not yet established by the current content audit.
- The existing `docs/CONTENT_LICENSE_AUDIT.md` already flags Oxford 5000, textbook-aligned Genki/Japanese From Zero material, dictionary/gloss tables, kanji/vocabulary data and media as unresolved. Keep these blocked until their exact sources and permissions are documented.

Repository references:
- [Current README](../README.md)
- [Current content licence audit](CONTENT_LICENSE_AUDIT.md)
- [Android app Gradle configuration](../app/build.gradle.kts)

## 5. Integration order — selected

### Priority 0: protect the product
1. Keep a clean baseline and preserve all existing content until its role and provenance are known.
2. Trace every bundled dataset to an exact upstream source, version, licence and required attribution.
3. Keep third-party data in separately versioned content packs with a machine-readable manifest.
4. Add a Sources & Licences screen and retain notices in the distributed APK.
5. Do not add large speech corpora or unreviewed model weights to the base APK.

### Priority 1: improve learning quality
1. Validate OpenJLPT and CEFR-J records; normalize them into GIYO's internal curriculum schema.
2. Add JMdict/KANJIDIC with the required EDRDG notices and update workflow.
3. Add Tatoeba sentence text with source IDs and licence metadata; initially omit audio.
4. Add the Japanese morphology adapter (Kuromoji prototype).
5. Replace or augment the current review scheduler with a tested FSRS implementation.

### Priority 2: speaking and listening
1. Add a speech-engine abstraction rather than coupling UI screens to Vosk.
2. Benchmark Vosk small English/Japanese models on a representative Android device.
3. Benchmark sherpa-onnx models for recognition and TTS; select models only after checking their individual licences.
4. Add pronunciation practice with transcript-based feedback first; reserve phoneme-level scoring for a validated later iteration.
5. Keep speech models optional and downloadable per language.

### Priority 3: tutor and advanced practice
1. Keep deterministic lessons and feedback available without AI.
2. Add optional local LLM support behind a capability check and explicit model download.
3. Add roleplay scenarios, reading immersion, listening comprehension, writing correction and learner-generated review cards.
4. Treat AI-generated explanations as assistive content; verify curriculum answers against structured learning data.

## 6. Do-not-import list

- Do not ship Common Voice datasets inside the APK or re-host them; the Japanese dataset page expressly prohibits re-hosting/re-sharing.
- Do not bundle Tatoeba audio until each contributor's audio licence is checked.
- Do not copy AnkiDroid or LinguaCafe code into the MIT application without a deliberate GPL compatibility/relicensing decision.
- Do not bundle Piper's current GPL-3.0 engine as a casual drop-in dependency. Revisit only if the project deliberately accepts GPL distribution obligations and each voice's model licence is cleared.
- Do not import textbook-derived Genki/Japanese From Zero content, Oxford wordlists, or inherited dictionaries solely because they already exist in the repository.
- Do not treat an engine licence as the licence for its models, dictionaries, voices or training datasets.

## 7. Import readiness checklist

A resource is not approved for production until its record contains:

- Canonical upstream URL and exact release/version or commit.
- Resource type, target language, fields and data format.
- Exact licence and a retained copy of the licence/notice.
- Attribution text and any ShareAlike or non-redistribution restrictions.
- SHA-256 checksum for the downloaded artifact.
- Data-quality checks: schema, duplicates, empty fields, malformed text, language tags and sample review.
- A documented update method and rollback version.
- A decision on whether the asset belongs in the base APK or an optional content/model download.

## 8. Current completion state

- Research catalogue: **created**.
- Source pages and key licence statements: **inspected**.
- Resource selection: **initially prioritized**.
- Binary resources imported into the app: **not yet done**.
- Runtime adapters implemented: **not yet done**.
- Build/device benchmarks: **not yet run**.

This register is an evidence-backed starting point for engineering work. It is not a legal opinion, and it does not claim that any unreviewed binary is safe to redistribute.


## 9. Additional findings — tutor runtime and content authoring

### On-device tutor runtime

- [LiteRT-LM](https://github.com/google-ai-edge/LiteRT-LM) now has a stable Kotlin API for Android and is described by Google as a production-ready on-device LLM runtime. It supports CPU/GPU/NPU backends and several model families. This is a stronger current candidate than the older experimental MediaPipe LLM Inference API.
- **Do not choose a model from flagship-device benchmarks alone.** Google's published Gemma-4-E2B example is 2.58 GB and benchmarked on newer flagship hardware. That is not an appropriate default for GIYO's lower-memory target phones. The runtime can be evaluated, but model selection must be based on quantized size, peak RAM, cold-start time, token speed, heat and battery on an actual supported device.
- [llama.cpp](https://github.com/ggml-org/llama.cpp) remains a useful alternative because it supports quantized GGUF models and Android paths. Compare it with LiteRT-LM using the same model/task/device before committing.
- **Decision:** add an AI runtime interface only after the core app and content packs are stable. Keep the AI tutor optional, user-triggered, and replaceable; never bind curriculum correctness to free-form LLM output.

### Speech synthesis models

The [sherpa-onnx TTS catalogue](https://k2-fsa.github.io/sherpa/onnx/tts/all/) lists English and Japanese model families, and the [pretrained model index](https://k2-fsa.github.io/sherpa/onnx/tts/pretrained_models/index.html) includes concrete voice options and Kotlin/Java integration paths. This makes sherpa-onnx more than an ASR fallback: it is a possible offline speech layer. However, each voice/model card must be checked individually for redistribution, commercial-use and attribution terms. The existing Android TextToSpeech path should remain the baseline fallback.

### Content authoring and interoperability

- [H5P](https://h5p.org/) provides reusable interactive activity types such as quizzes, interactive presentations and video questions. H5P states that much of its code is MIT-licensed, while some PHP-library code has GPL requirements; **content licences are separate from code licences**. H5P is better treated as an optional authoring/prototyping reference than embedded directly into the native Android app.
- [1EdTech QTI 3.0](https://www.1edtech.org/standards/qti/index) is a standard for exchanging assessment items, tests and results between authoring tools and learning systems. It supports more portable assessment banks and richer interaction types.
- **GIYO decision:** use a small, versioned, native JSON content schema as the canonical runtime format (lessons, prompts, answer keys, hints, media references, rubrics and source/licence metadata). Add import/export adapters for QTI where practical. This avoids coupling the Android runtime to H5P or a hosted LMS while preserving future interoperability.

### Learning outcomes framework

- The [Council of Europe CEFR Companion Volume (2020)](https://rm.coe.int/common-european-framework-of-reference-for-languages-learning-teaching/16809ea0d4) is the main reference for communicative outcomes. Its descriptor scales cover reception, production, interaction, mediation, vocabulary range, grammatical accuracy, phonological control, fluency and pragmatic competence.
- Use CEFR as an outcome/assessment framework for English, not as a claim that CEFR vocabulary lists alone form a complete course. For Japanese, map JLPT-aligned vocabulary/grammar to practical communicative tasks rather than treating JLPT levels as a full speaking/listening curriculum.
- Do not reproduce large portions of copyrighted framework text or third-party coursebooks. Write original GIYO explanations, tasks, dialogues and assessment prompts, and retain source citations for reference datasets.
