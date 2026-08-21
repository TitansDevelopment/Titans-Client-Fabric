# Titans Client

Titans Client is a Fabric utility client for Minecraft 1.21.11.

## How to build

- Launch the project in IntelliJ
- Make a new configuration and make it do `build`
- Find the jar in `build/libs`

## Native Discord RPC

The Java client detects the current presence state and only calls JNI when the
state changes. The native `titans_native` library owns Discord RPC, including
the callback thread, heartbeat updates, and shutdown.

Build the native library after installing or vendoring the official
`discord-rpc` C++ library:

```powershell
cmake -S native -B native/build `
  -DDISCORD_RPC_INCLUDE_DIR=C:\path\to\discord-rpc\include `
  -DDISCORD_RPC_LIBRARY=C:\path\to\discord-rpc\build\discord-rpc.lib
cmake --build native/build --config Release
```

Place the resulting `titans_native.dll` where Java can load it, or add its
folder to `java.library.path`.
