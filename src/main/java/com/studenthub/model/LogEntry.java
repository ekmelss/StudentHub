package com.studenthub.model;

import java.io.Serializable;

/** One administrator action in the audit log (JavaBean). */
public class LogEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private String action;
    private String target;
    private String reason;
    private long time;

    public LogEntry() {}

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
}
