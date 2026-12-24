package com.ahmad47eo.starterchest;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(StarterChestMod.MOD_ID)
public final class StarterChestMod {
    public static final String MOD_ID = "starterchest";

    public StarterChestMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("starterchest")
                .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    return placeStarterChest(player);
                })
        );
    }

    private int placeStarterChest(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos chestPos = player.blockPosition().relative(player.getDirection());

        if (!level.getBlockState(chestPos).canBeReplaced()) {
            chestPos = chestPos.above();
        }

        if (!level.getBlockState(chestPos).canBeReplaced()) {
            player.sendSystemMessage(Component.literal("There is no room to place the starter chest."));
            return 0;
        }

        BlockState chestState = Blocks.CHEST.defaultBlockState()
            .setValue(ChestBlock.FACING, player.getDirection().getOpposite());

        if (!level.setBlock(chestPos, chestState, 3)) {
            player.sendSystemMessage(Component.literal("Could not place the starter chest."));
            return 0;
        }

        if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
            player.sendSystemMessage(Component.literal("The chest could not be opened. Try again."));
            return 0;
        }

        add(chest, 0, enchanted(level, Items.NETHERITE_HELMET,
            new Enchant(Enchantments.PROTECTION, 4),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1),
            new Enchant(Enchantments.RESPIRATION, 3),
            new Enchant(Enchantments.AQUA_AFFINITY, 1)));

        add(chest, 1, enchanted(level, Items.NETHERITE_CHESTPLATE,
            new Enchant(Enchantments.PROTECTION, 4),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1)));

        add(chest, 2, enchanted(level, Items.NETHERITE_LEGGINGS,
            new Enchant(Enchantments.PROTECTION, 4),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1)));

        add(chest, 3, enchanted(level, Items.NETHERITE_BOOTS,
            new Enchant(Enchantments.PROTECTION, 4),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1),
            new Enchant(Enchantments.FEATHER_FALLING, 4),
            new Enchant(Enchantments.DEPTH_STRIDER, 3)));

        add(chest, 4, enchanted(level, Items.NETHERITE_PICKAXE,
            new Enchant(Enchantments.EFFICIENCY, 5),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1),
            new Enchant(Enchantments.FORTUNE, 3)));

        add(chest, 5, enchanted(level, Items.NETHERITE_AXE,
            new Enchant(Enchantments.EFFICIENCY, 5),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1)));

        add(chest, 6, enchanted(level, Items.NETHERITE_SHOVEL,
            new Enchant(Enchantments.EFFICIENCY, 5),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1)));

        add(chest, 7, enchanted(level, Items.NETHERITE_HOE,
            new Enchant(Enchantments.EFFICIENCY, 5),
            new Enchant(Enchantments.UNBREAKING, 3),
            new Enchant(Enchantments.MENDING, 1)));

        add(chest, 8, new ItemStack(Items.GOLDEN_APPLE, 32));
        add(chest, 9, new ItemStack(Items.COOKED_BEEF, 64));
        add(chest, 10, new ItemStack(Items.TOTEM_OF_UNDYING, 2));
        add(chest, 11, new ItemStack(Items.ENDER_PEARL, 16));
        add(chest, 12, new ItemStack(Items.TORCH, 64));
        add(chest, 13, new ItemStack(Items.OBSIDIAN, 64));
        add(chest, 14, new ItemStack(Items.COBBLESTONE, 64));
        add(chest, 15, new ItemStack(Items.OAK_PLANKS, 64));
        add(chest, 16, new ItemStack(Items.WATER_BUCKET));
        add(chest, 17, new ItemStack(Items.LAVA_BUCKET));
        add(chest, 18, new ItemStack(Items.CRAFTING_TABLE));
        add(chest, 19, new ItemStack(Items.ENDER_CHEST));
        add(chest, 20, new ItemStack(Items.SHIELD));
        add(chest, 21, new ItemStack(Items.ARROW, 64));
        add(chest, 22, new ItemStack(Items.EXPERIENCE_BOTTLE, 64));
        add(chest, 23, new ItemStack(Items.FIREWORK_ROCKET, 64));

        chest.setChanged();
        player.sendSystemMessage(Component.literal("Ultimate Starter Chest placed in front of you!"));
        return Command.SINGLE_SUCCESS;
    }

    private static void add(ChestBlockEntity chest, int slot, ItemStack stack) {
        chest.setItem(slot, stack);
    }

    private static ItemStack enchanted(ServerLevel level, Item item, Enchant... enchants) {
        ItemStack stack = new ItemStack(item);
        var enchantmentLookup = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);

        for (Enchant enchant : enchants) {
            Holder<Enchantment> holder = enchantmentLookup.getOrThrow(enchant.key());
            stack.enchant(holder, enchant.level());
        }

        return stack;
    }

    private record Enchant(net.minecraft.resources.ResourceKey<Enchantment> key, int level) {}
}
