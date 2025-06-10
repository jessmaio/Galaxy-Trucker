package it.polimi.ingsw.psp52.controller.server;

import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.ServerMessageType;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import it.polimi.ingsw.psp52.view.server.MockVirtualView;
import it.polimi.ingsw.psp52.view.server.VirtualView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.File;


import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccessControllerTest {


    @BeforeEach
    void resetUsers() {
        File file = new File("users.csv");
        if (file.exists()) file.delete();

        try {
            var field = AccessController.class.getDeclaredField("users");
            field.setAccessible(true);
            List<?> usersList = (List<?>) field.get(AccessController.getInstance());
            usersList.clear();
        } catch (Exception e) {
            fail("Could not reset users list: " + e.getMessage());
        }
    }



    @Test
    void testSignupFlowAndDuplicateLoginFails() {
        AccessController controller = AccessController.getInstance();

        String username = "test_" + UUID.randomUUID();
        UserCredentials creds = new UserCredentials(username, "test123");

        // SIGNUP (fa anche login)
        VirtualView signupView = new MockVirtualView();
        Message<User> signup = controller.signup(signupView, creds);
        assertEquals(ServerMessageType.USER.name(), signup.getType());
        assertEquals(username, signup.getBody().getUsername());

        // Tentativo di login da una view diversa → deve fallire
        VirtualView anotherView = new MockVirtualView();
        Message<User> loginAttempt = controller.login(anotherView, creds);
        assertEquals(ServerMessageType.ERROR.name(), loginAttempt.getType());
        assertEquals("User is already connected", loginAttempt.getDescription());
    }




    @Test
    void testSignupWithExistingUsernameFails() {
        AccessController controller = AccessController.getInstance();

        String username = "dup_" + UUID.randomUUID();
        UserCredentials creds = new UserCredentials(username, "abc");

        VirtualView view1 = new MockVirtualView();
        VirtualView view2 = new MockVirtualView();

        controller.signup(view1, creds);
        Message<User> secondSignup = controller.signup(view2, creds);
        assertEquals(ServerMessageType.ERROR.name(), secondSignup.getType());
        assertEquals("User with this username already exists", secondSignup.getDescription());
    }

    @Test
    void testLoginWithWrongCredentialsFails() {
        AccessController controller = AccessController.getInstance();

        String username = "wrong_" + UUID.randomUUID();
        UserCredentials correct = new UserCredentials(username, "rightpw");
        controller.signup(new MockVirtualView(), correct);

        UserCredentials wrong = new UserCredentials(username, "wrongpw");
        VirtualView view = new MockVirtualView();

        Message<User> login = controller.login(view, wrong);
        assertEquals(ServerMessageType.ERROR.name(), login.getType());
        assertEquals("Wrong username or password", login.getDescription());
    }
}
