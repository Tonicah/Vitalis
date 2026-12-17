package es.tonicah.vitalis;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.particles.ParticleTypes;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

final class ClinicalItem extends Item {
    private static final String KEY="vitalis:case", INDEX="vitalis:index";
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("vitalis","symptom");
    static final ModConfigSpec CONFIG;
    private static final ModConfigSpec.BooleanValue LETHAL, AUDIO, VISUAL, GESTURES;
    private static final ModConfigSpec.DoubleValue VOLUME;
    static {
        var b=new ModConfigSpec.Builder();
        LETHAL=b.comment("Critical cases can cause lethal damage in survival.").define("lethalCases",true);
        AUDIO=b.comment("Play occasional symptom sounds nearby.").define("symptomSounds",true);
        VOLUME=b.comment("Symptom volume from 0.0 (silent) to 1.0.").defineInRange("symptomVolume",.75,0.0,1.0);
        VISUAL=b.comment("Show symptoms including sweat in third person.").define("symptomParticles",true);
        GESTURES=b.comment("Animate coughs, shivering and abdominal pain.").define("symptomGestures",true);
        CONFIG=b.build();
    }
    private final Condition scenario;
    private final boolean catalog;
    ClinicalItem(Condition scenario) { this(scenario,false); }
    ClinicalItem(Condition scenario,boolean catalog) {
        super(new Item.Properties().stacksTo(1));
        this.scenario=scenario;
        this.catalog=catalog;
    }

