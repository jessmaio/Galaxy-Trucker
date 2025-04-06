package it.polimi.ingsw.psp52.model.components;

import it.polimi.ingsw.psp52.controller.visitors.CabinVisitor;
import it.polimi.ingsw.psp52.controller.visitors.CannonVisitor;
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
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertEquals(2, cabin.getHousingSpace());
    }

    @Test
    void testIsCentral_True() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Central", 2);
        assertTrue(cabin.isCentral());
    }

    @Test
    void testIsCentral_False() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertFalse(cabin.isCentral());
    }

    @Test
    void testCanHouse_Human() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertTrue(cabin.canHouse(CrewType.HUMAN));
    }

    @Test
    void testAddCanHouse_SuccessNotCentral() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertTrue(cabin.addCanHouse(CrewType.PURPLE_ALIEN));
        assertTrue(cabin.canHouse(CrewType.PURPLE_ALIEN));
    }

    @Test
    void testAddCanHouse_FailsCentralCabin() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Central", 2);
        assertFalse(cabin.addCanHouse(CrewType.BROWN_ALIEN));
        assertFalse(cabin.canHouse(CrewType.BROWN_ALIEN));
    }

    @Test
    void testAddCrew_Success() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        assertTrue(cabin.addCrew(crew));
        List<Crew> crewList = cabin.getCrew();
        assertEquals(1, crewList.size());
        assertEquals(crew, crewList.getFirst());
    }

    @Test
    void testAddCrew_OverCapacity() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 1);
        cabin.addCrew(new Crew(CrewType.HUMAN, 1));
        assertFalse(cabin.addCrew(new Crew(CrewType.HUMAN, 1)));
    }


    @Test
    void testAddCrew_NotAllowedType() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        Crew crew = new Crew(CrewType.PURPLE_ALIEN, 1);
        assertFalse(cabin.addCrew(crew));
    }

    @Test
    void testRemoveCrew_ValidIndex() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        Crew crew = new Crew(CrewType.HUMAN, 1);
        cabin.addCrew(crew);

        Crew removed = cabin.removeCrew(0);
        assertEquals(crew, removed);
        assertTrue(cabin.getCrew().isEmpty());
    }

    @Test
    void testRemoveCrew_InvalidIndex() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(cabin.removeCrew(-1));
        assertNull(cabin.removeCrew(2));
    }

    @Test
    void testRemoveCrew_EmptySlot() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        assertNull(cabin.removeCrew(0));
    }

    @Test
    void testTestTypeWithCorrectVisitor() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        CabinVisitor visitor = new CabinVisitor();
        assertTrue(cabin.testType(visitor));
    }

    @Test
    void testTestTypeWithWrongVisitor() {
        Cabin cabin = new Cabin("C", Direction.UP, new EnumMap<>(Direction.class), "Standard", 2);
        CannonVisitor visitor = new CannonVisitor();
        assertFalse(visitor.visit(cabin));
    }
}
