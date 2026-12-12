# Content and Asset Licensing Audit

Status: **Open — required before a public production release**

The repository's top-level code license is MIT. That license alone does not establish redistribution rights for every bundled dataset or third-party educational resource.

## Review register

| Resource or content family | Current repository indication | Required action | Release status |
|---|---|---|---|
| Application source code | Root LICENSE identifies MIT | Preserve copyright and license notices; review dependency licenses | Review dependencies |
| Oxford 5000 word list | README describes it as the official Oxford 5000 list | Identify the exact source, terms, attribution requirements, and redistribution permission | Blocked pending verification |
| Genki vocabulary and grammar | README describes textbook-aligned content | Determine whether entries are original, independently authored, or derived from copyrighted textbook material | Blocked pending verification |
| Japanese From Zero vocabulary and grammar | README describes book-aligned content | Verify source and redistribution rights for each bundled item | Blocked pending verification |
| Japanese/English dictionary data (ja_en.tsv) | Bundled dataset in app assets | Identify upstream dataset, version, and license; retain required notices | Blocked pending verification |
| Translation/gloss tables (gloss_*.tsv, en_hi.tsv) | Bundled datasets in app assets | Identify each source and its license/attribution terms | Blocked pending verification |
| Kanji and vocabulary datasets | Bundled TSV and Kotlin data | Identify upstream sources and verify redistribution rights | Blocked pending verification |
| Screenshots, icons, and other media | Existing repository assets | Verify ownership and licenses individually | Pending inventory |
| Audio | Runtime Android TextToSpeech; no bundled audio verified in this pass | Confirm no unlicensed audio is added; document offline voice requirements | Pending device test |

## Rules for this audit

1. Do not infer that a dataset is MIT-licensed because the repository code is MIT-licensed.
2. Do not add or redistribute textbook scans, page images, recordings, or copied lesson text without clear permission.
3. Prefer original GIYO-authored lessons or datasets with explicit licenses that allow the intended redistribution.
4. Record the source URL, exact license, version/date, attribution text, and any restrictions for every retained dataset.
5. If permission cannot be established, replace the material before publishing a production APK.

## Scope of the current development work

This audit does not make a legal determination about any dataset. It records the items that must be traced and verified. The inherited source files are preserved while the review is pending; no claim is made that all bundled content is cleared for redistribution.