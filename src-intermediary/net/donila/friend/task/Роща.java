/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.BoryaBed;
import net.donila.friend.home.HomeMemory;
import net.donila.friend.home.Placed;
import net.donila.friend.talk.Lines;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.HomeIdle;
import net.donila.friend.task.NothingToDo;
import net.donila.friend.task.Sleep;
import net.donila.friend.task.Task;
import net.donila.friend.task.Wood;
import net.donila.friend.task.ЗапасБлоков;
import net.donila.friend.wood.Trees;
import net.minecraft.class_1263;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1747;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1922;
import net.minecraft.class_1935;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_2382;
import net.minecraft.class_2397;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2499;
import net.minecraft.class_2520;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_2769;
import net.minecraft.class_3218;
import net.minecraft.class_3419;
import net.minecraft.class_3481;
import net.minecraft.class_3489;
import net.minecraft.class_3532;
import net.minecraft.class_4538;
import net.minecraft.class_5712;
import net.minecraft.class_5819;
import net.minecraft.class_6880;
import net.minecraft.class_7923;

public final class Роща {
    static final int КЛЕТОК = 5;
    static final int КЛЕТКА = 4;
    static final int СТОРОНА = 20;
    static final double ОТ_ДОМА = 32.0;
    static final double ДО_ДОМА = 64.0;
    public static final double У_ДОМА = 64.0;
    static final int ИДТИ_С = 10;
    static final long СОБРАТЬ_ПОСЛЕ = 1200L;
    static final long ПРОПАДУТ = 6000L;
    static final double ЗА_САЖЕНЦАМИ_ДО = 64.0;
    static final int СРУБЛЕННЫХ = 12;
    static final long ИСКАТЬ_СНОВА = 1200L;
    static final int ПЛОХИХ = 24;
    static final int КАНДИДАТОВ = 400;
    static final int СТАК = 64;
    static final double ТЕБЕ_СЛЫШНО = 16.0;
    static final int СУНДУКИ_ДО = 24;
    static final long ВТОРОЙ_НЕ_ПОЗЖЕ = 4800L;
    static final long ДЕРЖИТ = 60L;
    public static boolean наСтенде = Boolean.getBoolean("mcfriend.grove.stand");
    private static final boolean СТЕНД = System.getProperty("fabric-api.gametest") != null;
    private class_2338 угол;
    private int[] верх;
    private boolean сажал;
    private boolean досадить;
    private final List<Срубленное> срубленные = new ArrayList<Срубленное>();
    private long держитДо = -4611686018427387904L;
    private long искалВ = -4611686018427387904L;
    private Object ответилНа;

    public static boolean выключена() {
        return СТЕНД && !наСтенде;
    }

    public boolean есть() {
        return this.угол != null && this.сажал;
    }

    boolean досадить() {
        return this.досадить;
    }

    void досадить(boolean да) {
        this.досадить = да;
    }

    public Set<String> метки() {
        return Set.of(this.есть() ? "роща есть" : "рощи нет");
    }

    public boolean вРоще(class_2338 p) {
        return this.угол != null && p.method_10263() >= this.угол.method_10263() && p.method_10263() < this.угол.method_10263() + 20 && p.method_10260() >= this.угол.method_10260() && p.method_10260() < this.угол.method_10260() + 20;
    }

    public boolean своё(Trees.Дерево д) {
        return д != null && !Роща.выключена() && this.вРоще(д.низ());
    }

    public boolean гигант(Trees.Дерево д) {
        return д != null && д.гигант() && !this.своё(д);
    }

    public static boolean уДома(BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        return дом != null && ЗапасБлоков.отКраяДома(дом, who.method_23317(), who.method_23321()) <= 64.0;
    }

    public void срубил(class_3218 мир, Trees.Дерево д) {
        if (д == null || Роща.выключена()) {
            return;
        }
        long сейчас = мир.method_8510();
        this.срубленные.removeIf(с -> с.низ().equals((Object)д.низ()) || сейчас - с.когда() >= 6000L || с.когда() > сейчас);
        this.срубленные.add(new Срубленное(д.низ().method_10062(), д.рамка(), сейчас, this.вРоще(д.низ()), 0));
        while (this.срубленные.size() > 12) {
            this.срубленные.remove(0);
        }
        McFriend.LOGGER.info("Боря: роща — срубил дерево {}{}, через минуту за саженцами", (Object)д.низ().method_23854(), (Object)(this.вРоще(д.низ()) ? " (в роще)" : ""));
    }

