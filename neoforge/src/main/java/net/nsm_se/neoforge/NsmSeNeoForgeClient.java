package net.nsm_se.neoforge;

import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.nsm_se.restriction.Restrictions;

final class NsmSeNeoForgeClient {
    private NsmSeNeoForgeClient() {
    }

    static void init() {
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> Restrictions.clearClient());
    }
}
