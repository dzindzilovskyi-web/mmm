package com.example.armorglow.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void armorglow$render(DrawContext ctx, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;

        float tp = tickCounter.getTickProgress(false);

        Vec3d cam = mc.player.getCameraPosVec(tp);
        double yaw = Math.toRadians(mc.player.getYaw(tp));
        double pitch = Math.toRadians(mc.player.getPitch(tp));
        double cp = Math.cos(pitch);
        Vec3d fwd = new Vec3d(-Math.sin(yaw) * cp, -Math.sin(pitch), Math.cos(yaw) * cp);
        Vec3d right = new Vec3d(-Math.cos(yaw), 0.0, -Math.sin(yaw));
        Vec3d up = right.crossProduct(fwd);

        double fov = mc.options.getFov().getValue();
        double f = 1.0 / Math.tan(Math.toRadians(fov) / 2.0);
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        TextRenderer tr = mc.textRenderer;

        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;

            Vec3d feet = p.getLerpedPos(tp);
            Vec3d top = new Vec3d(feet.x, feet.y + p.getHeight() + 0.4, feet.z);
            Vec3d d = top.subtract(cam);
            double dist = d.length();
            if (dist > 256) continue;

            double z = d.dotProduct(fwd);
            if (z < 0.3) continue;
            double x = d.dotProduct(right);
            double y = d.dotProduct(up);

            double sx = w / 2.0 + (x / z) * f * (h / 2.0);
            double sy = h / 2.0 - (y / z) * f * (h / 2.0);
            if (sx < -200 || sx > w + 200 || sy < -200 || sy > h + 200) continue;

            List<String> lines = new ArrayList<>();
            lines.add(p.getName().getString() + "  " + Math.round(dist) + "m");
            EquipmentSlot[] slots = {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
            };
            boolean any = false;
            for (EquipmentSlot s : slots) {
                ItemStack st = p.getEquippedStack(s);
                if (!st.isEmpty()) {
                    lines.add(st.getName().getString());
                    any = true;
                }
            }
            if (!any) lines.add("Без брони");

            int lineH = 10;
            int maxW = 0;
            for (String l : lines) maxW = Math.max(maxW, tr.getWidth(l));

            int boxH = lines.size() * lineH + 2;
            int x0 = (int) sx - maxW / 2 - 2;
            int y0 = (int) sy - boxH;
            ctx.fill(x0, y0, x0 + maxW + 4, y0 + boxH, 0x99000000);

            for (int i = 0; i < lines.size(); i++) {
                String l = lines.get(i);
                int color = i == 0 ? 0xFFFF5555 : 0xFFFFFFFF;
                ctx.drawTextWithShadow(tr, l, (int) sx - tr.getWidth(l) / 2, y0 + 2 + i * lineH, color);
            }
        }
    }
}
