package comp2211_coursework.model;

public class User {
    private int id;
    private String username;
    private String permissionLevel;

    /**
     * constructor to initalise the varaibles for a User class that holds the needed information for the user that is logged in
     * @param id
     * @param username
     * @param permissionLevel
     */
    public User(int id, String username, String permissionLevel) {
        this.id = id;
        this.username = username;
        this.permissionLevel = permissionLevel;
    }
    /**
     * gets the id of the user
     * @return
     */
    public int getId() {
        return id;
    }
    /**
     * gets the username of the user for direct application to the user
     * @return
     */
    public String getUsername() {
        return username;
    }

    /**
     * gets the permission level of the user
     * @return
     */
    public String getPermissionLevel() {
        return permissionLevel;
    }
    /**
     * sets the permission level of the user during their session in the application to ensure that they can do admin work if being updated during their session
     * @param newLevel
     */
    public void setPermissionLevel(String newLevel) {
        this.permissionLevel = newLevel;
    }
}
