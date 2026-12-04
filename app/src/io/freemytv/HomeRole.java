package io.freemytv;

/** Exact matching for the package names returned by cmd role get-role-holders. */
final class HomeRole {
    private HomeRole() {}

    static boolean hasHolder(String holders, String packageName) {
        if (holders == null || packageName == null || packageName.isEmpty()) return false;
        for (String holder : holders.split(";")) {
            if (packageName.equals(holder.trim())) return true;
        }
        return false;
    }
}
