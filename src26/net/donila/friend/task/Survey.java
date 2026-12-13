/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.meter.Tiredness;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Sights;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;

final class Survey {
    static final int РАДИУС = 12;
    static final int ВЫСОТА = 6;
    static final int ПЕРЕСМОТР = 40;
    static final int НЕ_ЧАЩЕ = 600;
    static final int ПАУЗА_ОТ = 4;
    static final int ПАУЗА_ДО = 10;
    static final int ПОД_НОГИ_ОТ = 25;
    static final int ПОД_НОГИ_ДО = 50;
    static final int ПРИМЕТНОЕ_ОТ = 25;
    static final int ПРИМЕТНОЕ_ДО = 70;
    static final int ВДАЛЬ_ОТ = 50;
    static final int ВДАЛЬ_ДО = 100;
    static final int ПЛЕЧО_ОТ = 20;
    static final int ПЛЕЧО_ДО = 35;
    static final float ДОЛГИЙ = 0.08f;
    static final int СКАН_ТОЧЕК_ОТ = 3;
    static final int СКАН_ТОЧЕК_ДО = 5;
    static final int СКАН_ОТ = 8;
    static final int СКАН_ДО = 14;
    static final float СКАН_ШАГ_ОТ = 6.0f;
    static final float СКАН_ШАГ_ДО = 9.0f;
    static final float СКАН = 0.35f;
    static final float ЩУРИТСЯ = 0.3f;
    static final double ОТКРЫТО = 12.0;
    static final double ДАЛЬ = 32.0;
    static final double ПОД_НОГИ_БЛИЖЕ = 2.0;
    static final double ПОД_НОГИ_ДАЛЬШЕ = 4.0;
    static final float ГЛАЗАМИ = 20.0f;
    static final float ШИРЕ = 55.0f;
    static final float РЯДОМ_ДОЛЯ = 0.8f;
    static final int ДЕРЖИТ_ОТ = 40;
    static final int ДЕРЖИТ_ДО = 100;
    static final float ВБОК_ОТ = 20.0f;
    static final float ВБОК_ДО = 60.0f;
    static final float ИНОЕ = 15.0f;
    static final float НАКЛОН_ОТ = 5.0f;
    static final float НАКЛОН_ДО = 20.0f;
    static final float ВЫШЕ = 0.3f;
    static final float НИЖЕ = 0.3f;
    static final int ПОВОРОТ_ОТ = 20;
    static final int ПОВОРОТ_ДО = 35;
    static final double СТЕНА = 2.0;
    static final int СТОРОН = 16;
    static final float ДОГНАЛО = 10.0f;
    static final int ОТ_СТЕНЫ_ДО = 60;
    static final int ОГЛЯНУТЬСЯ_ОТ = 400;
    static final int ОГЛЯНУТЬСЯ_ДО = 800;
    static final int ВЕС_ПРИМЕТНОГО = 5;
    static final int ВЕС_ВДАЛЬ = 3;
    static final int ВЕС_ПОД_НОГИ = 2;
    static final int ПРИМЕРИТЬ = 6;
    static final int ДАВНО = 900;
    static final double НОВОЕ_ВЕЩИ = 2.0;
    static final double НОВОЕ_ВИДА = 1.5;
    private Vec3 точка;
    private int left;
    private String что = "";
    private boolean щурится;
    private final List<Vec3> скан = new ArrayList<Vec3>();
    private int пауза;
    private int оглянуться;
    private final Map<Long, Integer> видел = new HashMap<Long, Integer>();
    private final Map<Sights.Примета, Integer> видПоследний = new HashMap<Sights.Примета, Integer>();
    private float держитВбок;
    private float держитНаклон;
    private int держитДо;
    private boolean оглядывается;
    private boolean начал;
    private boolean отворачивается;
    private int отворачиваетсяС;
    private List<Sights.Приметное> приметы = List.of();
    private int искатьСнова;
    private BlockPos искалГде;

    Survey() {
    }

