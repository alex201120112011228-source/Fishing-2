package com.example.chubfishingexp;

import com.example.chubfishingexp.system.ChubFishingCompleteSystem;
import com.example.chubfishingexp.system.ChubFishingExpansionSystem;
import com.example.chubfishingexp.entity.EntityIzhPlaneta2;
import com.example.chubfishingexp.client.RenderIzhPlaneta2;
import com.example.chubfishingexp.client.RenderFishingSeat;
import com.example.chubfishingexp.client.RenderRodRest;
import com.example.chubfishingexp.entity.EntityFishingSeat;
import com.example.chubfishingexp.entity.EntityRodRest;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;

public class ClientProxy extends CommonProxy {
    private static final Map<String, KeyBinding> KEYS = new HashMap<>();

    @Override
    public void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityChub.class, RenderChub::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityIzhPlaneta2.class, RenderIzhPlaneta2::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityFishingSeat.class, RenderFishingSeat::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityRodRest.class, RenderRodRest::new);
        registerKey("strike_or_reel", Keyboard.KEY_R);
        registerKey("open_rig_gui", Keyboard.KEY_J);
        registerKey("open_comfort_gui", Keyboard.KEY_K);
        registerKey("quick_groundbait", Keyboard.KEY_G);
        registerKey("read_sonar", Keyboard.KEY_H);
        registerKey("store_rod_sidecar", Keyboard.KEY_V);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void registerKey(String name, int keyCode) {
        KeyBinding binding = new KeyBinding(
                "key.chubfishing." + name,
                keyCode,
                "key.categories.chubfishing");
        ClientRegistry.registerKeyBinding(binding);
        KEYS.put(name, binding);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (KEYS.get("strike_or_reel").isPressed()) {
            EntityPlayer player = Minecraft.getMinecraft().player;
            if (player != null) {
                ChubFishingExpansionSystem.sendAction(
                        ChubFishingExpansionSystem.getFight(player).biteAlert ? 1 : 2);
            }
        }
        if (KEYS.get("open_rig_gui").isPressed()) {
            ChubFishingCompleteSystem.openRigGui();
        }
        if (KEYS.get("open_comfort_gui").isPressed()) {
            ChubFishingExpansionSystem.openComfortGui();
        }
        if (KEYS.get("quick_groundbait").isPressed()) {
            ChubFishingExpansionSystem.sendAction(6);
        }
        if (KEYS.get("read_sonar").isPressed()) {
            ChubFishingExpansionSystem.sendAction(3);
        }
        if (KEYS.get("store_rod_sidecar").isPressed()) {
            ChubFishingExpansionSystem.sendAction(5);
        }
    }
}
