package items;

import entity.LivingEntity;

public interface UsableItem {
    int getMaxUseTime();
    void use(LivingEntity entity);
    void releaseUsing(LivingEntity entity);
    void stopUsing(LivingEntity entity);
    void whileUsing(LivingEntity entity);

}
