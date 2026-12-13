/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.item.Чары;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Fight;
import net.donila.friend.task.Follow;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Вернуть;
import net.donila.friend.task.ДеревянныеВещи;
import net.donila.friend.task.ЖелезныеВещи;
import net.donila.friend.task.Инструменты;
import net.donila.friend.task.Получил;
import net.donila.friend.task.Цветы;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.resources.Identifier;

public final class Снаряжение {
    public static int умеетНаСтенде;
    static final int ЖДЁТ = 600;
    static final double ПРОСИТ_БЛИЖЕ = 8.0;
    static final int УБРАТЬ_ПОСЛЕ = 40;
    private BoryaEntity.Подобрал виделПодарок;
    private long дракаВ = -4611686018427387904L;
    private long лукВзялВ = -4611686018427387904L;
    private long щитВзялВ = -4611686018427387904L;
    private int просилМеч;
    private int просилБроню;
    private long ждётС = -1L;
    private boolean ждётБроню;
    public static boolean размахНаСтенде;
    public static boolean прыжокНаСтенде;
    public static boolean лукНаСтенде;
    public static boolean щитНаСтенде;
    public static boolean скелетыНаСтенде;
    public static boolean криперНаСтенде;
    private ItemStack мечДраки = ItemStack.EMPTY;
    private final Инструменты инструменты = new Инструменты();
    private Получено получено;
    private Обратно обратно;

    boolean лукТолькоВзял(BoryaEntity who) {
        return who.level().getGameTime() == this.лукВзялВ;
    }

    public boolean щитТолькоВзял(BoryaEntity who) {
        return who.level().getGameTime() == this.щитВзялВ;
    }

    private boolean можно() {
        return умеетНаСтенде > 0 || OpenSkills.бой();
    }

    public static int ступеньМеча(ItemStack чем) {
        return net.donila.friend.item.ItemKinds.swordTier(чем);
    }

    public static int ступеньБрони(ItemStack чем) {
        return net.donila.friend.item.ItemKinds.armorTier(чем);
    }

