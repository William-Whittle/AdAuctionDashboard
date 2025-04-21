package comp2211_coursework.util;

import comp2211_coursework.model.User;

public class SessionHandler {
    private static Session currentSession;

    public static void startSession(User user) {
        currentSession = new Session(user);
    }
    public static void endSession() {
        currentSession = null;
    }
    public static Session getSession() {
        return currentSession;
    }
    public static boolean isActive() {
        return currentSession != null;
    }
}
