package net.donila.friend.item;

import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;

/**
 * Item categories and material values supplied by the 26.3 component registries.
 *
 * <p>26.3 no longer exposes {@code ToolItem}, {@code ArmorItem}, {@code SwordItem},
 * {@code PickaxeItem} or {@code BedItem}. Their old identity/classification rules are
 * rebuilt from item tags, the {@code equippable} component and the default attribute
 * modifiers so the behaviour of the 1.21.1 source is retained.</p>
 */
public final class ItemKinds {
    private static final Set<Item> WOOD_TOOLS = Set.of(
        Items.WOODEN_SWORD, Items.WOODEN_SHOVEL, Items.WOODEN_PICKAXE,
        Items.WOODEN_AXE, Items.WOODEN_HOE, Items.WOODEN_SPEAR);
    private static final Set<Item> STONE_TOOLS = Set.of(
        Items.STONE_SWORD, Items.STONE_SHOVEL, Items.STONE_PICKAXE,
        Items.STONE_AXE, Items.STONE_HOE, Items.STONE_SPEAR);
    private static final Set<Item> COPPER_TOOLS = Set.of(
        Items.COPPER_SWORD, Items.COPPER_SHOVEL, Items.COPPER_PICKAXE,
        Items.COPPER_AXE, Items.COPPER_HOE, Items.COPPER_SPEAR);
    private static final Set<Item> IRON_TOOLS = Set.of(
        Items.IRON_SWORD, Items.IRON_SHOVEL, Items.IRON_PICKAXE,
        Items.IRON_AXE, Items.IRON_HOE, Items.IRON_SPEAR);
    private static final Set<Item> GOLD_TOOLS = Set.of(
        Items.GOLDEN_SWORD, Items.GOLDEN_SHOVEL, Items.GOLDEN_PICKAXE,
        Items.GOLDEN_AXE, Items.GOLDEN_HOE, Items.GOLDEN_SPEAR);
    private static final Set<Item> DIAMOND_TOOLS = Set.of(
        Items.DIAMOND_SWORD, Items.DIAMOND_SHOVEL, Items.DIAMOND_PICKAXE,
        Items.DIAMOND_AXE, Items.DIAMOND_HOE, Items.DIAMOND_SPEAR);
    private static final Set<Item> NETHERITE_TOOLS = Set.of(
        Items.NETHERITE_SWORD, Items.NETHERITE_SHOVEL, Items.NETHERITE_PICKAXE,
        Items.NETHERITE_AXE, Items.NETHERITE_HOE, Items.NETHERITE_SPEAR);

