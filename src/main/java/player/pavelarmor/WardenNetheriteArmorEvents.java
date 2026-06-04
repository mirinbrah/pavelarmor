package player.pavelarmor;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class WardenNetheriteArmorEvents {
    private static final float FALL_REDUCTION_PER_PIECE = 0.04F;
    private static final float FIRE_REDUCTION_PER_PIECE = 0.03F;
    private static final float WITHER_REDUCTION_PER_PIECE = 0.025F;
    private static final String STARTER_GUIDE_GIVEN_TAG = "pavelarmor_starter_guide_given";

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("pavelarmor")
                .then(Commands.literal("give_armor")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> giveArmor(context, context.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(context -> giveArmor(context, EntityArgument.getPlayer(context, "target")))))
                .then(Commands.literal("guide")
                        .executes(context -> giveGuide(context.getSource().getPlayerOrException()))));
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        int pieces = countArmorPieces(player);
        if (pieces == 0) {
            return;
        }

        float reduction = 0.0F;
        if (event.getSource().is(DamageTypes.FALL)) {
            reduction = FALL_REDUCTION_PER_PIECE * pieces;
        } else if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
            reduction = FIRE_REDUCTION_PER_PIECE * pieces;
        } else if (event.getSource().is(DamageTypes.WITHER)) {
            reduction = WITHER_REDUCTION_PER_PIECE * pieces;
        }

        if (reduction > 0.0F) {
            event.setAmount(event.getAmount() * (1.0F - reduction));
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) {
            return;
        }

        Player player = event.player;
        if (player.tickCount % 100 == 0 && countArmorPieces(player) == 4 && player.getHealth() < player.getMaxHealth()) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, true, false, true));
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        if (!player.getPersistentData().getBoolean(STARTER_GUIDE_GIVEN_TAG)) {
            giveItem(player, new ItemStack(Pavelarmor.ARMOR_GUIDE.get()));
            player.getPersistentData().putBoolean(STARTER_GUIDE_GIVEN_TAG, true);
        }
    }

    private static int giveArmor(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        giveItem(player, new ItemStack(Pavelarmor.WARDEN_NETHERITE_HELMET.get()));
        giveItem(player, new ItemStack(Pavelarmor.WARDEN_NETHERITE_CHESTPLATE.get()));
        giveItem(player, new ItemStack(Pavelarmor.WARDEN_NETHERITE_LEGGINGS.get()));
        giveItem(player, new ItemStack(Pavelarmor.WARDEN_NETHERITE_BOOTS.get()));

        context.getSource().sendSuccess(() -> Component.translatable("commands.pavelarmor.give_armor.success", player.getDisplayName()), true);
        return 1;
    }

    private static int giveGuide(ServerPlayer player) {
        giveItem(player, new ItemStack(Pavelarmor.ARMOR_GUIDE.get()));
        player.sendSystemMessage(Component.translatable("commands.pavelarmor.guide.success"));
        return 1;
    }

    private static void giveItem(ServerPlayer player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static int countArmorPieces(Player player) {
        int pieces = 0;
        for (ItemStack stack : player.getArmorSlots()) {
            if (stack.getItem() instanceof WardenNetheriteArmorItem) {
                pieces++;
            }
        }
        return pieces;
    }
}
