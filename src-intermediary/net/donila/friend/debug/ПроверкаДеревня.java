/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.debug.Проверка;
import net.donila.friend.debug.ПроверкаГолод;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.home.Structures;
import net.donila.friend.task.Поесть;
import net.minecraft.class_1263;
import net.minecraft.class_1299;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_2382;
import net.minecraft.class_2561;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2818;
import net.minecraft.class_2902;
import net.minecraft.class_3218;
import net.minecraft.class_3730;
import net.minecraft.class_5321;
import net.minecraft.class_6885;
import net.minecraft.class_7045;
import net.minecraft.class_7924;
import net.minecraft.class_8934;

public final class ПроверкаДеревня {
    private static final int X = 4650;
    private static final int Z = -3100;
    private static final int ОТ_СУНДУКА = 13;
    private static final int ДАЛЕКО = 72;
    private static final int ЧИСТИТЬ = 72;
    private static final Map<class_5321<class_1937>, Деревня> НАЙДЕНО = new HashMap<class_5321<class_1937>, Деревня>();
    private static final List<class_2338> СТЕКЛО = new ArrayList<class_2338>();
    private static class_2338 яма;
    private static class_2338 твойСундук;
    public static final List<Проверка.Пункт> ПУНКТЫ;

    private ПроверкаДеревня() {
    }

    public static Деревня деревня(class_3218 мир) {
        Деревня была = НАЙДЕНО.get(мир.method_27983());
        if (была != null) {
            return была;
        }
        class_6885.class_6888 какие = мир.method_30349().method_30530(class_7924.field_41246).method_40266(class_7045.field_37045).orElse(null);
        if (какие == null) {
            return null;
        }
        Pair нашлось = мир.method_14178().method_12129().method_12103(мир, (class_6885)какие, new class_2338(4650, 64, -3100), 100, false);
        if (нашлось == null) {
            McFriend.LOGGER.info("ПРОВЕРКА | деревни у поля голода не нашлось");
            return null;
        }
        class_2338 ц = (class_2338)нашлось.getFirst();
        class_2338 лучший = null;
        double ближе = Double.MAX_VALUE;
        for (int cx = (ц.method_10263() >> 4) - 5; cx <= (ц.method_10263() >> 4) + 5; ++cx) {
            for (int cz = (ц.method_10260() >> 4) - 5; cz <= (ц.method_10260() >> 4) + 5; ++cz) {
                for (class_2586 ящик : мир.method_8497(cx, cz).method_12214().values()) {
                    double d;
                    class_2338 p = ящик.method_11016();
                    if (!(ящик instanceof class_2595) || Box.trapped((class_1937)мир, p) || мир.method_8311(p.method_10084()) || !ПроверкаДеревня.вДеревне(мир, p) || !((d = p.method_10262((class_2382)ц)) < ближе)) continue;
                    лучший = p.method_10062();
                    ближе = d;
                }
            }
        }
        if (лучший == null) {
            McFriend.LOGGER.info("ПРОВЕРКА | в деревне у {} нет сундука в доме", (Object)ц.method_23854());
            return null;
        }
        class_2338 ты = ПроверкаДеревня.суша(мир, лучший, 13, лучший.method_10264(), 2);
        if (ты == null) {
            McFriend.LOGGER.info("ПРОВЕРКА | у сундука деревни {} нет места тебе", (Object)лучший.method_23854());
            return null;
        }
        class_2338 боря = ПроверкаДеревня.суша(мир, ты, 2, ты.method_10264(), 1);
        class_2338 далеко = ПроверкаДеревня.суша(мир, боря == null ? ты : боря, 72, ты.method_10264(), 12);
        Деревня д = new Деревня(лучший, ты, ПроверкаДеревня.смотреть(ты, лучший), боря == null ? ты : боря, далеко);
        НАЙДЕНО.put((class_5321<class_1937>)мир.method_27983(), д);
        McFriend.LOGGER.info("ПРОВЕРКА | деревня у поля голода: начало {}, сундук {}, ты {}, Боря {}, далеко {}", new Object[]{ц.method_23854(), лучший.method_23854(), ты.method_23854(), д.боря().method_23854(), далеко == null ? "нет" : далеко.method_23854()});
        return д;
    }

    private static boolean вДеревне(class_3218 мир, class_2338 p) {
        Structures.Постройка чья = Structures.естьЧасть(мир, p) ? Structures.какая(мир, p) : null;
        return чья != null && "деревня".equals(чья.группа());
    }

