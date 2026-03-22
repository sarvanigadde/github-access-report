package com.sarvani.github_access_report.model.github;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private String login;
    private Permissions permissions;

    public String getLogin() {
        return login;
    }

    public Permissions getPermissions() {
        return permissions;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Permissions {
        private Boolean admin;
        private Boolean push;
        private Boolean pull;

        public Boolean getAdmin() {
            return admin;
        }

        public Boolean getPush() {
            return push;
        }

        public Boolean getPull() {
            return pull;
        }
    }
}