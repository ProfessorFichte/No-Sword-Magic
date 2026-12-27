package net.nsm_se.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.nsm_se.NsmSeMod;
import net.nsm_se.network.SyncRulesPayload;
import net.nsm_se.restriction.RuleLoader;

@Mod(NsmSeMod.MOD_ID)
public final class NsmSeNeoForge {
    public NsmSeNeoForge(IEventBus modBus) {
        NsmSeMod.init();

        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").optional()
                .playToClient(SyncRulesPayload.ID, SyncRulesPayload.CODEC, (payload, context) -> context.enqueueWork(payload::apply)));
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, event -> event.addListener(new RuleLoader()));
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> event.getRelevantPlayers().forEach(player -> {
            if (player.networkHandler.hasChannel(SyncRulesPayload.ID)) {
                player.networkHandler.send(SyncRulesPayload.current());
            }
        }));

        if (FMLEnvironment.dist == Dist.CLIENT) {
            NsmSeNeoForgeClient.init();
        }
    }
}
