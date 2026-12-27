package net.nsm_se.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.nsm_se.NsmSeMod;
import net.nsm_se.restriction.RestrictionRule;
import net.nsm_se.restriction.Restrictions;
import net.nsm_se.restriction.SyncedSettings;

import java.util.Map;

public record SyncRulesPayload(Map<Identifier, RestrictionRule> rules, SyncedSettings settings) implements CustomPayload {

    public static final Id<SyncRulesPayload> ID = new Id<>(NsmSeMod.id("sync_rules"));

    private static final Codec<SyncRulesPayload> DATA_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Identifier.CODEC, RestrictionRule.CODEC).fieldOf("rules").forGetter(SyncRulesPayload::rules),
            SyncedSettings.CODEC.fieldOf("settings").forGetter(SyncRulesPayload::settings)
    ).apply(instance, SyncRulesPayload::new));

    public static final PacketCodec<RegistryByteBuf, SyncRulesPayload> CODEC = PacketCodecs.codec(DATA_CODEC).cast();

    public static SyncRulesPayload current() {
        return new SyncRulesPayload(Restrictions.serverRules(), SyncedSettings.of(NsmSeMod.config()));
    }

    public void apply() {
        Restrictions.setClient(rules, settings);
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
