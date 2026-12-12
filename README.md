# GIYO LINGUA AI

**An Android-first English and Japanese learning app, built on the open-source Kotoba Studio codebase.**

GIYO LINGUA AI is being developed for learners who benefit from short, practical, low-pressure study sessions. The product direction is to make English and Japanese practice approachable through guided lessons, listening and speaking practice, practical dialogues, vocabulary, grammar, and spaced review.

## Product principles

- **Android first:** native Android app built with Kotlin and Jetpack Compose.
- **Offline-first learning:** core lessons, local learning data, dictionary lookup, and review should remain usable without an internet connection.
- **Optional connectivity:** network access is reserved for user-initiated tasks such as downloading an optional AI model or manually checking for an app update.
- **Optional on-device AI:** the learning experience must not require an AI model to be installed.
- **Short sessions:** lessons are intended to fit into a few minutes, with recommendations for what to practise next.
- **Learner choice:** the app can suggest the next activity while leaving the learner free to choose another lesson.
- **No paid service dependency:** the core learning path is not designed around subscriptions or a required cloud backend.

## Current inherited capabilities

The current codebase includes a number of existing learning systems from Kotoba Studio, including:

- English and Japanese learning content and grammar modules.
- Hiragana and katakana learning.
- Vocabulary, kanji-related content, phrase examples, and roleplay activities.
- A local dictionary and spaced-repetition review system.
- Progress, experience points, and daily learning goals.
- An optional on-device AI model integration.

These are inherited capabilities, not a claim that every lesson or dataset has completed quality, accuracy, or licensing review.

## Offline behaviour

- Core lesson and review flows are intended to work offline.
- Speech output uses Android TextToSpeech only. Offline voice availability depends on the speech engine and language packs installed on the device.
- The app does not silently fall back to network speech.
- Optional AI model downloads and manual update checks require a connection and are not required for ordinary lessons.

## Build a debug APK

Requirements: JDK 17 and Android SDK/Gradle dependencies.

```bash
./gradlew assembleDebug
```

APK output:

`app/build/outputs/apk/debug/app-debug.apk`

A GitHub Actions workflow builds this debug APK on pushes to `main` and on manual runs, then uploads it as a workflow artifact. It does not require signing secrets and does not publish a signed release.

## Licensing and attribution

The inherited repository code is distributed under the MIT License. The repository also contains bundled learning datasets and references to third-party educational materials. Their individual origins and redistribution terms must be reviewed before publishing or distributing a production APK. The MIT license for the code must not be treated as proof that every bundled dataset, word list, textbook-derived resource, image, or audio asset is MIT-licensed.

The original upstream project is [codegeasse1/kotoba-learn](https://github.com/codegeasse1/kotoba-learn). This repository is the GIYO development fork; changes are made here, not in the upstream repository.

## Development status

This is an active development fork, not a finished production release. Branding and the first offline-first build safeguards have been started. The next work items are a complete content-license audit, Arabic-first onboarding and interface review, learning-path refinement for English and Japanese, and repeatable Android build verification.
