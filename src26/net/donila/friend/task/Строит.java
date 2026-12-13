package net.donila.friend.task;

import java.util.List;
import net.donila.friend.build.BuildSkills;
import net.donila.friend.build.Проект;
import net.donila.friend.build.Стройки;
import net.donila.friend.build.Чертёж;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Placed;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/** Боря строит фарму, дом или торговую зону из ресурсов, принесённых в сундук. */
public final class Строит implements Task {
    private long идтиДо = -1L;
    private long спросилВ = -4611686018427387904L;
    private long искалВ = -4611686018427387904L;
    private int trip = -1;
    private long следующая = -1L;
    private long проверкаВ = -1L;
    private int починок;
    private long искалСундукВ = -4611686018427387904L;
    private Item найденПредмет;
    private BlockPos найденГде;

    @Override
    public String name() {
        return "строит";
    }

    @Override
    public int rank() {
        // Выше Follow (10) и Поесть (11): иначе «иди за мной» и голод
        // перебивали /строй, и Боря начинал строить только после того, как
        // игрок подходил и бросал ему блоки. Голод ниже 2 всё равно
        // останавливает стройку через done().
        return 12;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Level Level = who.level();
        return who.стройки().первый() != null && Level instanceof ServerLevel
            && !who.isSleeping() && !who.вОбмороке() && !who.ordered();
    }

    @Override
    public void begin(BoryaEntity who) {
        who.строить(true);
        // Пока строим — не прокапываем поставленные блоки. Иначе Боря
        // прокладывал дорогу сквозь собственные брёвна и стены (issue #5).
        who.копатьЗаБлоками(true);
        this.trip = -1;
        this.идтиДо = -1L;
        this.проверкаВ = -1L;
        this.починок = 0;
        this.найденПредмет = null;
        this.найденГде = null;
    }

    @Override
    public void end(BoryaEntity who) {
        who.строить(false);
        who.копатьЗаБлоками(false);
        who.stop();
        this.trip = -1;
        this.проверкаВ = -1L;
        this.починок = 0;
        this.найденПредмет = null;
        this.найденГде = null;
    }

    @Override
    public boolean done(BoryaEntity who) {
        // Совсем голодный Боря бросает стройку и идёт есть; при сытости 3
        // и выше стройка важнее, как и просили в issue #5.
        return who.стройки().первый() == null || Поесть.сытость(who) < 2.0;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerLevel мир = (ServerLevel)who.level();
        Проект проект = who.стройки().первый();
        if (проект == null || !мир.hasChunk(проект.место().getX() >> 4, проект.место().getZ() >> 4)) {
            return;
        }
        Чертёж чертёж = Чертёж.of(проект.вид());
        List<Чертёж.Элемент> элементы = чертёж.элементы();
        long сейчас = мир.getGameTime();
        if (проект.шаг() >= элементы.size()) {
            // Перед «готово» проверяем, что стройка цела. Боря мог утоптать
            // грядку или сломать своё бревно, пока ходил вокруг: тогда шаг
            // откатывается на первый испорченный блок и он его возвращает.
            if (сейчас < this.проверкаВ) {
                return;
            }
            this.проверкаВ = сейчас + 20L;
            int сломан = this.первыйСломанный(мир, проект, элементы);
            if (сломан >= 0 && this.починок < 4) {
                ++this.починок;
                проект.шаг(сломан);
                return;
            }
            this.готово(who, мир, проект);
            return;
        }
        BlockPos центр = проект.место().above();
        Чертёж.Элемент э = элементы.get(проект.шаг());
        BlockPos где = проект.место().offset(э.смещение());
        // Ставим только то, до чего реально дотягивается рука (4.5 блока).
        // Раньше проверялось расстояние до центра стройки, поэтому Боря
        // «как в креативе» ставил блоки через шесть блоков от себя.
        if (!(who.distanceToSqr(Vec3.atCenterOf(где)) <= 20.25)) {
            if (this.trip < 0 || who.trip() != this.trip || сейчас > this.идтиДо) {
                who.WalkTo(где);
                this.trip = who.trip();
                this.идтиДо = сейчас + 600L;
            }
            return;
        }
        if (!(who.distanceToSqr(Vec3.atCenterOf(центр)) <= 36.0)) {
            if (this.trip < 0 || who.trip() != this.trip || сейчас > this.идтиДо) {
                who.WalkTo(центр);
                this.trip = who.trip();
                this.идтиДо = сейчас + 600L;
            }
            return;
        }
        if (сейчас < this.следующая) {
            return;
        }
        this.следующая = сейчас + (BuildSkills.скорость() ? 4L : 8L);
        // Сравниваем тип блока, а не точное состояние: у забора меняются
        // соединения, у пшеницы — возраст, у грядки — влажность. Иначе
        // готовые блоки считались бы «непоставленными».
        if (мир.getBlockState(где).getBlock() == э.состояние().getBlock()) {
            проект.шаг(проект.шаг() + 1);
            return;
        }
        Container ящик = this.ящикДля(мир, проект, э.ресурс());
        if (э.ресурс() != null && !this.естьРесурс(who, мир, проект, ящик, э.ресурс())) {
            return;
        }
        if (э.ресурс() != null) {
            if (!Строит.потратить(ящик, э.ресурс(), 1)) {
                Строит.потратить(who.bag(), э.ресурс(), 1);
            }
        }
        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
        мир.setBlock(где, э.состояние(), 3);
        мир.playSound(null, где, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.3f, 0.9f);
        Placed.of(мир).отметить(где);
        проект.шаг(проект.шаг() + 1);
    }

