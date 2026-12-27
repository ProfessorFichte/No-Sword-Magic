package net.nsm_se.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.nsm_se.NsmSeMod;
import net.nsm_se.network.SyncRulesPayload;
import net.nsm_se.restriction.RuleLoader;

public final class NsmSeModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NsmSeMod.init();

        PayloadTypeRegistry.playS2C().register(SyncRulesPayload.ID, SyncRulesPayload.CODEC);
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new FabricRuleLoader());
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            if (ServerPlayNetworking.canSend(player, SyncRulesPayload.ID)) {
                ServerPlayNetworking.send(player, SyncRulesPayload.current());
            }
        });
    }

    private static final class FabricRuleLoader implements SimpleSynchronousResourceReloadListener {
        private final RuleLoader loader = new RuleLoader();

        @Override
        public Identifier getFabricId() {
            return NsmSeMod.id("restrictions");
        }

        @Override
        public void reload(ResourceManager manager) {
            loader.reload(manager);
        }
    }
}
