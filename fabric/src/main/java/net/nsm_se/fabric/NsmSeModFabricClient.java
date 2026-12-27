package net.nsm_se.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.nsm_se.network.SyncRulesPayload;
import net.nsm_se.restriction.Restrictions;

public final class NsmSeModFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SyncRulesPayload.ID, (payload, context) -> payload.apply());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Restrictions.clearClient());
    }
}
