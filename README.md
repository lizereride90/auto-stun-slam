# Auto Stun Slam (Fabric 1.21.1)

Small utility mod that, when you swing at a shielded target while carrying both an axe and a mace, will:
1) temporarily swap to an axe and strike to disable the shield,
2) immediately follow up with a mace hit,
3) restore your original hotbar slot.

## Build
- JDK 21
- Fabric Loom 1.7 (already in `build.gradle`)

```sh
./gradlew build
```

Adjust `loader_version` and `fabric_version` in `gradle.properties` if newer builds are available for 1.21.1.

## Install
Drop the generated JAR from `build/libs` into your `mods` folder (client or server). The mod is serverside-authoritative but safe to use on client-only too.
