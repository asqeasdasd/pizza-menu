package ru.pizzamenu;

import ru.pizzamenu.dimension.AccessIcons;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.imageio.ImageIO;

import org.junit.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import cpw.mods.fml.common.Mod;

public class ProductionJarTest {
    private static final String ASSETS = "assets/pizzamenu/";
    private static final Path SOURCES = Paths.get("src/main/java");

    @Test
    public void containsReobfuscatedModAndMatchingMetadata() throws Exception {
        Path archive = Paths.get(System.getProperty("pizzamenu.jar"));
        assertEquals("pizza-menu-1.7.10-" + Tags.VERSION + ".jar", archive.getFileName().toString());
        try (ZipFile jar = new ZipFile(archive.toFile())) {
            JsonObject info = new JsonParser().parse(text(jar, "mcmod.info")).getAsJsonArray().get(0).getAsJsonObject();
            Mod mod = PizzaMenuMod.class.getAnnotation(Mod.class);
            assertEquals("pizzamenu", info.get("modid").getAsString());
            assertEquals(mod.modid(), info.get("modid").getAsString());
            assertEquals(mod.name(), info.get("name").getAsString());
            assertEquals(mod.version(), info.get("version").getAsString());
            assertEquals("1.7.10", info.get("mcversion").getAsString());

            List<? extends ZipEntry> classes = jar.stream().filter(entry -> entry.getName().endsWith(".class"))
                    .collect(Collectors.toList());
            assertTrue(classes.size() >= 13);
            for (ZipEntry entry : classes) {
                assertTrue(entry.getName(), entry.getName().startsWith("ru/pizzamenu/"));
                byte[] bytecode = bytes(jar, entry.getName());
                assertEquals(entry.getName(), 52, (bytecode[6] & 255) * 256 + (bytecode[7] & 255));
            }
            String clientBytecode = new String(bytes(jar, "ru/pizzamenu/ClientProxy.class"), StandardCharsets.ISO_8859_1);
            assertTrue(clientBytecode.contains("func_71410_x"));
            assertFalse(clientBytecode.contains("getMinecraft"));
        }
    }

    @Test
    public void preservesResourcesAndTranslations() throws Exception {
        try (ZipFile jar = new ZipFile(System.getProperty("pizzamenu.jar"))) {
            Path resources = Paths.get("src/main/resources");
            try (Stream<Path> paths = Files.walk(resources.resolve(ASSETS))) {
                for (Path asset : paths.filter(Files::isRegularFile).collect(Collectors.toList())) {
                    String name = resources.relativize(asset).toString().replace('\\', '/');
                    assertArrayEquals(name, Files.readAllBytes(asset), bytes(jar, name));
                }
            }

            String russian = text(jar, ASSETS + "lang/ru_RU.lang");
            assertFalse(russian.contains("????"));
            Map<String, String> ru = translations(russian);
            Map<String, String> en = translations(text(jar, ASSETS + "lang/en_US.lang"));
            assertEquals(en.keySet(), ru.keySet());
            assertEquals("Calculator", en.get("item.pizzamenu.calculator.name"));
            assertNotEquals(en.get("pizzamenu.world.title"), ru.get("pizzamenu.world.title"));
            Pattern key = Pattern.compile("\"(pizzamenu\\.[a-zA-Z0-9_.-]+)\"");
            try (Stream<Path> paths = Files.walk(SOURCES)) {
                for (Path source : paths.filter(path -> path.toString().endsWith(".java")).collect(Collectors.toList())) {
                    Matcher match = key.matcher(new String(Files.readAllBytes(source), StandardCharsets.UTF_8));
                    while (match.find()) {
                        String value = match.group(1);
                        if (value.endsWith(".") || value.endsWith("properties") || en.containsKey("item." + value + ".name")) continue;
                        assertTrue(source + " is missing a translation for " + value, en.containsKey(value));
                    }
                }
            }

            assertEquals(187, countTextures(jar, "textures/items/icons/"));
            assertEquals(37, countTextures(jar, "planets/"));
            assertEquals(132, countTextures(jar, "dimension-cubes/"));
            for (String required : new String[]{"textures/gui/puzzle_master.png", "textures/gui/computer.png",
                    "textures/items/calculator.png", "textures/items/toolbox.png", "textures/items/pocket_trash.png",
                    "textures/items/pizza_tab.png", "textures/items/raw_pizza.png", "special-worlds/BlockSpatialPylon.png",
                    "special-worlds/BlockSpatialPylon_end.png", "special-worlds/dark_portal.png", "special-worlds/light_portal.png"}) {
                assertNotNull(required, jar.getEntry(ASSETS + required));
            }
            verifyToolboxMasks(jar);
            BufferedImage pocketTrash = ImageIO.read(new ByteArrayInputStream(bytes(jar, ASSETS + "textures/items/pocket_trash.png")));
            assertEquals(64, pocketTrash.getWidth());
            assertEquals(64, pocketTrash.getHeight());
            assertEquals(0, pocketTrash.getRGB(0, 0) >>> 24);
            assertEquals(255, pocketTrash.getRGB(32, 32) >>> 24);
            BufferedImage rawPizza = ImageIO.read(new ByteArrayInputStream(bytes(jar, ASSETS + "textures/items/raw_pizza.png")));
            assertEquals(64, rawPizza.getWidth());
            assertEquals(64, rawPizza.getHeight());
            assertEquals(0, rawPizza.getRGB(0, 0) >>> 24);
            assertEquals(255, rawPizza.getRGB(32, 24) >>> 24);
            String dimensions = text(jar, ASSETS + "dimensions.txt");
            for (String removed : new String[]{"DIM228", "DIM173", "DIM50\t", "DIM95\t", "DIM5\t", "DIM69\t",
                    "DIM_SPACESTATION", "UW_GARDEN", "UW_VOID"}) {
                assertFalse(removed, dimensions.contains(removed));
            }
            String iconSource = new String(Files.readAllBytes(SOURCES.resolve("ru/pizzamenu/dimension/AccessIcons.java")), StandardCharsets.UTF_8);
            Matcher sprites = Pattern.compile("private static final String\\[\\] \\w+=\\{(.*?)\\};", Pattern.DOTALL).matcher(iconSource);
            while (sprites.find()) {
                Matcher rows = Pattern.compile("\"([.A-Za-z*]+)\"").matcher(sprites.group(1));
                int height = 0;
                while (rows.find()) {
                    assertEquals(16, rows.group(1).length());
                    height++;
                }
                assertEquals(16, height);
            }
        }
    }

