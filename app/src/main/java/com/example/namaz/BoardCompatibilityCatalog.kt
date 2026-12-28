package com.example.namaz

/**
 * Publicly documented connection capabilities for common digital Masjid boards.
 *
 * This catalog is intentionally descriptive: a transport being advertised by a
 * manufacturer does not mean its private command protocol is available.
 */
data class BoardCompatibilityProfile(
    val id: String,
    val manufacturer: String,
    val modelFamily: String,
    val transport: String,
    val setupSummary: String,
    val protocolStatus: String,
)

object BoardCompatibilityCatalog {
    val profiles = listOf(
        BoardCompatibilityProfile(
            id = "alaleem",
            manufacturer = "AlAleem Systems",
            modelFamily = "Smart LED / FB Series",
            transport = "Device Wi-Fi hotspot",
            setupSummary = "Board apna password-protected Wi-Fi hotspot banata hai. Phone ko us hotspot se manually connect karke manufacturer ki app ya configuration page use kiya jata hai.",
            protocolStatus = "Hotspot setup documented; third-party control API/protocol not publicly verified.",
        ),
        BoardCompatibilityProfile(
            id = "bci",
            manufacturer = "BCI Electronics",
            modelFamily = "Al Meeqat / P4 Series",
            transport = "Phone Wi-Fi remote",
            setupSummary = "Product information phone-based Wi-Fi remote control batati hai. Exact pairing flow model ke hisaab se manufacturer se confirm karna hoga.",
            protocolStatus = "Wireless control advertised; third-party command protocol not publicly verified.",
        ),
        BoardCompatibilityProfile(
            id = "bbs",
            manufacturer = "B.B.S. Devices",
            modelFamily = "Digital Azan Clock / LED-LCD boards",
            transport = "Wi-Fi / LAN / USB (model dependent)",
            setupSummary = "Kuch product listings browser management aur Wi-Fi, LAN ya USB connectivity batati hain. Exact controller aur access method model-specific hai.",
            protocolStatus = "Connectivity advertised; public API/protocol and model matrix not verified.",
        ),
    )
}