    private static class_2338 суша(class_3218 мир, class_2338 от, int радиус, int y, int перепад) {
        for (int i = 0; i < 36; ++i) {
            double угол = (double)i * Math.PI / 18.0;
            int x = от.method_10263() + (int)Math.round(Math.cos(угол) * (double)радиус);
            int z = от.method_10260() + (int)Math.round(Math.sin(угол) * (double)радиус);
            мир.method_8497(x >> 4, z >> 4);
            int h = мир.method_8624(class_2902.class_2903.field_13203, x, z);
            class_2338 ноги = new class_2338(x, h, z);
            class_2338 под = ноги.method_10074();
            if (Math.abs(h - y) > перепад || !мир.method_8316(под).method_15769() || !мир.method_8316(ноги).method_15769() || !мир.method_8320(под).method_26206((class_1922)мир, под, class_2350.field_11036) || !мир.method_8311(ноги)) continue;
            return ноги;
        }
        return null;
    }

    private static float смотреть(class_2338 от, class_2338 на) {
        return (float)Math.toDegrees(Math.atan2(-(на.method_10263() - от.method_10263()), на.method_10260() - от.method_10260()));
    }

    private static void убрать(class_3218 мир) {
        for (class_2338 где : СТЕКЛО) {
            if (!мир.method_8320(где).method_27852(class_2246.field_10033)) continue;
            мир.method_8652(где, class_2246.field_10124.method_9564(), 3);
        }
        СТЕКЛО.clear();
        if (яма != null) {
            мир.method_8652(яма, class_2246.field_10566.method_9564(), 3);
            мир.method_8652(яма.method_10084(), class_2246.field_10219.method_9564(), 3);
            яма = null;
        }
        if (твойСундук != null) {
            class_2586 class_25862 = мир.method_8321(твойСундук);
            if (class_25862 instanceof class_1263) {
                class_1263 ящик = (class_1263)class_25862;
                ящик.method_5448();
            }
            мир.method_8652(твойСундук, class_2246.field_10124.method_9564(), 3);
            твойСундук = null;
        }
    }

    private static void еда(class_3218 мир, Деревня д, int хлеба) {
        class_2338 с = д.сундук();
        for (int cx = с.method_10263() - 72 >> 4; cx <= с.method_10263() + 72 >> 4; ++cx) {
            for (int cz = с.method_10260() - 72 >> 4; cz <= с.method_10260() + 72 >> 4; ++cz) {
                class_2818 кусок = мир.method_8497(cx, cz);
                for (class_2586 ящикВМире : List.copyOf(кусок.method_12214().values())) {
                    class_1263 ящик;
                    if (!(ящикВМире instanceof class_2595)) continue;
                    if (ящикВМире instanceof class_8934) {
                        class_8934 добыча = (class_8934)ящикВМире;
                        добыча.method_54873(null);
                    }
                    if ((ящик = Box.at((class_1937)мир, ящикВМире.method_11016())) == null) continue;
                    for (int i = 0; i < ящик.method_5439(); ++i) {
                        if (!Поесть.можноСамому(ящик.method_5438(i))) continue;
                        ящик.method_5447(i, class_1799.field_8037);
                    }
                }
            }
        }
        class_1263 ящик = Box.at((class_1937)мир, с);
        if (ящик != null && хлеба > 0) {
            for (int i = 0; i < ящик.method_5439(); ++i) {
                if (!ящик.method_5438(i).method_7960()) continue;
                ящик.method_5447(i, new class_1799((class_1935)class_1802.field_8229, хлеба));
                break;
            }
        }
    }

    private static Проверка.Сцена вДеревне(Проверка.Сцена с, boolean кнопка, double сыт, int хлеба, boolean тыДалеко, Consumer<BoryaEntity> ещё) {
        Деревня д = ПроверкаДеревня.деревня(с.мир);
        if (д == null || тыДалеко && д.далеко() == null) {
            с.ты.method_7353((class_2561)class_2561.method_43470((String)"Деревни у поля проверки не нашлось, сцену не поставить."), false);
            return с;
        }
        ПроверкаДеревня.убрать(с.мир);
        ПроверкаДеревня.еда(с.мир, д, хлеба);
        class_2338 ты = тыДалеко ? д.далеко() : д.ты();
        с.наМесте(ты, тыДалеко ? ПроверкаДеревня.смотреть(ты, д.сундук()) : д.смотреть());
        if (кнопка) {
            с.заТобой();
        }
        class_2338 боря = тыДалеко ? д.ты() : д.боря();
        return с.потом(б -> б.method_5859((double)боря.method_10263() + 0.5, боря.method_10264(), (double)боря.method_10260() + 0.5)).через(1, б -> {
            б.method_5780("голод_без_жребия");
            б.method_5780("голод_без_обхода");
            ПроверкаГолод.безЗверей(б);
            ПроверкаГолод.сытость(б, сыт);
            ещё.accept((BoryaEntity)б);
        });
    }

