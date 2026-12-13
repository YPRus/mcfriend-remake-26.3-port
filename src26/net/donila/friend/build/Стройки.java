package net.donila.friend.build;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;

/** Активные заказы Бори. Хранятся в NBT сущности, как шахта и роща. */
public final class Стройки {
    private final List<Проект> проекты = new ArrayList<Проект>();

    public List<Проект> все() {
        return this.проекты;
    }

    public Проект первый() {
        for (Проект п : this.проекты) {
            if (!п.готов()) {
                return п;
            }
        }
        return null;
    }

    public void заказать(Проект проект) {
        this.проекты.add(проект);
    }

    public void убрать(Проект проект) {
        this.проекты.remove(проект);
    }

    public void clear() {
        this.проекты.clear();
    }

    public void save(CompoundTag nbt) {
        ListTag list = new ListTag();
        for (Проект п : this.проекты) {
            list.add((Tag)п.writeNbt());
        }
        nbt.put("Стройки", (Tag)list);
    }

    public void load(CompoundTag nbt) {
        this.проекты.clear();
        if (!nbt.contains("Стройки")) {
            return;
        }
        ListTag list = nbt.getListOrEmpty("Стройки");
        for (int i = 0; i < list.size(); ++i) {
            Проект п = Проект.readNbt(list.getCompoundOrEmpty(i));
            if (п != null) {
                this.проекты.add(п);
            }
        }
    }
}
