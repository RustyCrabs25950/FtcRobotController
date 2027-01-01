package dev.anygeneric.blazeftc;

/**
 * Access shim: BlazeFTC.load() is package-private in 0.1.68x, which
 * breaks NextFTC 0.4.0's BlazeBulkReadHook (different package).
 * Living in the same package (same app classloader) lets us call it.
 * Delete when NextFTC/Blaze version pairing is fixed upstream.
 */
public final class BlazeLoadAccess {
    private BlazeLoadAccess() {}

    public static void load() {
        BlazeFTC.load();
    }

    public static void run(int opMode) {
        BlazeFTC.run(opMode);
    }
}
