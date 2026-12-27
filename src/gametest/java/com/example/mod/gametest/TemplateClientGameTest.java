package com.example.mod.gametest;

import com.example.mod.client.TemplateDemo;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.TitleScreen;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

@SuppressWarnings("UnstableApiUsage")
public final class TemplateClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext test) {
        String runtime = SharedConstants.getCurrentVersion().id();
        String compiled = System.getProperty("template.test.compiler");
        String macro = System.getProperty("template.test.macro");
        require(runtime.equals(System.getProperty("template.test.minecraft")), "Wrong runtime: " + runtime);
        String artifact = verifyOrigin();
        require(runtime.equals(TemplateDemo.runtimeVersion()), "The demo reported a different game version");
        require(TemplateDemo.supports(runtime) && TemplateDemo.supports(compiled), "Incomplete packaged version list");
        require(!TemplateDemo.supports("26.40"), "The version check must match exact versions");

        test.waitForScreen(TitleScreen.class);
        var title = test.computeOnClient(mc -> mc.gui.screen());
        test.clickScreenButton("Template Info");
        test.waitForScreen(AlertScreen.class);
        // Inspect the loaded JAR's dialog. Static final constants accessed directly
        // from this test would be inlined from this runtime's compilation instead.
        String message = test.computeOnClient(mc -> mc.gui.screen().getNarrationMessage().getString());
        require(message.contains("Template Info")
                && message.contains("Compiled: " + compiled + " | Runtime: " + runtime + "\n")
                && message.contains("MC_VERSION = " + macro + "\n")
                && message.contains("Screen API: Gui.setScreen")
                && message.contains("Version check: PASS"), "Unexpected dialog: " + message);
        test.takeScreenshot("template-info");
        test.clickScreenButton("gui.back");
        test.waitForScreen(TitleScreen.class);
        require(test.computeOnClient(mc -> mc.gui.screen() == title), "Back did not restore the original title screen");
        System.out.println("Template packaged client PASS compiled=" + compiled + " runtime=" + runtime
                + " macro=" + macro + " matches=true back=true " + artifact);
    }

    private static String verifyOrigin() {
        try {
            Path expected = Path.of(System.getProperty("template.test.jar")).toRealPath();
            var mod = FabricLoader.getInstance().getModContainer(System.getProperty("template.test.mod")).orElseThrow();
            var paths = mod.getOrigin().getPaths();
            require(paths.size() == 1 && Files.isSameFile(expected, paths.getFirst()), "Wrong mod origin: " + paths);
            var location = TemplateDemo.class.getProtectionDomain().getCodeSource().getLocation();
            require(Files.isSameFile(expected, Path.of(location.toURI())), "Wrong demo source: " + location);
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(expected));
            return "jar=" + expected.getFileName() + " sha256=" + HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new AssertionError("Cannot verify the loaded JAR", e);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
