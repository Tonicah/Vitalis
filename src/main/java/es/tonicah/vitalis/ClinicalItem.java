package es.tonicah.vitalis;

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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;

final class ClinicalItem extends Item {
    private static final String KEY="vitalis:case", INDEX="vitalis:index";
    private static final ResourceLocation ID=ResourceLocation.fromNamespaceAndPath("vitalis","symptom");
    static final ModConfigSpec CONFIG;
    private static final ModConfigSpec.BooleanValue LETHAL, AUDIO, VISUAL;
    static {
        var b=new ModConfigSpec.Builder();
        LETHAL=b.comment("Critical cases can cause lethal damage in survival.").define("lethalCases",true);
        AUDIO=b.comment("Play occasional symptom sounds nearby.").define("symptomSounds",true);
        VISUAL=b.comment("Show symptoms including sweat in third person.").define("symptomParticles",true);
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
        if(c.complication(roll) && t<=1200) CaseEffect.sync(p,Condition.PNEUMONIA,t);
    }
    private static void clear(ServerPlayer p) {
        p.getPersistentData().remove(KEY);
        CaseEffect.clear(p);
        adjust(p,Attributes.MOVEMENT_SPEED,0);
        adjust(p,Attributes.BLOCK_BREAK_SPEED,0);
        adjust(p,Attributes.ATTACK_SPEED,0);
        adjust(p,Attributes.MAX_HEALTH,0);
    }
    private static void msg(ServerPlayer p,String text,boolean red) {
        p.displayClientMessage(Component.literal(text).withStyle(red?ChatFormatting.RED:ChatFormatting.AQUA),true);
    }
    private static void report(ServerPlayer p,Condition c,int t,int roll) {
        if(c==null || Condition.phase(t)==null) { msg(p,"Vitalis · Sin enfermedad activa",false); return; }
        boolean risk=c.critical(t,roll);
        String stage=risk ? (LETHAL.get()?"¡Riesgo vital!":"Crítico sin daño") :
                c.factor(t,roll)==0?"Sin síntomas":Condition.phase(t).label;
        msg(p,c.title+" · "+stage+" · "+(t+19)/20+" s",risk);
    }
    private static String value(ServerPlayer p,Holder<Attribute> key,String name) {
        var a=p.getAttribute(key);
        var m=a==null?null:a.getModifier(ID);
        return m==null?"":" · "+name+" −"+Math.round(-m.amount()*100)+"%";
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
                    msg(p,(index+1)+"/"+options.length+" · "+options[index].title+" · Clic para iniciar",false);
                    p.getCooldowns().addCooldown(this,6);
                    return InteractionResultHolder.success(stack);
                }
                selected=options[index];
            }
            if(selected==null) {
                if(p.isShiftKeyDown()) {
                    clear(p);
                    msg(p,"Vitalis · Prueba finalizada",false);
                } else if(active!=null && Condition.phase(t)!=null) {
                    msg(p,"Nivel "+active.severity(t,roll)+" · "+(t+19)/20+" s"
                        +value(p,Attributes.MOVEMENT_SPEED,"Paso")+value(p,Attributes.BLOCK_BREAK_SPEED,"Pico")
                        +value(p,Attributes.ATTACK_SPEED,"Ataque"),active.critical(t,roll));
                } else report(p,null,0,0);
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
                    p.sendSystemMessage(Component.literal("Vitalis · Esta prueba puede ser mortal. Para detenerla, usa la ficha clínica agachado.").withStyle(ChatFormatting.GOLD));
                p.getCooldowns().addCooldown(this,15);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide());
    }

    static void heal(LivingHealEvent event) {
        if(!(event.getEntity() instanceof ServerPlayer p) || !p.getPersistentData().contains(KEY)) return;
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
        var signal=lungs?Condition.Signal.BREATH:c.signal;
        boolean sweat=switch(signal) {
            case FEVER, CHILL, BREATH, PAIN, FATIGUE -> true;
            default -> c==Condition.FLU1918 || c==Condition.PLAGUE;
        };
        if(VISUAL.get() && sweat && t%40==0) {
            for(int side:new int[]{-1,1}) {
                double angle=Math.toRadians(p.getYHeadRot()+side*55);
                p.serverLevel().sendParticles(ParticleTypes.FALLING_WATER,p.getX()-.34*Math.sin(angle),
                    p.getEyeY()+.04,p.getZ()+.34*Math.cos(angle),1,.025,.02,.025,.005);
            }
        }
        if(t%160!=0) return;
        if(signal==Condition.Signal.GUT) p.causeFoodExhaustion(3);
        if(signal==Condition.Signal.SNEEZE) p.causeFoodExhaustion(.5f);
        if(signal==Condition.Signal.BREATH || signal==Condition.Signal.COUGH) {
            p.setSprinting(false);
            p.causeFoodExhaustion(1.5f);
        }
        if(VISUAL.get()) {
            var particle=switch(signal) {
                case SNEEZE -> ParticleTypes.SNEEZE;
                case COUGH,BREATH -> ParticleTypes.CLOUD;
                case SKIN -> ParticleTypes.DAMAGE_INDICATOR;
                case GUT -> ParticleTypes.ITEM_SLIME;
                case JOINT -> ParticleTypes.CRIT;
                case CHILL -> ParticleTypes.SNOWFLAKE;
                case EYE -> ParticleTypes.FALLING_WATER;
                case EAR -> ParticleTypes.NOTE;
                default -> ParticleTypes.SPLASH;
            };
            p.serverLevel().sendParticles(particle,p.getX(),p.getEyeY()-.15,p.getZ(),3,.22,.07,.22,.018);
        }
        if(AUDIO.get()) {
            var sound=switch(signal) {
                case SNEEZE -> SoundEvents.PANDA_SNEEZE;
                case COUGH,BREATH,FATIGUE -> SoundEvents.PLAYER_BREATH;
                case GUT -> SoundEvents.PLAYER_BURP;
                case EAR -> SoundEvents.AMETHYST_BLOCK_CHIME;
                case EYE,SKIN -> SoundEvents.WOOL_HIT;
                case JOINT -> SoundEvents.BONE_BLOCK_HIT;
                case CHILL -> SoundEvents.PLAYER_HURT_FREEZE;
                default -> SoundEvents.PLAYER_HURT;
            };
            p.serverLevel().playSound(null,p.blockPosition(),sound,SoundSource.PLAYERS,.28f,.9f);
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
        if(t==1200 && c.complication(roll)) msg(p,"Complicación · Neumonía",true);
        if(t==1800 || t==600 || (c.critical(t,roll) && t%40==20)) report(p,c,t,roll);
        if(c.damagePulse(t,roll,LETHAL.get()) && !p.isCreative() && !p.isSpectator())
            p.hurt(p.damageSources().magic(),6f);
    }
}
