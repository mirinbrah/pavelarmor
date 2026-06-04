package player.pavelarmor;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

@Mod(Pavelarmor.MODID)
public class Pavelarmor {
    public static final String MODID = "pavelarmor";
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<Item> WARDEN_NETHERITE_HELMET = ITEMS.register("warden_netherite_helmet",
            () -> new WardenNetheriteArmorItem(ArmorItem.Type.HELMET, armorProperties()));
    public static final RegistryObject<Item> WARDEN_NETHERITE_CHESTPLATE = ITEMS.register("warden_netherite_chestplate",
            () -> new WardenNetheriteArmorItem(ArmorItem.Type.CHESTPLATE, armorProperties()));
    public static final RegistryObject<Item> WARDEN_NETHERITE_LEGGINGS = ITEMS.register("warden_netherite_leggings",
            () -> new WardenNetheriteArmorItem(ArmorItem.Type.LEGGINGS, armorProperties()));
    public static final RegistryObject<Item> WARDEN_NETHERITE_BOOTS = ITEMS.register("warden_netherite_boots",
            () -> new WardenNetheriteArmorItem(ArmorItem.Type.BOOTS, armorProperties()));
    public static final RegistryObject<Item> ARMOR_GUIDE = ITEMS.register("armor_guide",
            () -> new ArmorGuideItem(new Item.Properties()));

    public static final RegistryObject<CreativeModeTab> PAVELARMOR_TAB = CREATIVE_MODE_TABS.register("pavelarmor_tab",
            () -> CreativeModeTab.builder()
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> WARDEN_NETHERITE_CHESTPLATE.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ARMOR_GUIDE.get());
                        output.accept(WARDEN_NETHERITE_HELMET.get());
                        output.accept(WARDEN_NETHERITE_CHESTPLATE.get());
                        output.accept(WARDEN_NETHERITE_LEGGINGS.get());
                        output.accept(WARDEN_NETHERITE_BOOTS.get());
                    })
                    .build());

    public Pavelarmor() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreative);

        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(new WardenNetheriteArmorEvents());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private static Item.Properties armorProperties() {
        return new Item.Properties().fireResistant();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Pavel Armor loaded");
        if (Config.logDirtBlock) {
            LOGGER.info("Netherite repair item >> {}", ForgeRegistries.ITEMS.getKey(Items.NETHERITE_INGOT));
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ARMOR_GUIDE.get());
            event.accept(WARDEN_NETHERITE_HELMET.get());
            event.accept(WARDEN_NETHERITE_CHESTPLATE.get());
            event.accept(WARDEN_NETHERITE_LEGGINGS.get());
            event.accept(WARDEN_NETHERITE_BOOTS.get());
        }
    }
}
