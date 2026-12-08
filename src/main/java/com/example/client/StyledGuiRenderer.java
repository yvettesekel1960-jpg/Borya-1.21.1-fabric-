package com.example.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.List;
import java.util.Random;

public class StyledGuiRenderer {
    public static final Identifier HEART_RED = Identifier.ofVanilla("hud/heart/full");
    public static final Identifier HEART_BLUE = Identifier.of("mymod", "textures/gui/blue_heart.png");

    public static void drawOrnateWindow(DrawContext context, int x, int y, int w, int h) {
        // Светлый перламутровый градиент внутри окна
        context.fillGradient(x + 6, y + 24, x + w - 6, y + h - 6, 0xD8E2E8F8, 0xD8C7D2FE);
        // Мягкое радужное свечение по центру
        context.fillGradient(x + 24, y + 36, x + w - 24, y + h - 20, 0x55F5D0FE, 0x55BAE6FD);

        // Внешняя темная и золотая рама
        context.drawBorder(x, y, w, h, 0xFF1E1B2E);
        context.drawBorder(x + 1, y + 1, w - 2, h - 2, 0xFFD4AF37);
        context.drawBorder(x + 2, y + 2, w - 4, h - 4, 0xFFFDE047);
        // Внутренняя сапфировая вставка
        context.drawBorder(x + 3, y + 3, w - 6, h - 6, 0xFF1D4ED8);
        context.drawBorder(x + 4, y + 4, w - 8, h - 8, 0xFF3B82F6);
        context.drawBorder(x + 5, y + 5, w - 10, h - 10, 0xFFD4AF37);

        // Верхняя плашка заголовка
        context.fill(x + 3, y + 3, x + w - 3, y + 23, 0xFF1B1E2E);
        context.fill(x + 3, y + 22, x + w - 3, y + 24, 0xFFD4AF37);

        // Декоративные "крылышки" по углам
        drawCornerWing(context, x - 3, y - 3, true, true);
        drawCornerWing(context, x + w - 9, y - 3, false, true);
        drawCornerWing(context, x - 3, y + h - 9, true, false);
        drawCornerWing(context, x + w - 9, y + h - 9, false, false);

        // Самоцветы по центру верхней и нижней рамки
        drawGem(context, x + w / 2 - 4, y + 21, 0xFF3B82F6, 0xFF93C5FD);
        drawGem(context, x + w / 2 - 4, y + h - 6, 0xFFEF4444, 0xFFFCA5A5);
    }

    private static void drawCornerWing(DrawContext context, int cx, int cy, boolean left, boolean top) {
        int dirX = left ? 1 : -1;
        int dirY = top ? 1 : -1;
        context.fill(cx, cy, cx + 12, cy + 12, 0xFF92400E);
        context.fill(cx + 1, cy + 1, cx + 11, cy + 11, 0xFFD4AF37);
        context.fill(cx + 2, cy + 2, cx + 10, cy + 10, 0xFFFDE047);
        drawGem(context, cx + 3 + dirX, cy + 3 + dirY, 0xFFDC2626, 0xFFFCA5A5);
    }

    private static void drawGem(DrawContext context, int gx, int gy, int mainColor, int highlight) {
        context.fill(gx, gy, gx + 6, gy + 6, 0xFF1E1B2E);
        context.fill(gx + 1, gy + 1, gx + 5, gy + 5, mainColor);
        context.fill(gx + 1, gy + 1, gx + 3, gy + 3, highlight);
    }

    public static void populateHearts(List<FloatingHeart> hearts, Random random, int count, int spreadX, int spreadY) {
        if (!hearts.isEmpty()) return;
        for (int i = 0; i < count; i++) {
            hearts.add(new FloatingHeart(
                    (random.nextDouble() - 0.5) * spreadX,
                    (random.nextDouble() - 0.5) * spreadY,
                    0.035f + random.nextFloat() * 0.035f,
                    random.nextFloat() * 6.28f,
                    i % 2 == 0
            ));
        }
    }

    public static void renderHearts(DrawContext context, List<FloatingHeart> hearts, int centerX, int centerY) {
        for (FloatingHeart h : hearts) {
            h.phase += h.speed;
            int hx = (int) (centerX + h.x + MathHelper.sin(h.phase) * 4);
            int hy = (int) (centerY + h.y + MathHelper.cos(h.phase) * 3);

            if (MathHelper.sin(h.phase * 2f) > 0.7f) {
                context.fill(hx + 7, hy - 3, hx + 8, hy - 2, 0xFFFFFFFF);
            }

            if (h.isBlue) {
                context.drawTexture(HEART_BLUE, hx - 4, hy - 4, 0, 0, 9, 9, 9, 9);
            } else {
                context.drawGuiTexture(HEART_RED, hx - 4, hy - 4, 9, 9);
            }
        }
    }

    public static class FloatingHeart {
        public double x, y;
        public float speed, phase;
        public boolean isBlue;

        public FloatingHeart(double x, double y, float speed, float phase, boolean isBlue) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.phase = phase;
            this.isBlue = isBlue;
        }
    }
}
