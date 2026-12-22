# Conditional Blades

Four craftable swords respond to storms, moonlight, altitude and wounded enemies.

[Download the Forge JAR](https://github.com/softlys/conditional-blades/releases/download/v1.1.0/conditional_blades-1.1.0.jar) · [Java source and tests](src/main/java/dev/softlys/conditional_blades/ConditionalBlades.java)

![Conditional Blades art](art/items.gif)

[Technical audit](docs/AUDIT.md) · [Design case](docs/CASE_STUDY.md) · [Test record](QA_REPORT.md) · [Release notes](CHANGELOG.md)

## What's new in 1.1

Watch for the charged prompt after hit nine. On hit ten, strike normally for double damage or crouch-hit to push back visible, non-allied monsters within four blocks and slow them for two seconds. Each choice spends the charge. Storm arcs require sight from the struck target.

## Play

Use **Minecraft Java 1.20.1**, **Forge 47.4.20** and Java 17. Copy the JAR into the mods directory of your Forge profile. For multiplayer install the same version on the server and clients. Try it in a new test world first. This mod runs independently and requires no other gameplay mods. Replace any previous version before launching.

Use a direct melee hit. Each sword has iron-tier base stats and stores its own charge. The tenth standing hit doubles the event damage and resets the counter. Each sword has its own animated sprite.

- Stormblade discharges two points of magic damage into nearby monsters during thunder, without igniting terrain.
- Moonfang marks undead on full-moon nights and deals 50% extra damage to them.
- Bloodthorn deals a 75% finishing bonus below half health.
- Frostbrand slows enemies above Y=100 or in a freezing biome for four seconds.

Try `/weather thunder` and strike a zombie next to a second one. For Moonfang test `/time set 18000` in the Overworld on day zero.

## Crafting

Use a shapeless recipe on a crafting table. Each line makes one item.

- **Stormblade** — iron sword + lightning rod. Test with `/give @s conditional_blades:stormblade`.
- **Moonfang** — iron sword + phantom membrane. Test with `/give @s conditional_blades:moonfang`.
- **Bloodthorn** — iron sword + redstone block. Test with `/give @s conditional_blades:bloodthorn`.
- **Frostbrand** — iron sword + packed ice. Test with `/give @s conditional_blades:frostbrand`.

## Build and verification

Install JDK 17 and Gradle 8.8. From the repository root run

```sh
gradle build
gradle runGameTestServer
```

The first build downloads Forge and the official mappings. The reobfuscated mod is in `build/libs/conditional_blades-1.1.0.jar`. The GameTest server uses the included 5 × 5 fixture. See the QA report for coverage and outstanding playtests.

## Art and sound

The preview above uses the shipped pixel artwork. The editable palette, layer coordinates and three-note score are in [art/source](art/source). The mod loads its finished resources from [src/main/resources](src/main/resources). See the [contribution guide](CONTRIBUTING.md) to regenerate them.
