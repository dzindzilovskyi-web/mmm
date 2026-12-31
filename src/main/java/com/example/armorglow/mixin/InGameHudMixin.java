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

            // надетая броня: шлем, нагрудник, поножи, ботинки
            List<ItemStack> worn = new ArrayList<>();
            EquipmentSlot[] slots = {
                    EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
            };
            for (EquipmentSlot s : slots) {
                ItemStack st = p.getEquippedStack(s);
                if (!st.isEmpty()) worn.add(st);
            }

            String title = p.getName().getString() + "  " + Math.round(dist) + "m";
            String none = "Без брони";

            int titleW = tr.getWidth(title);
            int rowW = worn.isEmpty() ? tr.getWidth(none) : worn.size() * 18 - 2;
            int rowH = worn.isEmpty() ? 10 : 16;
            int boxW = Math.max(titleW, rowW) + 6;
            int boxH = 16 + rowH;

            int x0 = (int) sx - boxW / 2;
            int y0 = (int) sy - boxH;
            ctx.fill(x0, y0, x0 + boxW, y0 + boxH, 0x99000000);

            ctx.drawTextWithShadow(tr, title, (int) sx - titleW / 2, y0 + 3, 0xFFFF5555);

            int rowY = y0 + 3 + 10;
            if (worn.isEmpty()) {
                ctx.drawTextWithShadow(tr, none, (int) sx - rowW / 2, rowY, 0xFFFFFFFF);
            } else {
                int startX = (int) sx - rowW / 2;
                for (int i = 0; i < worn.size(); i++) {
                    ctx.drawItem(worn.get(i), startX + i * 18, rowY);
                }
            }
        }
    }
}
