package it.polimi.ingsw.psp52.controller.client;

import it.polimi.ingsw.psp52.model.User;
import it.polimi.ingsw.psp52.view.client.network.ClientView;
import it.polimi.ingsw.psp52.view.client.pages.Page;
import it.polimi.ingsw.psp52.view.client.pages.PagesManager;
import it.polimi.ingsw.psp52.view.messages.Message;
import it.polimi.ingsw.psp52.view.messages.dto.UserCredentials;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ClientControllerTest {

    @BeforeEach
    void resetClientController() throws Exception {
        ClientController controller = ClientController.getInstance();
        controller.setUser(null);
        controller.setClientView(null);

        Field f = ClientController.class.getDeclaredField("pagesManager");
        f.setAccessible(true);
        f.set(controller, null);
    }

    @Test
    void testGetInstanceReturnsSingleton() {
        ClientController c1 = ClientController.getInstance();
        ClientController c2 = ClientController.getInstance();
        assertSame(c1, c2);
    }

    @Test
    void testSetAndGetUser() {
        User user = new User(new UserCredentials("testuser", "password"));
        ClientController.getInstance().setUser(user);
        assertEquals(user, ClientController.getInstance().getUser());
    }

    @Test
    void testSetAndGetClientView() {
        DummyClientView view = new DummyClientView();
        ClientController.getInstance().setClientView(view);
        assertEquals(view, ClientController.getInstance().getClientView());
    }

    @Test
    void testRunFalseInitializesPagesManager() {
        ClientController.getInstance().run(false);
        assertNotNull(ClientController.getInstance().getPagesManager());
    }

    @Test
    void testPushMessageWithInjectedPage() throws Exception {
        DummyPage dummyPage = new DummyPage();

        PagesManager fakeManager = new PagesManager(false) {
            @Override
            public Page getCurrentPage() {
                return dummyPage;
            }
        };

        Field f = ClientController.class.getDeclaredField("pagesManager");
        f.setAccessible(true);
        f.set(ClientController.getInstance(), fakeManager);


        Message<String> msg = new Message<>("test", "data");
        assertDoesNotThrow(() -> ClientController.getInstance().pushMessage(msg));
        assertEquals(msg, dummyPage.lastReceivedMessage);
    }

    static class DummyClientView extends ClientView {
        @Override
        public Message<?> sendMessage(Message<?> message) {
            return null;
        }

        @Override
        public void sendPingMessage() throws Exception {

        }

        @Override
        public void close() {}
    }

    static class DummyPage implements Page {
        Message<?> lastReceivedMessage;

        @Override
        public void forwardMessage(Message<?> message) {
            this.lastReceivedMessage = message;
        }

        @Override
        public void loadWithParams(Map<String, Object> params) {
            // No-op for testing
        }
    }
}
