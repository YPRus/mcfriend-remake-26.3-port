package net.donila.friend.task;

import java.util.HashMap;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.box.Box;
import net.donila.friend.diary.Where;
import net.donila.friend.drop.Toss;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.home.Structures;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/**
 * По просьбе через колесо Боря обыскивает ближайший сундук в данже и несёт
 * найденное игроку. Свои вещи из мешка не отдаёт — только то, что взял из ящика.
 */
public final class ЛутаетДанж implements Task {
    static final int RANK = 13;
    private BlockPos сундук;
    private final Map<Item, Integer> взятое = new HashMap<Item, Integer>();
    private Player кому;
    private int конец;
    private boolean сказал;

    @Override
    public String name() {
        return "обыскивает данж";
    }

    @Override
    public int rank() {
        return RANK;
    }

    private static boolean вДанже(ServerLevel мир, BlockPos где) {
        return Where.вШахте(мир, где) || Structures.какая(мир, где) != null;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        if (!who.лутатьДанж() || who.isSleeping() || who.вОбмороке() || who.злится()) {
            return false;
        }
        Level Level = who.level();
        if (!(Level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel мир = (ServerLevel)Level;
        Player ты = мир.getNearestPlayer((net.minecraft.world.entity.Entity)who, 24.0);
        return ты != null && !ты.isSpectator() && вДанже(мир, ты.blockPosition());
    }

    @Override
    public void begin(BoryaEntity who) {
        this.сундук = null;
        this.взятое.clear();
        this.конец = who.tickCount + 2400;
        this.сказал = false;
        ServerLevel мир = (ServerLevel)who.level();
        this.кому = мир.getNearestPlayer((net.minecraft.world.entity.Entity)who, 24.0);
        this.сундук = this.найтиСундук(мир, this.кому == null ? who.blockPosition() : this.кому.blockPosition());
        if (this.сундук == null) {
            this.конец = who.tickCount;
        }
    }

    private BlockPos найтиСундук(ServerLevel мир, BlockPos центр) {
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        for (int dx = -10; dx <= 10; ++dx) {
            for (int dz = -10; dz <= 10; ++dz) {
                for (int dy = -4; dy <= 3; ++dy) {
                    к.set(центр.getX() + dx, центр.getY() + dy, центр.getZ() + dz);
                    BlockState s = мир.getBlockState((BlockPos)к);
                    if (s.getBlock() instanceof ChestBlock && Box.at((Level)мир, (BlockPos)к) != null) {
                        return к.immutable();
                    }
                }
            }
        }
        return null;
    }

    private static Map<Item, Integer> содержимое(Container инв) {
        HashMap<Item, Integer> карта = new HashMap<Item, Integer>();
        for (int i = 0; i < инв.getContainerSize(); ++i) {
            ItemStack s = инв.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            карта.merge(s.getItem(), Integer.valueOf(s.getCount()), Integer::sum);
        }
        return карта;
    }

    @Override
    public void tick(BoryaEntity who) {
        if (!this.сказал) {
            this.сказал = Remark.сказать(who, Lines.ДАНЖ_ЛУТ, this);
        }
        ServerLevel мир = (ServerLevel)who.level();
        if (this.взятое.isEmpty()) {
            if (this.сундук == null) {
                return;
            }
            if (who.distanceToSqr(Vec3.atCenterOf(this.сундук)) > 16.0) {
                who.WalkTo(this.сундук);
                return;
            }
            Container ящик = Box.at((Level)мир, this.сундук);
            if (ящик == null) {
                return;
            }
            Map<Item, Integer> до = ЛутаетДанж.содержимое(who.bag());
            Box.open((Level)мир, this.сундук);
            Box.move(ящик, who.bag(), s -> !s.isEmpty(), 16);
            Box.close((Level)мир, this.сундук);
            Map<Item, Integer> после = ЛутаетДанж.содержимое(who.bag());
            for (Map.Entry<Item, Integer> e : после.entrySet()) {
                int прибавилось = e.getValue().intValue() - до.getOrDefault(e.getKey(), Integer.valueOf(0)).intValue();
                if (прибавилось > 0) {
                    this.взятое.put(e.getKey(), Integer.valueOf(прибавилось));
                }
            }
            if (this.взятое.isEmpty()) {
                this.сундук = null;
            }
            return;
        }
        if (this.кому == null || !this.кому.isAlive()) {
            return;
        }
        if (who.distanceToSqr(this.кому) > 16.0) {
            who.WalkTo(this.кому.blockPosition());
            return;
        }
        for (Map.Entry<Item, Integer> e : this.взятое.entrySet()) {
            ItemStack снято = Toss.take(who.bag(), new ItemStack(e.getKey()), e.getValue().intValue());
            if (!снято.isEmpty()) {
                Toss.подНоги(who, снято, this.кому.getEyePosition());
            }
        }
        who.уважить(0.5f);
        McFriend.LOGGER.info("Боря: принёс лут из данжа — {} видов", this.взятое.size());
        who.закончитьЛутать();
    }

    @Override
    public boolean done(BoryaEntity who) {
        return !who.лутатьДанж() || who.tickCount >= this.конец || who.isSleeping() || who.вОбмороке();
    }

    @Override
    public void end(BoryaEntity who) {
        who.stop();
        who.закончитьЛутать();
    }
}
