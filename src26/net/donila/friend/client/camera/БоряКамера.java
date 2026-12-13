package net.donila.friend.client.camera;

import net.donila.friend.McFriend;
import net.donila.friend.client.okno.ОкноБориКлиент;
import net.donila.friend.client.preview.PreviewIdentities;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.platform.InputConstants;

/**
 * Просмотр мира глазами Бори через штатную камеру Minecraft.
 *
 * <p>Раньше окно рисовало мир в собственную текстуру: свой проход, своя тесселяция
 * секций, свой blit. В 26.3 это оказалось хрупким и дорогим. Здесь используется
 * тот же приём, что и в остальных модах: камера ставится на отдельную сущность,
 * а рисует всё ваниль — со всеми шейдерами, туманом и оптимизациями.
 *
 * <p>Настоящий игрок не перемещается: сущность-камера отдельная, а ввод игрока
 * обнуляется, пока режим включён.
 */
@Environment(EnvType.CLIENT)
public final class БоряКамера {
    /** 0 — от первого лица, 1 — от третьего сзади, 2 — от третьего спереди. */
    private static int режим;
    private static boolean активно;
    private static ArmorStand стенд;
    private static Entity прежний;
    private static CameraType прежнийВид;
    private static boolean прежнийHud;
    private static ClientLevel прежнийМир;
    /** Боря, за которым сейчас следит камера: по нему же скрывается его модель. */
    private static LivingEntity цель;

    private БоряКамера() {
    }

    public static boolean активно() {
        return активно;
    }

    public static int режим() {
        return режим;
    }

    /**
     * Включает режим. Возвращает false, если смотреть не на что.
     */
    public static boolean войти(Minecraft игра, LivingEntity боря) {
        if (активно || игра == null || игра.level == null || боря == null
                || боря.level() != игра.level || боря.isRemoved() || !боря.isAlive()) {
            return false;
        }
        try {
            прежний = игра.getCameraEntity();
            прежнийВид = игра.options.getCameraType();
            прежнийHud = игра.gui.hud.isHidden();
            прежнийМир = игра.level;
            стенд = new ArmorStand(EntityTypes.ARMOR_STAND, игра.level);
            стенд.setInvisible(true);
            стенд.setNoGravity(true);
            стенд.setSilent(true);
            // У отдельной сущности нет серверного id, а 26.3 бросает исключение при
            // обращении к getId() до присвоения — тот же случай, что и у превью.
            PreviewIdentities.обеспечить(стенд);
            режим = 0;
            активно = true;
            цель = боря;
            float высота = стенд.getEyeHeight();
            обновитьПоложение(стенд, высота, высота);
            игра.setCameraEntity(стенд);
            БоряКамера.вид(игра);
            if (!игра.gui.hud.isHidden()) {
                игра.gui.hud.toggle();
            }
            McFriend.LOGGER.info("КАМЕРА | смотрю глазами Бори, режим {}", режим);
            return true;
        }
        catch (RuntimeException e) {
            McFriend.LOGGER.warn("КАМЕРА | не удалось включить: {}", e.toString());
            БоряКамера.выйти(игра);
            return false;
        }
    }

    public static void выйти(Minecraft игра) {
        if (!активно) {
            return;
        }
        активно = false;
        try {
            if (игра != null) {
                игра.setCameraEntity(прежний);
                if (прежнийВид != null) {
                    игра.options.setCameraType(прежнийВид);
                }
                if (игра.gui.hud.isHidden() != прежнийHud) {
                    игра.gui.hud.toggle();
                }
            }
        }
        catch (RuntimeException e) {
            McFriend.LOGGER.warn("КАМЕРА | ошибка при выходе: {}", e.toString());
        }
        finally {
            стенд = null;
            прежний = null;
            прежнийВид = null;
            прежнийМир = null;
            цель = null;
            режим = 0;
            былоПереключение = false;
        }
    }

    public static void переключить(Minecraft игра) {
        if (!активно) {
            return;
        }
        режим = (режим + 1) % 3;
        БоряКамера.вид(игра);
    }

    private static void вид(Minecraft игра) {
        игра.options.setCameraType(switch (режим) {
            case 1 -> CameraType.THIRD_PERSON_BACK;
            case 2 -> CameraType.THIRD_PERSON_FRONT;
            default -> CameraType.FIRST_PERSON;
        });
    }

    /** Клиентский тик: горячие клавиши и защита от «зависшего» режима. */
    public static void тик(Minecraft игра) {
        if (!активно) {
            return;
        }
        try {
            if (игра.level == null || игра.level != прежнийМир || игра.player == null
                    || игра.player.isDeadOrDying() || цель.isRemoved() || !цель.isAlive()) {
                БоряКамера.выйти(игра);
                return;
            }
            if (БоряКамера.нажата(ОкноБориКлиент.клавиша()) || БоряКамера.нажата(InputConstants.KEY_ESCAPE)) {
                boolean эскейп = БоряКамера.нажата(InputConstants.KEY_ESCAPE);
                БоряКамера.выйти(игра);
                // Escape по пути успевает открыть меню паузы — в режиме камеры его роль
                // «выйти», поэтому автоматически открытую паузу закрываем.
                if (эскейп && игра.gui.screen() instanceof net.minecraft.client.gui.screens.PauseScreen) {
                    игра.gui.setScreen(null);
                }
                return;
            }
            if (БоряКамера.нажата(InputConstants.KEY_V) || БоряКамера.нажата(InputConstants.KEY_F5)) {
                if (!БоряКамера.былоПереключение) {
                    БоряКамера.былоПереключение = true;
                    БоряКамера.переключить(игра);
                }
            }
            else {
                БоряКамера.былоПереключение = false;
            }
        }
        catch (RuntimeException e) {
            McFriend.LOGGER.warn("КАМЕРА | ошибка в тике: {}", e.toString());
            БоряКамера.выйти(игра);
        }
    }

    private static boolean былоПереключение;

    /**
     * Нужно ли скрыть модель этой сущности. Только для первого лица и только для
     * того Бори, в глазах которого стоит камера: тело, голова, лицо, броня и
     * реплики не должны загораживать обзор. Флаг клиентский — ни невидимость
     * сущности, ни синхронизированные данные сервера не меняются.
     */
    public static boolean скрыть(Entity кто) {
        return активно && режим == 0 && кто != null && кто == цель;
    }

    private static boolean нажата(net.minecraft.client.KeyMapping клавиша) {
        return клавиша != null && клавиша.isDown();
    }

    private static boolean нажата(int код) {
        return InputConstants.isKeyDown(код);
    }

    /** Перед ванильной интерполяцией кадра копируем обе точки из того же тика сущности. */
    public static void обновитьПоложение(Entity камера, float стараяВысота, float высота) {
        if (!активно || камера != стенд) {
            return;
        }
        Vec3 глаза = цель.getEyePosition();
        // Camera читает xo/yo/zo, а рендер сущностей — xOld/yOld/zOld.
        // Вычитаем именно те высоты, которые Camera прибавит к этим точкам.
        Vec3 раньше = new Vec3(цель.xo, цель.yo + цель.getEyeHeight() - стараяВысота, цель.zo);
        стенд.setOldPosAndRot(раньше, цель.yHeadRotO, цель.xRotO);
        стенд.setPos(глаза.x, глаза.y - высота, глаза.z);
        стенд.setYRot(цель.getYHeadRot());
        стенд.setXRot(цель.getXRot());
        стенд.yHeadRotO = стенд.yBodyRotO = цель.yHeadRotO;
        стенд.yHeadRot = стенд.yBodyRot = цель.getYHeadRot();
    }
}
