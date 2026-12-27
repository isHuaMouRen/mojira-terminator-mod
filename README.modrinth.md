# Mojira Terminator

[View this project on Github](https://github.com/isHuaMouRen/mojira-terminator-mod)

---

This mod focuses on fixing long-standing, unresolved, or reopened issues from the Mojira bug tracker.

## Compatibility

* **Minecraft**: `26.4`
* **Fabric Loader**: `0.20.1` or higher
* **Fabric API**: Required
* **Java**: `25`
* **Environment**: Server and Client

## Implemented Fixes

| Mojira | Fix Description |
| - | - |
| [MC-14](https://bugs.mojang.com/browse/MC-14) | Prevents overlapping minecarts from continuously exchanging momentum when they are not in close proximity to each other. |
| [MC-577](https://bugs.mojang.com/browse/MC-577) | Allows mouse buttons to be bound to actions such as closing the inventory, cycling the hotbar, and dropping items. |
| [MC-957](https://bugs.mojang.com/browse/MC-957) | Updates the entire connected network of powered rails when a Redstone power source is added or removed (within an 8-block activation range). |
| [MC-1691](https://bugs.mojang.com/browse/MC-1691) | Ensures that particles generated when running or falling onto thin blocks are based on the block actually supporting the entity, rather than the block directly beneath it. |
| [MC-4490](https://bugs.mojang.com/browse/MC-4490) | Corrects the attachment point of the fishing line to the fishing rod in the player's hand when crouching in third-person view. |
| [MC-6311](https://bugs.mojang.com/browse/MC-6311) | Reverses the direction of a minecart when it encounters a full collision block or a Redstone block in front of a powered rail, while preserving its vertical and other motion components. | |
| [MC-6637](https://bugs.mojang.com/browse/MC-6637) | Replacing a finished potion bottle in a brewing stand triggers the potion-brewing progress. |
| [MC-6979](https://bugs.mojang.com/browse/MC-6979) | Old player markers are removed from the map when a player switches dimensions. |

## License

This project is released under the [GPL-3.0 License](https://www.gnu.org/licenses/gpl-3.0-standalone.html).
