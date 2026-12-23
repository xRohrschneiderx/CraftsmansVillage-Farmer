# Craftsman's Village - Farmer

Addon fuer [Craftsman's Village](https://github.com/xRohrschneiderx/CraftsmansVillage) (Minecraft 1.7.10, Forge
10.13.4.1614). Die **FarmersBox** stellt einen Dorfbewohner als Erntehelfer an: Er pflueckt Obstbaeume, erntet Felder
und lagert alles in der Box.

![FarmersBox in allen Ausbaustufen](docs/FarmersBox_Stufen.png)
*Die vier Stufen von links: 11x11, Gold 14x14, Diamant 17x17, Smaragd 21x21, darueber das jeweilige Upgrade*

![Erntebereich mit Geisterbloecken](docs/FarmersBox_Bereich.png)
*Gruene Geisterbloecke zeigen den Rand des Erntebereichs, hier 11x11*

![Fenster der FarmersBox](docs/FarmersBox_GUI.png)
*Das Fenster mit Essensvorrat, Upgrade-Platz, Pfeilen zum Verschieben und Lager*

## Installation
1. [Craftsman's Village](https://github.com/xRohrschneiderx/CraftsmansVillage/releases) ab Version 1.3.2 in den Ordner
   `mods` legen.
2. `CraftsmansVillage-Farmer-<Version>.jar` aus den
   [Releases](https://github.com/xRohrschneiderx/CraftsmansVillage-Farmer/releases) dazulegen.

Beide Mods werden auf Server und Client gebraucht.

## FarmersBox
Ein Dorfbewohner erntet reife Pflanzen auf einem Feld von 11x11 Bloecken an der Box, mit Upgrades auf bis zu 21x21:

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
- Upgrades vergroessern das Feld, in dieser Reihenfolge: Gold 14x14, Diamant 17x17, Smaragd 21x21. Sie kommen in den
  Platz rechts neben dem Essensvorrat und werden verbraucht. Der Rand der Box zeigt die Farbe der Stufe, und die Stufe
  bleibt beim Abbauen erhalten.
- Rezept je Upgrade: Eisenhacke in der Mitte, daneben 4 Goldbarren, Diamanten oder Smaragde, in den Ecken Bretter.
- In **GT New Horizons** gelten eigene Rezepte, siehe unten.
- Volles Haendlernetz, Soul Vial (Ender IO) oder goldenes Lasso (Extra Utilities) in den Eingang legen: Der
  Dorfbewohner erscheint im Feld neben der Box. Ein leeres Gefaess holt ihn zurueck.
- Er braucht Essen: Der Vorrat fasst 100 Hungerkeulen (1 Keule = 2 Hungerpunkte), jede Ernte verbraucht 0,25 Keulen.
  Essen kommt in den eigenen Platz, auch per Trichter. Ist der Vorrat leer, pausiert er.
- Die Ernte liegt in der Box. Ist das Lager voll, pausiert er.
- **Trichter und Rohre** arbeiten an allen sechs Seiten: Sie entnehmen nur die Ernte und legen nur Essen ein. Gefaesse
  und Upgrades bleiben unberuehrt. Kommt das Essen aus einer gemischten Kiste, braucht das Rohr einen Filter.
- In **NEI** findet die Suche nach "Craftsman's Village - Farmer" die Box und alle Upgrades, mit und ohne @ davor. Ohne @
  braucht es dafuer die NEI-Version von GTNH.

### Rezepte in GT New Horizons
Sie ersetzen die einfachen Rezepte, sobald das Modpack erkannt wird (Mod-ID `dreamcraft`). Dazu kommen jeweils
Hammer und Schraubenzieher aus GregTech, die nicht verbraucht, sondern nur abgenutzt werden.

| Ergebnis | Zutaten |
|---|---|
| FarmersBox | Crop Manager (LV) aus Crops NH, Truhe, Eisenhacke, 2 Bretter, 2 Stahlschrauben |
| Gold-Upgrade | Basic Capacitor (Ender IO), 4 Goldplatten, 2 Stahlschrauben |
| Diamant-Upgrade | Double-Layer Capacitor (Ender IO), 4 Diamantplatten, 2 Stahlschrauben |
| Smaragd-Upgrade | Octadic Capacitor (Ender IO), 4 Smaragdplatten, 2 Stahlschrauben |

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