    private static void кадаврВЯме(class_3218 мир, Деревня д) {
        int dx = Integer.signum(д.сундук().method_10263() - д.ты().method_10263());
        int dz = Integer.signum(д.сундук().method_10260() - д.ты().method_10260());
        class_2338 где = ПроверкаДеревня.суша(мир, д.сундук().method_10069(dx * 6, 0, dz * 6), 0, д.сундук().method_10264(), 3);
        if (где == null) {
            где = ПроверкаДеревня.суша(мир, д.сундук(), 6, д.сундук().method_10264(), 3);
        }
        if (где == null) {
            return;
        }
        class_2338 низ = где.method_10087(2);
        мир.method_8652(где.method_10074(), class_2246.field_10124.method_9564(), 3);
        мир.method_8652(низ, class_2246.field_10124.method_9564(), 3);
        яма = низ;
        class_1299.field_6071.method_47821(мир, низ, class_3730.field_16462);
    }

    private static void заставить(class_3218 мир, class_2338 сундук) {
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dz = -1; dz <= 1; ++dz) {
                for (int dy = 0; dy <= 1; ++dy) {
                    class_2338 где = сундук.method_10069(dx, dy, dz);
                    if (dx == 0 && dz == 0 && dy == 0 || !мир.method_8320(где).method_26215()) continue;
                    мир.method_8652(где, class_2246.field_10033.method_9564(), 3);
                    СТЕКЛО.add(где.method_10062());
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void твойСундук(class_3218 мир, Деревня д) {
        for (class_2350 сторона : class_2350.class_2353.field_11062) {
            class_2338 где = д.сундук().method_10079(сторона, 2);
            if (!мир.method_8320(где).method_26215() || !мир.method_8320(где.method_10074()).method_26206((class_1922)мир, где.method_10074(), class_2350.field_11036) || мир.method_8311(где.method_10084())) continue;
            Placed.ставитНачал();
            try {
                мир.method_8652(где, class_2246.field_10034.method_9564(), 3);
            }
            finally {
                Placed.ставитКончил();
            }
            твойСундук = где.method_10062();
            class_1263 ящик = Box.at((class_1937)мир, где);
            if (ящик != null) {
                ящик.method_5447(0, new class_1799((class_1935)class_1802.field_8229, 4));
            }
            return;
        }
        McFriend.LOGGER.info("ПРОВЕРКА | у сундука деревни {} негде поставить твой сундук", (Object)д.сундук().method_23854());
    }

    private static class_2338 домДалеко(class_3218 мир, Деревня д) {
        class_2338 где = ПроверкаДеревня.суша(мир, д.сундук(), 120, д.сундук().method_10264(), 16);
        return где == null ? null : где;
    }

    static {
        ПУНКТЫ = List.of(new Проверка.Пункт("Деревня: с кнопкой ворует", "Ты в настоящей деревне, перед тобой дом жителя. «Иди за мной» нажата, Боря голоден, своей еды и зверей рядом нет. В сундуке этого дома хлеб. Стой и смотри.", "«Схожу поесть, догоню», идёт в дом к сундуку. У сундука говорит, что от голода ворует еду у жителей, например «прости, житель. я очень голодный, возьму немного еды.». Берёт хлеб, ест, возвращается к тебе: «всё, поел».", с -> ПроверкаДеревня.вДеревне(с, true, 4.0, 4, false, б -> {})), new Проверка.Пункт("Деревня: с кнопкой, злой у дома", "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. «Иди за мной» нажата, Боря голоден. У дома в яме сидит кадавр: злой, днём не горит, вылезти не может. Стой и смотри.", "В дом за едой не идёт: у дома злой. Просит еду у тебя.", с -> ПроверкаДеревня.вДеревне(с, true, 4.0, 4, false, б -> ПроверкаДеревня.кадаврВЯме((class_3218)б.method_37908(), ПроверкаДеревня.деревня((class_3218)б.method_37908())))), new Проверка.Пункт("Деревня: с кнопкой, дождь", "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. «Иди за мной» нажата, Боря голоден. Идёт дождь. Стой и смотри.", "В дом за едой не идёт: в дождь злые бродят и днём. В дом жителя за едой не заходит.", с -> ПроверкаДеревня.вДеревне(с, true, 4.0, 4, false, б -> {
            б.method_5682().method_30002().method_27910(0, 24000, true, false);
            ((class_3218)б.method_37908()).method_8519(1.0f);
            Проверка.погодаТебе(б.method_5682(), true);
        })), new Проверка.Пункт("Деревня: с кнопкой, до сундука не дойти", "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб, но сундук заставлен стеклом. «Иди за мной» нажата, Боря голоден. Стой и смотри.", "Идёт к сундуку, дойти не может. Через 15 секунд бросает, возвращается к тебе и просит еду у тебя. К этому сундуку 5 минут больше не идёт.", с -> ПроверкаДеревня.вДеревне(с, true, 4.0, 4, false, б -> ПроверкаДеревня.заставить((class_3218)б.method_37908(), ПроверкаДеревня.деревня((class_3218)б.method_37908()).сундук()))), new Проверка.Пункт("Деревня: с кнопкой, злой пришёл в поход", "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. «Иди за мной» нажата, Боря голоден. Когда он пойдёт к дому, рядом с ним появится кадавр. Стой и смотри.", "Как только рядом злой, бросает поход за едой и сразу возвращается к тебе: не домой и не в нору. Злого не стало (ушёл или убили), а он всё ещё голоден: снова идёт к сундуку.", с -> ПроверкаДеревня.вДеревне(с, true, 4.0, 4, false, б -> Проверка.ждать(кто -> кто.tasks().now().contains("ворует"), кто -> {
            class_3218 мир;
            class_2338 где = ПроверкаДеревня.суша(мир = (class_3218)кто.method_37908(), кто.method_24515(), 8, кто.method_31478(), 3);
            class_1299.field_6071.method_47821(мир, где == null ? кто.method_24515().method_10069(8, 0, 0) : где, class_3730.field_16462);
        }))), new Проверка.Пункт("Деревня: без кнопки ворует", "Ты в деревне, перед тобой дом жителя, в его сундуке хлеб. Кнопка не нажата, Боря голоден, своей еды и зверей рядом нет. Стой и смотри.", "Идёт в дом к сундуку и у сундука говорит, что от голода ворует еду у жителей. Берёт хлеб, ест. «Схожу поесть» и «всё, поел» не говорит: кнопки нет.", с -> ПроверкаДеревня.вДеревне(с, false, 4.0, 4, false, б -> {})), new Проверка.Пункт("Деревня: совсем голоден, дом далеко", "Боря в деревне у дома жителя, совсем голоден, кнопка не нажата. Его дом в 120 блоках, ты в 70 блоках от Бори. Через 5 секунд можешь подойти посмотреть.", "Не идёт домой, а сперва ворует еду в доме жителя рядом: у сундука фраза, ест.", с -> {
            class_2338 дом;
            Деревня д = ПроверкаДеревня.деревня(с.мир);
            class_2338 class_23382 = дом = д == null ? null : ПроверкаДеревня.домДалеко(с.мир, д);
            if (дом != null) {
                с.домик(дом);
            }
            ПроверкаДеревня.вДеревне(с, false, 2.5, 4, true, б -> {});
        }), new Проверка.Пункт("Деревня: твой сундук", "Ты в деревне, «Иди за мной» нажата, Боря голоден. В доме жителя рядом с его сундуком стоит сундук, который поставил ты, в нём хлеб. В сундуке жителя еды нет. Стой и смотри.", "Идёт к твоему сундуку, берёт хлеб, ест. Фразы о том, что ворует у жителей, нет: сундук твой.", с -> ПроверкаДеревня.вДеревне(с, true, 4.0, 0, false, б -> ПроверкаДеревня.твойСундук((class_3218)б.method_37908(), ПроверкаДеревня.деревня((class_3218)б.method_37908())))), new Проверка.Пункт("Голод: с кнопкой, ждёт ответа на ходу", "«Иди за мной» нажата, он голоден, еды нигде нет. Он спросит еду. Не отвечай, а иди от него блоков на 30, потом ещё.", "Ждёт ответа и идёт за тобой, а не стоит на месте. Всё время, пока ждёт, над полоской «Боря ждёт ответа: нажми R». Через 10 секунд без ответа: «ну ладно...».", с -> ПроверкаГолод.голодный(с, 4.0, б -> б.method_5780("голод_без_обхода")).заТобой()));
    }

    public record Деревня(class_2338 сундук, class_2338 ты, float смотреть, class_2338 боря, class_2338 далеко) {
    }
}

