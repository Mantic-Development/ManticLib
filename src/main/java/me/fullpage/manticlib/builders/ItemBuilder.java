package me.fullpage.manticlib.builders;

import me.fullpage.manticlib.ManticLib;
import me.fullpage.manticlib.gui.GuiItem;
import me.fullpage.manticlib.string.ManticString;
import me.fullpage.manticlib.string.Txt;
import me.fullpage.manticlib.utils.GlowEnchant;
import me.fullpage.manticlib.utils.ReflectionUtils;
import me.fullpage.manticlib.utils.SkullUtils;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;

/**
 * This is a chainable builder for {@link ItemStack}s in {@link Bukkit}
 * <br>
 * Example Usage:<br>
 * {@code ItemStack is = new ItemBuilder(Material.LEATHER_HELMET).amount(2).data(4).durability(4).enchantment(Enchantment.ARROW_INFINITE).enchantment(Enchantment.LUCK, 2).name(ChatColor.RED + "the name").lore(ChatColor.GREEN + "line 1").lore(ChatColor.BLUE + "line 2").color(Color.MAROON);
 *
 * @author MiniDigger, computerwizjared
 * @version 1.2
 */
public class ItemBuilder extends ItemStack {

    public static ItemBuilder from(@NotNull Material material) {
        return new ItemBuilder(material);
    }

    public static ItemBuilder from(@NotNull ItemStack itemStack) {
        return new ItemBuilder(itemStack);
    }

    public static ItemBuilder fromBase64(@NotNull String base64) {
        return new ItemBuilder(SkullUtils.getSkull(base64));
    }

    private static Method setEnchantmentGlintOverride = null;

    public static boolean hasGlintOverride() {
        return setEnchantmentGlintOverride != null;
    }

    static {
        try {
            setEnchantmentGlintOverride = ItemMeta.class.getDeclaredMethod("setEnchantmentGlintOverride", Boolean.class);
        } catch (Throwable e) {
            setEnchantmentGlintOverride = null;
        }
    }

    /**
     * Initializes the builder with the given {@link Material}
     *
     * @param mat the {@link Material} to start the builder from
     * @since 1.0
     */
    public ItemBuilder(final Material mat) {
        super(normalizeLegacyMaterial(mat));
    }

    private static Material normalizeLegacyMaterial(final Material material) {
        if (material == null || !material.name().startsWith("LEGACY_")) {
            return material;
        }

        try {
            return Material.valueOf(material.name().substring("LEGACY_".length()));
        } catch (IllegalArgumentException ignored) {
            return material;
        }
    }

    /**
     * Inits the builder with the given {@link ItemStack}
     *
     * @param is the {@link ItemStack} to start the builder from
     * @since 1.0
     */
    public ItemBuilder(final ItemStack is) {
        super(is);
    }

    /**
     * Changes the amount of the {@link ItemStack}
     *
     * @param amount the new amount to set
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder amount(final int amount) {
        setAmount(amount);
        return this;
    }

    /**
     * Changes the display name of the {@link ItemStack}
     *
     * @param name the new display name to set
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder name(final String name) {
        final ItemMeta meta = getItemMeta();
        meta.setDisplayName(new ManticString(name).colourise());
        setItemMeta(meta);
        return this;
    }

    /**
     * Adds a new list to the lore of the {@link ItemStack}
     *
     * @param text the new line to add
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder setLore(final List<String> text) {
        final ItemMeta meta = getItemMeta();
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }
        for (String s : text) {
            lore.add(new ManticString(s).colourise());
        }
        meta.setLore(lore);
        setItemMeta(meta);
        return this;
    }

    /**
     * Adds a new list to the lore of the {@link ItemStack}
     *
     * @param text the new line to add
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder lore(final List<String> text) {
        final ItemMeta meta = getItemMeta();
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }
        for (String s : text) {
            lore.add(new ManticString(s).colourise());
        }
        meta.setLore(lore);
        setItemMeta(meta);
        return this;
    }

    /**
     * Adds a new line to the lore of the {@link ItemStack}
     *
     * @param text the new line to add
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder lore(final String text) {
        final ItemMeta meta = getItemMeta();
        List<String> lore = meta.getLore();
        if (lore == null) {
            lore = new ArrayList<>();
        }
        lore.add(new ManticString(text).colourise());
        meta.setLore(lore);
        setItemMeta(meta);
        return this;
    }

    public ItemBuilder lore(String... text) {
        this.lore(Txt.list(text));
        return this;
    }

    /**
     * Changes the durability of the {@link ItemStack}
     *
     * @param durability the new durability to set
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder durability(final int durability) {
        setDurability((short) durability);
        return this;
    }

    /**
     * Changes the data of the {@link ItemStack}
     *
     * @param data the new data to set
     * @return this builder for chaining
     * @since 1.0
     */
    @SuppressWarnings("deprecation")
    public ItemBuilder data(final int data) {
        setData(new MaterialData(getType(), (byte) data));
        return this;
    }

