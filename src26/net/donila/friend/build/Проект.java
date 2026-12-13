package net.donila.friend.build;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

/** Один заказ на постройку: что, где, откуда брать ресурсы и на каком шаге. */
public final class Проект {
    private final Чертёж.Вид вид;
    private final BlockPos место;
    private final BlockPos сундук;
    private final UUID хозяин;
    private int шаг;
    private boolean готов;

    public Проект(Чертёж.Вид вид, BlockPos место, BlockPos сундук, UUID хозяин) {
        this.вид = вид;
        this.место = место.immutable();
        this.сундук = сундук == null ? null : сундук.immutable();
        this.хозяин = хозяин;
    }

    public Чертёж.Вид вид() {
        return this.вид;
    }

    public BlockPos место() {
        return this.место;
    }

    public BlockPos сундук() {
        return this.сундук;
    }

    public UUID хозяин() {
        return this.хозяин;
    }

    public int шаг() {
        return this.шаг;
    }

    public void шаг(int n) {
        this.шаг = n;
    }

    public boolean готов() {
        return this.готов;
    }

    public void готов(boolean да) {
        this.готов = да;
    }

    public CompoundTag writeNbt() {
        CompoundTag nbt = new CompoundTag();
        nbt.putString("вид", this.вид.name());
        nbt.putInt("x", this.место.getX());
        nbt.putInt("y", this.место.getY());
        nbt.putInt("z", this.место.getZ());
        if (this.сундук != null) {
            nbt.putInt("sx", this.сундук.getX());
            nbt.putInt("sy", this.сундук.getY());
            nbt.putInt("sz", this.сундук.getZ());
        }
        if (this.хозяин != null) {
            nbt.putString("хозяин", this.хозяин.toString());
        }
        nbt.putInt("шаг", this.шаг);
        nbt.putBoolean("готов", this.готов);
        return nbt;
    }

    public static Проект readNbt(CompoundTag nbt) {
        Чертёж.Вид вид;
        try {
            вид = Чертёж.Вид.valueOf(nbt.getStringOr("вид", ""));
        }
        catch (RuntimeException fault) {
            return null;
        }
        BlockPos место = new BlockPos(nbt.getIntOr("x", 0), nbt.getIntOr("y", 0), nbt.getIntOr("z", 0));
        BlockPos сундук = nbt.contains("sx") ? new BlockPos(nbt.getIntOr("sx", 0), nbt.getIntOr("sy", 0), nbt.getIntOr("sz", 0)) : null;
        UUID хозяин = null;
        if (nbt.contains("хозяин")) {
            try {
                хозяин = UUID.fromString(nbt.getStringOr("хозяин", ""));
            }
            catch (IllegalArgumentException fault) {
                хозяин = null;
            }
        }
        Проект проект = new Проект(вид, место, сундук, хозяин);
        проект.шаг(nbt.getIntOr("шаг", 0));
        проект.готов(nbt.getBooleanOr("готов", false));
        return проект;
    }
}
