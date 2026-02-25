package com.example.autostunslam;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AutoStunSlamMod implements ModInitializer {
    private static final Set<UUID> COMBO_IN_PROGRESS = ConcurrentHashMap.newKeySet();

    @Override
    public void onInitialize() {
        AttackEntityCallback.EVENT.register((player, world, hand, target, hitResult) -> {
            if (world.isClient) {
                return ActionResult.PASS;
            }
            if (!(target instanceof LivingEntity living)) {
                return ActionResult.PASS;
            }
            if (!isShielding(living)) {
                return ActionResult.PASS;
            }
            if (COMBO_IN_PROGRESS.contains(player.getUuid())) {
                return ActionResult.PASS; // avoid recursion when we trigger our own attacks
            }

            PlayerInventory inv = player.getInventory();
            int axeSlot = findAxeSlot(inv);
            int maceSlot = findMaceSlot(inv);
            if (axeSlot == -1 || maceSlot == -1) {
                return ActionResult.PASS; // missing required tools
            }

            int selectedSlot = inv.selectedSlot;
            UUID id = player.getUuid();
            COMBO_IN_PROGRESS.add(id);

            // Axe swing to disable the shield
            swap(inv, selectedSlot, axeSlot);
            player.attack(target);
            swap(inv, selectedSlot, axeSlot);

            // Schedule mace follow-up next tick to ensure shield disable takes effect
            if (player.getServer() != null) {
                player.getServer().execute(() -> {
                    try {
                        if (!target.isAlive()) {
                            return;
                        }
                        swap(inv, selectedSlot, maceSlot);
                        player.attack(target);
                        swap(inv, selectedSlot, maceSlot);
                    } finally {
                        COMBO_IN_PROGRESS.remove(id);
                    }
                });
            } else {
                // Fallback for safety: run immediately
                swap(inv, selectedSlot, maceSlot);
                player.attack(target);
                swap(inv, selectedSlot, maceSlot);
                COMBO_IN_PROGRESS.remove(id);
            }

            return ActionResult.SUCCESS; // consume original attack
        });
    }

    private static boolean isShielding(LivingEntity entity) {
        ItemStack active = entity.getActiveItem();
        return entity.isBlocking() && active.isOf(Items.SHIELD);
    }

    private static int findAxeSlot(PlayerInventory inv) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isIn(ItemTags.AXES)) {
                return i;
            }
        }
        return -1;
    }

    private static int findMaceSlot(PlayerInventory inv) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(Items.MACE)) {
                return i;
            }
        }
        return -1;
    }

    private static void swap(PlayerInventory inv, int a, int b) {
        if (a == b) {
            return;
        }
        ItemStack first = inv.getStack(a);
        inv.setStack(a, inv.getStack(b));
        inv.setStack(b, first);
    }
}
