package com.wizardg.blockmimicry;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class MimicConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue PREVENT_UNBREAKABLE_BLOCKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLOCK_BLACKLIST;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        PREVENT_UNBREAKABLE_BLOCKS = builder
                .comment("Stops mimic blocks copying unbreakable blocks such as bedrock and barriers")
                .define("preventUnbreakableBlocks", true);

        BLOCK_BLACKLIST = builder
                .comment("Blocks that mimic blocks can't copy. Use block ids (\"minecraft:obsidian\") or block tags (\"#minecraft:logs\")")
                .defineListAllowEmpty("blockBlacklist", List.of(), () -> "minecraft:stone", MimicConfig::isValidEntry);

        SPEC = builder.build();
    }

    private static boolean isValidEntry(Object entry) {
        return entry instanceof String s && Identifier.tryParse(s.startsWith("#") ? s.substring(1) : s) != null;
    }

    public static boolean isAllowed(BlockState state) {
        if (PREVENT_UNBREAKABLE_BLOCKS.get() && state.getBlock().defaultDestroyTime() < 0) return false;

        for (String entry : BLOCK_BLACKLIST.get()) {
            if (entry.startsWith("#")) {
                if (state.is(TagKey.create(Registries.BLOCK, Identifier.parse(entry.substring(1))))) return false;
            } else if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(entry)) {
                return false;
            }
        }

        return true;
    }
}