    private static void adjust(ServerPlayer p, Holder<Attribute> key, double amount) {
        var a=p.getAttribute(key);
        if(a==null) return;
        var old=a.getModifier(ID);
        if(old!=null && old.amount()==amount) return;
        if(old!=null) a.removeModifier(ID);
        if(amount!=0) a.addTransientModifier(new AttributeModifier(ID,amount,
                key==Attributes.MAX_HEALTH ? AttributeModifier.Operation.ADD_VALUE : AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    private static void apply(ServerPlayer p,Condition c,int t,int roll) {
        double f=c.factor(t,roll)/6.0;
        adjust(p,Attributes.MOVEMENT_SPEED,-c.walk*f/100);
        adjust(p,Attributes.BLOCK_BREAK_SPEED,-c.mine*f/100);
        adjust(p,Attributes.ATTACK_SPEED,-c.attack*f/100);
        adjust(p,Attributes.MAX_HEALTH,c==Condition.PLAGUE ? -12*f : 0);
        if(p.getHealth()>p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        CaseEffect.sync(p,c,t);
        boolean critical = c.critical(t, roll);
        int grade = c.severity(t, roll);
        var profile = VisionProfile.forCase(c, critical ? 1 : f, grade);
        if (c.complication(roll) && t <= 1200) {
            profile = profile.combine(VisionProfile.forCase(Condition.PNEUMONIA, f, grade));
        }
        VisionPayload.sync(p, profile);
        FaceState.set(p, VISUAL.get() ? FacePattern.frame(c, t) : 0);
        if(c.complication(roll) && t<=1200) CaseEffect.sync(p,Condition.PNEUMONIA,t);
    }
    private static void clear(ServerPlayer p) {
        if (p.getPersistentData().getCompound(KEY).contains("gestureUntil")) GesturePayload.send(p, Gesture.NONE);
        p.getPersistentData().remove(KEY);
        CaseEffect.clear(p);
        VisionPayload.sync(p, VisionProfile.CLEAR);
        FaceState.set(p, 0);
        adjust(p,Attributes.MOVEMENT_SPEED,0);
        adjust(p,Attributes.BLOCK_BREAK_SPEED,0);
        adjust(p,Attributes.ATTACK_SPEED,0);
        adjust(p,Attributes.MAX_HEALTH,0);
    }
    static void cancelNatural(ServerPlayer player) {
        var data = NaturalCases.initialize(player);
        NaturalCases.cancel(data);
        if (!testing(player)) {
            clear(player);
            GesturePayload.send(player, Gesture.NONE);
        }
    }

    private static void msg(ServerPlayer p,net.minecraft.network.chat.MutableComponent text,boolean red) {
        p.displayClientMessage(text.withStyle(red?ChatFormatting.RED:ChatFormatting.AQUA),true);
    }
    private static void report(ServerPlayer p,Condition c,int t,int roll) {
        if(c==null || Condition.phase(t)==null) { msg(p,Component.translatable("clinical.vitalis.empty"),false); return; }
        boolean risk=c.critical(t,roll);
        String stage = risk ? (LETHAL.get() ? "clinical.vitalis.danger" : "clinical.vitalis.safe") :
                c.factor(t,roll)==0 ? "clinical.vitalis.asymptomatic" : Condition.phase(t).key();
        msg(p,Component.translatable("clinical.vitalis.report", Condition.display(c.id), Component.translatable(stage), (t+19)/20),risk);
    }
    private static Component value(ServerPlayer p,Holder<Attribute> key,String name) {
        var a=p.getAttribute(key);
        var m=a==null?null:a.getModifier(ID);
        return m == null ? Component.empty() : Component.translatable("clinical.vitalis." + name, Math.round(-m.amount()*100));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if(player instanceof ServerPlayer p) {
            var data=p.getPersistentData();
            var state=data.getCompound(KEY);
            var active=Condition.fromId(state.getString("id"));
            int t=state.getInt("ticks"),roll=state.getInt("roll");
            Condition selected=scenario;
            if(catalog) {
                Condition[] options=Condition.values();
                int index=Math.floorMod(data.getInt(INDEX),options.length);
                if(p.isShiftKeyDown()) {
                    index=(index+1)%options.length;
                    data.putInt(INDEX,index);
                    msg(p,Component.translatable("clinical.vitalis.catalog", index+1, options.length, Condition.display(options[index].id)),false);
                    p.getCooldowns().addCooldown(this,6);
                    return InteractionResultHolder.success(stack);
                }
                selected=options[index];
            }
            if(selected==null) {
                if(p.isShiftKeyDown()) {
                    if (p.hasPermissions(2)) {
                        data.remove(KEY);
                        cancelNatural(p);
                        msg(p,Component.translatable("clinical.vitalis.cancelled"),false);
                    } else if (testing(p)) {
                        clear(p);
                        msg(p,Component.translatable("clinical.vitalis.vial"),false);
                    } else {
                        msg(p,Component.translatable("clinical.vitalis.permission"),true);
                    }
                } else if(active!=null && Condition.phase(t)!=null) {
                    msg(p,Component.translatable("clinical.vitalis.level",active.severity(t,roll),(t+19)/20)
                        .append(value(p,Attributes.MOVEMENT_SPEED,"walk"))
                        .append(value(p,Attributes.BLOCK_BREAK_SPEED,"mine"))
                        .append(value(p,Attributes.ATTACK_SPEED,"attack")),active.critical(t,roll));
                } else NaturalCases.chart(p);
            } else {
                clear(p);
                state=new CompoundTag();
                roll=p.getRandom().nextInt(100);
                state.putString("id",selected.id);
                state.putInt("ticks",Condition.DURATION);
                state.putInt("roll",roll);
                data.put(KEY,state);
                apply(p,selected,Condition.DURATION,roll);
                report(p,selected,Condition.DURATION,roll);
                if(LETHAL.get() && (selected.grade==4 || selected==Condition.FLU))
                    p.sendSystemMessage(Component.translatable("clinical.vitalis.warning").withStyle(ChatFormatting.GOLD));
                p.getCooldowns().addCooldown(this,15);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
    }

    static void heal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!testing(p)) {
            event.setAmount(event.getAmount() * (1 - NaturalCases.read(p).getFloat("healingReduction")));
            return;
        }
        var state=p.getPersistentData().getCompound(KEY);
        Condition c=Condition.fromId(state.getString("id"));
        if(c==null) return;
        int t=state.getInt("ticks"),roll=state.getInt("roll");
        float reduction=c.heal*c.factor(t,roll)/600f;
        if(c.complication(roll) && t<=1200 && t>600) reduction=Math.max(reduction,.65f);
        event.setAmount(event.getAmount()*(1-reduction));
    }

    private static void symptoms(ServerPlayer p,Condition c,int t,int roll) {
        if(c.factor(t,roll)==0) return;
        boolean lungs=c.complication(roll) && t<=1200;
        if (t % 40 == 0 && VisionProfile.sweats(c)) sweat(p);
        if (t % 160 == 0) {
            var signal = lungs ? Condition.Signal.BREATH : c.signal;
            penalize(p, signal);
            emitParticle(p, signal, c == Condition.COLD, null);
        }
    }

    private static void sweat(ServerPlayer p) {
        if (VISUAL.get()) {
            for(int side:new int[]{-1,1}) {
                double angle=Math.toRadians(p.getYHeadRot()+side*55);
                p.serverLevel().sendParticles(ParticleTypes.FALLING_WATER,p.getX()-.34*Math.sin(angle),
                    p.getEyeY()+.04,p.getZ()+.34*Math.cos(angle),1,.025,.02,.025,.005);
            }
        }
    }

    private static void penalize(ServerPlayer p, Condition.Signal signal) {
        if(signal==Condition.Signal.GUT) p.causeFoodExhaustion(3);
        if(signal==Condition.Signal.SNEEZE) p.causeFoodExhaustion(.5f);
        if(signal==Condition.Signal.BREATH || signal==Condition.Signal.COUGH) {
            p.setSprinting(false);
            p.causeFoodExhaustion(1.5f);
        }
    }

    private static void emitParticle(ServerPlayer p, Condition.Signal signal, boolean smallSneeze,
                                     java.util.Set<net.minecraft.core.particles.SimpleParticleType> emitted) {
        if(VISUAL.get() && signal != Condition.Signal.SKIN
                && signal != Condition.Signal.EAR) {
            var particle=switch(signal) {
                case SNEEZE -> ParticleTypes.SNEEZE;
                case COUGH,BREATH -> ParticleTypes.CLOUD;
                case GUT -> ParticleTypes.ITEM_SLIME;
                case JOINT -> ParticleTypes.CRIT;
                case CHILL -> ParticleTypes.SNOWFLAKE;
                case EYE -> ParticleTypes.FALLING_WATER;
                default -> ParticleTypes.SPLASH;
            };
            if (emitted != null && !emitted.add(particle)) return;
            var visual = smallSneeze && signal == Condition.Signal.SNEEZE ? ColdParticles.SNEEZE.get() : particle;
            p.serverLevel().sendParticles(visual,p.getX(),p.getEyeY()-.15,p.getZ(),3,.22,.07,.22,.018);
        }
    }

    static boolean testing(ServerPlayer player) {
        return player.getPersistentData().contains(KEY);
    }

    static void presentNatural(ServerPlayer player, CompoundTag data, List<NaturalCases.Symptoms> symptoms) {
        double movement = 0;
        double mining = 0;
        double attack = 0;
        double maxHealth = 0;
        double healing = 0;
        var effects = new EnumMap<Condition, Integer>(Condition.class);
        long age = data.getLong("age");
        NaturalCases.Symptoms pulse = null;
        var vision = VisionProfile.CLEAR;
        for (var symptom : symptoms) {
            var condition = symptom.condition();
            double intensity = symptom.intensity();
            movement = Math.max(movement, condition.walk * intensity / 100);
            mining = Math.max(mining, condition.mine * intensity / 100);
            attack = Math.max(attack, condition.attack * intensity / 100);
            healing = Math.max(healing, condition.heal * intensity / 100);
            if (condition == Condition.PLAGUE) maxHealth = -12 * intensity;
            effects.merge(condition, symptom.seconds() * 20, Math::max);
            boolean acuteCritical = symptom.severity() == 4
                    && Condition.phase(symptom.phaseTicks()) == Condition.Phase.PEAK;
            if (acuteCritical && (pulse == null || pulse.condition() == Condition.ASTHMA && condition != Condition.ASTHMA)) pulse = symptom;
            int grade = switch (Condition.phase(symptom.phaseTicks())) {
                case EARLY -> Math.min(2, symptom.severity() + 1);
                case PEAK -> symptom.severity() + 1;
                case RECOVERY -> 1;
            };
            vision = vision.combine(VisionProfile.forCase(condition, intensity, grade));
        }
        var dominant = symptoms.stream().max(Comparator.comparingDouble(NaturalCases.Symptoms::intensity));
        FaceState.set(player, VISUAL.get() && dominant.isPresent() ? FacePattern.frame(
                dominant.get().condition(), dominant.get().phaseTicks()) : 0);
        if (dominant.isPresent()) {
            if (VISUAL.get() && age % 2 == 0) {
                if (symptoms.stream().anyMatch(s -> VisionProfile.sweats(s.condition()))) {
                    sweat(player);
                }
                if (age % 8 == 0) {
                    var emitted = new java.util.HashSet<net.minecraft.core.particles.SimpleParticleType>();
                    boolean smallSneeze = symptoms.stream().anyMatch(s -> s.condition() == Condition.COLD);
                    for (var symptom : symptoms) emitParticle(player, symptom.condition().signal, smallSneeze, emitted);
                }
            }
            if (age % 8 == 0) penalize(player, dominant.get().condition().signal);
            CaseSounds.natural(player, data, symptoms, dominant.get(), AUDIO.get() ? VOLUME.get().floatValue() : 0f, GESTURES.get());
        }
        CaseEffect.syncNatural(player, effects);
        VisionPayload.sync(player, vision);
        adjust(player, Attributes.MOVEMENT_SPEED, -movement);
        adjust(player, Attributes.BLOCK_BREAK_SPEED, -mining);
        adjust(player, Attributes.ATTACK_SPEED, -attack);
        adjust(player, Attributes.MAX_HEALTH, maxHealth);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
        data.putFloat("healingReduction", (float) healing);
        if (pulse != null && LETHAL.get() && age >= data.getLong("damageAfter") && age % 10 == 0
                && !player.isCreative() && !player.isSpectator()) {
            NaturalDiseaseEvents.damage(player, data, pulse);
        }
    }

    static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer p) || !p.getPersistentData().contains(KEY)) return;
        var state=p.getPersistentData().getCompound(KEY);
        int t=state.getInt("ticks")-1;
        if(Condition.phase(t)==null || !p.isAlive()) {
            clear(p);
            if(p.isAlive()) report(p,null,0,0);
            return;
        }
        state.putInt("ticks",t);
        if(t%20!=0 && p.tickCount!=1) return;
        var c=Condition.fromId(state.getString("id"));
        if(c==null) { clear(p); return; }
        int roll=state.getInt("roll");
        apply(p,c,t,roll);
        symptoms(p,c,t,roll);
        CaseSounds.tick(p,state,c,t,roll,AUDIO.get() ? VOLUME.get().floatValue() : 0f, GESTURES.get());
        if(t==1200 && c.complication(roll)) msg(p,Component.translatable("clinical.vitalis.complication", Condition.display(Condition.PNEUMONIA.id)),true);
        if(t==1800 || t==600 || (c.critical(t,roll) && t%40==20)) report(p,c,t,roll);
        if(c.damagePulse(t,roll,LETHAL.get()) && !p.isCreative() && !p.isSpectator())
            p.hurt(p.damageSources().magic(),6f);
    }
}
