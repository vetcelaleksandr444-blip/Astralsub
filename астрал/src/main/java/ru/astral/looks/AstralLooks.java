package ru.astral.looks;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ru.astral.looks.client.ClientInput;
import ru.astral.looks.network.Net;
import ru.astral.looks.registry.ModItems;

@Mod(AstralLooks.MOD_ID)
public class AstralLooks {
    public static final String MOD_ID = "astrallooks";

    public AstralLooks() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModItems.CREATIVE_TABS.register(modBus);
        Net.register();

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientInput::register);
    }
}
