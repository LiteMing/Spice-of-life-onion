
// 2. MealTracker.java - 追踪玩家最近食用的食物标签
package team.creative.solonion.meal;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraftforge.common.util.INBTSerializable;

public class MealTracker implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    
    public static final Capability<MealTracker> CAPABILITY =
        CapabilityManager.get(new CapabilityToken<MealTracker>(){});
    
    private final List<TaggedFood> recentFoods = new ArrayList<>();
    private final LazyOptional<MealTracker> holder = LazyOptional.of(() -> this);
    
    public static class TaggedFood {
        public final String tag;
        public final long timestamp;
        
        public TaggedFood(String tag, long timestamp) {
            this.tag = tag;
            this.timestamp = timestamp;
        }
    }
    
    public void addFood(String tag, long gameTime) {
        recentFoods.add(new TaggedFood(tag, gameTime));
        // 保持列表不过长
        if (recentFoods.size() > 10) {
            recentFoods.remove(0);
        }
    }
    
    public List<TaggedFood> getRecentFoods() {
        return recentFoods;
    }
    
    public void clearOldEntries(long currentTime, int maxAge) {
        recentFoods.removeIf(food -> currentTime - food.timestamp > maxAge);
    }
    
    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == CAPABILITY ? holder.cast() : LazyOptional.empty();
    }
    
    @Override
    public CompoundTag serializeNBT() {
        CompoundTag nbt = new CompoundTag();
        ListTag list = new ListTag();
        for (TaggedFood food : recentFoods) {
            CompoundTag foodNbt = new CompoundTag();
            foodNbt.putString("tag", food.tag);
            foodNbt.putLong("time", food.timestamp);
            list.add(foodNbt);
        }
        nbt.put("foods", list);
        return nbt;
    }
    
    @Override
    public void deserializeNBT(CompoundTag nbt) {
        recentFoods.clear();
        ListTag list = nbt.getList("foods", 10);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag foodNbt = list.getCompound(i);
            recentFoods.add(new TaggedFood(
                foodNbt.getString("tag"), 
                foodNbt.getLong("time")
            ));
        }
    }
}