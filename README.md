# Craftsman's Village - Farmer

Addon fuer [Craftsman's Village](https://github.com/xRohrschneiderx/CraftsmansVillage) (Minecraft 1.7.10, Forge
10.13.4.1614). Die **FarmersBox** stellt einen Dorfbewohner als Erntehelfer an: Er pflueckt Obstbaeume, erntet Felder
und lagert alles in der Box.

![FarmersBox in allen Ausbaustufen](docs/FarmersBox_Stufen.png)
*Die vier Stufen von links: 11x11, Gold 14x14, Diamant 17x17, Smaragd 21x21, darueber das jeweilige Upgrade*

![Erntebereich mit Geisterbloecken](docs/FarmersBox_Bereich.png)
*Gruene Geisterbloecke zeigen den Rand des Erntebereichs, hier 11x11*

![Fenster der FarmersBox](docs/FarmersBox_Fenster.png)
*Das Fenster mit Essensvorrat, Upgrade-Platz, Pfeilen zum Verschieben und Lager*

## Installation
1. [Craftsman's Village](https://github.com/xRohrschneiderx/CraftsmansVillage/releases) ab Version 1.3.2 in den Ordner
   `mods` legen.
2. `CraftsmansVillage-Farmer-1.0.0.jar` aus den
   [Releases](https://github.com/xRohrschneiderx/CraftsmansVillage-Farmer/releases) dazulegen.

Beide Mods werden auf Server und Client gebraucht.

## FarmersBox
Ein Dorfbewohner erntet reife Pflanzen auf einem Feld von 11x11 Bloecken an der Box, mit Upgrades auf bis zu 21x21:

- **Vanilla**: Weizen, Karotten, Kartoffeln, Netherwarzen, Zuckerrohr sowie Melonen und Kuerbisse neben ihrem Stiel
- **Pam's HarvestCraft**: Obstbaeume und Felder
- **IC2** und **CropsNH**: Pflanzen auf Stangen, bei IC2 erst bei der besten Groesse
- Pflanzen anderer Mods, wenn sie wie Vanilla-Weizen aufgebaut sind (`BlockCrops`)

Felder pflanzt er gleich wieder an, das Saatgut dafuer stammt aus der Ernte. Alle genannten Mods sind optional.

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
- Volles Haendlernetz, Soul Vial (Ender IO) oder goldenes Lasso (Extra Utilities) in den Eingang legen: Der
  Dorfbewohner erscheint im Feld neben der Box. Ein leeres Gefaess holt ihn zurueck.
- Er braucht Essen: Der Vorrat fasst 100 Hungerkeulen (1 Keule = 2 Hungerpunkte), jede Ernte verbraucht 0,25 Keulen.
  Essen kommt in den eigenen Platz, auch per Trichter. Ist der Vorrat leer, pausiert er.
- Die Ernte liegt in der Box; Trichter und Rohre koennen sie entnehmen. Ist das Lager voll, pausiert er.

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
| IndustrialCraft 2 | Alblaka, Player, RichardG, Thunderdark und weitere (siehe LICENSE) | Pflanzen auf Stangen, ueber die IC2-API |
| [Crops NH](https://github.com/GTNewHorizons/CropsNH) (LGPL 3.0 oder neuer) | C0bra5, GTNH Team; auf Grundlage von AgriCraft von InfinityRaider (MIT) | Pflanzen auf Stangen, ueber die Crops-NH-API |
| Ender IO | CrazyPants, tterrag | Soul Vial |
| Extra Utilities | RWTema | goldenes Lasso |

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
- `gradlew runClient`: Minecraft mit beiden Mods und IC2 starten
