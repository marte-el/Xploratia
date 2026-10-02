package HUD;

import entity.LivingEntity;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BossBarManager extends JPanel {

    List<BossBar> list = new ArrayList<>();

    public BossBarManager() {
        setOpaque(false);
    }

    public void addBossBar(BossBar bossBar) {
        list.add(bossBar);
    }

    public void removeBossBar(BossBar bossBar) {
        if (bossBar != null) list.remove(bossBar);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        for (int i = 0; i < list.size(); i++) {
            g2.drawImage(list.get(i).draw(), 0, BossBar.size.height * i, null);
        }

    }

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public void update() {
        setPreferredSize(new Dimension(BossBar.size.width, BossBar.size.height * list.size()));
        list.forEach(BossBar::update);
    }

    public BossBar get(LivingEntity le) {
        return list.stream().filter(b -> b.linked == le).findFirst().orElse(null);
    }

    public boolean contains(LivingEntity le) {
        return get(le) != null;
    }


}