    List<Срубленное> заход(class_3218 мир, BoryaEntity who) {
        boolean второй;
        long сейчас = мир.method_8510();
        this.срубленные.removeIf(с -> сейчас - с.когда() >= 6000L || с.когда() > сейчас);
        long последняя = Long.MIN_VALUE;
        long раннийВторой = Long.MAX_VALUE;
        for (Срубленное с2 : this.срубленные) {
            последняя = Math.max(последняя, с2.когда());
            if (с2.заходов() <= 0) continue;
            раннийВторой = Math.min(раннийВторой, с2.когда());
        }
        boolean первый = последняя != Long.MIN_VALUE && сейчас - последняя >= 1200L;
        boolean bl = второй = раннийВторой != Long.MAX_VALUE && (сейчас - раннийВторой >= 4800L || !this.листваВисит(мир));
        if (второй) {
            this.срубленные.removeIf(с -> с.заходов() > 0 && мир.method_8477(с.низ()) && !Роща.саженцыЛежат(мир, с));
        }
        ArrayList<Срубленное> куда = new ArrayList<Срубленное>();
        for (Срубленное с3 : this.срубленные) {
            if (!(с3.заходов() == 0 ? первый : второй) || !мир.method_8477(с3.низ()) || Math.sqrt(who.method_5707(class_243.method_24955((class_2382)с3.низ()))) > 64.0) continue;
            куда.add(с3);
        }
        if (куда.stream().noneMatch(с -> Роща.саженцыЛежат(мир, с))) {
            return List.of();
        }
        куда.sort(Comparator.comparingDouble(с -> who.method_5707(class_243.method_24955((class_2382)с.низ()))));
        return куда;
    }

    private boolean листваВисит(class_3218 мир) {
        for (Срубленное с : this.срубленные) {
            if (с.заходов() == 0 || !мир.method_8477(с.низ())) continue;
            class_238 р = с.рамка();
            for (class_2338 p : class_2338.method_10094((int)class_3532.method_15357((double)р.field_1323), (int)class_3532.method_15357((double)р.field_1322), (int)class_3532.method_15357((double)р.field_1321), (int)(class_3532.method_15384((double)р.field_1320) - 1), (int)(class_3532.method_15384((double)р.field_1325) - 1), (int)(class_3532.method_15384((double)р.field_1324) - 1))) {
                class_2680 s = мир.method_8320(p);
                if (!(s.method_26204() instanceof class_2397) || ((Boolean)s.method_11654((class_2769)class_2397.field_11200)).booleanValue() || (Integer)s.method_11654((class_2769)class_2397.field_11199) < 7) continue;
                return true;
            }
        }
        return false;
    }

    static List<class_1542> лежит(class_3218 мир, Срубленное с) {
        return мир.method_8390(class_1542.class, с.рамка(), e -> e.method_5805() && Wood.упавшееСДерева(e.method_6983()) && !(e.method_24921() instanceof class_1657) && Роща.наЗемле(мир, e, с));
    }

    private static boolean наЗемле(class_3218 мир, class_1542 e, Срубленное с) {
        if (e.method_23318() > (double)с.низ().method_10264() + 1.5) {
            return false;
        }
        class_2338 под = class_2338.method_49637((double)e.method_23317(), (double)(e.method_23318() - 0.2), (double)e.method_23321());
        return !мир.method_8320(под).method_26164(class_3481.field_15503);
    }

    static boolean саженцыЛежат(class_3218 мир, Срубленное с) {
        return Роща.лежит(мир, с).stream().anyMatch(e -> e.method_6983().method_31573(class_3489.field_15528));
    }

    void собрал(List<Срубленное> какие) {
        for (Срубленное с : какие) {
            int i = this.срубленные.indexOf(с);
            if (i < 0) continue;
            if (с.заходов() == 0) {
                this.срубленные.set(i, new Срубленное(с.низ(), с.рамка(), с.когда(), с.вРоще(), 1));
                continue;
            }
            this.срубленные.remove(i);
        }
    }

    public boolean держит(long сейчас) {
        return сейчас < this.держитДо;
    }

    void держать(long сейчас) {
        this.держитДо = сейчас + 60L;
    }

    void отпустить() {
        this.держитДо = -4611686018427387904L;
    }

