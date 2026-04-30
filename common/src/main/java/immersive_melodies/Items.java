package immersive_melodies;

import immersive_melodies.client.animation.ItemAnimators;
import immersive_melodies.client.animation.animators.Animator;
import immersive_melodies.item.InstrumentItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("unused")
public interface Items {
    Map<ResourceLocation, Item> items = new ConcurrentHashMap<>();
    List<ResourceLocation> customInventoryModels = new LinkedList<>();

    /**
     * Items must be constructed inside RegisterEvent for BuiltInRegistries.ITEM,
     * NOT in a static initializer. The latter is triggered by the ModelLoader
     * mixin via Items.customInventoryModels access — far too late, after the
     * ITEM registry has been frozen, causing a launch crash on 1.21.1 NeoForge.
     */
    static void init() {
        if (!items.isEmpty()) return; // idempotent
        register(Common.MOD_ID, "bagpipe", 300, new Vector3f(0.5f, 0.6f, 0.05f));
        register(Common.MOD_ID, "didgeridoo", 400, new Vector3f(0.0f, -0.45f, 1.0f));
        register(Common.MOD_ID, "flute", 100, new Vector3f(0.0f, 0.15f, 0.9f));
        register(Common.MOD_ID, "lute", 300, new Vector3f(0.0f, 0.0f, 0.5f));
        register(Common.MOD_ID, "piano", 500, new Vector3f(0.0f, 0.25f, 0.5f));
        register(Common.MOD_ID, "triangle", 300, new Vector3f(0.0f, 0.0f, 0.6f));
        register(Common.MOD_ID, "trumpet", 100, new Vector3f(0.0f, 0.25f, 1.4f));
        register(Common.MOD_ID, "tiny_drum", 500, new Vector3f(0.0f, 0.25f, 0.5f));
        register(Common.MOD_ID, "vielle", 200, new Vector3f(-0.25f, 0.4f, 0.35f));
        register(Common.MOD_ID, "ender_bass", 100, new Vector3f(0.0f, 0.0f, 0.65f));
        register(Common.MOD_ID, "handpan", 300, new Vector3f(0.0f, 0.25f, 0.5f));
    }

    /**
     * Open method to create custom items, for addons
     *
     * @param namespace Your addon's namespace
     * @param name      Your addon's item name
     * @param animator  Your item's animator. Allows defining how the entity
     *                  model should be animated when playing the instrument.
     * @param sustain   The instruments sustain, in ticks.
     * @param offset    Determines the offset from the player's location
     *                  of the position at which a note particle should be displayed.
     * @return The registered item's provider.
     */
    static Item register(@NotNull String namespace, @NotNull String name, Animator animator, long sustain, Vector3f offset) {
        ResourceLocation identifier = ResourceLocation.fromNamespaceAndPath(namespace, name);
        ItemAnimators.register(identifier, animator);
        return register(namespace, name, sustain, offset);
    }

    /**
     * Open-method to create custom items, for addons.
     * If using this method, make sure to also register an {@link Animator} for your item.
     *
     * @param namespace Your addon's namespace
     * @param name      Your addon's item name
     * @param sustain   The instruments sustain, in ticks.
     * @param offset    Determines the offset from the player's location
     *                  of the position at which a note particle should be displayed.
     * @return The registered item's provider.
     */
    static Item register(@NotNull String namespace, @NotNull String name, long sustain, Vector3f offset) {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(namespace, name);
        Sounds.Instrument instrument = new Sounds.Instrument(namespace, name);
        Item item = new InstrumentItem(baseProps(), instrument, sustain, offset);
        items.put(location, item);
        customInventoryModels.add(location);
        return item;
    }

    static void bootstrap() {
        // nop
    }

    static Item.Properties baseProps() {
        return new Item.Properties().stacksTo(1);
    }

    /** Lookup helper for callers that previously referenced Items.LUTE etc. */
    static Item byName(@NotNull String name) {
        return items.get(ResourceLocation.fromNamespaceAndPath(Common.MOD_ID, name));
    }

    static Collection<ItemStack> getSortedItems() {
        return items.values().stream().map(Item::getDefaultInstance).toList();
    }

    static void registerItems(Common.RegisterHelper<Item> helper) {
        items.forEach(helper::register);
    }
}
