package com.example.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AnimationGalleryScreen extends Screen {
    private final Screen parent;
    private final List<AnimationCard> cards = new ArrayList<>();
    private final List<StyledGuiRenderer.FloatingHeart> hearts = new ArrayList<>();
    private final Random random = new Random();

    private static final String[] ANIMATION_NAMES = {"wave", "dance", "celebrate", "spin"};
    private int frameX, frameY;
    private final int frameWidth = 306, frameHeight = 194;

    public AnimationGalleryScreen(Screen parent) {
        super(Text.literal("MOD OPTIONS"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.frameX = (this.width - this.frameWidth) / 2;
        this.frameY = (this.height - this.frameHeight) / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), btn -> {
            if (this.client != null) this.client.setScreen(this.parent);
        }).dimensions(frameX + 6, frameY + 5, 16, 16).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("X"), btn -> this.close())
                .dimensions(frameX + frameWidth - 22, frameY + 5, 16, 16).build());

        cards.clear();
        int cardW = 64, cardH = 126, gap = 10;
        int startX = frameX + (frameWidth - (cardW * 4 + gap * 3)) / 2;
        int startY = frameY + 40;

        for (int i = 0; i < ANIMATION_NAMES.length; i++) {
            OtherClientPlayerEntity dummy = null;
            if (this.client != null && this.client.world != null && this.client.player != null) {
                dummy = new OtherClientPlayerEntity(this.client.world, this.client.player.getGameProfile());
                PlayerAnimationHelper.playAnimation(dummy, ANIMATION_NAMES[i]);
            }
            cards.add(new AnimationCard(startX + i * (cardW + gap), startY, cardW, cardH, ANIMATION_NAMES[i], dummy));
        }

        StyledGuiRenderer.populateHearts(hearts, random, 18, frameWidth - 30, frameHeight - 45);
    }

    @Override
    public void tick() {
        super.tick();
        for (AnimationCard card : cards) {
            if (card.dummy != null) {
                try {
                    card.dummy.tick();
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        StyledGuiRenderer.drawOrnateWindow(context, frameX, frameY, frameWidth, frameHeight);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.frameY + 9, 0xFFF8FAFC);

        super.render(context, mouseX, mouseY, delta);

        for (AnimationCard card : cards) {
            boolean hovered = card.isMouseOver(mouseX, mouseY);
            context.fill(card.x, card.y, card.x + card.w, card.y + card.h, hovered ? 0xDD283048 : 0xCC151824);
            context.drawBorder(card.x, card.y, card.w, card.h, hovered ? 0xFFFFD700 : 0xFFD4AF37);
            context.drawBorder(card.x + 1, card.y + 1, card.w - 2, card.h - 2, hovered ? 0xFF60A5FA : 0xFF3B82F6);
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(card.animationName),
                    card.x + card.w / 2, card.y + card.h - 12, hovered ? 0xFFFFD700 : 0xFFF8FAFC);

            if (card.dummy != null) {
                try {
                    InventoryScreen.drawEntity(context, card.x + 2, card.y + 4, card.x + card.w - 2, card.y + card.h - 16,
                            36, 0.0625F, mouseX, mouseY, card.dummy);
                } catch (Exception ignored) {
                }
            }
        }

        StyledGuiRenderer.renderHearts(context, hearts, this.width / 2, this.height / 2 + 8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (AnimationCard card : cards) {
                if (card.isMouseOver(mouseX, mouseY)) {
                    if (this.client != null && this.client.player != null) {
                        PlayerAnimationHelper.playAnimation(this.client.player, card.animationName);
                    }
                    this.close();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private record AnimationCard(int x, int y, int w, int h, String animationName, OtherClientPlayerEntity dummy) {
        boolean isMouseOver(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }
}
