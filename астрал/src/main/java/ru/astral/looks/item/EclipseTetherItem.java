package ru.astral.looks.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class EclipseTetherItem extends SwordItem {
    private static final Map<UUID, Integer> COMBO_STAGE = new WeakHashMap<>();
    private static final Map<UUID, Boolean> OVERCHARGE_NEXT = new WeakHashMap<>();

    public EclipseTetherItem(Tier tier, int attackDamage, float attackSpeed, Properties props) {
        super(tier, attackDamage, attackSpeed, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!(attacker instanceof Player player) || player.level().isClientSide) {
            return super.hurtEnemy(stack, target, attacker);
        }

        UUID id = player.getUUID();
        boolean overcharged = OVERCHARGE_NEXT.getOrDefault(id, false);
        int stage = overcharged ? 3 : COMBO_STAGE.getOrDefault(id, 0) + 1;

        Level level = player.level();
        AABB box = target.getBoundingBox().inflate(4.5);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && e.isAlive());

        if (stage == 1) {
            target.addTag("astral_anchor");
            COMBO_STAGE.put(id, 1);
        } else if (stage == 2) {
            Vec3 center = target.position();
            for (LivingEntity e : targets) {
                Vec3 pull = center.subtract(e.position()).scale(0.45);
                e.setDeltaMovement(e.getDeltaMovement().add(pull.x, 0.15, pull.z));
                e.hurtMarked = true;
                e.addTag("astral_anchor");
            }
            COMBO_STAGE.put(id, 2);
        } else {
            int anchoredCount = 0;
            for (LivingEntity e : targets) {
                if (e.getTags().contains("astral_anchor")) {
                    e.removeTag("astral_anchor");
                    e.hurt(level.damageSources().playerAttack(player), 9.0f);
                    e.push(0.0, 0.65, 0.0);
                    anchoredCount++;
                }
            }
            if (anchoredCount > 0) {
                target.hurt(level.damageSources().playerAttack(player), 4.0f * anchoredCount);
            }
            OVERCHARGE_NEXT.put(id, false);
            COMBO_STAGE.put(id, 0);
        }

        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Vec3 look = player.getLookAngle();
            if (player.isShiftKeyDown()) {
                LivingEntity target = findLookedTarget(player, 18.0);
                if (target != null) {
                    Vec3 myPos = player.position();
                    Vec3 theirPos = target.position();
                    player.teleportTo(theirPos.x, theirPos.y, theirPos.z);
                    target.teleportTo(myPos.x, myPos.y, myPos.z);
                    OVERCHARGE_NEXT.put(player.getUUID(), true);
                }
            } else {
                player.setDeltaMovement(player.getDeltaMovement().add(look.scale(1.35)).add(0, 0.25, 0));
                player.hurtMarked = true;
                OVERCHARGE_NEXT.put(player.getUUID(), true);
            }
            player.getCooldowns().addCooldown(this, 100);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static void triggerWebField(Player player) {
        Level level = player.level();
        if (level.isClientSide) return;

        Vec3 center = player.position();
        double radius = 8.0;
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(radius),
                e -> e != player && e.isAlive());

        for (LivingEntity e : entities) {
            e.addTag("astral_anchor");
            Vec3 toCenter = center.subtract(e.position()).normalize().scale(0.6);
            e.setDeltaMovement(e.getDeltaMovement().add(toCenter.x, 0.2, toCenter.z));
            e.hurtMarked = true;
            e.hurt(level.damageSources().magic(), 5.0f);
        }
    }

    private static LivingEntity findLookedTarget(Player player, double range) {
        Vec3 look = player.getLookAngle();
        AABB box = player.getBoundingBox().expandTowards(look.scale(range)).inflate(1.5);
        LivingEntity best = null;
        double bestDist = range;
        for (Entity e : player.level().getEntities(player, box)) {
            if (e instanceof LivingEntity le && le.isAlive()) {
                double d = le.distanceTo(player);
                if (d < bestDist) {
                    bestDist = d;
                    best = le;
                }
            }
        }
        return best;
    }
}
