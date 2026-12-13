/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.List;
import java.util.function.Consumer;
import net.donila.friend.debug.Проверка;
import net.donila.friend.debug.ПроверкаГолод;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Presence;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.skills.OpenSkills;
import net.donila.friend.task.Teleport;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1667;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2183;
import net.minecraft.class_2244;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2742;
import net.minecraft.class_2769;
import net.minecraft.class_2902;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5539;
import net.minecraft.server.MinecraftServer;

final class ПроверкаДомИд {
    static final class_2338 ДОМИК = new class_2338(4423, 0, -3103);
    static final int X = 4650;
    static final int Z = -3100;
    static final class_2338 НОВЫЙ = new class_2338(4658, 0, -3086);
    static final class_2338 НОВЫЙ_БЫЛ = new class_2338(4658, 0, -3114);
    static final class_2338 ПЕЩЕРА = new class_2338(4643, 30, -3103);
    static final class_2338 РУЧЕЙ_НИЗ = new class_2338(4686, 2, -3025);
    static final class_2338 РУЧЕЙ_ВЕРХ = new class_2338(4674, 17, -3040);
    static final int[][] ЗАГОНЫ = new int[][]{{4642, -3100}, {4575, -3100}};
    static final int[][] КРОВАТИ = new int[][]{{4648, -3098}, {4646, -3098}, {4625, -3097}};
    private static class_2338 пруд;
    static final List<Проверка.Пункт> ПУНКТЫ;
    static final class_2338 ЯМА_БЛОК;

    private ПроверкаДомИд() {
    }

    private static int рельеф(class_3218 мир, int x, int z) {
        return мир.method_14178().method_12129().method_16397(x, z, class_2902.class_2903.field_13195, (class_5539)мир, мир.method_14178().method_41248());
    }

