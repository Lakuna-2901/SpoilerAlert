# Changelog

## 1.1.7-lakuna.1

- Ported SpoilerAlert 1.1.7 to Paper 1.21.1 (Java 21, api-version 1.21).
- BlockTyperPlugin framework dependency (not on a public Maven repo) replaced with in-plugin Bukkit implementations: localization from the bundled ResourceBundles, player helper, perishable-block storage in perishable-blocks.yml, and the 7 config recipes registered as Bukkit shaped recipes (salted foods require an ExactChoice coarse-salt item). Item NBT tags became PersistentDataContainer entries, so pre-port items lose expiration dates. Continuous item-name translation is not reproduced. Shelf-life config material names modernized (COOKED_FISH->COOKED_COD etc.).
- License text bundled into the jar.
- Fix: shaped recipes use blank slots instead of AIR ingredients (enable failure found in survival2 test).
