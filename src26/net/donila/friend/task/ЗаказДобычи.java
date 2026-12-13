package net.donila.friend.task;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;

/** Заказ «добыть N блоков», который игрок даёт Боре через окно. */
public final class ЗаказДобычи {
    private boolean активен;
    private String блок = "";
    private int надо;
    private int добыто;
    private UUID хозяин;

    public boolean активен() {
        return this.активен;
    }

    public void начать(UUID хозяин, String блок, int надо) {
        this.активен = true;
        this.хозяин = хозяин;
        this.блок = блок;
        this.надо = Math.max(1, Math.min(128, надо));
        this.добыто = 0;
    }

    public void сбросить() {
        this.активен = false;
        this.блок = "";
        this.надо = 0;
        this.добыто = 0;
        this.хозяин = null;
    }

    public String блок() {
        return this.блок;
    }

    public int надо() {
        return this.надо;
    }

    public int добыто() {
        return this.добыто;
    }

    public UUID хозяин() {
        return this.хозяин;
    }

    public void добыл(int n) {
        this.добыто += n;
        if (this.добыто >= this.надо) {
            this.активен = false;
        }
    }

    public void save(CompoundTag nbt) {
        CompoundTag т = new CompoundTag();
        т.putBoolean("активен", this.активен);
        т.putString("блок", this.блок);
        т.putInt("надо", this.надо);
        т.putInt("добыто", this.добыто);
        if (this.хозяин != null) {
            т.store("хозяин", net.minecraft.core.UUIDUtil.CODEC, this.хозяин);
        }
        nbt.put("ЗаказДобычи", (net.minecraft.nbt.Tag)т);
    }

    public void load(CompoundTag nbt) {
        this.сбросить();
        if (!nbt.contains("ЗаказДобычи")) {
            return;
        }
        CompoundTag т = nbt.getCompoundOrEmpty("ЗаказДобычи");
        this.активен = т.getBooleanOr("активен", false);
        this.блок = т.getStringOr("блок", "");
        this.надо = т.getIntOr("надо", 0);
        this.добыто = т.getIntOr("добыто", 0);
        if (т.read("хозяин", net.minecraft.core.UUIDUtil.CODEC).isPresent()) {
            this.хозяин = т.read("хозяин", net.minecraft.core.UUIDUtil.CODEC).orElseThrow();
        }
    }
}