    private static boolean умеетМеч(int ступень) {
        return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "м" + ступень));
    }

    public static boolean умеетОружие(ItemStack оружие) {
        if (net.donila.friend.item.ItemKinds.mace(оружие.getItem())) {
            return умеетНаСтенде >= 5 || OpenSkills.открыт("fight", "булава");
        }
        return Снаряжение.умеетМеч(Снаряжение.ступеньМеча(оружие));
    }

    static boolean умеетМечом(ItemStack меч) {
        return Снаряжение.умеетОружие(меч);
    }

    static boolean умеетРазмах(BoryaEntity who) {
        return (размахНаСтенде || OpenSkills.открыт("fight", "размах")) && !Снаряжение.лучшийМеч(who).isEmpty();
    }

    static boolean умеетПрыжок(BoryaEntity who) {
        return прыжокНаСтенде || OpenSkills.открыт("fight", "прыжок");
    }

    private static boolean навыкЛука() {
        return лукНаСтенде || OpenSkills.открыт("fight", "лук");
    }

    private static boolean навыкАрбалета() {
        return OpenSkills.открыт("fight", "арбалет");
    }

    private static boolean естьДальнееОружие() {
        return Снаряжение.навыкЛука() || Снаряжение.навыкАрбалета();
    }

    static boolean умеетЛук(BoryaEntity who) {
        boolean лук = Снаряжение.навыкЛука() && !Снаряжение.найти(who, Items.BOW, true).isEmpty();
        boolean арбалет = Снаряжение.навыкАрбалета() && !Снаряжение.найти(who, Items.CROSSBOW, true).isEmpty();
        return (лук || арбалет) && !Снаряжение.найти(who, Items.ARROW, false).isEmpty();
    }

    private static boolean навыкЩита() {
        return щитНаСтенде || OpenSkills.открыт("fight", "щит");
    }

    static boolean умеетЩит() {
        return Снаряжение.навыкЩита();
    }

    static boolean навыкКрипера() {
        return криперНаСтенде || OpenSkills.открыт("fight", "крипер");
    }

    static boolean навыкСкелетов() {
        return скелетыНаСтенде || OpenSkills.открыт("fight", "скелеты");
    }

    static boolean умеетЩит(BoryaEntity who) {
        return Снаряжение.навыкЩита() && ((who.getOffhandItem().getItem() == Items.SHIELD) || !Снаряжение.найти(who, Items.SHIELD, false).isEmpty()) && who.щитМожно();
    }

    boolean достатьЩит(BoryaEntity who) {
        this.дракаВ = who.level().getGameTime();
        if ((who.getOffhandItem().getItem() == Items.SHIELD)) {
            return true;
        }
        ItemStack щит = Снаряжение.найти(who, Items.SHIELD, false);
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize() && !щит.isEmpty(); ++i) {
            if (мешок.getItem(i) != щит) continue;
            мешок.setItem(i, who.getOffhandItem());
            who.setItemInHand(InteractionHand.OFF_HAND, щит);
            this.щитВзялВ = who.level().getGameTime();
            return true;
        }
        return false;
    }

    private static ItemStack найти(BoryaEntity who, Item что, boolean рука) {
        if (рука && who.getMainHandItem().is(что)) {
            return who.getMainHandItem();
        }
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (!who.bag().getItem(i).is(что)) continue;
            return who.bag().getItem(i);
        }
        return ItemStack.EMPTY;
    }

    static boolean естьСтрелы(BoryaEntity who) {
        return !Снаряжение.найти(who, Items.ARROW, false).isEmpty();
    }

    static void минусСтрела(BoryaEntity who, ItemStack лук) {
        if (!Снаряжение.бесконечный(лук)) {
            Снаряжение.найти(who, Items.ARROW, false).shrink(1);
        }
    }

    static boolean бесконечный(ItemStack лук) {
        return Чары.уровень(лук, (ResourceKey<Enchantment>)Enchantments.INFINITY) > 0;
    }

    static ItemStack лучшийЛук(BoryaEntity who) {
        boolean вРуке = (who.getMainHandItem().getItem() == Items.BOW) || (who.getMainHandItem().getItem() == Items.CROSSBOW);
        ItemStack лучший = вРуке ? who.getMainHandItem() : ItemStack.EMPTY;
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!(s.getItem() == Items.BOW) && !(s.getItem() == Items.CROSSBOW)) {
                continue;
            }
            if (!лучший.isEmpty() && Чары.уровень(s, (ResourceKey<Enchantment>)Enchantments.POWER) <= Чары.уровень(лучший, (ResourceKey<Enchantment>)Enchantments.POWER)) {
                continue;
            }
            лучший = s;
        }
        return лучший;
    }

    void достатьЛук(BoryaEntity who) {
        this.дракаВ = who.level().getGameTime();
        ItemStack лук = Снаряжение.лучшийЛук(who);
        if (лук.isEmpty() || лук == who.getMainHandItem()) {
            return;
        }
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            if (мешок.getItem(i) != лук) continue;
            мешок.setItem(i, who.getMainHandItem());
            who.setItemInHand(InteractionHand.MAIN_HAND, лук);
            this.лукВзялВ = who.level().getGameTime();
            return;
        }
    }

    void убратьЛук(BoryaEntity who, Entity цель) {
        ItemStack вРуке = who.getMainHandItem();
        if (!(вРуке.getItem() == Items.BOW) && !(вРуке.getItem() == Items.CROSSBOW)) {
            return;
        }
        this.вернутьМеч(who, цель);
        if (who.getMainHandItem() != вРуке) {
            return;
        }
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            if (!мешок.getItem(i).isEmpty()) continue;
            мешок.setItem(i, вРуке);
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return;
        }
    }

    private static boolean умеетБроню(int ступень) {
        return ступень > 0 && (умеетНаСтенде >= ступень || OpenSkills.открыт("fight", "б" + ступень));
    }

    /** Проверка по предмету — нужна слотам инвентаря, где броню кладут руками. */
    public static boolean умеетБроню(ItemStack что) {
        int ступень = Снаряжение.ступеньБрони(что);
        return ступень > 0 && Снаряжение.умеетБроню(ступень);
    }

    static boolean умеетЖелезнуюБроню() {
        return Снаряжение.умеетБроню(2);
    }

    public void ужеПросил() {
        this.просилМеч = Снаряжение.умеетМечДо();
        this.просилБроню = Снаряжение.умеетБронюДо();
    }

    private static int умеетМечДо() {
        for (int с = 5; с >= 1; --с) {
            if (!Снаряжение.умеетМеч(с)) continue;
            return с;
        }
        return 0;
    }

    private static int умеетБронюДо() {
        for (int с = 4; с >= 1; --с) {
            if (!Снаряжение.умеетБроню(с)) continue;
            return с;
        }
        return 0;
    }

    static float уронБезЧар(ItemStack меч) {
        Item item = меч.getItem();
        if (net.donila.friend.item.ItemKinds.mace(item)) {
            return 12.0f;
        }
        if (net.donila.friend.item.ItemKinds.tool(item)) {
            return net.donila.friend.item.ItemKinds.toolGearDamage(меч);
        }
        return 2.0f;
    }

    public static float урон(ItemStack меч, Entity цель) {
        float урон = Снаряжение.уронБезЧар(меч);
        int острота = Чары.уровень(меч, (ResourceKey<Enchantment>)Enchantments.SHARPNESS);
        if (острота > 0) {
            урон += 0.5f * (float)острота + 0.5f;
        }
        if (цель != null && цель.getType().builtInRegistryHolder().is(EntityTypeTags.SENSITIVE_TO_SMITE)) {
            урон += 2.5f * (float)Чары.уровень(меч, (ResourceKey<Enchantment>)Enchantments.SMITE);
        }
        if (цель != null && цель.getType().builtInRegistryHolder().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
            урон += 2.5f * (float)Чары.уровень(меч, (ResourceKey<Enchantment>)Enchantments.BANE_OF_ARTHROPODS);
        }
        return урон;
    }

    public static float силаМеча(ItemStack меч) {
        return Снаряжение.урон(меч, null);
    }

    static double очкиМеча(ItemStack меч, Entity цель) {
        return Снаряжение.ступеньМеча(меч) > 0 ? 3.0 * (double)(Снаряжение.урон(меч, цель) - 3.0f) : 0.0;
    }

    static ItemStack лучшийМеч(BoryaEntity who, Entity цель) {
        ItemStack вРуке = who.getMainHandItem();
        ItemStack лучший = Снаряжение.умеетОружие(вРуке) ? вРуке : ItemStack.EMPTY;
        float сила = лучший.isEmpty() ? 0.0f : Снаряжение.урон(лучший, цель);
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!Снаряжение.умеетОружие(s)) continue;
            float с = Снаряжение.урон(s, цель);
            if (!лучший.isEmpty() && !(с > сила)) continue;
            лучший = s;
            сила = с;
        }
        return лучший;
    }

    static ItemStack лучшийМеч(BoryaEntity who) {
        return Снаряжение.лучшийМеч(who, null);
    }

    static boolean незеритВесь(BoryaEntity who) {
        if (!Снаряжение.естьМеч(who, 5)) {
            return false;
        }
        for (EquipmentSlot место : EquipmentSlot.values()) {
            if (место.getType() != EquipmentSlot.Type.HUMANOID_ARMOR || Снаряжение.ступеньБрони(who.getItemBySlot(место)) >= 4) continue;
            return false;
        }
        return true;
    }

    private static boolean естьМеч(BoryaEntity who, int ступень) {
        if (!Снаряжение.умеетМеч(ступень)) {
            return false;
        }
        if (Снаряжение.умеетОружие(who.getMainHandItem()) && Снаряжение.ступеньМеча(who.getMainHandItem()) == ступень) {
            return true;
        }
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            ItemStack s = who.bag().getItem(i);
            if (!Снаряжение.умеетОружие(s) || Снаряжение.ступеньМеча(s) != ступень) continue;
            return true;
        }
        return false;
    }

    static double очкиБрони(ItemStack часть) {
        if (!net.donila.friend.item.ItemKinds.humanoidArmor(часть)) {
            return 0.0;
        }
        return net.donila.friend.item.ItemKinds.armorValue(часть) / 2.0
            + net.donila.friend.item.ItemKinds.armorToughness(часть) / 2.0
            + 0.5 * (double)Чары.уровень(часть, (ResourceKey<Enchantment>)Enchantments.PROTECTION);
    }

    static double бонус(BoryaEntity who, boolean стрелки, Entity цель) {
        double бонус = Снаряжение.очкиМеча(who.снаряжение().мечДляДраки(who, цель), цель);
        if (Снаряжение.умеетЛук(who)) {
            бонус += стрелки ? 1.0 : 3.0;
        }
        if (Снаряжение.умеетЩит(who)) {
            бонус += стрелки ? 8.0 : 6.0;
        }
        for (EquipmentSlot место : EquipmentSlot.values()) {
            if (место.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) continue;
            бонус += Снаряжение.очкиБрони(who.getItemBySlot(место));
        }
        return бонус;
    }

    void достатьМеч(BoryaEntity who, Entity цель) {
        this.дракаВ = who.level().getGameTime();
        this.мечДраки = Снаряжение.лучшийМеч(who, цель);
        this.вРуку(who, this.мечДраки);
    }

    void вернутьМеч(BoryaEntity who, Entity цель) {
        if (!Снаряжение.есть(who, this.мечДраки)) {
            this.достатьМеч(who, цель);
            return;
        }
        this.дракаВ = who.level().getGameTime();
        this.вРуку(who, this.мечДраки);
    }

    ItemStack мечДляДраки(BoryaEntity who, Entity цель) {
        return who.tasks().current() instanceof Fight && Снаряжение.есть(who, this.мечДраки) ? this.мечДраки : Снаряжение.лучшийМеч(who, цель);
    }

    private static boolean есть(BoryaEntity who, ItemStack вещь) {
        if (вещь.isEmpty()) {
            return false;
        }
        if (who.getMainHandItem() == вещь) {
            return true;
        }
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (who.bag().getItem(i) != вещь) continue;
            return true;
        }
        return false;
    }

    private void вРуку(BoryaEntity who, ItemStack вещь) {
        if (вещь.isEmpty() || вещь == who.getMainHandItem()) {
            return;
        }
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            if (мешок.getItem(i) != вещь) continue;
            мешок.setItem(i, who.getMainHandItem());
            who.setItemInHand(InteractionHand.MAIN_HAND, вещь);
            return;
        }
    }

    void дерётся(BoryaEntity who) {
        this.дракаВ = who.level().getGameTime();
    }

    public boolean ждёт() {
        return this.ждётС >= 0L;
    }

    public boolean ждётБроню() {
        return this.ждётБроню;
    }

    public void покаТак(BoryaEntity who, Player ты) {
        this.ждётС = -1L;
        who.ответить(Lines.БОЙ_КУЛАКАМИ, ты, Set.of(this.ждётБроню ? "броня" : "меч"));
    }

    public Инструменты инструменты() {
        return this.инструменты;
    }

    public void тик(BoryaEntity who) {
        BoryaEntity.Подобрал п;
        ItemStack вЛевой;
        this.инструменты.тик(who);
        if (!this.можно()) {
            return;
        }
        long сейчас = who.level().getGameTime();
        ItemStack вРуке = who.getMainHandItem();
        if ((Снаряжение.ступеньМеча(вРуке) > 0 || (вРуке.getItem() == Items.BOW)) && сейчас - this.дракаВ > 40L && !(who.tasks().current() instanceof Fight)) {
            this.мечДраки = ItemStack.EMPTY;
            Container мешок = who.bag();
            for (int i = 0; i < мешок.getContainerSize(); ++i) {
                if (!мешок.getItem(i).isEmpty()) continue;
                мешок.setItem(i, вРуке);
                who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                break;
            }
        }
        if ((вЛевой = who.getOffhandItem()).is(Items.SHIELD) && сейчас - this.дракаВ > 40L && !(who.tasks().current() instanceof Fight) && !(who.tasks().current() instanceof Вернуть) && !who.щитПоднят()) {
            Container мешок = who.bag();
            for (int i = 0; i < мешок.getContainerSize(); ++i) {
                if (!мешок.getItem(i).isEmpty()) continue;
                мешок.setItem(i, вЛевой);
                who.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                break;
            }
        }
        if ((п = who.подобрал()) != null && п != this.виделПодарок) {
            this.виделПодарок = п;
            if (п.от() != null) {
                this.подарок(who, п.что(), п.от());
            }
        }
        this.просить(who, сейчас);
    }

    Получено получено() {
        return this.получено;
    }

    void забытьПолученное() {
        this.получено = null;
    }

    public boolean показать(BoryaEntity who, ItemStack что, Player от, Identifier вид, Set<String> метки) {
        if (!Получил.можно(who)) {
            return false;
        }
        this.получено = new Получено(что, от, вид, метки, who.level().getGameTime());
        return true;
    }

    static Identifier неУмею(ItemStack что) {
        return что.is(ItemTags.SHOVELS) ? Lines.ЛОПАТА_НЕ_УМЕЮ : (что.is(ItemTags.AXES) ? Lines.ДРОВА_НЕ_УМЕЮ : Lines.БОЙ_НЕ_УМЕЮ);
    }

    public void подарок(BoryaEntity who, ItemStack что, Player от) {
        boolean умеет;
        if (МешокБори.лопатаНеПоСилам(что)) {
            return;
        }
        if ((что.getItem() == Items.BOW) || (что.getItem() == Items.CROSSBOW) || (что.getItem() == Items.ARROW) || (что.getItem() == Items.SHIELD)) {
            this.подарокЛук(who, что, от);
            return;
        }
        int меч = Снаряжение.ступеньМеча(что);
        int броня = Снаряжение.ступеньБрони(что);
        if (меч == 0 && броня == 0) {
            if (this.ждётС >= 0L) {
                this.ждётС = who.level().getGameTime();
                if (Цветы.вид(что) == null && !МешокБори.блок(что) && Инструменты.род(что) == null) {
                    who.ответить(Lines.БОЙ_ДРУГОЕ, от, Set.of(this.ждётБроню ? "броня" : "меч"));
                }
            }
            return;
        }
        HashSet<String> метки = new HashSet<String>();
        метки.add(меч > 0 ? "меч" : "броня");
        метки.add(меч > 0 ? Снаряжение.видМеча(что) : Снаряжение.видБрони(что));
        if (Снаряжение.умеетМеч(4)) {
            метки.add("умеет алмазный");
        }
        boolean bl = умеет = меч > 0 ? Снаряжение.умеетОружие(что) : Снаряжение.умеетБроню(броня);
        if (!умеет) {
            this.отдатьОбратно(who, что, от, метки);
            String ключ = броня > 0 ? "mcfriend.gear.no_armor" : net.donila.friend.item.ItemKinds.mace(что.getItem()) ? "mcfriend.gear.no_mace" : "mcfriend.gear.no_sword";
            от.sendSystemMessage((Component)Component.translatable(ключ).withStyle(ChatFormatting.GRAY));
            McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", что.getItem());
            return;
        }
        boolean просил = this.ждётС >= 0L && !this.ждётБроню;
        this.ждётС = -1L;
        if (броня > 0) {
            Снаряжение.надеть(who);
        }
        if (!просил || меч == 0 || !this.показать(who, что, от, Lines.БОЙ_ВЗЯЛ, метки)) {
            who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
        }
        McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", что.getItem());
    }

    private void подарокЛук(BoryaEntity who, ItemStack что, Player от) {
        boolean умеет;
        boolean щит = (что.getItem() == Items.SHIELD);
        boolean стрелы = (что.getItem() == Items.ARROW);
        boolean bl = умеет = щит ? Снаряжение.навыкЩита() : Снаряжение.навыкЛука();
        Set<String> метки = Set.of(щит ? "щит" : (стрелы ? "стрелы" : "лук"));
        if (!стрелы && !умеет) {
            this.отдатьОбратно(who, что, от, метки);
            от.sendSystemMessage((Component)Component.translatable((String)(щит ? "mcfriend.gear.no_shield" : "mcfriend.gear.no_bow")).withStyle(ChatFormatting.GRAY));
            McFriend.LOGGER.info("Боря: снаряжение — {}, таким не умею, вернул", что.getItem());
            return;
        }
        if (!(!умеет || стрелы && Снаряжение.найти(who, Items.BOW, true).isEmpty())) {
            who.ответить(Lines.БОЙ_ВЗЯЛ, от, метки);
        }
        McFriend.LOGGER.info("Боря: снаряжение — ты дал {}", что.getItem());
    }

    private static String видМеча(ItemStack чем) {
        Item item = чем.getItem();
        if (net.donila.friend.item.ItemKinds.mace(item)) {
            return "булава";
        }
        if (!net.donila.friend.item.ItemKinds.sword(item)) {
            return "";
        }
        return net.donila.friend.item.ItemKinds.toolMaterialName(item, true);
    }

    private static String видБрони(ItemStack чем) {
        Item item = чем.getItem();
        if (!net.donila.friend.item.ItemKinds.humanoidArmor(чем)) {
            return "";
        }
        return net.donila.friend.item.ItemKinds.armorMaterialName(item);
    }

    Обратно обратно() {
        return this.обратно;
    }

    private void отдатьОбратно(BoryaEntity who, ItemStack что, Player от, Set<String> метки) {
        if (this.обратно != null) {
            this.вернутьСейчас(who);
        }
        if (Вернуть.можно(who)) {
            this.обратно = new Обратно(что.copy(), от, метки, who.level().getGameTime());
            return;
        }
        this.вернуть(who, что, от);
        who.ответить(Снаряжение.неУмею(что), от, метки);
    }

    boolean подержатьИВернуть(BoryaEntity who, ItemStack что, Player от) {
        if (!Вернуть.можно(who)) {
            return false;
        }
        if (this.обратно != null) {
            this.вернутьСейчас(who);
        }
        this.обратно = new Обратно(что.copy(), от, Set.of(), who.level().getGameTime());
        return true;
    }

    void вернутьСейчас(BoryaEntity who) {
        if (this.обратно != null) {
            this.вернуть(who, this.обратно.что(), this.обратно.от());
            this.обратно = null;
        }
    }

    void вернутьПоСтарому(BoryaEntity who) {
        Обратно о = this.обратно;
        if (о != null) {
            this.вернутьСейчас(who);
            who.ответить(Снаряжение.неУмею(о.что()), о.от(), о.метки());
        }
    }

    private void вернуть(BoryaEntity who, ItemStack что, Player от) {
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            if (!ItemStack.isSameItem(s, что)) continue;
            мешок.setItem(i, ItemStack.EMPTY);
            Toss.подНоги((LivingEntity)who, s, от.position());
            return;
        }
        ItemStack вРуке = who.getMainHandItem();
        if (ItemStack.isSameItem(вРуке, что)) {
            who.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            Toss.подНоги((LivingEntity)who, вРуке, от.position());
        }
    }

    public static void надеть(BoryaEntity who) {
        Container мешок = who.bag();
        for (int i = 0; i < мешок.getContainerSize(); ++i) {
            ItemStack s = мешок.getItem(i);
            int с = Снаряжение.ступеньБрони(s);
            EquipmentSlot место = net.donila.friend.item.ItemKinds.armorSlot(s);
            if (с == 0 || место == null || !Снаряжение.умеетБроню(с)) continue;
            ItemStack надето = who.getItemBySlot(место);
            if (!(Снаряжение.очкиБрони(s) > Снаряжение.очкиБрони(надето))) continue;
            мешок.setItem(i, надето);
            who.setItemSlot(место, s);
            who.setDropChance(место, 2.0f);
        }
    }

    private void просить(BoryaEntity who, long сейчас) {
        if (this.ждётС >= 0L) {
            if (сейчас - this.ждётС >= 600L) {
                this.ждётС = -1L;
                Player ты = who.level().getNearestPlayer((Entity)who, -1.0);
                if (!this.ждётБроню && ты != null && who.hasLineOfSight((Entity)ты)) {
                    Remark.сказать(who, Lines.БОЙ_КУЛАКАМИ, null, Set.of("меч"));
                }
            }
            return;
        }
        if (who.tickCount % 40 != 0 || !(who.tasks().current() instanceof NothingToDo) && !(who.tasks().current() instanceof Follow)) {
            return;
        }
        Player ты = who.level().getNearestPlayer((Entity)who, 8.0);
        if (!(ты instanceof ServerPlayer) || ты.isSpectator() || !who.hasLineOfSight((Entity)ты)) {
            return;
        }
        int меч = Снаряжение.умеетМечДо();
        if (меч > this.просилМеч && Снаряжение.лучшийМеч(who).isEmpty() && !ДеревянныеВещи.добыча()) {
            this.просилМеч = меч;
            this.ждётС = сейчас;
            this.ждётБроню = false;
            who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("меч"));
            return;
        }
        int броня = Снаряжение.умеетБронюДо();
        if (броня >= 2 && броня > this.просилБроню && !Снаряжение.естьБроня(who) && !ЖелезныеВещи.делает()) {
            this.просилБроню = броня;
            this.ждётС = сейчас;
            this.ждётБроню = true;
            who.ответить(Lines.БОЙ_ДАЙ, ты, Set.of("броня"));
        }
    }

    private static boolean естьБроня(BoryaEntity who) {
        for (EquipmentSlot место : EquipmentSlot.values()) {
            if (место.getType() != EquipmentSlot.Type.HUMANOID_ARMOR || who.getItemBySlot(место).isEmpty()) continue;
            return true;
        }
        return false;
    }

    public void сохранить(CompoundTag тег) {
        тег.putInt("ПросилМеч", this.просилМеч);
        тег.putInt("ПросилБроню", this.просилБроню);
        this.инструменты.сохранить(тег);
    }

    public void прочитать(CompoundTag тег) {
        this.просилМеч = тег.getIntOr("ПросилМеч", 0);
        this.просилБроню = тег.getIntOr("ПросилБроню", 0);
        this.инструменты.прочитать(тег);
    }

    record Получено(ItemStack что, Player от, Identifier вид, Set<String> метки, long когда) {
    }

    record Обратно(ItemStack что, Player от, Set<String> метки, long когда) {
    }
}

