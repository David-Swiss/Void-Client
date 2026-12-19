package dev.zunox.clientcore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class WaypointScreen extends Screen {
    private int left, top, panelW, panelH;
    private int scroll;
    private int selected = -1;
    private static final float TEXT_SCALE = 0.82f;
    private static final int ROW_H = 38;
    private static final int ROW_GAP = 5;

    public WaypointScreen() {
        super(Component.literal("Core Client Waypoints"));
    }

    @Override protected void init() {
        panelW = Math.max(1, Math.min(680, width - 32));
        panelH = Math.max(1, Math.min(500, height - 32));
        left = Math.max(0, (width - panelW) / 2);
        top = Math.max(0, (height - panelH) / 2);
        clampState();
    }

    private int listTop() { return top + 102; }
    private int listBottom() { return top + panelH - 78; }
    private int visibleRows() {
        return Math.max(1, (listBottom() - listTop() + ROW_GAP) / (ROW_H + ROW_GAP));
    }
    private int maxScroll() {
        return Math.max(0, ClientCore.CONFIG.waypoints.size() - visibleRows());
    }
    private void clampState() {
        scroll = Math.max(0, Math.min(scroll, maxScroll()));
        if (ClientCore.CONFIG.waypoints.isEmpty()) selected = -1;
        else selected = Math.max(-1, Math.min(selected, ClientCore.CONFIG.waypoints.size() - 1));
    }

    private void drawText(GuiGraphicsExtractor g, String value, int x, int y, int color, boolean shadow) {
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

    private boolean canSave() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.level != null && ClientCore.CONFIG.waypoints.size() < 100;
    }

    private void saveCurrentPosition() {
        if (!canSave()) return;
        Minecraft mc = Minecraft.getInstance();
        int number = ClientCore.CONFIG.waypoints.size() + 1;
        ClientCore.CONFIG.waypoints.add(new ClientCore.Point(
                "Waypoint " + number,
                mc.level.dimension().toString(),
                mc.player.getX(), mc.player.getY(), mc.player.getZ()
        ));
        selected = ClientCore.CONFIG.waypoints.size() - 1;
        scroll = maxScroll();
        ClientCore.CONFIG.save();
        clampState();
    }

    private void removeSelected() {
        if (selected < 0 || selected >= ClientCore.CONFIG.waypoints.size()) return;
        ClientCore.CONFIG.waypoints.remove(selected);
        if (ClientCore.CONFIG.waypoints.isEmpty()) selected = -1;
        else selected = Math.min(selected, ClientCore.CONFIG.waypoints.size() - 1);
        ClientCore.CONFIG.save();
        clampState();
    }

    private int buttonY() { return top + panelH - 56; }
    private int buttonW() { return Math.max(54, (panelW - 64) / 3); }
    private int buttonX(int index) { return left + 16 + index * (buttonW() + 8); }
    private boolean inButton(double mx, double my, int index) {
        return mx >= buttonX(index) && mx <= buttonX(index) + buttonW()
                && my >= buttonY() && my <= buttonY() + 30;
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 1) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();

        if (inButton(mx, my, 0)) {
            saveCurrentPosition();
            return true;
        }
        if (inButton(mx, my, 1)) {
            removeSelected();
            return true;
        }
        if (inButton(mx, my, 2)) {
            Minecraft.getInstance().gui.setScreen(new ControlScreen());
            return true;
        }

        if (mx >= left + 16 && mx <= left + panelW - 16
                && my >= listTop() && my <= listBottom()) {
            int row = ((int)my - listTop()) / (ROW_H + ROW_GAP);
            if (((int)my - listTop()) % (ROW_H + ROW_GAP) < ROW_H) {
                int index = scroll + row;
                if (index >= 0 && index < ClientCore.CONFIG.waypoints.size()) {
                    selected = index;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (mx >= left + 8 && mx <= left + panelW - 8
                && my >= listTop() && my <= listBottom()) {
            scroll = Math.max(0, Math.min(maxScroll(),
                    scroll - (int)Math.signum(vertical)));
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
        g.fill(left, top, left + panelW, top + 50, 0xFF111E2C);
        g.fill(left, top, left + panelW, top + 3, 0xFF9BFF45);
        g.fill(left, top + 49, left + panelW, top + 50, 0xFF2A3B4C);

        g.fill(left + 17, top + 11, left + 45, top + 39, 0xFF1B3028);
        g.fill(left + 17, top + 11, left + 45, top + 14, 0xFF9BFF45);
        drawText(g, "W", left + 27, top + 20, 0xFF9BFF45, true);
        drawText(g, "WAYPOINTS", left + 56, top + 11, 0xFFF1F5F9, true);
        drawText(g, "SAVED LOCATIONS  /  CORE CLIENT", left + 56, top + 27, 0xFF8296AA, false);

        String count = ClientCore.CONFIG.waypoints.size() + " / 100";
        int countWidth = (int)Math.ceil(font.width(count) * TEXT_SCALE);
        drawText(g, count, left + panelW - countWidth - 20, top + 21, 0xFF9BFF45, true);

        drawText(g, "YOUR LOCATIONS", left + 18, top + 66, 0xFFE7EEF5, true);
        drawText(g, "Select an entry to remove it or keep it for later.", left + 18, top + 81,
                0xFF8194A8, false);
        g.fill(left + 16, listTop() - 8, left + panelW - 16, listTop() - 7, 0xFF263747);

        Minecraft mc = Minecraft.getInstance();
        int total = ClientCore.CONFIG.waypoints.size();
        int shown = Math.min(visibleRows(), Math.max(0, total - scroll));
        if (total == 0) {
            drawText(g, "NO SAVED WAYPOINTS", left + 28, listTop() + 22, 0xFFB5C3D1, true);
            drawText(g, "Save your current position to create your first entry.",
                    left + 28, listTop() + 40, 0xFF70859A, false);
        }

        for (int row = 0; row < shown; row++) {
            int index = scroll + row;
            ClientCore.Point point = ClientCore.CONFIG.waypoints.get(index);
            int y = listTop() + row * (ROW_H + ROW_GAP);
            boolean active = index == selected;
            boolean hover = mx >= left + 16 && mx <= left + panelW - 16
                    && my >= y && my <= y + ROW_H;
            int bg = active ? 0xFF1D352B : hover ? 0xFF182938 : 0xFF101C29;
            g.fill(left + 16, y, left + panelW - 16, y + ROW_H, bg);
            g.fill(left + 16, y, left + 19, y + ROW_H,
                    active ? 0xFF9BFF45 : 0xFF32495B);

            drawText(g, fit(point.name(), Math.max(60, panelW / 3)),
                    left + 28, y + 7, 0xFFEAF0F6, true);
            String details = String.format(java.util.Locale.ROOT, "X %.1f   Y %.1f   Z %.1f",
                    point.x(), point.y(), point.z());
            drawText(g, fit(details, Math.max(70, panelW / 3)), left + 28, y + 23,
                    0xFF8296AA, false);

            String dimension = point.dimension();
            if (mc.level != null && mc.player != null
                    && dimension.equals(mc.level.dimension().toString())) {
                dimension += String.format(java.util.Locale.ROOT, "  ·  %.0fm",
                        point.distance(mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            }
            String dimensionLabel = fit(dimension, Math.max(44, panelW / 3));
            int dimW = (int)Math.ceil(font.width(dimensionLabel) * TEXT_SCALE);
            drawText(g, dimensionLabel,
                    left + panelW - dimW - 30, y + 15, 0xFF9BFF45, false);
        }

        int by = buttonY(), bw = buttonW();
        String[] labels = {"SAVE POSITION", "REMOVE SELECTED", "BACK"};
        for (int i = 0; i < 3; i++) {
            int x = buttonX(i);
            boolean hover = mx >= x && mx <= x + bw && my >= by && my <= by + 30;
            boolean disabled = (i == 0 && !canSave())
                    || (i == 1 && selected < 0);
            int color = disabled ? 0xFF182330 : (i == 0 ? 0xFF25452E : 0xFF1B2B3A);
            if (hover && !disabled) color = i == 0 ? 0xFF315B38 : 0xFF263B4D;
            g.fill(x, by, x + bw, by + 30, color);
            if (i == 0 && !disabled) g.fill(x, by, x + bw, by + 2, 0xFF9BFF45);
            String label = fit(labels[i], bw - 12);
            int tw = (int)Math.ceil(font.width(label) * TEXT_SCALE);
            drawText(g, label, x + (bw - tw) / 2, by + 11,
                    disabled ? 0xFF607184 : 0xFFE6EFF5, true);
        }

        if (total >= 100) {
            drawText(g, "WAYPOINT LIMIT REACHED", left + 18, top + panelH - 17,
                    0xFFFFC66D, false);
        } else if (total > visibleRows()) {
            drawText(g, "SCROLL TO BROWSE", left + 18, top + panelH - 17,
                    0xFF71869A, false);
        }
        super.extractRenderState(g, mx, my, delta);
    }

    @Override public boolean isPauseScreen() { return false; }
}