    static void безСледов(class_3218 мир) {
        int dz;
        int y;
        if (пруд != null) {
            for (int dx = -4; dx <= 4; ++dx) {
                for (int dz2 = -4; dz2 <= 4; ++dz2) {
                    for (int dy = -2; dy <= -1; ++dy) {
                        class_2338 где = пруд.method_10069(dx, dy, dz2);
                        if (мир.method_8316(где).method_15769()) continue;
                        мир.method_8652(где, class_2246.field_10566.method_9564(), 2);
                    }
                }
            }
            пруд = null;
        }
        for (int[] з : ЗАГОНЫ) {
            class_2338 где;
            int h;
            int dx;
            y = ПроверкаДомИд.рельеф(мир, з[0], з[1]);
            for (dx = -2; dx <= 2; ++dx) {
                for (dz = -2; dz <= 2; ++dz) {
                    for (h = -1; h <= 4; ++h) {
                        где = new class_2338(з[0] + dx, y + h, з[1] + dz);
                        if (!мир.method_8320(где).method_27852(class_2246.field_9987)) continue;
                        мир.method_8652(где, h < 0 ? class_2246.field_10340.method_9564() : class_2246.field_10124.method_9564(), 2);
                    }
                }
            }
            for (dx = -2; dx <= 2; ++dx) {
                for (dz = -2; dz <= 2; ++dz) {
                    for (h = 0; h <= 4; ++h) {
                        где = new class_2338(з[0] + dx, y + h, з[1] + dz);
                        if (!мир.method_8320(где).method_27852(class_2246.field_10340)) continue;
                        мир.method_8652(где, class_2246.field_10124.method_9564(), 2);
                    }
                }
            }
        }
        for (int[] к : КРОВАТИ) {
            y = ПроверкаДомИд.рельеф(мир, к[0], к[1]);
            for (int h = -1; h <= 3; ++h) {
                for (dz = -1; dz <= 0; ++dz) {
                    class_2338 где = new class_2338(к[0], y + h, к[1] + dz);
                    if (!(мир.method_8320(где).method_26204() instanceof class_2244)) continue;
                    мир.method_8652(где, class_2246.field_10124.method_9564(), 2);
                }
            }
        }
        int[] к = ЗАГОНЫ[0];
        int верх = ПроверкаДомИд.рельеф(мир, к[0], к[1]);
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz3 = -2; dz3 <= 2; ++dz3) {
                for (int вy = мир.method_31607() + 5; вy < верх; ++вy) {
                    class_2338 где = new class_2338(к[0] + dx, вy, к[1] + dz3);
                    if (!мир.method_8320(где).method_27852(class_2246.field_9987)) continue;
                    мир.method_8652(где, class_2246.field_10340.method_9564(), 2);
                }
            }
        }
        for (class_2338 домик : List.of(НОВЫЙ, НОВЫЙ_БЫЛ)) {
            int y2 = ПроверкаДомИд.рельеф(мир, домик.method_10263(), домик.method_10260());
            for (int dx = -3; dx <= 3; ++dx) {
                for (int dz4 = -3; dz4 <= 4; ++dz4) {
                    for (int h = 0; h <= 6; ++h) {
                        class_2338 где = new class_2338(домик.method_10263() + dx, y2 + h, домик.method_10260() + dz4);
                        class_2680 что = мир.method_8320(где);
                        if (!что.method_27852(class_2246.field_10161) && !что.method_27852(class_2246.field_10149) && !(что.method_26204() instanceof class_2244) && !что.method_27852(class_2246.field_10034) && !что.method_27852(class_2246.field_9980) && !что.method_27852(class_2246.field_10181) && !что.method_27852(class_2246.field_10336)) continue;
                        мир.method_8652(где, class_2246.field_10124.method_9564(), домик == НОВЫЙ_БЫЛ ? 3 : 2);
                    }
                }
            }
        }
    }

    private static Проверка.Сцена далеко(Проверка.Сцена с, int даль) {
        return ПроверкаДомИд.чисто(с).домик(ДОМИК).поле(4650, -3100, даль).заТобой().через(1, BoryaEntity::заМнойДалекоСразу);
    }

    private static Проверка.Сцена чисто(Проверка.Сцена с) {
        if (OpenSkills.открыт("borya", "бой")) {
            OpenSkills.переключить("borya", "бой");
        }
        OpenSkills.закрытьВетку("fight");
        MineProgress.сброс();
        с.ты.method_6016(class_1294.field_5925);
        return с;
    }

    private static int земля(class_3218 мир, int x, int z) {
        return мир.method_8624(class_2902.class_2903.field_13203, x, z);
    }

    private static void уДома(BoryaEntity б) {
        HomeMemory.Дом дом = б.дом().дом();
        б.flip("ходить за мной", false);
        б.method_5859(дом.x(), дом.низ(), дом.z());
        б.домой();
    }

    private static void кровать(class_3218 мир, int x, int y, int z) {
        class_2680 к = (class_2680)class_2246.field_10069.method_9564().method_11657((class_2769)class_2244.field_11177, (Comparable)class_2350.field_11043);
        мир.method_8652(new class_2338(x, y, z), (class_2680)к.method_11657((class_2769)class_2244.field_9967, (Comparable)class_2742.field_12557), 2);
        мир.method_8652(new class_2338(x, y, z - 1), (class_2680)к.method_11657((class_2769)class_2244.field_9967, (Comparable)class_2742.field_12560), 2);
        Placed.of(мир).отметить(new class_2338(x, y, z));
        Placed.of(мир).отметить(new class_2338(x, y, z - 1));
    }

    private static void поставить(class_3218 мир, class_2338 где, class_2680 что) {
        мир.method_8652(где, что, 2);
        Placed.of(мир).отметить(где);
    }

    private static void обжить(class_3218 мир, class_2338 центр) {
        int x = центр.method_10263();
        int z = центр.method_10260();
        int y = ПроверкаДомИд.рельеф(мир, x, z);
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                for (int h = 0; h <= 4; ++h) {
                    class_2338 где = new class_2338(x + dx, y + h, z + dz);
                    class_2680 что = мир.method_8320(где);
                    if (!что.method_27852(class_2246.field_10161) && !что.method_27852(class_2246.field_10149)) continue;
                    Placed.of(мир).отметить(где);
                }
            }
        }
        ПроверкаДомИд.поставить(мир, new class_2338(x - 1, y, z + 1), class_2246.field_10034.method_9564());
        ПроверкаДомИд.поставить(мир, new class_2338(x + 1, y, z + 1), class_2246.field_9980.method_9564());
        ПроверкаДомИд.поставить(мир, new class_2338(x, y, z - 1), class_2246.field_10181.method_9564());
        ПроверкаДомИд.поставить(мир, new class_2338(x, y + 1, z - 1), class_2246.field_10336.method_9564());
    }

    private static void загон(BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        class_2338 у = new class_2338(б.method_31477(), ПроверкаДомИд.рельеф(мир, б.method_31477(), б.method_31479()), б.method_31479());
        б.method_5859((double)у.method_10263() + 0.5, у.method_10264(), (double)у.method_10260() + 0.5);
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                мир.method_8652(у.method_10069(dx, -1, dz), class_2246.field_9987.method_9564(), 2);
                boolean стена = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                for (int h = 0; h <= 2; ++h) {
                    мир.method_8652(у.method_10069(dx, h, dz), стена ? class_2246.field_9987.method_9564() : class_2246.field_10124.method_9564(), 2);
                }
            }
        }
    }

    private static void вПещеру(BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        class_2338 лучше = null;
        double ближе = Double.MAX_VALUE;
        for (class_2338 к : class_2338.method_10097((class_2338)ПЕЩЕРА.method_10069(-4, -3, -4), (class_2338)ПЕЩЕРА.method_10069(4, 3, 4))) {
            boolean пусто;
            boolean пол = !мир.method_8320(к.method_10074()).method_26220((class_1922)мир, к.method_10074()).method_1110() && мир.method_8316(к.method_10074()).method_15769();
            boolean bl = пусто = мир.method_8320(к).method_26215() && мир.method_8320(к.method_10084()).method_26215();
            if (!пол || !пусто || !(к.method_10262((class_2382)ПЕЩЕРА) < ближе)) continue;
            ближе = к.method_10262((class_2382)ПЕЩЕРА);
            лучше = к.method_10062();
        }
        class_2338 тут = лучше == null ? ПЕЩЕРА : лучше;
        б.method_5859((double)тут.method_10263() + 0.5, тут.method_10264(), (double)тут.method_10260() + 0.5);
        б.method_18799(class_243.field_1353);
    }

    private static void послеОкна(BoryaEntity б) {
        Проверка.ждать(кто -> !кто.method_5805() || Teleport.окноОткрыто(кто), кто -> Проверка.ждать(к -> !к.method_5805() || !Teleport.окноОткрыто(к), к -> {
            if (к.method_5805() && к.method_23318() < (double)(к.method_37908().method_8624(class_2902.class_2903.field_13203, к.method_31477(), к.method_31479()) - 5)) {
                к.tasks().прервать((BoryaEntity)к, "окно H закрыто");
            }
        }));
    }

    private static void скелет(BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        class_1308 м = (class_1308)class_1299.field_6137.method_5883((class_1937)мир);
        int x = б.method_31477() + 4;
        int z = б.method_31479() - 12;
        м.method_5808((double)x + 0.5, (double)ПроверкаДомИд.земля(мир, x, z), (double)z + 0.5, 0.0f, 0.0f);
        м.method_5673(class_1304.field_6169, new class_1799((class_1935)class_1802.field_8267));
        м.method_5977(true);
        м.method_5971();
        мир.method_8649((class_1297)м);
        м.method_5702(class_2183.class_2184.field_9851, б.method_19538());
        ПроверкаДомИд.стрела(б, м);
        Проверка.через(50, кто -> {
            if (кто.method_5805() && м.method_5805()) {
                ПроверкаДомИд.стрела(кто, м);
            }
        });
    }

    private static void когдаБежит(BoryaEntity б) {
        double x = б.method_23317();
        double z = б.method_23321();
        Проверка.ждать(кто -> !кто.method_5805() || Math.hypot(кто.method_23317() - x, кто.method_23321() - z) >= 10.0, кто -> {
            if (кто.method_5805()) {
                ПроверкаДомИд.скелет(кто);
            }
        });
    }

    private static void стрела(BoryaEntity б, class_1308 стрелок) {
        class_3218 мир = (class_3218)б.method_37908();
        class_1667 а = (class_1667)class_1299.field_6122.method_5883((class_1937)мир);
        class_243 от = стрелок.method_19538().method_1020(б.method_19538()).method_18805(1.0, 0.0, 1.0).method_1029();
        class_243 цель = б.method_19538().method_1019(б.method_18798()).method_1031(0.0, (double)б.method_17682() * 0.6, 0.0);
        class_243 старт = цель.method_1019(от.method_1021(2.0));
        а.method_7432((class_1297)стрелок);
        а.method_5814(старт.field_1352, старт.field_1351, старт.field_1350);
        а.method_7438(1.0);
        а.method_7485(-от.field_1352, 0.0, -от.field_1350, 2.2f, 0.0f);
        мир.method_8649((class_1297)а);
    }

    private static void пчела(BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        class_1308 м = (class_1308)class_1299.field_20346.method_5883((class_1937)мир);
        м.method_5808(б.method_23317() + 1.5, б.method_23318() + 1.0, б.method_23321(), 0.0f, 0.0f);
        м.method_5971();
        мир.method_8649((class_1297)м);
    }

    private static void пчелаПослеОкна(BoryaEntity б) {
        if (!б.method_5805()) {
            return;
        }
        if (!Teleport.окноОткрыто(б)) {
            Проверка.через(5, ПроверкаДомИд::пчелаПослеОкна);
            return;
        }
        Проверка.через(40, кто -> {
            if (кто.method_5805()) {
                ПроверкаДомИд.пчела(кто);
            }
        });
    }

    private static void вРучей(Проверка.Сцена с, BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        мир.method_8497(РУЧЕЙ_НИЗ.method_10263() >> 4, РУЧЕЙ_НИЗ.method_10260() >> 4);
        мир.method_8497(РУЧЕЙ_ВЕРХ.method_10263() >> 4, РУЧЕЙ_ВЕРХ.method_10260() >> 4);
        float поворот = (float)Math.toDegrees(Math.atan2(-(РУЧЕЙ_НИЗ.method_10263() - РУЧЕЙ_ВЕРХ.method_10263()), РУЧЕЙ_НИЗ.method_10260() - РУЧЕЙ_ВЕРХ.method_10260()));
        с.ты.method_14251(мир, (double)РУЧЕЙ_ВЕРХ.method_10263() + 0.5, (double)РУЧЕЙ_ВЕРХ.method_10264(), (double)РУЧЕЙ_ВЕРХ.method_10260() + 0.5, поворот, 25.0f);
        с.ты.method_6092(new class_1293(class_1294.field_5925, 2400, 0, false, false));
        б.method_5859((double)РУЧЕЙ_НИЗ.method_10263() + 0.5, РУЧЕЙ_НИЗ.method_10264(), (double)РУЧЕЙ_НИЗ.method_10260() + 0.5);
        б.method_18799(class_243.field_1353);
        б.flip("ходить за мной", true);
    }

    private static void зверь(BoryaEntity б, class_1299<? extends class_1308> вид, int dx, int dz) {
        class_3218 мир = (class_3218)б.method_37908();
        class_1308 м = (class_1308)вид.method_5883((class_1937)мир);
        int x = б.method_31477() + dx;
        int z = б.method_31479() + dz;
        м.method_5808((double)x + 0.5, (double)ПроверкаДомИд.земля(мир, x, z), (double)z + 0.5, 0.0f, 0.0f);
        м.method_5971();
        мир.method_8649((class_1297)м);
    }

    private static Consumer<BoryaEntity> послеКнопки(final int тиков, final Consumer<BoryaEntity> что) {
        return new Consumer<BoryaEntity>(){

            @Override
            public void accept(BoryaEntity б) {
                if (!б.method_5805()) {
                    return;
                }
                if (б.домойПоКнопке()) {
                    Проверка.через(тиков, что);
                } else {
                    Проверка.через(5, this);
                }
            }
        };
    }

    private static void тыВпереди(BoryaEntity б) {
        double dz;
        class_3218 мир = (class_3218)б.method_37908();
        HomeMemory.Дом дом = б.дом().дом();
        class_3222 ты = мир.method_8503().method_3760().method_14571().stream().findFirst().orElse(null);
        if (дом == null || ты == null || !б.домойПоКнопке()) {
            return;
        }
        double dx = дом.x() - б.method_23317();
        double до = Math.hypot(dx, dz = дом.z() - б.method_23321());
        if (до < 40.0) {
            return;
        }
        int x = (int)Math.floor(б.method_23317() + dx / до * 30.0);
        int z = (int)Math.floor(б.method_23321() + dz / до * 30.0);
        block0: for (int r = 0; r <= 6; ++r) {
            for (int ax = -r; ax <= r; ++ax) {
                for (int az = -r; az <= r; ++az) {
                    мир.method_8497(x + ax >> 4, z + az >> 4);
                    class_2338 к = new class_2338(x + ax, ПроверкаДомИд.земля(мир, x + ax, z + az), z + az);
                    if (!мир.method_8316(к).method_15769() || !мир.method_8316(к.method_10074()).method_15769()) continue;
                    x += ax;
                    z += az;
                    break block0;
                }
            }
        }
        float поворот = (float)Math.toDegrees(Math.atan2(-(б.method_23317() - ((double)x + 0.5)), б.method_23321() - ((double)z + 0.5)));
        ты.method_14251(мир, (double)x + 0.5, (double)ПроверкаДомИд.земля(мир, x, z), (double)z + 0.5, поворот, 0.0f);
    }

    private static void когдаУшёл(BoryaEntity б) {
        if (!б.method_5805()) {
            return;
        }
        class_3222 ты = ((class_3218)б.method_37908()).method_8503().method_3760().method_14571().stream().findFirst().orElse(null);
        if (б.домойПоКнопке() && ты != null && (double)б.method_5739((class_1297)ты) > 65.0) {
            ПроверкаДомИд.тыВпереди(б);
            return;
        }
        Проверка.через(10, ПроверкаДомИд::когдаУшёл);
    }

    private static void ждатьОкно(BoryaEntity б) {
        if (!б.method_5805()) {
            return;
        }
        if (!Teleport.окноОткрыто(б)) {
            Проверка.через(5, ПроверкаДомИд::ждатьОкно);
            return;
        }
        Проверка.через(40, кто -> {
            class_3218 мир = (class_3218)кто.method_37908();
            int x = 4575;
            кто.method_5859((double)x + 0.5, ПроверкаДомИд.земля(мир, x, -3100), -3099.5);
            ПроверкаДомИд.загон(кто);
            кто.flip("ходить за мной", true);
        });
    }

    private static void бьёт(BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        class_1308 з = (class_1308)class_1299.field_6051.method_5883((class_1937)мир);
        int x = б.method_31477() - 2;
        int z = б.method_31479();
        з.method_5808((double)x + 0.5, (double)ПроверкаДомИд.земля(мир, x, z), (double)z + 0.5, 0.0f, 0.0f);
        з.method_5971();
        мир.method_8649((class_1297)з);
        б.method_5643(б.method_48923().method_48812((class_1309)з), 2.0f);
    }

    private static void вооружить(BoryaEntity б) {
        б.bag().method_5447(0, new class_1799((class_1935)class_1802.field_8802));
        б.method_5673(class_1304.field_6169, new class_1799((class_1935)class_1802.field_8805));
        б.method_5673(class_1304.field_6174, new class_1799((class_1935)class_1802.field_8058));
        б.method_5673(class_1304.field_6172, new class_1799((class_1935)class_1802.field_8348));
        б.method_5673(class_1304.field_6166, new class_1799((class_1935)class_1802.field_8285));
    }

    private static void вПруд(BoryaEntity б) {
        class_2338 ц;
        class_3218 мир = (class_3218)б.method_37908();
        int bx = б.method_31477();
        int bz = б.method_31479();
        int y = ПроверкаДомИд.земля(мир, bx, bz + 5);
        пруд = ц = new class_2338(bx, y, bz + 5);
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                for (int dy = -2; dy <= 3; ++dy) {
                    мир.method_8652(ц.method_10069(dx, dy, dz), dy < 0 ? class_2246.field_10382.method_9564() : class_2246.field_10124.method_9564(), 2);
                }
            }
        }
        class_1308 первый = null;
        for (int dx : new int[]{-1, 1}) {
            class_1308 м = (class_1308)class_1299.field_6051.method_5883((class_1937)мир);
            int x = bx + dx;
            int z = bz - 2;
            м.method_5808((double)x + 0.5, (double)ПроверкаДомИд.земля(мир, x, z), (double)z + 0.5, 0.0f, 0.0f);
            м.method_5971();
            мир.method_8649((class_1297)м);
            первый = первый == null ? м : первый;
        }
        б.method_5859((double)bx + 0.5, y - 1, (double)bz + 2.5);
        б.method_5643(б.method_48923().method_48812(первый), 3.0f);
    }

    private static void дождь(BoryaEntity б) {
        MinecraftServer сервер = б.method_37908().method_8503();
        сервер.method_30002().method_27910(0, 24000, true, false);
        Проверка.погодаТебе(сервер, true);
    }

    private static void вЯме(BoryaEntity б) {
        class_3218 мир = (class_3218)б.method_37908();
        мир.method_8652(ЯМА_БЛОК, class_2246.field_10445.method_9564(), 3);
        б.постройка().положил(ЯМА_БЛОК);
        б.flip("ходить за мной", false);
        б.method_5859((double)ЯМА_БЛОК.method_10263() + 0.5, (double)ЯМА_БЛОК.method_10264() + 1.0, (double)ЯМА_БЛОК.method_10260() + 0.5);
        б.домой();
    }

    static {
        ПУНКТЫ = List.of(new Проверка.Пункт("Иди домой: кнопка", "Нажми R.", "В колесе есть «Иди домой», кнопка не серая.", с -> ПроверкаДомИд.далеко(с, 5)), new Проверка.Пункт("Иди домой: ты стоишь рядом", "Нажми R, потом «Иди домой». Стой на месте.", "Боря говорит фразу и уходит домой, хоть ты и рядом.", с -> ПроверкаДомИд.далеко(с, 5)), new Проверка.Пункт("Иди домой: пешком, без переноса", "Нажми R, потом «Иди домой». Убеги на восток дальше 150 блоков и открой H.", "В окне H Боря идёт домой сам, не переносится.", с -> ПроверкаДомИд.далеко(с, 5)), new Проверка.Пункт("Иди домой: снова с тобой", "Нажми R, потом «Иди домой». Жди. Сцена сама поставит тебя у него на дороге.", "Боря добегает до тебя на 20 блоков и дальше домой не идёт. Он снова с тобой.", с -> ПроверкаДомИд.далеко(с, 5).через(20, ПроверкаДомИд::когдаУшёл)), new Проверка.Пункт("Иди домой: ночь, зомби", "Ночь. Нажми R, потом «Иди домой». Смотри издали.", "На дороге два зомби. Боря обходит их стороной и бежит домой.", с -> ПроверкаДомИд.далеко(с, 5).ночью().через(20, ПроверкаДомИд.послеКнопки(40, б -> {
            ПроверкаДомИд.зверь(б, (class_1299<? extends class_1308>)class_1299.field_6051, -20, 0);
            ПроверкаДомИд.зверь(б, (class_1299<? extends class_1308>)class_1299.field_6051, -24, 2);
        }))), new Проверка.Пункт("Иди домой: дождь", "Идёт дождь. Постой 10 секунд. Потом отойди на 20 блоков.", "Ты стоишь: Боря прячется под крышу рядом. Ты пошёл: он идёт за тобой.", с -> ПроверкаДомИд.далеко(с, 5).через(1, ПроверкаДомИд::дождь)), new Проверка.Пункт("Иди домой: устал, кровать по пути", "Нажми R, потом «Иди домой».", "Боря устал: ложится в кровать по дороге, отдыхает и идёт домой.", с -> ПроверкаДомИд.далеко(с, 5).через(1, б -> {
            б.meters().set("энергия", 2.0);
            class_3218 мир = (class_3218)б.method_37908();
            ПроверкаДомИд.кровать(мир, КРОВАТИ[2][0], ПроверкаДомИд.рельеф(мир, КРОВАТИ[2][0], КРОВАТИ[2][1]), КРОВАТИ[2][1]);
        })), new Проверка.Пункт("Иди домой: голоден", "Боря попросит еды: ответь «Нет». Потом нажми R и «Иди домой».", "Идёт домой. Зверь ближе 16 блоков: поохотится. Кругами не ходит.", с -> ПроверкаДомИд.далеко(с, 5).через(1, б -> ПроверкаГолод.сытость(б, 2.5))), new Проверка.Пункт("Иди домой: застрял в загоне", "Отойди на восток дальше 60 блоков. На загон не смотри.", "Через 15–30 секунд Боря не в загоне: он ближе к дому и идёт сам.", с -> ПроверкаДомИд.далеко(с, 8).через(1, б -> {
            ПроверкаДомИд.загон(б);
            б.flip("ходить за мной", false);
            б.домой();
        })), new Проверка.Пункт("Иди домой: застрял под землёй", "Открой H: Боря в пещере под землёй. Закрой H. Смотри на землю перед собой 10 секунд. Потом отвернись на 5 секунд и повернись обратно.", "Пока смотришь, Боря не появляется. Повернулся обратно: он наверху и бежит на запад, к дому.", с -> ПроверкаДомИд.далеко(с, 8).через(1, б -> {
            ПроверкаДомИд.вПещеру(б);
            б.flip("ходить за мной", false);
            б.домой();
        }).через(3, ПроверкаДомИд::послеОкна)), new Проверка.Пункт("Окно H: перенос к тебе", "В начале Боря стоит рядом с тобой, на земле. Открой H и держи 20 секунд. Потом закрой.", "Через 2 секунды после открытия Боря в окне оказывается в загоне далеко от тебя и стоит там. Закрыл окно: через пару секунд он рядом с тобой.", с -> ПроверкаДомИд.чисто(с).домик(ДОМИК).поле(4650, -3100, 5).через(1, ПроверкаДомИд::ждатьОкно)), new Проверка.Пункт("Дома без тебя: жизнь", "Открой H и смотри минуту.", "Боря у своего дома: бродит, смотрит на коров и на солнце. Столбом не стоит.", с -> ПроверкаДомИд.далеко(с, 5).через(1, б -> {
            ПроверкаДомИд.уДома(б);
            ПроверкаДомИд.зверь(б, (class_1299<? extends class_1308>)class_1299.field_6085, 6, 6);
            ПроверкаДомИд.зверь(б, (class_1299<? extends class_1308>)class_1299.field_6085, 8, 4);
        })), new Проверка.Пункт("Дома без тебя: ночь", "Ночь. Ляг в кровать рядом с тобой.", "Ночь пропускается. Утром открой H: Боря у своего дома.", с -> ПроверкаДомИд.чисто(с).домик(ДОМИК).кровати().поле(4650, -3100, 5).ночью().через(1, б -> {
            ПроверкаДомИд.уДома(б);
            class_3218 мир = (class_3218)б.method_37908();
            ПроверкаДомИд.кровать(мир, КРОВАТИ[0][0], ПроверкаДомИд.рельеф(мир, КРОВАТИ[0][0], КРОВАТИ[0][1]), КРОВАТИ[0][1]);
        })), new Проверка.Пункт("Дома без тебя: пчела", "Открой H и смотри 30 секунд.", "Боря у своего дома. Через 2 секунды рядом с ним появляется пчела. Он пугается и убегает от неё. Потом возвращается к дому. Пока пчела там, пугается снова.", с -> ПроверкаДомИд.далеко(с, 5).через(1, б -> {
            ПроверкаДомИд.уДома(б);
            ПроверкаДомИд.пчелаПослеОкна(б);
        })), new Проверка.Пункт("Дома без тебя: дождь", "Идёт дождь. Открой H.", "Боря сидит в доме или под крышей. По двору не бегает.", с -> ПроверкаДомИд.далеко(с, 5).через(1, б -> {
            ПроверкаДомИд.уДома(б);
            ПроверкаДомИд.дождь(б);
        })), new Проверка.Пункт("Дом: кровать в поле на одну ночь", "Ночь. Ляг в кровать и проспи до утра. Утром нажми F9.", "F9 показывает дом Бори на прежнем месте, а не у этих кроватей.", с -> ПроверкаДомИд.далеко(с, 5).ночью().через(1, б -> {
            class_3218 мир = (class_3218)б.method_37908();
            ПроверкаДомИд.кровать(мир, КРОВАТИ[0][0], ПроверкаДомИд.рельеф(мир, КРОВАТИ[0][0], КРОВАТИ[0][1]), КРОВАТИ[0][1]);
            ПроверкаДомИд.кровать(мир, КРОВАТИ[1][0], ПроверкаДомИд.рельеф(мир, КРОВАТИ[1][0], КРОВАТИ[1][1]), КРОВАТИ[1][1]);
        })), new Проверка.Пункт("Дом: переезд за две ночи", "Новый домик стоит на суше в 16 блоках слева позади тебя. Проспи в нём две ночи подряд. После каждой нажми F9. Вторую ночь можно ускорить: /time add 12000.", "После первой ночи дом Бори старый. После второй: этот новый.", с -> {
            с.домик(НОВЫЙ);
            ПроверкаДомИд.чисто(с).домик(ДОМИК).поле(4650, -3100, 5).ночью().через(1, б -> {
                class_3218 мир = (class_3218)б.method_37908();
                int y = ПроверкаДомИд.рельеф(мир, НОВЫЙ.method_10263(), НОВЫЙ.method_10260());
                ПроверкаДомИд.кровать(мир, НОВЫЙ.method_10263() - 1, y, НОВЫЙ.method_10260());
                ПроверкаДомИд.кровать(мир, НОВЫЙ.method_10263() + 1, y, НОВЫЙ.method_10260());
                ПроверкаДомИд.обжить(мир, НОВЫЙ);
                Presence.of(мир).побыть(с.ты.method_5667(), ДОМИК.method_33096(y), 600.0, мир.method_8510() - 80000L);
            });
        }), new Проверка.Пункт("Иди домой: злится", "Нажми R, потом «Иди домой».", "Боря зол: говорит злую фразу и всё равно идёт домой.", с -> ПроверкаДомИд.далеко(с, 5).через(1, б -> б.обиделсяДо(б.method_37908().method_8510() + 2400L))), new Проверка.Пункт("Иди домой: без сил", "Нажми R, потом «Иди домой».", "Боря без сил: говорит усталую фразу и идёт домой шагом.", с -> ПроверкаДомИд.далеко(с, 5).через(1, б -> б.meters().set("энергия", 1.0))), new Проверка.Пункт("Злые вокруг Бори без тебя", "Ночь. Открой H и смотри 2 минуты.", "Вокруг его дома появляются зомби, скелеты, пауки.", с -> ПроверкаДомИд.далеко(с, 5).ночью().через(1, ПроверкаДомИд::уДома)), new Проверка.Пункт("Иди домой: зомби бьёт, есть меч", "Ночь. Нажми R, потом «Иди домой».", "Зомби бьёт Борю. У Бори меч: он отбивается и идёт домой.", с -> {
            Проверка.Сцена сц = ПроверкаДомИд.далеко(с, 5);
            OpenSkills.открыть("borya", "бой");
            for (String н : List.of("м1", "м2", "м3", "м4", "б1", "б2", "б3")) {
                OpenSkills.открыть("fight", н);
            }
            сц.ночью().через(1, ПроверкаДомИд::вооружить).через(20, ПроверкаДомИд.послеКнопки(40, ПроверкаДомИд::бьёт));
        }), new Проверка.Пункт("Иди домой: зомби сбил в воду", "Нажми R, потом «Иди домой».", "Зомби сбивает Борю в пруд. Он вылезает на берег подальше от зомби.", с -> ПроверкаДомИд.далеко(с, 5).через(20, ПроверкаДомИд.послеКнопки(40, ПроверкаДомИд::вПруд))), new Проверка.Пункт("Дом: свой блок в яме", "Стой на месте и смотри на яму перед собой. Жди минуту.", "Боря в яме на своём блоке. Он вылезает, ломает блок с края ямы и остаётся наверху. В яме не сидит.", с -> ПроверкаДомИд.чисто(с).домик(ДОМИК).поле(ЯМА_БЛОК.method_10263() + 7, ЯМА_БЛОК.method_10260(), 7).через(1, ПроверкаДомИд::вЯме)), new Проверка.Пункт("Иди домой: скелет стреляет", "Нажми R, потом «Иди домой». Смотри Боре вслед.", "Справа стоит скелет. В Борю дважды попадает стрела. Он не останавливается и бежит дальше домой.", с -> ПроверкаДомИд.далеко(с, 5).через(20, ПроверкаДомИд.послеКнопки(10, ПроверкаДомИд::когдаБежит))), new Проверка.Пункт("Течение: пещерный ручей", "Стой на месте и смотри вниз по ручью.", "Ты в пещере у истока ручья, Боря внизу. Примерно за 20 секунд он поднимается к тебе по ручью, против течения.", с -> {
            Проверка.Сцена сц = ПроверкаДомИд.чисто(с).домик(ДОМИК).поле(4650, -3100, 5).заТобой();
            сц.через(1, б -> ПроверкаДомИд.вРучей(сц, б));
        }), new Проверка.Пункт("Иди домой: под землёй, ты не смотришь", "Ты стоишь спиной к Боре, он в пещере под землёй. Подожди 5 секунд и повернись назад.", "Боря уже наверху и бежит на запад, к дому. На месте не стоит.", с -> {
            Проверка.Сцена сц = ПроверкаДомИд.далеко(с, 8);
            сц.через(1, б -> {
                сц.ты.method_14251((class_3218)б.method_37908(), сц.ты.method_23317(), сц.ты.method_23318(), сц.ты.method_23321(), -90.0f, 0.0f);
                сц.ты.method_5847(-90.0f);
                ПроверкаДомИд.вПещеру(б);
                б.flip("ходить за мной", false);
                б.домой();
            });
        }));
        ЯМА_БЛОК = new class_2338(4422, 65, -3109);
    }
}

