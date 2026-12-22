# Conditional Blades technical audit

## Gameplay and balance

One automatic burst made every tenth hit identical. Moving the decision to the last strike keeps existing sword charge data and lets the wielder trade damage for breathing room. A sweeping attack can raise the counter on several enemies.

## Performance and compatibility

The server queries nearby monsters only on an active storm proc or a charged repel. Team checks protect allies. Existing enchantments and armor can still change final damage.

## Presentation

Each of the 4 registered item models has a four-frame 16 × 16 texture strip with its own local resource path. A synthesized Vorbis cue has an English subtitle. Existing Minecraft animations, particle types and entity or block renderers are retained where applicable. There is no custom screen, entity model or replacement block skin. Gameplay feedback uses Minecraft's existing display and effects.

## Remaining risk

Charge two swords separately. Trigger a crouched hit beside a wall with one zombie behind it and another by the attacker. Check the visible zombie moves, the hidden one stays put and the second sword retains its charge.

See the [verification record](../QA_REPORT.md) before treating the release as playtested. No frame-rate, tick-time or large-server benchmarks have been collected.
