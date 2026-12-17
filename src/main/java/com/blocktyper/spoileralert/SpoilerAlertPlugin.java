package com.blocktyper.spoileralert;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import com.blocktyper.spoileralert.commands.HungerCommand;
import com.blocktyper.spoileralert.commands.SetDayCommand;
import com.blocktyper.spoileralert.commands.SpoilDateCommand;
import com.blocktyper.spoileralert.listeners.BlockBreakListener;
import com.blocktyper.spoileralert.listeners.BlockPlaceListener;
import com.blocktyper.spoileralert.listeners.CakeListener;
import com.blocktyper.spoileralert.listeners.CraftListener;
import com.blocktyper.spoileralert.listeners.FoodEatListener;
import com.blocktyper.spoileralert.listeners.FurnaceListener;
import com.blocktyper.spoileralert.listeners.InventoryClickListener;
import com.blocktyper.spoileralert.listeners.InventoryOpenListener;
import com.blocktyper.spoileralert.listeners.PickupListener;
import com.blocktyper.spoileralert.listeners.PlayerTradeListener;
/**
 * Paper 1.21.1 revival port. The original depended on the author's
 * BlockTyperPlugin framework (com.blocktyper:blocktyperplugin:1.16.5),
 * which is not published to a public Maven repository. The small surface
 * actually used (localization, player helper, logging, perishable-block
 * storage, recipe registration) is reimplemented here on the Bukkit API;
 * item NBT tags became PersistentDataContainer entries.
 */
public class SpoilerAlertPlugin extends JavaPlugin {
    public static final String RECIPES_KEY = "MAGIC_DOORS_RECIPE_KEY";
    public static final String NBT_DATE_FORMAT = "MM/dd/yyyy";
    public static final String DEFAULT_INTERNATIONAL_DATE_FORMAT = "d/M/y";
    public static final String RESOURCE_NAME = "com.blocktyper.spoileralert.resources.SpoilerAlertMessages";
    private final PlayerHelper playerHelper = new PlayerHelper();

