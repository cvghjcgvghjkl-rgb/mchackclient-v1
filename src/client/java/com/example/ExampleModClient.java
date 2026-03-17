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
        // 1. Tuş Ataması: 'K' tuşu modu açar/kapatır
        KeyBinding toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.mchack.toggle", 
            InputUtil.Type.KEYSYM, 
            GLFW.GLFW_KEY_K, 
            "category.mchack.client"
        ));

        // 2. Her Tick'te Çalışacak Döngü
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
                // Hız hilesi
                if (speedAttr != null) {
                    speedAttr.setBaseValue(genesisSpeed);
                }

                // Auto-Jump (Önünde engel varsa ve yerdeyse zıpla)
                if (client.player.horizontalCollision && client.player.isOnGround()) {
                    client.player.jump();
                }
            } else {
                // Mod kapalıyken hızı normale döndür (0.1 varsayılan)
                if (speedAttr != null && speedAttr.getBaseValue() != 0.1) {
                    speedAttr.setBaseValue(0.1);
                }
            }
        });
    }
}
