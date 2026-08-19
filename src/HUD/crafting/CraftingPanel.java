package HUD.crafting;

import HUD.ItemStack;
import entity.player.Player;
import items.tags.ItemTag;
import items.tags.ItemTags;
import items.ItemTextureLoader;
import util.GameImages;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;

public class CraftingPanel extends JPanel {
    Player player;
    CraftingScrollPane scrollPane;
    CraftingRecipe selectedRecipe;
    boolean buttonEnabled;
    CraftingPossibility selectedPossibility;
    JPanel resourcesNeededPanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("Arial", Font.BOLD, 14));
            if (selectedPossibility != null && selectedRecipe != null) {
                for (CraftingResource stack : selectedPossibility.stacks) {
                    int y = selectedPossibility.stacks.indexOf(stack) * 30 + 6;
                    FontMetrics fm = g2.getFontMetrics();
                    int strWidth = fm.stringWidth(stack.resourceName + ": " + stack.amount);
                    if (stack.hasMinAmountIn(player.inventory)) {
                        g2.setColor(new Color(175, 250, 175));
                        g2.fillRoundRect(8, y, strWidth + 36, 30, 10, 10);
                        g2.setColor(new Color(100, 200, 100));
                        g2.drawRoundRect(8, y, strWidth + 36, 30, 10, 10);
                    } else {
                        g2.setColor(new Color(250, 175, 175));
                        g2.fillRoundRect(8, y, strWidth + 36, 30, 10, 10);
                        g2.setColor(new Color(200, 100, 100));
                        g2.drawRoundRect(8, y, strWidth + 36, 30, 10, 10);
                    }


                    g2.setColor(Color.BLACK);
                    if (!stack.isTag) {
                        g2.drawImage(ItemTextureLoader.get(stack.resourceName), 10, y + 2, 24, 24, null);
                        g2.drawString(stack.resourceName + ": " + stack.amount, 40, y + 22);
                    }
                    else {
                        ItemTag tag = ItemTags.getByName(stack.resourceName.substring(1));
                        if (tag == null) {
                            throw new IllegalStateException("Item tag with name id: '" + stack.resourceName.substring(1) + "' does not exist");
                        }
                        int types = tag.items.size();
                        if (types == 0) throw new IllegalStateException("There are no tiles in tag: '" + tag.name + "'");
                        int n = Math.min(3, types);
                        if (n == 1) {
                            BufferedImage image = ItemTextureLoader.get(tag.items.getFirst());
                            g2.drawImage(image, 10, y + 2, 24, 24, null);
                        } else if (n == 2) {
                            BufferedImage image1 = ItemTextureLoader.get(tag.items.getFirst()).getSubimage(0, 0, 12, 24);
                            BufferedImage image2 = ItemTextureLoader.get(tag.items.get(1)).getSubimage(12, 0, 12, 24);
                            g2.drawImage(image1, 10, y + 2, 12, 24, null);
                            g2.drawImage(image2, 22, y + 2, 12, 24, null);
                        } else {
                            for (int i = 0; i < 3; i++) {
                                BufferedImage src = ItemTextureLoader.get(tag.items.get(i));
                                BufferedImage scaled = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
                                Graphics2D sg = scaled.createGraphics();
                                sg.drawImage(src, 0, 0, 24, 24, null);
                                sg.dispose();
                                BufferedImage image = scaled.getSubimage(i * 8, 0, 8, 24);
                                g2.drawImage(image, 10 + (8 * i), y + 2, 8, 24, null);
                            }
                        }
                        g2.drawString(stack.resourceName.substring(1) + ": " + stack.amount, 40, y + 22);
                    }

                }

            }
            g2.dispose();

        }
    };
    JPanel recipePanel = new JPanel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            if (selectedRecipe == null || !selectedPossibility.isCraftable(player.inventory) || !player.inventory.canFitStack(new ItemStack(selectedRecipe.result, selectedPossibility.resultAmount))) {
                g2.drawImage(GameImages.disabledCraftingButton, getWidth() - 90, getHeight() - 70, 70, 70, null);
                buttonEnabled = false;
            }
            else {
                g2.drawImage(GameImages.craftingButton, getWidth() - 90, getHeight() - 70, 70, 70, null);
                buttonEnabled = true;
            }
            if (selectedRecipe != null) {
                int y = 40;
                g2.setColor(Color.RED);
                g2.setFont(new Font("Arial", Font.BOLD, 16));
                if (!player.inventory.canFitStack(new ItemStack(selectedRecipe.result, selectedPossibility.resultAmount))) {
                    y += 30;
                    g2.drawString("First make space on your inventory", 0, 40);
                }
                g2.setColor(Color.BLACK);
                g2.drawString("Resources Needed: ", 0, y);
                resourcesNeededPanel.setBounds(0, y, 300, 160);

                g2.setFont(new Font("Arial", Font.BOLD, 20));
                FontMetrics fm = g2.getFontMetrics();
                int x = getWidth() - fm.stringWidth(selectedRecipe.result.name) - 20;
                g2.drawString(selectedRecipe.result.name, x, y+6);

                g2.drawString("Amount per craft: " + selectedPossibility.resultAmount, 0, 200);
                g2.setStroke(new BasicStroke(2f));
                g2.drawImage(GameImages.arrow_left, getWidth() - 160, getHeight() - 30, 30, 30, null);
                g2.drawImage(GameImages.arrow_right, getWidth() - 130, getHeight() - 30, 30, 30, null);

            }

            g2.dispose();
        }
    };

    public CraftingPanel(Player player) {
        this.player = player;
        scrollPane = new CraftingScrollPane(player, this);
        this.setVisible(false);
        this.setLayout(null);
        setOpaque(false);
        scrollPane.setVerticalScrollBar(new JScrollBar());
        add(scrollPane);
        scrollPane.setBounds(15, 30, 390, 350);
        add(recipePanel);
        recipePanel.setLayout(null);
        recipePanel.setOpaque(false);
        recipePanel.setBounds(15, 365, 380, 220);
        recipePanel.setVisible(true);
        recipePanel.repaint();


        recipePanel.add(resourcesNeededPanel);
        resourcesNeededPanel.setOpaque(false);
        resourcesNeededPanel.setBounds(0, 40, 300, 160);

        recipePanel.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    if (isMouseOnCraftingButton(e.getLocationOnScreen()) && selectedPossibility.isCraftable(player.inventory) && buttonEnabled) {
                        for (CraftingResource resource : selectedPossibility.stacks) {
                            player.removeCraftRes(resource);
                        }
                        player.give(new ItemStack(selectedRecipe.result, selectedPossibility.resultAmount));

                    }
                }
            }
            @Override
            public void mousePressed(MouseEvent e) {
                Rectangle nextPossibilityButton = new Rectangle(recipePanel.getWidth() - 160, recipePanel.getHeight() - 30, 30, 30);
                Rectangle previousPossibilityButton = new Rectangle(recipePanel.getWidth() - 130, recipePanel.getHeight() - 30, 30, 30);
                if (nextPossibilityButton.contains(e.getPoint())) {
                    nextPossibility();
                }
                if (previousPossibilityButton.contains(e.getPoint())) {
                    previousPossibility();
                }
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

    public void open() {
        this.setVisible(true);
    }

    public void close() {
        this.setVisible(false);
        this.selectedRecipe = null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, this.getWidth(), this.getHeight(), 25, 25);

    }

    private boolean isMouseOnCraftingButton(Point mouseClick) {
        int x = mouseClick.x - recipePanel.getLocationOnScreen().x;
        int y = mouseClick.y - recipePanel.getLocationOnScreen().y;
        return x > recipePanel.getWidth() - 90 && y > recipePanel.getHeight() - 70 && x < recipePanel.getWidth() - 20 && y < recipePanel.getHeight();
    }

    protected void nextPossibility() {
        int currentIndex = selectedRecipe.possibilities.indexOf(selectedPossibility);
        this.selectedPossibility = selectedRecipe.possibilities.get((currentIndex + 1) % selectedRecipe.possibilities.size());
        resourcesNeededPanel.repaint();
        recipePanel.repaint();
    }
    protected void previousPossibility() {
        int currentIndex = selectedRecipe.possibilities.indexOf(selectedPossibility);
        int size = selectedRecipe.possibilities.size();
        this.selectedPossibility = selectedRecipe.possibilities.get((currentIndex + size - 1) % size);
        resourcesNeededPanel.repaint();
        recipePanel.repaint();
    }

    protected void setRecipe(CraftingRecipe recipe) {
        if (recipe != null) {
            this.selectedRecipe = recipe;
            for (CraftingPossibility possibility : recipe.possibilities) {
                if (possibility.isCraftable(player.inventory)) {
                    this.selectedPossibility = possibility;
                    resourcesNeededPanel.repaint();
                    recipePanel.repaint();
                    return;
                }
            }
            this.selectedPossibility = recipe.possibilities.getFirst();
            resourcesNeededPanel.repaint();
            recipePanel.repaint();
        }
    }
}
