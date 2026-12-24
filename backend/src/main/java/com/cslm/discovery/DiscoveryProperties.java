package com.cslm.discovery;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cslm.discovery")
public class DiscoveryProperties {
    private int maxHostsPerTarget = 256;
    private int maxEndpointsPerRun = 2048;
    private int maxPortsPerTarget = 20;
    private int connectTimeoutMs = 3000;
    private int readTimeoutMs = 5000;
    private int threads = 16;
    private boolean scheduleEnabled = false;
    private String cron = "0 0 2 * * *";

    public int getMaxHostsPerTarget() {
        return maxHostsPerTarget;
    }

    public void setMaxHostsPerTarget(int maxHostsPerTarget) {
        this.maxHostsPerTarget = maxHostsPerTarget;
    }

    public int getMaxEndpointsPerRun() {
        return maxEndpointsPerRun;
    }

    public void setMaxEndpointsPerRun(int maxEndpointsPerRun) {
        this.maxEndpointsPerRun = maxEndpointsPerRun;
    }

    public int getMaxPortsPerTarget() {
        return maxPortsPerTarget;
    }

    public void setMaxPortsPerTarget(int maxPortsPerTarget) {
        this.maxPortsPerTarget = maxPortsPerTarget;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }

    public int getThreads() {
        return threads;
    }

    public void setThreads(int threads) {
        this.threads = threads;
    }

    public boolean isScheduleEnabled() {
        return scheduleEnabled;
    }

    public void setScheduleEnabled(boolean scheduleEnabled) {
        this.scheduleEnabled = scheduleEnabled;
    }

    public String getCron() {
        return cron;
    }

    public void setCron(String cron) {
        this.cron = cron;
    }
}