    void tick(BoryaEntity who) {
        if (this.точка != null && who.eyes().точка() != this.точка) {
            this.забыть(who);
        }
        if (!this.начал) {
            this.начал = true;
            this.держитДо = 0;
        }
        if (this.отворачивается) {
            if (!this.отвернулся(who)) {
                return;
            }
            this.отворачивается = false;
            this.держитДо = who.tickCount + this.between(who, 40, 100);
            this.досмотрел(who);
            this.пауза = this.between(who, 4, 10);
        }
        who.осматриваться();
        if (who.tickCount >= this.держитДо && !this.оглядывается) {
            if (this.отСтены(who)) {
                return;
            }
            if (!Tiredness.устал(who)) {
                this.новаяСторона(who);
                return;
            }
            this.держитДо = who.tickCount + this.between(who, 40, 100);
        }
        if (this.пауза > 0) {
            --this.пауза;
            return;
        }
        if (this.точка != null && this.left > 0) {
            if (--this.left > 0) {
                return;
            }
            if (!this.скан.isEmpty()) {
                this.туда(who, this.скан.remove(0), this.between(who, 8, 14), this.что, true);
                return;
            }
            this.досмотрел(who);
            this.пауза = this.between(who, 4, 10);
            return;
        }
        this.выбрать(who);
    }

    void сброс(BoryaEntity who) {
        if (this.точка != null) {
            this.кончить(who);
        }
        this.пауза = 0;
        this.начал = false;
        this.отворачивается = false;
        this.оглядывается = false;
    }

    String что() {
        return this.точка == null || this.left <= 0 ? "" : this.что;
    }

    private void выбрать(BoryaEntity who) {
        if (Tiredness.устал(who)) {
            this.подНоги(who);
            return;
        }
        boolean ночь = net.donila.friend.data.WeatherSupport.isNight(who.level());
        if (this.оглянуться == 0) {
            this.оглянуться = who.tickCount + this.когдаОглянуться(who, ночь);
        }
        if (who.tickCount >= this.оглянуться) {
            this.оглянуться = who.tickCount + this.когдаОглянуться(who, ночь);
            this.черезПлечо(who);
            return;
        }
        Sights.Приметное вещь = this.приметное(who, ночь);
        double весПримет = вещь == null ? 0.0 : 5.0 * this.заметно(who, вещь.где()) * (this.давно(who, вещь.вид()) ? 1.5 : 1.0);
        double жребий = who.getRandom().nextDouble() * (весПримет + 3.0 + 2.0);
        if (жребий < весПримет) {
            this.наПриметное(who, вещь);
            return;
        }
        if (жребий < весПримет + 3.0 && !who.враги().настороже() && this.вдаль(who)) {
            return;
        }
        this.подНоги(who);
    }

    private void подНоги(BoryaEntity who) {
        float поворот = this.опора(who);
        for (int попытка = 0; попытка < 4; ++попытка) {
            float можно = this.опора(who) + this.вбок(who);
            if (!(this.открыто(who, можно) >= 2.0)) continue;
            поворот = можно;
            break;
        }
        double даль = 2.0 + who.getRandom().nextDouble() * 2.0;
        double угол = Math.toRadians(поворот);
        Vec3 куда = who.position().add(-Math.sin(угол) * даль, 0.1, Math.cos(угол) * даль);
        this.туда(who, куда, this.длина(who, 25, 50), "под ноги", true);
    }

    private boolean вдаль(BoryaEntity who) {
        for (int попытка = 0; попытка < 4; ++попытка) {
            int всего;
            float поворот = this.опора(who) + this.вбок(who);
            float наклон = this.держитНаклон - who.getRandom().nextFloat() * 4.0f;
            Vec3 сторона = Vec3.directionFromRotation((float)наклон, (float)поворот);
            if (!Sights.открыто((Entity)who, сторона, 12.0)) continue;
            if (who.getRandom().nextFloat() < 0.35f) {
                int точек = this.between(who, 3, 5);
                float шаг = 6.0f + who.getRandom().nextFloat() * 3.0f;
                if (who.getRandom().nextBoolean()) {
                    шаг = -шаг;
                }
                float начало = поворот - шаг * (float)(точек - 1) / 2.0f;
                this.скан.clear();
                for (int i = 1; i < точек; ++i) {
                    this.скан.add(this.вдаль(who, наклон, начало + шаг * (float)i));
                }
                int первая = this.between(who, 8, 14);
                this.туда(who, this.вдаль(who, наклон, начало), первая, "вдаль", true);
                всего = первая + (точек - 1) * 14;
            } else {
                всего = this.длина(who, 50, 100);
                this.туда(who, who.getEyePosition().add(сторона.scale(32.0)), всего, "вдаль", true);
            }
            if (who.getRandom().nextFloat() < 0.3f) {
                this.прищуриться(who, всего);
            }
            return true;
        }
        return false;
    }

