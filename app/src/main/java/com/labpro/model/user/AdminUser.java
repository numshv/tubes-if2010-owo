package com.labpro.model.user;

public class AdminUser extends User {

    private String adminLevel;

    public AdminUser() {
        // TODO: Implementasi konstruktor default
    }

    public String getAdminLevel() {
        // TODO: Implementasi metode ini
        return null;
    }

    public boolean hasPermission(String permission) {
        // TODO: Implementasi metode ini
        return false;
    }

	@Override
	public void validate() {
		// TODO: Implementasi metode ini
	}
}
