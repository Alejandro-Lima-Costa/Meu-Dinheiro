package com.meudinheiro.model;

import jakarta.persistence.*;

@Entity
@Table(name = "security_settings")
public class SecuritySettings {

    @Id
    private Long id = 1L;

    @Column(name = "biometric_enabled", nullable = false)
    private boolean biometricEnabled = true;

    @Column(name = "is_locked", nullable = false)
    private boolean locked = false;

    @Column(name = "privacy_mode", nullable = false)
    private boolean privacyMode = false;

    @Column(name = "auto_sync", nullable = false)
    private boolean autoSync = true;

    @Column(name = "sync_interval_minutes", nullable = false)
    private int syncIntervalMinutes = 15;

    @Column(name = "encryption_standard", nullable = false)
    private String encryptionStandard = "AES-256 + TLS 1.3";

    public SecuritySettings() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public boolean isBiometricEnabled() { return biometricEnabled; }
    public void setBiometricEnabled(boolean biometricEnabled) { this.biometricEnabled = biometricEnabled; }

    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }

    public boolean isPrivacyMode() { return privacyMode; }
    public void setPrivacyMode(boolean privacyMode) { this.privacyMode = privacyMode; }

    public boolean isAutoSync() { return autoSync; }
    public void setAutoSync(boolean autoSync) { this.autoSync = autoSync; }

    public int getSyncIntervalMinutes() { return syncIntervalMinutes; }
    public void setSyncIntervalMinutes(int syncIntervalMinutes) { this.syncIntervalMinutes = syncIntervalMinutes; }

    public String getEncryptionStandard() { return encryptionStandard; }
    public void setEncryptionStandard(String encryptionStandard) { this.encryptionStandard = encryptionStandard; }
}
