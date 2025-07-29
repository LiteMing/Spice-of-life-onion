// SOLOnionEffects.java - 效果注册类
package team.creative.solonion.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import team.creative.solonion.common.SOLOnion;

public class SOLOnionEffects {
    
    public static final DeferredRegister<MobEffect> EFFECTS = 
        DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, SOLOnion.MODID);

    public static final RegistryObject<MobEffect> DINING = EFFECTS.register("dining",
            DiningEffect::new);
}