package com.studenthub.model;

import java.io.Serializable;

/** One link in the side menu and the phone tab bar (JavaBean). */
public class NavItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private String key;
    private String label;
    private String shortLabel;
    private String icon;
    private String path;
    private String group;
    private int badge;

    public NavItem() {}

    public NavItem(String group, String key, String label, String shortLabel, String icon, String path) {
        this.group = group;
        this.key = key;
        this.label = label;
        this.shortLabel = shortLabel;
        this.icon = icon;
        this.path = path;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getShortLabel() { return shortLabel; }
    public void setShortLabel(String shortLabel) { this.shortLabel = shortLabel; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }
    public int getBadge() { return badge; }
    public void setBadge(int badge) { this.badge = badge; }
}
