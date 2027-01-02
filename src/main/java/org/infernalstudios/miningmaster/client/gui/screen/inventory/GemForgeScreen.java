/*
 * Copyright 2021 Infernal Studios
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.infernalstudios.miningmaster.client.gui.screen.inventory;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.infernalstudios.miningmaster.MiningMaster;
import org.infernalstudios.miningmaster.client.gui.recipebook.GemForgeRecipeGui;
import org.infernalstudios.miningmaster.containers.GemForgeContainer;
import org.infernalstudios.miningmaster.network.MMNetworkHandler;
import org.infernalstudios.miningmaster.network.UpdateGemForgePacket;
import org.jetbrains.annotations.NotNull;

public class GemForgeScreen extends AbstractContainerScreen<GemForgeContainer> implements RecipeUpdateListener {
    private static final ResourceLocation GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "textures/gui/container/gem_forge.png");
    private static final ResourceLocation BUTTON_TEXTURE = ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "textures/gui/recipe_button.png");
    private boolean widthTooNarrowIn;
    public final RecipeBookComponent recipeGui;

    public GemForgeScreen(GemForgeContainer screenContainer, Inventory inv, Component name) {
        super(screenContainer, inv, name);
        this.recipeGui = new GemForgeRecipeGui();
    }

    @Override
    public void init() {
        super.init();
        this.widthTooNarrowIn = this.width < 379;
        this.recipeGui.init(this.width, this.height, this.minecraft, this.widthTooNarrowIn, this.menu);
        this.leftPos = this.recipeGui.updateScreenPosition(this.width, this.imageWidth);
        this.addRenderableWidget(new ConfirmButton(142, 33, this));
        this.addRenderableWidget(new AbstractButton(this.leftPos + 15, this.height / 2 - 49, 20, 18, Component.translatableWithFallback(MiningMaster.MOD_ID + ".gui.recipebook.toggle", "Toggle recipe book")) {
            @Override
            public void onPress() {
                GemForgeScreen.this.recipeGui.toggleVisibility();
                GemForgeScreen.this.leftPos = GemForgeScreen.this.recipeGui.updateScreenPosition(GemForgeScreen.this.width, GemForgeScreen.this.imageWidth);
                this.setPosition(GemForgeScreen.this.leftPos + 15, GemForgeScreen.this.height / 2 - 49);
            }

            @Override
            protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
                graphics.blit(BUTTON_TEXTURE, this.getX(), this.getY(), 0, this.isHoveredOrFocused() ? 19 : 0, this.width, this.height);
            }

            @Override
            protected void updateWidgetNarration(NarrationElementOutput output) {
                this.defaultButtonNarrationText(output);
            }
        });
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void containerTick() {
        super.containerTick();
        this.recipeGui.tick();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        if (this.recipeGui.isVisible() && this.widthTooNarrowIn) {
            this.renderBackground(graphics, mouseX, mouseY, partialTicks);
            this.recipeGui.render(graphics, mouseX, mouseY, partialTicks);
        } else {
            super.render(graphics, mouseX, mouseY, partialTicks);
            this.recipeGui.render(graphics, mouseX, mouseY, partialTicks);
            this.recipeGui.renderGhostRecipe(graphics, this.leftPos, this.topPos, true, partialTicks);
        }

        this.renderTooltip(graphics, mouseX, mouseY);
        this.recipeGui.renderTooltip(graphics, this.leftPos, this.topPos, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
        int i = this.leftPos;
        int j = this.topPos;
        graphics.blit(GUI_TEXTURE, i, j, 0, 0, this.imageWidth, this.imageHeight);

        if (this.menu.isForgeActive()) {
            int k = this.menu.getForgeTimeScaled();
            graphics.blit(GUI_TEXTURE, i + 60 + k, Math.min(j + 33 + k, j + 49), 176 + k,  Math.min(k, 16), 56 - (2 * k), Math.max(36 - (2 * k), 3));
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.recipeGui.mouseClicked(mouseX, mouseY, button)) {
            return true;
        } else {
            return this.widthTooNarrowIn && this.recipeGui.isVisible() || super.mouseClicked(mouseX, mouseY, button);
        }
    }

    /**
     * Called when the mouse is clicked over a slot or outside the gui.
     */
    @Override
    protected void slotClicked(@NotNull Slot slotIn, int slotId, int mouseButton, @NotNull ClickType type) {
        super.slotClicked(slotIn, slotId, mouseButton, type);
        this.recipeGui.slotClicked(slotIn);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return this.recipeGui.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeftIn, int guiTopIn, int mouseButton) {
        boolean flag = mouseX < (double)guiLeftIn || mouseY < (double)guiTopIn || mouseX >= (double)(guiLeftIn + this.imageWidth) || mouseY >= (double)(guiTopIn + this.imageHeight);
        return this.recipeGui.hasClickedOutside(mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.imageHeight, mouseButton) && flag;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return this.recipeGui.charTyped(codePoint, modifiers) || super.charTyped(codePoint, modifiers);
    }

    @Override
    public void recipesUpdated() {
        this.recipeGui.recipesUpdated();
    }

    @Override
    public @NotNull RecipeBookComponent getRecipeBookComponent() {
        return this.recipeGui;
    }

    class ConfirmButton extends GemForgeScreen.Button {
        public ConfirmButton(int x, int y, GemForgeScreen screen) {
            super(x, y, screen);
        }

        @Override
        public void onPress() {
            if (GemForgeScreen.this.menu.isRecipeValid() && !GemForgeScreen.this.menu.isForgeActive()) {
                MMNetworkHandler.sendToServer(new UpdateGemForgePacket(true));
            }
        }

        @Override
        public void updateWidgetNarration(@NotNull NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }

    abstract static class Button extends AbstractButton {
        private final GemForgeScreen screen;
        private final int xOffset;
        private final int yOffset;

        protected Button(int x, int y, GemForgeScreen screen) {
            super(x, y, 20, 20, Component.empty());
            this.screen = screen;
            this.xOffset = x;
            this.yOffset = y;
            this.setX(this.xOffset + this.screen.leftPos);
            this.setY(this.yOffset + this.screen.topPos);
        }

        @Override
        public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
            int i = 165;
            int j = 0;
            if (this.screen.menu.isForgeActive()) {
                j += this.width;
            } else if (!this.screen.menu.isRecipeValid()) {
                j += this.width * 2;
            } else if (this.isHoveredOrFocused()) {
                j += this.width * 3;
            }

            this.setX(this.xOffset + this.screen.leftPos);
            this.setY(this.yOffset + this.screen.topPos);

            this.active = this.screen.menu.isRecipeValid() && !this.screen.menu.isForgeActive();

            graphics.blit(GUI_TEXTURE, this.getX(), this.getY(), j, i, this.width, this.height);
            graphics.blit(GUI_TEXTURE, this.getX(), this.getY(), this.width * 4, i, this.width, this.height);
        }
    }
}