    private Vec3 вдаль(BoryaEntity who, float наклон, float поворот) {
        return who.getEyePosition().add(Vec3.directionFromRotation((float)наклон, (float)поворот).scale(32.0));
    }

    private void черезПлечо(BoryaEntity who) {
        Sights.Приметное сзади = this.сзади(who);
        if (сзади != null) {
            int сколько = this.between(who, 20, 35) + 10;
            this.видел.put(сзади.где().asLong(), who.tickCount + 600);
            this.видПоследний.put(сзади.вид(), who.tickCount);
            this.туда(who, Vec3.atCenterOf((Vec3i)сзади.где()), сколько, "через плечо " + сзади.вид().словами, false);
            this.оглядывается = true;
            if (сзади.вид() == Sights.Примета.ВОДА) {
                this.прищуриться(who, сколько);
            }
            return;
        }
        for (int попытка = 0; попытка < 4; ++попытка) {
            float поворот = who.yBodyRot + 180.0f + (who.getRandom().nextFloat() * 2.0f - 1.0f) * 40.0f;
            if (this.открыто(who, поворот) < 2.0) continue;
            Vec3 куда = who.getEyePosition().add(Vec3.directionFromRotation((float)0.0f, (float)поворот).scale(8.0));
            this.туда(who, куда, this.between(who, 20, 35), "через плечо", false);
            this.оглядывается = true;
            return;
        }
        this.подНоги(who);
    }

    private Sights.Приметное сзади(BoryaEntity who) {
        this.искать(who);
        ArrayList<Sights.Приметное> можно = new ArrayList<Sights.Приметное>();
        for (Sights.Приметное вещь : this.приметы) {
            Integer до = this.видел.get(вещь.где().asLong());
            if (до != null && до > who.tickCount || this.наВиду(who, вещь.где()) > 0.15 || вещь.вид() == Sights.Примета.ЛИСТВА) continue;
            можно.add(вещь);
        }
        for (int попытка = 0; попытка < 6 && !можно.isEmpty(); ++попытка) {
            Sights.Приметное вещь;
            вещь = (Sights.Приметное)можно.remove(who.getRandom().nextInt(можно.size()));
            if (!Sights.видноКлетку((Entity)who, вещь.где())) continue;
            return вещь;
        }
        return null;
    }

    private void наПриметное(BoryaEntity who, Sights.Приметное вещь) {
        Vec3 куда;
        BlockPos где = вещь.где();
        int сколько = switch (вещь.вид()) {
            case Sights.Примета.ВОДА -> {
                куда = new Vec3((double)где.getX() + 0.5, (double)где.getY() + 0.9, (double)где.getZ() + 0.5);
                yield this.длина(who, 25, 50);
            }
            case Sights.Примета.ЛИСТВА -> {
                куда = new Vec3((double)где.getX() + 0.5, (double)где.getY(), (double)где.getZ() + 0.5);
                yield this.длина(who, 25, 50);
            }
            default -> {
                куда = Vec3.atCenterOf((Vec3i)где);
                yield this.длина(who, 25, 70);
            }
        };
        this.видел.put(где.asLong(), who.tickCount + 600);
        this.видПоследний.put(вещь.вид(), who.tickCount);
        this.туда(who, куда, сколько, вещь.вид().словами, true);
        if (вещь.вид() == Sights.Примета.ВОДА) {
            this.прищуриться(who, сколько);
        }
    }

    private Sights.Приметное приметное(BoryaEntity who, boolean ночь) {
        this.искать(who);
        ArrayList<Sights.Приметное> можно = new ArrayList<Sights.Приметное>();
        ArrayList<Double> веса = new ArrayList<Double>();
        double глазаВысота = who.getEyeY();
        for (Sights.Приметное вещь : this.приметы) {
            Integer до = this.видел.get(вещь.где().asLong());
            if (до != null && до > who.tickCount || вещь.вид() == Sights.Примета.ЛИСТВА && (double)вещь.где().getY() < глазаВысота + 1.0 || вещь.вид() == Sights.Примета.ВОДА && !who.level().getFluidState(вещь.где().above()).isEmpty()) continue;
            double даль = Math.sqrt(вещь.где().distToCenterSqr(who.getEyePosition()));
            можно.add(вещь);
            веса.add(this.вес(вещь.вид(), ночь) / (1.0 + даль / 6.0) * this.наВиду(who, вещь.где()) * (this.давно(who, вещь.вид()) ? 2.0 : 1.0));
        }
        for (int попытка = 0; попытка < 6 && !можно.isEmpty(); ++попытка) {
            int i = this.наугад(who, веса);
            Sights.Приметное вещь = (Sights.Приметное)можно.remove(i);
            веса.remove(i);
            if (!Sights.видноКлетку((Entity)who, вещь.где())) continue;
            return вещь;
        }
        return null;
    }

