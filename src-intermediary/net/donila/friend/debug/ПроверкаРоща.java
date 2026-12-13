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
import net.donila.friend.box.Box;
import net.donila.friend.debug.Проверка;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Роща;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1542;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2769;
import net.minecraft.class_2902;
import net.minecraft.class_2975;
import net.minecraft.class_3218;
import net.minecraft.class_3481;
import net.minecraft.class_5218;
import net.minecraft.class_5281;
import net.minecraft.class_5321;
import net.minecraft.class_5539;
import net.minecraft.class_5819;
import net.minecraft.class_6808;
import net.minecraft.class_7924;
import net.minecraft.server.MinecraftServer;

final class ПроверкаРоща {
    static final class_2338 ДОМ = new class_2338(4464, 0, -2824);
    static final int R = 3;
    static final int СРУБ_X = 4478;
    static final int СРУБ_Z = -2818;
    static final int[][] ЛЕС = new int[][]{{4476, -2836}, {4482, -2829}, {4488, -2838}, {4484, -2846}};
    static final class_2338 РОЩА = new class_2338(4426, 0, -2866);
    static final int ВДАЛИ_X = 4414;
    static final int ВДАЛИ_Z = -2880;
    static final int[] ДУБ_ВДАЛИ = new int[]{4407, -2886};
    static final int X0 = 4392;
    static final int X1 = 4536;
    static final int Z0 = -2900;
    static final int Z1 = -2748;
    static final class_2338 ХОЛМЫ = new class_2338(5568, 0, -1024);
    static final int ХОЛМЫ_ДО = 90;
    static final int[][] СВОИ = new int[][]{{4462, -2792, 4474, -2780}, {4513, -2832, 4525, -2820}, {4517, -2811, 4529, -2799}, {4526, -2783, 4536, -2767}};
    static final class_5321<class_2975<?, ?>> ДУБ = class_6808.field_35905;
    static final class_5321<class_2975<?, ?>> ТЁМНЫЙ = class_6808.field_35906;
    static final List<Проверка.Пункт> ПУНКТЫ = List.of(new Проверка.Пункт("Роща: срубил дубы, через минуту за саженцами", "Стой в домике. Сцена сама попросит у Бори дерево. Жди 6–7 минут.", "Боря рубит дубы у домика и отдаёт тебе брёвна. Через минуту после последнего дерева говорит «Схожу за саженцами. Будет у меня своя роща.» и за один заход собирает саженцы со всех срубленных дубов. Потом один раз несёт их в сундук. Когда с дубов опадёт листва, идёт ещё раз за тем, что нападало после, и снова в сундук.", с -> {
        ПроверкаРоща.дома(с, true, true, null, new class_1799[0]);
        ПроверкаРоща.лес(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: за саженцами, рощи нет", "Стой в домике рядом с Борей и смотри на восток, в окно.", "Боря сразу говорит «Схожу за саженцами. Будет у меня своя роща.» и идёт к месту в 14 блоках на восток. Подбирает 3 саженца, яблоко и 2 палки. Возвращается и кладёт саженцы в сундук. В окне H: «Собирает саженцы», потом «Кладёт саженцы в сундук».", с -> ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.срубленное(б, 4478, -2818, 3), new class_1799[0])), new Проверка.Пункт("Роща: за саженцами, сундука нет", "Стой в домике рядом с Борей. В домике нет сундука. Жди 30 секунд.", "Боря никуда не идёт: саженцы так и лежат в 14 блоках на восток. Наоборот к сцене «за саженцами, рощи нет».", с -> ПроверкаРоща.дома(с, false, true, б -> ПроверкаРоща.срубленное(б, 4478, -2818, 3), new class_1799[0])), new Проверка.Пункт("Роща: за саженцами, роща уже есть", "Стой в домике рядом с Борей.", "Боря говорит про саженцы любую фразу, кроме «Будет у меня своя роща», и идёт за ними: роща у него уже есть.", с -> ПроверкаРоща.дома(с, true, true, б -> {
        ПроверкаРоща.роща(б, new Object[0]);
        ПроверкаРоща.срубленное(б, 4478, -2818, 3);
    }, new class_1799[0])), new Проверка.Пункт("Роща: за саженцами без тебя", "Ты стоишь в 30 блоках к западу от домика. Смотри на домик.", "Боря выходит и идёт за саженцами молча: облака с фразой нет. Собирает их и несёт в сундук. К тебе по пути не бежит: в окне H нет «Идёт за тобой».", с -> ПроверкаРоща.дома(с, true, false, б -> ПроверкаРоща.срубленное(б, 4478, -2818, 3), new class_1799[0])), new Проверка.Пункт("Роща: первая посадка, 10 саженцев", "Стой в домике. В сундуке 10 саженцев дуба. Потом иди за Борей.", "Боря берёт саженцы из сундука и говорит фразу. Уходит на 40–60 блоков от домика и сажает 10 дубков. Между ними не меньше 2 пустых блоков, и стоят они не ровными рядами. В окне H: «Берёт саженцы из сундука», потом «Сажает рощу». Посадил все: идёт домой, к тебе не бежит.", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(class_1802.field_17535, 10))), new Проверка.Пункт("Роща: 9 саженцев, не идёт", "Стой в домике. В сундуке 9 саженцев. Жди 30 секунд.", "Боря сундук не трогает и сажать не идёт: ему нужно 10. Наоборот к сцене «первая посадка».", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(class_1802.field_17535, 9))), new Проверка.Пункт("Роща: ночью не идёт", "Ночь. Стой в домике. В сундуке 10 саженцев.", "Боря ложится спать. Саженцы не берёт и из домика не уходит.", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(class_1802.field_17535, 10)).ночью()), new Проверка.Пункт("Роща: дождь посреди посадки", "В сундуке 10 саженцев. Иди за Борей. Когда он посадит 3, сцена включит дождь на 30 секунд.", "Пошёл дождь: Боря бросает сажать и сразу прячется (окно H: «Прячется от дождя»), к тебе не бежит. Дождь кончился: он возвращается и досаживает остальные. В сундук между этим не ходит.", с -> ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(class_1802.field_17535, 10)).когда(б -> ПроверкаРоща.посажено(б) >= 3, б -> {
        ПроверкаРоща.дождь(б, true);
        Проверка.через(600, б2 -> ПроверкаРоща.дождь(б2, false));
    })), new Проверка.Пункт("Роща: тёмный дуб квадратом", "Стой в домике. В сундуке 8 саженцев тёмного дуба и 6 берёзы. Иди за Борей.", "Среди посаженных два квадрата 2 на 2 из тёмного дуба, и стоят они не рядом, а через клетку: иначе ветки срастутся. Остальные берёзки по одной.", с -> ПроверкаРоща.дома(с, true, true, null, new class_1799((class_1935)class_1802.field_17540, 8), new class_1799((class_1935)class_1802.field_17537, 6))), new Проверка.Пункт("Роща: у дома рубит рощу", "Стой в домике. Сцена сама попросит у Бори дерево. У домика на восток дубы, роща в 40 блоках на северо-запад.", "Боря идёт не к дубам у домика, а в рощу, и рубит там. Через минуту после последнего дерева собирает саженцы со всех срубленных и сажает их на пустые места рощи. К тебе между этим не бежит: в окне H нет «Идёт за тобой».", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 0, 4, ДУБ, 2, 4, ДУБ, 4, 4, ДУБ, 2, 2, ДУБ), new class_1799[0]);
        ПроверкаРоща.лес(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: вдали от дома рубит ближнее", "Ты и Боря в 70 блоках от домика, за рощей. Рядом дуб. Сцена сама попросит у Бори дерево.", "Боря рубит дуб рядом с тобой, в рощу не идёт: он дальше 64 блоков от дома. Наоборот к сцене «у дома рубит рощу».", с -> {
        ПроверкаРоща.дома(с, true, true, б -> {
            ПроверкаРоща.роща(б, 0, 4, ДУБ, 2, 4, ДУБ, 4, 4, ДУБ, 2, 2, ДУБ);
            б.method_5859(4416.5, ПроверкаРоща.земля((class_3218)б.method_37908(), 4416, -2880), -2879.5);
        }, new class_1799[0]);
        с.деревоНаЗемле(ДУБ_ВДАЛИ[0], ДУБ_ВДАЛИ[1]);
        с.наМесте(new class_2338(4414, ПроверкаРоща.земля(с.мир, 4414, -2880), -2880), 135.0f);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: тёмный дуб рощи рубит до конца", "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще только тёмный дуб.", "Боря идёт в рощу, хотя дуба там нет, и рубит тёмный дуб весь, до последнего бревна, хотя ему нужно 16. Висящих брёвен не остаётся. В лес за дубом не идёт.", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 4, 4, ТЁМНЫЙ), new class_1799[0]);
        ПроверкаРоща.тебеБрёвна(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: тёмный дуб среди дубов", "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще тёмный дуб ближе к домику и три дуба.", "Боря сперва рубит дубы рощи: твоя порода там есть. Не хватило дубов на 16 брёвен: рубит и тёмный дуб, весь, до последнего бревна. В лес не идёт.", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 4, 4, ТЁМНЫЙ, 2, 4, ДУБ, 4, 2, ДУБ, 0, 0, ДУБ), new class_1799[0]);
        ПроверкаРоща.тебеБрёвна(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: два тёмных дуба через клетку", "Стой в домике. Сцена положила тебе в инвентарь дубовые брёвна и сама попросит у Бори дерево. В роще два тёмных дуба через клетку.", "Боря рубит ближний тёмный дуб весь, хотя дуба в роще нет. Брёвен больше 16: второй не трогает, он стоит целый. В лес не идёт.", с -> {
        ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 4, 4, ТЁМНЫЙ, 2, 4, ТЁМНЫЙ), new class_1799[0]);
        ПроверкаРоща.тебеБрёвна(с);
        с.через(40, б -> ПроверкаРоща.попросить(с));
    }), new Проверка.Пункт("Роща: срубил в роще, посадил упавшие", "Стой в домике рядом с Борей. Потом иди за ним в рощу.", "Боря идёт в рощу к месту срубленного дерева, подбирает 3 саженца и тут же сажает их на пустые места рощи. В окне H: «Собирает саженцы», потом «Сажает рощу».", с -> ПроверкаРоща.дома(с, true, true, б -> {
        ПроверкаРоща.роща(б, 0, 0, ДУБ, 4, 0, ДУБ, 0, 4, ДУБ);
        class_2338 сруб = б.роща().клеткаДляПроверки(2, 2);
        ПроверкаРоща.срубленное(б, сруб.method_10263(), сруб.method_10260(), 3);
    }, new class_1799[0])), new Проверка.Пункт("Роща: кинул саженцы, ему мало", "Стой в домике рядом с Борей. Кинь ему саженцы (Q), глядя на него. Сундук пустой.", "Боря подбирает саженцы и говорит «спасибо»-фразу про саженцы. Потом кладёт их в сундук.", с -> {
        ПроверкаРоща.дома(с, true, true, null, new class_1799[0]);
        ПроверкаРоща.тебеСаженцы(с);
    }), new Проверка.Пункт("Роща: кинул саженцы, а их и так много", "Стой в домике рядом с Борей. Кинь ему саженцы (Q), глядя на него. В сундуке 100 саженцев.", "Боря подбирает их и говорит, что саженцев у него и так много. «Спасибо» не говорит. Потом идёт сажать рощу: саженцев больше 10.", с -> {
        ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(class_1802.field_17535, 100));
        ПроверкаРоща.тебеСаженцы(с);
    }), new Проверка.Пункт("Роща: кинул саженцы, хватает", "В сундуке 40 саженцев, у тебя в руке 3. Иди за Борей в рощу. Когда он посадит 2–3 саженца, кинь ему свои (Q), глядя на него.", "Боря подбирает твои саженцы молча: их хватает на рощу, но и не слишком много. И сажает дальше: в сундук их не несёт.", с -> {
        ПроверкаРоща.дома(с, true, true, null, ПроверкаРоща.саженцы(class_1802.field_17535, 40));
        ПроверкаРоща.тебеСаженцы(с);
    }), new Проверка.Пункт("Роща: вышел из мира, роща та же", "В роще уже 5 саженцев, в сундуке 10. Выйди в меню и зайди в мир снова. Потом иди за Борей.", "Боря берёт саженцы и сажает их в ту же рощу, рядом с теми пятью. Новое место не ищет.", с -> ПроверкаРоща.дома(с, true, true, б -> ПроверкаРоща.роща(б, 0, 0, class_1802.field_17535, 2, 0, class_1802.field_17535, 4, 0, class_1802.field_17535, 0, 2, class_1802.field_17535, 4, 2, class_1802.field_17535), ПроверкаРоща.саженцы(class_1802.field_17535, 10))), new Проверка.Пункт("Роща: холмы, лес у дома, первая посадка", "Домик в лесу на холмах. Стой в домике. В сундуке 10 саженцев дуба. Потом иди за Борей.", "Боря берёт саженцы из сундука и говорит фразу. Уходит на 40–60 блоков от домика, на склон, и сажает все 10. Было: саженцы так и лежали в сундуке, Боря сажать не шёл (на холмах ровного места 20 на 20 нет).", с -> {
        ПроверкаРоща.холмы(с.мир);
        ПроверкаРоща.дома(с, ХОЛМЫ, true, true, null, ПроверкаРоща.саженцы(class_1802.field_17535, 10));
    }));

    private ПроверкаРоща() {
    }

    private static Path вМире(class_3218 мир, String имя) {
        return мир.method_8503().method_27050(class_5218.field_24188).resolve(имя);
    }

    static void безСледов(class_3218 мир) {
        class_2680 б;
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
                мир.method_8497(кx, кz);
            }
        }
        int y = ПроверкаРоща.рельеф(мир, ДОМ.method_10263(), ДОМ.method_10260());
        int убрал = 0;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 5; ++dz) {
                class_2338 пол = new class_2338(ДОМ.method_10263() + dx, y - 1, ДОМ.method_10260() + dz);
                if (мир.method_8320(пол).method_27852(class_2246.field_10445)) {
                    мир.method_8652(пол, class_2246.field_10219.method_9564(), 2);
                }
                for (h = 0; h <= 5; ++h) {
                    class_2338 где = пол.method_10086(h + 1);
                    б = мир.method_8320(где);
                    if (!б.method_27852(class_2246.field_10161) && !б.method_27852(class_2246.field_10033) && !б.method_27852(class_2246.field_10149) && !б.method_27852(class_2246.field_10034) && !б.method_26164(class_3481.field_16443)) continue;
                    мир.method_8652(где, class_2246.field_10124.method_9564(), 18);
                }
            }
        }
        for (int x = 4392; x <= 4536; ++x) {
            block9: for (int z = -2900; z <= -2748; ++z) {
                if (ПроверкаРоща.своё(x, z)) continue;
                int верх = мир.method_8624(class_2902.class_2903.field_13202, x, z);
                for (h = верх - 1; h >= верх - 32; --h) {
                    class_2338 p = new class_2338(x, h, z);
                    б = мир.method_8320(p);
                    if (б.method_26164(class_3481.field_15462) || б.method_26164(class_3481.field_15475) || б.method_26164(class_3481.field_15503)) {
                        мир.method_8652(p, class_2246.field_10124.method_9564(), 18);
                        ++убрал;
                        continue;
                    }
                    if (!б.method_26215() && !б.method_45474()) continue block9;
                }
            }
        }
        for (class_1542 e : мир.method_18467(class_1542.class, new class_238(4392.0, (double)(y - 10), -2900.0, 4537.0, (double)(y + 30), -2747.0))) {
            e.method_31472();
        }
        McFriend.LOGGER.info("ПРОВЕРКА | роща: уборка, снял {} блоков саженцев, брёвен и листвы", (Object)убрал);
    }

    private static void безСледовХолмы(class_3218 мир) {
        Path файл = ПроверкаРоща.вМире(мир, "роща-холмы.txt");
        if (!Files.exists(файл, new LinkOption[0])) {
            return;
        }
        int x0 = ХОЛМЫ.method_10263() - 90;
        int x1 = ХОЛМЫ.method_10263() + 90;
        int z0 = ХОЛМЫ.method_10260() - 90;
        int z1 = ХОЛМЫ.method_10260() + 90;
        for (int кx = x0 >> 4; кx <= x1 >> 4; ++кx) {
            for (int кz = z0 >> 4; кz <= z1 >> 4; ++кz) {
                мир.method_8497(кx, кz);
            }
        }
        int y = ПроверкаРоща.рельеф(мир, ХОЛМЫ.method_10263(), ХОЛМЫ.method_10260());
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 5; ++dz) {
                class_2338 пол = new class_2338(ХОЛМЫ.method_10263() + dx, y - 1, ХОЛМЫ.method_10260() + dz);
                if (мир.method_8320(пол).method_27852(class_2246.field_10445)) {
                    мир.method_8652(пол, class_2246.field_10219.method_9564(), 2);
                }
                for (int h = 0; h <= 5; ++h) {
                    class_2338 где = пол.method_10086(h + 1);
                    class_2680 б = мир.method_8320(где);
                    if (!б.method_27852(class_2246.field_10161) && !б.method_27852(class_2246.field_10033) && !б.method_27852(class_2246.field_10149) && !б.method_27852(class_2246.field_10034) && !б.method_26164(class_3481.field_16443)) continue;
                    мир.method_8652(где, class_2246.field_10124.method_9564(), 18);
                }
            }
        }
        int снял = 0;
        for (int x = x0; x <= x1; ++x) {
            for (int z = z0; z <= z1; ++z) {
                class_2338 p = new class_2338(x, мир.method_8624(class_2902.class_2903.field_13202, x, z) - 1, z);
                if (!мир.method_8320(p).method_26164(class_3481.field_15462)) continue;
                мир.method_8652(p, class_2246.field_10124.method_9564(), 18);
                ++снял;
            }
        }
        for (class_1542 e : мир.method_18467(class_1542.class, new class_238((double)x0, (double)(y - 48), (double)z0, (double)(x1 + 1), (double)(y + 48), (double)(z1 + 1)))) {
            e.method_31472();
        }
        try {
            Files.delete(файл);
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | роща: роща-холмы.txt не стёр", (Throwable)e);
        }
        McFriend.LOGGER.info("ПРОВЕРКА | роща: холмы, уборка, снял {} саженцев", (Object)снял);
    }

    private static boolean своё(int x, int z) {
        for (int[] к : СВОИ) {
            if (x < к[0] || x > к[2] || z < к[1] || z > к[3]) continue;
            return true;
        }
        return false;
    }

    private static void навыки(class_3218 мир) {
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

    static int рельеф(class_3218 мир, int x, int z) {
        return мир.method_14178().method_12129().method_16397(x, z, class_2902.class_2903.field_13195, (class_5539)мир, мир.method_14178().method_41248());
    }

    private static int земля(class_3218 мир, int x, int z) {
        мир.method_8497(x >> 4, z >> 4);
        return мир.method_8624(class_2902.class_2903.field_13203, x, z);
    }

    private static void мешок(BoryaEntity б) {
        б.bag().method_5448();
        б.bag().method_5447(35, new class_1799((class_1935)class_1802.field_8831, 64));
        б.bag().method_5447(36, new class_1799((class_1935)class_1802.field_8831, 64));
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8406));
        б.method_6122(class_1268.field_5808, class_1799.field_8037);
        б.method_5673(class_1304.field_6171, class_1799.field_8037);
        б.flip("ходить за мной", false);
    }

    private static Проверка.Сцена дома(Проверка.Сцена с, boolean сундук, boolean внутри, Consumer<BoryaEntity> ещё, class_1799 ... вСундуке) {
        return ПроверкаРоща.дома(с, ДОМ, сундук, внутри, ещё, вСундуке);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Проверка.Сцена дома(Проверка.Сцена с, class_2338 дом, boolean сундук, boolean внутри, Consumer<BoryaEntity> ещё, class_1799 ... вСундуке) {
        class_3218 мир = с.мир;
        ПроверкаРоща.навыки(мир);
        int x = дом.method_10263();
        int z = дом.method_10260();
        int y = ПроверкаРоща.рельеф(мир, x, z);
        class_2338 ящик = new class_2338(x + 2, y, z - 2);
        Placed.ставитНачал();
        try {
            с.домик(дом, 3, true);
            мир.method_8652(new class_2338(x, y + 1, z + 3), class_2246.field_10033.method_9564(), 2);
            мир.method_8652(new class_2338(x, y, z + 3), class_2246.field_10161.method_9564(), 2);
            мир.method_8652(new class_2338(x + 3, y + 1, z), class_2246.field_10124.method_9564(), 2);
            мир.method_8652(new class_2338(x + 3, y, z), class_2246.field_10124.method_9564(), 2);
            class_2680 кровать = (class_2680)class_2246.field_10069.method_9564().method_11657((class_2769)class_2244.field_11177, (Comparable)class_2350.field_11043);
            мир.method_8652(new class_2338(x - 2, y, z - 1), (class_2680)кровать.method_11657((class_2769)class_2244.field_9967, (Comparable)class_2742.field_12557), 2);
            мир.method_8652(new class_2338(x - 2, y, z - 2), (class_2680)кровать.method_11657((class_2769)class_2244.field_9967, (Comparable)class_2742.field_12560), 2);
            if (сундук) {
                мир.method_8652(ящик, class_2246.field_10034.method_9564(), 2);
            }
        }
        finally {
            Placed.ставитКончил();
        }
        if (сундук) {
            class_1263 я = Box.at((class_1937)мир, ящик);
            for (int i = 0; я != null && i < вСундуке.length; ++i) {
                я.method_5447(i, вСундуке[i]);
            }
        }
        if (внутри) {
            с.наМесте(new class_2338(x - 1, y, z + 1), -135.0f);
        } else {
            с.наМесте(new class_2338(x - 30, ПроверкаРоща.земля(мир, x - 30, z), z), -90.0f);
        }
        class_2338 кроватьБори = new class_2338(x - 2, y, z - 2);
        return с.потом(б -> {
            ПроверкаРоща.мешок(б);
            б.method_5859((double)x + 0.5, y, (double)z + 0.5);
            б.кровать().назначить((BoryaEntity)б, кроватьБори);
            if (ещё != null) {
                ещё.accept((BoryaEntity)б);
            }
        });
    }

    private static void срубленное(BoryaEntity б, int x, int z, int саженцев) {
        class_3218 мир = (class_3218)б.method_37908();
        int y = ПроверкаРоща.земля(мир, x, z);
        ПроверкаРоща.бросить(мир, x + 1, z, new class_1799((class_1935)class_1802.field_17535, 1));
        ПроверкаРоща.бросить(мир, x - 1, z + 1, new class_1799((class_1935)class_1802.field_17535, 1));
        ПроверкаРоща.бросить(мир, x + 2, z - 2, new class_1799((class_1935)class_1802.field_17535, Math.max(1, саженцев - 2)));
        ПроверкаРоща.бросить(мир, x, z - 1, new class_1799((class_1935)class_1802.field_8279));
        ПроверкаРоща.бросить(мир, x - 2, z - 1, new class_1799((class_1935)class_1802.field_8600, 2));
        б.роща().срубленоДляПроверки(мир, new class_2338(x, y, z));
    }

    private static void бросить(class_3218 мир, int x, int z, class_1799 что) {
        class_1542 e = new class_1542((class_1937)мир, (double)x + 0.5, (double)ПроверкаРоща.земля(мир, x, z) + 0.1, (double)z + 0.5, что);
        e.method_18799(class_243.field_1353);
        e.method_6988();
        мир.method_8649((class_1297)e);
    }

    private static void вырастить(class_3218 мир, class_5321<class_2975<?, ?>> что, class_2338 низ) {
        мир.method_8652(низ, class_2246.field_10124.method_9564(), 2);
        boolean вышло = ((class_2975)мир.method_30349().method_30530(class_7924.field_41239).method_31140(что)).method_12862((class_5281)мир, мир.method_14178().method_12129(), class_5819.method_43049((long)низ.method_10063()), низ);
        McFriend.LOGGER.info("ПРОВЕРКА | роща: {} у {} {}", new Object[]{что.method_29177().method_12832(), низ.method_23854(), вышло ? "выросло" : "НЕ выросло"});
    }

    private static void роща(BoryaEntity б, Object ... клеткиИДеревья) {
        class_3218 мир = (class_3218)б.method_37908();
        б.роща().поставитьДляПроверки(мир, РОЩА, true);
        int k = 0;
        while (k + 2 < клеткиИДеревья.length) {
            class_2338 низ = б.роща().клеткаДляПроверки((Integer)клеткиИДеревья[k], (Integer)клеткиИДеревья[k + 1]);
            Object что = клеткиИДеревья[k + 2];
            if (что instanceof class_1792) {
                class_1792 саженец = (class_1792)что;
                мир.method_8652(низ, ((class_1747)саженец).method_7711().method_9564(), 2);
            } else {
                class_5321 вид = (class_5321)что;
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

    private static class_1799[] саженцы(class_1792 что, int сколько) {
        ArrayList<class_1799> вышло = new ArrayList<class_1799>();
        while (сколько > 0) {
            int n = Math.min(64, сколько);
            вышло.add(new class_1799((class_1935)что, n));
            сколько -= n;
        }
        return (class_1799[])вышло.toArray(class_1799[]::new);
    }

    private static void дождь(BoryaEntity б, boolean льёт) {
        MinecraftServer сервер = б.method_37908().method_8503();
        if (льёт) {
            сервер.method_30002().method_27910(0, 24000, true, false);
        } else {
            сервер.method_30002().method_27910(24000, 0, false, false);
            сервер.method_30002().method_8519(0.0f);
        }
        Проверка.погодаТебе(сервер, льёт);
        McFriend.LOGGER.info("ПРОВЕРКА | роща: дождь {}", (Object)(льёт ? "пошёл" : "кончился"));
    }

    private static void тебеСаженцы(Проверка.Сцена с) {
        с.ты.method_31548().method_5447(с.ты.method_31548().field_7545, new class_1799((class_1935)class_1802.field_17535, 3));
    }

    private static void тебеБрёвна(Проверка.Сцена с) {
        с.ты.method_31548().method_7394(new class_1799((class_1935)class_1802.field_8583, 16));
    }

    private static void холмы(class_3218 мир) {
        try {
            Files.writeString(ПроверкаРоща.вМире(мир, "роща-холмы.txt"), (CharSequence)"да", new OpenOption[0]);
        }
        catch (IOException e) {
            McFriend.LOGGER.warn("ПРОВЕРКА | роща: роща-холмы.txt не записал", (Throwable)e);
        }
    }

    static int посажено(BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        class_2338 угол = б.роща().угол();
        if (угол == null) {
            return 0;
        }
        int n = 0;
        int с = Роща.сторона();
        for (class_2338 p : class_2338.method_10094((int)угол.method_10263(), (int)(угол.method_10264() - 4), (int)угол.method_10260(), (int)(угол.method_10263() + с - 1), (int)(угол.method_10264() + 6), (int)(угол.method_10260() + с - 1))) {
            if (!мир.method_8320(p).method_26164(class_3481.field_15462)) continue;
            ++n;
        }
        return n;
    }
}

