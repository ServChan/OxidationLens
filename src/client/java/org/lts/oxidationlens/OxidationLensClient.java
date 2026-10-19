package org.lts.oxidationlens;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class OxidationLensClient implements ClientModInitializer {
    public static final String MOD_ID = "oxidationlens";
    public static final ModLog LOGGER = ModLog.root();
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "main"));

    public static KeyMapping SHOW_KEY;

    @Override
    public void onInitializeClient() {
        OxidationLensConfig.load();
        SHOW_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.oxidationlens.show", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(OxidationLensState.getInstance()::tick);
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "lens"),
                (graphics, tickCounter) -> OxidationLensHud.render(Minecraft.getInstance(), graphics));
        LOGGER.ready();
    }
}
