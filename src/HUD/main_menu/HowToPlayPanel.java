package HUD.main_menu;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import main.Main;
import util.BiMap;
import util.GameImages;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class HowToPlayPanel extends JPanel implements MenuPanel {

    public BiMap<Components, Component> components = new BiMap<>();
    public static boolean isOnHowToPlayPanel = false;
    static JScrollPane scroll = new JScrollPane();
    static List<String> content = new ArrayList<>();
    static JPanel contentPanel;
    static int contentHeight = 5000;

    public HowToPlayPanel() {
        setLayout(null);
        add(scroll);
        setVisible(false);
        loadContent();
        contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (contentPanel.getWidth() == 0) return;
                int w = contentPanel.getWidth();
                Graphics2D g2 = (Graphics2D) g;
                int h = g2.getFontMetrics().getHeight();
                g2.setFont(new Font("Arial", Font.BOLD, 20));
                g2.setColor(Color.BLACK);
                int y0 = drawText(g2, 40, content.getFirst());
                int y1 = drawText(g2, y0 + h + 20, content.get(1));
                g2.drawImage(GameImages.htp1, (w - GameImages.htp1.getWidth())/2, y1 + 10, null);
                y1 += 10 + GameImages.htp1.getHeight();
                int y2 = drawText(g2, y1 + h + 20, content.get(2));
                g2.drawImage(GameImages.htp2, (w - GameImages.htp2.getWidth())/2, y2 + 10, null);
                y2 += 10 + GameImages.htp2.getHeight();
                int y3 = drawText(g2, y2 + h + 20, content.get(3));
                g2.drawImage(GameImages.htp3, (w - GameImages.htp3.getWidth())/2, y3 + 10, null);
                y3 += 10 + GameImages.htp3.getHeight();
                int y4 = drawText(g2, y3 + h + 20, content.get(4));
                g2.drawImage(GameImages.htp4, (w - GameImages.htp4.getWidth())/2, y4 + 10, null);
                y4 += 10 + GameImages.htp4.getHeight();
                int y5 = drawText(g2, y4 + h + 20, content.get(5));
                contentHeight = 40 + drawText(g2, y5 + h + 20, content.get(6));
            }
        };
        this.addMouseListener(new MouseListener() {
            @Override
            public void mouseClicked(MouseEvent e) {

            }

            @Override
            public void mousePressed(MouseEvent e) {
                Point click = e.getPoint();
                Components buttonPressed = getButtonOn(click);
                if (buttonPressed == Components.CANCEL) {
                    close();
                    Main.gamePanel.requestFocusInWindow();
                    Main.mainMenuPanel.open();
                }
                repaint();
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
        scroll.add(contentPanel);
        scroll.setViewportView(contentPanel);
        scroll.setVerticalScrollBar(getScrollBar());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        setBackground(new Color(255, 251, 0));
        contentPanel.setBackground(new Color(255, 251, 0));
        setComponents();
        repositionComponents();
        setComponentsImages();
        contentPanel.repaint();
    }
    public JScrollBar getScrollBar() {
        JScrollBar bar = new JScrollBar();
        bar.setPreferredSize(new Dimension(6, 0));
        bar.setUnitIncrement(32);
        bar.setUI(new BasicScrollBarUI() {
                      @Override
                      protected void configureScrollBarColors() {
                          thumbColor = new Color(150, 150, 150);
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
                      }
                  }
        );
        return bar;

    }

    private void loadContent() {
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("how_to_play/entries.json");

        if (is == null) throw new IllegalStateException("File not found: entries.json");

        try (InputStreamReader isr = new InputStreamReader(is, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(isr).getAsJsonObject();
            content.add(root.get("intro").getAsString());
            content.add(root.get("first").getAsString());
            content.add(root.get("second").getAsString());
            content.add(root.get("third").getAsString());
            content.add(root.get("fourth").getAsString());
            content.add(root.get("fifth").getAsString());
            content.add(root.get("sixth").getAsString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int drawText(Graphics2D g2, int y, String str) {
        FontMetrics fm = g2.getFontMetrics();
        int lineHeight = fm.getHeight() + 2;
        int maxWidth = contentPanel.getWidth() - 30;

        if (maxWidth <= 0) return y;

        StringBuilder line = new StringBuilder();
        for (String word : str.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (fm.stringWidth(candidate) > maxWidth && line.length() > 0) {
                g2.drawString(line.toString(), 10, y);
                y += lineHeight;
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) {
            g2.drawString(line.toString(), 10, y);
        }
        return y;
    }

    public String[] splitByNearestSpace(String str, int charPerLine) {
        if (charPerLine > str.length() || charPerLine < 0) return new String[]{str, " "};
        String toProcess = str.substring(0, charPerLine);
        String rest = str.substring(charPerLine);
        int i = toProcess.lastIndexOf(" ");
        return new String[]{toProcess.substring(0, i), toProcess.substring(i + 1) + rest};
    }


    @Override
    public BiMap<Components, Component> getComponentsM() {
        return components;
    }

    @Override
    public Dimension getPanelSize() {
        return getSize();
    }

    @Override
    public void setComponents() {
        components.put(Components.CANCEL, new Button(Components.CANCEL, null));
    }

    @Override
    public void repositionComponents() {
        Dimension size = getPanelSize();
        int w = size.width;
        int h = size.height;
        int btnW = 1030, btnH = WorldButton.btnH;
        int bW = 1030, bH = 50;

        BiMap<Components, Component> components = getComponentsM();
        components.get(Components.CANCEL).setBounds(w/2 - bW/2, h - bH - 30, bW, bH);

        contentPanel.setPreferredSize(new Dimension(btnW, contentHeight));
        contentPanel.revalidate();
        scroll.setBounds(w/2 - btnW/2, 70, btnW+20, h - 110 - bH);
    }


    @Override
    public void open() {
        setVisible(true);
        setFocusable(true);
        requestFocusInWindow();
        setVisible(true);
        repositionComponents();
        setComponentsImages();
        contentPanel.setPreferredSize(new Dimension(1030, contentHeight));
        contentPanel.revalidate();
        Dimension size = getPanelSize();
        int w = size.width;
        int h = size.height;
        scroll.setBounds(w/2 - 1030/2, 70, 1030+20, h - 110 - 50);
        scroll.revalidate();
        isOnHowToPlayPanel = true;
    }
    public void close() {
        setVisible(false);
        setFocusable(false);
        isOnHowToPlayPanel = false;
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        drawComponents(g2);

        contentPanel.repaint();
    }
}
