/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.okno;

import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.МешокБори;
import net.donila.friend.okno.МирВокругБори;
import net.minecraft.class_1263;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_2371;
import net.minecraft.class_2378;
import net.minecraft.class_2960;
import net.minecraft.class_3917;
import net.minecraft.class_5151;
import net.minecraft.class_7701;
import net.minecraft.class_7923;

public final class ОкноБори
extends class_1703 {
    public static final class_3917<ОкноБори> ТИП = (class_3917)class_2378.method_10230((class_2378)class_7923.field_41187, (class_2960)McFriend.id("borya_window"), (Object)new class_3917(ОкноБори::new, class_7701.field_40182));
    public static final int БОРИНЫХ = 12;
    public static final int ПЕРВАЯ_БРОНЯ = 8;
    public static final class_1304[] БРОНЯ = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
    private final BoryaEntity чей;
    public final МирВокругБори.Послано мир = new МирВокругБори.Послано();

    public ОкноБори(int id, class_1661 твой) {
        this(id, (class_1263)new МешокБори(), new Броня(null), null);
    }

    public ОкноБори(int id, class_1661 твой, BoryaEntity боря) {
        this(id, боря.bag(), new Броня(боря), боря);
    }

    private ОкноБори(int id, class_1263 мешок, class_1263 броня, BoryaEntity боря) {
        super(ТИП, id);
        int i;
        this.чей = боря;
        for (i = 0; i < МешокБори.В_ОКНЕ.length; ++i) {
            this.method_7621(new Смотреть(мешок, МешокБори.В_ОКНЕ[i]));
        }
        for (i = 0; i < БРОНЯ.length; ++i) {
            this.method_7621(new Смотреть(броня, i));
        }
    }

    public BoryaEntity чей() {
        return this.чей;
    }

    public class_1799 method_7601(class_1657 player, int index) {
        return class_1799.field_8037;
    }

    public void method_7593(int slot, int button, class_1713 type, class_1657 player) {
    }

    public boolean method_7597(class_1657 player) {
        return this.чей == null || this.чей.method_5805() && !this.чей.method_31481();
    }

    public static final class Броня
    implements class_1263 {
        private final BoryaEntity боря;
        private final class_2371<class_1799> у_клиента = class_2371.method_10213((int)4, (Object)class_1799.field_8037);

        public Броня(BoryaEntity боря) {
            this.боря = боря;
        }

        public int method_5439() {
            return 4;
        }

        public boolean method_5442() {
            for (int i = 0; i < 4; ++i) {
                if (this.method_5438(i).method_7960()) continue;
                return false;
            }
            return true;
        }

        public class_1799 method_5438(int i) {
            return this.боря == null ? (class_1799)this.у_клиента.get(i) : this.боря.method_6118(БРОНЯ[i]);
        }

        public class_1799 method_5434(int i, int сколько) {
            class_1799 там = this.method_5438(i);
            if (там.method_7960() || сколько <= 0) {
                return class_1799.field_8037;
            }
            class_1799 взял = там.method_7971(сколько);
            if (там.method_7960()) {
                this.method_5447(i, class_1799.field_8037);
            }
            return взял;
        }

        public class_1799 method_5441(int i) {
            class_1799 там = this.method_5438(i);
            this.method_5447(i, class_1799.field_8037);
            return там;
        }

        public void method_5447(int i, class_1799 s) {
            if (this.боря == null) {
                this.у_клиента.set(i, (Object)s);
            } else {
                this.боря.method_5673(БРОНЯ[i], s);
            }
        }

        public boolean method_5437(int i, class_1799 s) {
            class_5151 в = class_5151.method_48957((class_1799)s);
            return в != null && в.method_7685() == БРОНЯ[i];
        }

        public int method_5444() {
            return 1;
        }

        public void method_5431() {
        }

        public boolean method_5443(class_1657 player) {
            return true;
        }

        public void method_5448() {
            for (int i = 0; i < 4; ++i) {
                this.method_5447(i, class_1799.field_8037);
            }
        }
    }

    private static final class Смотреть
    extends class_1735 {
        Смотреть(class_1263 ящик, int место) {
            super(ящик, место, 0, 0);
        }

        public boolean method_7680(class_1799 s) {
            return false;
        }

        public boolean method_7674(class_1657 player) {
            return false;
        }
    }
}

