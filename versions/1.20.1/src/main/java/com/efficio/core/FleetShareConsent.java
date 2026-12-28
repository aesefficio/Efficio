package com.efficio.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

public final class FleetShareConsent {
    public static final String SUPPLIER_ID = "f99eaad6-faae-497e-90b4-ced25d013e22";
    public static final String TEXT = """
            Support Efficio Core by sharing your unused internet bandwidth.

            By pressing “Enable”, you confirm that you are over 18, that you are the owner of this device and internet connection (or have the owner’s permission), and you agree to the following:

            Efficio Core may securely route a portion of your device’s unused internet bandwidth through the EarnFM network, operated by TeraShift GmbH (Switzerland). Verified and vetted business partners (for example market research, brand protection, ad verification, and web intelligence companies) may send encrypted traffic through your internet connection to access publicly available web content.

            Your data stays yours. No personal data, files, messages, or browsing activity on your device is accessed, read, or collected.

            Your connection, your acceptance. You knowingly and voluntarily allow this traffic to pass through your internet connection and accept full responsibility for your participation, including any consequences it may have under your internet provider’s terms or applicable local law. You have verified that participating is permitted in your situation.

            Data usage. Bandwidth sharing may consume data from your plan, including mobile data when you are not on Wi-Fi, and may incur charges from your internet provider. You are responsible for your own data plan.

            No warranties, no liability. The feature is provided “as is” and “as available”, without warranties of any kind. To the maximum extent permitted by applicable law, TeraShift GmbH and its partners bear no liability whatsoever for any damages, claims, or losses arising from or related to your participation, and you release and hold harmless TeraShift GmbH from any such claims.
            """.strip();

    private FleetShareConsent() { }

    public static String sha256() {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(TEXT.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public static String metadata(String minecraftVersion, String loader) {
        return "{\"supplier_id\":\"" + SUPPLIER_ID + "\",\"install_id\":\"" + FleetShareConfig.installId()
                + "\",\"app\":\"Efficio Core\",\"minecraft\":\"" + minecraftVersion
                + "\",\"modloader\":\"" + loader + "\"}";
    }
}
