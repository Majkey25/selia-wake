# BootBell

[![Build](https://img.shields.io/github/actions/workflow/status/Majkey25/selia-wake/build.yml?branch=main&style=flat-square&logo=githubactions&logoColor=white&label=build)](https://github.com/Majkey25/selia-wake/actions/workflows/build.yml)
[![Latest release](https://img.shields.io/github/v/release/Majkey25/selia-wake?style=flat-square&logo=github&label=release)](https://github.com/Majkey25/selia-wake/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Majkey25/selia-wake/total?style=flat-square&logo=github&label=downloads)](https://github.com/Majkey25/selia-wake/releases)
[![MIT License](https://img.shields.io/badge/license-MIT-555?style=flat-square)](LICENSE)

[![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/Majkey25/selia-wake/releases)
[![Windows and Linux desktop](https://img.shields.io/badge/desktop-Windows%20%7C%20Linux-3584E4?style=flat-square&logo=flutter&logoColor=white)](https://github.com/Majkey25/selia-wake/releases/latest)
[![CLI x64, ARM64 and ARMv7](https://img.shields.io/badge/CLI-x64%20%7C%20ARM64%20%7C%20ARMv7-00ADD8?style=flat-square&logo=go&logoColor=white)](docs/cli.md)
[![Tailscale required](https://img.shields.io/badge/Tailscale-required-242424?style=flat-square&logo=tailscale&logoColor=white)](https://majkey25.github.io/selia-wake/setup.html)

Wake your computer through your own Tailscale devices. No BootBell account, ads, subscription or developer-operated relay. Desktop versions also include The Sleeper role to configure local Wake-on-LAN and export target details.

[Website](https://majkey25.github.io/selia-wake/) | [Downloads](https://github.com/Majkey25/selia-wake/releases) | [Setup](https://majkey25.github.io/selia-wake/setup.html) | [Terminal](docs/cli.md) | [Privacy](https://majkey25.github.io/selia-wake/privacy.html) | [Support](https://majkey25.github.io/selia-wake/support.html)

## Install

Download an archive from [Releases](https://github.com/Majkey25/selia-wake/releases), verify its SHA-256 against `SHA256SUMS`, and extract the whole archive. Each new release includes the following packages. Historical releases keep their original contents.

BootBell 0.4.0 updates Selia Wake in place on Android. Keep the existing app installed to retain settings and pairings. Desktop and CLI archives keep the executable names `seliawake` and `seliawake.exe` so existing shortcuts and scripts keep working. Pairing links and target setup links still start with `seliawake://`.

| Device | Package | Start |
| --- | --- | --- |
| Android 8+ | `bootbell-android.apk` | Install the [signed APK from GitHub Releases](https://github.com/Majkey25/selia-wake/releases). |
| Windows x64 GUI | `bootbell-windows-x64.zip` | Open `seliawake.exe` inside the extracted folder. |
| Linux x64 GUI | `bootbell-linux-x64.tar.gz` | Run `./seliawake`. Requires GTK 3 and an unlocked Secret Service keyring. |
| Windows x64 CLI | `bootbell-cli-windows-x64.zip` | Run `.\seliawake.exe help` in its extracted folder. |
| Linux x64 CLI | `bootbell-cli-linux-x64.tar.gz` | Run `./seliawake help`. |
| Linux ARM64 CLI | `bootbell-cli-linux-arm64.tar.gz` | For a compatible 64-bit OS, including Raspberry Pi OS. |
| Linux ARMv7 CLI | `bootbell-cli-linux-armv7.tar.gz` | For a compatible 32-bit ARMv7 OS. First-generation Pi Zero and Pi 1 are ARMv6 and need a different build. |

The CLI is a single executable with no Flutter, GTK or keyring dependency. GUI and CLI settings are separate. Run one relay per device because both use TCP 45879. Windows GUI may need the Visual C++ runtime.

[ESP32 Arduino companion firmware](docs/esp32.md) is a separate board-specific installation requiring a Tailscale gateway. It is not a universal Arduino binary. Other microcontrollers need their own port and compatible networking; this app cannot install on every device.

## Connect your devices

1. Enable Wake-on-LAN in the target's firmware and connected network adapter. On Windows and Linux desktop, **The Sleeper** inspects physical adapters and configures OS wake settings using existing permissions. It does not request administrator access. If denied, configure that adapter separately through native OS tools; do not elevate BootBell. Stored settings do not prove driver activation. BIOS/UEFI settings must still be verified in firmware. Linux `ethtool` settings apply at runtime and may need NetworkManager configuration to persist. Sleeper exports a target QR/link with network details but **no secret key**. Copy is explicit. Wi-Fi targets require adapter, driver and firmware WoWLAN support. [Wireless setup](https://majkey25.github.io/selia-wake/setup.html#wowlan) includes the Windows checks. A normal phone charging cable does not provide USB remote wake.
2. Install Tailscale separately on your always-awake **Waker** and remote **User** device. Connect both to your tailnet. Keep the Waker on the target's physical LAN. A spare phone, laptop, desktop or Raspberry Pi can fill this role. The sleeping target cannot be its own Waker. If you want remote availability checking, also install Tailscale on the target PC.
3. In the home device's Settings, choose The Waker. Enter the target details or use **Paste Sleeper setup** or **Scan Sleeper QR** on Android. Valid settings save automatically. Check the LAN broadcast and Waker Tailscale IPv4. On desktop, also check its physical LAN source IPv4. Return and start The Waker. Android uses a visible foreground service. Desktop GUI must stay open. Check laptop sleep and lid-close settings yourself. Use **Send local test packet** in Waker Settings to test without remote pairing.
4. Open Pairing link / QR on The Waker. On User, scan on Android or paste the link. Valid pairing saves automatically. Both forms contain the same secret. Transfer them privately. Camera frames stay on-device; clipboard access requires an explicit action.
5. Press Wake. “Packet sent” confirms a UDP send, not that the target booted. You can optionally configure **Check computer availability** with the target PC's IPv4 and a TCP port (such as RDP 3389 or SSH 22). When configured, User checks reachability for up to 60 seconds while foregrounded. A successful connection confirms that the TCP service is reachable, not that boot or login completed. Failure is inconclusive because a firewall or stopped service behaves like sleep. Keep the Waker powered and Tailscale connected. No automatic startup or firewall changes are installed.

## What the two confirmations mean

Run **Send local test packet** on the Waker first. That isolates the LAN part of the trip. The remote action adds a request from the User device to the Waker.

```mermaid
sequenceDiagram
    participant U as User
    participant W as Waker
    participant S as Sleeper
    U->>W: Wake request over Tailscale
    W->>S: UDP broadcast on the local network
    W-->>U: Packet sent
    opt Availability check enabled
        U->>S: Try the configured TCP port
        S-->>U: Connection if the service responds
    end
```

| Result | What you know |
| --- | --- |
| Packet sent | The Waker sent UDP. The computer may still be asleep. |
| TCP connection succeeds | The configured service is reachable. Login may still be pending. |
| Connection times out | Sleep, filtering or a stopped service can all give this result. |

The [relay protocol](lib/core/protocol.dart) covers the request to the Waker. The optional connection check goes to the target computer.

## Use the terminal

From the extracted CLI folder, configure an always-on Waker. Replace the example values with its own network addresses and the target MAC:

```sh
./seliawake init-waker --tailnet-ip 100.101.102.103 --lan-ip 192.168.1.20 --mac 02:11:22:33:44:55 --broadcast 192.168.1.255 --name Home
./seliawake export-pairing --show-secret
./seliawake serve --allow-tailnet
```

On the User computer, run `./seliawake pair --stdin`, paste the private pairing URI, then end input with Ctrl+D on Linux or Ctrl+Z and Enter on Windows. Run `./seliawake wake`. Use `.\seliawake.exe` on PowerShell. Never put the secret URI in a command argument or shell history. See the [CLI reference](docs/cli.md) for configuration, local sends, exit codes and limits.

## Appearance

Platform style is the default. Android uses Material 3 with dynamic colors where available. Windows uses Fluent controls. Linux uses standard Flutter controls with a desktop palette. Flutter renders these controls itself; they are not OS-owned GTK or WinUI widgets.

Settings save valid edits automatically. Theme previews apply your selection. Invalid fields prevent saving. **Revert changes** appears after an edit and restores the settings from when you opened this page. Undo is available for that visit only.

**Reset defaults** clears connection and target details, restores default appearance and User mode, and generates a new Waker key. This stops a running Waker and disconnects old clients. Revert can restore the previous key and settings while the page stays open. It does not start an inactive Waker. Reset does not change OS wake settings. Appearance edits preserve the running relay; changes to its configuration may restart it.

Material You, Terminal, Matrix and Custom are available. Custom exposes accent, background, surface, text, secondary text, borders and error colors, font family, size, corner radius and border width. Light, dark and system modes remain available; Matrix is dark and Custom keeps your chosen palette. English and Czech app UI. Public pages and documentation are English.

## Network and storage

Wake requests use HMAC-SHA256, a 30-second freshness window and a bounded replay cache. Only valid fresh requests consume the wake quota. Remote requests cannot select the target MAC or destination. The listener is TCP 45879; local magic packets use UDP 9. The pairing key is not transmitted in wake requests. Tailscale provides remote transport encryption. The LAN broadcast is not encrypted.

The GUI uses OS secure storage. The CLI uses an unencrypted local configuration file protected by owner-only permissions or a strict Windows ACL. Protect backups and avoid shared or synced folders. The CLI binds its listener to the configured Tailscale IPv4; GUI listener access also needs firewall and tailnet restrictions. Never forward the relay to the public internet or publish it through Funnel. VPN policy must allow the Waker to send to its physical LAN.

[Protocol](docs/protocol.md) | [Security review](docs/security-audit.md) | [Verification record](docs/verification.md) | [Data removal](https://majkey25.github.io/selia-wake/delete-data.html)

## Build from source

The Sleeper role, target setup exchange and theme previews require version 0.3.0 or newer. Hardware wake depends on the target: this development PC did not wake over Wi-Fi in the recorded S3 tests, despite correct packet delivery while awake.

GUI toolchain: Flutter 3.47.8, Dart 3.13.7, JDK 17, Android SDK 36. Build desktop targets on their own OS. Linux needs Clang, CMake, Ninja, pkg-config, GTK 3 and libsecret development files. Windows needs Visual Studio C++ desktop tools including ATL.

```sh
flutter pub get
flutter analyze
flutter test
flutter build windows --release
flutter build linux --release
flutter build apk --release
flutter build appbundle --release
```

Android signing uses ignored `android/key.properties` and a private upload keystore. Release builds do not fall back to debug signing. CLI uses the Go standard library; see [build commands](docs/cli.md). GitHub Actions tests and packages Windows/Linux GUI and CLI architectures. [Release instructions](docs/releases.md) require all installation packages before publishing.

## Contributing

Anyone can contribute. See [Contributing](CONTRIBUTING.md) for the fork-and-PR process and how to check your change.

## License

The original code, including the CLI and ESP32 firmware, is available under the [MIT License](LICENSE). [Historical MIT grants](HISTORICAL_MIT_RELEASES.md) remain valid. Dependencies retain their own licenses; see [third-party notices](THIRD_PARTY_NOTICES.md).
