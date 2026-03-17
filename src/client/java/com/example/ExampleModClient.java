package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import org.lwjgl.glfw.GLFW;

public class ExampleMod implements ClientModInitializer {
    public static boolean isEnabled = false;
    public static float genesisSpeed = 0.4f;

    @Override
    public void onInitializeClient() {
        KeyBinding toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.mchack.toggle", 
            InputUtil.Type.KEYSYM, 
            GLFW.GLFW_KEY_K, 
            "category.mchack.client"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            // Tuşa basıldı mı kontrol et
            while (toggleKey.wasPressed()) {
                isEnabled = !isEnabled;
                
                
                String durumMesaji = isEnabled ? "§aAKTIF" : "§cKAPALI";
                client.player.sendMessage(Text.literal("§6[MCHackClient] §fGenesis Modu: " + durumMesaji), false);
            }

            // 3. Mod Aktifse Özellikleri Uygula
            EntityAttributeInstance speedAttr = client.player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
            
            if (isEnabled) {
                if (speedAttr != null) {
                    speedAttr.setBaseValue(genesisSpeed);
                }

                if (client.player.horizontalCollision && client.player.isOnGround()) {
                    client.player.jump();
                }
            } else {
                if (speedAttr != null && speedAttr.getBaseValue() != 0.1) {
                    speedAttr.setBaseValue(0.1);
                }
            }
        });
    }
}
