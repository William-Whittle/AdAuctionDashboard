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

    public void setPermissionLevel(String newLevel) {
        user.setPermissionLevel(newLevel);
    }

    public boolean isAdmin() {
      return user.getPermissionLevel().equals("admin");
    }
}
