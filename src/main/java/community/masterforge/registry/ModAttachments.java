package community.masterforge.registry;

import com.mojang.serialization.Codec;
import community.masterforge.MasterForge;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    private ModAttachments() {}

    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MasterForge.MOD_ID);
    // Keep the attachment ID readable in existing worlds. The previous delivered flag referred to the removed item.
    public static final Supplier<AttachmentType<Boolean>> RECEIVED_GUIDE =
        ATTACHMENTS.register("received_guide", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL.optionalFieldOf("native_delivered", false)).copyOnDeath().build());
    public static final Supplier<AttachmentType<List<ItemStack>>> SOULBOUND_TOOLS =
        ATTACHMENTS.register("soulbound_tools", () -> AttachmentType
            .<List<ItemStack>>builder(() -> List.of()).serialize(ItemStack.CODEC.listOf().fieldOf("tools")).build());
    public static final Supplier<AttachmentType<Double>> SLIME_BOUNCE =
        ATTACHMENTS.register("slime_bounce", () -> AttachmentType.builder(() -> 0D).build());
    public static final Supplier<AttachmentType<Optional<UUID>>> PIGGYBACK_LINK =
        ATTACHMENTS.register("piggyback_link", () -> AttachmentType
            .<Optional<UUID>>builder(Optional::empty).build());
}
