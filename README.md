# MojDenar

**MojDenar** je preprosta mobilna aplikacija za Android za sledenje osebnim izdatkom in mesečnemu proračunu. Uporabnik vnaša izdatke, aplikacija jih razvrsti po kategorijah, sproti izračuna skupni znesek in opozori, ko se približa mesečni meji.

Aplikacija je izdelana v jeziku **Java** v okolju **Android Studio** kot zaključna naloga pri predmetu Mobilne aplikacije.

## Funkcije

- Vnos izdatka (znesek, kategorija, datum, opomba) s preverjanjem vnosa
- Seznam izdatkov v drsljivem pogledu (RecyclerView)
- Skupni znesek porabe za mesec
- Mesečni proračun z vrstico napredka in opozorilom ob preseganju
- Statistika porabe po kategorijah
- Deljenje poročila prek e-pošte ali SMS (implicitni intent)

## Zaslonske slike

| Pregled | Nov izdatek | Statistika |
|---|---|---|
| ![Pregled](screenshots/pregled.png) | ![Nov izdatek](screenshots/vnos.png) | ![Statistika](screenshots/statistika.png) |

## Namestitev

1. Prenesite datoteko `MojDenar.apk` (mapa `apk/` ali zavihek Releases).
2. Datoteko prenesite na telefon z Androidom 7.0 (API 24) ali novejšim.
3. Odprite jo in dovolite namestitev iz neznanih virov.

## Zagon iz izvorne kode

1. Klonirajte repozitorij: `git clone https://github.com/UPORABNIK/MojDenar.git`
2. Odprite projekt v Android Studiu.
3. Počakajte, da se Gradle sinhronizira, nato zaženite aplikacijo (Run).

## Uporabljene tehnologije

- Java
- Android Studio
- RecyclerView
- Intent (eksplicitni in implicitni)
- SharedPreferences / Room

## Avtor

[Ime in priimek], [šola / razred], 2026
