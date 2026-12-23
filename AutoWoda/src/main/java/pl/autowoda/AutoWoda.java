package pl.autowoda;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class AutoWoda implements ClientModInitializer {
    private boolean enabled = false;
    private boolean oldPauseOnLostFocus = true;

    @Override
    public void onInitializeClient() {
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "AutoWoda on/off", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "AutoWoda"));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                setEnabled(client, !enabled);
            }
            if (!enabled) return;
            if (client.player == null || !client.player.isAlive()) {
                setEnabled(client, false);
                return;
            }
            // trzymaj prawy przycisk: picie, potem napelnienie pustej butelki
            client.options.useKey.setPressed(true);
        });
    }

    private void setEnabled(MinecraftClient client, boolean value) {
        enabled = value;
        if (value) {
            // bez tego alt+tab otwiera menu pauzy
            oldPauseOnLostFocus = client.options.pauseOnLostFocus;
            client.options.pauseOnLostFocus = false;
        } else {
            client.options.pauseOnLostFocus = oldPauseOnLostFocus;
            client.options.useKey.setPressed(false);
        }
        if (client.player != null) {
            client.player.sendMessage(Text.literal("AutoWoda: " + (value ? "ON" : "OFF")), true);
        }
    }
}
