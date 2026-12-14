package org.betterx.betterend.integration;

import org.betterx.bclib.api.v2.ModIntegrationAPI;
import org.betterx.bclib.integration.ModIntegration;

public class Integrations {
    public static final ModIntegration BYG = registerBygIntegration();
    public static final ModIntegration FLAMBOYANT_REFABRICATED = ModIntegrationAPI.register(new FlamboyantRefabricatedIntegration());
    public static final ModIntegration DYE_DEPOT = ModIntegrationAPI.register(new DyeDepotIntegration());
    private static ModIntegration registerBygIntegration() {
        try {
            Class<?> clazz = Class.forName("org.betterx.betterend.integration.byg.BYGIntegration");
            Object instance = clazz.getDeclaredConstructor().newInstance();
            if (instance instanceof ModIntegration integration) {
                return ModIntegrationAPI.register(integration);
            }
        } catch (ClassNotFoundException ignored) {
            return null;
        } catch (ReflectiveOperationException ex) {
            throw new RuntimeException("Failed to register BYG integration reflectively", ex);
        }
        return null;
    }

    public static void init() {
        // Initialize the integration registrations.
    }
}
