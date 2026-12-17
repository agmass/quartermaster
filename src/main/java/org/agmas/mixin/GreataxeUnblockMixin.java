package org.agmas.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.agmas.item.GreataxeItem;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class GreataxeUnblockMixin extends Entity {


    public GreataxeUnblockMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @WrapMethod(method = "applyItemBlocking")
    //? if <26.4
    public float greataxeBlock(ServerLevel serverLevel, DamageSource damageSource, float f, Operation<Float> original) { return
    //? if >=26.4
    //public Optional<Float> greataxeBlock(ServerLevel serverLevel, DamageSource damageSource, float f, Operation<Optional<Float>> original) { return Optional.of(
         GreataxeItem.modifyBlockDamage((LivingEntity)(Object)this, serverLevel,damageSource,original.call(serverLevel,damageSource,f)
         //? if >=26.4
                         //.orElseGet(()->0f)
         )
            //? if >=26.4
            //)
            ;
    }


}
