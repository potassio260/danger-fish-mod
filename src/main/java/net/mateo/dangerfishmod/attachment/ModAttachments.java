package net.mateo.dangerfishmod.attachment;

import com.mojang.serialization.Codec;
import net.mateo.dangerfishmod.DangerFishMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DangerFishMod.MOD_ID);

    public static final Supplier<AttachmentType<Integer>> LATCHED_FISH_COUNT =
            ATTACHMENT_TYPES.register("latched_fish_count",
                    () -> AttachmentType.builder(() -> 0)
                            .serialize(Codec.INT)
                            .build());

    public static void register(IEventBus eventBus) {
        ATTACHMENT_TYPES.register(eventBus);
    }
}
