package ru.astral.looks.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.astral.looks.AstralLooks;
import ru.astral.looks.item.EclipseTetherItem;
import ru.astral.looks.item.ShiftGlassItem;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AstralLooks.MOD_ID);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AstralLooks.MOD_ID);

    public static final RegistryObject<Item> ECLIPSE_TETHER = ITEMS.register("eclipse_tether",
            () -> new EclipseTetherItem(Tiers.NETHERITE, 5, -2.2f, new Item.Properties()));

    public static final RegistryObject<Item> SHIFT_GLASS = ITEMS.register("shift_glass",
            () -> new ShiftGlassItem(new Item.Properties().stacksTo(1).durability(1850)));

    public static final RegistryObject<CreativeModeTab> ASTRAL_TAB = CREATIVE_TABS.register("astral_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.astrallooks"))
                    .icon(() -> new ItemStack(ECLIPSE_TETHER.get()))
                    .displayItems((params, output) -> {
                        output.accept(ECLIPSE_TETHER.get());
                        output.accept(SHIFT_GLASS.get());
                    })
                    .build());
}
