# <img src="icon.png" alt="" width="48" height="48" align="top"> Chanced [![Plugin Installs](http://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/installs/plugin/chanced)](https://runelite.net/plugin-hub/crejaud) [![Plugin Rank](http://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/rank/plugin/chanced)](https://runelite.net/plugin-hub)

Alerts you (chat message, optional Discord webhook embed with screenshot) when something could have killed you and didn't:
its max hit was at least your HP and you survived.

In chat:

> You were chanced by Scurrius: max hit 8 (Magic), hit 0, 8 HP left.

On Discord:

> **Chanced!**
> **Durial321** was chanced by **Scurrius**
> Max hit 8 · Actual hit 0 · HP 8 → 8 · Attack style Magic · Your prayer Protect from Melee · World 302

## How a chance is decided

Every game tick on which you take damage:

```mermaid
flowchart TD
    A[Damage hitsplats on you this tick] --> B{Still alive after the tick?}
    B -- No --> X[No alert]
    B -- Yes --> C[HP at the hit = HP after the tick + damage taken<br/>food or brew eaten that tick counts]
    C --> D[Match each hit to an attack seen landing]
    D --> E{What landed?}
    E -- Projectile aimed at you --> F[Style from the projectile,<br/>else worst of the NPC's ranged/magic]
    E -- Attack animation --> G[Style from the animation,<br/>else worst of the NPC's styles]
    E -- "Area special on your tile<br/>e.g. Vorkath's bomb" --> I[Use the special's max,<br/>half if you are next to it]
    E -- "Self-damage you just triggered<br/>(ruby bolt proc, divine potion, brew,<br/>overload, rock cake, locator orb)" --> Y[Your own damage:<br/>counts at the damage dealt]
    E -- Nothing seen --> H{Nearest NPC attacking you}
    H -- "Seen attacking, next to you" --> K[Its melee]
    H -- "Never seen attacking,<br/>no special on the wiki" --> J[Worst of its normal styles]
    H -- "Otherwise: floor hazard,<br/>your own gear, the area" --> Y
    F & G & J & K --> L{Correct protection prayer up?}
    L -- "No" --> M[Full wiki max hit]
    L -- "Yes, NPC" --> N{Did the hit get through anyway?}
    N -- No --> O[Blocked: max 0]
    N -- Yes --> P[Special on the wiki, e.g. prayer smash?<br/>use the special's max, else the damage dealt]
    L -- "Yes, player" --> Q[Estimated max x 0.6]
    I & M & O & P & Q & Y --> R[Sum the max of every attack this tick<br/>plus damage-over-time at the damage dealt]
    R --> S{Sum >= HP at the hit?}
    S -- "Yes, no Nightmare Zone absorption" --> T[Chanced! Chat message + Discord]
    S -- No --> X
```

- **Max hits** come from one download of the OSRS Wiki's `infobox_monster` data (id, name, max hit, attack style),
  cached in `.runelite/chanced/max-hits-v2.json` for 24 hours.
- **Attack styles** come from the names of RuneLite's animation and projectile IDs (`NPC_RAT_BOSS_ATTACK_MAGIC_01`
  is a magic attack), bundled with the plugin as a snapshot. An attack not in the snapshot falls back to the NPC's
  wiki attack styles, taking the worst case for you.
- Type `::chancedrefresh` to download the max hits again.
- **Protection the wiki tables separately:** dragonfire max hits follow your anti-dragon shield, Protect from Magic
  and (super) antifire; the Gauntlet's Hunllef follows your crystal armour tier, hits through prayer up to its prayed
  max, and its tornadoes and floor tiles count separately. Wiki maxes that depend on gear ("without Nose peg") are
  ignored.
- **Several hits on one tick** are added together. Two hitsplats from one attack count its max once.
- **Players** (Wilderness, PvP and Deadman worlds, or anywhere with *Outside PvP areas*): the max hit is a worst-case
  estimate from their visible gear with 99s, boosting potions, Piety/Rigour, a berserker ring, dragon bolts and 25%
  for special attacks. Shown as `~`.

## Settings

<img src="docs/settings.png" alt="Chanced settings" width="230">

Hover a setting in RuneLite for its description. The *Send test* checkboxes untick themselves after sending. The sound
plays at its own volume, even with game sound effects muted; find sound IDs in the OSRS Wiki's
[list of sound IDs](https://oldschool.runescape.wiki/w/List_of_in-game_sound_IDs) (the *Sound list* checkbox opens it).
*Sound type* picks the sound: *Chanced sound* (default, bundled with the plugin), *Game sound* (by ID) or *Custom
file*: a WAV file named `chanced.wav` in `.runelite/chanced` (the *Show sound folder* checkbox posts its path in chat). Your file is
never changed; switch back to *Chanced sound* any time. A custom file that cannot be played falls back to the Chanced
sound.

### Message macros

The chat and Discord messages replace these with the chance's details:

| Macro | Value | Example |
|---|---|---|
| `%USERNAME%` | Your character name | Durial321 |
| `%SOURCE%` | What could have killed you | Scurrius |
| `%MAXHIT%` | Its max hit (`~` in front for a PvP estimate) | 8 |
| `%DAMAGE%` | What it actually hit | 0 |
| `%HP%` | Your HP at the hit | 8 |
| `%HPLEFT%` | Your HP after the hit | 8 |
| `%STYLE%` | Attack style, or the special's name | Magic |
| `%PRAYER%` | Your protection prayer, or None | Protect from Melee |
| `%WORLD%` | World number | 302 |

## Network use

- OSRS Wiki API: one download of monster max hits per day.
- Your Discord webhook, only when Discord is enabled.
- Nothing else. Debug reports stay on your computer.

## Debug reports

When an alert was wrong, a debug report shows the plugin author why. Turn on *Save debug reports* (Debug reports
section, off by default). After each alert, Chanced saves what it saw in the last minute to
`.runelite/plugin-data/chanced/reports/<time>-<source>.json`, and keeps the newest 200 (about 4 MB at most).
A report holds your HP, prayers, gear and position, hits on you, and attacks, projectiles, hazards and game messages
near you. The chat line and the Discord message name the file.

To send one, tick *Copy last report* and paste it into a Discord message to the plugin author: Discord turns it into
a file. *Show reports folder* prints the folder's path in chat, for an older report.

## Development

```sh
./gradlew build    # compile + unit tests
./gradlew run      # launch RuneLite with the plugin (developer mode)
./gradlew --init-script config/checkstyle/checkstyle.gradle checkstyleMain checkstyleTest   # RuneLite code style
```

A debug report from a wrong alert becomes a test: gzip it (a pasted `message.txt` is the same JSON) into
`src/test/resources/reports/<name>.json.gz`, with `<name>.expect.json` next to it holding
`{"chanceTicks": [], "note": "what really happened"}` (the ticks that really were chances).
`ReportFixturesTest` replays it through the matcher.

Optional, when shipping an update anyway: refresh the attack style snapshot from the latest RuneLite release.

```sh
./gradlew build --refresh-dependencies     # download the latest RuneLite release into the Gradle cache
python scripts/generate_attack_styles.py   # regenerate attack_styles.txt from its runelite-api jar
```

The script uses the newest `runelite-api-<version>.jar` in the Gradle cache
(`~/.gradle/caches/modules-2/files-2.1/net.runelite/runelite-api/`), or a jar path you pass it.
