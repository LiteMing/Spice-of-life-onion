// 1. MealCombo.java - 定义套餐组合
package team.creative.solonion.meal;

import java.util.List;
import java.util.ArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.registries.ForgeRegistries;
import team.creative.creativecore.common.config.api.CreativeConfig;

public class MealCombo {
    
    @CreativeConfig
    public String name = "";
    
    @CreativeConfig
    public List<String> requiredTags = new ArrayList<>(); // 需要的tag序列，如 ["staple_food", "drink"]
    
    @CreativeConfig
    public List<MealEffect> effects = new ArrayList<>(); // 套餐奖励效果
    
    @CreativeConfig
    public int timeWindow = 200; // 时间窗口（tick），默认10秒
    
    public MealCombo() {}
    
    public MealCombo(String name, List<String> requiredTags, List<MealEffect> effects) {
        this.name = name;
        this.requiredTags = requiredTags;
        this.effects = effects;
    }
    
    public MealCombo(String name, List<String> requiredTags, List<MealEffect> effects, int timeWindow) {
        this(name, requiredTags, effects);
        this.timeWindow = timeWindow;
    }
    
    // 辅助类来表示效果，避免直接序列化MobEffectInstance
    public static class MealEffect {
        @CreativeConfig
        public String effectId = "minecraft:regeneration";
        
        @CreativeConfig
        public int duration = 100;
        
        @CreativeConfig
        public int amplifier = 0;
        
        public MealEffect() {}
        
        public MealEffect(String effectId, int duration, int amplifier) {
            this.effectId = effectId;
            this.duration = duration;
            this.amplifier = amplifier;
        }
        
        public MobEffectInstance toMobEffectInstance() {
            MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(effectId));
            if (effect != null) {
                return new MobEffectInstance(effect, duration, amplifier);
            }
            return new MobEffectInstance(MobEffects.REGENERATION, duration, amplifier);
        }
    }
}
