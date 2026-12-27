package net.nsm_se.config;

public class NsmConfig {
    public boolean enabled = true;
    public boolean hide_restricted_spells = true;
    public MatchMode spell_match_mode = MatchMode.ANY;
    public boolean legacy_tag_pairs = true;
    public boolean creative_bypass = false;
    public boolean allow_built_in_weapon_spells = true;
    public boolean replace_access_tooltip = true;
    public TooltipSource access_tooltip_source = TooltipSource.EXCLUSIVE_RULES;
    public boolean show_requirement_tooltip = true;

    public enum MatchMode {
        ANY,
        ALL
    }

    public enum TooltipSource {
        EXCLUSIVE_RULES,
        ALL_RULES
    }
}
