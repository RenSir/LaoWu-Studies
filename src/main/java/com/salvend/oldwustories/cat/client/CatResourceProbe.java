package com.salvend.oldwustories.cat.client;

import java.util.List;
import java.util.Set;

import com.salvend.oldwustories.OldWuStories;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 猫音效资源的加载自检：进世界后把资源管理器里与本模组音效相关的几项打进日志。
 *
 * <p>只在客户端首次 tick 时跑一次。音效是运行时从资源包里按 {@code sounds.json}
 * 组装的，注册成功但资源读不到时游戏只会打一条警告、不会崩，因此需要主动取值确认。
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = OldWuStories.MOD_ID, value = Dist.CLIENT)
public final class CatResourceProbe {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    private static boolean checked;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || checked) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ResourceManager resources = mc.getResourceManager();
        if (resources == null) {
            return;
        }
        checked = true;

        Set<String> namespaces = resources.getNamespaces();
        LOGGER.info("[LaoWu Studies/Cat] probe namespace present: {}", namespaces.contains(OldWuStories.MOD_ID));

        ResourceLocation definition = new ResourceLocation(OldWuStories.MOD_ID, "sounds.json");
        try {
            List<Resource> stack = resources.getResourceStack(definition);
            LOGGER.info("[LaoWu Studies/Cat] probe sounds.json stack size: {}", stack.size());
            for (Resource resource : stack) {
                LOGGER.info("[LaoWu Studies/Cat] probe sounds.json provider: {}", resource.sourcePackId());
            }
        } catch (Exception e) {
            LOGGER.info("[LaoWu Studies/Cat] probe sounds.json unavailable: {}", e.toString());
        }

        ResourceLocation clip = new ResourceLocation(OldWuStories.MOD_ID, "sounds/cat_hiss_1.ogg");
        try {
            LOGGER.info("[LaoWu Studies/Cat] probe clip present: {}", resources.getResource(clip).isPresent());
        } catch (Exception e) {
            LOGGER.info("[LaoWu Studies/Cat] probe clip unavailable: {}", e.toString());
        }
    }

    private CatResourceProbe() {}
}
