package org.betterx.betterend.registry;

import org.betterx.betterend.client.gui.EndStoneSmelterMenu;
import org.betterx.betterend.client.gui.EndStoneSmelterScreen;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class EndScreens {
    public static void register() {
        MenuScreens.ScreenConstructor<EndStoneSmelterMenu, EndStoneSmelterScreen> screen =
                EndStoneSmelterScreen::new;
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                BuiltInRegistries.MENU.getKey(EndMenuTypes.END_STONE_SMELTER), screen);
    }
}
