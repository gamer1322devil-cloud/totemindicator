package com.example.totemindicator;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TotemIndicatorClient implements ClientModInitializer {
    private static boolean enabled = true;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
                dispatcher.register(ClientCommands.literal("totemindicator").executes(ctx -> {
                    enabled = !enabled;
                    ctx.getSource().sendFeedback(Component.literal(
                            "[Totem Indicator] The indicator is now " + (enabled ? "ON" : "OFF")));
                    return Command.SINGLE_SUCCESS;
                })));

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("totemindicator", "warning"),
                TotemIndicatorClient::extract);
    }

    private static boolean hasTotemInInventory(Minecraft mc) {
        Inventory inv = mc.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) return true;
        }
        return false;
    }

    private static void extract(GuiGraphicsExtractor g, DeltaTracker tracker) {
        Minecraft mc = Minecraft.getInstance();
        if (!enabled || mc.player == null || mc.screen != null) return;
        if (mc.player.isSpectator()) return;
        if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return;

        double t = System.currentTimeMillis() / 1000.0;
        float pulse = (float) (0.5 + 0.5 * Math.sin(t * 4.0));

        String title = "Totem not in Offhand!";
        String sub = hasTotemInInventory(mc) ? "Put it in your Offhand!" : "You have no Totem!";

        int w = Math.max(mc.font.width(title), mc.font.width(sub)) + 44;
        int h = 34;
        int x = (g.guiWidth() - w) / 2;
        int y = 20;

        int bgAlpha = 140 + (int) (40 * pulse);
        int borderAlpha = 150 + (int) (105 * pulse);
        int border = (borderAlpha << 24) | 0xFF3030;

        g.fill(x, y, x + w, y + h, (bgAlpha << 24) | 0x200000);
        g.fill(x, y, x + w, y + 1, border);
        g.fill(x, y + h - 1, x + w, y + h, border);
        g.fill(x, y, x + 1, y + h, border);
        g.fill(x + w - 1, y, x + w, y + h, border);

        g.item(new ItemStack(Items.TOTEM_OF_UNDYING), x + 8, y + 9);
        g.text(mc.font, title, x + 34, y + 7, 0xFFFF5555, true);
        g.text(mc.font, sub, x + 34, y + 19, 0xFFDDDDDD, true);
    }
                }
