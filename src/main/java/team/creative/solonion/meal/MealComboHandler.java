// 4. MealComboHandler.java - 处理套餐逻辑
package team.creative.solonion.meal;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import team.creative.solonion.common.SOLOnion;

public class MealComboHandler {

    public static void onPlayerEat(Player player, ItemStack food) {
        if (!SOLOnion.CONFIG.enableMealCombos) return;

        MealTracker tracker = player.getCapability(MealTracker.CAPABILITY).orElse(null);
        if (tracker == null) return;

        long currentTime = player.level().getGameTime();

        // 查找食物的相关标签
        String foodTag = getFoodMainTag(food);

        // 调试信息：播报食物标签
        if (SOLOnion.CONFIG.enableDebugMessages) {
            // 显示食物拥有的所有标签（用于调试）
            StringBuilder allTags = new StringBuilder("§7所有标签: ");
            food.getTags().forEach(tag -> allTags.append(tag.location().toString()).append(" "));
            player.sendSystemMessage(Component.literal(allTags.toString()));

            if (foodTag != null) {
                player.sendSystemMessage(Component.literal("§6[套餐调试] 匹配标签: §e" + foodTag));
            } else {
                player.sendSystemMessage(Component.literal("§c[套餐调试] 无匹配标签 - 食物: §f" + food.getDisplayName().getString()));
            }
        }

        if (foodTag != null) {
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
        }

        // 定期清理过期条目
        tracker.clearOldEntries(currentTime, 1200); // 清理1分钟前的条目
    }

    private static String getFoodMainTag(ItemStack food) {
        // 直接检查食物本身拥有的所有标签，找到config中配置的匹配项
        for (String configTag : SOLOnion.CONFIG.recognizedFoodTags) {
            try {
                ResourceLocation tagLocation = new ResourceLocation(configTag);
                // 使用食物的标签集合来检查
                if (food.getTags().anyMatch(tag -> tag.location().equals(tagLocation))) {
                    return configTag; // 返回匹配的config标签
                }
            } catch (Exception e) {
                // 忽略无效的ResourceLocation
                continue;
            }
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
            player.addEffect(new MobEffectInstance(effect.toMobEffectInstance()));
        }

        // 发送套餐完成消息
        player.sendSystemMessage(Component.translatable("solonion.meal.completed", combo.name));
    }
}
