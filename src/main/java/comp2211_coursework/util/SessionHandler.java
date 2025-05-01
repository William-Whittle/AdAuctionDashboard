package comp2211_coursework.util;

import comp2211_coursework.model.User;

/**
 * Class for handling the session for the user when they log into the application
 */
public class SessionHandler {
    private static Session currentSession;

    /**
     * Starts a session which will hold users information that can be used for quick retrieval
     * @param user
     */
    public static void startSession(User user) {
        currentSession = new Session(user);
    }

    /**
     * ends the session when the user logs out of the dashboard
     */
    public static void endSession() {
        currentSession = null;
    }

    /**
     * will get the current session for the current user and will get the attributed stuff for that session
     * @return
     */
    public static Session getSession() {
        return currentSession;
    }

    /**
     * checks if the session is running or not
     * @return
     */
    public static boolean isActive() {
        return currentSession != null;
    }
}
