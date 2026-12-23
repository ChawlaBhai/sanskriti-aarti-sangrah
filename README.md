<div align="center">
<img src="app/src/main/res/drawable-nodpi/sym_diya.webp" width="110" alt="">

# संस्कृति · Sanskriti

**The whole aarti sangrah in one phone. Big letters, no ads, no internet.**

![Home, library, a god's page and the calendar](docs/home.webp)
</div>

## Made for my Dadi

Every morning I saw my Dadi squinting at old, torn prayer books. She would look for her aartis on YouTube and get stuck on the ads. The apps were too complicated, or asked for permissions they had no need for.

So I made her this one. Every choice has one test: can Dadi do it alone?

## What is inside

**789 texts**, all on the phone.

| | |
|---|---|
| आरती | 72 |
| चालीसा | 38 |
| स्तोत्र | 179, with Lingashtakam, Shiv Tandav, Vishnu Sahasranama and the full Durga Saptashati |
| मंत्र, श्लोक | 253 |
| भजन | 154, by Meera, Surdas, Kabir, Tulsidas, Tukaram and others |
| पूजा विधि | 28, step by step |
| व्रत कथा | 49, with every Ekadashi |
| 108 नाम | 16 |
| श्रीमद्भगवद्गीता | all 18 chapters (counted in the stotras) |

## How it works

- **Home knows the day.** Tuesday opens with Hanumanji, and his aarti, chalisa and mantra are one tap away. On Diwali it is Lakshmiji.
- **My daily path.** Keep what you read every day in one list and tick it off.
- **Made for reading.** Letters go bigger with one tap, the page can look like paper, it can scroll by itself or read aloud, and the volume keys turn the page.
- **Tithi, vrat and festivals,** worked out on the phone for Delhi sunrise.
- **Jaap mala** with 108 beads. Tap anywhere, a bell rings at the end.
- **Search any way you type:** हनुमान चालीसा, hanuman chalisa or hanumaan chaleesa.
- **Hindi or English,** with an English-letters line for those who can't read Devanagari.

![Reading page, paper page, jaap mala and a puja](docs/read.webp)

## Nine widgets

![Widgets](docs/widgets.webp)

## Privacy

The app does not ask for internet permission, so nothing can leave the phone. No ads, no login, no tracking.

## About the texts

Each text comes from a real source and is compared with a second one where I could find it. If only one source was found, the app says so on that page. Film songs and modern bhajans are left out because they belong to their writers. Dates can differ by a day between cities and traditions, so check with your pandit for a big vrat.

Found a wrong word? Please [open an issue](https://github.com/ChawlaBhai/sanskriti-aarti-sangrah/issues) with the line and the book. How the texts are kept: [content/README.md](content/README.md).

## Build

Kotlin, Jetpack Compose and Glance. JDK 17, Android SDK 35, Python 3. Keep the project in a folder without `:` in its path.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

The gods' symbols are modelled in Blender with [`art/symbols.py`](art/symbols.py). The first version, made with React, is on the `classic-v1` branch.

## Credits

Sundarkand text from [DharmicData](https://github.com/bhavykhatri/DharmicData) (ODbL 1.0). Fonts Noto Serif Devanagari and Anek Devanagari (SIL Open Font License). Every text lists its sources in its own file. Code under the MIT License.

Made with love by [Sahaj Chawla](https://github.com/ChawlaBhai), for Dadi.
