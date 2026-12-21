package dev.softlys.conditional_blades;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.*;

@Mod(ConditionalBlades.ID)
@GameTestHolder(ConditionalBlades.ID)
@PrefixGameTestTemplate(false)
public final class ConditionalBlades {
    public static final String ID = "conditional_blades";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final RegistryObject<Item> STORMBLADE = ITEMS.register("stormblade", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));
    static final RegistryObject<Item> MOONFANG = ITEMS.register("moonfang", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));
    static final RegistryObject<Item> BLOODTHORN = ITEMS.register("bloodthorn", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));
    static final RegistryObject<Item> FROSTBRAND = ITEMS.register("frostbrand", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));

    public ConditionalBlades(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModEventBus());
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void hit(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Player p)) return;
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel world)) return;
        ItemStack held = p.getMainHandItem();
        if (ITEMS.getEntries().stream().noneMatch(entry -> held.is(entry.get()))) return;
        int hits = held.getOrCreateTag().getInt("Kinetic") + 1;
        held.getOrCreateTag().putInt("Kinetic", hits % 10);
        if (hits == 10) {
            event.setAmount(event.getAmount() * 2);
            world.sendParticles(ParticleTypes.CRIT, victim.getX(), victim.getY()+1, victim.getZ(), 16, .4, .4, .4, .1);
        }
        if (held.is(BLOODTHORN.get()) && victim.getHealth() < victim.getMaxHealth() / 2)
            event.setAmount(event.getAmount() * 1.75f);
        if (held.is(MOONFANG.get()) && world.isNight() && world.getMoonPhase() == 0 && victim.getMobType() == MobType.UNDEAD) {
            event.setAmount(event.getAmount() * 1.5f);
            victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100));
        }
        if (held.is(FROSTBRAND.get()) && (p.getY() > 100 || world.getBiome(p.blockPosition()).value().coldEnoughToSnow(p.blockPosition())))
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
        if (held.is(STORMBLADE.get()) && world.isThundering()) {
            world.sendParticles(ParticleTypes.ELECTRIC_SPARK, victim.getX(), victim.getY()+1, victim.getZ(), 24, .6, .5, .6, .1);
            for (Monster mob : world.getEntitiesOfClass(Monster.class, victim.getBoundingBox().inflate(2)))
                if (mob != victim) mob.hurt(world.damageSources().magic(), 2);
            event.setAmount(event.getAmount()+2);
        }
    }

    @GameTest(template = "empty")
    public static void executeThreshold(GameTestHelper test) {
        Player p = test.makeMockPlayer();
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BLOODTHORN.get()));
        Zombie z = test.spawn(EntityType.ZOMBIE, 2,1,2);
        z.setHealth(9);
        var e = new LivingHurtEvent(z, p.damageSources().playerAttack(p), 4);
        MinecraftForge.EVENT_BUS.post(e);
        test.assertTrue(e.getAmount() == 7, "Expected finishing damage");
        test.succeed();
    }

    @GameTest(template = "empty")
    public static void tenthStrike(GameTestHelper test) {
        Player p = test.makeMockPlayer();
        var sword = new ItemStack(BLOODTHORN.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, sword);
        Zombie z = test.spawn(EntityType.ZOMBIE, 2,1,2);
        for(int i=1;i<=11;i++){
            var e = new LivingHurtEvent(z, p.damageSources().playerAttack(p), 4);
            MinecraftForge.EVENT_BUS.post(e);
            test.assertTrue(e.getAmount() == (i==10 ? 8 : 4), "Unexpected charge at hit " + i);
        }
        test.succeed();
    }
}