    @Override public void onEnable() {
        saveDefaultConfig();
        registerRecipes();
        new BlockBreakListener(this); new BlockPlaceListener(this); new CakeListener(this);
        new CraftListener(this); new FoodEatListener(this); new FurnaceListener(this);
        new InventoryClickListener(this); new PickupListener(this); new InventoryOpenListener(this);
        if (getConfig().getBoolean(ConfigKeyEnum.BLOCK_SPOILED_TRADES.getKey(), true)) new PlayerTradeListener(this);
        new SpoilDateCommand(this); new SetDayCommand(this); new HungerCommand(this);
    }
    public PlayerHelper getPlayerHelper() { return playerHelper; }
    public void warning(String msg) { getLogger().warning(msg); }
    public void debugInfo(String msg) { if (getConfig().getBoolean("debug", false)) getLogger().info("[debug] " + msg); }
    public ResourceBundle getBundle(Locale locale) { return ResourceBundle.getBundle(RESOURCE_NAME, locale); }
    public String getLocalizedMessage(String key, HumanEntity player) {
        Locale locale = player instanceof Player ? ((Player) player).locale()
                : Locale.forLanguageTag(getConfig().getString("locale", "en"));
        try {
            String v = getBundle(locale).getString(key);
            if (v != null && !v.isEmpty()) return v;
        } catch (MissingResourceException ignored) { }
        String fallback = getConfig().getString("messages." + key + ".fallback");
        return fallback != null ? fallback : key;
    }
    public String getPlayerDateFormat(HumanEntity player) {
        String fmt = getConfig().getString(ConfigKeyEnum.DATE_FORMAT.getKey() + "." + playerHelper.getLocale(player), null);
        if (fmt == null) fmt = getConfig().getString(ConfigKeyEnum.DATE_FORMAT.getKey() + "." + playerHelper.getLanguage(player), DEFAULT_INTERNATIONAL_DATE_FORMAT);
        return fmt == null || fmt.isEmpty() ? DEFAULT_INTERNATIONAL_DATE_FORMAT : fmt;
    }
    public NamespacedKey key(String name) { return new NamespacedKey(this, name.toLowerCase(Locale.ROOT)); }
    public ItemStack recipeItem(Material mat, String recipeKey, String displayName, int amount) {
        ItemStack item = new ItemStack(mat, amount);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.RESET + displayName);
        meta.getPersistentDataContainer().set(key(RECIPES_KEY), PersistentDataType.STRING, recipeKey);
        item.setItemMeta(meta);
        return item;
    }
    private void registerRecipes() {
        ItemStack coarseSalt = recipeItem(Material.SUGAR, "coarse-salt", "Coarse Salt", 4);
        ShapedRecipe salt = new ShapedRecipe(key("coarse_salt"), coarseSalt);
        salt.shape("AWA", "ACA", "ASA");
        salt.setIngredient('A', Material.AIR); salt.setIngredient('W', Material.WATER_BUCKET);
        salt.setIngredient('C', Material.COAL); salt.setIngredient('S', Material.SAND);
        Bukkit.addRecipe(salt);
        ShapedRecipe candy = new ShapedRecipe(key("candy_apple"), recipeItem(Material.APPLE, "candy-apple", "Candy Apple", 1));
        candy.shape("RSR", "SAS", "RTR");
        candy.setIngredient('R', Material.AIR); candy.setIngredient('S', Material.SUGAR);
        candy.setIngredient('A', Material.APPLE); candy.setIngredient('T', Material.STICK);
        Bukkit.addRecipe(candy);
        ItemStack saltOne = recipeItem(Material.SUGAR, "coarse-salt", "Coarse Salt", 1);
        Object[][] salted = {
            {"salted-beef", Material.COOKED_BEEF, "Salted Beef"},
            {"salted-pork", Material.COOKED_PORKCHOP, "Salted Pork"},
            {"salted-fish", Material.COOKED_COD, "Salted Fish"},
            {"salted-chicken", Material.COOKED_CHICKEN, "Salted Chicken"},
            {"salted-mutton", Material.COOKED_MUTTON, "Salted Mutton"}};
        for (Object[] s : salted) {
            ShapedRecipe r = new ShapedRecipe(key(((String) s[0]).replace('-', '_')),
                    recipeItem((Material) s[1], (String) s[0], (String) s[2], 1));
            r.shape("ASA", "SBS", "ASA");
            r.setIngredient('A', Material.AIR);
            r.setIngredient('S', new RecipeChoice.ExactChoice(saltOne));
            r.setIngredient('B', (Material) s[1]);
            Bukkit.addRecipe(r);
        }
    }
    // Perishable-block storage (framework setData/getTypeData replacement)
    private File perishableFile() { return new File(getDataFolder(), "perishable-blocks.yml"); }
    public PerishableBlockRepo loadPerishableBlockRepo() {
        PerishableBlockRepo repo = new PerishableBlockRepo();
        Map<String, PerishableBlock> map = new HashMap<>();
        repo.setMap(map);
        if (perishableFile().exists()) {
            FileConfiguration cfg = YamlConfiguration.loadConfiguration(perishableFile());
            for (String id : cfg.getKeys(false)) {
                PerishableBlock b = new PerishableBlock();
                b.setId(id); b.setExpirationDate(cfg.getString(id));
                try {
                    String[] parts = id.split(":", 2); String[] xyz = parts[1].split(",");
                    b.setWorld(parts[0]); b.setX(Integer.parseInt(xyz[0])); b.setY(Integer.parseInt(xyz[1])); b.setZ(Integer.parseInt(xyz[2]));
                } catch (Exception ignored) { }
                map.put(id, b);
            }
        }
        return repo;
    }
    public void savePerishableBlockRepo(PerishableBlockRepo repo) {
        try {
            getDataFolder().mkdirs();
            YamlConfiguration cfg = new YamlConfiguration();
            if (repo != null && repo.getMap() != null)
                repo.getMap().forEach((id, b) -> cfg.set(id, b.getExpirationDate()));
            cfg.save(perishableFile());
        } catch (IOException e) { warning("Could not save perishable blocks: " + e.getMessage()); }
    }
    public static class PlayerHelper {
        public String getLocale(HumanEntity player) {
            return player instanceof Player ? ((Player) player).locale().toString().toLowerCase(Locale.ROOT) : "en_us";
        }
        public String getLanguage(HumanEntity player) {
            return player instanceof Player ? ((Player) player).locale().getLanguage() : "en";
        }
        public ItemStack getItemInHand(Player player) { return player.getInventory().getItemInMainHand(); }
        public void tryToFitItemInPlayerInventory(ItemStack item, HumanEntity player) {
            if (item == null) return;
            player.getInventory().addItem(item).values()
                .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        }
    }
}
