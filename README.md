<p align="center">
  <img src="docs/assets/exydeck-logo.png" width="140" alt="ExyDeck Logo" />
</p>

<h1 align="center">ExyDeck</h1>

<p align="center">
  <strong>Exynos &amp; Xclipse Edition</strong> — A clean, console-style native Android game runtime &amp; launcher tuned for Samsung Exynos / AMD RDNA Xclipse GPUs.
</p>

<p align="center">
  <img alt="version" src="https://img.shields.io/badge/version-1.0.0-0098D4?style=flat-square">
  <img alt="gpu" src="https://img.shields.io/badge/GPU-Samsung%20Xclipse%20(RADV)-E53935?style=flat-square">
  <img alt="platform" src="https://img.shields.io/badge/platform-Android%2013%2B%20(arm64--v8a)-1B8A5A?style=flat-square">
  <img alt="license" src="https://img.shields.io/badge/license-GPL--3.0--or--later-4A5568?style=flat-square">
</p>

> [!IMPORTANT]
> **Legal &amp; DMCA Notice:** ExyDeck is an independent open-source software project based on [Peanuts Native](https://github.com/igawa6/peanuts-native), [Banana Native](https://git.eden-emu.dev/moceure/BananaNative), and [nxnative](https://github.com/seedds/nxnative). ExyDeck **does not include, distribute, or link to** any copyrighted game files, firmware, encryption keys, or proprietary assets. Users must supply legally obtained backups, keys, and firmware from their own hardware. ExyDeck is not affiliated with, endorsed by, or associated with Samsung Electronics, AMD, or any console manufacturer.

---

## Overview

**ExyDeck** brings a dedicated **Samsung Exynos / Xclipse** experience on top of the Peanuts Native / nxnative native ARM64 recompiler and Vulkan graphics replay engine — without breaking upstream compatibility or removing non-Exynos driver support.

### What's New in ExyDeck 1.0.0

- **Console-Style UI (Light &amp; Dark Themes):** Clean handheld-console layout with horizontal square game shelf, electric-cyan focus highlight, top live status bar (clock, Wi-Fi, Exynos badge, battery), 6-button circular quick dock, and a 2-column System Settings screen with an **Exynos** hub and live storage bar.
- **Engineered for Samsung Xclipse + RADV (`radv-xclipse`):**
  - **ARM64 Placed-Memory Stability (`placed_no_excl`):** Safely probes and protects page-0 / `MT_NORMAL_NC` mapped guest buffers on Xclipse + RADV.
  - **Automatic `RADV_XCLIPSE_BC4_BC3=1`:** Eliminates BC4/BC3 texture corruption (such as UI stamina boxes and decal glitches) automatically on Xclipse RADV.
  - **RADV Uniform Buffer &amp; Barrier Optimization:** Disables unsafe deferred UB writes on RADV, coalesces outside-pass `OP_UPDATE_UB` uploads, and scopes barriers cleanly to avoid GPU stalls.
  - **O(1) Texture-Buffer CPU Fast Path:** Fixes a major `vka_tex_gw_tbuf_pending(0, UINT64_MAX)` O(N) per-draw scan bottleneck in `vka_tex.c` &amp; `vka_spanix.h`, cutting draw-path CPU time by **84%** (e.g. NieR:Automata replay CPU dropped from `50–69 ms` down to `7.3–9.6 ms`!).
  - **Auto Xclipse Game Presets (`Settings › Exynos`):** Automatically applies verified per-game environment presets for tested titles (while always allowing manual overrides via per-game `Extra environment`).
  - **Expanded Title Profiles:** Includes **DARK SOULS: REMASTERED** (`01004AB00A260000`) and **NieR:Automata Asia v1.0.2** (`0100B8E016F76000` `v65536`) targeted shader-split support.

---

## Verified Benchmarks — Samsung Galaxy A56 (Exynos 1580 / Xclipse 540)

Tested on **Samsung Galaxy A56 (`SM-A566B`)**, Exynos 1580, **Xclipse 540 GPU** (RADV Xclipse Vulkan driver), 8 GB RAM (7.2 GiB usable), Android 17 (SDK 37):

| Game | Title ID | Version | Measured FPS | Frame / GPU / CPU Notes | ExyDeck Auto Preset |
|---|---|---|---|---|---|
| **Story of Seasons: Friends of Mineral Town** | `0100ED400EEC2000` | `1.0.5` | **60 FPS** | Sharp 1:1 visuals, smooth saves &amp; audio, 0 crashes | `DM_VK_SKIP_FS=6a1f2db9da6d9860`, `DM_CORE_PREEMPT=lock`, `DM_CORE_LOCK_SECS=0`, `DM_VK_UB_DEFER=1` |
| **The Legend of Zelda: Breath of the Wild** | `01007EF00011E000` | `1.9.0` | **29–30 FPS** | ~11 min test (19,662 frames), 0 crashes, terrain &amp; stamina artifacts fixed | `RADV_XCLIPSE_DCC=0` (+ auto `RADV_XCLIPSE_BC4_BC3=1`) |
| **DARK SOULS: REMASTERED** | `01004AB00A260000` | `1.0.3` | **30 FPS** | 12.7 min test (26,013 frames), `span 17–22 ms`, RAM ~1.03 GB, `thermal 1`, 0 underruns | None needed (works out of the box) |
| **NieR:Automata The End of YoRHa Edition** | `0100B8E016F76000` | `1.0.2` (Asia) / `1.0.3` | **30 FPS** | 16.8 min test (30,297 frames), **96.7% ≥ 29 FPS**, GPU `22.1 ms`, CPU replay `7.3 ms`, **100% `thermal 0`**, 0 crashes/underruns | `RADV_XCLIPSE_DCC=0`, `DM_VK_CHUNK=350`, `DM_VK_CHUNK_PASS=350` |

> [!TIP]
> **Xclipse RADV Note:** Never set `DM_VK_CHUNK_PASS=0` on Xclipse RADV — disabling per-pass chunking can trigger GPU submission hangs in heavy titles like NieR:Automata. ExyDeck's verified `350` chunking keeps frame pacing rock-solid and thermal status cool.

---

## Requirements &amp; Setup

1. **Device:** Android 13+ (`arm64-v8a`), recommended **Samsung Exynos with Xclipse GPU** (Exynos 2200 / 2400 / 1480 / 1580 — Xclipse 920 / 940 / 530 / 540). Other Vulkan 1.3 devices remain compatible via the intact upstream driver layer.
2. **GPU Driver (Required for Xclipse):** Install the latest **[radv-xclipse](https://github.com/JimVulkan/radv-xclipse)** Vulkan driver inside **Settings › Exynos › Exynos GPU driver** (Samsung's stock SPAL driver lacks `VK_EXT_map_memory_placed`).
3. **User-Supplied Files:** Add your own `prod.keys`, console firmware fonts, and legally backed-up game files inside **Settings › Library** and **Settings › Console**.
4. **In-Place Upgrade:** ExyDeck `1.0.0` updates existing `dev.nxnative.android.peanutsxclipse` installs cleanly in place without wiping built packs or save data.

---

## Supported Games (198 Titles)

ExyDeck `1.0.0` bundles all **198 game profiles** from Peanuts Native plus **DARK SOULS: REMASTERED** and **NieR:Automata Asia v1.0.2**. Tested Exynos/Xclipse titles are listed first:

<details open>
<summary><strong>View all 198 supported games (click to collapse)</strong></summary>

<br>

| Game | Title ID | Supported Updates | Exynos / Xclipse 540 Status |
|---|---|---|---|
| DARK SOULS: REMASTERED | `01004AB00A260000` | 1.0.3 | ✅ Tested — **30 FPS** (Out of the box) |
| NieR:Automata The End of YoRHa Edition (Asian release) | `0100B8E016F76000` | 1.0.2, 1.0.3 | ✅ Tested — **30 FPS** (Auto preset · v1.0.2 & v1.0.3) |
| Story of Seasons: Friends of Mineral Town | `0100ED400EEC2000` | 1.0.5 | ✅ Tested — **60 FPS** (Auto preset) |
| The Legend of Zelda: Breath of the Wild | `01007EF00011E000` | 1.6.0, 1.9.0 | ✅ Tested — **29–30 FPS** (Auto preset) |
| 13 Sentinels: Aegis Rim | `01003FC01670C000` | 1.10 | Supported (upstream profile) |
| Advance Wars 1+2: Re-Boot Camp | `0100300012F2A000` | 1.0.0 | Supported (upstream profile) |
| AI: THE SOMNIUM FILES - nirvanA Initiative | `0100713016CCC000` | 1.0.2 | Supported (upstream profile) |
| Animal Crossing: New Horizons | `01006F8002326000` | 3.0.3 | Supported (upstream profile) |
| AO Tennis 2 | `010047000E9AA000` | 1.7.0 | Supported (upstream profile) |
| ASTLIBRA Revision | `0100F8D01A06E000` | 1.1.0 | Supported (upstream profile) |
| Astral Chain | `01007300020FA000` | 1.0.1 | Supported (upstream profile) |
| BALL x PIT | `010086A022444000` | 1.293, 1.308 | Supported (upstream profile) |
| Batman: Arkham Asylum | `0100E870163CA000` | 1.0.0 | Supported (upstream profile) |
| Batman: Arkham Knight | `0100ACD0163D0000` | 1.0.5 | Supported (upstream profile) |
| Battle Brothers | `0100C5000F294000` | 1.14.0 | Supported (upstream profile) |
| Bayonetta | `010076F0049A2000` | 1.1 | Supported (upstream profile) |
| Bayonetta 2 | `01007960049A0000` | 1.2 | Supported (upstream profile) |
| Bayonetta 3 | `01004A4010FEA000` | 1.2.0 | Supported (upstream profile) |
| BioShock Infinite: The Complete Edition | `0100D560102C8000` | 1.0.1 | Supported (upstream profile) |
| Bluey: The Videogame | `01008C2019598000` | 1.0.13 | Supported (upstream profile) |
| Borderlands 3 Ultimate Edition | `01009970122E4000` | 1.0.3 | Supported (upstream profile) |
| Broforce | `010060A00B53C000` | 1.1.3167 | Supported (upstream profile) |
| Brotato | `01002EF01A316000` | 1.1.14.5a | Supported (upstream profile) |
| Burnout Paradise Remastered | `0100DBF01000A000` | 1.0.0 | Supported (upstream profile) |
| Captain Toad: Treasure Tracker | `01009BF0072D4000` | 1.4.2 | Supported (upstream profile) |
| Captain Tsubasa 2: World Fighters | `01009720213B0000` | 1.0.6 | Supported (upstream profile) |
| Captain Tsubasa: Rise of New Champions | `0100EAE010560000` | 1048576 | Supported (upstream profile) |
| Castlevania: Belmont's Curse | `0100BA4026E94000` | 1.1.0 | Supported (upstream profile) |
| Chained Echoes | `0100C510166F0000` | 1.41 | Supported (upstream profile) |
| Crash Bandicoot 4: It's About Time | `010073401175E000` | 1.2 | Supported (upstream profile) |
| Crash Bandicoot N. Sane Trilogy | `0100D1B006744000` | 1.0.0 | Supported (upstream profile) |
| Crash Team Racing Nitro-Fueled | `0100F9F00C696000` | 1.0.15 | Supported (upstream profile) |
| CRISIS CORE –FINAL FANTASY VII– REUNION | `01004BC0166CC000` | 1.0.0 | Supported (upstream profile) |
| Cult of the Lamb | `01002E7016C46000` | 1.5.28 | Supported (upstream profile) |
| DAVE THE DIVER | `010097F018538000` | 1.0.6.1267 | Supported (upstream profile) |
| Dead Cells | `0100646009FBE000` | 1.25.0 | Supported (upstream profile) |
| DEAD OR ALIVE Xtreme 3 Scarlet | `01009CC00C97C000` | 1.0.6 | Supported (upstream profile) |
| Demon Slayer -Kimetsu no Yaiba- The Hinokami Chronicles 2 | `0100AD80208A8000` | 1.80 | Supported (upstream profile) |
| Diablo III: Eternal Collection | `01001B300B9BE000` | 2.7.7.92380 | Supported (upstream profile) |
| Digimon Story Time Stranger | `010062E01FE0C000` | 1.2.2 | Supported (upstream profile) |
| Dispatch | `01008BA02525A000` | 1.0.19657 | Supported (upstream profile) |
| Donkey Kong Country Returns HD | `01009D901BC56000` | 1.1.0 | Supported (upstream profile) |
| Donkey Kong Country: Tropical Freeze | `0100C1F0051B6000` | 1.0.2 | Supported (upstream profile) |
| Doraemon Story of Seasons | `010073700E412000` | 1.1.0 | Supported (upstream profile) |
| Doraemon Story of Seasons: Friends of the Great Kingdom | `01009B50139A8000` | 1.3.0 | Supported (upstream profile) |
| Double Dragon Revive | `01006AE02236C000` | 1.0.0, N1.10 | Supported (upstream profile) |
| DRAGON BALL FIGHTERZ | `0100A250097F0000` | 1.0.0, 1.33 | Supported (upstream profile) |
| DRAGON BALL Z: KAKAROT + A NEW POWER AWAKENS SET | `010051C0134F8000` | 1.70 | Supported (upstream profile) |
| DRAGON BALL: Sparking! ZERO | `010035F022078000` | 1.0.0, 2.0.76 | Supported (upstream profile) |
| DRAGON QUEST I & II HD-2D Remake | `0100D7C01F254000` | 1.0.2 | Supported (upstream profile) |
| DRAGON QUEST III HD-2D Remake | `01003E601E324000` | 1.1.2 | Supported (upstream profile) |
| DRAGON QUEST VII Reimagined | `0100A9D01C446000` | 1.0.0, 1.1.0, 1.2.0 | Supported (upstream profile) |
| DRAGON QUEST XI S | `01006C300E9F0000` | 1.0.4 | Supported (upstream profile) |
| DreadOut 2 | `010032B01C6F2000` | 0.7 | Supported (upstream profile) |
| EA Sports FC 27 | `0100C49025D3E000` | 1.8d.6523, 1.8d.f570, 1.8f.2caf | Supported (upstream profile) |
| Europa | `0100C8E01DD16000` | 1.4.0 | Supported (upstream profile) |
| FANTASIAN Neo Dimension | `01001BB01E8E2000` | 1.0.0, 1.0.2 | Supported (upstream profile) |
| FANTASY LIFE i: The Girl Who Steals Time | `0100755017EE0000` | 1.5.0, 2.2.0 | Supported (upstream profile) |
| FINAL FANTASY (Pixel Remaster) | `01000EA014150000` | 1.2.0 | Supported (upstream profile) |
| FINAL FANTASY RESONANCE | `0100606026F12000` | 1.0.1 | Supported (upstream profile) |
| FINAL FANTASY RESONANCE (Asian release) | `0100B8A026F14000` | 1.0.1 | Supported (upstream profile) |
| FINAL FANTASY TACTICS - The Ivalice Chronicles | `010038B015560000` | 1.2.0, 1.4.0, 1.5.0 | Supported (upstream profile) |
| FINAL FANTASY XII THE ZODIAC AGE | `0100EB100AB42000` | 1.1.0 | Supported (upstream profile) |
| Fire Emblem Engage | `0100A6301214E000` | 2.0.0 | Supported (upstream profile) |
| Fire Emblem: Three Houses | `010055D009F78000` | 1.2.0 | Supported (upstream profile) |
| GrimGrimoire OnceMore | `0100189018E56000` | 1.0.0 | Supported (upstream profile) |
| Hades | `0100535012974000` | 1.0.38233 | Supported (upstream profile) |
| Hades II | `0100A00019DE0000` | 0.0.126424, 1.0.141667 | Supported (upstream profile) |
| Hogwarts Legacy | `0100F7E00C70E000` | 1.0.5 | Supported (upstream profile) |
| Hollow Knight | `0100633007D48000` | 1.5.12620 | Supported (upstream profile) |
| Hollow Knight: Silksong | `010013C00E930000` | 1.0.30000, 1.0.30000b, 1.1.33182 | Supported (upstream profile) |
| Hyrule Warriors: Age of Calamity | `01002B00111A2000` | 1.3.0, 1.4.1 | Supported (upstream profile) |
| Iconoclasts | `0100BC60099FE000` | 1.15p | Supported (upstream profile) |
| INAZUMA ELEVEN: Victory Road | `0100B36008F90000` | 7.0.0 | Supported (upstream profile) |
| Inscryption | `010027F017B12000` | 1.41.2 | Supported (upstream profile) |
| INSIDE | `0100D2D009028000` | 1.0.0, 1.0.3 | Supported (upstream profile) |
| Is This Seat Taken? | `0100B1F023E08000` | 1.0.1 | Supported (upstream profile) |
| K-Pop Rising - Dream to Shine | `0100C9302832C000` | 1.0.6962 | Supported (upstream profile) |
| Katamari Damacy REROLL | `0100D7000C2C6000` | 1.2 | Supported (upstream profile) |
| Kingdom Hearts Final Mix | `010090C022978001` | 1.0.0 | Supported (upstream profile) |
| Kingdom Hearts II Final Mix | `010090C022978003` | 1.0.0 | Supported (upstream profile) |
| Kirby and the Forgotten Land | `01004D300C5AE000` | 1.1.0 | Supported (upstream profile) |
| Kirby Star Allies | `01007E3006DDA000` | 4.0.0a | Supported (upstream profile) |
| Kirby's Return to Dream Land Deluxe | `01006B601380E000` | 1.0.0 | Supported (upstream profile) |
| LEGO 2K Drive | `0100739018020000` | 1.17 | Supported (upstream profile) |
| LEGO CITY UNDERCOVER | `010085500130A000` | 1.0.3 | Supported (upstream profile) |
| LEGO MARVEL Super Heroes | `01006F600FFC8000` | 1.0.1 | Supported (upstream profile) |
| Luigi's Mansion 3 | `0100DCA0064A6000` | 1.4.0 | Supported (upstream profile) |
| Mario & Luigi: Brothership | `01006D0017F7A000` | 1.0.1 | Supported (upstream profile) |
| Mario + Rabbids Kingdom Battle | `010067300059A000` | 1.9.589692 | Supported (upstream profile) |
| Mario Kart 8 Deluxe | `0100152000022000` | 4.0.0, 4.0.1 | Supported (upstream profile) |
| Mario Tennis Aces | `0100BDE00862A000` | 3.1.0 | Supported (upstream profile) |
| Mario vs. Donkey Kong | `0100B99019412000` | 1.0.0, 1.0.1 | Supported (upstream profile) |
| Master Detective Archives: RAIN CODE | `0100149019460000` | 1.4.0 | Supported (upstream profile) |
| Mega Man 11 | `0100B0C0086B0000` | 1.0.1 | Supported (upstream profile) |
| Mega Man Star Force Legacy Collection | `0100C99024EDE000` | 1.0.1 | Supported (upstream profile) |
| Melatonin | `010012301932A000` | 231013_2 | Supported (upstream profile) |
| Metroid Dread | `010093801237C000` | 2.1.0 | Supported (upstream profile) |
| Metroid Prime Remastered | `010012101468C000` | 1.0.0 | Supported (upstream profile) |
| Mighty Morphin Power Rangers: Rita's Rewind | `0100CAC01C2E4000` | 1.0.7 | Supported (upstream profile) |
| Mina the Hollower | `0100DCD01F306000` | 1.0.0 | Supported (upstream profile) |
| Minecraft Dungeons II | `0100A7C01B792000` | 1.1.3.0 | Supported (upstream profile) |
| Monster Hunter Rise | `0100B04011742000` | 16.0.2 | Supported (upstream profile) |
| Monster Hunter Stories 2: Wings of Ruin | `0100E21011446000` | 1.5.2, 1.6.1 | Supported (upstream profile) |
| Monster Sanctuary | `0100A0F00DA68000` | 2.1.0 | Supported (upstream profile) |
| MotoGP 25 | `01006C7021024000` | 1.0.4 | Supported (upstream profile) |
| My Time at Sandrock | `0100B63016916000` | 1.4.2.0 | Supported (upstream profile) |
| NARUTO X BORUTO Ultimate Ninja STORM CONNECTIONS | `01005A20190A6000` | 1.70 | Supported (upstream profile) |
| NARUTO X BORUTO Ultimate Ninja STORM CONNECTIONS (US release) | `0100D2D0190A4000` | 1.70 | Supported (upstream profile) |
| NBA 2K26 | `0100CBF022E18000` | 1.03, 1.10 | Supported (upstream profile) |
| New Pokémon Snap | `0100F4300BF2C000` | v0 | Supported (upstream profile) |
| No More Heroes 3 | `01007C600EB42000` | 1.1.1 | Supported (upstream profile) |
| OCTOPATH TRAVELER | `010057D006492000` | 1.0.5 | Supported (upstream profile) |
| OCTOPATH TRAVELER 0 | `01005270232F2000` | 1.0.5 | Supported (upstream profile) |
| OCTOPATH TRAVELER II | `0100A3501946E000` | 1.1.1 | Supported (upstream profile) |
| Once Upon a Katamari | `0100BDF0197C8000` | 2.0.2 | Supported (upstream profile) |
| One Piece Odyssey Deluxe Edition | `0100D9601A994000` | 1.0.0 | Supported (upstream profile) |
| One Piece: Pirate Warriors 4 | `01008FE00E2F6000` | 1.0.0, 1.8.7 | Supported (upstream profile) |
| Ori and the Blind Forest: Definitive Edition | `010061D00DB74000` | 1.0.2 | Supported (upstream profile) |
| Ori and the Will of the Wisps | `01008DD013200000` | 1.2.1 | Supported (upstream profile) |
| Outer Wilds | `01003DC0144B6000` | 1.1.14, 1.1.15.1027 | Supported (upstream profile) |
| Paper Mario: The Thousand-Year Door | `0100ECD018EBE000` | 1.0.1 | Supported (upstream profile) |
| Pepper Grinder | `0100B98019068000` | 1.0.4 | Supported (upstream profile) |
| Persona 4 Golden | `010062B01525C000` | 1.0.2 | Supported (upstream profile) |
| Persona 5 Royal | `01005CA01580E000` | 1.0.2 | Supported (upstream profile) |
| PICROSS S | `0100BA0003EEA000` | 1.6.2 | Supported (upstream profile) |
| PICROSS S GENESIS & Master System edition | `010089701567A000` | 1.1.0 | Supported (upstream profile) |
| PICROSS S2 | `0100C9600A88E000` | 1.5.3 | Supported (upstream profile) |
| PICROSS S3 | `010079200D330000` | 1.5.3 | Supported (upstream profile) |
| PICROSS S4 | `0100C250115DC000` | 1.4.2 | Supported (upstream profile) |
| PICROSS S5 | `0100AC30133EC000` | 1.3.2 | Supported (upstream profile) |
| PICROSS S6 | `010025901432A000` | 1.3.0 | Supported (upstream profile) |
| PICROSS S7 | `01009B2016104000` | 1.2.0 | Supported (upstream profile) |
| PICROSS S8 | `01002CE017D26000` | 1.0.0 | Supported (upstream profile) |
| PICROSS S9 | `010021A0197BA000` | 1.0.0 | Supported (upstream profile) |
| Pokémon Brilliant Diamond | `0100000011D90000` | 1.3.0 | Supported (upstream profile) |
| Pokémon Legends: Arceus | `01001F5010DFA000` | 1.1.1 | Supported (upstream profile) |
| Pokémon Legends: Z-A | `0100F43008C44000` | 2.0.2 | Supported (upstream profile) |
| Pokémon Mystery Dungeon: Rescue Team DX | `01003D200BAA2000` | 1.0.0 | Supported (upstream profile) |
| Pokémon Scarlet | `0100A3D008C5C000` | 4.0.0 | Supported (upstream profile) |
| Pokémon Shield | `01008DB008C2C000` | 1.3.2 | Supported (upstream profile) |
| Pokémon Shining Pearl | `010018E011D92000` | 1.3.0 | Supported (upstream profile) |
| Pokémon Sword | `0100ABF008968000` | 1.3.2 | Supported (upstream profile) |
| Pokémon Violet | `01008F6008C5E000` | 4.0.0 | Supported (upstream profile) |
| Pokémon: Let's Go, Eevee! | `0100187003A36000` | 1.0.2 | Supported (upstream profile) |
| Pokémon: Let's Go, Pikachu! | `010003F003A34000` | 1.0.2 | Supported (upstream profile) |
| Professor Layton and the New World of Steam | `01007E301AA90000` | 1.0.1 | Supported (upstream profile) |
| Red Dead Redemption | `01007820196A6000` | 1.0.7 | Supported (upstream profile) |
| Resident Evil 4 | `010099A00BC1E000` | 131072 | Supported (upstream profile) |
| Resident Evil 6 | `01002A000CD48000` | 2.0.0 | Supported (upstream profile) |
| Rhythm Heaven Groove | `0100D9F01D474000` | 1.0.0 | Supported (upstream profile) |
| Sea of Stars | `01008C0016544000` | 1.0.45861, 2.0.59001, 3.0.60151 | Supported (upstream profile) |
| SHIN MEGAMI TENSEI V: Vengeance | `010069C01AB82000` | 1.0.3 | Supported (upstream profile) |
| SONIC X SHADOW GENERATIONS | `01005EA01C0FC000` | 1.1.0 | Supported (upstream profile) |
| SPY×ANYA: Operation Memories | `010089B01AB44000` | 1.0.1 | Supported (upstream profile) |
| Star Ocean The Second Story R | `010065301A2E0000` | 1.1.0 | Supported (upstream profile) |
| STEINS;GATE RE:BOOT | `01008BC024FDE000` | 1.0.3, 1.0.4 | Supported (upstream profile) |
| Steven Universe: Save the Light | `010008C00B2F2000` | 1.0.2 | Supported (upstream profile) |
| Steven Universe: Unleash the Light | `0100599012F08000` | 4.0.2 | Supported (upstream profile) |
| Story of Seasons: A Wonderful Life | `010076801929A000` | 1.0.2 | Supported (upstream profile) |
| STORY OF SEASONS: Grand Bazaar | `0100DAE01E4C8000` | v655360 | Supported (upstream profile) |
| Stray | `010075101EF84000` | 1.0.0 | Supported (upstream profile) |
| Super Mario 3D World + Bowser's Fury | `010028600EBDA000` | 1.2.2 | Supported (upstream profile) |
| Super Mario Bros. Wonder | `010015100B514000` | 1.2.0, 1.2.1 | Supported (upstream profile) |
| Super Mario Odyssey | `0100000000010000` | 1.3.0, 1.4.1 | Supported (upstream profile) |
| Super Mario RPG | `0100BC0018138000` | 1.0.1 | Supported (upstream profile) |
| Super Smash Bros. Ultimate | `01006A800016E000` | 13.0.5 | Supported (upstream profile) |
| Tales of Eternia Remastered | `010006E0230AC000` | 2.1.0 | Supported (upstream profile) |
| Tetris Effect: Connected | `0100DE501433A000` | 2.0.2.2 | Supported (upstream profile) |
| The Binding of Isaac: Afterbirth+ | `010021C000B6A000` | 1.7.9b | Supported (upstream profile) |
| THE HOUSE OF THE DEAD 2: Remake | `01007A3024D10000` | 1.0.0, 1.0.2 | Supported (upstream profile) |
| THE HOUSE OF THE DEAD: Remake | `010088401495E000` | 1.0.0, 1.1.0 | Supported (upstream profile) |
| The Hundred Line -Last Defense Academy- | `010093C0215B4000` | 1.2.1 | Supported (upstream profile) |
| The Legend of Heroes: Trails beyond the Horizon | `01007B102141A000` | 1.0.6 | Supported (upstream profile) |
| The Legend of Heroes: Trails through Daybreak II | `0100F6701FED4000` | 1.0.0 | Supported (upstream profile) |
| The Legend of Zelda: Echoes of Wisdom | `01008CF01BAAC000` | 1.1.0 | Supported (upstream profile) |
| The Legend of Zelda: Link's Awakening | `01006BB00C6F0000` | 1.1.0 | Supported (upstream profile) |
| The Legend of Zelda: Skyward Sword HD | `01002DA013484000` | 1.0.1 | Supported (upstream profile) |
| The Legend of Zelda: Tears of the Kingdom | `0100F2C0115B6000` | 1.4.3 | Supported (upstream profile) |
| The Witcher 3: Wild Hunt — Complete Edition | `01003D100E9C6000` | 4.04b | Supported (upstream profile) |
| Tiebreak: Official Game of the ATP and WTA | `010008301AA96000` | 1.5.0 | Supported (upstream profile) |
| Tomodachi Life: Living the Dream | `010051F0207B2000` | 1.0.4 | Supported (upstream profile) |
| Trails in the Sky 1st Chapter | `01002C9022770000` | 1.0.7, 1.0.8 | Supported (upstream profile) |
| Trails in the Sky 2nd Chapter | `01007A2027548000` | 1.0.3 | Supported (upstream profile) |
| TRIANGLE STRATEGY | `0100CC80140F8000` | 1.1.1 | Supported (upstream profile) |
| TUNIC | `0100DA801624E000` | 1.0.3 | Supported (upstream profile) |
| Unicorn Overlord | `010069401ADB8000` | 1.05 | Supported (upstream profile) |
| Untitled Goose Game | `010082400BCC6000` | 458752 | Supported (upstream profile) |
| Viewfinder | `0100F9D023176000` | 1.0.0 | Supported (upstream profile) |
| WarioWare: Get It Together! | `0100563010E0C000` | 1.0.0 | Supported (upstream profile) |
| We Love Katamari REROLL + Royal Reverie | `010089D018D18000` | 1.0.2, 1.0.3 | Supported (upstream profile) |
| Xenoblade Chronicles 2 | `0100E95004038000` | 2.1.0 | Supported (upstream profile) |
| Xenoblade Chronicles 3 | `010074F013262000` | 2.2.1 | Supported (upstream profile) |
| Xenoblade Chronicles X: Definitive Edition | `0100453019AA8000` | 1.0.2 | Supported (upstream profile) |
| Xenoblade Chronicles: Definitive Edition | `0100FF500E34A000` | 1.1.2 | Supported (upstream profile) |
| Yoru, Tomosu | `0100C2901153C000` | Base game (v0) | Supported (upstream profile) |
| Yoshi's Crafted World | `01006000040C2000` | 1.0.1 | Supported (upstream profile) |
| Ōkami HD | `0100276009872000` | 1.0.0 | Supported (upstream profile) |

</details>

---

## Building from Source

```bash
cd android/app
./gradlew apk   -PnxApp=peanuts   -PnxAppId=peanutsxclipse   -PnxVersion=1.0.0   -PnxLabel="ExyDeck"
```

---

## Credits &amp; License

ExyDeck stands on the shoulders of awesome open-source projects:

- **[Peanuts Native](https://github.com/igawa6/peanuts-native)** by `igawa6` &amp; contributors (`GPL-3.0-or-later`)
- **[Banana Native](https://git.eden-emu.dev/moceure/BananaNative)** by `moceure` (`GPL-3.0-or-later`)
- **[nxnative](https://github.com/seedds/nxnative)** by `seedds` (`MIT`)
- **[radv-xclipse](https://github.com/JimVulkan/radv-xclipse)** by `JimVulkan` (Mesa RADV for Samsung Xclipse GPUs)
- Additional third-party components listed in [`android/NOTICE.md`](android/NOTICE.md) and [`dm/third_party/README.md`](dm/third_party/README.md).

Licensed under the **GNU General Public License v3.0 or later (`GPL-3.0-or-later`)**.
