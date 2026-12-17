# ExampleBlockTyperPlugin
Bukkit/Spigot plugin which uses the BlockTyperPlugin framework for logging and recipe creation.


## Paper 1.21.1 port (1.1.7-lakuna.1)

Revival port of SpoilerAlert 1.1.7 to Paper 1.21.1 / Java 21 by Lakuna. BlockTyperPlugin framework dependency (not on a public Maven repo) replaced with in-plugin Bukkit implementations: localization from the bundled ResourceBundles, player helper, perishable-block storage in perishable-blocks.yml, and the 7 config recipes registered as Bukkit shaped recipes (salted foods require an ExactChoice coarse-salt item). Item NBT tags became PersistentDataContainer entries, so pre-port items lose expiration dates. Continuous item-name translation is not reproduced. Shelf-life config material names modernized (COOKED_FISH->COOKED_COD etc.).
Original license text is kept in the repository and bundled into the jar. Not yet verified on a real client.
