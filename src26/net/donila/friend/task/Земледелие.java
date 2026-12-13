package net.donila.friend.task;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.skills.BranchPoints;
import net.donila.friend.skills.BranchPerks;
import net.donila.friend.skills.SkillTiers;
import net.donila.friend.talk.Lines;
import net.donila.friend.talk.Remark;
import net.donila.friend.task.Task;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Боря помогает на грядках: убирает спелые культуры и подсаживает семена. */
public final class Земледелие implements Task {
    static final int RANK = 2;
    private long следующая;
    private int начал;
    private int сделано;

    @Override
    public String name() {
        return "помогает на грядках";
    }

    @Override
    public int rank() {
        return RANK;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        Level Level = who.level();
        if (!(Level instanceof ServerLevel) || who.isSleeping() || who.вОбмороке()) {
            return false;
        }
        if (Level.getGameTime() < this.следующая) {
            return false;
        }
        Player ты = Level.getNearestPlayer((Entity)who, this.дальность());
        ServerLevel мир = (ServerLevel)Level;
        BlockPos центр;
        if (ты != null && !ты.isSpectator()) {
            центр = ты.blockPosition();
        } else if (who.дружит() && who.уДома()) {
            // При хорошем отношении Боря ухаживает за огородом и без тебя.
            центр = who.blockPosition();
        } else {
            return false;
        }
        // Раньше задача бралась только если уже была спелая культура —
        // посадить семена на пустую грядку Боря никогда не начинал.
        if (this.найти(мир, центр, true) != null) {
            return true;
        }
        return this.семена(who) >= 0 && this.найти(мир, центр, false) != null;
    }

    private static int уровень() {
        return Math.max(1, SkillTiers.ступень("garden"));
    }

    private static double дальность() {
        return 8.0 + (double)уровень() * 2.0;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.начал = who.tickCount;
        this.сделано = 0;
    }

    @Override
    public void tick(BoryaEntity who) {
        ServerLevel мир = (ServerLevel)who.level();
        Player ты = мир.getNearestPlayer((Entity)who, this.дальность());
        BlockPos центр = ты != null && !ты.isSpectator() ? ты.blockPosition() : who.blockPosition();
        BlockPos цель = this.найти(мир, центр, true);
        if (цель == null) {
            цель = this.найти(мир, центр, false);
        }
        if (цель == null) {
            return;
        }
        BlockState state = мир.getBlockState(цель);
        boolean убрал = false;
        if (state.getBlock() instanceof CropBlock && ((CropBlock)state.getBlock()).isMaxAge(state)) {
            мир.destroyBlock(цель, true, who, 0);
            убрал = true;
        } else {
            BlockPos над = цель.above();
            if (мир.getBlockState(над).isAir()) {
                int слот = this.семена(who);
                if (слот >= 0) {
                    ItemStack семена = who.bag().getItem(слот);
                    Block культура = this.культура(семена);
                    if (культура != null) {
                        мир.setBlock(над, культура.defaultBlockState().setValue(CropBlock.AGE, 0), 3);
                        // Прокачка «Садовничество»: с 4-й ступени Боря иногда
                        // сажает семечко, не расходуя его (удача Бори).
                        int ур = уровень();
                        boolean неТратит = BranchPerks.есть("garden", "netherite_hoe") && мир.getRandom().nextFloat() < 0.25f;
                        if (!неТратит && (ур < 4 || мир.getRandom().nextFloat() >= 0.15f * (ур - 3))) {
                            who.bag().removeItem(слот, 1);
                        }
                        убрал = true;
                    }
                }
            }
        }
        if (убрал) {
            ++this.сделано;
            if (this.сделано % 2 == 0) {
                BranchPoints.заработать(who, "garden", 1);
            }
            Remark.сказать(who, Lines.ЗЕМЛЕДЕЛИЕ, this);
            McFriend.LOGGER.info("Боря: грядки — {} в {}", убрал ? "убрал урожай/посадил" : "ничего", цель.toShortString());
        }
        long пауза = Math.max(30L, 80L - (long)уровень() * 10L);
        int этап = Math.max(1, SkillTiers.ступень("garden"));
        пауза = (long)((double)пауза * (1.0 - 0.2 * (этап - 1)));
        if (BranchPerks.есть("garden", "diamond_hoe")) {
            пауза = (long)((double)пауза * 0.8);
        }
        this.следующая = мир.getGameTime() + пауза;
    }

    private BlockPos найти(ServerLevel мир, BlockPos ноги, boolean спелые) {
        BlockPos.MutableBlockPos к = new BlockPos.MutableBlockPos();
        int р = 5 + уровень();
        for (int dx = -р; dx <= р; ++dx) {
            for (int dz = -р; dz <= р; ++dz) {
                for (int dy = -3; dy <= 1; ++dy) {
                    к.set(ноги.getX() + dx, ноги.getY() + dy, ноги.getZ() + dz);
                    BlockState state = мир.getBlockState((BlockPos)к);
                    if (!(state.getBlock() instanceof FarmlandBlock)) {
                        continue;
                    }
                    BlockState сверху = мир.getBlockState(к.above());
                    boolean годится = спелые ? сверху.getBlock() instanceof CropBlock && ((CropBlock)сверху.getBlock()).isMaxAge(сверху) : сверху.isAir();
                    if (годится) {
                        // Для сбора возвращаем позицию культуры, а не грядки:
                        // раньше tick() проверял CropBlock на FarmlandBlock и
                        // урожай не собирался никогда.
                        return (спелые ? к.above() : к).immutable();
                    }
                }
            }
        }
        return null;
    }

    private int семена(BoryaEntity who) {
        for (int i = 0; i < who.bag().getContainerSize(); ++i) {
            if (this.культура(who.bag().getItem(i)) != null) {
                return i;
            }
        }
        return -1;
    }

    private Block культура(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        String путь = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        String имя = switch (путь) {
            case "wheat_seeds" -> "wheat";
            case "carrot" -> "carrots";
            case "potato" -> "potatoes";
            case "beetroot_seeds" -> "beetroots";
            case "melon_seeds" -> "melon_stem";
            case "pumpkin_seeds" -> "pumpkin_stem";
            case "torchflower_seeds" -> "torchflower_crop";
            case "pitcher_pod" -> "pitcher_crop";
            default -> null;
        };
        return имя == null ? null : BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(имя));
    }

    @Override
    public void end(BoryaEntity who) {
    }

    @Override
    public boolean done(BoryaEntity who) {
        // Раньше хватало одного действия: Боря собрал одну грядку и бросил.
        // Чем выше садовничество, тем больше грядок за один заход.
        return this.сделано >= 3 + уровень() || who.tickCount - this.начал > 1200;
    }
}