    private static final Set<Item> TIER_ONE_ARMOR = Set.of(
        Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS,
        Items.COPPER_HELMET, Items.COPPER_CHESTPLATE, Items.COPPER_LEGGINGS, Items.COPPER_BOOTS,
        Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS,
        Items.TURTLE_HELMET);
    private static final Set<Item> TIER_TWO_ARMOR = Set.of(
        Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
        Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
    private static final Set<Item> TIER_THREE_ARMOR = Set.of(
        Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);

    private ItemKinds() {}

    public static boolean sword(Item item) {
        return item.builtInRegistryHolder().is(ItemTags.SWORDS);
    }

    public static boolean pickaxe(Item item) {
        return item.builtInRegistryHolder().is(ItemTags.PICKAXES);
    }

    public static boolean axe(Item item) {
        return item.builtInRegistryHolder().is(ItemTags.AXES);
    }

    public static boolean shovel(Item item) {
        return item.builtInRegistryHolder().is(ItemTags.SHOVELS);
    }

    public static boolean hoe(Item item) {
        return item.builtInRegistryHolder().is(ItemTags.HOES);
    }

    public static boolean spear(Item item) {
        return item.builtInRegistryHolder().is(ItemTags.SPEARS);
    }

    public static boolean mace(Item item) {
        return item == Items.MACE;
    }

    /** The old {@code ToolItem} group: swords plus the four mining tool families. */
    public static boolean tool(Item item) {
        return sword(item) || pickaxe(item) || axe(item) || shovel(item) || hoe(item) || spear(item);
    }

    /** Old {@code MiningToolItem} group, i.e. tools that are not swords. */
    public static boolean miningTool(Item item) {
        return pickaxe(item) || axe(item) || shovel(item) || hoe(item);
    }

    public static boolean golden(Item item) {
        return GOLD_TOOLS.contains(item);
    }

    /**
     * Sword material tier used for combat skill unlocks: wood=1, stone/copper=2,
     * iron/gold=3, diamond=4, netherite/mace=5. Unknown swords fall back to their
     * actual attack damage so modded or future items still receive a sane tier.
     */
    public static int swordTier(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        Item item = stack.getItem();
        if (mace(item)) {
            return 5;
        }
        if (!sword(item)) {
            return 0;
        }
        if (WOOD_TOOLS.contains(item)) {
            return 1;
        }
        if (STONE_TOOLS.contains(item) || COPPER_TOOLS.contains(item)) {
            return 2;
        }
        if (IRON_TOOLS.contains(item) || GOLD_TOOLS.contains(item)) {
            return 3;
        }
        if (DIAMOND_TOOLS.contains(item)) {
            return 4;
        }
        if (NETHERITE_TOOLS.contains(item)) {
            return 5;
        }
        double damage = attackDamage(stack);
        if (damage <= 4.0) {
            return 1;
        }
        if (damage <= 5.0) {
            return 2;
        }
        if (damage <= 6.0) {
            return 3;
        }
        if (damage <= 7.0) {
            return 4;
        }
        return 5;
    }

    /** Old {@code ToolItem#getMaterial} tier: wood=1, stone/copper/gold=2, iron=3, diamond=4, netherite=5. */
    public static int toolTier(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        Item item = stack.getItem();
        if (WOOD_TOOLS.contains(item)) {
            return 1;
        }
        if (STONE_TOOLS.contains(item) || COPPER_TOOLS.contains(item) || GOLD_TOOLS.contains(item)) {
            return 2;
        }
        if (IRON_TOOLS.contains(item)) {
            return 3;
        }
        if (DIAMOND_TOOLS.contains(item)) {
            return 4;
        }
        if (NETHERITE_TOOLS.contains(item)) {
            return 5;
        }
        if (!tool(item)) {
            return 0;
        }
        return tierFromDurability(stack.getMaxDamage());
    }

    private static int tierFromDurability(int durability) {
        if (durability <= 80) {
            return 1;
        }
        if (durability <= 220) {
            return 2;
        }
        if (durability <= 400) {
            return 3;
        }
        if (durability <= 2000) {
            return 4;
        }
        return 5;
    }

    public static String toolMaterialName(Item item, boolean masculine) {
        if (WOOD_TOOLS.contains(item)) {
            return masculine ? "деревянный" : "деревянная";
        }
        if (STONE_TOOLS.contains(item)) {
            return masculine ? "каменный" : "каменная";
        }
        if (COPPER_TOOLS.contains(item)) {
            return masculine ? "медный" : "медная";
        }
        if (IRON_TOOLS.contains(item)) {
            return masculine ? "железный" : "железная";
        }
        if (GOLD_TOOLS.contains(item)) {
            return masculine ? "золотой" : "золотая";
        }
        if (DIAMOND_TOOLS.contains(item)) {
            return masculine ? "алмазный" : "алмазная";
        }
        return masculine ? "незеритовый" : "незеритовая";
    }

    /** Slot of a humanoid armour piece; null for animal armour, saddles and non-equippables. */
    public static EquipmentSlot armorSlot(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) {
            return null;
        }
        EquipmentSlot slot = equippable.slot();
        boolean armor = switch (slot) {
            case HEAD -> stack.is(ItemTags.HEAD_ARMOR);
            case CHEST -> stack.is(ItemTags.CHEST_ARMOR);
            case LEGS -> stack.is(ItemTags.LEG_ARMOR);
            case FEET -> stack.is(ItemTags.FOOT_ARMOR);
            default -> false;
        };
        return armor ? slot : null;
    }

