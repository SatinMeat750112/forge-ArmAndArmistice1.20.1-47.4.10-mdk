package net.satinmeat750112.armsandarmistice.loot;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.satinmeat750112.armsandarmistice.ArmsAndArmistice;
import net.satinmeat750112.armsandarmistice.item.Moditems;

public class CottonSeedLootModifier extends LootModifier {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ArmsAndArmistice.MODID);
    public static final RegistryObject<Codec<CottonSeedLootModifier>> CODEC = SERIALIZERS.register("cotton_seeds",
            () -> RecordCodecBuilder.create(instance -> codecStart(instance).apply(instance, CottonSeedLootModifier::new)));
    public CottonSeedLootModifier(LootItemCondition[] conditions) { super(conditions); }
    @Override protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.add(new ItemStack(Moditems.COTTON_SEEDS.get()));
        return loot;
    }
    @Override public Codec<? extends IGlobalLootModifier> codec() { return CODEC.get(); }
}
