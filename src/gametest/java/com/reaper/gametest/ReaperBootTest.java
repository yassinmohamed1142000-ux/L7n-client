package com.reaper.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Development-only smoke test: starts the real game with Reaper Client loaded, opens a singleplayer world and drives the
 * mod through its keys, then leaves screenshots in the run folder. It checks that things start and open; whether they
 * look right is judged by reading the screenshots. It is not part of the mod jar (see build.gradle, "fabricApi").
 */
public class ReaperBootTest implements FabricClientGameTest {
    private static final Logger LOG = LoggerFactory.getLogger("reaper-boot-test");

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!FabricLoader.getInstance().isModLoaded("reaper")) {
            throw new AssertionError("Reaper Client is not loaded");
        }
        LOG.info("Reaper Client is loaded, version {}",
                FabricLoader.getInstance().getModContainer("reaper").orElseThrow().getMetadata().getVersion());

        context.waitForScreen(TitleScreen.class);
        context.takeScreenshot("reaper-01-title");

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientLevel().waitForChunksRender();
            context.waitTicks(40);
            context.takeScreenshot("reaper-02-hud-default");

            // The menu key (Right Shift): a Reaper screen has to open, and Escape has to close it again.
            context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
            context.waitFor(ReaperBootTest::reaperScreenOpen, 100);
            context.waitTicks(10);
            context.takeScreenshot("reaper-03-menu");
            String screenClass = context.computeOnClient(mc -> mc.screen.getClass().getName());
            LOG.info("Menu opened: {}", screenClass);
            context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
            context.waitFor(mc -> mc.screen == null, 100);

            // Zoom (hold Z): the picture has to change.
            context.getInput().holdKey(GLFW.GLFW_KEY_Z);
            context.waitTicks(15);
            context.takeScreenshot("reaper-04-zoom-held");
            context.getInput().releaseKey(GLFW.GLFW_KEY_Z);
            context.waitTicks(10);

            // A mouse click, then /reaper status in the chat: the answer lists which hooks have been seen working.
            context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
            context.waitTicks(5);
            context.getInput().pressKey(GLFW.GLFW_KEY_SLASH);
            context.waitFor(mc -> mc.screen != null, 60);
            context.getInput().typeChars("reaper status");
            context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
            context.waitTicks(20);
            context.takeScreenshot("reaper-05-status");
            // A second look with the chat history open, to be sure the whole answer is on the picture.
            context.getInput().pressKey(GLFW.GLFW_KEY_T);
            context.waitTicks(10);
            context.takeScreenshot("reaper-06-chat");
            context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
            context.waitTicks(5);
        }
        LOG.info("Reaper boot test finished without an error");
    }

    private static boolean reaperScreenOpen(Minecraft mc) {
        return mc.screen != null && mc.screen.getClass().getName().startsWith("com.reaper.client.mc.");
    }
}
