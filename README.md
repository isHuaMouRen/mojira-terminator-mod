# Mojira Terminator

Fabric mod project aimed at fixing multiple long-standing Minecraft Java
Edition bugs tracked on Mojira. Fixes are added by Minecraft-version module;
the project is not limited to a single issue. The `26.4` module currently
includes the fix for [MC-14](https://bugs.mojang.com/browse/MC/issues/MC-14).

## Current fix: MC-14 — overlapping minecarts retain momentum

### Vanilla behavior in Minecraft 26.4

The relevant code is `AbstractMinecart.push(Entity)` and its private
`pushOtherMinecart(...)` method. `push(Entity)` runs on the logical server and
skips the minecart-specific response when the horizontal center distance
squared is below `1.0E-4`, so exactly coincident carts do not normalize a zero
position difference there.

For minecarts that pass that distance check, `pushOtherMinecart` normally
reduces both carts' horizontal movement to 20%, adds their average movement
back to both carts, and adds opposite position-based impulses. Furnace
minecarts take separate branches. Both the old and experimental minecart
movement behaviors can find nearby minecarts and invoke entity pushing. If a
pair is still overlapping and is processed again after its velocities have
changed, the vanilla averaging and impulse logic can run again before the
carts separate, repeatedly modifying their momentum.

### Fix

`AbstractMinecartMixin` injects at the start of `pushOtherMinecart(...)`. It
allows the original collision response only when the relative horizontal
velocity along the center-to-center normal indicates that the carts are
approaching. A pair that is already separating or has no closing relative
motion does not get another impulse. This retains vanilla collision behavior
for approaching carts, including opposing carts and faster carts catching
slower carts, and leaves the original furnace-cart branches intact.

When centers are indistinguishable, the check uses relative movement or a
stable entity-ID-based axis rather than random jitter. Non-finite velocity or
position inputs are rejected by this collision response; the fix does not
clamp ordinary minecart speed. It uses no global entity cache and runs on the
server-side collision path.

### Validation and limitations

The project targets Minecraft 26.4, Java 25, Fabric Loader 0.20.1, and Fabric
API 0.169.4+26.4. Dependencies were not upgraded for this fix.

Build with:

```sh
./gradlew :26.4:build
```

In-game validation should include the original seven-minecart reproduction,
same-direction carts at similar speeds, faster rear carts catching slower
ones, head-on collisions, fully overlapping carts, pushing a pile off rails,
mixed TNT/ordinary carts, and a large pile (about 150 carts). Check that carts
separate without growing momentum, that normal rail and powered-rail
movement is unchanged, and that no velocity becomes NaN or infinite. Test
both a dedicated server and a client world.

These in-game scenarios have not been run as part of this source change; a
successful build verifies compilation and packaged Mixin metadata, not the
runtime physics or server/client behavior.
