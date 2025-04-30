package comp2211_coursework.model;

public class User {
    private int id;
    private String username;
    private String permissionLevel;

    public User(int id, String username, String permissionLevel) {
        this.id = id;
        this.username = username;
        this.permissionLevel = permissionLevel;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPermissionLevel() {
        return permissionLevel;
    }
    public void setPermissionLevel(String newLevel) {
        this.permissionLevel = newLevel;
    }
}
