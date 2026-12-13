/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.debug;

import java.util.ArrayList;
import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.debug.HoldKeys;
import net.donila.friend.entity.WalkerEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Vec3i;

public final class JumpTest {
    private static final int COUNTDOWN = 80;
    private static final double MIN_RUNUP = 5.0;
    private static final int MAX_RUNUP_TICKS = 300;
    private static final int MAX_AIR_TICKS = 60;
    private static JumpTest active;
    private final ServerPlayer player;
    private WalkerEntity walker;
    private final BlockPos startPos;
    private final Vec3 start;
    private final Vec3 axis;
    private final double runup;
    private final float yaw;
    private final List<double[]> flight = new ArrayList<double[]>();
    private final List<String> summary = new ArrayList<String>();
    private int legIndex;
    private Phase phase;
    private int ticks;
    private Vec3 last;
    private Vec3 launchAt;
    private boolean airborne;
    private double launchSpeed;
    private double peak;

    private static boolean isWalker(Leg leg) {
        return leg == Leg.WALKER_WALK || leg == Leg.WALKER_RUN;
    }

    private JumpTest(ServerPlayer player, BlockPos startPos, BlockPos linePos) {
        this.player = player;
        this.startPos = startPos;
        this.start = Vec3.atBottomCenterOf((Vec3i)startPos);
        Vec3 line = Vec3.atBottomCenterOf((Vec3i)linePos);
        Vec3 flat = new Vec3(line.x - this.start.x, 0.0, line.z - this.start.z);
        this.runup = flat.length();
        this.axis = this.runup < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : flat.scale(1.0 / this.runup);
        this.yaw = (float)(Math.atan2(this.axis.z, this.axis.x) * 57.29577951308232) - 90.0f;
    }

    public static boolean running() {
        return active != null;
    }

    public static void start(ServerPlayer player, BlockPos from, BlockPos line) {
        JumpTest test = new JumpTest(player, from, line);
        if (test.runup < 5.0) {
            JumpTest.say(player, "Разбег коротковат: нужно хотя бы 5 блоков");
            return;
        }
        active = test;
        McFriend.LOGGER.info("=== ЗАМЕР ПРЫЖКА: разбег {} бл от {} до черты {} ===", new Object[]{String.format("%.2f", test.runup), from.toShortString(), line.toShortString()});
        McFriend.LOGGER.info("За чертой нужен ровный пол — он приземлится дальше неё");
        test.beginLeg(0);
    }

    public static void stop() {
        if (active != null) {
            active.restoreWalker();
            active.release();
            active = null;
        }
    }

    public static void tickAll() {
        if (active != null) {
            active.tick();
        }
    }

    private LivingEntity subject() {
        return JumpTest.isWalker(Leg.values()[this.legIndex]) ? this.walker : this.player;
    }

    private WalkerEntity findWalker() {
        List near = this.player.level().getEntitiesOfClass(WalkerEntity.class, this.player.getBoundingBox().inflate(64.0), entity -> !entity.isSpectator());
        return near.isEmpty() ? null : (WalkerEntity)(near.get(0));
    }

    private void beginLeg(int index) {
        this.legIndex = index;
        this.phase = Phase.COUNTDOWN;
        this.ticks = 0;
        this.flight.clear();
        this.last = null;
        this.launchAt = null;
        this.airborne = false;
        this.peak = 0.0;
        Leg leg = Leg.values()[index];
        if (JumpTest.isWalker(leg)) {
            if (this.walker == null) {
                this.walker = this.findWalker();
            }
            if (this.walker == null) {
                JumpTest.say(this.player, "Ходока рядом нет — пропускаю его отрезки");
                this.summary.add(this.name() + ": Ходок не найден");
                this.nextLeg();
                return;
            }
            this.walker.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(leg == Leg.WALKER_RUN ? 0.27738461538461534 : 0.3163);
            this.walker.setSprinting(leg == Leg.WALKER_RUN);
            this.walker.stop();
            this.walker.snapTo(this.start.x, this.startPos.getY(), this.start.z, this.yaw, 0.0f);
            this.walker.setYBodyRot(this.yaw);
            this.walker.setDeltaMovement(Vec3.ZERO);
            this.player.connection.teleport(this.start.x - this.axis.x * 4.0, (double)this.startPos.getY(), this.start.z - this.axis.z * 4.0, this.yaw, 0.0f);
        } else {
            if (this.walker != null) {
                this.walker.stop();
                this.walker.setSprinting(false);
                this.walker.snapTo(this.start.x - this.axis.x * 4.0, this.startPos.getY(), this.start.z - this.axis.z * 4.0, this.yaw, 0.0f);
                this.walker.setDeltaMovement(Vec3.ZERO);
            }
            this.player.connection.teleport(this.start.x, (double)this.startPos.getY(), this.start.z, this.yaw, 0.0f);
            this.player.setDeltaMovement(Vec3.ZERO);
        }
        JumpTest.say(this.player, this.name() + " — приготовься, отпусти клавиши");
    }