    private double наВиду(BoryaEntity who, BlockPos где) {
        double dx = (double)где.getX() + 0.5 - who.getX();
        double dz = (double)где.getZ() + 0.5 - who.getZ();
        float туда = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float угол = Math.abs(Mth.wrapDegrees((float)(туда - this.опора(who))));
        if (угол <= 25.0f) {
            return 3.0;
        }
        return угол <= 70.0f ? 0.6 : 0.1;
    }

    private boolean давно(BoryaEntity who, Sights.Примета вид) {
        Integer когда = this.видПоследний.get(вид);
        return когда == null || who.tickCount - когда > 900;
    }

    private double заметно(BoryaEntity who, BlockPos где) {
        double наВиду = this.наВиду(who, где);
        return наВиду >= 3.0 ? 1.0 : (наВиду >= 0.6 ? 0.4 : 0.1);
    }

    private double вес(Sights.Примета вид, boolean ночь) {
        return switch (вид) {
            default -> throw new MatchException(null, null);
            case Sights.Примета.РУДА -> 3.0;
            case Sights.Примета.СВЕТ -> {
                if (ночь) {
                    yield 4.0;
                }
                yield 2.0;
            }
            case Sights.Примета.ЦВЕТОК -> 2.0;
            case Sights.Примета.ВОДА, Sights.Примета.ЛИСТВА, Sights.Примета.ВЕЩЬ -> 1.0;
        };
    }

    private void искать(BoryaEntity who) {
        BlockPos здесь = who.blockPosition();
        if (who.tickCount < this.искатьСнова && this.искалГде != null && здесь.distManhattan((Vec3i)this.искалГде) <= 2) {
            return;
        }
        this.приметы = Sights.приметное(who.level(), (Entity)who, 12, 6, who.getRandom());
        this.искатьСнова = who.tickCount + 40;
        this.искалГде = здесь;
        this.видел.values().removeIf(до -> до <= who.tickCount);
    }

    private void туда(BoryaEntity who, Vec3 куда, int тиков, String что, boolean глазами) {
        this.точка = куда;
        this.left = Math.max(1, тиков);
        this.что = что;
        if (глазами) {
            who.eyes().глянуть(куда);
        } else {
            who.eyes().смотреть(куда, false);
        }
    }

    private void прищуриться(BoryaEntity who, int тиков) {
        who.eyes().мимоходом(3, (float)тиков / 20.0f);
        this.щурится = true;
    }

    private void досмотрел(BoryaEntity who) {
        if (this.щурится) {
            who.eyes().погасить(3);
        }
        this.щурится = false;
        this.оглядывается = false;
        this.скан.clear();
        this.left = 0;
        this.что = "";
    }

    private void кончить(BoryaEntity who) {
        if (who.eyes().точка() == this.точка) {
            who.eyes().отпустить();
        }
        this.забыть(who);
    }

    private void забыть(BoryaEntity who) {
        if (this.щурится) {
            who.eyes().погасить(3);
        }
        this.щурится = false;
        this.оглядывается = false;
        this.отворачивается = false;
        this.точка = null;
        this.скан.clear();
        this.что = "";
    }

    private float опора(BoryaEntity who) {
        return who.yBodyRot + this.держитВбок;
    }

