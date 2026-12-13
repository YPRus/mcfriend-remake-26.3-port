/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.debug.Проверка;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Роща;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.data.worldgen.features.TreeFeatures;

final class ПроверкаРоща {
    static final BlockPos ДОМ = new BlockPos(4464, 0, -2824);
    static final int R = 3;
    static final int СРУБ_X = 4478;
    static final int СРУБ_Z = -2818;
    static final int[][] ЛЕС = new int[][]{{4476, -2836}, {4482, -2829}, {4488, -2838}, {4484, -2846}};
    static final BlockPos РОЩА = new BlockPos(4426, 0, -2866);
    static final int ВДАЛИ_X = 4414;
    static final int ВДАЛИ_Z = -2880;
    static final int[] ДУБ_ВДАЛИ = new int[]{4407, -2886};
    static final int X0 = 4392;
    static final int X1 = 4536;
    static final int Z0 = -2900;
    static final int Z1 = -2748;
    static final BlockPos ХОЛМЫ = new BlockPos(5568, 0, -1024);
    static final int ХОЛМЫ_ДО = 90;
    static final int[][] СВОИ = new int[][]{{4462, -2792, 4474, -2780}, {4513, -2832, 4525, -2820}, {4517, -2811, 4529, -2799}, {4526, -2783, 4536, -2767}};
    static final ResourceKey<Feature> ДУБ = TreeFeatures.OAK;
    static final ResourceKey<Feature> ТЁМНЫЙ = TreeFeatures.DARK_OAK;
    static final List<Проверка.Пункт> ПУНКТЫ = List.of(new Проверка.Пункт("Роща: срубил дубы, через минуту за саженцами", "Стой в домике. Сцена сама попросит у Бори дерево. Жди 6–7 минут.", "Боря рубит дубы у домика и отдаёт тебе брёвна. Через минуту после последнего дерева говорит «Схожу за саженцами. Будет у меня своя роща.» и за один заход собирает саженцы со всех срубленных дубов. Потом один раз несёт их в сундук. Когда с дубов опадёт листва, идёт ещё раз за тем, что нападало после, и снова в сундук.", с -> {
        ПроверкаРоща.дома(с, true, true, null, new ItemStack[0]);
        ПроверкаРоща.лес(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: за саженцами, рощи нет", "Стой в домике рядом с Борей и смотри на восток, в окно.", "Боря сразу говорит «Схожу за саженцами. Будет у меня своя роща.» и идёт к месту в 14 блоках на восток. Подбирает 3 саженца, яблоко и 2 палки. Возвращается и кладёт саженцы в сундук. В окне H: «Собирает саженцы», потом «Кладёт саженцы в сундук».", с -> ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.срубленное(б, 4478, -2818, 3), new ItemStack[0])), new Проверка.Пункт("Роща: за саженцами, сундука нет", "Стой в домике рядом с Борей. В домике нет сундука. Жди 30 секунд.", "Боря никуда не идёт: саженцы так и лежат в 14 блоках на восток. Наоборот к сцене «за саженцами, рощи нет».", с -> ПроверкаРоща.дома(с, false, true, б -> ПроверкаРоща.срубленное(б, 4478, -2818, 3), new ItemStack[0])), new Проверка.Пункт("Роща: за саженцами, роща уже есть", "Стой в домике рядом с Борей.", "Боря говорит про саженцы любую фразу, кроме «Будет у меня своя роща», и идёт за ними: роща у него уже есть.", с -> ПроверкаРоща.дома(с, true, true, б -> {
        ПроверкаРоща.роща(б, new Object[0]);
        ПроверкаРоща.срубленное(б, 4478, -2818, 3);
    }, new ItemStack[0])), new Проверка.Пункт("Роща: за саженцами без тебя", "Ты стоишь в 30 блоках к западу от домика. Смотри на домик.", "Боря выходит и идёт за саженцами молча: облака с фразой нет. Собирает их и несёт в сундук. К тебе по пути не бежит: в окне H нет «Идёт за тобой».", с -> ПроверкаРоща.дома(с, true, false, б -> ПроверкаРоща.срубленное(б, 4478, -2818, 3), new ItemStack[0])), new Проверка.Пункт("Роща: первая посадка, 10 саженцев", "Стой в домике. В сундуке 10 саженцев дуба. Потом иди за Борей.", "Боря берёт саженцы из сундука и говорит фразу. Уходит на 40–60 блоков от домика и сажает 10 дубков. Между ними не меньше 2 пустых блоков, и стоят они не ровными рядами. В окне H: «Берёт саженцы из сундука», потом «Сажает рощу». Посадил все: идёт домой, к тебе не бежит.", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(Items.OAK_SAPLING, 10))), new Проверка.Пункт("Роща: 9 саженцев, не идёт", "Стой в домике. В сундуке 9 саженцев. Жди 30 секунд.", "Боря сундук не трогает и сажать не идёт: ему нужно 10. Наоборот к сцене «первая посадка».", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(Items.OAK_SAPLING, 9))), new Проверка.Пункт("Роща: ночью не идёт", "Ночь. Стой в домике. В сундуке 10 саженцев.", "Боря ложится спать. Саженцы не берёт и из домика не уходит.", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(Items.OAK_SAPLING, 10)).ночью()), new Проверка.Пункт("Роща: дождь посреди посадки", "В сундуке 10 саженцев. Иди за Борей. Когда он посадит 3, сцена включит дождь на 30 секунд.", "Пошёл дождь: Боря бросает сажать и сразу прячется (окно H: «Прячется от дождя»), к тебе не бежит. Дождь кончился: он возвращается и досаживает остальные. В сундук между этим не ходит.", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(Items.OAK_SAPLING, 10)).когда(б -> ПроверкаРоща.посажено(б) >= 3, б -> {
        ПроверкаРоща.дождь(б, true);
        Проверка.через(600, б2 -> ПроверкаРоща.дождь(б2, false));
    })), new Проверка.Пункт("Роща: тёмный дуб квадратом", "Стой в домике. В сундуке 8 саженцев тёмного дуба и 6 берёзы. Иди за Борей.", "Среди посаженных два квадрата 2 на 2 из тёмного дуба, и стоят они не рядом, а через клетку: иначе ветки срастутся. Остальные берёзки по одной.", с -> ПроверкаРоща.дома(с, true, true, null, new ItemStack((ItemLike)Items.DARK_OAK_SAPLING, 8), new ItemStack((ItemLike)Items.BIRCH_SAPLING, 6))), new Проверка.Пункт("Роща: у дома рубит рощу", "Стой в домике. Сцена сама попросит у Бори дерево. У домика на восток дубы, роща в 40 блоках на северо-запад.", "Боря идёт не к дубам у домика, а в рощу, и рубит там. Через минуту после последнего дерева собирает саженцы со всех срубленных и сажает их на пустые места рощи. К тебе между этим не бежит: в окне H нет «Идёт за тобой».", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 0, 4, ДУБ, 2, 4, ДУБ, 4, 4, ДУБ, 2, 2, ДУБ), new ItemStack[0]);
        ПроверкаРоща.лес(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: вдали от дома рубит ближнее", "Ты и Боря в 70 блоках от домика, за рощей. Рядом дуб. Сцена сама попросит у Бори дерево.", "Боря рубит дуб рядом с тобой, в рощу не идёт: он дальше 64 блоков от дома. Наоборот к сцене «у дома рубит рощу».", с -> {
        ПроверкаРоща.дома(с, true, true, б -> {
            ПроверкаРоща.роща(б, 0, 4, ДУБ, 2, 4, ДУБ, 4, 4, ДУБ, 2, 2, ДУБ);
            б.requestTeleport(4416.5, ПроверкаРоща.земля((ServerLevel)б.level(), 4416, -2880), -2879.5);
        }, new ItemStack[0]);
        с.деревоНаЗемле(ДУБ_ВДАЛИ[0], ДУБ_ВДАЛИ[1]);
        с.наМесте(new BlockPos(4414, ПроверкаРоща.земля(с.мир, 4414, -2880), -2880), 135.0f);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: тёмный дуб рощи рубит до конца", "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще только тёмный дуб.", "Боря идёт в рощу, хотя дуба там нет, и рубит тёмный дуб весь, до последнего бревна, хотя ему нужно 16. Висящих брёвен не остаётся. В лес за дубом не идёт.", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 4, 4, ТЁМНЫЙ), new ItemStack[0]);
        ПроверкаРоща.тебеБрёвна(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: тёмный дуб среди дубов", "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще тёмный дуб ближе к домику и три дуба.", "Боря сперва рубит дубы рощи: твоя порода там есть. Не хватило дубов на 16 брёвен: рубит и тёмный дуб, весь, до последнего бревна. В лес не идёт.", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 4, 4, ТЁМНЫЙ, 2, 4, ДУБ, 4, 2, ДУБ, 0, 0, ДУБ), new ItemStack[0]);
        ПроверкаРоща.тебеБрёвна(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: два тёмных дуба через клетку", "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще два тёмных дуба через клетку.", "Боря рубит ближний тёмный дуб весь, хотя дуба в роще нет. Брёвен больше 16: второй не трогает, он стоит целый. В лес не идёт.", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 4, 4, ТЁМНЫЙ, 2, 4, ТЁМНЫЙ), new ItemStack[0]);
        ПроверкаРоща.тебеБрёвна(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: срубил в роще, посадил упавшие", "Стой в домике рядом с Борей. Потом иди за ним в рощу.", "Боря идёт в рощу к месту срубленного дерева, подбирает 3 саженца и тут же сажает их на пустые места рощи. В окне H: «Собирает саженцы», потом «Сажает рощу».", с -> ПроверкаРоща.дома(с, true, true, б -> {
        ПроверкаРоща.роща(б, 0, 0, ДУБ, 4, 0, ДУБ, 0, 4, ДУБ);
        BlockPos сруб = б.роща().клеткаДляПроверки(2, 2);
        ПроверкаРоща.срубленное(б, сруб.getX(), сруб.getZ(), 3);
    }, new ItemStack[0])), new Проверка.Пункт("Роща: кинул саженцы, ему мало", "Стой в домике рядом с Борей. Кинь ему саженцы (Q), глядя на него. Сундук пустой.", "Боря подбирает саженцы и говорит «спасибо»-фразу про саженцы. Потом кладёт их в сундук.", с -> {
        ПроверкаРоща.дома(с, true, true, null, new ItemStack[0]);
        ПроверкаРоща.тебеСаженцы(с);
    }), new Проверка.Пункт("Роща: кинул саженцы, а их и так много", "Стой в домике рядом с Борей. Кинь ему саженцы (Q), глядя на него. В сундуке 100 саженцев.", "Боря подбирает их и говорит, что саженцев у него и так много. «Спасибо» не говорит. Потом идёт сажать рощу: саженцев больше 10.", с -> {
        ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(Items.OAK_SAPLING, 100));
        ПроверкаРоща.тебеСаженцы(с);
    }), new Проверка.Пункт("Роща: кинул саженцы, хватает", "В сундуке 40 саженцев, у тебя в руке 3. Иди за Борей в рощу. Когда он посадит 2–3 саженца, кинь ему свои (Q), глядя на него.", "Боря подбирает твои саженцы молча: их хватает на рощу, но и не слишком много. И сажает дальше: в сундук их не несёт.", с -> {
        ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(Items.OAK_SAPLING, 40));
        ПроверкаРоща.тебеСаженцы(с);
    }), new Проверка.Пункт("Роща: вышел из мира, роща та же", "В роще уже 5 саженцев, в сундуке 10. Выйди в меню и зайди в мир снова. Потом иди за Борей.", "Боря берёт саженцы и сажает их в ту же рощу, рядом с теми пятью. Новое место не ищет.", с -> ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 0, 0, Items.OAK_SAPLING, 2, 0, Items.OAK_SAPLING, 4, 0, Items.OAK_SAPLING, 0, 2, Items.OAK_SAPLING, 4, 2, Items.OAK_SAPLING), ПроверкаРоща.саженцы(Items.OAK_SAPLING, 10))), new Проверка.Пункт("Роща: холмы, лес у дома, первая посадка", "Домик в лесу на холмах. Стой в домике. В сундуке 10 саженцев дуба. Потом иди за Борей.", "Боря берёт саженцы из сундука и говорит фразу. Уходит на 40–60 блоков от домика, на склон, и сажает все 10. Было: саженцы так и лежали в сундуке, Боря сажать не шёл (на холмах ровного места 20 на 20 нет).", с -> {
        ПроверкаРоща.холмы(с.мир);
        ПроверкаРоща.дома(с, ХОЛМЫ, true, true, null, ПроверкаРоща.саженцы(Items.OAK_SAPLING, 10));
    }));

    private ПроверкаРоща() {
    }

    private static Path вМире(ServerLevel мир, String имя) {
        return мир.getServer().getWorldPath(LevelResource.ROOT).resolve(имя);
    }

    static void безСледов(ServerLevel мир) {
        BlockState б;
        int h;
        Path файл = ПроверкаРоща.вМире(мир, "роща-навыки.txt");
        if (Files.exists(файл, new LinkOption[0])) {
            try {
                for (String строка : Files.readAllLines(файл)) {
                    String[] вк = строка.strip().split(" ");
                    if (вк.length != 3 || OpenSkills.открыт(вк[1], вк[2]) != "+".equals(вк[0])) continue;
                    OpenSkills.переключить(вк[1], вк[2]);
                }
                Files.delete(файл);
            }
            catch (IOException e) {
                McFriend.LOGGER.warn("ПРОВЕРКА | роща: навыки не вернул", (Throwable)e);
            }
        }
        Роща.наСтенде = Boolean.getBoolean("mcfriend.grove.stand");
        ПроверкаРоща.безСледовХолмы(мир);
        if (!Files.exists(ПроверкаРоща.вМире(мир, "роща-была.txt"), new LinkOption[0])) {
            return;
        }
        for (int кx = 274; кx <= 283; ++кx) {
            for (int кz = -182; кz <= -172; ++кz) {
                мир.getChunk(кx, кz);
            }
        }
        int y = ПроверкаРоща.рельеф(мир, ДОМ.getX(), ДОМ.getZ());
        int убрал = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 5; ++dz) {
                BlockPos пол = new BlockPos(ДОМ.getX() + dx, y - 1, ДОМ.getZ() + dz);
                if (мир.getBlockState(пол).is(Blocks.COBBLESTONE)) {
                    мир.setBlock(пол, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                }
                for (h = 0; h <= 5; ++h) {
                    BlockPos где = пол.above(h + 1);
                    б = мир.getBlockState(где);
                    if (!(б.getBlock() == Blocks.OAK_PLANKS) && !(б.getBlock() == Blocks.GLASS) && !(б.getBlock() == Blocks.OAK_DOOR) && !(б.getBlock() == Blocks.CHEST) && !б.getBlock().builtInRegistryHolder().is(BlockTags.BEDS)) continue;
                    мир.setBlock(где, Blocks.AIR.defaultBlockState(), 18);
                }
            }
        }
        for (int x = 4392; x <= 4536; ++x) {
            block9: for (int z = -2900; z <= -2748; ++z) {
                if (ПроверкаРоща.своё(x, z)) continue;
                int верх = мир.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                for (h = верх - 1; h >= верх - 32; --h) {
                    BlockPos p = new BlockPos(x, h, z);
                    б = мир.getBlockState(p);
                    if (б.getBlock().builtInRegistryHolder().is(BlockTags.SAPLINGS) || б.getBlock().builtInRegistryHolder().is(BlockTags.LOGS) || б.getBlock().builtInRegistryHolder().is(BlockTags.LEAVES)) {
                        мир.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
                        ++убрал;
                        continue;
                    }
                    if (!б.isAir() && !б.canBeReplaced()) continue block9;
                }
            }
        }
        for (ItemEntity e : мир.getEntitiesOfClass(ItemEntity.class, new AABB(4392.0, (double)(y - 10), -2900.0, 4537.0, (double)(y + 30), -2747.0), entity -> !entity.isSpectator())) {
            e.discard();
        }
        McFriend.LOGGER.info("ПРОВЕРКА | роща: уборка, снял {} блоков саженцев, брёвен и листвы", убрал);
    }

    private static void безСледовХолмы(ServerLevel мир) {
        Path файл = ПроверкаРоща.вМире(мир, "роща-холмы.txt");
        if (!Files.exists(файл, new LinkOption[0])) {
            return;
        }
        int x0 = ХОЛМЫ.getX() - 90;
        int x1 = ХОЛМЫ.getX() + 90;
        int z0 = ХОЛМЫ.getZ() - 90;
        int z1 = ХОЛМЫ.getZ() + 90;
        for (int кx = x0 >> 4; кx <= x1 >> 4; ++кx) {
            for (int кz = z0 >> 4; кz <= z1 >> 4; ++кz) {
                мир.getChunk(кx, кz);
            }
        }
        int y = ПроверкаРоща.рельеф(мир, ХОЛМЫ.getX(), ХОЛМЫ.getZ());
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 5; ++dz) {
                BlockPos пол = new BlockPos(ХОЛМЫ.getX() + dx, y - 1, ХОЛМЫ.getZ() + dz);
                if (мир.getBlockState(пол).is(Blocks.COBBLESTONE)) {
                    мир.setBlock(пол, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                }
                for (int h = 0; h <= 5; ++h) {
                    BlockPos где = пол.above(h + 1);
                    BlockState б = мир.getBlockState(где);
                    if (!(б.getBlock() == Blocks.OAK_PLANKS) && !(б.getBlock() == Blocks.GLASS) && !(б.getBlock() == Blocks.OAK_DOOR) && !(б.getBlock() == Blocks.CHEST) && !б.getBlock().builtInRegistryHolder().is(BlockTags.BEDS)) continue;
                    мир.setBlock(где, Blocks.AIR.defaultBlockState(), 18);
                }
            }
        }
        int снял = 0;
        for (int x = x0; x <= x1; ++x) {
            for (int z = z0; z <= z1; ++z) {
                BlockPos p = new BlockPos(x, мир.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
                if (!мир.getBlockState(p).is(BlockTags.SAPLINGS)) continue;
                мир.setBlock(p, Blocks.AIR.defaultBlockState(), 18);
                ++снял;
            }
        }
        for (ItemEntity e : мир.getEntitiesOfClass(ItemEntity.class, new AABB((double)x0, (double)(y - 48), (double)z0, (double)(x1 + 1), (double)(y + 48), (double)(z1 + 1)), entity -> !entity.isSpectator())) {
            e.discard();
        }
        try {
            Files.delete(файл);
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | роща: роща-холмы.txt не стёр", (Throwable)e);
        }
        McFriend.LOGGER.info("ПРОВЕРКА | роща: холмы, уборка, снял {} саженцев", снял);
    }

    private static boolean своё(int x, int z) {
        for (int[] к : СВОИ) {
            if (x < к[0] || x > к[2] || z < к[1] || z > к[3]) continue;
            return true;
        }
        return false;
    }

    private static void навыки(ServerLevel мир) {
        ArrayList<String> поменял = new ArrayList<String>();
        if (!OpenSkills.открыт("borya", "и1")) {
            OpenSkills.открыть("borya", "и1");
            поменял.add("+ borya и1");
        }
        if (OpenSkills.открыт("borya", "добыча")) {
            OpenSkills.переключить("borya", "добыча");
            поменял.add("- borya добыча");
        }
        try {
            Files.write(ПроверкаРоща.вМире(мир, "роща-навыки.txt"), поменял, new OpenOption[0]);
            Files.writeString(ПроверкаРоща.вМире(мир, "роща-была.txt"), (CharSequence)"да", new OpenOption[0]);
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | роща: список навыков не записал", (Throwable)e);
        }
    }

    static int рельеф(ServerLevel мир, int x, int z) {
        return мир.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, (LevelHeightAccessor)мир, мир.getChunkSource().randomState());
    }

    private static int земля(ServerLevel мир, int x, int z) {
        мир.getChunk(x >> 4, z >> 4);
        return мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static void мешок(BoryaEntity б) {
        б.bag().clearContent();
        б.bag().setItem(35, new ItemStack((ItemLike)Items.DIRT, 64));
        б.bag().setItem(36, new ItemStack((ItemLike)Items.DIRT, 64));
        б.bag().setItem(0, new ItemStack((ItemLike)Items.WOODEN_AXE));
        б.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        б.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        б.flip("ходить за мной", false);
    }

    private static Проверка.Сцена дома(Проверка.Сцена с, boolean сундук, boolean внутри, Consumer<BoryaEntity> ещё, ItemStack ... вСундуке) {
        return ПроверкаРоща.дома(с, ДОМ, сундук, внутри, ещё, вСундуке);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Проверка.Сцена дома(Проверка.Сцена с, BlockPos дом, boolean сундук, boolean внутри, Consumer<BoryaEntity> ещё, ItemStack ... вСундуке) {
        ServerLevel мир = с.мир;
        ПроверкаРоща.навыки(мир);
        int x = дом.getX();
        int z = дом.getZ();
        int y = ПроверкаРоща.рельеф(мир, x, z);
        BlockPos ящик = new BlockPos(x + 2, y, z - 2);
        Placed.ставитНачал();
        try {
            с.домик(дом, 3, true);
            мир.setBlock(new BlockPos(x, y + 1, z + 3), Blocks.GLASS.defaultBlockState(), 2);
            мир.setBlock(new BlockPos(x, y, z + 3), Blocks.OAK_PLANKS.defaultBlockState(), 2);
            мир.setBlock(new BlockPos(x + 3, y + 1, z), Blocks.AIR.defaultBlockState(), 2);
            мир.setBlock(new BlockPos(x + 3, y, z), Blocks.AIR.defaultBlockState(), 2);
            BlockState кровать = (BlockState)Blocks.BED.red().defaultBlockState().setValue((Property)BedBlock.FACING, (Comparable)Direction.NORTH);
            мир.setBlock(new BlockPos(x - 2, y, z - 1), (BlockState)кровать.setValue((Property)BedBlock.PART, (Comparable)BedPart.FOOT), 2);
            мир.setBlock(new BlockPos(x - 2, y, z - 2), (BlockState)кровать.setValue((Property)BedBlock.PART, (Comparable)BedPart.HEAD), 2);
            if (сундук) {
                мир.setBlock(ящик, Blocks.CHEST.defaultBlockState(), 2);
            }
        }
        finally {
            Placed.ставитКончил();
        }
        if (сундук) {
            Container я = net.donila.friend.box.Box.at((Level)мир, ящик);
            for (int i = 0; я != null && i < вСундуке.length; ++i) {
                я.setItem(i, вСундуке[i]);
            }
        }
        if (внутри) {
            с.наМесте(new BlockPos(x - 1, y, z + 1), -135.0f);
        } else {
            с.наМесте(new BlockPos(x - 30, ПроверкаРоща.земля(мир, x - 30, z), z), -90.0f);
        }
        BlockPos кроватьБори = new BlockPos(x - 2, y, z - 2);
        return с.потом(б -> {
            ПроверкаРоща.мешок(б);
            б.requestTeleport((double)x + 0.5, y, (double)z + 0.5);
            б.кровать().назначить((BoryaEntity)б, кроватьБори);
            if (ещё != null) {
                ещё.accept((BoryaEntity)б);
            }
        });
    }

    private static void срубленное(BoryaEntity б, int x, int z, int саженцев) {
        ServerLevel мир = (ServerLevel)б.level();
        int y = ПроверкаРоща.земля(мир, x, z);
        ПроверкаРоща.бросить(мир, x + 1, z, new ItemStack((ItemLike)Items.OAK_SAPLING, 1));
        ПроверкаРоща.бросить(мир, x - 1, z + 1, new ItemStack((ItemLike)Items.OAK_SAPLING, 1));
        ПроверкаРоща.бросить(мир, x + 2, z - 2, new ItemStack((ItemLike)Items.OAK_SAPLING, Math.max(1, саженцев - 2)));
        ПроверкаРоща.бросить(мир, x, z - 1, new ItemStack((ItemLike)Items.APPLE));
        ПроверкаРоща.бросить(мир, x - 2, z - 1, new ItemStack((ItemLike)Items.STICK, 2));
        б.роща().срубленоДляПроверки(мир, new BlockPos(x, y, z));
    }

    private static void бросить(ServerLevel мир, int x, int z, ItemStack что) {
        ItemEntity e = new ItemEntity((Level)мир, (double)x + 0.5, (double)ПроверкаРоща.земля(мир, x, z) + 0.1, (double)z + 0.5, что);
        e.setDeltaMovement(Vec3.ZERO);
        e.setDefaultPickUpDelay();
        мир.addFreshEntity((Entity)e);
    }

    private static void вырастить(ServerLevel мир, ResourceKey<Feature> что, BlockPos низ) {
        мир.setBlock(низ, Blocks.AIR.defaultBlockState(), 2);
        boolean вышло = мир.registryAccess().lookupOrThrow(Registries.FEATURE).getOrThrow(что).value().place((WorldGenLevel)мир, мир.getChunkSource().getGenerator(), RandomSource.create((long)низ.asLong()), низ);
        McFriend.LOGGER.info("ПРОВЕРКА | роща: {} у {} {}", new Object[]{что.identifier().getPath(), низ.toShortString(), вышло ? "выросло" : "НЕ выросло"});
    }

    private static void роща(BoryaEntity б, Object ... клеткиИДеревья) {
        ServerLevel мир = (ServerLevel)б.level();
        б.роща().поставитьДляПроверки(мир, РОЩА, true);
        int k = 0;
        while (k + 2 < клеткиИДеревья.length) {
            BlockPos низ = б.роща().клеткаДляПроверки((Integer)клеткиИДеревья[k], (Integer)клеткиИДеревья[k + 1]);
            Object что = клеткиИДеревья[k + 2];
            if (что instanceof Item) {
                Item саженец = (Item)что;
                мир.setBlock(низ, ((BlockItem)саженец).getBlock().defaultBlockState(), 2);
            } else {
                ResourceKey вид = (ResourceKey)что;
                ПроверкаРоща.вырастить(мир, вид, низ);
            }
            k += 3;
        }
    }

    private static void лес(Проверка.Сцена с) {
        for (int[] д : ЛЕС) {
            с.деревоНаЗемле(д[0], д[1]);
        }
    }

    private static void попросить(Проверка.Сцена с) {
        Wheel.выбрал(с.ты, new WheelPick("дерево", Long.MIN_VALUE));
    }

    private static ItemStack[] саженцы(Item что, int сколько) {
        ArrayList<ItemStack> вышло = new ArrayList<ItemStack>();
        while (сколько > 0) {
            int n = Math.min(64, сколько);
            вышло.add(new ItemStack((ItemLike)что, n));
            сколько -= n;
        }
        return (ItemStack[])вышло.toArray(ItemStack[]::new);
    }

    private static void дождь(BoryaEntity б, boolean льёт) {
        MinecraftServer сервер = б.level().getServer();
        if (льёт) {
            net.donila.friend.data.WeatherSupport.setWeather(сервер.overworld(), 0, 24000, true, false);
        } else {
            net.donila.friend.data.WeatherSupport.setWeather(сервер.overworld(), 24000, 0, false, false);
            сервер.overworld().setRainLevel(0.0f);
        }
        Проверка.погодаТебе(сервер, льёт);
        McFriend.LOGGER.info("ПРОВЕРКА | роща: дождь {}", (льёт ? "пошёл" : "кончился"));
    }

    private static void тебеСаженцы(Проверка.Сцена с) {
        с.ты.getInventory().setItem(с.ты.getInventory().getSelectedSlot(), new ItemStack((ItemLike)Items.OAK_SAPLING, 3));
    }

    private static void тебеБрёвна(Проверка.Сцена с) {
        с.ты.getInventory().add(new ItemStack((ItemLike)Items.OAK_LOG, 16));
    }

    private static void холмы(ServerLevel мир) {
        try {
            Files.writeString(ПроверкаРоща.вМире(мир, "роща-холмы.txt"), (CharSequence)"да", new OpenOption[0]);
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | роща: роща-холмы.txt не записал", (Throwable)e);
        }
    }

    static int посажено(BoryaEntity б) {
        ServerLevel мир = (ServerLevel)б.level();
        BlockPos угол = б.роща().угол();
        if (угол == null) {
            return 0;
        }
        int n = 0;
        int с = Роща.сторона();
        for (BlockPos p : BlockPos.betweenClosed((int)угол.getX(), (int)(угол.getY() - 4), (int)угол.getZ(), (int)(угол.getX() + с - 1), (int)(угол.getY() + 6), (int)(угол.getZ() + с - 1))) {
            if (!мир.getBlockState(p).is(BlockTags.SAPLINGS)) continue;
            ++n;
        }
        return n;
    }
}

