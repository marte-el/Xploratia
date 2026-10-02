package items;

import entity.LivingEntity;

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
