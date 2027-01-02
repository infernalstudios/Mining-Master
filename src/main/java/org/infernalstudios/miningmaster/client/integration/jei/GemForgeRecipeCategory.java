package org.infernalstudios.miningmaster.client.integration.jei;

import com.mojang.datafixers.util.Pair;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.infernalstudios.miningmaster.MiningMaster;
import org.infernalstudios.miningmaster.init.MMBlocks;
import org.infernalstudios.miningmaster.recipes.ForgingRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GemForgeRecipeCategory implements IRecipeCategory<RecipeHolder<ForgingRecipe>> {
    public static final RecipeType<RecipeHolder<ForgingRecipe>> RECIPE_TYPE = RecipeType.createRecipeHolderType(ForgingRecipe.TYPE_ID);
    private static final String TITLE_TRANSLATION_KEY = MiningMaster.MOD_ID + ".jei.forging";
    private final Component titleTextComponent = Component.translatable(TITLE_TRANSLATION_KEY);
    private final IDrawable background;
    private final IDrawable icon;

    public GemForgeRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createDrawable(ResourceLocation.fromNamespaceAndPath(MiningMaster.MOD_ID, "textures/gui/container/gem_forge.png"), 0, 185, 151, 54);
        this.icon = guiHelper.createDrawableItemLike(MMBlocks.GEM_FORGE.get());
    }

    @Override
    public @NotNull RecipeType<RecipeHolder<ForgingRecipe>> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return this.titleTextComponent;
    }

    @Override
    public int getWidth() {
        return this.background.getWidth();
    }

    @Override
    public int getHeight() {
        return this.background.getHeight();
    }

    @Override
    public void draw(@NotNull RecipeHolder<ForgingRecipe> recipe, @NotNull IRecipeSlotsView slots, @NotNull GuiGraphics graphics, double mouseX, double mouseY) {
        this.background.draw(graphics, 0, 0);
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    private static final List<Pair<Integer, Integer>> SLOTS = List.of(
        // Slots 1 - 9
        Pair.of(1, 37),
        Pair.of(1, 19),
        Pair.of(1, 1),
        Pair.of(19, 1),
        Pair.of(37, 1),
        Pair.of(55, 1),
        Pair.of(73, 1),
        Pair.of(73, 19),
        Pair.of(73, 37),
        // Catalyst slot
        Pair.of(37, 27),
        // Output slot
        Pair.of(130, 19)
    );

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ForgingRecipe> holder, IFocusGroup focusGroup) {
        ForgingRecipe recipe = holder.value();
        List<Ingredient> ingredients = recipe.getIngredients();

        int gemCount = ingredients.size() - 1;
        if (gemCount < 1 || gemCount > 9) return;

        for (int i = 0; i < gemCount; i++) {
            Pair<Integer, Integer> slot = SLOTS.get(i);
            builder.addInputSlot(slot.getFirst(), slot.getSecond()).addIngredients(ingredients.get(i));
        }

        Ingredient catalyst = ingredients.get(gemCount);
        if (!catalyst.isEmpty()) {
            Pair<Integer, Integer> slot = SLOTS.get(9);
            builder.addSlot(RecipeIngredientRole.CATALYST, slot.getFirst(), slot.getSecond()).addIngredients(catalyst);
        }

        Pair<Integer, Integer> output = SLOTS.get(10);
        builder.addOutputSlot(output.getFirst(), output.getSecond()).addItemStack(recipe.getDefaultedOutput());
    }
}