    /** Первый блок чертежа, который перестал совпадать с задуманным. */
    private int первыйСломанный(ServerLevel мир, Проект проект, List<Чертёж.Элемент> элементы) {
        for (int i = 0; i < элементы.size(); ++i) {
            Чертёж.Элемент э = элементы.get(i);
            BlockPos где = проект.место().offset(э.смещение());
            if (!мир.hasChunk(где.getX() >> 4, где.getZ() >> 4)) {
                continue;
            }
            if (мир.getBlockState(где).getBlock() != э.состояние().getBlock()) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Сундук для текущего блока: сначала тот, что запомнил /строй, потом
     * любой nearby сундук с нужным предметом. Раньше Боря смотрел только
     * в один сундук и говорил «пусто», хотя материалы лежали в соседнем.
     */
    private Container ящикДля(ServerLevel мир, Проект проект, Item item) {
        Container основной = проект.сундук() == null ? null : Строит.сундук(мир, проект.сундук());
        if (item == null || Строит.счёт(основной, item) > 0) {
            return основной;
        }
        if (this.найденГде != null && this.найденПредмет == item) {
            Container кэш = Строит.сундук(мир, this.найденГде);
            if (Строит.счёт(кэш, item) > 0) {
                return кэш;
            }
        }
        long сейчас = мир.getGameTime();
        if (сейчас - this.искалСундукВ < 20L) {
            return основной;
        }
        this.искалСундукВ = сейчас;
        int даль = BuildSkills.склад() ? 32 : 20;
        BlockPos где = Строит.гдеЕсть(мир, проект.место(), даль, item);
        if (где != null) {
            this.найденГде = где;
            this.найденПредмет = item;
            return Строит.сундук(мир, где);
        }
        return основной;
    }

    private void готово(BoryaEntity who, ServerLevel мир, Проект проект) {
        проект.готов(true);
        if (проект.вид() == Чертёж.Вид.ТОРГ && BuildSkills.есть("diamond_block")) {
            net.minecraft.world.entity.npc.villager.Villager житель = net.minecraft.world.entity.EntityTypes.VILLAGER.create(мир, net.donila.friend.entity.EntityCreation.DIRECT_REQUEST);
            if (житель != null) {
                житель.snapTo(Vec3.atCenterOf(проект.место().above()));
                мир.addFreshEntity(житель);
            }
        }
        who.стройки().убрать(проект);
        BranchPoints.заработать(who, BuildSkills.ВЕТКА, 1);
        Remark.сказать(who, Lines.СТРОЙ_ГОТОВО, null);
        who.stop();
        this.trip = -1;
        this.проверкаВ = -1L;
        this.починок = 0;
        this.найденПредмет = null;
        this.найденГде = null;
    }

    private static Container сундук(ServerLevel мир, BlockPos где) {
        return net.donila.friend.box.Box.at(мир, где);
    }

    private boolean естьРесурс(BoryaEntity who, ServerLevel мир, Проект проект, Container ящик, Item item) {
        if (Строит.счёт(ящик, item) > 0 || Строит.счёт(who.bag(), item) > 0) {
            return true;
        }
        if (!BuildSkills.сам()) {
            if (мир.getGameTime() - this.спросилВ > 600L) {
                this.спросилВ = мир.getGameTime();
                Remark.сказать(who, Lines.СТРОЙ_ДАЙ, null);
            }
            return false;
        }
        if (мир.getGameTime() - this.искалВ < 20L) {
            return false;
        }
        this.искалВ = мир.getGameTime();
        return this.добыть(who, мир, проект, item);
    }

    private boolean добыть(BoryaEntity who, ServerLevel мир, Проект проект, Item item) {
        if (item == Items.OAK_PLANKS && Строит.счёт(who.bag(), Items.OAK_LOG) > 0) {
            Строит.потратить(who.bag(), Items.OAK_LOG, 1);
            Строит.вМешок(who, new ItemStack(Items.OAK_PLANKS, 4));
            return true;
        }
        Block блок = Строит.блокДля(item);
        if (блок != null) {
            BlockPos центр = who.blockPosition();
            Placed отметки = Placed.of(мир);
            for (int dx = -8; dx <= 8; ++dx) {
                for (int dy = -4; dy <= 4; ++dy) {
                    for (int dz = -8; dz <= 8; ++dz) {
                        BlockPos где = центр.offset(dx, dy, dz);
                        if (!мир.hasChunk(где.getX() >> 4, где.getZ() >> 4)) {
                            continue;
                        }
                        if (мир.getBlockState(где).getBlock() != блок || отметки.есть(где)) {
                            continue;
                        }
                        who.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, false);
                        мир.destroyBlock(где, false, null, 512);
                        Строит.вМешок(who, new ItemStack(item, 1));
                        return true;
                    }
                }
            }
        }
        int даль = BuildSkills.склад() ? 32 : 20;
        BlockPos где = Строит.гдеЕсть(мир, проект.место(), даль, item);
        if (где == null) {
            return false;
        }
        Container ящик = Строит.сундук(мир, где);
        if (ящик == null || !Строит.потратить(ящик, item, 1)) {
            return false;
        }
        Строит.вМешок(who, new ItemStack(item, 1));
        return true;
    }

    /**
     * Ищет ближайший загруженный сундук/бочку с нужным предметом. Раньше
     * здесь перебирались все 30 тысяч клеток вокруг стройки и на каждой
     * звался Box.at (2-3 чтения блока). Теперь идём по готовому списку
     * блок-сущностей загруженных кусков — их в разы меньше.
     */
    private static BlockPos гдеЕсть(ServerLevel мир, BlockPos центр, int радиус, Item item) {
        int кусков = (радиус >> 4) + 1;
        int cx = центр.getX() >> 4;
        int cz = центр.getZ() >> 4;
        BlockPos лучшее = null;
        double ближе = Double.MAX_VALUE;
        for (int x = cx - кусков; x <= cx + кусков; ++x) {
            for (int z = cz - кусков; z <= cz + кусков; ++z) {
                LevelChunk кусок = мир.getChunkSource().getChunkNow(x, z);
                if (кусок == null) {
                    continue;
                }
                for (BlockPos где : кусок.getBlockEntities().keySet()) {
                    if (Math.abs(где.getX() - центр.getX()) > радиус
                        || Math.abs(где.getZ() - центр.getZ()) > радиус
                        || Math.abs(где.getY() - центр.getY()) > 6) {
                        continue;
                    }
                    Block блок = мир.getBlockState(где).getBlock();
                    if (!(блок instanceof ChestBlock) && !(блок instanceof BarrelBlock)) {
                        continue;
                    }
                    Container ящик = Строит.сундук(мир, где);
                    if (ящик == null || Строит.счёт(ящик, item) <= 0) {
                        continue;
                    }
                    double d = где.distSqr(центр);
                    if (d < ближе) {
                        ближе = d;
                        лучшее = где;
                    }
                }
            }
        }
        return лучшее;
    }

    private static void вМешок(BoryaEntity who, ItemStack stack) {
        Container bag = who.bag();
        if (bag instanceof SimpleContainer простой) {
            простой.addItem(stack);
        }
    }

    private static Block блокДля(Item item) {
        if (item == Items.DIRT) return Blocks.DIRT;
        if (item == Items.COBBLESTONE) return Blocks.COBBLESTONE;
        if (item == Items.OAK_LOG) return Blocks.OAK_LOG;
        if (item == Items.WHEAT_SEEDS) return Blocks.SHORT_GRASS;
        return null;
    }

    private static int счёт(Container инв, Item item) {
        return net.donila.friend.box.Box.count(инв, с -> с.getItem() == item);
    }

    private static boolean потратить(Container инв, Item item, int сколько) {
        if (инв == null || сколько <= 0) {
            return false;
        }
        int осталось = сколько;
        for (int i = 0; i < инв.getContainerSize(); ++i) {
            ItemStack стек = инв.getItem(i);
            if (стек.isEmpty() || стек.getItem() != item) {
                continue;
            }
            boolean вода = стек.getItem() == Items.WATER_BUCKET;
            int взять = Math.min(стек.getCount(), осталось);
            стек.shrink(взять);
            осталось -= взять;
            if (вода) {
                // Ведро после полива не исчезает: возвращаем пустое в тот же
                // сундук/мешок. Иначе игрок платил семью вёдрами за ферму.
                if (стек.isEmpty()) {
                    инв.setItem(i, new ItemStack(Items.BUCKET));
                } else {
                    Строит.вернутьПустоеВедро(инв);
                }
            }
            if (осталось <= 0) {
                инв.setChanged();
                return true;
            }
        }
        return false;
    }

    private static void вернутьПустоеВедро(Container инв) {
        for (int i = 0; i < инв.getContainerSize(); ++i) {
            ItemStack стек = инв.getItem(i);
            if (!стек.isEmpty() && стек.getItem() == Items.BUCKET && стек.getCount() < стек.getMaxStackSize()) {
                стек.grow(1);
                инв.setChanged();
                return;
            }
        }
        for (int i = 0; i < инв.getContainerSize(); ++i) {
            if (инв.getItem(i).isEmpty()) {
                инв.setItem(i, new ItemStack(Items.BUCKET));
                инв.setChanged();
                return;
            }
        }
    }
}
