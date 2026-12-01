//------------------------------------------------------------------------------
//   ArchitectureCraft - Sawbench GUI
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import com.mojang.blaze3d.systems.RenderSystem;

import gcewing.architecture.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SawbenchScreen extends AbstractContainerScreen<SawbenchMenu> {

    static final ResourceLocation GUI = new ResourceLocation(ArchitectureCraft.MODID, "textures/gui/gui_sawbench.png");
    static final ResourceLocation MENU_BG = new ResourceLocation(ArchitectureCraft.MODID, "textures/gui/shapemenu_bg.png");
    static final ResourceLocation MENU_ITEMS = new ResourceLocation(ArchitectureCraft.MODID, "textures/gui/shapemenu_items.png");

    public static int pageMenuLeft = 176;
    public static int pageMenuTop = 19;
    public static int pageMenuWidth = 58;
    public static int pageMenuRowHeight = 10;

    public static int shapeMenuLeft = 44;
    public static int shapeMenuTop = 23;
    public static int shapeMenuMargin = 4;
    public static int shapeMenuCellSize = 24;
    public static int shapeMenuRows = 4, shapeMenuCols = 5;
    public static int shapeMenuWidth = shapeMenuCols * shapeMenuCellSize;
    public static int shapeMenuHeight = shapeMenuRows * shapeMenuCellSize;

    public static int selectedShapeTitleLeft = 40;
    public static int selectedShapeTitleTop = 128;
    public static int selectedShapeTitleRight = 168;

    public static int materialUsageLeft = 7;
    public static int materialUsageTop = 82;

    public static float shapeMenuScale = 2;
    public static float shapeMenuItemScale = 2;
    public static float shapeMenuItemUSize = 40, shapeMenuItemVSize = 45;
    public static float shapeMenuItemWidth = shapeMenuItemUSize / shapeMenuItemScale;
    public static float shapeMenuItemHeight = shapeMenuItemVSize / shapeMenuItemScale;

    final SawbenchTE te;

    public SawbenchScreen(SawbenchMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.te = menu.te;
        imageWidth = SawbenchMenu.guiWidth;
        imageHeight = SawbenchMenu.guiHeight;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    /** Draw a region (u, v, uw, vh) of a texture of size (tw, th) into the rectangle (x, y, w, h), with float precision. */
    void drawTexturedRect(GuiGraphics g, ResourceLocation tex, float x, float y, float w, float h,
        float u, float v, float uw, float vh, int tw, int th)
    {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(w / uw, h / vh, 1);
        g.blit(tex, 0, 0, (int) uw, (int) vh, u, v, (int) uw, (int) vh, tw, th);
        g.pose().popPose();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        g.blit(GUI, 0, 0, 0, 0, imageWidth, imageHeight, 256, 256);
        drawShapeMenu(g);
        drawShapeSelection(g);
        drawPageMenu(g);
        drawSelectedShapeTitle(g);
        g.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 7, 7, 0x404040, false);
    }

    void drawPageMenu(GuiGraphics g) {
        int x = pageMenuLeft, y = pageMenuTop;
        g.fill(x, y + te.selectedPage * pageMenuRowHeight, x + pageMenuWidth,
            y + (te.selectedPage + 1) * pageMenuRowHeight, 0xFF66CCFF);
        for (int i = 0; i < SawbenchTE.pages.length; i++) {
            Component name = Component.translatableWithFallback(
                "architecturecraft.page." + SawbenchTE.pages[i].title.toLowerCase(), SawbenchTE.pages[i].title);
            g.drawString(font, name, x + 1, y + 1 + i * pageMenuRowHeight, 0x404040, false);
        }
    }

    void drawShapeMenu(GuiGraphics g) {
        RenderSystem.enableBlend();
        float w = shapeMenuWidth + 2 * shapeMenuMargin;
        float h = shapeMenuHeight + 2 * shapeMenuMargin;
        drawTexturedRect(g, MENU_BG, shapeMenuLeft - shapeMenuMargin, shapeMenuTop - shapeMenuMargin, w, h,
            0, 0, shapeMenuScale * w, shapeMenuScale * h, 256, 256);
        int p = te.selectedPage;
        if (p >= 0 && p < SawbenchTE.pages.length) {
            Shape[] shapes = SawbenchTE.pages[p].shapes;
            for (int i = 0; i < shapes.length; i++) {
                int mrow = i / shapeMenuCols, mcol = i % shapeMenuCols;
                int id = shapes[i].id;
                int trow = id / 10, tcol = id % 10;
                drawTexturedRect(g, MENU_ITEMS,
                    shapeMenuLeft + (mcol + 0.5f) * shapeMenuCellSize - 0.5f * shapeMenuItemWidth,
                    shapeMenuTop + (mrow + 0.5f) * shapeMenuCellSize - 0.5f * shapeMenuItemHeight,
                    shapeMenuItemWidth, shapeMenuItemHeight,
                    tcol * shapeMenuItemUSize, trow * shapeMenuItemVSize,
                    shapeMenuItemUSize, shapeMenuItemVSize, 512, 512);
            }
        }
        RenderSystem.disableBlend();
    }

    void drawShapeSelection(GuiGraphics g) {
        int i = te.selectedSlots[te.selectedPage];
        int row = i / shapeMenuCols;
        int col = i % shapeMenuCols;
        int x = shapeMenuLeft + shapeMenuCellSize * col;
        int y = shapeMenuTop + shapeMenuCellSize * row;
        drawTexturedRect(g, GUI, x, y, 24.5f, 24.5f, 44, 23, 49, 49, 256, 256);
    }

    void drawSelectedShapeTitle(GuiGraphics g) {
        Shape shape = te.getSelectedShape();
        if (shape != null) {
            Component name = Component.translatableWithFallback("architecturecraft.shape." + shape.name(), shape.title);
            int x = selectedShapeTitleLeft;
            int w = font.width(name);
            if (x + w > selectedShapeTitleRight)
                x = selectedShapeTitleRight - w;
            g.drawString(font, name, x, selectedShapeTitleTop, 0x404040, false);
            g.pose().pushPose();
            g.pose().translate(materialUsageLeft, materialUsageTop, 0);
            g.pose().scale(0.5f, 0.5f, 1.0f);
            g.drawString(font, Component.translatable("architecturecraft.makes", te.materialMultiple(), te.resultMultiple()),
                0, 0, 0x404040, false);
            g.pose().popPose();
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = (int) mx - leftPos, y = (int) my - topPos;
        if (button == 0) {
            if (x >= pageMenuLeft && y >= pageMenuTop && x < pageMenuLeft + pageMenuWidth) {
                int i = (y - pageMenuTop) / pageMenuRowHeight;
                if (i >= 0 && i < SawbenchTE.pages.length) {
                    sendSelectShape(i, te.selectedSlots[i]);
                    return true;
                }
            }
            else if (x >= shapeMenuLeft && y >= shapeMenuTop &&
                x < shapeMenuLeft + shapeMenuWidth && y < shapeMenuTop + shapeMenuHeight)
            {
                int row = (y - shapeMenuTop) / shapeMenuCellSize;
                int col = (x - shapeMenuLeft) / shapeMenuCellSize;
                int i = row * shapeMenuCols + col;
                if (i < SawbenchTE.pages[te.selectedPage].size()) {
                    sendSelectShape(te.selectedPage, i);
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    protected void sendSelectShape(int page, int slot) {
        te.selectedPage = page;
        te.selectedSlots[page] = slot;
        if (minecraft != null && minecraft.gameMode != null)
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, page * 100 + slot);
    }
}