    private void новаяСторона(BoryaEntity who) {
        float вбок = Float.NaN;
        float рядом = Float.NaN;
        float дальшеВбок = this.держитВбок;
        double дальше = -1.0;
        for (int попытка = 0; попытка < 8; ++попытка) {
            float угол = 20.0f + who.getRandom().nextFloat() * 40.0f;
            float можно = who.getRandom().nextBoolean() ? угол : -угол;
            double даль = this.открыто(who, who.yBodyRot + можно);
            if (даль >= 2.0) {
                if (Math.abs(можно - this.держитВбок) >= 15.0f) {
                    вбок = можно;
                    break;
                }
                if (Float.isNaN(рядом)) {
                    рядом = можно;
                }
            }
            if (!(даль > дальше)) continue;
            дальше = даль;
            дальшеВбок = можно;
        }
        if (Float.isNaN(вбок)) {
            вбок = Float.isNaN(рядом) ? дальшеВбок : рядом;
        }
        float r = who.getRandom().nextFloat();
        float наклон = 5.0f + who.getRandom().nextFloat() * 15.0f;
        this.держитВбок = вбок;
        this.держитНаклон = r < 0.3f ? -наклон : (r < 0.6f ? наклон : 0.0f);
        this.держитДо = who.tickCount + this.between(who, 40, 100);
        this.досмотрел(who);
        this.пауза = 0;
        Vec3 куда = who.getEyePosition().add(Vec3.directionFromRotation((float)this.держитНаклон, (float)this.опора(who)).scale(8.0));
        this.туда(who, куда, this.between(who, 20, 35), "по сторонам", false);
    }

    private double открыто(BoryaEntity who, float поворот) {
        return Sights.открытоНа((Entity)who, Vec3.directionFromRotation((float)0.0f, (float)поворот), 12.0);
    }

    private boolean отСтены(BoryaEntity who) {
        if (this.открыто(who, who.yBodyRot) >= 2.0) {
            return false;
        }
        double[] даль = new double[16];
        double дальше = 0.0;
        for (int i = 1; i < 16; ++i) {
            даль[i] = this.открыто(who, who.yBodyRot + (float)i * 360.0f / 16.0f);
            дальше = Math.max(дальше, даль[i]);
        }
        if (дальше < 2.0) {
            return false;
        }
        int лучше = -1;
        for (int i = 1; i < 16; ++i) {
            if (!(даль[i] >= дальше - 0.5) || лучше >= 0 && Math.min(i, 16 - i) >= Math.min(лучше, 16 - лучше)) continue;
            лучше = i;
        }
        float поворот = who.yBodyRot + (float)лучше * 360.0f / 16.0f;
        Vec3 куда = who.getEyePosition().add(Vec3.directionFromRotation((float)0.0f, (float)поворот).scale(8.0));
        this.держитВбок = 0.0f;
        this.держитНаклон = 0.0f;
        this.отворачивается = true;
        this.отворачиваетсяС = who.tickCount;
        this.туда(who, куда, 60, "отворачивается от стены", false);
        McFriend.LOGGER.info("Боря: встал лицом к стене ({} бл) — поворачиваюсь на {}°, там открыто на {} бл", new Object[]{String.format(Locale.ROOT, "%.1f", this.открыто(who, who.yBodyRot)), Math.round(Mth.wrapDegrees((float)((float)лучше * 360.0f / 16.0f))), String.format(Locale.ROOT, "%.0f", даль[лучше])});
        return true;
    }

    private boolean отвернулся(BoryaEntity who) {
        if (this.точка == null || who.tickCount - this.отворачиваетсяС >= 60) {
            return true;
        }
        return Gaze.вбокДо((Mob)who, this.точка) <= 10.0 && Math.abs(Mth.wrapDegrees((float)(who.getYHeadRot() - who.yBodyRot))) <= 10.0f;
    }

    private float вбок(BoryaEntity who) {
        float размах = who.getRandom().nextFloat() < 0.8f ? 20.0f : 55.0f;
        return (who.getRandom().nextFloat() * 2.0f - 1.0f) * размах;
    }

    private int длина(BoryaEntity who, int от, int до) {
        double r = who.getRandom().nextDouble();
        int сколько = от + (int)Math.round((double)(до - от) * r * r);
        return who.getRandom().nextFloat() < 0.08f ? сколько * 2 : сколько;
    }

    private int когдаОглянуться(BoryaEntity who, boolean ночь) {
        int сколько = this.between(who, 400, 800);
        return ночь ? сколько / 2 : сколько;
    }

    private int наугад(BoryaEntity who, List<Double> веса) {
        double всего = 0.0;
        for (double в : веса) {
            всего += в;
        }
        double r = who.getRandom().nextDouble() * всего;
        for (int i = 0; i < веса.size(); ++i) {
            if (!((r -= веса.get(i).doubleValue()) < 0.0)) continue;
            return i;
        }
        return веса.size() - 1;
    }

    private int between(BoryaEntity who, int least, int most) {
        return least + who.getRandom().nextInt(most - least + 1);
    }
}

