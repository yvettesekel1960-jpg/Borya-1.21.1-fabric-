package com.example.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AnimationsScreen extends Screen {
    private final List<StyledGuiRenderer.FloatingHeart> hearts = new ArrayList<>();
    private final Random random = new Random();
    private int frameX, frameY;
    private final int frameWidth = 246, frameHeight = 164;

    public AnimationsScreen() {
        super(Text.literal("MOD OPTIONS"));
    }

    @Override
    protected void init() {
        super.init();
        this.frameX = (this.width - this.frameWidth) / 2;
        this.frameY = (this.height - this.frameHeight) / 2;

        int btnW = 136, btnH = 26;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Animation's"), button -> {
            if (this.client != null) this.client.setScreen(new AnimationGalleryScreen(this));
        }).dimensions(this.width / 2 - btnW / 2, this.height / 2 - btnH / 2 + 4, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("X"), button -> this.close())
                .dimensions(this.frameX + this.frameWidth - 22, this.frameY + 5, 16, 16).build());

        StyledGuiRenderer.populateHearts(hearts, random, 16, 170, 95);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        StyledGuiRenderer.drawOrnateWindow(context, frameX, frameY, frameWidth, frameHeight);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.frameY + 9, 0xFFF8FAFC);

        int bx = this.width / 2 - 70;
        int by = this.height / 2 - 11;
        context.drawBorder(bx, by, 140, 30, 0xFFD4AF37);
        context.drawBorder(bx + 1, by + 1, 138, 28, 0xFF3B82F6);

        super.render(context, mouseX, mouseY, delta);

        StyledGuiRenderer.renderHearts(context, hearts, this.width / 2, this.height / 2 + 4);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
