package com.example.camerafollower;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class CameraFollowerClient implements ClientModInitializer {
    private final CameraFollower follower = new CameraFollower();
    private KeyBinding toggleKey;
    private boolean enabled;
    private CameraFollower.Result last = null;

    // Training defaults. Edit these values or expose them through a config screen.
    private double radius = 8.0;
    private double smooth = 0.20;
    private double deadzone = 0.5;
    private int reactionDelay = 4;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.camera_follower.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.camera_follower"
        ));

        follower.configure(radius, smooth, deadzone, reactionDelay);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal(
                            "Camera Follower training: " + (enabled ? "ON" : "OFF")), true);
                }
            }

            if (!enabled || client.player == null || client.world == null) {
                return;
            }

            Entity target = findNearestOtherPlayer(client);
            if (target == null) {
                last = null;
                return;
            }

            last = follower.update(target,
                    client.player.getYaw(),
                    client.player.getPitch(),
                    client.player.getEyePos());

            if (last.active()) {
                System.out.printf(
                        "[CameraFollower] target=%s distance=%.2f current=(%.2f, %.2f) planned=(%.2f, %.2f) step=(%.3f, %.3f) delay=%d%n",
                        target.getName().getString(),
                        last.distance(),
                        client.player.getYaw(), client.player.getPitch(),
                        last.plannedYaw(), last.plannedPitch(),
                        last.yawStep(), last.pitchStep(),
                        last.delayRemaining()
                );
            }
        });
    }

    private Entity findNearestOtherPlayer(MinecraftClient client) {
        PlayerEntity self = client.player;
        if (self == null || client.world == null) return null;

        return client.world.getPlayers().stream()
                .filter(player -> player != self && !player.isRemoved())
                .filter(player -> self.squaredDistanceTo(player) <= radius * radius)
                .min((a, b) -> Double.compare(
                        self.squaredDistanceTo(a), self.squaredDistanceTo(b)))
                .orElse(null);
    }
}
