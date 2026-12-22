# Conditional Blades

**Melee combat** · Independent portfolio project · [Repository](https://github.com/softlys/conditional-blades)

Four craftable swords respond to storms, moonlight, altitude and wounded enemies.

![Asset preview](../art/items.gif)

*Preview of the mod artwork. A gameplay capture is still pending.*

## Role and design

Project scope covers gameplay design, server-side implementation, resource production and regression testing. This is a personal project with no employment or production deployment claim.

Watch for the charged prompt after hit nine. On hit ten, strike normally for double damage or crouch-hit to push back visible, non-allied monsters within four blocks and slow them for two seconds. Each choice spends the charge. Storm arcs require sight from the struck target.

## Engineering decision

One automatic burst made every tenth hit identical. Moving the decision to the last strike keeps existing sword charge data and lets the wielder trade damage for breathing room. A sweeping attack can raise the counter on several enemies.

The implementation targets Minecraft Java 1.20.1 with Java 17, Forge 47.4.20, Gradle 8.8 and the GameTest framework. See [the implementation and tests](../src/main/java/dev/softlys/conditional_blades/ConditionalBlades.java) for the exact rules.

## Evidence

The Forge GameTest server passed all three required tests. See [QA_REPORT.md](../QA_REPORT.md) for what was checked, and [the audit](AUDIT.md) for constraints and follow-up work.
