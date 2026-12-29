package ru.astral.looks.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import ru.astral.looks.item.EclipseTetherItem;
import ru.astral.looks.item.ShiftGlassItem;

import java.util.function.Supplier;

public class UseAbilityPacket {
    private final int abilityId; // 1 = Z

    public UseAbilityPacket(int abilityId) {
        this.abilityId = abilityId;
    }

    public static void encode(UseAbilityPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.abilityId);
    }

    public static UseAbilityPacket decode(FriendlyByteBuf buf) {
        return new UseAbilityPacket(buf.readInt());
    }

    public static void handle(UseAbilityPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ServerPlayer player = ctx.getSender();
        if (player == null) return;

        ItemStack held = player.getMainHandItem();
        if (msg.abilityId == 1) {
            if (held.getItem() instanceof EclipseTetherItem) {
                EclipseTetherItem.triggerWebField(player);
                player.getCooldowns().addCooldown(held.getItem(), 500);
            } else if (held.getItem() instanceof ShiftGlassItem) {
                ShiftGlassItem.triggerSandVortex(player);
                player.getCooldowns().addCooldown(held.getItem(), 440);
            }
        }
        ctx.setPacketHandled(true);
    }
}
