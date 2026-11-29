# CubeDrip Cosmetics – Fabric 1.21.1

Kozmetikai mod Minecrafthoz: 3D kockás sapkák, kardkinézetek, hát-kiegészítők, aurák, saját táncok és mentett kinézetek, vanilla inventory stílusú menüvel. Multiplayerben szinkronizálva.

## Irányítás
| Gomb | Mit csinál |
|---|---|
| **K** | Cosmetics menü |
| **B** (nyomva tartva) | Tánckerék – húzd az egeret egy táncra, engedd el a B-t |
| W/A/S/D, ugrás, guggolás | Megszakítja a táncot |

A gombok átállíthatók: Beállítások → Irányítás → *CubeDrip Cosmetics*.

## Mi van benne
- **15 fejfedő** 3D-ben (karácsonyi sapka lengő csúccsal, karácsonyfa sapka világító díszekkel és forgó csillaggal, rénszarvas agancs Rudolf-orral, korona, varázslósüveg, viking sisak, propelleres sapka pörgő propellerrel, glória stb.)
- **9 kardkinézet** – minden kardra érvényes, 1. és 3. személyben és az inventoryban is
- **6 hát-kiegészítő** – csapkodó angyal- és sárkányszárnyak, lobogó lángú jetpack, mozgásra lengő palást, ajándékos zsák, hátizsák
- **9 aura** – hóesés, lánggyűrű, csillagpor, lélektűz stb.
- **12 saját tánc** – Catmull-Rom simítással, be-/kiúsztatással, egész testes ugrással és pörgéssel. A kamera tánc közben elölnézetbe vált, utána visszaáll.
- **5 mentési hely** saját kinézeteknek (névvel)
- **Menü:** kreatív-stílusú fülek egyedi ikonokkal, élő karakter-előnézet (benne táncol is), felszerelt slotok, ritkaság-színek, a sapkák és hát-kiegészítők forgó 3D modellként jelennek meg a slotokban

## Build
Java 21 kell.
```
./gradlew build          # Windows: gradlew.bat build
```
A kész mod: `build/libs/cubedrip-cosmetics-1.0.0.jar` → mappa: `.minecraft/mods/` (a Fabric API-nak is ott kell lennie).

Teszteléshez a játék közvetlenül is indítható: `./gradlew runClient`

**Multiplayer:** a szerverre is fel kell rakni a modot, hogy a többiek lássák a kozmetikumaidat és a táncaidat. Mod nélküli szerveren csak te látod a saját cuccaidat.

## Új tárgy hozzáadása
1. `Cosmetics.java` – egy sor (id, kategória, név, leírás, ritkaság)
2. Sapka/hát: modell a `CosmeticModels.java`-ba (`.box(...)` kockákból, `.glow(...)` = világít, `.part(...)` = animált rész)
3. Kard: 16×16-os PNG a `textures/item/sword/` mappába + JSON a `models/item/sword/` mappába
4. Tánc: kulcskockák az `Emotes.java`-ba + 16×16 ikon a `textures/gui/icon/emote/` mappába

## Fájlok
- `client/render/CosmeticModels.java` – az összes 3D modell
- `client/anim/Emotes.java` – a táncok
- `client/gui/CosmeticsScreen.java` – a menü
- `net/ServerHandler.java` – szerver oldali szinkron (ellenőrzés + spam-védelem)
- A beállításaid itt vannak: `.minecraft/config/cubedrip_cosmetics.json`
