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
    private static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS =
        DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final RegistryObject<net.minecraft.sounds.SoundEvent> SIGNAL =
        SOUNDS.register("signal", () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(ID, "signal")));

    private static void signal(Entity source) {
        source.level().playSound(null, source.blockPosition(), SIGNAL.get(),
            net.minecraft.sounds.SoundSource.PLAYERS, .65f, 1f);
    }

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final RegistryObject<Item> STORMBLADE = ITEMS.register("stormblade", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));
    static final RegistryObject<Item> MOONFANG = ITEMS.register("moonfang", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));
    static final RegistryObject<Item> BLOODTHORN = ITEMS.register("bloodthorn", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));
    static final RegistryObject<Item> FROSTBRAND = ITEMS.register("frostbrand", () -> new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));

    public ConditionalBlades(FMLJavaModLoadingContext context) {
        ITEMS.register(context.getModEventBus());
        SOUNDS.register(context.getModEventBus());
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void hit(LivingHurtEvent event) {
        if (!(event.getSource().getDirectEntity() instanceof Player p)) return;
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel world)) return;
        ItemStack held = p.getMainHandItem();
        if (ITEMS.getEntries().stream().noneMatch(entry -> held.is(entry.get()))) return;
        if (event.getAmount() <= 0 || p.isSpectator() || p.isAlliedTo(victim)) return;
        int hits = Math.floorMod(held.getOrCreateTag().getInt("Kinetic"), 10) + 1;
        if (hits == 9) p.displayClientMessage(Component.literal("Charged | Strike or crouch-hit to repel"), true);
        held.getOrCreateTag().putInt("Kinetic", hits % 10);
        if (hits == 10) {
            signal(p);
            if (p.isShiftKeyDown()) {
                for (Monster mob : world.getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(4))) {
                    if (p.isAlliedTo(mob) || mob.distanceToSqr(p) > 16 || !p.hasLineOfSight(mob)) continue;
                    mob.knockback(1.2, p.getX()-mob.getX(), p.getZ()-mob.getZ());
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40));
                }
            } else event.setAmount(event.getAmount() * 2);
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
                if (mob != victim && !p.isAlliedTo(mob) && victim.hasLineOfSight(mob)) mob.hurt(world.damageSources().magic(), 2);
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

    @GameTest(template = "empty")
    public static void repelConsumesCharge(GameTestHelper test) {
        Player p = test.makeMockPlayer();
        p.setShiftKeyDown(true);
        var sword = new ItemStack(BLOODTHORN.get());
        sword.getOrCreateTag().putInt("Kinetic", 9);
        p.setItemInHand(InteractionHand.MAIN_HAND, sword);
        Zombie z = test.spawn(EntityType.ZOMBIE, 2,1,2);
        var event = new LivingHurtEvent(z, p.damageSources().playerAttack(p), 4);
        MinecraftForge.EVENT_BUS.post(event);
        test.assertTrue(event.getAmount() == 4 && sword.getTag().getInt("Kinetic")==0, "Repel also doubled damage");
        test.succeed();
    }
}
