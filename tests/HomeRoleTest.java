package io.freemytv;

/** Dependency-free regression test for exact HOME role-holder matching. */
public final class HomeRoleTest {
    private static int assertions;

    public static void main(String[] args) {
        check(HomeRole.hasHolder("io.freemytv", "io.freemytv"), true, "exact holder");
        check(HomeRole.hasHolder("other.launcher; io.freemytv ", "io.freemytv"), true,
                "trimmed holder in list");
        check(HomeRole.hasHolder("io.freemytv.vendor", "io.freemytv"), false,
                "package prefix is not an exact holder");
        check(HomeRole.hasHolder("io.freemytv2", "io.freemytv"), false,
                "similar package is not an exact holder");
        check(HomeRole.hasHolder("other.launcher", "io.freemytv"), false,
                "different holder");
        check(HomeRole.hasHolder("", "io.freemytv"), false, "empty holder");
        check(HomeRole.hasHolder(null, "io.freemytv"), false, "missing holder");
        System.out.println("HomeRoleTest passed: " + assertions + " assertions");
    }

    private static void check(boolean actual, boolean expected, String name) {
        assertions++;
        if (actual != expected) throw new AssertionError(name + ": expected " + expected + ", got " + actual);
    }
}
