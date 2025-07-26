
// 4. MealComboHandler.java - 处理套餐逻辑
package team.creative.solonion.meal;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.network.chat.Component;
import org.jline.utils.Log;
import team.creative.solonion.common.SOLOnion;



public class MealComboHandler {
    
    public static void onPlayerEat(Player player, ItemStack food) {
        if (!SOLOnion.CONFIG.enableMealCombos) return;
        
        MealTracker tracker = player.getCapability(MealTracker.CAPABILITY).orElse(null);
        if (tracker == null) return;
        
        long currentTime = player.level().getGameTime();
        
        // 查找食物的相关标签
        String foodTag = getFoodMainTag(food);
        if (foodTag == null) return;
        Log.error(123);
        // 添加到追踪器
        tracker.addFood(foodTag, currentTime);
        
        // 检查套餐组合
        for (MealCombo combo : SOLOnion.CONFIG.mealCombos) {
            if (checkComboComplete(tracker, combo, currentTime)) {
                applyComboEffects(player, combo);
                // 清理已使用的标签，防止重复触发
                tracker.clearOldEntries(currentTime, combo.timeWindow);
                break; // 只触发第一个匹配的套餐
            }
        }
        
        // 定期清理过期条目
        tracker.clearOldEntries(currentTime, 1200); // 清理1分钟前的条目
    }
    
    private static String getFoodMainTag(ItemStack food) {
        // 检查食物的主要标签
        if (food.is(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", "staple_food")))) {
            return "staple_food";
        }
        if (food.is(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", "drink")))) {
            return "drink";
        }
        if (food.is(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", "vegetable")))) {
            return "vegetable";
        }
        if (food.is(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", "meat")))) {
            return "meat";
        }
        if (food.is(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", "fruit")))) {
            return "fruit";
        }
        return null;
    }
    
    private static boolean checkComboComplete(MealTracker tracker, MealCombo combo, long currentTime) {
        List<MealTracker.TaggedFood> recentFoods = tracker.getRecentFoods();
        List<String> requiredTags = combo.requiredTags;
        
        if (recentFoods.size() < requiredTags.size()) return false;
        
        // 检查最近的食物是否按顺序包含所需标签
        int tagIndex = 0;
        for (int i = recentFoods.size() - 1; i >= 0 && tagIndex < requiredTags.size(); i--) {
            MealTracker.TaggedFood food = recentFoods.get(i);
            
            // 检查时间窗口
            if (currentTime - food.timestamp > combo.timeWindow) break;
            
            // 检查标签匹配
            if (food.tag.equals(requiredTags.get(requiredTags.size() - 1 - tagIndex))) {
                tagIndex++;
            }
        }
        
        return tagIndex == requiredTags.size();
    }
    
    private static void applyComboEffects(Player player, MealCombo combo) {
        // 应用套餐效果
        for (MealCombo.MealEffect effect : combo.effects) {
            player.addEffect(effect.toMobEffectInstance());
        }
        
        // 发送套餐完成消息
        player.sendSystemMessage(Component.translatable("solonion.meal.completed", combo.name));
    }
}
