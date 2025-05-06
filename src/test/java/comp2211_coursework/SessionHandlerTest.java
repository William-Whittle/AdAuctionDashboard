package comp2211_coursework;

import comp2211_coursework.model.User;
import comp2211_coursework.util.SessionHandler;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;


public class SessionHandlerTest {

    @Before
    public void clearSessions() {
        SessionHandler.endSession();
    }
    @Test
    public void testSessionHandler(){
        assertFalse(SessionHandler.isActive());
        User user = new User(20, "Alice", "viewer");
        SessionHandler.startSession(user);
        assertTrue(SessionHandler.isActive());
        assertSame("Alice", SessionHandler.getSession().getUsername());
        SessionHandler.endSession();
        assertFalse(SessionHandler.isActive());
        assertNull(SessionHandler.getSession());
    }
    @Test
    public void testOneActiveSession(){
        User a = new User(1, "a", "viewer");
        User b = new User(2,"b", "viewer");
        SessionHandler.startSession(a);
        assertEquals(1, SessionHandler.getSession().getUserId());
        SessionHandler.startSession(b);
        assertEquals(2,SessionHandler.getSession().getUserId());
    }
}
