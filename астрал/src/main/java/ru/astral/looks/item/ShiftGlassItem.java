package ru.astral.looks.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class ShiftGlassItem extends Item {
    private static final Map<UUID, Integer> GRIT_STACKS = new WeakHashMap<>();
    private static final Map<UUID, Boolean> ASH_MODE = new WeakHashMap<>();

    public ShiftGlassItem(Properties props) {
        super(props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.level().isClientSide) {
            UUID id = player.getUUID();
            int stacks = Math.min(5, GRIT_STACKS.getOrDefault(id, 0) + 1);
            GRIT_STACKS.put(id, stacks);

            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            if (stacks >= 3) {
                target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
            }
            if (stacks == 5) {
                float missingHpRatio = 1.0f - (target.getHealth() / Math.max(1.0f, target.getMaxHealth()));
                target.hurt(player.level().damageSources().magic(), 6.0f + missingHpRatio * 10.0f);
                GRIT_STACKS.put(id, 0);
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean nextAsh = !ASH_MODE.getOrDefault(player.getUUID(), false);
            ASH_MODE.put(player.getUUID(), nextAsh);

            if (nextAsh) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1));
            }
            player.getCooldowns().addCooldown(this, 80);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void triggerSandVortex(Player player) {
        Level level = player.level();
        if (level.isClientSide) return;

        List<LivingEntity> mobs = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(7.0),
                e -> e != player && e.isAlive());

        for (LivingEntity mob : mobs) {
            mob.removeAllEffects();
            mob.hurt(level.damageSources().cactus(), 6.0f);
            mob.push(0.0, 0.4, 0.0);
        }
    }
}
