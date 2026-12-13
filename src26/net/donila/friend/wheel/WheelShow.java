/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.wheel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.donila.friend.McFriend;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record WheelShow(String вопрос, List<Ответ> ответы, long кровать) implements CustomPacketPayload
{
    public static final String ПАПКА = "папка:";
    public static final CustomPacketPayload.Type<WheelShow> TYPE = new CustomPacketPayload.Type(McFriend.id("wheel_show"));
    public static final StreamCodec<FriendlyByteBuf, WheelShow> CODEC = CustomPacketPayload.codec(WheelShow::write, WheelShow::read);

    public static List<Ответ> вПапке(List<Ответ> все, String папка) {
        ArrayList<Ответ> круг = new ArrayList<Ответ>();
        HashSet<String> уже = new HashSet<String>();
        Object начало = папка.isEmpty() ? "" : папка + "/";
        for (Ответ о : все) {
            int конец;
            String путь;
            if (о.папка().equals(папка)) {
                круг.add(о);
                continue;
            }
            if (!о.папка().startsWith((String)начало) || о.папка().length() <= ((String)начало).length() || !уже.add(путь = (конец = о.папка().indexOf(47, ((String)начало).length())) < 0 ? о.папка() : о.папка().substring(0, конец))) continue;
            круг.add(new Ответ(ПАПКА + путь, путь.substring(((String)начало).length()), true, "", папка));
        }
        return круг;
    }

    public static String имяПапки(String папка) {
        return папка.substring(папка.lastIndexOf(47) + 1);
    }

    public static String выше(String папка) {
        int i = папка.lastIndexOf(47);
        return i < 0 ? "" : папка.substring(0, i);
    }

    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.вопрос);
        buf.writeVarInt(this.ответы.size());
        for (Ответ о : this.ответы) {
            buf.writeUtf(о.id());
            buf.writeUtf(о.текст());
            buf.writeBoolean(о.можно());
            buf.writeUtf(о.почему());
            buf.writeUtf(о.папка());
        }
        buf.writeLong(this.кровать);
    }

    private static WheelShow read(FriendlyByteBuf buf) {
        String вопрос = buf.readUtf();
        int n = buf.readVarInt();
        ArrayList<Ответ> ответы = new ArrayList<Ответ>(n);
        for (int i = 0; i < n; ++i) {
            ответы.add(new Ответ(buf.readUtf(), buf.readUtf(), buf.readBoolean(), buf.readUtf(), buf.readUtf()));
        }
        return new WheelShow(вопрос, ответы, buf.readLong());
    }

    public record Ответ(String id, String текст, boolean можно, String почему, String папка) {
        public Ответ(String id, String текст, boolean можно, String почему) {
            this(id, текст, можно, почему, "");
        }

        public boolean папкаЛи() {
            return this.id.startsWith(WheelShow.ПАПКА);
        }

        public String открывает() {
            return this.id.substring(WheelShow.ПАПКА.length());
        }
    }
}

