# N2 IOT stability patch

Changes in this patch:
- Added local HTTP relay adapter for the ESP32 AP/LAN endpoint (`/api/state`, `/api/relay`).
- Relay reads and writes use local transport first; Cloudflare is used as fallback when local transport fails.
- Adapter sessions are invalidated when device/network configuration changes.
- Monitoring polling now respects the configured interval with a 3-second minimum instead of forcing 1-second reads.
- Android minimum SDK is Android 10 (API 29).

Important limitations:
- The firmware's local relay endpoint remains HTTP GET for compatibility with the existing web dashboard. Do not expose the ESP32 AP/LAN HTTP endpoint to an untrusted network.
- Cloudflare Worker source was not included in the supplied archives; its API contract cannot be compiled or verified here.
- A full Android/Arduino build was not run in this environment because Gradle and the ESP32 toolchain are unavailable. Run both repository CI workflows before flashing/installing.
