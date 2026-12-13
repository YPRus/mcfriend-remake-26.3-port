/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.place;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.resources.Identifier;
import net.donila.friend.data.SavedDataSupport;

public final class Book
extends SavedData {
    private static final String FILE = "mcfriend_места";
    private static final SavedDataType<Book> FACTORY = new SavedDataType<>(Identifier.withDefaultNamespace(FILE), Book::new,
        SavedDataSupport.codec(Book::read, book -> book.writeNbt(new CompoundTag())), DataFixTypes.SAVED_DATA_MAP_DATA);
    public static final long FRESH = 6000L;
    public static final int LIMIT = 2000;
    private final Map<BlockPos, Note> notes = new HashMap<BlockPos, Note>();
    private long tidied = Long.MIN_VALUE;
    private static final long TIDY_EVERY = 20L;

    public static Book of(ServerLevel level) {
        return SavedDataSupport.getOrCreate(level, FACTORY, FILE, Book::read);
    }

    private static Book read(CompoundTag tag) {
        Book book = new Book();
        book.load(tag);
        return book;
    }

    public CompoundTag writeNbt(CompoundTag nbt) {
        this.save(nbt);
        return nbt;
    }

    public void own(BlockPos where, Whose whose) {
        if (whose == Whose.UNKNOWN) {
            Note note = this.notes.get(where);
            if (note != null) {
                note.whose = Whose.UNKNOWN;
                if (note.empty()) {
                    this.notes.remove(where);
                }
            }
            return;
        }
        this.at((BlockPos)where).whose = whose;
        this.setDirty();
    }

    public BlockPos nearestOwn(BlockPos from, double radius, Predicate<BlockPos> fits) {
        BlockPos best = null;
        double closest = radius * radius;
        for (Map.Entry<BlockPos, Note> one : this.notes.entrySet()) {
            double away;
            if (one.getValue().whose != Whose.OWN || (away = one.getKey().distSqr((Vec3i)from)) > closest || fits != null && !fits.test(one.getKey())) continue;
            closest = away;
            best = one.getKey();
        }
        return best;
    }

    public Whose whose(BlockPos where) {
        Note note = this.notes.get(where);
        return note == null ? Whose.UNKNOWN : note.whose;
    }

    public void looked(BlockPos where, Set<String> found, long now) {
        Note note = this.at(where);
        note.lookedAt = now;
        note.found = found == null || found.isEmpty() ? Set.of() : Set.copyOf(found);
        this.maybeTidy(now);
    }

    public long since(BlockPos where, long now) {
        Note note = this.notes.get(where);
        if (note == null || note.lookedAt < 0L || now - note.lookedAt > 6000L) {
            return -1L;
        }
        return now - note.lookedAt;
    }

    public boolean found(BlockPos where, String mark, long now) {
        if (this.since(where, now) < 0L) {
            return false;
        }
        return this.notes.get(where).found.contains(mark);
    }

    public BlockPos nearest(BlockPos from, String mark, long now) {
        BlockPos best = null;
        double closest = Double.MAX_VALUE;
        for (Map.Entry<BlockPos, Note> one : this.notes.entrySet()) {
            double away;
            if (!one.getValue().found.contains(mark) || this.since(one.getKey(), now) < 0L || !((away = one.getKey().distSqr((Vec3i)from)) < closest)) continue;
            closest = away;
            best = one.getKey();
        }
        return best;
    }

    private void maybeTidy(long now) {
        if (this.notes.size() > 2000 || now - this.tidied >= 20L) {
            this.tidy(now);
        }
    }

    public void tidy(long now) {
        this.tidied = now;
        Iterator<Map.Entry<BlockPos, Note>> walk = this.notes.entrySet().iterator();
        int shortOnes = 0;
        while (walk.hasNext()) {
            Note note = walk.next().getValue();
            if (note.lookedAt >= 0L && now - note.lookedAt > 6000L) {
                note.lookedAt = -1L;
                note.found = Set.of();
            }
            if (note.empty()) {
                walk.remove();
                continue;
            }
            if (note.lookedAt < 0L) continue;
            ++shortOnes;
        }
        if (shortOnes <= 2000) {
            return;
        }
        this.notes.entrySet().stream().filter(one -> ((Note)one.getValue()).lookedAt >= 0L).sorted((a, b) -> Long.compare(((Note)a.getValue()).lookedAt, ((Note)b.getValue()).lookedAt)).limit(shortOnes - 2000).toList().forEach(one -> {
            ((Note)one.getValue()).lookedAt = -1L;
            ((Note)one.getValue()).found = Set.of();
            if (((Note)one.getValue()).empty()) {
                this.notes.remove(one.getKey());
            }
        });
    }

    public int size() {
        return this.notes.size();
    }

    public void save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, Note> one : this.notes.entrySet()) {
            if (one.getValue().whose == Whose.UNKNOWN) continue;
            CompoundTag note = new CompoundTag();
            note.putInt("х", one.getKey().getX());
            note.putInt("у", one.getKey().getY());
            note.putInt("з", one.getKey().getZ());
            note.putString("чьё", one.getValue().whose.name());
            list.add(note);
        }
        tag.put("Места", (Tag)list);
    }

    public void load(CompoundTag tag) {
        this.notes.clear();
        ListTag list = tag.getListOrEmpty("Места");
        for (int i = 0; i < list.size(); ++i) {
            Whose whose;
            CompoundTag note = list.getCompoundOrEmpty(i);
            try {
                whose = Whose.valueOf(note.getStringOr("чьё", ""));
            }
            catch (IllegalArgumentException unknown) {
                continue;
            }
            this.at((BlockPos)new BlockPos((int)note.getIntOr("х", 0), (int)note.getIntOr("у", 0), (int)note.getIntOr("з", 0))).whose = whose;
        }
    }

    private Note at(BlockPos where) {
        return this.notes.computeIfAbsent(where.immutable(), any -> new Note());
    }

    public String say(BlockPos where, long now) {
        Note note = this.notes.get(where);
        if (note == null) {
            return "ничего не знаю";
        }
        StringBuilder out = new StringBuilder();
        out.append(switch (note.whose.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "твой";
            case 1 -> "чужой";
            case 2 -> "чей — не знаю";
        });
        long since = this.since(where, now);
        if (since < 0L) {
            return out.append(", не заглядывал").toString();
        }
        out.append(", заглядывал ").append(since / 20L).append(" с назад");
        if (!note.found.isEmpty()) {
            out.append(", видел: ").append(String.join((CharSequence)", ", new HashSet<String>(note.found)));
        } else {
            out.append(", пусто");
        }
        return out.toString();
    }

    public static enum Whose {
        OWN,
        FOREIGN,
        UNKNOWN;

    }

    private static final class Note {
        Whose whose = Whose.UNKNOWN;
        long lookedAt = -1L;
        Set<String> found = Set.of();

        private Note() {
        }

        boolean empty() {
            return this.whose == Whose.UNKNOWN && this.lookedAt < 0L;
        }
    }
}

