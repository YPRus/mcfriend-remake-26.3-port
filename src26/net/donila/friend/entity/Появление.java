/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.entity.МирЗагружен;
import net.donila.friend.item.КиркаХозяйки;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.talk.Язык;
import net.donila.friend.task.ДругойМир;
import net.donila.friend.task.Spots;
import net.donila.friend.task.Teleport;
import net.donila.friend.task.Уход;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.Level;

public final class Появление
extends SavedData {
    private static final String ИМЯ = "mcfriend_borya_appeared";
    private static final SavedDataType<Появление> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace(ИМЯ), Появление::new, SavedDataSupport.codec(Появление::load, value -> value.writeNbt(new CompoundTag())), null);
    private static final long ПЕРВЫЕ_ДНИ = 1L;
    public static boolean первыеДниНаСтенде;
    private static final boolean СТЕНД;
    private static final long НОВЫЙ_МИР = 1200L;
    private boolean решено;
    // Постоянный учёт: игрок -> UUID его Бори. Не зависит от загрузки чанков.
    private final Map<String, String> владельцы = new HashMap<String, String>();
    private static final Set<UUID> ЗАГРУЖЕНЫ;

    public static boolean первыеДни(Level мир) {
        return (!СТЕНД || первыеДниНаСтенде) && мир.getDefaultClockTime() / 24000L < 1L;
    }

    private Появление() {
    }

    private static Появление load(CompoundTag тег) {
        Появление память = new Появление();
        память.решено = тег.getBooleanOr("решено", false);
        if (тег.contains("Хозяева")) {
            CompoundTag карта = тег.getCompoundOrEmpty("Хозяева");
            for (String ключ : карта.keySet()) {
                память.владельцы.put(ключ, карта.getStringOr(ключ, ""));
            }
        }
        return память;
    }

    public CompoundTag writeNbt(CompoundTag nbt) {
        nbt.putBoolean("решено", this.решено);
        CompoundTag карта = new CompoundTag();
        for (Map.Entry<String, String> e : this.владельцы.entrySet()) {
            карта.putString(e.getKey(), e.getValue());
        }
        nbt.put("Хозяева", карта);
        return nbt;
    }

    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof BoryaEntity боря) {
                McFriend.LOGGER.info("Боря: load uuid={} owner={} id={} dimension={} pos={}",
                        боря.getUUID(), боря.хозяин(), боря.getId(), level.dimension().identifier(), боря.blockPosition());
            }
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof BoryaEntity боря) {
                McFriend.LOGGER.info("Боря: unload uuid={} owner={} id={} dimension={} pos={} reason={}",
                        боря.getUUID(), боря.хозяин(), боря.getId(), level.dimension().identifier(),
                        боря.blockPosition(), боря.getRemovalReason());
            }
        });
        ServerPlayConnectionEvents.JOIN.register((связь, отправитель, сервер) -> {
            Появление.вошёл(связь.getPlayer(), сервер);
            Появление.обновитьИмена(сервер);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((связь, сервер) -> {
            ЗАГРУЖЕНЫ.remove(связь.getPlayer().getUUID());
            Появление.обновитьИмена(сервер);
        });
        // Яйцо — обычный предмет и при смерти выпадает. Если игрок умер до
        // призыва Бори (особенно в лаве), он оставался без яйца до перезахода.
        // На респавне возвращаем яйцо, если Бори у игрока так и нет.
        ServerPlayerEvents.AFTER_RESPAWN.register((старый, новый, жив) -> {
            if (!жив && новый != null) {
                Появление.послеСмерти(новый);
            }
        });
        PayloadTypeRegistry.serverboundPlay().register(МирЗагружен.TYPE, МирЗагружен.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(МирЗагружен.TYPE, (знак, context) -> context.server().execute(() -> Появление.загрузился(context.player())));
    }

    private static void послеСмерти(ServerPlayer игрок) {
        MinecraftServer сервер = игрок.level().getServer();
        if (сервер == null || игрок.isSpectator() || Уход.ушёл(игрок.level(), игрок.getUUID())) {
            return;
        }
        Появление память = Появление.память(сервер);
        if (память.владельцы.containsKey(игрок.getUUID().toString())) {
            return;
        }
        if (Появление.найтиПоХозяину(сервер, игрок.getUUID()) != null) {
            return;
        }
        ItemStack яйцо = new ItemStack((ItemLike)net.donila.friend.item.ModItems.BORYA_EGG);
        if (!игрок.getInventory().contains(яйцо)) {
            игрок.getInventory().add(яйцо);
            игрок.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    Язык.т("Боря: яйцо снова у тебя — можешь позвать меня.", Язык.английский(игрок.clientInformation().language()))), false);
            McFriend.LOGGER.info("Боря: яйцо возвращено после смерти игроку {}", игрок.getName().getString());
        }
    }

    public static void загрузился(ServerPlayer игрок) {
        if (игрок != null) {
            ЗАГРУЖЕНЫ.add(игрок.getUUID());
        }
    }

    static boolean загружен(Player игрок) {
        return ЗАГРУЖЕНЫ.contains(игрок.getUUID());
    }

    public static void поздороваться(BoryaEntity боря) {
        // Первую фразу говорим один раз за жизнь Бори, а не при каждом входе
        // в мир (issue #5). Флаг переживает перезапуск — хранится в NBT.
        if (боря.здоровался()) {
            боря.поздороваться(false);
            return;
        }
        if (!Lines.знаем(Lines.ПЕРВАЯ_ФРАЗА)) {
            боря.поздороваться(false);
            return;
        }
        for (Player игрок : ((net.minecraft.server.level.ServerLevel)боря.level()).players()) {
            if (!игрок.isAlive() || игрок.isSpectator() || !Появление.загружен(игрок) || !Teleport.наЭкране(игрок, боря) || !Remark.сказать(боря, Lines.ПЕРВАЯ_ФРАЗА, null)) continue;
            боря.здоровался(true);
            боря.поздороваться(false);
            McFriend.LOGGER.info("Боря: новый мир — ты меня увидел, первая фраза");
            return;
        }
    }

    /**
     * Учёт хозяев должен быть общим для всех измерений, как и «Боря ушёл
     * навсегда» в {@link Уход}. Раньше состояние бралось из мира, в котором
     * игрок вошёл, поэтому реконнект в аду/Крае не видел Борю из верхнего мира
     * и разрешал создать второго.
     */
    private static Появление память(MinecraftServer сервер) {
        return SavedDataSupport.getOrCreate(сервер.overworld(), FACTORY, ИМЯ, Появление::load);
    }

    /** Ищет Борю по UUID во всех измерениях: его чанк может быть загружен не там, где игрок. */
    private static BoryaEntity найти(MinecraftServer сервер, String uuid) {
        for (ServerLevel мир : сервер.getAllLevels()) {
            for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive() && uuid.equals(б.getUUID().toString()))) {
                return боря;
            }
        }
        return null;
    }

    public static BoryaEntity найтиПоХозяину(MinecraftServer сервер, UUID хозяин) {
        for (ServerLevel мир : сервер.getAllLevels()) {
            for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive() && хозяин.equals(б.хозяин()))) {
                return боря;
            }
        }
        return null;
    }

    /** Уже есть Боря — в любом измерении или в сохранении мира. Нужно яйцу, чтобы не спавнить копию. */
    public static boolean ужеЕсть(ServerPlayer игрок) {
        MinecraftServer сервер = игрок.level().getServer();
        if (сервер == null) {
            return false;
        }
        return естьЗапись(игрок) || Появление.найтиПоХозяину(сервер, игрок.getUUID()) != null;
    }

    public static boolean естьЗапись(ServerPlayer игрок) {
        return Появление.память(игрок.level().getServer()).владельцы.containsKey(игрок.getUUID().toString());
    }

    private static void вошёл(ServerPlayer игрок, MinecraftServer сервер) {
        ЗАГРУЖЕНЫ.remove(игрок.getUUID());
        if (System.getProperty("fabric-api.gametest") != null || игрок.isSpectator()) {
            return;
        }
        ServerLevel мир = игрок.level();
        if (Уход.ушёл(мир, игрок.getUUID())) {
            return;
        }
        Появление память = Появление.память(сервер);
        String ключ = игрок.getUUID().toString();
        String известный = память.владельцы.get(ключ);

        // У игрока уже есть Боря — даже если его чанк сейчас не загружен.
        // Раньше проверка смотрела только загруженные сущности и спавнила второго.
        if (известный != null) {
            BoryaEntity боря = Появление.найти(сервер, известный);
            if (боря != null && (боря.хозяин() == null || игрок.getUUID().equals(боря.хозяин()))) {
                боря.хозяин(игрок.getUUID());
                Появление.назвать(боря, игрок);
                if (боря.level() == мир) {
                    боря.поздороваться(true);
                }
                return;
            }
            BoryaEntity свой = Появление.найтиПоХозяину(сервер, игрок.getUUID());
            if (свой != null) {
                закрепить(свой, игрок);
            }
            // Незагруженная сущность может вернуться в любой момент.
            // Запись освобождается при подтверждённой смерти, а не по таймеру.
            return;
        }

        // Подхватываем ничейного Борю рядом, только если он ещё никому не принадлежит.
        for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive() && б.хозяин() == null && б.distanceToSqr((Entity)игрок) <= 4096.0)) {
            боря.хозяин(игрок.getUUID());
            память.владельцы.put(ключ, боря.getUUID().toString());
            память.setDirty();
            Появление.назвать(боря, игрок);
            боря.поздороваться(true);
            return;
        }

        // Старое сохранение без записи хозяина: ищем своего Борю во всех мирах.
        BoryaEntity свой = Появление.найтиПоХозяину(сервер, игрок.getUUID());
        if (свой != null) {
            память.владельцы.put(ключ, свой.getUUID().toString());
            память.setDirty();
            return;
        }

        // В аду и Крае Боря не живёт (см. BoryaEntity#canTeleportBetween).
        // Не выдаём там яйцо: иначе копия появится, пока настоящий Боря ждёт
        // в незагруженном чанке верхнего мира.
        if (!ДругойМир.верхний((Level)мир)) {
            return;
        }

        // Вместо авто-спавна игрок получает яйцо и решает сам — нужен Боря или нет.
        ItemStack яйцо = new ItemStack((ItemLike)net.donila.friend.item.ModItems.BORYA_EGG);
        if (!игрок.getInventory().contains(яйцо)) {
            игрок.getInventory().add(яйцо);
            игрок.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    Язык.т("Боря: решишь позвать меня — используй яйцо Бори.", Язык.английский(игрок.clientInformation().language()))), false);
            McFriend.LOGGER.info("Боря: выдано яйцо игроку {}", игрок.getName().getString());
        }
    }

    /**
     * Боря погиб по-настоящему (например, /kill или падение в бездну). Снимаем
     * запись «у игрока есть Боря», иначе яйцо навсегда отвечает «Боря уже с
     * тобой», хотя сущности в мире нет, и нового Борю можно получить только
     * перезаходом в мир.
     */
    public static void забыть(BoryaEntity боря) {
        MinecraftServer сервер = боря.level().getServer();
        if (сервер == null) {
            return;
        }
        Появление память = Появление.память(сервер);
        String uuid = боря.getUUID().toString();
        boolean изменено = память.владельцы.entrySet().removeIf(запись -> uuid.equals(запись.getValue()));
        if (боря.хозяин() != null) {
            String хозяин = боря.хозяин().toString();
            if (uuid.equals(память.владельцы.get(хозяин))) {
                память.владельцы.remove(хозяин);
                изменено = true;
            }
        }
        if (изменено) {
            память.setDirty();
            McFriend.LOGGER.info("Боря: погиб по-настоящему, запись хозяина снята ({})", uuid);
            Появление.обновитьИмена(сервер);
        }
    }

    public static void закрепить(BoryaEntity боря, ServerPlayer игрок) {
        боря.хозяин(игрок.getUUID());
        Появление память = Появление.память(игрок.level().getServer());
        память.владельцы.put(игрок.getUUID().toString(), боря.getUUID().toString());
        память.setDirty();
        Появление.назвать(боря, игрок);
        // Появился ещё один Боря — у остальных тоже может включиться ник.
        Появление.обновитьИмена(игрок.level().getServer());
    }

    static void назвать(BoryaEntity боря, ServerPlayer игрок) {
        // В одиночке и на сервере с одним Борей ник хозяина не нужен:
        // надпись «Боря · ник» висит над котом без смысла (issue #7).
        if (!Появление.показыватьХозяина(игрок.level().getServer())) {
            боря.setCustomName(null);
            боря.setCustomNameVisible(false);
            return;
        }
        net.minecraft.ChatFormatting[] цвета = new net.minecraft.ChatFormatting[]{
            net.minecraft.ChatFormatting.GOLD, net.minecraft.ChatFormatting.YELLOW,
            net.minecraft.ChatFormatting.GREEN, net.minecraft.ChatFormatting.AQUA,
            net.minecraft.ChatFormatting.LIGHT_PURPLE, net.minecraft.ChatFormatting.RED,
            net.minecraft.ChatFormatting.BLUE, net.minecraft.ChatFormatting.DARK_GREEN};
        net.minecraft.ChatFormatting цвет = цвета[Math.abs(игрок.getUUID().hashCode()) % цвета.length];
        net.minecraft.network.chat.Component имя = net.minecraft.network.chat.Component.translatable("entity.mcfriend.borya")
            .append(" · ").append(игрок.getName())
            .copy().withStyle(цвет);
        боря.setCustomName(имя);
        боря.setCustomNameVisible(true);
        McFriend.LOGGER.info("Боря: закреплён за {} ({})", игрок.getName().getString(), имя.getString());
    }

    private static boolean показыватьХозяина(MinecraftServer сервер) {
        if (сервер == null) {
            return false;
        }
        // На выделенном сервере Борь несколько и хозяин в надписи полезен.
        if (сервер.isDedicatedServer()) {
            return true;
        }
        // В одиночке/на LAN — только если Боря не один.
        return Появление.память(сервер).владельцы.size() > 1;
    }

    /** Пересчитать надписи, когда игрок зашёл/вышел или появился ещё один Боря. */
    public static void обновитьИмена(MinecraftServer сервер) {
        if (сервер == null) {
            return;
        }
        for (ServerLevel мир : сервер.getAllLevels()) {
            for (BoryaEntity боря : мир.getEntities(ModEntities.BORYA, б -> б.isAlive())) {
                UUID хозяин = боря.хозяин();
                if (хозяин == null) {
                    continue;
                }
                ServerPlayer игрок = сервер.getPlayerList().getPlayer(хозяин);
                if (игрок != null) {
                    Появление.назвать(боря, игрок);
                }
            }
        }
    }

    public static BoryaEntity появиться(ServerPlayer игрок) {
        ServerLevel мир = игрок.level();
        if (Уход.ушёл(мир, игрок.getUUID())) {
            McFriend.LOGGER.info("Боря: ушёл из этого мира навсегда — не появляюсь");
            return null;
        }
        BoryaEntity боря = (BoryaEntity)ModEntities.BORYA.create((Level)мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST);
        if (боря == null) {
            return null;
        }
        // Раньше Боря появлялся с двумя стаками земли «на постройки». Игрок
        // видел бесплатные блоки в инвентаре и жаловался, что Боря строит
        // мосты из них на воде. Материалы он должен добывать/просить сам.
        боря.bag().setItem(27, КиркаХозяйки.новая());
        BlockPos я = игрок.blockPosition();
        BlockPos место = Spots.near((BlockGetter)мир, Spots.of((Level)мир), я, 2, 4, 4, 3, я, боря.getBbHeight());
        Vec3 где = Vec3.atBottomCenterOf((Vec3i)(место != null ? место : я));
        float поворот = (float)(Math.atan2(игрок.getZ() - где.z, игрок.getX() - где.x) * 180.0 / Math.PI) - 90.0f;
        боря.snapTo(где.x, где.y, где.z, поворот, 0.0f);
        боря.setYHeadRot(поворот);
        боря.finalizeSpawn((ServerLevelAccessor)мир, мир.getCurrentDifficultyAt(боря.blockPosition()), EntitySpawnReason.COMMAND, null);
        мир.addFreshEntity((Entity)боря);
        McFriend.LOGGER.info("Боря: новый мир — появился рядом с тобой, {}", боря.blockPosition().toShortString());
        return боря;
    }

    static {
        СТЕНД = System.getProperty("fabric-api.gametest") != null;
        ЗАГРУЖЕНЫ = ConcurrentHashMap.newKeySet();
    }
}

