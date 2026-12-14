package org.betterx.betterend.integration;

import org.betterx.bclib.api.v2.ModIntegrationAPI;
import org.betterx.bclib.integration.ModIntegration;
import org.betterx.betterend.integration.byg.BYGIntegration;

public class Integrations {
    public static final ModIntegration BYG = ModIntegrationAPI.register(new BYGIntegration());
    public static final ModIntegration FLAMBOYANT_REFABRICATED = ModIntegrationAPI.register(new FlamboyantRefabricatedIntegration());
    public static final ModIntegration DYE_DEPOT = ModIntegrationAPI.register(new DyeDepotIntegration());

    public static void init() {
        // Initialize the integration registrations.
    }
}
