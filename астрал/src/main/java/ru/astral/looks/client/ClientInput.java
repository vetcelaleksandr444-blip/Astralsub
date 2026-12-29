package ru.astral.looks.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;
import ru.astral.looks.item.EclipseTetherItem;
import ru.astral.looks.item.ShiftGlassItem;
import ru.astral.looks.network.Net;
import ru.astral.looks.network.UseAbilityPacket;

public class ClientInput {
    public static final KeyMapping ABILITY_Z = new KeyMapping(
            "key.astrallooks.ability_z",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            "key.categories.astrallooks"
    );

    public static void register() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientInput::onRegisterKeys);
        MinecraftForge.EVENT_BUS.register(ClientInput.class);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(ABILITY_Z);
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        if (ABILITY_Z.consumeClick()) {
            var held = mc.player.getMainHandItem().getItem();
            if ((held instanceof EclipseTetherItem || held instanceof ShiftGlassItem)
                    && !mc.player.getCooldowns().isOnCooldown(held)) {
                Net.sendToServer(new UseAbilityPacket(1));
            }
        }
    }
}
