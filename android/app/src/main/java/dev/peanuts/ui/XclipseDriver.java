package dev.peanuts.ui;

import java.util.Map;

/**
 * Placed memory maps on a Samsung Xclipse GPU (Exynos 2200/1480/2400/1580/1680/2500/2600). Samsung's proprietary SPAL driver has no
 * VK_EXT_map_memory_placed (and lacks BC4-BC7 texture compression), so on these phones System draws nothing: only an Android RADV Xclipse
 * build (github.com/JimVulkan/radv-xclipse, the plain radv-xclipse-*.zip, not -wayland or -glibc) provides placed maps and BCn decoding.
 * No Android classes, so it runs on the JVM.
 */
public final class XclipseDriver {
    private XclipseDriver() {}

    /** Samsung's PCI vendor ID, as VkPhysicalDeviceProperties.vendorID reports it (gpu.vendor) */
    static final long VENDOR_SAMSUNG = 0x144d;

    /** Whether the readiness facts are a Samsung Xclipse GPU's: its vendor ID, else its name */
    public static boolean xclipse(Map<String, String> f) {
        if (f == null) return false;
        String v = f.get("gpu.vendor");
        if (v != null && !v.trim().isEmpty()) {
            try { if (Long.decode(v.trim()) == VENDOR_SAMSUNG) return true; } catch (NumberFormatException e) { /* the name decides */ }
        }
        return DriverMatch.XCLIPSE.equals(DriverMatch.family(f.get("gpu.name")));
    }

    /**
     * The start-up notice's words after "Missing: ..." when placed memory maps are missing on a Samsung Xclipse GPU. driver: the picked
     * driver's name, null for System; f: the check's facts, whose driver.custom names the custom driver that really ran (empty: it did not
     * load, and Android's driver ran). Never "Pick System": Samsung's own driver lacks placed maps as well.
     */
    public static String advice(String driver, Map<String, String> f) {
        String where = "Settings › GPU driver › Add a driver";
        if (driver == null)
            return ".\n\nSamsung's own Xclipse driver has no placed memory maps, so nothing is drawn: the screen stays black while the game runs. "
                    + "Install RADV for Xclipse (" + where + ", the Android radv-xclipse zip) and pick it there, or in this game's Game settings.";
        boolean loaded = f != null && f.containsKey("gpu.name") && !f.getOrDefault("driver.custom", "").isEmpty();
        if (!loaded && f != null && f.containsKey("gpu.name"))
            return ".\n\nThe picked GPU driver (" + driver + ") did not load, so Samsung's own Xclipse driver ran, and it has no placed memory maps: "
                    + "the screen stays black while the game runs. Try an Android RADV for Xclipse build (" + where + "), there or in this game's Game settings.";
        return ".\n\nWith this GPU driver (" + driver + ") nothing is drawn: the screen stays black while the game runs. "
                + "Samsung's own Xclipse driver has no placed memory maps either. Pick an Android RADV for Xclipse build (" + where + "), "
                + "there or in this game's Game settings.";
    }

    /** The GPU driver page's hint under Add a driver on a Samsung Xclipse phone */
    static String hint() {
        return "Games need RADV for Xclipse (the Android radv-xclipse zip, not the Wayland or glibc packages), which provides placed memory maps and BC4-BC7 textures.";
    }
}