    /**
     * Adds an {@link Enchantment} with the given level to the {@link ItemStack}
     *
     * @param enchantment the enchantment to add
     * @param level       the level of the enchantment
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder enchantment(final Enchantment enchantment, final int level) {
        addUnsafeEnchantment(enchantment, level);
        return this;
    }

    /**
     * Adds an {@link Enchantment} with the level 1 to the {@link ItemStack}
     *
     * @param enchantment the enchantment to add
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder enchantment(final Enchantment enchantment) {
        addUnsafeEnchantment(enchantment, 1);
        return this;
    }

    /**
     * Changes the {@link Material} of the {@link ItemStack}
     *
     * @param material the new material to set
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder type(final Material material) {
        setType(material);
        return this;
    }

    /**
     * Clears the lore of the {@link ItemStack}
     *
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder clearLore() {
        final ItemMeta meta = getItemMeta();
        meta.setLore(new ArrayList<>());
        setItemMeta(meta);
        return this;
    }

    public ItemBuilder glow(boolean hide) {
        /*final ItemMeta itemMeta = getItemMeta();
        itemMeta.addEnchant(Enchantment.OXYGEN, 1, true);
        setItemMeta(itemMeta);
        if (hide) {
            addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }*/
        ;
        return this.glow();
    }

    public ItemBuilder glow() {
        if (setEnchantmentGlintOverride == null) {
            enchantment(GlowEnchant.get());
        } else {
            final ItemMeta itemMeta = getItemMeta();
            try {
                setEnchantmentGlintOverride.invoke(itemMeta, true);
            } catch (Throwable e) {
                ManticLib.get().getLogger().log(Level.WARNING, "Failed to set enchantment glint override", e);
                enchantment(GlowEnchant.get());
            }
            setItemMeta(itemMeta);
        }
        return this;
    }

    public ItemBuilder addItemFlags(ItemFlag... itemFlags) {
        final ItemMeta meta = getItemMeta();
        meta.addItemFlags(itemFlags);
        setItemMeta(meta);
        return this;
    }

    public ItemBuilder removeItemFlags(ItemFlag... itemFlags) {
        final ItemMeta meta = getItemMeta();
        meta.removeItemFlags(itemFlags);
        setItemMeta(meta);
        return this;
    }

    /**
     * Clears the list of {@link Enchantment}s of the {@link ItemStack}
     *
     * @return this builder for chaining
     * @since 1.0
     */
    public ItemBuilder clearEnchantments() {
        getEnchantments().keySet().forEach(this::removeEnchantment);
        return this;
    }

    /**
     * Sets the {@link Color} of a part of leather armor
     *
     * @param color the {@link Color} to use
     * @return this builder for chaining
     * @since 1.1
     */
    public ItemBuilder color(Color color) {
        if (getType() == Material.LEATHER_BOOTS || getType() == Material.LEATHER_CHESTPLATE || getType() == Material.LEATHER_HELMET
                || getType() == Material.LEATHER_LEGGINGS) {
            LeatherArmorMeta meta = (LeatherArmorMeta) getItemMeta();
            meta.setColor(color);
            setItemMeta(meta);
            return this;
        } else {
            throw new IllegalArgumentException("color() only applicable for leather armor!");
        }
    }

    public GuiItem asGuiItem() {
        return new GuiItem(this, null);
    }

    public String serialise() {
        return this.toBase64();
    }

    private String toBase64() {
        try {
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream);
            dataOutput.writeInt(1);
            dataOutput.writeObject(new ItemStack(this));
            dataOutput.close();
            return encodeLines(outputStream.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to save item stack.", e);
        }
    }

    @Nullable
    public static ItemBuilder deserialise(String data) {
        ItemStack[] itemStacks = stacksFromBase64(data);
        if (itemStacks == null || itemStacks.length == 0) {
            return null;
        }
        return from(itemStacks[0]);
    }

    private static ItemStack[] stacksFromBase64(String data) {
        if (data == null || decodeLines(data) == null)
            return new ItemStack[]{};

        ByteArrayInputStream inputStream = new ByteArrayInputStream(decodeLines(data));
        BukkitObjectInputStream dataInput = null;
        ItemStack[] stacks = null;

        try {
            dataInput = new BukkitObjectInputStream(inputStream);
            stacks = new ItemStack[dataInput.readInt()];
        } catch (IOException e1) {
            e1.printStackTrace();
            return null;
        }

        for (int i = 0; i < stacks.length; i++) {
            try {
                stacks[i] = (ItemStack) dataInput.readObject();
            } catch (IOException | ClassNotFoundException e) {
                try {
                    dataInput.close();
                } catch (IOException ignored) {
                }
                return null;
            }
        }

        try {
            dataInput.close();
        } catch (IOException ignored) {
        }

        return stacks;
    }

    private static Method SET_CUSTOM_MODEL_DATA = null;
    private static boolean CUSTOM_MODEL_DATA_CHECKED = false;
    private static final Method SET_ITEM_MODEL = findItemModelSetter();

    private static Method findItemModelSetter() {
        try {
            // NamespacedKey itself does not exist before 1.12
            return ItemMeta.class.getMethod("setItemModel", NamespacedKey.class);
        } catch (NoSuchMethodException | NoClassDefFoundError ignored) {
            return null;
        }
    }

    /**
     * Sets a modern resource-pack item model, failing clearly when the running server does not support it.
     */
    public ItemBuilder itemModel(@NotNull NamespacedKey model) {
        Objects.requireNonNull(model, "model");
        if (SET_ITEM_MODEL == null) throw new UnsupportedOperationException("Item models require a modern Paper API");
        ItemMeta meta = getItemMeta();
        try {
            SET_ITEM_MODEL.invoke(meta, model);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot set the item model", failure);
        }
        setItemMeta(meta);
        return this;
    }

    /**
     * Needs 1.14+ to work.
     * Sets the custom model data.
     * CustomModelData is an integer that may be associated client side with a custom item model.
     * Params:
     * data – the data to set, or null to clear
     */
    public ItemBuilder customModelData(Integer data) { // 1.14+
        if (!ReflectionUtils.supports(14) || (SET_CUSTOM_MODEL_DATA == null && CUSTOM_MODEL_DATA_CHECKED)) {
            return this;
        }

        if (SET_CUSTOM_MODEL_DATA == null) {
            try {
                // 1.20.5+
                SET_CUSTOM_MODEL_DATA = ItemMeta.class.getMethod("setCustomModelData", int.class);
            } catch (NoSuchMethodException e) {
                try {
                    // 1.14 - 1.20.4
                    SET_CUSTOM_MODEL_DATA = ItemMeta.class.getMethod("setCustomModelData", Integer.class);
                } catch (Exception ex) {
                    CUSTOM_MODEL_DATA_CHECKED = true;
                    return this;
                }
            }
            CUSTOM_MODEL_DATA_CHECKED = true;
        }

        ItemMeta meta = getItemMeta();
        try {
            SET_CUSTOM_MODEL_DATA.invoke(meta, data);
        } catch (Exception e) {
            e.printStackTrace();
        }
        setItemMeta(meta);
        return this;
    }

    public ItemBuilder addAttribute(Attribute attribute, AttributeModifier attributeModifier) {
        ItemMeta meta = getItemMeta();
        try {
            ItemMeta.class.getMethod("addAttributeModifier", Attribute.class, AttributeModifier.class)
                    .invoke(meta, attribute, attributeModifier);
            setItemMeta(meta);
        } catch (ReflectiveOperationException ignored) {
        }
        return this;
    }

    public ItemBuilder unbreakable(boolean unbreakable) {
        ItemMeta meta = getItemMeta();
        try {
            ItemMeta.class.getMethod("setUnbreakable", boolean.class).invoke(meta, unbreakable);
        } catch (NoSuchMethodException ignored) {
            try {
                Object spigot = ItemMeta.class.getMethod("spigot").invoke(meta);
                ItemMeta.class.getMethod("spigot").getReturnType().getMethod("setUnbreakable", boolean.class).invoke(spigot, unbreakable);
            } catch (ReflectiveOperationException exception) {
                exception.printStackTrace();
            }
        } catch (ReflectiveOperationException exception) {
            exception.printStackTrace();
        }

        setItemMeta(meta);
        return this;
    }

    private static final String systemLineSeparator = System.getProperty("line.separator");

    private static String encodeLines(byte[] in) {
        return encodeLines(in, 0, in.length, 76, systemLineSeparator);
    }

    /**
     * Encodes a byte array into Base 64 format and breaks the output into lines.
     *
     * @param in            An array containing the data bytes to be encoded.
     * @param iOff          Offset of the first byte in <code>in</code> to be processed.
     * @param iLen          Number of bytes to be processed in <code>in</code>, starting at <code>iOff</code>.
     * @param lineLen       Line length for the output data. Should be a multiple of 4.
     * @param lineSeparator The line separator to be used to separate the output lines.
     * @return A String containing the Base64 encoded data, broken into lines.
     */
    private static String encodeLines(byte[] in, int iOff, int iLen, int lineLen,
                                      String lineSeparator) {
        int blockLen = (lineLen * 3) / 4;
        if (blockLen <= 0) {
            throw new IllegalArgumentException();
        }
        int lines = (iLen + blockLen - 1) / blockLen;
        int bufLen = ((iLen + 2) / 3) * 4 + lines * lineSeparator.length();
        StringBuilder buf = new StringBuilder(bufLen);
        int ip = 0;
        while (ip < iLen) {
            int l = Math.min(iLen - ip, blockLen);
            buf.append(encode(in, iOff + ip, l));
            buf.append(lineSeparator);
            ip += l;
        }
        return buf.toString();
    }

    private static char[] encode(byte[] in, int iOff, int iLen) {
        int oDataLen = (iLen * 4 + 2) / 3; // output length without padding
        int oLen = ((iLen + 2) / 3) * 4; // output length including padding
        char[] out = new char[oLen];
        int ip = iOff;
        int iEnd = iOff + iLen;
        int op = 0;
        while (ip < iEnd) {
            int i0 = in[ip++] & 0xff;
            int i1 = ip < iEnd ? in[ip++] & 0xff : 0;
            int i2 = ip < iEnd ? in[ip++] & 0xff : 0;
            int o0 = i0 >>> 2;
            int o1 = ((i0 & 3) << 4) | (i1 >>> 4);
            int o2 = ((i1 & 0xf) << 2) | (i2 >>> 6);
            int o3 = i2 & 0x3F;
            out[op++] = map1[o0];
            out[op++] = map1[o1];
            out[op] = op < oDataLen ? map1[o2] : '=';
            op++;
            out[op] = op < oDataLen ? map1[o3] : '=';
            op++;
        }
        return out;
    }


    private static final char[] map1 = new char[64];

    static {
        int i = 0;
        for (char c = 'A'; c <= 'Z'; c++) {
            map1[i++] = c;
        }
        for (char c = 'a'; c <= 'z'; c++) {
            map1[i++] = c;
        }
        for (char c = '0'; c <= '9'; c++) {
            map1[i++] = c;
        }
        map1[i++] = '+';
        map1[i++] = '/';
    }

    private static byte[] decodeLines(String s) {
        char[] buf = new char[s.length()];
        int p = 0;
        for (int ip = 0; ip < s.length(); ip++) {
            char c = s.charAt(ip);
            if (c != ' ' && c != '\r' && c != '\n' && c != '\t') {
                buf[p++] = c;
            }
        }
        return decode(buf, 0, p);
    }

    private static byte[] decode(char[] in, int iOff, int iLen) {
        if (iLen % 4 != 0) {
            throw new IllegalArgumentException(
                    "Length of Base64 encoded input string is not a multiple of 4.");
        }
        while (iLen > 0 && in[iOff + iLen - 1] == '=') {
            iLen--;
        }
        int oLen = (iLen * 3) / 4;
        byte[] out = new byte[oLen];
        int ip = iOff;
        int iEnd = iOff + iLen;
        int op = 0;
        while (ip < iEnd) {
            int i0 = in[ip++];
            int i1 = in[ip++];
            int i2 = ip < iEnd ? in[ip++] : 'A';
            int i3 = ip < iEnd ? in[ip++] : 'A';
            if (i0 > 127 || i1 > 127 || i2 > 127 || i3 > 127) {
                throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            }
            int b0 = map2[i0];
            int b1 = map2[i1];
            int b2 = map2[i2];
            int b3 = map2[i3];
            if (b0 < 0 || b1 < 0 || b2 < 0 || b3 < 0) {
                throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            }
            int o0 = (b0 << 2) | (b1 >>> 4);
            int o1 = ((b1 & 0xf) << 4) | (b2 >>> 2);
            int o2 = ((b2 & 3) << 6) | b3;
            out[op++] = (byte) o0;
            if (op < oLen) {
                out[op++] = (byte) o1;
            }
            if (op < oLen) {
                out[op++] = (byte) o2;
            }
        }
        return out;
    }

    // Mapping table from Base64 characters to 6-bit nibbles.
    private static final byte[] map2 = new byte[128];

    static {
        for (int i = 0; i < map2.length; i++) {
            map2[i] = -1;
        }
        for (int i = 0; i < 64; i++) {
            map2[map1[i]] = (byte) i;
        }
    }

}
