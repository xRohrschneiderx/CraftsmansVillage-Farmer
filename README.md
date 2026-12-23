# Craftsman's Village - Farmer

Addon fuer [Craftsman's Village](https://github.com/xRohrschneiderx/CraftsmansVillage) (Minecraft 1.7.10, Forge
10.13.4.1614). Die **FarmersBox** stellt einen Dorfbewohner als Erntehelfer an: Er pflueckt Obstbaeume, erntet Felder
und lagert alles in der Box. Upgrades vergroessern das Feld und erlauben bis zu vier Helfer. Dazu kommen **Rubinerz** im
Nether und **Tansaniterz** im End.

![FarmersBox in allen Ausbaustufen](docs/FarmersBox_Stufen.png)
*Bild aus Version 1.1 mit den damaligen vier Stufen; seit 1.2 sind es acht, siehe [Upgrades](#upgrades)*

![Erntebereich mit Geisterbloecken](docs/FarmersBox_Bereich.png)
*Gruene Geisterbloecke zeigen den Rand des Erntebereichs, hier 11x11*

![Fenster der FarmersBox](docs/FarmersBox_GUI.png)
*Das Fenster mit Essensvorrat, Upgrade-Platz, Pfeilen zum Verschieben und Lager (Bild aus Version 1.1)*

## Installation
1. [Craftsman's Village](https://github.com/xRohrschneiderx/CraftsmansVillage/releases) ab Version 1.3.2 in den Ordner
   `mods` legen.
2. `CraftsmansVillage-Farmer-<Version>.jar` aus den
   [Releases](https://github.com/xRohrschneiderx/CraftsmansVillage-Farmer/releases) dazulegen.

Beide Mods werden auf Server und Client gebraucht.

## FarmersBox
Ein Dorfbewohner erntet reife Pflanzen auf einem Feld von 11x11 Bloecken an der Box, mit Upgrades auf bis zu 26x26:

- **Vanilla**: Weizen, Karotten, Kartoffeln, Netherwarzen, Zuckerrohr, Kakao sowie Melonen und Kuerbisse neben ihrem
  Stiel
- **Pam's HarvestCraft**: Obstbaeume und Felder
- **Natura**: Gerste, Baumwolle, alle Beerenbuesche (auch im Nether)
- **Witchery**: alle Feldpflanzen ausser Alraunen, aus denen beim Ernten oft ein feindliches Wesen kommt
- **Thaumcraft**: Manabohnen; **Thaumic Tinkerer**: Infused Seeds, gekreuzte Samen landen immer im Lager
- **Thaumic Bases**: alle Feldpflanzen und der Strauch Briar, ausser dem Ashroom, der nur dem Spieler Aspekte gibt
- **Et Futurum Requiem**: Rote Bete, Suessbeeren, Leuchtbeeren
- **Biomes O' Plenty**: Rueben; **Extra Utilities**: Ender Lily; **Fether**: Netherpflanzen und Ignis Fruit
- **Project Red**: Lilien
- Pflanzen weiterer Mods, wenn sie wie Vanilla-Weizen (`BlockCrops`) oder Melonen (`BlockStem`) aufgebaut sind

Felder pflanzt er gleich wieder an, das Saatgut dafuer stammt aus der Ernte. An Straeuchern pflueckt er nur die Beeren.
Kakteen und Beerenstraeucher verletzen ihn bei der Arbeit nicht. Alle genannten Mods sind optional.
Pflanzen auf den Stangen von IC2 und Crops NH erntet er nicht.

- Rezept: 7 Bretter, in der Mitte eine Truhe, darueber eine Eisenhacke.
- Die Vorderseite (Apfel) zeigt beim Platzieren zum Spieler, das Feld liegt zuerst auf der anderen Seite: 5 Bloecke nach
  links und rechts, von 4 Bloecken unter bis 16 ueber der Box.
- Der Knopf "Bereich" im Fenster zeigt den Rand des Felds mit gruenen Geisterbloecken an, fuer alle Spieler sichtbar.
- Die vier Pfeile im Fenster verschieben das Feld immer um einen Block, aus Sicht des Spielers. Die Box darf im Feld
  liegen oder aussen an einer Seite, weiter weg laesst es sich nicht schieben.
- Volles Haendlernetz, Soul Vial (Ender IO) oder goldenes Lasso (Extra Utilities) in den Eingang legen: Der
  Dorfbewohner erscheint im Feld neben der Box. Ein leeres Gefaess holt den zuletzt eingesetzten zurueck. Ueber dem
  Pfeil steht, wie viele arbeiten und wie viele erlaubt sind.
- Er braucht Essen: Der Vorrat fasst in der Grundform 100 Hungerkeulen (1 Keule = 2 Hungerpunkte), jede Ernte
  verbraucht 0,25 Keulen. Essen kommt in den eigenen Platz, auch per Trichter. Ist der Vorrat leer, pausiert er.
- Die Ernte liegt in der Box. Ist das Lager voll, pausiert er.
- **Pause**: Gibt es nichts zu ernten, setzen sich die Dorfbewohner auf Hocker um einen Tisch mit Picknick vor der Box.
  Dafuer braucht es dort 3x3 freie Bloecke auf ebenem Boden, der erste liegt zwei Bloecke vor der Box. Tisch und Hocker
  werden nur angezeigt und sind keine echten Bloecke. Ist dort kein Platz, warten sie wie bisher im Feld.
- Wer fuer eine Box arbeitet, sieht aus wie ein Bauer mit Strohhut und Latzhose. Nach dem Zurueckholen ist er wieder ein
  normaler Dorfbewohner.
- **Trichter und Rohre** arbeiten an allen sechs Seiten: Sie entnehmen nur die Ernte und legen nur Essen ein. Gefaesse
  und Upgrades bleiben unberuehrt. Kommt das Essen aus einer gemischten Kiste, braucht das Rohr einen Filter.
- In **NEI** findet die Suche nach "Craftsman's Village - Farmer" alles aus diesem Addon, mit und ohne @ davor. Ohne @
  braucht es dafuer die NEI-Version von GTNH.

### Upgrades
Jede zweite Stufe erlaubt einen weiteren Dorfbewohner und vergroessert den Essensvorrat um 100 Keulen.

| Stufe | Feld | Dorfbewohner | Essensvorrat |
|---|---|---|---|
| ohne Upgrade | 11x11 | 1 | 100 |
| Eisen | 13x13 | 1 | 100 |
| Gold | 15x15 | 2 | 200 |
| Obsidian | 17x17 | 2 | 200 |
| Diamant | 19x19 | 3 | 300 |
| Smaragd | 21x21 | 3 | 300 |
| Rubin | 23x23 | 4 | 400 |
| Tansanit | 26x26 | 4 | 400 |

- Die Upgrades werden in dieser Reihenfolge eingebaut. Sie kommen in den Platz rechts neben dem Essensvorrat und werden
  verbraucht.
- Der Rand der Box zeigt die Farbe der Stufe, und die Stufe bleibt beim Abbauen erhalten.
- **Upgrade-Vorlage**: Eisenhacke in der Mitte, rundherum 8 Stoecke.
- **Upgrade**: Vorlage in der Mitte, daneben 4 Stoecke, in den Ecken 4-mal das Material der Stufe (Barren, Obsidian oder
  Edelstein).
- Boxen und Upgrades aus Version 1.0 und 1.1 bleiben gueltig: Gold, Diamant und Smaragd behalten ihre Stufe und bekommen
  die neuen Werte.

### Rezepte in GT New Horizons
Sobald das Modpack erkannt wird (Mod-ID `dreamcraft`), kommen Box, Vorlage und Upgrades aus dem **Assembler** statt von
der Werkbank. Die Spannung richtet sich nach dem Crop Manager aus Crops NH mit etwa gleich grossem Bereich:

| Ergebnis | Spannung | Crop Manager zum Vergleich | Besondere Zutaten |
|---|---|---|---|
| Upgrade-Vorlage | LV | | Eisenhacke, 8 Stoecke |
| FarmersBox 11x11 | LV | LV: 11x11 | Crop Manager (LV), Truhe, Eisenhacke, 4 Bretter, 4 Stahlschrauben |
| Eisen 13x13 | LV | | Foerderband, Basic Capacitor |
| Gold 15x15 | MV | MV: 15x15 | Roboterarm, Double-Layer Capacitor |
| Obsidian 17x17 | MV | | Foerderband, Double-Layer Capacitor |
| Diamant 19x19 | HV | HV: 19x19 | Roboterarm, Octadic Capacitor |
| Smaragd 21x21 | HV | | Foerderband, Octadic Capacitor |
| Rubin 23x23 | EV | EV: 23x23 | Roboterarm, Crystalline Capacitor |
| Tansanit 26x26 | IV | IV: 27x27 | Foerderband, Melodic Capacitor |

Jedes Upgrade braucht dazu die Vorlage, 4 Platten seines Materials, 2 Schaltkreise und das Bauteil seiner Spannung,
4 Stahlschrauben und 144 mB fluessiges Loetzinn. Fehlt eine Zutat im Modpack, gilt das einfache Rezept.

## Rubinerz und Tansaniterz
Beide Erze sind etwa so haeufig wie Diamanterz und verhalten sich genauso: Sie brauchen mindestens eine Eisenspitzhacke
und geben einen Edelstein und Erfahrung. Glueck und Behutsamkeit wirken wie beim Diamanterz, im Ofen wird aus dem Erz
ebenfalls der Edelstein. Rubine und Tansanite bezahlen auch das Leuchtfeuer.

- **Rubinerz** liegt im Nether im Netherrack.
- **Tansaniterz** liegt im End im Endstein.

In **GT New Horizons** entstehen beide Erze nicht, dort kommen Rubin und Tansanit aus GregTech.

Die Erze entstehen nur in neu erzeugten Chunks. Andere Mods erkennen sie ueber das Ore Dictionary (`oreRuby`, `gemRuby`,
`oreTanzanite`, `gemTanzanite`).

## Autoren und Lizenz
Von **xRohrschneiderx**. Die Haupt-Mod Craftsman's Village ist von **xRohrschneiderx**, Ideen und Beratung:
**DragScorpion**.

Du darfst das Addon und seine Grafiken frei nutzen, veraendern und weitergeben. Bedingung: Verweise gut sichtbar auf die
Original-Mod "Craftsman's Village" (auch wenn du nur die Grafiken nutzt) und lege den Lizenztext bei.
Massgeblich ist der Text in [LICENSE](LICENSE).

### Andere Mods
Das Addon enthaelt weder Code noch Grafiken dieser Mods. Es arbeitet nur mit ihnen zusammen, wenn sie installiert sind.
Alle Rechte liegen bei ihren Autoren, die mit diesem Addon nichts zu tun haben.

| Mod | Autoren | Wofuer |
|---|---|---|
| Pam's HarvestCraft | Pamela Collins | Obstbaeume und Felder |
| [Crops NH](https://github.com/GTNewHorizons/CropsNH) (LGPL 3.0 oder neuer) | C0bra5, GTNH Team; auf Grundlage von AgriCraft von InfinityRaider (MIT) | Crop Manager fuer das GTNH-Rezept |
| [GregTech 5 Unofficial](https://github.com/GTNewHorizons/GT5-Unofficial) (LGPL 3.0) | Gregorius Techneticies, Blood Asp, GTNH Team | Assembler und Bauteile fuer die GTNH-Rezepte, ueber die GregTech-API |
| Natura | mDiyo, Slime Knights | Gerste, Baumwolle, Beeren |
| Witchery | Emoniph | Feldpflanzen |
| Thaumcraft | Azanor | Manabohnen |
| Thaumic Tinkerer | pixlepix, nekosune | Infused Seeds |
| Thaumic Bases | Modbder, KryptonCaptain | Feldpflanzen |
| Et Futurum Requiem | ganymedes01, Roadhog360, embeddedt, jss2a98aj, makamys, KryptonCaptain | Rote Bete, Beeren |
| Biomes O' Plenty | Adubbz, Amnet, Forstride, ted80 | Rueben |
| Fether | glowredman | Netherpflanzen |
| Project Red | MrTJP, ChickenBones | Lilien |
| Ender IO | CrazyPants, tterrag | Soul Vial, Kondensatoren fuer die GTNH-Rezepte |
| Extra Utilities | RWTema | goldenes Lasso, Ender Lily |
| [Not Enough Items](https://github.com/GTNewHorizons/NotEnoughItems) | ChickenBones, mitchej123 | Suche nach dem Modnamen, ueber die NEI-API |

Vorbild fuer die Reihe der Upgrades und die Upgrade-Vorlage ist [Storage Drawers](https://github.com/jaquadro/StorageDrawers)
von jaquadro. Code und Grafiken sind eigene.

Das Build-Geruest stammt aus der Vorlage [ExampleMod1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10) von
GTNewHorizons (MIT, Copyright (c) 2021 Johann Bernhardt).

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.

## Entwicklung
Die Haupt-Mod muss im Nachbarordner `../CraftsmansVillage` liegen; sie wird automatisch mitgebaut.

```
git clone https://github.com/xRohrschneiderx/CraftsmansVillage.git
git clone https://github.com/xRohrschneiderx/CraftsmansVillage-Farmer.git
cd CraftsmansVillage-Farmer
```

- `gradlew build`: Mod bauen (Ergebnis in `build/libs`)
- `gradlew runClient`: Minecraft mit beiden Mods starten
