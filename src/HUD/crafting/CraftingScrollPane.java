package HUD.crafting;

import entity.player.Player;
import main.Registry;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;

public class CraftingScrollPane extends JScrollPane {
    public static final int maxSlotsPerRow = 6;
    List<CraftingSlot> slots = new ArrayList<>();
    Color backgroundColor = Color.WHITE;
    Player player;
    CraftingPanel craftingPanel;
    public void addCraftingSlot(CraftingSlot slot) {
        slots.add(slot);
    }

    JPanel content = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            for (CraftingSlot slot : slots) {
                int index = slots.indexOf(slot);
                Point pos = getCoordinateByIndex(index);
                g2.drawImage(slot.img, pos.x, pos.y, CraftingSlot.size, CraftingSlot.size, null);
            }
            g2.dispose();
        }
    };


    public CraftingScrollPane(Player player, CraftingPanel craftingPanel) {
        this.player = player;
        this.craftingPanel = craftingPanel;
        setBorder(BorderFactory.createEmptyBorder());
        getViewport().setBackground(Color.RED);
        setBackground(Color.RED);
        content.setPreferredSize(new Dimension(370, 1000));
        setViewportView(content);
        setOpaque(false);
        getViewport().setOpaque(true);
        setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        for (CraftingRecipe recipe : Registry.getCraftingRecipes()) {
            addCraftingSlot(new CraftingSlot(recipe));
            //System.out.println(recipe.result.name);
        }

        for (CraftingSlot slot : slots) {
            slot.drawSlot();
        }
        addListener();


    }

    private CraftingSlot getSlotOnMouseLoc(Point point) {
        int x = point.x - content.getLocationOnScreen().x;
        int y = point.y - content.getLocationOnScreen().y + getVerticalScrollBar().getValue();

        int columnIndex = Math.floorDiv(x, CraftingSlot.size + 4);
        int rowIndex = Math.floorDiv(y, CraftingSlot.size + 4);


        int index = rowIndex * maxSlotsPerRow + columnIndex;

        if (index < slots.size()) return slots.get(index);
        return null;
    }

    private void addListener() {
        content.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    /*for (CraftingSlot slot : slots) {
                        int index = slots.indexOf(slot);
                        Point pos = getCoordinateByIndex(index);
                        int mouseX = e.getX() - getLocationOnScreen().x;
                        int mouseY = e.getY() - getLocationOnScreen().y;
                        if (mouseX >= pos.x && mouseX <= pos.x + slot.size && mouseY >= pos.y && mouseY <= pos.y + slot.size) {
                            craftingPanel.setRecipe(slot.recipe);
                        }
                    }*/
                    CraftingSlot slot = getSlotOnMouseLoc(e.getLocationOnScreen());
                    if (slot != null) craftingPanel.setRecipe(slot.recipe);
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {

            }

            @Override
            public void mouseReleased(MouseEvent e) {

            }

            @Override
            public void mouseEntered(MouseEvent e) {

            }

            @Override
            public void mouseExited(MouseEvent e) {

            }
        });
    }








    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        for (CraftingSlot slot : slots) {
            slot.canCraft = slot.recipe.canCraft(player.inventory);
            if (slot.canCraft != slot.lastCanCraft) slot.drawSlot();
            slot.lastCanCraft = slot.canCraft;
        }
    }

    private Point getCoordinateByIndex(int index) {
        int columnIndex = index % maxSlotsPerRow;
        int rowIndex = Math.floorDiv(index, maxSlotsPerRow);

        int x = columnIndex * (CraftingSlot.size + 4);
        int y = rowIndex * (CraftingSlot.size + 4);
        return new Point(x, y);
    }

    @Override
    public void setVerticalScrollBar(JScrollBar bar) {
        bar.setPreferredSize(new Dimension(6, 0));
        bar.setUnitIncrement(32);
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(150, 150, 150);
                trackColor = backgroundColor;
            }
            @Override
            protected JButton createDecreaseButton(int orientation) {
                return emptyButton();
            }
            @Override
            protected JButton createIncreaseButton(int orientation) {
                return emptyButton();
            }
            private JButton emptyButton() {
                JButton btn = new JButton();
                btn.setPreferredSize(new Dimension(0, 0));
                return btn;
            }
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRect(r.x, r.y, r.width, r.height);
            }
            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
        super.setVerticalScrollBar(bar);
    }
}
