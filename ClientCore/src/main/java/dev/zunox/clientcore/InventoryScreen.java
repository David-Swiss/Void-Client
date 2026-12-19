package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class InventoryScreen extends Screen {
    private int left, top, panelW, panelH, scroll;
    private static final float TEXT_SCALE = 0.82f;
    private static final int ROW_H = 34;
    private static final int ROW_GAP = 5;

    private record ItemEntry(String name, int count) {}

    public InventoryScreen() {
        super(Component.literal("Core Client Inventory Overview"));
    }

    @Override protected void init() {
        panelW = Math.max(1, Math.min(680, width - 32));
        panelH = Math.max(1, Math.min(520, height - 32));
        left = Math.max(0, (width - panelW) / 2);
        top = Math.max(0, (height - panelH) / 2);
        clampScroll();
    }

    private List<ItemEntry> entries() {
        Minecraft mc = Minecraft.getInstance();
        Map<String, Integer> aggregated = new LinkedHashMap<>();
        if (mc.player != null) {
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (!stack.isEmpty())
                    aggregated.merge(stack.getHoverName().getString(), stack.getCount(), Integer::sum);
            }
        }
        List<ItemEntry> result = new ArrayList<>();
        for (var entry : aggregated.entrySet())
            result.add(new ItemEntry(entry.getKey(), entry.getValue()));
        return result;
    }

    private int listTop() { return top + 104; }
    private int listBottom() { return top + panelH - 54; }
    private int visibleRows() {
        return Math.max(1, (listBottom() - listTop() + ROW_GAP) / (ROW_H + ROW_GAP));
    }
    private int maxScroll() { return Math.max(0, entries().size() - visibleRows()); }
    private void clampScroll() { scroll = Math.max(0, Math.min(scroll, maxScroll())); }

    private void smallText(GuiGraphicsExtractor g, String value, int x, int y, int color, boolean shadow) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(TEXT_SCALE, TEXT_SCALE);
        g.text(font, value, 0, 0, color, shadow);
        g.pose().popMatrix();
    }

    private String fit(String value, int maxWidth) {
        String out = value == null ? "" : value;
        while (!out.isEmpty() && font.width(out) * TEXT_SCALE > maxWidth)
            out = out.substring(0, out.length() - 1);
        if (!out.equals(value) && out.length() > 1)
            out = out.substring(0, out.length() - 1) + "…";
        return out;
    }

    private boolean inBackButton(double mx, double my) {
        int x = left + panelW - 132, y = top + panelH - 42;
        return mx >= x && mx <= x + 116 && my >= y && my <= y + 27;
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 1) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        if (inBackButton(mx, my) || (mx >= left + panelW - 37 && mx <= left + panelW - 10
                && my >= top + 10 && my <= top + 38)) {
            Minecraft.getInstance().gui.setScreen(new ControlScreen());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (mx >= left + 10 && mx <= left + panelW - 10
                && my >= listTop() && my <= listBottom()) {
            int steps = (int)Math.round(vertical);
            if (steps == 0 && vertical != 0) steps = vertical > 0 ? 1 : -1;
            scroll = Math.max(0, Math.min(maxScroll(), scroll - steps));
            return true;
        }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    @Override public void onClose() {
        Minecraft.getInstance().gui.setScreen(new ControlScreen());
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xC900050B);
        g.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, 0xFF050A11);
        g.fill(left, top, left + panelW, top + panelH, 0xF20C1622);
        g.fill(left, top, left + panelW, top + 50, 0xFF0D141B);
        g.fill(left, top, left + panelW, top + 3, 0xFF9BFF45);
        g.fill(left, top + 49, left + panelW, top + 50, 0xFF202B34);

        g.fill(left + 17, top + 11, left + 45, top + 39, 0xFF17241D);
        g.fill(left + 17, top + 11, left + 45, top + 14, 0xFF9BFF45);
        smallText(g, "I", left + 27, top + 20, 0xFF9BFF45, true);
        smallText(g, "INVENTORY OVERVIEW", left + 56, top + 11, 0xFFF1F5F9, true);
        smallText(g, "ITEM COUNTS  /  CORE CLIENT", left + 56, top + 27, 0xFF8A9890, false);

        int itemCount = entries().size();
        String count = itemCount + " ITEM TYPES";
        int countW = (int)Math.ceil(font.width(count) * TEXT_SCALE);
        smallText(g, count, left + panelW - countW - 53, top + 21, 0xFF9BFF45, true);
        g.fill(left + panelW - 37, top + 10, left + panelW - 10, top + 38,
                mx >= left + panelW - 37 && mx <= left + panelW - 10
                        && my >= top + 10 && my <= top + 38 ? 0xFF26323A : 0xFF17212A);
        smallText(g, "X", left + panelW - 28, top + 20, 0xFFF0F4F0, true);

        smallText(g, "CARRIED ITEMS", left + 18, top + 66, 0xFFE7EEF5, true);
        smallText(g, "Combined quantities from your main inventory slots.", left + 18, top + 82,
                0xFF89958F, false);
        g.fill(left + 16, listTop() - 8, left + panelW - 16, listTop() - 7, 0xFF202B34);

        List<ItemEntry> itemEntries = entries();
        int shown = Math.min(visibleRows(), Math.max(0, itemEntries.size() - scroll));
        if (Minecraft.getInstance().player == null) {
            smallText(g, "JOIN A WORLD TO VIEW YOUR INVENTORY",
                    left + 28, listTop() + 24, 0xFFB5C3D1, true);
        } else if (itemEntries.isEmpty()) {
            smallText(g, "YOUR INVENTORY IS EMPTY",
                    left + 28, listTop() + 24, 0xFFB5C3D1, true);
            smallText(g, "Items you collect will appear here.",
                    left + 28, listTop() + 42, 0xFF70859A, false);
        }

        for (int row = 0; row < shown; row++) {
            ItemEntry entry = itemEntries.get(scroll + row);
            int y = listTop() + row * (ROW_H + ROW_GAP);
            boolean hover = mx >= left + 16 && mx <= left + panelW - 16
                    && my >= y && my <= y + ROW_H;
            g.fill(left + 16, y, left + panelW - 16, y + ROW_H,
                    hover ? 0xFF18251D : 0xFF10171E);
            g.fill(left + 16, y, left + 19, y + ROW_H, 0xFF3B5265);
            smallText(g, fit(entry.name(), Math.max(70, panelW - 190)),
                    left + 28, y + 12, 0xFFF0F4F0, true);

            String quantity = "× " + entry.count();
            int quantityW = (int)Math.ceil(font.width(quantity) * TEXT_SCALE);
            int chipX = left + panelW - quantityW - 48;
            g.fill(chipX - 8, y + 6, left + panelW - 24, y + 28, 0xFF1D342A);
            smallText(g, quantity, left + panelW - quantityW - 32, y + 13,
                    0xFF9BFF45, true);
        }

        if (itemEntries.size() > visibleRows())
            smallText(g, "SCROLL TO BROWSE  ·  " + (scroll + 1) + "-" + (scroll + shown)
                    + " / " + itemEntries.size(), left + 18, top + panelH - 25,
                    0xFF77847C, false);

        int bx = left + panelW - 132, by = top + panelH - 42;
        boolean backHover = mx >= bx && mx <= bx + 116 && my >= by && my <= by + 27;
        g.fill(bx, by, bx + 116, by + 27, backHover ? 0xFF26323A : 0xFF1B2B3A);
        smallText(g, "BACK TO CLIENT", bx + 17, by + 9, 0xFFE6EFF5, true);
        super.extractRenderState(g, mx, my, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
