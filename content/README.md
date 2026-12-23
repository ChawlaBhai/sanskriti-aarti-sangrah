# The texts

One JSON file per text in `texts/`, plus gods, weekdays, festivals and tithi dates in `data/`. `tools/build.py` checks and packs them into the app at build time.

## Rules

1. **Nothing from memory.** A sacred text is copied from a real source, never retyped or filled in.
2. **Complete or not at all.** Every verse, with the opening and closing doha and the phalashruti where there is one.
3. **Two sources.** Texts are compared with a second source. If only one was found, `checked` says `one-source` and the app shows that to the reader.
4. **Free to share.** Traditional texts and authors who died long ago. No film songs or modern bhajans. Hindi and English meanings are written fresh.
5. **Differences are written down** in `notes`.

## Fields

| Field | Meaning |
|---|---|
| `kind` | aarti, chalisa, stotra, shloka, mantra, bhajan, namavali, katha, puja |
| `god`, `also` | whose text it is |
| `lang` | hi, awa, braj, sa, mr, gu, pa, raj. The Roman text is generated from this |
| `rank` | 1 almost every home knows it, 2 well known, 3 for devotees |
| `sections` | one stanza each: `type`, `lines`, `n`, `meaning`, `meaning_en`; puja steps have `title` and `do` |
| `sources`, `checked`, `notes` | where it came from and what differed |

Found a wrong word? Open an issue with the text's name, the line, and the book you compared it with.

Check your change: `python3 content/tools/check.py <id>`
