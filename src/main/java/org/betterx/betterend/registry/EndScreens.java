package org.betterx.betterend.registry;

import org.betterx.betterend.client.gui.EndStoneSmelterMenu;
import org.betterx.betterend.client.gui.EndStoneSmelterScreen;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

public class EndScreens {
    public static void register(RegisterEvent event) {
        MenuScreens.ScreenConstructor<EndStoneSmelterMenu, EndStoneSmelterScreen> constructor = EndStoneSmelterScreen::new;
        event.register(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(EndMenuTypes.END_STONE_SMELTER),
                () -> constructor);
    }
}
