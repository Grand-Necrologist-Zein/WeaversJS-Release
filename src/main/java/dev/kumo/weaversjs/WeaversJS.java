package dev.kumo.weaversjs;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Forge marker. KubeJS discovers the recipe plugin from its own class list on both sides. */
@Mod("weaversjs")
public final class WeaversJS {
    /** Bind the opt-in serializers to the mod bus before Forge freezes its registries. */
    public WeaversJS() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        QualityCrafting.SERIALIZERS.register(bus);
        DyeTableSession.MENUS.register(bus);
        SettlementFaults.register();
        DyeTableSession.register();
        bus.addListener(IntegrityCompletion::subscribe);
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent setup) ->
            setup.enqueueWork(() -> {
                String effects = DyeEffects.load();
                String stencils = StencilRegistration.register();
                SharedDefinitions.register(effects, stencils);
            }));
        DurabilitySession.register();
        PigmentRules.register();
        ManufacturingEvents.registerForge();
        VampirismPolicy.register();
        AbilityPolicy.register();
        ArmorBoxOpening.register();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientDurability::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) ->
                setup.enqueueWork(ClientVisualOptions::load));
            ClientStencilTextures.register(bus);
            ClientDyeEffects.register(bus);
            ClientArmorBox.register();
            bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent setup) ->
                setup.enqueueWork(() -> {
                    net.minecraft.client.gui.screens.MenuScreens.m_96206_(DyeTableSession.MENU.get(),SettledDyeScreen::new);
                    net.minecraft.client.gui.screens.MenuScreens.m_96206_(DyeTableSession.BARREL.get(),
                        xox.labvorty.weaversparadise.gui.screen.DyeingScreen::new);
                }));
        });
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
