package com.example.titanarms;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(TitanArms.ID)
public class TitanArms {
    public static final String ID = "titanarms";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);

    public static final RegistryObject<Item> SCYTHE = ITEMS.register("verdict_scythe",
            () -> new ScytheItem(Tiers.NETHERITE, 5, -2.8f, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> HAMMER = ITEMS.register("lens_hammer",
            () -> new HammerItem(Tiers.NETHERITE, 8, -3.2f, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> BLADE = ITEMS.register("glitch_blade",
            () -> new GlitchBladeItem(Tiers.NETHERITE, 4, -2.4f, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> BASS = ITEMS.register("bass_breaker",
            () -> new BassItem(Tiers.NETHERITE, 6, -3.0f, new Item.Properties().fireResistant()));

    public static final RegistryObject<EntityType<ThrownScythe>> THROWN = ENTITIES.register("thrown_scythe",
            () -> EntityType.Builder.<ThrownScythe>of(ThrownScythe::new, MobCategory.MISC)
                    .sized(1.2f, 0.4f).clientTrackingRange(8).updateInterval(1)
                    .build("thrown_scythe"));

    public TitanArms() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        bus.addListener(this::addToTab);
    }

    private void addToTab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.COMBAT) {
            e.accept(SCYTHE.get());
            e.accept(HAMMER.get());
            e.accept(BLADE.get());
            e.accept(BASS.get());
        }
    }
}
