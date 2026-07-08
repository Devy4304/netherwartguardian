package devy4304.netherwartguardian;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        // 1. Map out all your individual crop variables
        Map<String, CropField> crops = getStringCropFieldMap();

        // 2. Prepare the Crops category builder
        ConfigCategory.Builder cropsCategoryBuilder = ConfigCategory.createBuilder()
                .name(Component.literal("Crops"));

        // 3. Populate the Crops category automatically using the map loop
        for (Map.Entry<String, CropField> entry : crops.entrySet()) {
            String displayName = entry.getKey();
            CropField field = entry.getValue();

            cropsCategoryBuilder.option(Option.<Boolean>createBuilder()
                    .name(Component.literal("Protect " + displayName))
                    .description(OptionDescription.of(Component.literal("Toggles protection of " + displayName + ".")))
                    .binding(true, field.getter, field.setter)
                    .controller(TickBoxControllerBuilder::create)
                    .build());
        }

        // 4. Combine everything into your clean YACL final block
        return parent -> YetAnotherConfigLib.createBuilder()
                .title(Component.literal("Nether Wart Guardian"))

                // Your original custom General settings category
                .category(ConfigCategory.createBuilder()
                        .name(Component.literal("General"))
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Enable Mod"))
                                .description(OptionDescription.of(Component.literal("Completely enables or disables the entire mod.")))
                                .binding(
                                        true,
                                        () -> Netherwartguardian.config.modEnabled,
                                        newValue -> Netherwartguardian.config.modEnabled = newValue
                                )
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Enable Crouch Bypass"))
                                .description(OptionDescription.of(Component.literal("Crouch to bypass the protection of crops.")))
                                .binding(
                                        true,
                                        () -> Netherwartguardian.config.crouchEnabled,
                                        newValue -> Netherwartguardian.config.crouchEnabled = newValue
                                )
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.literal("Bypass in Creative Mode"))
                                .description(OptionDescription.of(Component.literal("Allows players in Creative Mode to break immature crops without restrictions.")))
                                .binding(
                                        true,
                                        () -> Netherwartguardian.config.creativeModeExclusion,
                                        newValue -> Netherwartguardian.config.creativeModeExclusion = newValue
                                )
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .build())

                // The dynamically generated Crops category
                .category(cropsCategoryBuilder.build())

                .save(Netherwartguardian::saveConfig)
                .build()
                .generateScreen(parent);
    }

    private static @NonNull Map<String, CropField> getStringCropFieldMap() {
        Map<String, CropField> crops = new LinkedHashMap<>();
        crops.put("Nether Wart", new CropField(() -> Netherwartguardian.config.protectNetherWart, val -> Netherwartguardian.config.protectNetherWart = val));
        crops.put("Wheat", new CropField(() -> Netherwartguardian.config.protectWheat, val -> Netherwartguardian.config.protectWheat = val));
        crops.put("Beetroots", new CropField(() -> Netherwartguardian.config.protectBeetroots, val -> Netherwartguardian.config.protectBeetroots = val));
        crops.put("Carrots", new CropField(() -> Netherwartguardian.config.protectCarrots, val -> Netherwartguardian.config.protectCarrots = val));
        crops.put("Potatoes", new CropField(() -> Netherwartguardian.config.protectPotatoes, val -> Netherwartguardian.config.protectPotatoes = val));
        crops.put("Sweet Berry Bushes", new CropField(() -> Netherwartguardian.config.protectSweetBerryBush, val -> Netherwartguardian.config.protectSweetBerryBush = val));
        return crops;
    }

    // Small helper record to keep track of getters/setters in the map loop
    private record CropField(Supplier<Boolean> getter, Consumer<Boolean> setter) {}
}