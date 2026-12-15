package io.fecailabs.hexquill.massforge.core;

import java.util.List;

public final class SensitiveFields {

    private SensitiveFields() {
    }

    public static final List<String> DEFAULT = List.of(
            "isAdmin", "is_admin", "admin", "role", "roles", "isVerified", "verified",
            "emailVerified", "isStaff", "is_staff", "staff", "superuser", "is_superuser",
            "permissions", "privilege", "accountType", "account_type", "approved",
            "isActive", "owner", "ownerId", "tenantId", "organizationId"
    );
}