    private static long countTextures(ZipFile jar, String directory) {
        return jar.stream().map(ZipEntry::getName).filter(name -> name.startsWith(ASSETS + directory) && name.endsWith(".png")).count();
    }

    private static void verifyToolboxMasks(ZipFile jar) throws Exception {
        BufferedImage body = ImageIO.read(new ByteArrayInputStream(bytes(jar, ASSETS + "textures/items/toolbox_body.png")));
        BufferedImage overlay = ImageIO.read(new ByteArrayInputStream(bytes(jar, ASSETS + "textures/items/toolbox_overlay.png")));
        assertEquals(64, body.getWidth());
        assertEquals(64, body.getHeight());
        assertEquals(64, overlay.getWidth());
        assertEquals(64, overlay.getHeight());
        boolean hasTint = false;
        boolean hasHardware = false;
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int pixel = body.getRGB(x, y);
                boolean tint = (pixel >>> 24) != 0;
                boolean hardware = (overlay.getRGB(x, y) >>> 24) != 0;
                assertFalse("Tint and fixed hardware masks overlap", tint && hardware);
                if (tint) {
                    assertEquals(pixel & 255, (pixel >>> 8) & 255);
                    assertEquals(pixel & 255, (pixel >>> 16) & 255);
                }
                hasTint |= tint;
                hasHardware |= hardware;
            }
        }
        assertTrue(hasTint);
        assertTrue(hasHardware);
    }

    private static Map<String, String> translations(String content) {
        Map<String, String> translations = new HashMap<>();
        for (String line : content.split("\\R")) {
            int separator = line.indexOf('=');
            if (separator != -1) translations.put(line.substring(0, separator), line.substring(separator + 1));
        }
        return translations;
    }

    private static String text(ZipFile jar, String name) throws Exception {
        return new String(bytes(jar, name), StandardCharsets.UTF_8);
    }

    private static byte[] bytes(ZipFile jar, String name) throws Exception {
        ZipEntry entry = jar.getEntry(name);
        assertNotNull(name, entry);
        try (InputStream input = jar.getInputStream(entry); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            for (int count; (count = input.read(buffer)) != -1;) output.write(buffer, 0, count);
            byte[] bytes = output.toByteArray();
            CRC32 crc = new CRC32();
            crc.update(bytes);
            assertEquals(name, entry.getCrc(), crc.getValue());
            return bytes;
        }
    }
}
