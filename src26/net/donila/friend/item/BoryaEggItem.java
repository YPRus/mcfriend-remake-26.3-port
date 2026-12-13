package net.donila.friend.item;

import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.Появление;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

/** Яйцо Бори: использовать, чтобы призвать Борю (или не использовать). */
public final class BoryaEggItem extends Item {
    public BoryaEggItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    public InteractionResult use(Level Level, Player user, InteractionHand InteractionHand) {
        ItemStack egg = user.getItemInHand(InteractionHand);
        if (Level.isClientSide()) {
            return InteractionResult.SUCCESS.heldItemTransformedTo(egg);
        }
        if (!(user instanceof ServerPlayer) || !(Level instanceof ServerLevel)) {
            return InteractionResult.FAIL;
        }
        ServerPlayer игрок = (ServerPlayer)user;

        // Повторное использование яйца не создаёт второго Борю. Проверяем все
        // измерения и сохранение мира: Боря мог остаться в верхнем мире, пока
        // игрок в аду или Крае, и его чанк может быть не загружен.
        if (Появление.ужеЕсть(игрок)) {
            игрок.sendSystemMessage(Component.literal(net.donila.friend.talk.Язык.т("Боря уже с тобой.",
                    net.donila.friend.talk.Язык.английский(игрок.clientInformation().language()))));
            return InteractionResult.FAIL;
        }

        BoryaEntity боря = Появление.появиться(игрок);
        if (боря == null) {
            return InteractionResult.FAIL;
        }
        Появление.закрепить(боря, игрок);
        боря.поздороваться(true);
        egg.shrink(1);
        Level.playSound(null, user.getX(), user.getY(), user.getZ(),
            SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.5f, 1.0f);
        игрок.sendSystemMessage(Component.literal(net.donila.friend.talk.Язык.т("Боря: ну всё, я здесь!",
                net.donila.friend.talk.Язык.английский(игрок.clientInformation().language()))));
        return InteractionResult.SUCCESS.heldItemTransformedTo(egg);
    }
}
