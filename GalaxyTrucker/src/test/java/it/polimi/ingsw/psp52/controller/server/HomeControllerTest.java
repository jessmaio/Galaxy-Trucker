package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.GameInfo;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HomeControllerTest {

    private HomeController controller;
    private MockVirtualView viewWithUser;
    private MockVirtualView viewWithoutUser;

    @BeforeEach
    void setUp() {
        controller = HomeController.getInstance();

        User user = new User(new UserCredentials("test", "pass"));
        viewWithUser = new MockVirtualView();
        user.setVirtualView(viewWithUser);
        viewWithUser.setUser(user);

        viewWithoutUser = new MockVirtualView();
    }

    @Test
    void testPlay_withUser_returnsGameListMessage() {
        Message<GameInfo[]> response = controller.play(viewWithUser, null);

        assertNotNull(response);
        assertEquals("GAMES", response.getType());

    }

    @Test
    void testPlay_withoutUser_returnsNull() {
        Message<GameInfo[]> response = controller.play(viewWithoutUser, null);

        assertNull(response);
    }

    @Test
    void testGetRules_returnsRulesMessage() {
        Message<String> response = controller.getRules(viewWithUser, null);

        assertNotNull(response);
        assertEquals("rules", response.getType());
        assertEquals("THESE ARE THE RULES OF THE DUEL", response.getBody());
    }
}
