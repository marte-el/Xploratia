package items;

import entity.LivingEntity;
import entity.player.Player;
import files_managers.SavesManager;
import tiles.Tiles;

import java.awt.*;

public class PortalItem extends Item implements UsableItem {


    public PortalItem() {
        super("portal", new Properties().usable().setType(ItemTypes.PORTAL).setMaxStack(1));
    }

    @Override
    public int getMaxUseTime() {
        return 0;
    }

    @Override
    public void use(LivingEntity entity) {
        if (entity instanceof Player pl) {
            Point pos = pl.getTilePos();
            pl.placeTile(pos.x, pos.y, 1, Tiles.PORTAL, null, null);
            SavesManager.copyDimension(pl.getWorld().getGp().worldName);
        }
    }

    @Override
    public void releaseUsing(LivingEntity entity) {

    }

    @Override
    public void stopUsing(LivingEntity entity) {

    }

    @Override
    public void whileUsing(LivingEntity entity) {

    }
}
