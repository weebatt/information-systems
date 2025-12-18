package org.example.debug;

public final class DebugFlags {
    private static final ThreadLocal<Boolean> FAIL_AFTER_STORAGE = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private DebugFlags() {}
    public static void setFailAfterStorage(boolean v) { FAIL_AFTER_STORAGE.set(v); }
    public static boolean isFailAfterStorage() { return Boolean.TRUE.equals(FAIL_AFTER_STORAGE.get()); }
    public static void clear() { FAIL_AFTER_STORAGE.remove(); }
}

