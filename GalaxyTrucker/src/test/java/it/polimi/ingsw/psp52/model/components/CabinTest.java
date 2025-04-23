package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CabinVisitor;
import it.polimi.ingsw.psp52.controller.spaceshipvisitors.CannonVisitor;
import it.polimi.ingsw.psp52.model.Direction;
import it.polimi.ingsw.psp52.model.resources.Crew;
import it.polimi.ingsw.psp52.model.resources.CrewType;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CabinTest {

    @Test
    void testGetHousingSpace() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        assertEquals(2, cabin.getHousingSpace());
    }

    @Test
    void testIsCentral_True() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Central", 2);
        assertTrue(cabin.isCentral());
    }

    @Test
    void testIsCentral_False() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        assertFalse(cabin.isCentral());
    }

    @Test
    void testCanHouse_Human() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        assertTrue(cabin.canHouse().contains(CrewType.HUMAN));
    }

    @Test
    void testAddCanHouse_SuccessNotCentral() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        assertTrue(cabin.addCanHouse(CrewType.PURPLE_ALIEN));
        assertTrue(cabin.canHouse().contains(CrewType.PURPLE_ALIEN));
    }

    @Test
    void testAddCanHouse_FailsCentralCabin() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Central", 2);
        assertFalse(cabin.addCanHouse(CrewType.BROWN_ALIEN));
        assertFalse(cabin.canHouse().contains(CrewType.BROWN_ALIEN));
    }

    @Test
    void testAddCrew_Success() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        Crew crew = new Crew(CrewType.HUMAN);
        assertTrue(cabin.addCrew(crew, 0));
        List<Crew> crewList = cabin.getCrew();
        assertEquals(1, crewList.size());
        assertEquals(crew, crewList.getFirst());
    }

    @Test
    void testAddCrew_OccupiedIndex() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 1);
        cabin.addCrew(new Crew(CrewType.HUMAN), 0);
        assertFalse(cabin.addCrew(new Crew(CrewType.HUMAN), 0));
    }


    @Test
    void testAddCrew_NotAllowedType() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        Crew crew = new Crew(CrewType.PURPLE_ALIEN);
        assertFalse(cabin.addCrew(crew, 0));
    }

    @Test
    void testRemoveCrew_ValidIndex() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        Crew crew = new Crew(CrewType.HUMAN);
        cabin.addCrew(crew, 0);

        Crew removed = cabin.removeCrew(0);
        assertEquals(crew, removed);
        assertTrue(cabin.getCrew().isEmpty());
    }

    @Test
    void testRemoveCrew_InvalidIndex() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(cabin.removeCrew(-1));
        assertNull(cabin.removeCrew(2));
    }

    @Test
    void testRemoveCrew_EmptySlot() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(cabin.removeCrew(0));
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        CabinVisitor visitor = new CabinVisitor();
        assertTrue(cabin.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        Cabin cabin = new Cabin("C", new EnumMap<>(Direction.class), "Standard", 2);
        CannonVisitor visitor = new CannonVisitor();
        assertFalse(visitor.visit(cabin));
    }

    @Test
    void testCopy() {
        EnumMap<Direction, Connector> connectors = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            connectors.put(dir, new Connector(ConnectorType.SINGLE));
        }

        Cabin original = new Cabin("C", connectors, "Standard", 2);
        original.addCanHouse(CrewType.BROWN_ALIEN); // aggiungiamo un tipo extra
        original.addCrew(new Crew(CrewType.HUMAN), 0);

        Cabin copy = (Cabin) original.copy();

        assertNotSame(original, copy);
        assertEquals(original.getHousingSpace(), copy.getHousingSpace());
        assertEquals(original.isCentral(), copy.isCentral());
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getIcon(), copy.getIcon());

        // Controlla i connettori
        assertEquals(original.getConnectors().keySet(), copy.getConnectors().keySet());
        for (Direction dir : Direction.values()) {
            assertEquals(
                    original.getConnectors().get(dir).getType(),
                    copy.getConnectors().get(dir).getType()
            );
        }

        // Verifica che canHouse sia copiato correttamente
        assertTrue(original.canHouse().containsAll(copy.canHouse()));

        // Verifica che crew sia copiata
        assertEquals(original.getCrew().size(), copy.getCrew().size());
        for (int i = 0; i < original.getCrew().size(); i++) {
            assertNotSame(original.getCrew().get(i), copy.getCrew().get(i));
            assertEquals(original.getCrew().get(i).getCrewType(), copy.getCrew().get(i).getCrewType());
        }
    }

}
