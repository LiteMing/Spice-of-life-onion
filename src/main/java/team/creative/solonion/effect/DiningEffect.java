// DiningEffect.java - 用餐效果
package team.creative.solonion.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class DiningEffect extends MobEffect {

    public DiningEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFD700); // 金色
    }

    @Override
    public final List<ItemStack> getCurativeItems() {
        return List.of(); // 无法通过物品移除
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return false; // 不需要每tick执行
    }
}