    boolean пораСажать(class_3218 мир, BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null || !Роща.можноИдти(мир, who)) {
            return false;
        }
        int есть = Роща.вСундуках(мир, дом) + Роща.вМешке(who);
        if (!(есть >= 10 || this.досадить && есть > 0)) {
            return false;
        }
        return this.место(мир, who) && !Роща.льёт(мир, this.середина()) && this.надо(мир) > 0;
    }

    boolean досадитьЕщё(class_3218 мир) {
        return this.досадить && this.угол != null && this.надо(мир) > 0;
    }

    boolean рядом(BoryaEntity who) {
        if (who.запасБлоков().уСвоегоДома(who)) {
            return true;
        }
        class_2338 ц = this.угол == null ? null : this.середина();
        return ц != null && Math.hypot(who.method_23317() - ((double)ц.method_10263() + 0.5), who.method_23321() - ((double)ц.method_10260() + 0.5)) <= 20.0;
    }

    static int клетокВМешке(BoryaEntity who) {
        int тёмных = Box.count(who.bag(), s -> s.method_31574(class_1802.field_17540));
        return Роща.вМешке(who) - тёмных + тёмных / 4;
    }

    static List<class_2338> сундуки(class_3218 мир, HomeMemory.Дом дом) {
        ArrayList<class_2338> все = new ArrayList<class_2338>();
        int cx = class_3532.method_15357((double)дом.x());
        int cz = class_3532.method_15357((double)дом.z());
        for (class_2338 p : class_2338.method_10094((int)(cx - 24), (int)(дом.низ() - 1), (int)(cz - 24), (int)(cx + 24), (int)(дом.верх() + 1), (int)(cz + 24))) {
            class_2680 s;
            if (!мир.method_8477(p) || !((s = мир.method_8320(p)).method_26204() instanceof class_2281) || Box.trapped((class_1937)мир, p) || !BoryaBed.вДоме(дом, p) || s.method_28498((class_2769)class_2281.field_10770) && s.method_11654((class_2769)class_2281.field_10770) == class_2745.field_12574 || Box.at((class_1937)мир, p) == null) continue;
            все.add(p.method_10062());
        }
        return все;
    }

    static boolean саженец(class_1799 s) {
        return !s.method_7960() && s.method_31573(class_3489.field_15528) && s.method_7909() instanceof class_1747;
    }

    static int вСундуках(class_3218 мир, HomeMemory.Дом дом) {
        int n = 0;
        for (class_2338 p : Роща.сундуки(мир, дом)) {
            n += Box.count(Box.at((class_1937)мир, p), Роща::саженец);
        }
        return n;
    }

    static int вМешке(BoryaEntity who) {
        return Box.count(who.bag(), Роща::саженец);
    }

    static boolean местоЕсть(class_1263 ящик) {
        if (ящик == null) {
            return false;
        }
        for (int i = 0; i < ящик.method_5439(); ++i) {
            class_1799 s = ящик.method_5438(i);
            if (!s.method_7960() && (!Роща.саженец(s) || s.method_7947() >= s.method_7914())) continue;
            return true;
        }
        return false;
    }

    static class_2338 сундукСМестом(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом) {
        class_2338 ближе = null;
        double даль = Double.MAX_VALUE;
        for (class_2338 p : Роща.сундуки(мир, дом)) {
            double d = who.method_5707(class_243.method_24953((class_2382)p));
            if (!(d < даль) || !Роща.местоЕсть(Box.at((class_1937)мир, p))) continue;
            ближе = p;
            даль = d;
        }
        return ближе;
    }

    static class_2338 сундукССаженцами(class_3218 мир, HomeMemory.Дом дом) {
        class_2338 лучше = null;
        int больше = 0;
        for (class_2338 p : Роща.сундуки(мир, дом)) {
            int n = Box.count(Box.at((class_1937)мир, p), Роща::саженец);
            if (n <= больше) continue;
            лучше = p;
            больше = n;
        }
        return лучше;
    }

    static int взять(BoryaEntity who, class_1263 ящик, int клеток) {
        int взял = 0;
        int осталось = клеток;
        for (int i = 0; i < ящик.method_5439() && осталось > 0; ++i) {
            int надо;
            class_1799 s = ящик.method_5438(i);
            if (!Роща.саженец(s)) continue;
            class_1792 что = s.method_7909();
            int n = надо = что == class_1802.field_17540 ? Math.min(s.method_7947() / 4, осталось) * 4 : Math.min(s.method_7947(), осталось);
            if (надо <= 0) continue;
            int n2 = Box.move(ящик, who.bag(), x -> x.method_31574(что), надо);
            взял += n2;
            осталось -= что == class_1802.field_17540 ? n2 / 4 : n2;
        }
        ящик.method_5431();
        who.bag().method_5431();
        return взял;
    }

    boolean место(class_3218 мир, BoryaEntity who) {
        long сейчас;
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null) {
            return false;
        }
        if (this.угол != null) {
            double от = ЗапасБлоков.отКраяДома(дом, (double)this.угол.method_10263() + 10.0, (double)this.угол.method_10260() + 10.0);
            if (от > 32.0 && от <= 104.0) {
                return true;
            }
            McFriend.LOGGER.info("Боря: роща — дом теперь в {} блоках от неё, ищу новое место", (Object)Math.round(от));
            this.угол = null;
            this.верх = null;
            this.сажал = false;
            this.досадить = false;
        }
        if ((сейчас = мир.method_8510()) - this.искалВ < 1200L) {
            return false;
        }
        this.искалВ = сейчас;
        return this.найти(мир, who, дом);
    }

    private boolean найти(class_3218 мир, BoryaEntity who, HomeMemory.Дом дом) {
        double minX = дом.x();
        double maxX = дом.x();
        double minZ = дом.z();
        double maxZ = дом.z();
        for (float x : дом.углыX()) {
            minX = Math.min(minX, (double)x);
            maxX = Math.max(maxX, (double)x);
        }
        for (float z : дом.углыZ()) {
            minZ = Math.min(minZ, (double)z);
            maxZ = Math.max(maxZ, (double)z);
        }
        ArrayList<double[]> кандидаты = new ArrayList<double[]>();
        for (int x = class_3532.method_15357((double)(minX - 64.0 - 20.0)); x <= class_3532.method_15384((double)(maxX + 64.0)); x += 4) {
            for (int z = class_3532.method_15357((double)(minZ - 64.0 - 20.0)); z <= class_3532.method_15384((double)(maxZ + 64.0)); z += 4) {
                double ц = ЗапасБлоков.отКраяДома(дом, (double)x + 10.0, (double)z + 10.0);
                if (ц > 64.0 || ЗапасБлоков.отКраяДома(дом, x, z) < 32.0 || ЗапасБлоков.отКраяДома(дом, x + 20, z) < 32.0 || ЗапасБлоков.отКраяДома(дом, x, z + 20) < 32.0 || ЗапасБлоков.отКраяДома(дом, x + 20, z + 20) < 32.0 || ЗапасБлоков.отКраяДома(дом, (double)x + 10.0, z) < 32.0 || ЗапасБлоков.отКраяДома(дом, (double)x + 10.0, z + 20) < 32.0 || ЗапасБлоков.отКраяДома(дом, x, (double)z + 10.0) < 32.0 || ЗапасБлоков.отКраяДома(дом, x + 20, (double)z + 10.0) < 32.0) continue;
                кандидаты.add(new double[]{x, z, ц});
            }
        }
        кандидаты.sort((a, b) -> Double.compare(a[2], b[2]));
        ЗапасБлоков.Яма яма = who.запасБлоков().место();
        int проверено = 0;
        for (double[] к : кандидаты) {
            int[] высоты;
            if (проверено++ >= 400) break;
            int x = (int)к[0];
            int z = (int)к[1];
            if (яма != null && яма.центр.method_10263() > x - 12 && яма.центр.method_10263() < x + 20 + 12 && яма.центр.method_10260() > z - 12 && яма.центр.method_10260() < z + 20 + 12 || (высоты = Роща.снять(мир, x, z)) == null) continue;
            this.угол = new class_2338(x, высоты[0], z);
            this.верх = высоты;
            this.сажал = false;
            McFriend.LOGGER.info("Боря: роща — место {} … {}, середина в {} блоках от края дома", new Object[]{this.угол.method_23854(), new class_2338(x + 20 - 1, высоты[высоты.length - 1], z + 20 - 1).method_23854(), Math.round(к[2])});
            return true;
        }
        McFriend.LOGGER.info("Боря: роща — места нет (кандидатов {}, проверил {})", (Object)кандидаты.size(), (Object)Math.min(проверено, кандидаты.size()));
        return false;
    }

    private static int[] снять(class_3218 мир, int x0, int z0) {
        for (int i = 0; i < 5; ++i) {
            for (int j = 0; j < 5; ++j) {
                if (Роща.столбГоден(мир, x0 + i * 4 + 1, z0 + j * 4 + 1)) continue;
                return null;
            }
        }
        int[] верх = new int[400];
        int плохих = 0;
        int низ = Integer.MAX_VALUE;
        int выс = Integer.MIN_VALUE;
        for (int dx = 0; dx < 20; ++dx) {
            for (int dz = 0; dz < 20; ++dz) {
                int y;
                int x = x0 + dx;
                int z = z0 + dz;
                if (!мир.method_8477(new class_2338(x, 0, z))) {
                    return null;
                }
                верх[dx * 20 + dz] = y = ЗапасБлоков.Яма.верхСтолба(мир, x, z);
                if (!Роща.столбГоден(мир, x, z)) {
                    if (++плохих <= 24) continue;
                    return null;
                }
                низ = Math.min(низ, y);
                выс = Math.max(выс, y);
            }
        }
        class_2338 ц = new class_2338(x0 + 10, (низ + выс) / 2, z0 + 10);
        if (Placed.of(мир).естьРядом(ц, 16)) {
            return null;
        }
        for (class_2338 p : class_2338.method_10094((int)(x0 - 4), (int)(низ - 1), (int)(z0 - 4), (int)(x0 + 20 + 3), (int)(выс + 1), (int)(z0 + 20 + 3))) {
            if (!мир.method_8320(p).method_27852(class_2246.field_10362)) continue;
            return null;
        }
        return верх;
    }

    private static boolean столбГоден(class_3218 мир, int x, int z) {
        if (!мир.method_8477(new class_2338(x, 0, z))) {
            return false;
        }
        class_2338 земля = new class_2338(x, ЗапасБлоков.Яма.верхСтолба(мир, x, z), z);
        if (!ЗапасБлоков.Яма.земля(мир.method_8320(земля))) {
            return false;
        }
        class_2338 над = земля.method_10084();
        return ЗапасБлоков.Яма.сверхуМожно(мир.method_8320(над)) && мир.method_8316(над).method_15769() && мир.method_8311(над.method_10084());
    }

    private int верх(int x, int z) {
        return this.верх[(x - this.угол.method_10263()) * 20 + z - this.угол.method_10260()];
    }

    class_2338 середина() {
        if (this.угол == null) {
            return null;
        }
        int x = this.угол.method_10263() + 10;
        int z = this.угол.method_10260() + 10;
        return new class_2338(x, this.верх(x, z) + 1, z);
    }

    Клетка клетка(class_3218 мир, int i, int j) {
        for (int dx = 0; dx < 4; ++dx) {
            for (int dz = 0; dz < 4; ++dz) {
                int z;
                int x = this.угол.method_10263() + i * 4 + dx;
                class_2338 над = new class_2338(x, this.верх(x, z = this.угол.method_10260() + j * 4 + dz) + 1, z);
                if (!мир.method_8477(над)) {
                    return Клетка.НЕЛЬЗЯ;
                }
                class_2680 s = мир.method_8320(над);
                if (!s.method_26164(class_3481.field_15462) && !s.method_27852(class_2246.field_37544) && !s.method_26164(class_3481.field_15475)) continue;
                return Клетка.ЗАНЯТО;
            }
        }
        return Клетка.ПУСТО;
    }

    int надо(class_3218 мир) {
        if (this.угол == null) {
            return 25;
        }
        int n = 0;
        for (int i = 0; i < 5; ++i) {
            for (int j = 0; j < 5; ++j) {
                if (this.клетка(мир, i, j) != Клетка.ПУСТО) continue;
                ++n;
            }
        }
        return n;
    }

    List<Лунка> план(class_3218 мир, BoryaEntity who, class_5819 случай) {
        ArrayList<Лунка> план = new ArrayList<Лунка>();
        if (this.угол == null) {
            return план;
        }
        ArrayList<int[]> свободные = new ArrayList<int[]>();
        for (int i = 0; i < 5; ++i) {
            for (int j = 0; j < 5; ++j) {
                if (this.клетка(мир, i, j) != Клетка.ПУСТО) continue;
                свободные.add(new int[]{i, j});
            }
        }
        Роща.перемешать(свободные, случай);
        ArrayList<class_1792> одиночки = new ArrayList<class_1792>();
        int тёмных = 0;
        class_1263 мешок = who.bag();
        for (int k = 0; k < мешок.method_5439(); ++k) {
            class_1799 s = мешок.method_5438(k);
            if (!Роща.саженец(s)) continue;
            if (s.method_31574(class_1802.field_17540)) {
                тёмных += s.method_7947();
                continue;
            }
            for (int c = 0; c < s.method_7947(); ++c) {
                одиночки.add(s.method_7909());
            }
        }
        Роща.перемешать(одиночки, случай);
        int квадратов = тёмных / 4;
        ArrayList<int[]> тёмныеКлетки = new ArrayList<int[]>();
        for (int[] к : свободные) {
            class_1792 что;
            class_2338 p;
            class_2338 p2;
            if (квадратов == 0 && одиночки.isEmpty()) break;
            if (квадратов > 0 && (одиночки.isEmpty() || случай.method_43048(квадратов + одиночки.size()) < квадратов) && !this.тёмныйРядом(мир, к[0], к[1], тёмныеКлетки) && (p2 = this.лунка(мир, к[0], к[1], true, class_2246.field_10160.method_9564(), случай)) != null) {
                план.add(new Лунка(List.of(p2, p2.method_10078(), p2.method_10072(), p2.method_10072().method_10078()), class_1802.field_17540));
                тёмныеКлетки.add(к);
                --квадратов;
                continue;
            }
            if (одиночки.isEmpty() || (p = this.лунка(мир, к[0], к[1], false, ((class_1747)(что = (class_1792)одиночки.get(одиночки.size() - 1))).method_7711().method_9564(), случай)) == null) continue;
            план.add(new Лунка(List.of(p), что));
            одиночки.remove(одиночки.size() - 1);
        }
        return план;
    }

    private boolean тёмныйРядом(class_3218 мир, int i, int j, List<int[]> вПлане) {
        for (int[] к : вПлане) {
            if (Math.abs(к[0] - i) > 1 || Math.abs(к[1] - j) > 1) continue;
            return true;
        }
        for (int di = -1; di <= 1; ++di) {
            for (int dj = -1; dj <= 1; ++dj) {
                int ci = i + di;
                int cj = j + dj;
                if (di == 0 && dj == 0 || ci < 0 || cj < 0 || ci >= 5 || cj >= 5) continue;
                for (int dx = 0; dx < 4; ++dx) {
                    for (int dz = 0; dz < 4; ++dz) {
                        int z;
                        int x = this.угол.method_10263() + ci * 4 + dx;
                        class_2680 s = мир.method_8320(new class_2338(x, this.верх(x, z = this.угол.method_10260() + cj * 4 + dz) + 1, z));
                        if (!s.method_27852(class_2246.field_10160) && !s.method_27852(class_2246.field_10010)) continue;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private class_2338 лунка(class_3218 мир, int i, int j, boolean квадрат, class_2680 саженец, class_5819 случай) {
        ArrayList<int[]> сдвиги = new ArrayList<int[]>(квадрат ? List.of(new int[]{0, 0}) : List.of(new int[]{0, 0}, new int[]{0, 1}, new int[]{1, 0}, new int[]{1, 1}));
        Роща.перемешать(сдвиги, случай);
        for (int[] с : сдвиги) {
            int z;
            int x = this.угол.method_10263() + i * 4 + с[0];
            class_2338 p = new class_2338(x, this.верх(x, z = this.угол.method_10260() + j * 4 + с[1]) + 1, z);
            if (!Роща.годно(мир, p, саженец)) continue;
            if (квадрат) {
                boolean все = true;
                for (class_2338 q : List.of(p.method_10078(), p.method_10072(), p.method_10072().method_10078())) {
                    if (this.верх(q.method_10263(), q.method_10260()) + 1 == p.method_10264() && Роща.годно(мир, q, саженец)) continue;
                    все = false;
                    break;
                }
                if (!все) continue;
            }
            return p;
        }
        return null;
    }

    static boolean годно(class_3218 мир, class_2338 p, class_2680 саженец) {
        return мир.method_8477(p) && ЗапасБлоков.Яма.сверхуМожно(мир.method_8320(p)) && мир.method_8316(p).method_15769() && саженец.method_26184((class_4538)мир, p) && мир.method_8320(p.method_10084()).method_26220((class_1922)мир, p.method_10084()).method_1110();
    }

    boolean посадить(class_3218 мир, BoryaEntity who, Лунка л) {
        class_2680 s = ((class_1747)л.что()).method_7711().method_9564();
        for (class_2338 p : л.где()) {
            if (Роща.годно(мир, p, s)) continue;
            return false;
        }
        if (Box.count(who.bag(), x -> x.method_31574(л.что())) < л.где().size()) {
            return false;
        }
        Toss.take(who.bag(), new class_1799((class_1935)л.что()), л.где().size());
        who.bag().method_5431();
        for (class_2338 p : л.где()) {
            мир.method_8652(p, s, 3);
            мир.method_43276((class_6880)class_5712.field_28164, p, class_5712.class_7397.method_43286((class_1297)who, (class_2680)s));
        }
        мир.method_8396(null, л.где().get(0), s.method_26231().method_10598(), class_3419.field_15245, 1.0f, 0.8f);
        who.method_6104(class_1268.field_5808);
        Gaze.глазами(who, class_243.method_24953((class_2382)((class_2382)л.где().get(0))));
        this.сажал = true;
        McFriend.LOGGER.info("Боря: роща — посадил {} в {}", (Object)class_7923.field_41178.method_10221((Object)л.что()).method_12832(), (Object)л.где().get(0).method_23854());
        return true;
    }

    private static <T> void перемешать(List<T> что, class_5819 случай) {
        for (int i = что.size() - 1; i > 0; --i) {
            int j = случай.method_43048(i + 1);
            T t = что.get(i);
            что.set(i, что.get(j));
            что.set(j, t);
        }
    }

    public void тик(BoryaEntity who) {
        int надо;
        class_3218 мир;
        block10: {
            block9: {
                class_1937 class_19372 = who.method_37908();
                if (!(class_19372 instanceof class_3218)) break block9;
                мир = (class_3218)class_19372;
                if (who.field_6012 % 5 == 0 && !Роща.выключена()) break block10;
            }
            return;
        }
        BoryaEntity.Подобрал п = who.подобрал();
        if (п == null || п == this.ответилНа) {
            return;
        }
        this.ответилНа = п;
        if (п.от() == null || !Роща.саженец(п.что())) {
            return;
        }
        HomeMemory.Дом дом = who.дом().дом();
        if (дом == null) {
            return;
        }
        int было = Роща.вМешке(who) - п.что().method_7947() + Роща.вСундуках(мир, дом);
        if (было < (надо = this.надо(мир))) {
            who.ответить(Lines.САЖЕНЦЫ_СПАСИБО, п.от(), this.метки());
        } else if (было >= надо + 64) {
            who.ответить(Lines.САЖЕНЦЫ_МНОГО, п.от(), this.метки());
        }
    }

    static boolean свободен(BoryaEntity who) {
        if (Роща.выключена() || who.ordered() || who.method_6113() || who.method_5799() || who.вОбмороке()) {
            return false;
        }
        Task дело = who.tasks().current();
        return дело == null || дело instanceof NothingToDo || дело instanceof HomeIdle;
    }

    static boolean можноИдти(class_3218 мир, BoryaEntity who) {
        return ЗапасБлоков.днём(мир) && !Sleep.тыЛёг(мир, who) && who.meters().value("энергия") >= 5.0;
    }

    static boolean пораБросить(class_3218 мир, BoryaEntity who) {
        return ЗапасБлоков.закат(мир) || Sleep.тыЛёг(мир, who) || who.meters().value("энергия") < 3.0;
    }

    static boolean льёт(class_3218 мир, class_2338 где) {
        return где != null && мир.method_8419() && мир.method_8520(где.method_10086(2));
    }

    static boolean тыРядом(BoryaEntity who) {
        class_1657 ты = who.method_37908().method_18460((class_1297)who, 16.0);
        return ты != null && !ты.method_7325();
    }

    public void сохранить(class_2487 tag) {
        if (this.угол != null && this.верх != null) {
            tag.method_10544("РощаУгол", this.угол.method_10063());
            tag.method_10539("РощаВерх", this.верх);
        }
        tag.method_10556("РощаСажал", this.сажал);
        tag.method_10556("РощаДосадить", this.досадить);
        class_2499 список = new class_2499();
        for (Срубленное с : this.срубленные) {
            class_2487 t = new class_2487();
            t.method_10544("Низ", с.низ().method_10063());
            t.method_10544("Когда", с.когда());
            t.method_10556("ВРоще", с.вРоще());
            t.method_10569("Заходов", с.заходов());
            class_238 р = с.рамка();
            t.method_10549("X0", р.field_1323);
            t.method_10549("Y0", р.field_1322);
            t.method_10549("Z0", р.field_1321);
            t.method_10549("X1", р.field_1320);
            t.method_10549("Y1", р.field_1325);
            t.method_10549("Z1", р.field_1324);
            список.add((Object)t);
        }
        tag.method_10566("РощаСрубленные", (class_2520)список);
    }

    public void прочитать(class_2487 tag, long сейчас) {
        int[] в;
        this.угол = null;
        this.верх = null;
        if (tag.method_10545("РощаУгол") && tag.method_10545("РощаВерх") && (в = tag.method_10561("РощаВерх")).length == 400) {
            this.угол = class_2338.method_10092((long)tag.method_10537("РощаУгол"));
            this.верх = в;
        }
        this.сажал = tag.method_10577("РощаСажал");
        this.досадить = tag.method_10577("РощаДосадить");
        this.срубленные.clear();
        class_2499 список = tag.method_10554("РощаСрубленные", 10);
        for (int i = 0; i < список.size(); ++i) {
            class_2487 t = список.method_10602(i);
            class_238 р = new class_238(t.method_10574("X0"), t.method_10574("Y0"), t.method_10574("Z0"), t.method_10574("X1"), t.method_10574("Y1"), t.method_10574("Z1"));
            this.срубленные.add(new Срубленное(class_2338.method_10092((long)t.method_10537("Низ")), р, Math.min(t.method_10537("Когда"), сейчас), t.method_10577("ВРоще"), t.method_10550("Заходов")));
        }
    }

    public void поставитьДляПроверки(class_3218 мир, class_2338 угол, boolean сажал) {
        int[] в = new int[400];
        for (int dx = 0; dx < 20; ++dx) {
            for (int dz = 0; dz < 20; ++dz) {
                в[dx * 20 + dz] = ЗапасБлоков.Яма.верхСтолба(мир, угол.method_10263() + dx, угол.method_10260() + dz);
            }
        }
        this.угол = new class_2338(угол.method_10263(), в[0], угол.method_10260());
        this.верх = в;
        this.сажал = сажал;
    }

    public void срубленоДляПроверки(class_3218 мир, class_2338 низ) {
        class_238 рамка = new class_238(низ).method_1012(0.0, 6.0, 0.0).method_1009(4.0, 3.0, 4.0);
        this.срубленные.add(new Срубленное(низ.method_10062(), рамка, мир.method_8510() - 1200L, this.вРоще(низ), 0));
    }

    public class_2338 клеткаДляПроверки(int i, int j) {
        if (this.угол == null) {
            return null;
        }
        int x = this.угол.method_10263() + i * 4;
        int z = this.угол.method_10260() + j * 4;
        return new class_2338(x, this.верх(x, z) + 1, z);
    }

    public class_2338 угол() {
        return this.угол;
    }

    public boolean найтиДляПроверки(class_3218 мир, BoryaEntity who) {
        this.искалВ = -4611686018427387904L;
        return this.место(мир, who);
    }

    public static int сторона() {
        return 20;
    }

    public String дляОтметки(class_3218 мир, BoryaEntity who) {
        HomeMemory.Дом дом = who.дом().дом();
        long искал = мир.method_8510() - this.искалВ;
        String поиск = this.угол != null ? "" : (this.искалВ <= -2305843009213693952L ? ", место ещё не искал" : ", места нет (искал " + искал / 20L + " с назад)");
        return this.кратко() + поиск + "; саженцев в сундуках дома " + String.valueOf(дом == null ? "— (дома нет)" : Integer.valueOf(Роща.вСундуках(мир, дом))) + ", с собой " + Роща.вМешке(who) + (Роща.выключена() ? "; роща выключена (стенд)" : "");
    }

    public String кратко() {
        return this.угол == null ? "рощи нет" : "роща " + this.угол.method_23854() + (this.сажал ? ", сажал" : ", ещё не сажал") + ", срубленных " + this.срубленные.size();
    }

    record Срубленное(class_2338 низ, class_238 рамка, long когда, boolean вРоще, int заходов) {
    }

    static enum Клетка {
        ПУСТО,
        ЗАНЯТО,
        НЕЛЬЗЯ;

    }

    record Лунка(List<class_2338> где, class_1792 что) {
    }
}

