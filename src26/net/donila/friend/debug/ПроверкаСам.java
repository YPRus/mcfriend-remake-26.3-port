/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.debug.ЗаписьСцены;
import net.donila.friend.debug.Проверка;
import net.donila.friend.debug.ПроверкаГолод;
import net.donila.friend.debug.ПроверкаКирки;
import net.donila.friend.diary.Where;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.MineProgress;
import net.donila.friend.task.ЗлойВШахте;
import net.donila.friend.task.СамВШахту;
import net.donila.friend.task.СвояШахта;
import net.donila.friend.wheel.Wheel;
import net.donila.friend.wheel.WheelPick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.Container;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

public final class ПроверкаСам {
    static final BlockPos ДОМ = new BlockPos(3892, 0, -3132);
    static final BlockPos ДОМ_ЖИЛА = new BlockPos(3880, 0, -611);
    static final int R = 2;
    public static final List<Проверка.Пункт> ПУНКТЫ = List.of(new Проверка.Пункт("Сам в шахту: первый поход", "Ты у домика, Боря рядом, у него железные кирки. У тебя факелы и кирка. Нажми R, выбери «Попросить…», потом «Сходи в шахту». Иди за Борей и держись рядом: уйдёшь от него наверх, он бросит поход и пойдёт за тобой.", "Боря отходит от домика дальше 32 блоков, копает вход и лестницу вниз. Руду, что видит в стенах, выкапывает всю. По пути заглядывает в пещеры и возвращается в свой ход. Руды мало: копает коридор с ветками. Набрал руду или прошло 20 минут: поднимается и отдаёт её тебе.", с -> ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, false, true)), new Проверка.Пункт("Сам в шахту: зовёшь посреди похода", "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, подойди к входу и нажми R, потом «Иди за мной».", "Боря отвечает и сам поднимается из шахты. Отдаёт тебе руду, что успел накопать, и идёт за тобой.", с -> ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true)), new Проверка.Пункт("Сам в шахту: под ступенью провалился пол", "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, подойди к входу и нажми R, потом «Иди за мной». Боря пойдёт наверх по своей лестнице. Под ступенью, на которую он встанет, и под ступенью ниже пропадёт пол: он провалится в ямку.", "Боря чинит ступени или, если за полминуты не выходит, выкапывается наверх сам. К тебе приходит не позже чем через полторы минуты.", с -> {
        ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true);
        ПроверкаСам.полПровалится(с);
    }), new Проверка.Пункт("Сам в шахту: на краю ступени", "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, подойди к входу и нажми R, потом «Иди за мной». Боря пойдёт наверх по своей лестнице. Перед ним в лестнице появится дырка, а сам он окажется на самом краю своей ступени.", "Боря отступает от края на свою ступень, закладывает дырку блоком и поднимается дальше. На месте не стоит.", с -> {
        ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true);
        ПроверкаСам.наКраюСтупени(с);
    }), new Проверка.Пункт("Сам в шахту: ты пришёл и уходишь", "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, спустись к нему по его лестнице и постой рядом. Потом поднимись наверх и отойди от входа.", "Ты подошёл: Боря радуется, говорит и копает дальше. Ты ушёл наверх: Боря говорит, поднимается за тобой, отдаёт руду и ходит за тобой.", с -> ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true)), new Проверка.Пункт("Сам в шахту: второй поход", "Сначала пройди сцену первого похода. Ты у домика, шахта Бори уже выкопана. Нажми R, выбери «Попросить…», потом «Сходи в шахту». Иди за Борей.", "Боря идёт к старому входу и спускается по готовой лестнице. Новую лестницу не копает. Копает дальше на этажах, с того места, где бросил.", с -> ПроверкаСам.дома(с, Шахта.ПРЕЖНЯЯ, true, false, true)), new Проверка.Пункт("Сам в шахту: тебя нет рядом", "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Уйди от домика дальше 100 блоков. Вернись через 15 минут и открой сундук в домике.", "В сундуке руда. Боря у домика.", с -> ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true)), new Проверка.Пункт("Сам в шахту: вышел из мира посреди похода", "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две минуты, выйди из мира и зайди снова. Иди к входу в шахту.", "Боря продолжает поход с того же места: копает дальше, руду не потерял. Потом поднимается и отдаёт её тебе.", с -> ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true)), new Проверка.Пункт("Сам в шахту: дождь", "Ты у домика, идёт дождь. Нажми R, выбери «Попросить…», потом «Сходи в шахту». Открой «Попросить…» ещё раз. Подожди минуту: дождь кончится.", "Боря говорит, что сходит после дождя, и в шахту не идёт. Кнопка «Сходи в шахту» стала серая: «Пойдёт после дождя». Дождь кончился: Боря сам идёт в шахту.", с -> {
        ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, false, true);
        ПроверкаСам.погода(с.мир.getServer(), true);
        с.через(1200, б -> ПроверкаСам.погода(с.мир.getServer(), false));
    }), new Проверка.Пункт("Сам в шахту: ночью", "Ты у домика, ночь. Нажми R, выбери «Попросить…», потом «Сходи в шахту».", "Боря идёт в шахту, а не в кровать: под землёй ночь не важна. Спать ляжет, когда вернётся.", с -> ПроверкаСам.дома(с.ночью(), Шахта.ЗАНОВО, true, false, true)), new Проверка.Пункт("Сам в шахту: зомби в шахте", "Ты у домика. Боря уже идёт в шахту: сцена попросила за тебя. Подожди две с половиной минуты и спустись по его лестнице: на ней появится зомби и пойдёт на Борю.", "Боря бросает копать и разбирается с зомби, как обычно. Потом возвращается в шахту и копает дальше. Здоровья осталось мало: идёт домой.", с -> ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true).через(3000, б -> ПроверкаСам.зомби(с, б))), new Проверка.Пункт("Сам в шахту: зомби, тебя нет рядом", "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним, сквозь камень тоже можно. Через минуту, когда Боря спустится ступеней на двенадцать, на его лестнице в восьми ступенях выше него появится зомби.", "Боря не дерётся, не бежит домой и в коробку не садится. Он ставит между собой и зомби стену в 2–4 блока. Зомби остался между ним и выходом: Боря выкапывается наверх новой дорогой и идёт к домику. Руду, если успел накопать, кладёт в сундук.", с -> {
        BlockPos ровное = ПроверкаСам.домСтенда();
        if (ровное == null) {
            ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true);
        } else {
            ПроверкаСам.дома(с, ровное, Шахта.НОВОЕ_МЕСТО, true, б -> {
                ПроверкаСам.навыки(true);
                ПроверкаСам.мешок(б, true);
            });
        }
        ПроверкаСам.зомбиНаЛестнице(с);
        с.через(60, б -> с.ты.setGameMode(GameType.SPECTATOR));
    }), new Проверка.Пункт("Сам в шахту: зомби у пещеры, тебя нет рядом", "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним. Когда он уйдёт из своего хода осматривать пещеру, в проходе из его хода в пещеру появится зомби: между Борей и его ходом.", "Отступить в свой ход Боря не может: там зомби. Он ставит вокруг себя коробку. Зомби не уходит: через полминуты Боря выкапывается из коробки наверх, до самой поверхности, и идёт к домику. Зомби полез за ним: Боря закладывает свой лаз. В коробке до конца похода не сидит.", с -> {
        ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true);
        с.через(60, б -> с.ты.setGameMode(GameType.SPECTATOR));
        ПроверкаСам.зомбиУОкна(с);
    }), new Проверка.Пункт("Сам в шахту: два зомби в пещере, тебя нет рядом", "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним. Когда он выглянет из своего хода в пещеру, в этой пещере, в 11–14 блоках от него, за углом, застонут два зомби. Его они ещё не видят.", "Боря в пещеру не выходит: закладывает ход между собой и зомби (тут же или отойдя на несколько ступеней) и копает лестницу в сторону. Руду в этой пещере не берёт. Зомби до него не достают.", с -> {
        ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true);
        с.через(60, б -> с.ты.setGameMode(GameType.SPECTATOR));
        ПроверкаСам.дваЗомби(с);
    }), new Проверка.Пункт("Сам в шахту: два зомби в яме под лестницей, тебя нет рядом", "Ты наблюдатель, висишь у домика. Боря уже идёт в шахту: сцена попросила за тебя. Лети за ним. Когда он прокопает десять ступеней, сбоку от его лестницы появятся дверь, отвесный колодец и яма с двумя зомби. Зомби стонут, вылезти не могут.", "Боря оборачивается на стон и копает лестницу дальше. Ход не закладывает, домой не уходит.", с -> {
        ПроверкаСам.дома(с, Шахта.ЗАНОВО, true, true, true);
        с.через(60, б -> с.ты.setGameMode(GameType.SPECTATOR));
        ПроверкаСам.дваВЯме(с);
    }), new Проверка.Пункт("Сам в шахту: нет кирки", "Ты у домика. Кирок у Бори нет. Нажми R и открой «Попросить…».", "«Сходи в шахту» серая, подпись «У Бори нет кирки».", с -> ПроверкаСам.дома(с, Шахта.НЕ_ТРОГАТЬ, false, false, true)), new Проверка.Пункт("Сам в шахту: навыка нет", "Ты у домика. «Сам ходит в шахту» в окне шахты не взят. Нажми R и открой «Попросить…».", "Кнопки «Сходи в шахту» нет.", с -> ПроверкаСам.дома(с, Шахта.НЕ_ТРОГАТЬ, true, false, false)), new Проверка.Пункт("Сам в шахту: жила под лестницей", "Ты у домика на новом месте, далеко от прежних сцен. Боря уже идёт в шахту: сцена попросила за тебя. Иди за ним по его лестнице. Минуты через четыре, на 65-й ступени, под самой лестницей будет большая жила угля.", "Сейчас тут сбой, его и смотрим. Боря выкапывает всю жилу под лестницей, 22 блока. При этом подкапывает три свои нижние ступени и ставит блок прямо в ступень. Починить лестницу не может: шесть раз сходит с неё и уходит домой с 6 рудами вместо 16.", с -> ПроверкаСам.дома(с, ДОМ_ЖИЛА, Шахта.НОВОЕ_МЕСТО, true, б -> {
        ПроверкаСам.навыки(true);
        ПроверкаСам.мешок(б, true);
    })));
    public static final String ПОЛ = "Сам в шахту: под ступенью провалился пол";
    public static volatile boolean ПОЛ_ГОДНО;
    public static volatile String ПОЛ_ИТОГ;
    private static int полНомер;
    public static final String КРАЙ = "Сам в шахту: на краю ступени";
    public static final String ДВА_ЗОМБИ = "Сам в шахту: два зомби в пещере, тебя нет рядом";
    public static final String ДВА_В_ЯМЕ = "Сам в шахту: два зомби в яме под лестницей, тебя нет рядом";
    public static volatile boolean ДВА_ГОДНО;
    public static volatile String ДВА_ИТОГ;
    private static int дваНомер;
    private static long дваС;
    private static long дваСтенаНа;
    private static long дваНаНегоНа;
    private static int дваСтенБыло;
    private static int дваСтупенейБыло;
    private static double дваОтОкна;
    private static double дваДальше;
    private static double дваБлиже;
    private static double дваДоЗлогоПриСтене;
    private static float дваЗдоровьеБыло;
    private static float дваЗдоровье;
    private static boolean дваСказан;
    private static final List<Mob> ДВА;
    private static final int ЯМА_КОЛОДЕЦ = 7;
    private static final int ПОМНИТ_НЕ_ВИДЯ = 60;
    private static int домСтендаНомер;
    private static boolean слежу;

    private ПроверкаСам() {
    }

    private static void полПровалится(Проверка.Сцена с) {
        String[] stringArray;
        String все = System.getenv("SAM_POL");
        if (все == null || все.isBlank()) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "после";
        } else {
            stringArray = все.split(";");
        }
        String[] слова = stringArray;
        String вид = слова[Math.floorMod(полНомер++, слова.length)].trim();
        СамВШахту.БЕЗ_СТОРОЖА_ПОДЪЁМА = "до".equals(вид);
        ПОЛ_ГОДНО = false;
        ПОЛ_ИТОГ = "провалился пол, вид «" + вид + "»: он не пошёл наверх по лестнице, пол не убирали";
        int[] ступень = new int[]{-1};
        McFriend.LOGGER.info("ПРОВЕРКА | провалился пол: вид «{}»", вид);
        Проверка.ждать(б -> {
            СвояШахта ш = б.свояШахта();
            if (!ш.вПоходе() || !б.tasks().now().contains("поднимается из шахты")) {
                return false;
            }
            int k = ш.гдеЯ((BoryaEntity)б);
            if (k < 6 || k > ш.ступени().size() - 5 || !б.blockPosition().equals(ш.ступени().get(k)) || !б.onGround()) {
                return false;
            }
            BlockPos выше = ш.ступени().get(k - 1);
            BlockPos ниже = ш.ступени().get(k + 1);
            BlockPos тут = ш.ступени().get(k);
            if (выше.getX() - тут.getX() != тут.getX() - ниже.getX() || выше.getZ() - тут.getZ() != тут.getZ() - ниже.getZ() || выше.getY() != тут.getY() + 1 || ниже.getY() != тут.getY() - 1) {
                return false;
            }
            int вбокX = выше.getZ() - тут.getZ();
            int вбокZ = выше.getX() - тут.getX();
            for (BlockPos ступенька : new BlockPos[]{тут, ниже, выше}) {
                for (int знак = -1; знак <= 1; знак += 2) {
                    for (int dy = -2; dy <= 2; ++dy) {
                        BlockPos бок = ступенька.offset(вбокX * знак, dy, вбокZ * знак);
                        if (!с.мир.getBlockState(бок).getCollisionShape((BlockGetter)с.мир, бок).isEmpty()) continue;
                        return false;
                    }
                }
            }
            BlockPos пол = б.blockPosition().below();
            for (int dy = 0; dy <= 2; ++dy) {
                if (!с.мир.getBlockState(пол.below(dy)).getCollisionShape((BlockGetter)с.мир, пол.below(dy)).isEmpty()) continue;
                return false;
            }
            ступень[0] = k;
            return true;
        }, б -> {
            BlockPos пол = б.blockPosition().below();
            ЗаписьСцены.начать(с.мир, б);
            BlockPos нижняя = б.свояШахта().ступени().get(ступень[0] + 1);
            с.мир.setBlock(пол, Blocks.AIR.defaultBlockState(), 3);
            с.мир.setBlock(нижняя.below(), Blocks.AIR.defaultBlockState(), 3);
            long с0 = с.мир.getGameTime();
            int k = ступень[0];
            int[] лучшая = new int[]{k};
            boolean[] сказан = new boolean[]{false};
            McFriend.LOGGER.info("ПРОВЕРКА | провалился пол: вид «{}», убран пол {} под ступенью {} из {}; Боря {}", new Object[]{вид, пол.toShortString(), k, б.свояШахта().ступени().size(), б.blockPosition().toShortString()});
            Проверка.ждать(кто -> {
                boolean наверху;
                long t = с.мир.getGameTime() - с0;
                int я = кто.свояШахта().гдеЯ((BoryaEntity)кто);
                boolean bl = наверху = !Where.подЗемлёй(с.мир, кто.blockPosition());
                if (я >= 0 && я < кто.свояШахта().ступени().size() && кто.blockPosition().equals(кто.свояШахта().ступени().get(я))) {
                    лучшая[0] = Math.min(лучшая[0], я);
                }
                if (t % 100L == 0L) {
                    McFriend.LOGGER.info("ПРОВЕРКА | провалился пол: {} с, Боря {}, на ступени {}, лучшая {}, наверху {}, дело «{}»", new Object[]{t / 20L, кто.blockPosition().toShortString(), я, лучшая[0], наверху, кто.tasks().now()});
                }
                if (!сказан[0] && (t >= 1800L || наверху || лучшая[0] <= k - 5)) {
                    сказан[0] = true;
                    ПОЛ_ГОДНО = наверху || лучшая[0] <= k - 5;
                    ПОЛ_ИТОГ = String.format(Locale.ROOT, "провалился пол, вид «%s»: провалился под ступенью %d; за %d с поднялся до ступени %d%s; в конце в %s, дело «%s»", вид, k, t / 20L, лучшая[0], наверху ? ", вышел наверх" : "", кто.blockPosition().toShortString(), кто.tasks().now());
                    McFriend.LOGGER.info("ПРОВЕРКА | провалился пол итог: {} — {}", (ПОЛ_ГОДНО ? "годно" : "ПЛОХО"), ПОЛ_ИТОГ);
                }
                return false;
            }, кто -> {});
        });
    }

    private static void наКраюСтупени(Проверка.Сцена с) {
        String[] stringArray;
        String все = System.getenv("SAM_POL");
        if (все == null || все.isBlank()) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "после";
        } else {
            stringArray = все.split(";");
        }
        String[] слова = stringArray;
        String вид = слова[Math.floorMod(полНомер++, слова.length)].trim();
        СамВШахту.БЕЗ_СТОРОЖА_ПОДЪЁМА = "до".equals(вид);
        ПОЛ_ГОДНО = false;
        ПОЛ_ИТОГ = "на краю ступени, вид «" + вид + "»: он не пошёл наверх по лестнице, на край не ставили";
        int[] ступень = new int[]{-1};
        McFriend.LOGGER.info("ПРОВЕРКА | на краю ступени: вид «{}»", вид);
        Проверка.ждать(б -> {
            СвояШахта ш = б.свояШахта();
            if (!ш.вПоходе() || !б.tasks().now().contains("поднимается из шахты")) {
                return false;
            }
            int k = ш.гдеЯ((BoryaEntity)б);
            if (k < 8 || k > ш.ступени().size() - 5 || !б.blockPosition().equals(ш.ступени().get(k)) || !б.onGround()) {
                return false;
            }
            for (int i = k - 3; i <= k; ++i) {
                BlockPos а = ш.ступени().get(i);
                BlockPos в = ш.ступени().get(i + 1);
                if (а.getY() == в.getY() + 1 && а.getX() - в.getX() == ш.ступени().get(k - 1).getX() - ш.ступени().get(k).getX() && а.getZ() - в.getZ() == ш.ступени().get(k - 1).getZ() - ш.ступени().get(k).getZ()) continue;
                return false;
            }
            int вбокX = ш.ступени().get(k - 1).getZ() - ш.ступени().get(k).getZ();
            int вбокZ = ш.ступени().get(k - 1).getX() - ш.ступени().get(k).getX();
            for (int i = k - 3; i <= k; ++i) {
                for (int знак = -1; знак <= 1; знак += 2) {
                    for (int dy = 0; dy <= 2; ++dy) {
                        BlockPos бок = ш.ступени().get(i).offset(вбокX * знак, dy, вбокZ * знак);
                        if (!с.мир.getBlockState(бок).getCollisionShape((BlockGetter)с.мир, бок).isEmpty()) continue;
                        return false;
                    }
                }
            }
            BlockPos пол = ш.ступени().get(k - 1).below();
            for (int dy = 0; dy <= 2; ++dy) {
                if (!с.мир.getBlockState(пол.below(dy)).getCollisionShape((BlockGetter)с.мир, пол.below(dy)).isEmpty()) continue;
                return false;
            }
            ступень[0] = k;
            return true;
        }, б -> {
            int k = ступень[0];
            BlockPos тут = б.свояШахта().ступени().get(k);
            BlockPos пол = б.свояШахта().ступени().get(k - 1).below();
            ЗаписьСцены.начать(с.мир, б);
            с.мир.setBlock(пол, Blocks.AIR.defaultBlockState(), 3);
            с.мир.setBlock(пол.below(), Blocks.AIR.defaultBlockState(), 3);
            double x = (double)тут.getX() + 0.5 + (double)(пол.getX() - тут.getX()) * 0.6;
            double z = (double)тут.getZ() + 0.5 + (double)(пол.getZ() - тут.getZ()) * 0.6;
            б.stop();
            б.setDeltaMovement(Vec3.ZERO);
            б.snapTo(x, тут.getY(), z, б.getYRot(), б.getXRot());
            long с0 = с.мир.getGameTime();
            int[] лучшая = new int[]{k};
            boolean[] сказан = new boolean[]{false};
            McFriend.LOGGER.info("ПРОВЕРКА | на краю ступени: вид «{}», убраны {} и блок под ним; Боря со ступени {} из {} ({}) поставлен на край: {} {} {}, клетка {}", new Object[]{вид, пол.toShortString(), k, б.свояШахта().ступени().size(), тут.toShortString(), String.format(Locale.ROOT, "%.2f", б.getX()), String.format(Locale.ROOT, "%.2f", б.getY()), String.format(Locale.ROOT, "%.2f", б.getZ()), б.blockPosition().toShortString()});
            Проверка.ждать(кто -> {
                boolean наверху;
                long t = с.мир.getGameTime() - с0;
                int я = кто.свояШахта().гдеЯ((BoryaEntity)кто);
                boolean bl = наверху = !Where.подЗемлёй(с.мир, кто.blockPosition());
                if (я >= 0 && я < кто.свояШахта().ступени().size() && кто.blockPosition().equals(кто.свояШахта().ступени().get(я))) {
                    лучшая[0] = Math.min(лучшая[0], я);
                }
                if (t % 100L == 0L || t == 2L || t == 10L) {
                    McFriend.LOGGER.info("ПРОВЕРКА | на краю ступени: {} с ({} тик), Боря {} {} {}, клетка {}, ходок считает от {}, на земле {}, на ступени {}, лучшая {}, наверху {}, дело «{}»", new Object[]{t / 20L, t, String.format(Locale.ROOT, "%.2f", кто.getX()), String.format(Locale.ROOT, "%.2f", кто.getY()), String.format(Locale.ROOT, "%.2f", кто.getZ()), кто.blockPosition().toShortString(), кто.гдеСтоит().toShortString(), кто.onGround(), я, лучшая[0], наверху, кто.tasks().now()});
                }
                if (!сказан[0] && (t >= 1800L || наверху || лучшая[0] <= k - 5)) {
                    сказан[0] = true;
                    ПОЛ_ГОДНО = наверху || лучшая[0] <= k - 5;
                    ПОЛ_ИТОГ = String.format(Locale.ROOT, "на краю ступени, вид «%s»: стоял на краю ступени %d; за %d с поднялся до ступени %d%s; в конце в %s, дело «%s»", вид, k, t / 20L, лучшая[0], наверху ? ", вышел наверх" : "", кто.blockPosition().toShortString(), кто.tasks().now());
                    McFriend.LOGGER.info("ПРОВЕРКА | на краю ступени итог: {} — {}", (ПОЛ_ГОДНО ? "годно" : "ПЛОХО"), ПОЛ_ИТОГ);
                }
                return false;
            }, кто -> {});
        });
    }

    private static String дваВид() {
        String[] stringArray;
        String все = System.getenv("SAM_MNOGO");
        if (все == null || все.isBlank()) {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "после";
        } else {
            stringArray = все.split(";");
        }
        String[] слова = stringArray;
        String вид = слова[Math.floorMod(дваНомер++, слова.length)].trim();
        СамВШахту.БЕЗ_МНОГО_ЗЛЫХ = "до".equals(вид);
        ЗлойВШахте.ПО_ВОЗДУХУ = "воздух".equals(вид);
        ДВА_ГОДНО = false;
        ДВА.clear();
        дваСказан = false;
        return вид;
    }

    private static void дваЗомбиВ(ServerLevel мир, BlockPos к) {
        Zombie зомби = (Zombie)net.minecraft.world.entity.EntityTypes.ZOMBIE.create((Level)мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST);
        зомби.snapTo((double)к.getX() + 0.5, (double)к.getY(), (double)к.getZ() + 0.5, 0.0f, 0.0f);
        зомби.setPersistenceRequired();
        мир.addFreshEntity((Entity)зомби);
        зомби.playAmbientSound();
        ДВА.add((Mob)зомби);
    }

    private static void дваНачать(ServerLevel мир, BoryaEntity б, BlockPos окно) {
        дваС = мир.getGameTime();
        дваСтенаНа = -1L;
        дваНаНегоНа = -1L;
        дваСтенБыло = б.свояШахта().стены().size();
        дваСтупенейБыло = б.свояШахта().ступени().size();
        дваДальше = дваОтОкна = Math.sqrt(б.blockPosition().distSqr((Vec3i)окно));
        дваБлиже = Double.MAX_VALUE;
        дваДоЗлогоПриСтене = -1.0;
        дваЗдоровьеБыло = б.getHealth();
        дваЗдоровье = б.getHealth();
    }

    private static void дваЗомби(Проверка.Сцена с) {
        String вид = ПроверкаСам.дваВид();
        ДВА_ИТОГ = "два зомби в пещере, вид «" + вид + "»: в пещеру он не выглянул, зомби не появились";
        int[] счёт = new int[]{0};
        boolean[] заУглом = new boolean[]{false};
        AtomicReference места = new AtomicReference();
        McFriend.LOGGER.info("ПРОВЕРКА | два зомби в пещере: вид «{}»", вид);
        Проверка.ждать(б -> {
            block5: {
                block4: {
                    СвояШахта ш = б.свояШахта();
                    if (!ш.вПоходе() || ш.окно() == null) break block4;
                    int n = счёт[0];
                    счёт[0] = n + 1;
                    if (n % 10 == 0) break block5;
                }
                return false;
            }
            List<BlockPos> где = ПроверкаСам.злымВПещере(с.мир, б, 2, заУглом);
            if (где.size() < 2) {
                return false;
            }
            места.set(где);
            return true;
        }, б -> {
            BlockPos окно = б.свояШахта().окно();
            BlockPos окноБыло = окно == null ? б.blockPosition() : окно.immutable();
            ЗаписьСцены.начать(с.мир, б);
            for (BlockPos к : (List<BlockPos>)места.get()) {
                ПроверкаСам.дваЗомбиВ(с.мир, к);
            }
            ПроверкаСам.дваНачать(с.мир, б, окноБыло);
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби в пещере: вид «{}», появились в {} и {} ({}); Боря {}, окно {}, от окна {} бл, здоровье {}", new Object[]{вид, ((BlockPos)((List)места.get()).get(0)).toShortString(), ((BlockPos)((List)места.get()).get(1)).toShortString(), заУглом[0] ? "за углом, его не видят" : "его видят: за углом места не нашлось", б.blockPosition().toShortString(), окноБыло.toShortString(), String.format(Locale.ROOT, "%.1f", дваОтОкна), (int)б.getHealth()});
            Проверка.ждать(кто -> {
                ПроверкаСам.дваТик(с.мир, кто, окноБыло, вид);
                return false;
            }, кто -> {});
        });
    }

    private static void дваТик(ServerLevel мир, BoryaEntity б, BlockPos окно, String вид) {
        long t = мир.getGameTime() - дваС;
        BlockPos я = б.blockPosition();
        double отОкна = Math.sqrt(я.distSqr((Vec3i)окно));
        дваЗдоровье = Math.min(дваЗдоровье, б.getHealth());
        if (дваСтенаНа < 0L && !б.свояШахта().место(я) && !б.свояШахта().место(я.below())) {
            дваДальше = Math.max(дваДальше, отОкна);
        }
        double доЗлого = Double.MAX_VALUE;
        for (Mob м : ДВА) {
            if (!м.isAlive()) continue;
            доЗлого = Math.min(доЗлого, (double)м.distanceTo((Entity)б));
            if (дваНаНегоНа >= 0L || м.getTarget() != б) continue;
            дваНаНегоНа = t;
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби: на {}-й секунде зомби пошёл на него, до него {} бл, Боря {}, ход {}", new Object[]{t / 20L, String.format(Locale.ROOT, "%.1f", Float.valueOf(м.distanceTo((Entity)б))), я.toShortString(), дваСтенаНа < 0L ? "ещё не заложен" : "уже заложен"});
        }
        дваБлиже = Math.min(дваБлиже, доЗлого);
        if (дваСтенаНа < 0L && б.свояШахта().стены().size() > дваСтенБыло) {
            дваСтенаНа = t;
            дваДоЗлогоПриСтене = доЗлого;
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби: на {}-й секунде заложил ход, до ближнего зомби {} бл, Боря {}", new Object[]{t / 20L, String.format(Locale.ROOT, "%.1f", доЗлого), я.toShortString()});
        }
        if (t % 100L == 0L) {
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби: {} с, Боря {}, на своём ходу {}, от окна {} бл, до ближнего зомби {} бл, в счёте правила {}, здоровье {}, дело «{}»", new Object[]{t / 20L, я.toShortString(), б.свояШахта().место(я), String.format(Locale.ROOT, "%.1f", отОкна), доЗлого == Double.MAX_VALUE ? "—" : String.format(Locale.ROOT, "%.1f", доЗлого), ЗлойВШахте.злыхРядом(б), (int)б.getHealth(), б.tasks().now()});
        }
        if (!(дваСказан || t < 1200L && б.isAlive() && !б.погиб())) {
            дваСказан = true;
            double вглубь = Math.max(0.0, дваДальше - дваОтОкна);
            boolean жив = б.isAlive() && !б.погиб();
            boolean безУрона = дваЗдоровье >= дваЗдоровьеБыло - 0.01f;
            boolean раньше = дваСтенаНа >= 0L && (дваНаНегоНа < 0L || дваСтенаНа <= дваНаНегоНа);
            ДВА_ГОДНО = жив && безУрона && раньше;
            ДВА_ИТОГ = String.format(Locale.ROOT, "два зомби в пещере, вид «%s»: %s; ход %s; зомби %s; здоровье было %.0f, не ниже %.0f; до стены ушёл в пещеру от окна ещё на %.1f бл; ближе всего зомби был в %.1f бл; в конце в %s, дело «%s»", вид, жив ? "жив" : "погиб", дваСтенаНа < 0L ? "не заложил" : "заложил на " + дваСтенаНа / 20L + "-й секунде (" + дваСтенаНа + "-й тик), до ближнего зомби было " + String.format(Locale.ROOT, "%.1f", дваДоЗлогоПриСтене) + " бл", дваНаНегоНа < 0L ? "на него не пошёл" : "пошёл на него на " + дваНаНегоНа / 20L + "-й секунде (" + дваНаНегоНа + "-й тик)", Float.valueOf(дваЗдоровьеБыло), Float.valueOf(дваЗдоровье), вглубь, дваБлиже == Double.MAX_VALUE ? -1.0 : дваБлиже, я.toShortString(), б.tasks().now());
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби итог: {} — {}", (ДВА_ГОДНО ? "годно" : "ПЛОХО"), ДВА_ИТОГ);
        }
    }

    private static List<BlockPos> злымВПещере(ServerLevel мир, BoryaEntity б, int сколько, boolean[] заУглом) {
        СвояШахта ш = б.свояШахта();
        BlockPos я = б.blockPosition();
        ArrayDeque<BlockPos> очередь = new ArrayDeque<BlockPos>();
        HashMap<BlockPos, Integer> шаги = new HashMap<BlockPos, Integer>();
        ArrayList<BlockPos> видно = new ArrayList<BlockPos>();
        ArrayList неВидно = new ArrayList();
        очередь.add(я);
        шаги.put(я, 0);
        while (!очередь.isEmpty() && шаги.size() < 6000) {
            BlockPos к = (BlockPos)очередь.poll();
            int шаг = (Integer)шаги.get(к);
            double d = Math.sqrt(к.distSqr((Vec3i)я));
            if (d >= 11.0 && d <= 14.0 && !ш.место(к)) {
                Vec3 глаза = new Vec3((double)к.getX() + 0.5, (double)к.getY() + 1.74, (double)к.getZ() + 0.5);
                boolean вид = мир.clip(new ClipContext((Vec3)глаза, б.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)б)).getType() == HitResult.Type.MISS;
                (вид ? видно : неВидно).add(к);
            }
            if (d > 16.0 || шаг >= 30) continue;
            block1: for (Direction d2 : Direction.Plane.HORIZONTAL) {
                for (int dy = 1; dy >= -1; --dy) {
                    BlockPos н = к.relative(d2).above(dy);
                    if (шаги.containsKey(н) || !ПроверкаСам.зломуВстать(мир, н)) continue;
                    шаги.put(н, шаг + 1);
                    очередь.add(н);
                    continue block1;
                }
            }
        }
        ArrayList<BlockPos> итог = new ArrayList<BlockPos>();
        заУглом[0] = true;
        for (List<BlockPos> list : List.of(неВидно, видно)) {
            for (BlockPos к : list) {
                boolean врозь = true;
                for (BlockPos у : итог) {
                    врозь &= !у.closerThan((Vec3i)к, 3.0);
                }
                if (!врозь || итог.size() >= сколько) continue;
                итог.add(к);
                заУглом[0] = заУглом[0] & list == неВидно;
            }
        }
        return итог;
    }

    private static boolean зломуВстать(ServerLevel мир, BlockPos к) {
        BlockPos под = к.below();
        return мир.getBlockState(к).getCollisionShape((BlockGetter)мир, к).isEmpty() && мир.getFluidState(к).isEmpty() && мир.getBlockState(к.above()).getCollisionShape((BlockGetter)мир, к.above()).isEmpty() && мир.getFluidState(к.above()).isEmpty() && !мир.getBlockState(под).getCollisionShape((BlockGetter)мир, под).isEmpty() && мир.getFluidState(под).isEmpty();
    }

    private static void дваВЯме(Проверка.Сцена с) {
        String вид = ПроверкаСам.дваВид();
        ДВА_ИТОГ = "два зомби в яме, вид «" + вид + "»: яму выкопать было негде, зомби не появились";
        int[] счёт = new int[]{0};
        AtomicReference место = new AtomicReference();
        McFriend.LOGGER.info("ПРОВЕРКА | два зомби в яме: вид «{}»", вид);
        Проверка.ждать(б -> {
            СвояШахта ш;
            block6: {
                block5: {
                    ш = б.свояШахта();
                    if (!ш.вПоходе() || ш.окно() != null) break block5;
                    int n = счёт[0];
                    счёт[0] = n + 1;
                    if (n % 10 == 0) break block6;
                }
                return false;
            }
            int k = ш.гдеЯ((BoryaEntity)б);
            if (k < 10 || !Where.подЗемлёй(с.мир, б.blockPosition())) {
                return false;
            }
            BlockPos[] яма = ПроверкаСам.ямаУ(с.мир, ш, k - 3);
            if (яма == null) {
                return false;
            }
            место.set(яма);
            return true;
        }, б -> {
            BlockPos дверь = ((BlockPos[])место.get())[0];
            BlockPos колодец = ((BlockPos[])место.get())[1];
            ЗаписьСцены.начать(с.мир, б);
            BlockState пусто = Blocks.AIR.defaultBlockState();
            с.мир.setBlock(дверь, пусто, 3);
            с.мир.setBlock(дверь.above(), пусто, 3);
            for (int dy = 1; dy >= -7; --dy) {
                с.мир.setBlock(колодец.above(dy), пусто, 3);
            }
            BlockPos пол = колодец.below(9);
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    с.мир.setBlock(пол.offset(dx, 0, dz), пусто, 3);
                    с.мир.setBlock(пол.offset(dx, 1, dz), пусто, 3);
                }
            }
            ПроверкаСам.дваЗомбиВ(с.мир, пол.offset(-1, 0, 0));
            ПроверкаСам.дваЗомбиВ(с.мир, пол.offset(1, 0, 0));
            ПроверкаСам.дваНачать(с.мир, б, б.blockPosition());
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби в яме: вид «{}», дверь {}, колодец {}, пол камеры {}; Боря {}, на ступени {} из {}, здоровье {}", new Object[]{вид, дверь.toShortString(), колодец.toShortString(), пол.toShortString(), б.blockPosition().toShortString(), б.свояШахта().гдеЯ((BoryaEntity)б), б.свояШахта().ступени().size(), (int)б.getHealth()});
            Проверка.ждать(кто -> {
                ПроверкаСам.дваЯмаТик(с.мир, кто, вид);
                return false;
            }, кто -> {});
        });
    }

    private static BlockPos[] ямаУ(ServerLevel мир, СвояШахта ш, int k) {
        if (k < 1 || k >= ш.ступени().size()) {
            return null;
        }
        BlockPos ступень = ш.ступени().get(k);
        BlockPos выше = ш.ступени().get(k - 1);
        Direction вперёд = Direction.getNearest((int)Integer.signum(ступень.getX() - выше.getX()), (int)0, (int)Integer.signum(ступень.getZ() - выше.getZ()), null);
        if (вперёд == null) {
            return null;
        }
        block0: for (Direction вбок : new Direction[]{вперёд.getClockWise(), вперёд.getCounterClockWise()}) {
            BlockPos дверь = ступень.relative(вбок);
            BlockPos колодец = ступень.relative(вбок, 2);
            BlockPos пол = колодец.below(9);
            for (int a = -1; a <= 2; ++a) {
                for (int b = -2; b <= 2; ++b) {
                    for (int y = пол.getY() - 1; y <= колодец.getY() + 2; ++y) {
                        BlockPos к = new BlockPos(колодец.getX() + вбок.getStepX() * a + вперёд.getStepX() * b, y, колодец.getZ() + вбок.getStepZ() * a + вперёд.getStepZ() * b);
                        if (мир.getBlockState(к).getCollisionShape((BlockGetter)мир, к).isEmpty() || !мир.getFluidState(к).isEmpty()) continue block0;
                    }
                }
            }
            return new BlockPos[]{дверь, колодец};
        }
        return null;
    }

    private static void дваЯмаТик(ServerLevel мир, BoryaEntity б, String вид) {
        long t = мир.getGameTime() - дваС;
        BlockPos я = б.blockPosition();
        дваЗдоровье = Math.min(дваЗдоровье, б.getHealth());
        if (дваСтенаНа < 0L && б.свояШахта().стены().size() > дваСтенБыло) {
            дваСтенаНа = t;
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби в яме: на {}-й секунде поставил стену, Боря {}", (t / 20L), я.toShortString());
        }
        if (t % 100L == 0L) {
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби в яме: {} с, Боря {}, ступеней {} (было {}), в счёте правила {}, здоровье {}, дело «{}»", new Object[]{t / 20L, я.toShortString(), б.свояШахта().ступени().size(), дваСтупенейБыло, ЗлойВШахте.злыхРядом(б), (int)б.getHealth(), б.tasks().now()});
        }
        if (!(дваСказан || t < 1200L && б.isAlive() && !б.погиб())) {
            дваСказан = true;
            boolean жив = б.isAlive() && !б.погиб();
            boolean безУрона = дваЗдоровье >= дваЗдоровьеБыло - 0.01f;
            int ступеней = б.свояШахта().ступени().size() - дваСтупенейБыло;
            ДВА_ГОДНО = жив && безУрона && дваСтенаНа < 0L && ступеней >= 5;
            ДВА_ИТОГ = String.format(Locale.ROOT, "два зомби в яме, вид «%s»: %s; стену %s; лестница за минуту выросла на %d ступеней; здоровье было %.0f, не ниже %.0f; в конце в %s, дело «%s»", вид, жив ? "жив" : "погиб", дваСтенаНа < 0L ? "не ставил" : "поставил на " + дваСтенаНа / 20L + "-й секунде", ступеней, Float.valueOf(дваЗдоровьеБыло), Float.valueOf(дваЗдоровье), я.toShortString(), б.tasks().now());
            McFriend.LOGGER.info("ПРОВЕРКА | два зомби итог: {} — {}", (ДВА_ГОДНО ? "годно" : "ПЛОХО"), ДВА_ИТОГ);
        }
    }

    static void погода(MinecraftServer сервер, boolean дождь) {
        if (дождь) {
            net.donila.friend.data.WeatherSupport.setWeather(сервер.overworld(), 0, 24000, true, false);
        } else {
            net.donila.friend.data.WeatherSupport.setWeather(сервер.overworld(), 24000, 0, false, false);
        }
        Проверка.погодаТебе(сервер, дождь);
    }

    private static void зомби(Проверка.Сцена с, BoryaEntity б) {
        ПроверкаСам.зомби(с, б, 5);
    }

    private static void зомби(Проверка.Сцена с, BoryaEntity б, int выше) {
        List<BlockPos> ступени = б.свояШахта().ступени();
        int ближняя = б.свояШахта().ближняя(б);
        if (ближняя < выше + 1) {
            McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: Боря ещё не в шахте (ступень {}), зомби не ставлю", ближняя);
            return;
        }
        BlockPos к = ступени.get(ближняя - выше);
        ЗаписьСцены.начать(с.мир, б);
        Zombie зомби = (Zombie)net.minecraft.world.entity.EntityTypes.ZOMBIE.create((Level)с.мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST);
        зомби.snapTo((double)к.getX() + 0.5, (double)к.getY(), (double)к.getZ() + 0.5, 0.0f, 0.0f);
        зомби.setPersistenceRequired();
        зомби.setTarget((LivingEntity)б);
        с.мир.addFreshEntity((Entity)зомби);
        ПроверкаСам.забывает((Mob)зомби);
        McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: зомби на ступени {}, Боря {}", к.toShortString(), б.blockPosition().toShortString());
    }

    static void забывает(Mob злой) {
        int[] неВидит = new int[]{0};
        Проверка.ждать(б -> {
            if (!злой.isAlive() || злой.isRemoved()) {
                return true;
            }
            if (злой.getTarget() != б) {
                неВидит[0] = 0;
                return false;
            }
            int n = неВидит[0] = злой.getSensing().hasLineOfSight((Entity)б) ? 0 : неВидит[0] + 1;
            if (неВидит[0] > 60) {
                злой.setTarget(null);
                неВидит[0] = 0;
                McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: зомби не видит Борю {} тиков — забыл его, как в игре; зомби {}, Боря {}", new Object[]{60, злой.blockPosition().toShortString(), б.blockPosition().toShortString()});
            }
            return false;
        }, б -> {});
    }

    private static void зомбиНаЛестнице(Проверка.Сцена с) {
        int неВыше = ПроверкаСам.ступеньСтенда();
        Проверка.ждать(б -> {
            СвояШахта ш = б.свояШахта();
            int я = ш.вПоходе() && ш.окно() == null ? ш.гдеЯ((BoryaEntity)б) : -1;
            return я >= неВыше && ПроверкаСам.закрытыйХод(с.мир, ш.ступени(), я - 8, я);
        }, б -> ПроверкаСам.зомби(с, б, 8));
    }

    private static int ступеньСтенда() {
        String с = System.getenv("SAM_ZOMBI_STUPEN");
        try {
            return с == null || с.isBlank() ? 12 : Math.max(12, Integer.parseInt(с.trim()));
        }
        catch (NumberFormatException e) {
            return 12;
        }
    }

    private static boolean закрытыйХод(ServerLevel мир, List<BlockPos> ступени, int от, int до) {
        int dy;
        int i;
        HashSet<BlockPos> ход = new HashSet<BlockPos>();
        for (i = Math.max(0, от - 2); i <= Math.min(ступени.size() - 1, до + 2); ++i) {
            for (dy = 0; dy <= 3; ++dy) {
                ход.add(ступени.get(i).above(dy));
            }
        }
        for (i = Math.max(0, от); i <= Math.min(ступени.size() - 1, до); ++i) {
            for (dy = 0; dy <= 2; ++dy) {
                BlockPos к = ступени.get(i).above(dy);
                if (!мир.getBlockState(к).getCollisionShape((BlockGetter)мир, к).isEmpty()) continue;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    BlockPos рядом = к.relative(d);
                    if (ход.contains(рядом) || !мир.getBlockState(рядом).getCollisionShape((BlockGetter)мир, рядом).isEmpty()) continue;
                    return false;
                }
            }
        }
        return true;
    }

    private static void зомбиУОкна(Проверка.Сцена с) {
        Проверка.ждать(б -> {
            BlockPos окно = б.свояШахта().вПоходе() ? б.свояШахта().окно() : null;
            return окно != null && !окно.closerThan((Vec3i)б.blockPosition(), 6.0);
        }, б -> {
            BlockPos окно = б.свояШахта().окно();
            ЗаписьСцены.начать(с.мир, б);
            Zombie зомби = (Zombie)net.minecraft.world.entity.EntityTypes.ZOMBIE.create((Level)с.мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST);
            зомби.snapTo((double)окно.getX() + 0.5, (double)окно.getY(), (double)окно.getZ() + 0.5, 0.0f, 0.0f);
            зомби.setPersistenceRequired();
            зомби.setTarget((LivingEntity)б);
            с.мир.addFreshEntity((Entity)зомби);
            McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: зомби в окне {}, Боря в пещере {}, до окна {} бл", new Object[]{окно.toShortString(), б.blockPosition().toShortString(), String.format(Locale.ROOT, "%.1f", Math.sqrt(окно.distSqr((Vec3i)б.blockPosition())))});
        });
    }

    private static BlockPos домСтенда() {
        String где = System.getenv("SAM_DOM");
        if (где == null || где.isBlank()) {
            return null;
        }
        String[] места = где.trim().split(";");
        String[] ч = места[домСтендаНомер++ % места.length].trim().split(",");
        try {
            return ч.length == 2 ? new BlockPos(Integer.parseInt(ч[0].trim()), 0, Integer.parseInt(ч[1].trim())) : null;
        }
        catch (NumberFormatException e) {
            return null;
        }
    }

    private static int рельеф(ServerLevel мир, int x, int z) {
        return мир.getChunkSource().getGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, (LevelHeightAccessor)мир, мир.getChunkSource().randomState());
    }

    private static int земля(ServerLevel мир, int x, int z) {
        мир.getChunk(x >> 4, z >> 4);
        return мир.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static BlockPos встать(ServerLevel мир, int x, int z, BlockPos кроме) {
        for (int r = 0; r <= 6; ++r) {
            for (int dx = -r; dx <= r; ++dx) {
                for (int dz = -r; dz <= r; ++dz) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r || dz < -2) continue;
                    BlockPos ноги = new BlockPos(x + dx, ПроверкаСам.земля(мир, x + dx, z + dz), z + dz);
                    BlockPos под = ноги.below();
                    BlockState пол = мир.getBlockState(под);
                    if (ноги.equals(кроме) || !пол.getFluidState().isEmpty() || !мир.getFluidState(ноги).isEmpty() || пол.getBlock().builtInRegistryHolder().is(BlockTags.LOGS) || пол.getBlock().builtInRegistryHolder().is(BlockTags.LEAVES) || !пол.isFaceSturdy((BlockGetter)мир, под, Direction.UP) || !мир.getBlockState(ноги).getCollisionShape((BlockGetter)мир, ноги).isEmpty() || !мир.getBlockState(ноги.above()).getCollisionShape((BlockGetter)мир, ноги.above()).isEmpty()) continue;
                    return ноги;
                }
            }
        }
        return new BlockPos(x, ПроверкаСам.земля(мир, x, z), z);
    }

    private static Проверка.Сцена дома(Проверка.Сцена с, Шахта шахта, boolean кирки, boolean попросить, boolean сам) {
        return ПроверкаСам.дома(с, ДОМ, шахта, попросить, б -> {
            ПроверкаСам.навыки(сам);
            ПроверкаСам.мешок(б, кирки);
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Проверка.Сцена дома(Проверка.Сцена с, BlockPos дом, Шахта шахта, boolean попросить, Consumer<BoryaEntity> настроить) {
        ServerLevel мир = с.мир;
        СамВШахту.НАВЕРХУ_ПО_СТАРОМУ = System.getenv("SAM_STARO") != null;
        int x = дом.getX();
        int z = дом.getZ();
        int y = ПроверкаСам.рельеф(мир, x, z);
        BlockPos сундук = new BlockPos(x + 1, y, z - 1);
        BlockPos изголовье = new BlockPos(x - 1, y, z - 1);
        CompoundTag прежняя = ПроверкаСам.прежняяШахта(мир);
        if (шахта == Шахта.ЗАНОВО && !прежняя.isEmpty()) {
            СвояШахта старая = new СвояШахта();
            старая.load(прежняя, мир.getGameTime());
            McFriend.LOGGER.info("ПРОВЕРКА | сам в шахту: прежнюю шахту засыпаю (ступеней {})", старая.ступени().size());
            старая.засыпатьИЗабыть(мир);
            ПроверкаСам.запомнить(мир, new CompoundTag());
        }
        if (шахта == Шахта.НОВОЕ_МЕСТО) {
            ПроверкаСам.запомнить(мир, new CompoundTag());
        }
        Placed.ставитНачал();
        try {
            с.домик(дом, 2, false);
            BlockState кровать = (BlockState)Blocks.BED.red().defaultBlockState().setValue((Property)BedBlock.FACING, (Comparable)Direction.NORTH);
            мир.setBlock(изголовье.south(), (BlockState)кровать.setValue((Property)BedBlock.PART, (Comparable)BedPart.FOOT), 2);
            мир.setBlock(изголовье, (BlockState)кровать.setValue((Property)BedBlock.PART, (Comparable)BedPart.HEAD), 2);
            мир.setBlock(сундук, Blocks.CHEST.defaultBlockState(), 2);
        }
        finally {
            Placed.ставитКончил();
        }
        Container ящик = Box.at((Level)мир, сундук);
        if (ящик != null) {
            ящик.clearContent();
        }
        int тыZ = z + 2 + 4;
        BlockPos тыГде = ПроверкаСам.встать(мир, x + 1, тыZ, null);
        с.наМесте(тыГде, 180.0f);
        ПроверкаСам.следить(мир.getServer());
        return с.потом(б -> {
            if (шахта == Шахта.ПРЕЖНЯЯ) {
                if (прежняя.isEmpty()) {
                    с.ты.sendSystemMessage((Component)Component.literal((String)"Шахты ещё нет: сначала пройди сцену «Сам в шахту: первый поход»."));
                } else {
                    б.свояШахта().load(прежняя, мир.getGameTime());
                    б.свояШахта().кончить(false);
                }
            }
            настроить.accept((BoryaEntity)б);
            с.ты.getInventory().add(new ItemStack((ItemLike)Items.TORCH, 64));
            с.ты.getInventory().add(new ItemStack((ItemLike)Items.IRON_PICKAXE));
            б.flip("ходить за мной", false);
            BlockPos боряГде = ПроверкаСам.встать(мир, x - 1, тыZ, тыГде);
            б.requestTeleport((double)боряГде.getX() + 0.5, боряГде.getY(), (double)боряГде.getZ() + 0.5);
            б.кровать().назначить((BoryaEntity)б, изголовье);
            if (попросить) {
                Проверка.через(40, кто -> Wheel.выбрал(с.ты, new WheelPick("в_шахту", Long.MIN_VALUE)));
            }
        });
    }

    static void навыки(boolean сам) {
        ПроверкаКирки.шахтаУБори(true);
        ПроверкаКирки.умеет(true);
        for (int i = 0; i < 3; ++i) {
            MineProgress.плюсУровень();
        }
        MineProgress.взять("к2");
        MineProgress.взять("к3");
        if (сам) {
            MineProgress.взять("сам");
        }
    }

    static void мешок(BoryaEntity б, boolean кирки) {
        for (int i = 0; i < б.bag().getContainerSize(); ++i) {
            б.bag().setItem(i, ItemStack.EMPTY);
        }
        б.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (кирки) {
            б.bag().setItem(27, new ItemStack((ItemLike)Items.IRON_PICKAXE));
            б.bag().setItem(0, new ItemStack((ItemLike)Items.IRON_PICKAXE));
        }
        б.bag().setItem(1, new ItemStack((ItemLike)Items.COOKED_BEEF, 8));
        б.bag().setItem(35, new ItemStack((ItemLike)Items.COBBLESTONE, 64));
        б.meters().set("энергия", 10.0);
        ПроверкаГолод.сытость(б, 10.0);
    }

    private static Память память(MinecraftServer сервер) {
        return SavedDataSupport.getOrCreate(сервер.overworld(), Память.FACTORY, "mcfriend_scene_mine", Память::прочитать);
    }

    private static void запомнить(ServerLevel мир, CompoundTag шахта) {
        Память память = ПроверкаСам.память(мир.getServer());
        память.шахта = шахта;
        память.setDirty();
    }

    private static CompoundTag прежняяШахта(ServerLevel мир) {
        ПроверкаСам.снять(мир.getServer());
        return ПроверкаСам.память((MinecraftServer)мир.getServer()).шахта.copy();
    }

    private static void снять(MinecraftServer сервер) {
        for (ServerLevel уровень : сервер.getAllLevels()) {
            for (BoryaEntity боря : уровень.getEntities(ModEntities.BORYA, кто -> true)) {
                if (!боря.свояШахта().есть()) continue;
                CompoundTag шахта = new CompoundTag();
                боря.свояШахта().save(шахта);
                Память память = ПроверкаСам.память(сервер);
                if (шахта.equals(память.шахта)) continue;
                память.шахта = шахта;
                память.setDirty();
            }
        }
    }

    private static void следить(MinecraftServer сервер) {
        if (слежу) {
            return;
        }
        слежу = true;
        ServerTickEvents.END_SERVER_TICK.register(идёт -> {
            if (идёт.getTickCount() % 100 == 0) {
                ПроверкаСам.снять(идёт);
            }
        });
    }

    static {
        ПОЛ_ИТОГ = "";
        ДВА_ИТОГ = "";
        ДВА = new ArrayList<Mob>();
    }

    static enum Шахта {
        ЗАНОВО,
        НОВОЕ_МЕСТО,
        ПРЕЖНЯЯ,
        НЕ_ТРОГАТЬ;

    }

    public static final class Память
    extends SavedData {
        private static final SavedDataType<Память> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace("mcfriend_scene_mine"), Память::new, SavedDataSupport.codec(Память::прочитать, value -> value.writeNbt(new CompoundTag())), null);
        private CompoundTag шахта = new CompoundTag();

        private static Память прочитать(CompoundTag тег) {
            Память память = new Память();
            память.шахта = тег.getCompoundOrEmpty("mine");
            return память;
        }

        public CompoundTag writeNbt(CompoundTag nbt) {
            nbt.put("mine", (Tag)this.шахта);
            return nbt;
        }
    }
}

