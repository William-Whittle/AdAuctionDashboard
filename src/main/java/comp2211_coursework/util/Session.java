package comp2211_coursework.util;

import comp2211_coursework.model.User;

public class Session {
    private final User user;

    public Session(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public int getUserId() {
        return user.getId();
    }

    public String getUsername() {
        return user.getUsername();
    }

    public String getPermissionLevel() {
        return user.getPermissionLevel();
    }
    public boolean isAdmin() {
        if(user.getPermissionLevel() == "admin") {
            return true;
        }else return false;
    }
}
