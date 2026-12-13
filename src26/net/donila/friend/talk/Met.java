/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.talk;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.Identifier;

public final class Met {
    private final Map<Identifier, Integer> сколько = new LinkedHashMap<Identifier, Integer>();
    private final Set<String> сказаноРаз = new HashSet<String>();
    private final Map<Identifier, Set<String>> колода = new LinkedHashMap<Identifier, Set<String>>();
    private final Map<Identifier, String> прошлая = new LinkedHashMap<Identifier, String>();
    private boolean молчит;

    public Set<String> колода(Identifier вид) {
        return this.колода.computeIfAbsent(вид, любой -> new HashSet());
    }

    public String прошлая(Identifier вид) {
        return this.прошлая.get(вид);
    }

    public void молчит(boolean да) {
        this.молчит = да;
    }

    public void прошлая(Identifier вид, String текст) {
        if (this.молчит) {
            return;
        }
        this.прошлая.put(вид, текст);
    }

    public int встреч(Identifier вид) {
        return this.сколько.getOrDefault(вид, 0);
    }

    public void встретил(Identifier вид) {
        if (this.молчит) {
            return;
        }
        this.сколько.merge(вид, 1, Integer::sum);
    }

    public boolean сказанаРаз(Identifier вид, String текст) {
        return this.сказаноРаз.contains(Met.ключ(вид, текст));
    }

    public void сказалРаз(Identifier вид, String текст) {
        if (this.молчит) {
            return;
        }
        this.сказаноРаз.add(Met.ключ(вид, текст));
    }

    public void забыть(Identifier вид) {
        this.сколько.remove(вид);
        this.сказаноРаз.removeIf(к -> к.startsWith(String.valueOf(вид) + "|"));
        this.колода.remove(вид);
        this.прошлая.remove(вид);
    }

    public Map<Identifier, Integer> снимок() {
        return new LinkedHashMap<Identifier, Integer>(this.сколько);
    }

    private static String ключ(Identifier вид, String текст) {
        return String.valueOf(вид) + "|" + текст;
    }

    public void save(CompoundTag tag) {
        CompoundTag встречи = new CompoundTag();
        for (Map.Entry<Identifier, Integer> entry : this.сколько.entrySet()) {
            встречи.putInt(entry.getKey().toString(), entry.getValue().intValue());
        }
        ListTag раз = new ListTag();
        for (String string : this.сказаноРаз) {
            раз.add(StringTag.valueOf((String)string));
        }
        CompoundTag CompoundTag = new CompoundTag();
        for (Map.Entry<Identifier, Set<String>> entry : this.колода.entrySet()) {
            ListTag ListTag = new ListTag();
            for (String текст : entry.getValue()) {
                ListTag.add(StringTag.valueOf((String)текст));
            }
            CompoundTag.put(entry.getKey().toString(), (Tag)ListTag);
        }
        CompoundTag nbtCompound2 = new CompoundTag();
        for (Map.Entry<Identifier, String> entry : this.прошлая.entrySet()) {
            nbtCompound2.putString(entry.getKey().toString(), entry.getValue());
        }
        CompoundTag nbtCompound3 = new CompoundTag();
        nbtCompound3.put("сколько", (Tag)встречи);
        nbtCompound3.put("один раз", (Tag)раз);
        nbtCompound3.put("колода", (Tag)CompoundTag);
        nbtCompound3.put("прошлая", (Tag)nbtCompound2);
        tag.put("Встречи", (Tag)nbtCompound3);
    }

    public void load(CompoundTag tag) {
        this.сколько.clear();
        this.сказаноРаз.clear();
        this.колода.clear();
        this.прошлая.clear();
        if (!tag.contains("Встречи")) {
            return;
        }
        CompoundTag всё = tag.getCompoundOrEmpty("Встречи");
        CompoundTag встречи = всё.getCompoundOrEmpty("сколько");
        for (String вид : встречи.keySet()) {
            Identifier кто = Identifier.tryParse((String)вид);
            if (кто == null) continue;
            this.сколько.put(кто, встречи.getIntOr(вид, 0));
        }
        ListTag раз = всё.getListOrEmpty("один раз");
        for (int i = 0; i < раз.size(); ++i) {
            this.сказаноРаз.add(раз.getStringOr(i, ""));
        }
        CompoundTag колоды = всё.getCompoundOrEmpty("колода");
        for (String вид : колоды.keySet()) {
            Identifier кто = Identifier.tryParse((String)вид);
            if (кто == null) continue;
            ListTag сказано = колоды.getListOrEmpty(вид);
            for (int i = 0; i < сказано.size(); ++i) {
                this.колода(кто).add(сказано.getStringOr(i, ""));
            }
        }
        CompoundTag последние = всё.getCompoundOrEmpty("прошлая");
        for (String вид : последние.keySet()) {
            Identifier кто = Identifier.tryParse((String)вид);
            if (кто == null) continue;
            this.прошлая.put(кто, последние.getStringOr(вид, ""));
        }
    }
}

