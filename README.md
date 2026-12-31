# AkitosCandy

Magic candy with custom effects, and a sugar crash for players who eat too much. Everything is set in `settings.yml`, and new candies can be added without touching any code.

Akito's Candy is a SFW fork of AkitosDrugs, with the same effects and a candy theme.

## Requirements

* Paper 1.21.11+
* Java 21+
* AkitosCore v21.2.0+
* AkitosLobby v21.2.0+ (optional, only for the treasure head reset of Forgetful Fizz and Forgetful Lollipop)

Install either AkitosCandy or AkitosDrugs, not both. Items and scores do not carry over between them.

## Installation

1. Install AkitosCore first.
2. Drop `AkitosCandy-21.2.7.jar` into your `plugins/` folder.
3. Restart the server.
4. Configure `AkitosPlugins/AkitosCandy/settings.yml`.

## Candies

`Sugar/use` is the sweet tooth score added each time a player eats the candy. `Cooldown` is the minimum time between two of the same candy.

| Candy | Id | Type | Sugar/use | Cooldown | Special effect |
| --- | --- | --- | --- | --- | --- |
| Shadow Licorice | `shadow-licorice` | Sour | 6.0 | 20s | Teleport |
| Thunder Pop | `thunder-pop` | Sour | 5.5 | 15s |  |
| Frost Mint | `frost-mint` | Sour | 4.5 | 5s |  |
| Drift Drop | `drift-drop` | Sour | 2.5 | 15s | Drift (leave your body for a moment) |
| Harmony Heart | `harmony-heart` | Sour | 1.5 | 10s | Peace, Aura |
| Kelp Chew | `kelp-chew` | Fizzy | 2.0 | 11s | Peace |
| Blueberry Bonbon | `blueberry-bonbon` | Fizzy | 2.0 | 5s |  |
| Fairy Cap Gummy | `fairy-cap` | Fizzy | 0.5 | 20s | Color visions |
| Rainbow Wafer | `rainbow-wafer` | Fizzy | 0.5 | 20s | Color visions, Inventory shuffle |
| Blink Mint | `blink-mint` | Fizzy | 0.5 | 30s | Teleport |
| Forgetful Fizz | `forgetful-fizz` | Fizzy | 0.5 | 300s | Amnesia (resets AkitosLobby treasure head cooldowns, requires AkitosLobby) |
| Cinnamon Ember | `cinnamon-ember` | Sweet | 4.0 | 5s |  |
| Trick or Treat Toffee | `trick-or-treat` | Sweet | 2.0 | 15s | Teleport |
| Lavender Lullaby | `lavender-lullaby` | Sweet | 1.5 | 5s |  |
| Copper Caramel | `copper-caramel` | Sweet | 1.0 | 5s |  |
| Sugar Rush Candy | `sugar-rush` | Sweet | 1.0 | 10s |  |
| Ghost Gummy | `ghost-gummy` | Sweet | 0.5 | 20s | Color visions |
| Forgetful Lollipop | `forgetful-lollipop` | Sweet | 0.5 | 300s | Inventory shuffle, Amnesia (resets AkitosLobby treasure head cooldowns, requires AkitosLobby) |
| Sugar-Free Lollipop | `sugar-free-lollipop` | Sweet | 0.0 | 5s | No effect, joke item |
| Sea Rock Candy | `sea-rock-candy` | Sweet | 0.0 | 5s |  |

Each candy also has its own particles, positive and negative potion effects, and three pools of messages (`messages-low`, `messages-high`, `messages-recovery`).

## Sweet tooth and sugar crash

Eating candy raises a sweet tooth score from 0 to 100 for that candy. The higher the score, the shorter the good effects and the stronger the sugar crash. The score goes down by itself over time. The global values are under `sweet-tooth:` in `settings.yml` (`decay-rate`, `decay-interval-seconds`, `crash-interval-seconds` and two scaling factors).

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/sweettooth` | View your own sweet tooth scores | none |
| `/candy` | Show the help menu | `akitoscandy.admin` |
| `/candy reload` | Reload `settings.yml` | `akitoscandy.admin.reload` |
| `/candy menu` | Open the candy admin menu | `akitoscandy.admin.menu` |
| `/candy give <player> <candy> [amount]` | Give a candy, also from the console | `akitoscandy.admin.give` |
| `/candy sweettooth <player>` | View a player's scores | `akitoscandy.admin.sweettooth` |
| `/candy reset <player>` | Reset a player's scores | `akitoscandy.admin.sweettooth` |
| `/candy set <player> <candy> <amount>` | Set one score | `akitoscandy.admin.sweettooth` |

Every `/candy` command also needs `akitoscandy.admin`. All permissions default to op.

## Drift and saved inventories

While a player is drifting, their inventory is kept in `AkitosPlugins/AkitosCandy/drift-tmp.yml`. The timer keeps running if they disconnect, and they get everything back on join. Do not delete this file while players are listed in it.

## Adding your own candy

Add an entry under `candies:` in `settings.yml`:

```yaml
candies:
  my-candy:
    display-name: "§aMy Candy"
    item: SUGAR
    category: sweet
    lore:
      - "§7A custom candy."
    sugar-per-use: 1.0
    use-cooldown-seconds: 30
    message-threshold: 50
    particles:
      type: HAPPY_VILLAGER
      count: 10
      spread: 0.5
      speed: 0.05
    positive-effects:
      - REGENERATION,0,100
    negative-effects: []
    messages-low:
      - "§aTasty."
    messages-high:
      - "§cToo much sugar."
    messages-recovery:
      - "§aThat is better."
```

`category` must be `sweet`, `fizzy` or `sour`. Effects are written as `POTION_EFFECT,amplifier,duration-ticks`. The special effects (`drift`, `teleport-effect`, `peace`, `aura`, `dream`, `inv-shuffle`, `amnesia-effect`) are optional blocks.

## Part of the Akitos Plugin Network

* [AkitosCore](https://github.com/AkitoSekuna/AkitosCore) (required)
* [AkitosLobby](https://github.com/AkitoSekuna/AkitosLobby) (optional)
