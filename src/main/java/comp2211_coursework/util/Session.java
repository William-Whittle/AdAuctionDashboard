package comp2211_coursework.util;

import comp2211_coursework.model.User;

/**
 * Session for when a user logs into the application
 */
public class Session {
    private final User user;

    /**
     * Constructor for creating a session for when a user logs in
     * @param user
     */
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
