package com.example.funitems;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FunItemsMod implements ModInitializer {
    public static final String MOD_ID = "funitems";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Item TRAPKA = registerItem("trapka", new Item(new Item.Settings()) {
        @Override
        public ActionResult use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                BlockPos center = user.getBlockPos();
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos pos = center.add(dx, dy, dz);
                            if (!world.getBlockState(pos).isAir()) {
                                world.breakBlock(pos, true, user);
                            }
                        }
                    }
                }
                world.playSound(null, center, SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.8f, 1.2f);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return ActionResult.SUCCESS;
        }
    });

    public static final Item PLAST = registerItem("plast", new Item(new Item.Settings()) {
        @Override
        public ActionResult use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                BlockPos base = user.getBlockPos().offset(user.getHorizontalFacing(), 2);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        BlockPos pos = base.add(dx, dy, 0);
                        if (world.getBlockState(pos).isAir()) {
                            world.setBlockState(pos, net.minecraft.block.Blocks.COBBLESTONE.getDefaultState());
                        }
                    }
                }
                world.playSound(null, base, SoundEvents.BLOCK_STONE_PLACE, SoundCategory.PLAYERS, 1.0f, 1.0f);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return ActionResult.SUCCESS;
        }
    });

    public static final Item DISORIENTATION = registerItem("disorientation", new Item(new Item.Settings()) {
        @Override
        public ActionResult use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                Box area = new Box(user.getBlockPos()).expand(6.0);
                for (PlayerEntity target : world.getEntitiesByClass(PlayerEntity.class, area, p -> p != user)) {
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 160, 0));
                    target.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 100, 0));
                }
                world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ILLUSIONER_CAST_SPELL, SoundCategory.PLAYERS, 1.0f, 1.0f);
                if (!user.getAbilities().creativeMode) {
                    stack.decrement(1);
                }
            }
            return ActionResult.SUCCESS;
        }
    });

    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name), item);
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.addAfter(Items.END_CRYSTAL, TRAPKA, PLAST, DISORIENTATION);
        });
        LOGGER.info("FunItemsMod initialized!");
    }
}