    public static boolean humanoidArmor(ItemStack stack) {
        return armorSlot(stack) != null;
    }

    /** Armour material tier used by the old {@code ArmorItem#getMaterial} comparisons. */
    public static int armorTier(ItemStack stack) {
        if (armorSlot(stack) == null) {
            return 0;
        }
        Item item = stack.getItem();
        if (TIER_ONE_ARMOR.contains(item)) {
            return 1;
        }
        if (TIER_TWO_ARMOR.contains(item)) {
            return 2;
        }
        if (TIER_THREE_ARMOR.contains(item)) {
            return 3;
        }
        return 4;
    }

    public static String armorMaterialName(Item item) {
        if (TIER_ONE_ARMOR.contains(item)) {
            if (item == Items.TURTLE_HELMET) {
                return "черепашья";
            }
            if (item == Items.COPPER_HELMET || item == Items.COPPER_CHESTPLATE
                || item == Items.COPPER_LEGGINGS || item == Items.COPPER_BOOTS) {
                return "медная";
            }
            return item == Items.LEATHER_HELMET || item == Items.LEATHER_CHESTPLATE
                || item == Items.LEATHER_LEGGINGS || item == Items.LEATHER_BOOTS ? "кожаная" : "кольчужная";
        }
        if (TIER_TWO_ARMOR.contains(item)) {
            return item == Items.GOLDEN_HELMET || item == Items.GOLDEN_CHESTPLATE
                || item == Items.GOLDEN_LEGGINGS || item == Items.GOLDEN_BOOTS ? "золотая" : "железная";
        }
        if (TIER_THREE_ARMOR.contains(item)) {
            return "алмазная";
        }
        return "незеритовая";
    }

    /** Old {@code ArmorItem#getProtection}: the defence value contributed in this item's own slot. */
    public static double armorValue(ItemStack stack) {
        EquipmentSlot slot = armorSlot(stack);
        return slot == null ? 0.0 : attribute(stack, Attributes.ARMOR, slot);
    }

    /** Old {@code ArmorItem#getToughness}. */
    public static double armorToughness(ItemStack stack) {
        EquipmentSlot slot = armorSlot(stack);
        return slot == null ? 0.0 : attribute(stack, Attributes.ARMOR_TOUGHNESS, slot);
    }

    /** Final melee damage of the item, including the player's base damage. */
    public static double attackDamage(ItemStack stack) {
        return 1.0 + attribute(stack, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND);
    }

    /** The original gear ranking used the material bonus plus four for every tool. */
    public static float toolGearDamage(ItemStack stack) {
        Item item = stack.getItem();
        ToolMaterial material = WOOD_TOOLS.contains(item) ? ToolMaterial.WOOD
            : STONE_TOOLS.contains(item) ? ToolMaterial.STONE
            : COPPER_TOOLS.contains(item) ? ToolMaterial.COPPER
            : IRON_TOOLS.contains(item) ? ToolMaterial.IRON
            : GOLD_TOOLS.contains(item) ? ToolMaterial.GOLD
            : DIAMOND_TOOLS.contains(item) ? ToolMaterial.DIAMOND
            : NETHERITE_TOOLS.contains(item) ? ToolMaterial.NETHERITE : null;
        return material == null ? (float)attackDamage(stack) : material.attackDamageBonus() + 4.0f;
    }

    private static double attribute(ItemStack stack, Holder<Attribute> attribute, EquipmentSlot slot) {
        ItemAttributeModifiers modifiers = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        return modifiers == null ? 0.0 : modifiers.compute(attribute, 0.0, slot);
    }

    public static boolean bed(Item item) {
        return bedBlock(item) != null;
    }

    public static Block bedBlock(Item item) {
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof BedBlock) {
            return blockItem.getBlock();
        }
        return null;
    }
}