    private void tick() {
        ++this.ticks;
        switch (this.phase.ordinal()) {
            case 0: {
                this.countdown();
                break;
            }
            case 1: {
                this.runup();
                break;
            }
            case 2: {
                this.fly();
            }
        }
    }

    private void countdown() {
        if (this.ticks % 20 == 0 && this.ticks < 80) {
            JumpTest.say(this.player, String.valueOf((80 - this.ticks) / 20));
        }
        if (this.ticks < 80) {
            return;
        }
        this.phase = Phase.RUNUP;
        this.ticks = 0;
        this.last = this.subject().position();
        if (!JumpTest.isWalker(Leg.values()[this.legIndex])) {
            ServerPlayNetworking.send((ServerPlayer)this.player, (CustomPacketPayload)new HoldKeys(true, Leg.values()[this.legIndex] == Leg.SPRINT, false));
        }
        JumpTest.say(this.player, "РАЗБЕГ");
    }

    private void runup() {
        double along;
        Leg leg = Leg.values()[this.legIndex];
        Vec3 now = this.subject().position();
        if (JumpTest.isWalker(leg)) {
            double far = this.runup + 12.0;
            this.walker.getMoveControl().setWantedPosition(this.start.x + this.axis.x * far, (double)this.startPos.getY(), this.start.z + this.axis.z * far, 1.0);
            this.walker.setSprinting(leg == Leg.WALKER_RUN);
        }
        if ((along = (now.x - this.start.x) * this.axis.x + (now.z - this.start.z) * this.axis.z) >= this.runup) {
            this.launchAt = now;
            this.launchSpeed = this.speedOf(now);
            this.peak = now.y;
            if (JumpTest.isWalker(leg)) {
                this.walker.getJumpControl().jump();
            } else {
                ServerPlayNetworking.send((ServerPlayer)this.player, (CustomPacketPayload)new HoldKeys(true, leg == Leg.SPRINT, true));
            }
            this.phase = Phase.FLIGHT;
            this.ticks = 0;
            this.last = now;
            return;
        }
        this.last = now;
        if (this.ticks > 300) {
            JumpTest.say(this.player, "Разбег не дошёл до черты — обрываю");
            this.finish();
        }
    }

    private void fly() {
        Leg leg = Leg.values()[this.legIndex];
        Vec3 now = this.subject().position();
        double speed = this.speedOf(now);
        if (JumpTest.isWalker(leg)) {
            double far = this.runup + 12.0;
            this.walker.getMoveControl().setWantedPosition(this.start.x + this.axis.x * far, (double)this.startPos.getY(), this.start.z + this.axis.z * far, 1.0);
        } else if (this.ticks == 1) {
            ServerPlayNetworking.send((ServerPlayer)this.player, (CustomPacketPayload)new HoldKeys(true, leg == Leg.SPRINT, false));
        }
        if (!this.airborne) {
            if (this.subject().onGround()) {
                if (this.ticks > 300) {
                    JumpTest.say(this.player, "Прыжок не сработал — обрываю");
                    this.finish();
                }
                this.launchAt = now;
                this.launchSpeed = speed;
                this.peak = now.y;
                this.last = now;
                return;
            }
            this.airborne = true;
            this.ticks = 1;
        }
        this.peak = Math.max(this.peak, now.y);
        double gone = Math.sqrt((now.x - this.launchAt.x) * (now.x - this.launchAt.x) + (now.z - this.launchAt.z) * (now.z - this.launchAt.z));
        this.flight.add(new double[]{gone, speed, now.y - this.launchAt.y});
        this.last = now;
        boolean landed = this.subject().onGround();
        if (landed || this.ticks > 60) {
            this.report(gone, now.y - this.launchAt.y);
            this.nextLeg();
        }
    }

