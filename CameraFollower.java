package com.example.camerafollower;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Computes a smoothed camera-angle plan for training/visualization.
 * It deliberately does not write yaw/pitch to the player or camera.
 */
public final class CameraFollower {
    private double smooth = 0.20;
    private double deadzone = 0.5;
    private double radius = 8.0;
    private int reactionDelay = 0;

    private int delayTicks;
    private float plannedYaw;
    private float plannedPitch;
    private boolean initialized;

    public void configure(double radius, double smooth, double deadzone, int reactionDelay) {
        this.radius = Math.max(0.1, radius);
        this.smooth = MathHelper.clamp(smooth, 0.0, 1.0);
        this.deadzone = Math.max(0.0, deadzone);
        this.reactionDelay = Math.max(0, reactionDelay);
    }

    public Result update(Entity target, float currentYaw, float currentPitch, Vec3d origin) {
        if (target == null || origin == null) {
            initialized = false;
            delayTicks = 0;
            return Result.inactive();
        }

        Vec3d delta = target.getBoundingBox().getCenter().subtract(origin);
        double distance = delta.length();
        if (distance > radius || distance < 1.0E-6) {
            initialized = false;
            delayTicks = 0;
            return Result.outOfRange(distance);
        }

        float targetYaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(delta.y,
                Math.sqrt(delta.x * delta.x + delta.z * delta.z)));

        if (!initialized) {
            plannedYaw = currentYaw;
            plannedPitch = currentPitch;
            initialized = true;
            delayTicks = reactionDelay;
        }

        if (delayTicks > 0) {
            delayTicks--;
            return new Result(true, true, distance, targetYaw, targetPitch,
                    plannedYaw, plannedPitch, 0.0f, 0.0f, delayTicks);
        }

        float yawDelta = MathHelper.wrapDegrees(targetYaw - plannedYaw);
        float pitchDelta = targetPitch - plannedPitch;

        if (Math.abs(yawDelta) < deadzone && Math.abs(pitchDelta) < deadzone) {
            return new Result(true, false, distance, targetYaw, targetPitch,
                    plannedYaw, plannedPitch, 0.0f, 0.0f, 0);
        }

        float yawStep = yawDelta * (float) smooth;
        float pitchStep = pitchDelta * (float) smooth;
        plannedYaw += yawStep;
        plannedPitch = MathHelper.clamp(plannedPitch + pitchStep, -90.0f, 90.0f);

        return new Result(true, false, distance, targetYaw, targetPitch,
                plannedYaw, plannedPitch, yawStep, pitchStep, 0);
    }

    public record Result(boolean active, boolean waiting, double distance,
                         float targetYaw, float targetPitch,
                         float plannedYaw, float plannedPitch,
                         float yawStep, float pitchStep, int delayRemaining) {
        static Result inactive() {
            return new Result(false, false, 0, 0, 0, 0, 0, 0, 0, 0);
        }

        static Result outOfRange(double distance) {
            return new Result(false, false, distance, 0, 0, 0, 0, 0, 0, 0);
        }
    }
}
