package com.wateedunexus.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Binds the optional list of extra super-admins provisioned on first run.
 *
 * These used to be hardcoded (with plaintext passwords) in {@link DataSeeder};
 * they now come from configuration so nothing sensitive lives in source. The
 * slots are wired to env vars in application.properties (SEED_SUPERADMIN2_*,
 * SEED_SUPERADMIN3_*, ...) — put the real values in the git-ignored .env (or the
 * k8s Secret). An entry with a blank email is skipped; a blank password means
 * "generate a random one and print it once", matching the primary seeds.
 */
@Component
@ConfigurationProperties(prefix = "app.seed")
public class SeedProperties {

    /** Extra super-admins to seed in addition to the primary SEED_SUPERADMIN_*. */
    private List<SuperAdmin> extraSuperadmins = new ArrayList<>();

    public List<SuperAdmin> getExtraSuperadmins() {
        return extraSuperadmins;
    }

    public void setExtraSuperadmins(List<SuperAdmin> extraSuperadmins) {
        this.extraSuperadmins = extraSuperadmins;
    }

    public static class SuperAdmin {
        private String name;
        private String email;
        private String password;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
