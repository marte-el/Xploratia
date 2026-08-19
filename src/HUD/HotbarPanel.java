package HUD;

import entity.player.Player;
import items.Items;
import items.Weapon;
import main.GamePanel;
import main.KeyHandler;

import javax.swing.*;
import java.awt.*;

public class HotbarPanel extends JPanel {
    Player player;
    public Slot[] slots = new Slot[9];
    final String nullIt = Items.nullIt;
    public boolean dirty = true;
    long elapsed = 0;


    public HotbarPanel(Player player) {
        this.player = player;
        this.setBounds((GamePanel.screenWidth/2) - 240, GamePanel.screenHeight - 150, 480, 64);
        this.setVisible(true);
        this.setOpaque(false);
        this.setBackground(null);
        this.setLayout(null);

        for (int i = 0; i< slots.length; i++) {
            slots[i] = new Slot(player.inventoryPanel.slots[i+4]);
        }
        slots[0].selected = true;
        updateImages();
    }

    public void updateImages() {
        for (Slot slot : slots) {
            slot.updateImage();
        }

    }

    public void startCooldown() {
        elapsed = 0;
    }

    public void update(KeyHandler keyH) {
        elapsed++;
        if (!player.inventoryPanel.open && !player.onChestInv) {
            for (int i = 0; i < slots.length; i++) {
                if (!slots[i].isSelected() && keyH.hotbarNumbers[i]) {
                    unselectAll();
                    slots[i].selected = true;
                    keyH.hotbarNumbers[i] = false;
                    this.repaint();
                    break;
                }
            }
        }
        updateData();
        updateImages();
        if (dirty) {
            dirty = false;
        }
    }
    public void updateData() {
        for (int i = 0; i < slots.length; i++) {
            slots[i].itemName = player.inventory.stacks[i + 4].getItemName();
            slots[i].amount = player.inventory.stacks[i + 4].getAmount();
            if (slots[i].amount == 0) slots[i].itemName = nullIt;
        }
    }

    public int getSelectedSlotInvId() {
        int selected = -1;
        for (int i = 0; i < 9; i++)  {
            if (slots[i].selected) {
                selected = i+4;
            }
        }
        return selected;
    }

    public ItemStack getItemInHand() {
        int id = getSelectedSlotInvId();
        return player.inventory.stacks[id];
    }
    public InventorySlot getSelectedSlotInv() {
        int id = getSelectedSlotInvId();
        return player.inventoryPanel.slots[id];
    }

    public Slot getSelectedSlot() {
        Slot selected = null;
        for (int i = 0; i < 9; i++)  {
            if (slots[i].selected) {
                selected = slots[i];
            }
        }
        return selected;
    }


    private void unselectAll() {
        for (int i = 0; i < 9; i++) {
            slots[i].selected = false;
        }
    }

    public boolean canAttack() {
        Weapon weapon;
        if (getItemInHand().getItem().type.isWeapon()) weapon = (Weapon) getItemInHand().getItem();
        else return false;
        float duration = weapon.attackCooldownMultiplier * 30;
        return elapsed >= duration;
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;




        // --- DRAW ENTIRE HOTBAR ---
        int x = 0;
        int selX = 0;
        Slot selS = slots[0];
        for (int i = 0; i < 9; i++) {

            Slot s = slots[i];
            if (s.selected) {
                selX = x;
                selS = s;
            }
            if (s.unSelIm != null) g2.drawImage(s.unSelIm, x, 0, 64, 64, null);

            x += 52;
        }
        g2.drawImage(selS.selIm, selX, 0, 64, 64, null);

        int X = 16;
        for (int i = 0; i < 9; i++) {
            g2.drawImage(slots[i].itemIm, X, 16, 32, 32, null);

            X += 52;
        }
        int x1 = 0;
        for (int i = 0; i < 9; i++) {
            if (slots[i].amount > 1) {
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                int textWidth = fm.stringWidth(Integer.toString(slots[i].amount));

                g2.setColor(Color.BLACK);
                g2.drawString(String.valueOf(slots[i].amount), x1 + 52 - textWidth, 54);

                g2.setColor(Color.WHITE);
                g2.drawString(String.valueOf(slots[i].amount), x1 + 50 - textWidth, 52);
            }

            if (Items.getItem(slots[i].itemName) != null) {
                if (Items.getItem(slots[i].itemName).type.isWeapon()) {
                    Weapon weapon = Items.getItem(slots[i].itemName);
                    float duration = weapon.attackCooldownMultiplier * 30;
                    if (elapsed >= duration) {
                        x1+=52;
                        continue;
                    }
                    double progress = Math.min(1.0, (double)elapsed / duration);
                    int radius = 20;

                    int angle = (int) (progress * 360);
                    g2.setStroke(new BasicStroke(6));

                    g2.setColor(Color.GRAY);
                    g2.drawArc(x1+12, 12, radius * 2, radius * 2, 90, 360);

                    g2.setColor(Color.WHITE);
                    g2.drawArc(x1+12, 12, radius * 2, radius * 2, 90, -angle);
                }
            }
            x1+=52;
        }
    }

}
