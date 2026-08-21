package dev.lvstrng.argon.utils;

public class PacketBypass {
    public static final ThreadLocal<Boolean> IGNORE = ThreadLocal.withInitial(() -> false);
}