    private double speedOf(Vec3 now) {
        double dx = now.x - this.last.x;
        double dz = now.z - this.last.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private void nextLeg() {
        this.release();
        if (this.legIndex + 1 >= Leg.values().length) {
            this.finish();
            return;
        }
        this.beginLeg(this.legIndex + 1);
    }

    private void release() {
        ServerPlayNetworking.send((ServerPlayer)this.player, (CustomPacketPayload)new HoldKeys(false, false, false));
    }

    private void report(double distance, double drop) {
        McFriend.LOGGER.info("--- {} ---", this.name());
        McFriend.LOGGER.info("тик | пролетел бл | скорость бл/тик | высота над отрывом");
        for (int i = 0; i < this.flight.size(); ++i) {
            double[] f = this.flight.get(i);
            McFriend.LOGGER.info("{} | {} | {} | {}", new Object[]{String.format("%2d", i + 1), String.format("%7.3f", f[0]), String.format("%.4f", f[1]), String.format("%+.3f", f[2])});
        }
        int air = this.flight.size();
        double up = this.peak - this.launchAt.y;
        McFriend.LOGGER.info("ИТОГ {}: скорость толчка {} бл/тик | в воздухе {} тиков", new Object[]{this.name(), String.format("%.4f", this.launchSpeed), air});
        McFriend.LOGGER.info("улетел {} бл | поднялся на {} | сел на {} относительно отрыва", new Object[]{String.format("%.3f", distance), String.format("%.3f", up), String.format("%+.3f", drop)});
        McFriend.LOGGER.info("скорость × тики = {} — сравни с настоящим {}", String.format("%.3f", this.launchSpeed * (double)air), String.format("%.3f", distance));
        if (!this.flight.isEmpty()) {
            double first = this.flight.get(0)[1];
            double bonus = first - this.launchSpeed;
            McFriend.LOGGER.info("ПИНОК: первый тик {} против наземных {} — надбавка {} {}", new Object[]{String.format("%.4f", first), String.format("%.4f", this.launchSpeed), String.format("%+.4f", bonus), bonus > 0.05 ? "← ЕСТЬ" : (bonus < -0.02 ? "← нет, наоборот просел" : "← нет")});
            this.summary.add(String.format("   надбавка при отрыве: %+.4f", bonus));
        }
        this.summary.add(String.format("%s: толчок %.4f бл/тик, %d тиков, улетел %.3f бл, подъём %.3f", this.name(), this.launchSpeed, air, distance, up));
    }

    private void finish() {
        McFriend.LOGGER.info("=== ЗАМЕР ПРЫЖКА ЗАКОНЧЕН ===");
        for (String line : this.summary) {
            McFriend.LOGGER.info(line);
        }
        JumpTest.say(this.player, "Замер прыжка закончен — числа в логе");
        this.restoreWalker();
        this.release();
        active = null;
    }

    private void restoreWalker() {
        if (this.walker == null) {
            return;
        }
        this.walker.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.27738461538461534);
        this.walker.applyDefaultSpeed();
    }

    private String name() {
        return switch (Leg.values()[this.legIndex].ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> "ИГРОК пешком";
            case 1 -> "ИГРОК бегом";
            case 2 -> "ХОДОК пешком";
            case 3 -> "ХОДОК бегом";
        };
    }

    private static void say(ServerPlayer player, String Component) {
        player.sendOverlayMessage((Component)net.minecraft.network.chat.Component.literal((String)("[прыжок] " + Component)));
    }

    private static enum Leg {
        WALK,
        SPRINT,
        WALKER_WALK,
        WALKER_RUN;

    }

    private static enum Phase {
        COUNTDOWN,
        RUNUP,
        FLIGHT;

    }
}

