package com.salvend.oldwustories.cat;

import com.salvend.oldwustories.OldWuStories;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(OldWuStories.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FamousCatVariantGameTests {
    @GameTest(template = "variant_test_empty")
    public static void naturalSpawns(GameTestHelper test) {
        Cat cat = test.spawn(EntityType.CAT, 2, 1, 2);
        Set<CatVariant> seen = new HashSet<>();
        for (int i = 0; i < 600; i++) {
            cat.finalizeSpawn(test.getLevel(), test.getLevel().getCurrentDifficultyAt(cat.blockPosition()),
                    MobSpawnType.NATURAL, null, null);
            seen.add(cat.getVariant());
        }
        test.assertTrue(seen.containsAll(Set.of(FamousCatVariants.CHOUJU.get(),
                FamousCatVariants.XIAOBIGA.get(), FamousCatVariants.DAKAIMEN.get())) && seen.size() > 3,
                "Natural rolls must include all three famous variants and vanilla variants");
        test.succeed();
    }

    @GameTest(template = "variant_test_empty")
    public static void nameTagsAndSave(GameTestHelper test) {
        Player player = test.makeMockSurvivalPlayer();
        Cat cat = test.spawn(EntityType.CAT, 2, 1, 2);
        for (String name : new String[]{"丑橘", "小鼻噶", "大开门"}) {
            ItemStack tag = new ItemStack(Items.NAME_TAG);
            tag.setHoverName(Component.literal(name));
            tag.interactLivingEntity(player, cat, InteractionHand.MAIN_HAND);
            CatVariant variant = FamousCatVariants.byName(name);
            test.assertTrue(cat.getVariant() == variant && tag.isEmpty(), "Naming must set " + name);
            CompoundTag saved = cat.saveWithoutId(new CompoundTag());
            Cat copy = EntityType.CAT.create(test.getLevel());
            copy.load(saved);
            test.assertTrue(copy.getVariant() == variant, "Variant must survive save/load: " + name);
        }
        test.succeed();
    }

    @GameTest(template = "variant_test_empty")
    public static void ocelotTrustConversion(GameTestHelper test) {
        Player player = test.makeMockSurvivalPlayer();
        Ocelot ocelot = new Ocelot(EntityType.OCELOT, test.getLevel()) {
            @Override
            protected void registerGoals() {}
        };
        var position = test.absolutePos(new BlockPos(2, 1, 2));
        ocelot.moveTo(position.getX(), position.getY(), position.getZ());
        test.getLevel().addFreshEntity(ocelot);
        player.moveTo(ocelot.getX(), ocelot.getY(), ocelot.getZ() + 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COD));
        long seed = 0;
        RandomSource random = RandomSource.create(seed);
        CatVariant expected;
        while (true) {
            if (random.nextInt(3) == 0) {
                expected = FamousCatVariants.roll(random);
                if (expected != null) {
                    break;
                }
            }
            random.setSeed(++seed);
        }
        ocelot.getRandom().setSeed(seed);
        ocelot.mobInteract(player, InteractionHand.MAIN_HAND);
        var cats = test.getLevel().getEntitiesOfClass(Cat.class, ocelot.getBoundingBox().inflate(2));
        test.assertTrue(ocelot.isRemoved(), "The successful trust roll should remove the ocelot");
        test.assertTrue(cats.size() == 1, "Expected one converted cat, found " + cats.size());
        test.assertTrue(player.getUUID().equals(cats.get(0).getOwnerUUID())
                        && cats.get(0).getVariant() == expected,
                "First successful trust roll should convert and tame the expected cat");
        test.succeed();
    }

    private FamousCatVariantGameTests() {}
}
