package com.studenthub.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.studenthub.model.NavItem;
import com.studenthub.model.User;

/** The pages each account can open, grouped as in the side menu. The same list feeds the phone tab bar. */
public final class NavBuilder {
    private NavBuilder() {}

    public static List<NavItem> forUser(User u, Map<String, Integer> badges) {
        List<NavItem> l = new ArrayList<>();
        if (u.isVendor()) {
            l.add(new NavItem("Vendor", "vorders", "Orders", "Orders", "orders", "/vendor/orders"));
            l.add(new NavItem("Vendor", "menu", "Menu", "Menu", "list", "/vendor/menu"));
            l.add(new NavItem("Vendor", "store", "Storefront", "Store", "store", "/vendor/store"));
            l.add(new NavItem("Vendor", "sales", "Sales", "Sales", "chart", "/vendor/sales"));
            l.add(new NavItem("Vendor", "hygiene", "Hygiene verification", "Hygiene", "shield", "/vendor/hygiene"));
        } else {
            if (u.isAdmin()) {
                l.add(new NavItem("Admin", "stats", "Overview", "Overview", "chart", "/admin/stats"));
                l.add(new NavItem("Admin", "verify", "Verify users", "Verify", "shield", "/admin/verify"));
                l.add(new NavItem("Admin", "reports", "Reports", "Reports", "flag", "/admin/reports"));
                l.add(new NavItem("Admin", "accounts", "Accounts", "Accounts", "users", "/admin/accounts"));
            }
            l.add(new NavItem("Student", "food", "Food", "Food", "food", "/food"));
            l.add(new NavItem("Student", "orders", "My orders", "Orders", "orders", "/orders"));
            l.add(new NavItem("Student", "drivers", "Drivers", "Drivers", "car", "/drivers"));
            if (u.isRunner()) {
                l.add(new NavItem("Runner", "jobs", "Delivery jobs", "Jobs", "bike", "/runner/jobs"));
                l.add(new NavItem("Runner", "earnings", "Earnings", "Earnings", "wallet", "/runner/earnings"));
            }
            if (u.isDriver()) l.add(new NavItem("Driver", "listing", "My listing", "Listing", "car", "/driver/listing"));
            l.add(new NavItem("Account", "profile", "Profile", "Profile", "user", "/profile"));
        }
        for (NavItem n : l) n.setBadge(badges.getOrDefault(n.getKey(), 0));
        return l;
    }

    /** True when the menu has more than one group, so group headings are shown. */
    public static boolean grouped(List<NavItem> l) {
        return l.stream().map(NavItem::getGroup).distinct().count() > 1;
    }
}
