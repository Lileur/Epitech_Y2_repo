package lastoutpost.building;

import lastoutpost.world.WorldEntityDefinition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlacedEntityTest {

    @Test
    void openGateDoesNotBlockThePassage() {
        WorldEntityDefinition definition = new WorldEntityDefinition(
                "Fence", 128, 64, 200, 0, 2, 0, true,
                null, 0, 0, 128, 64
        );
        PlacedEntity gate = new PlacedEntity(definition, 0f, 0f, true);

        assertTrue(gate.isBlocking());
        gate.toggle();

        assertTrue(gate.isOpen());
        assertFalse(gate.isBlocking());
    }

    @Test
    void normalFenceAlwaysBlocks() {
        WorldEntityDefinition definition = new WorldEntityDefinition(
                "Fence", 80, 64, 200, 0, 2, 0, true,
                null, 0, 0, 80, 64
        );
        PlacedEntity fence = new PlacedEntity(definition, 0f, 0f, false);

        fence.toggle();

        assertFalse(fence.isOpen());
        assertTrue(fence.isBlocking());
    }

    @Test
    void recognizesStorageAndMeasuresDistanceFromItsEdge() {
        WorldEntityDefinition definition = new WorldEntityDefinition(
                "Buildings", 176, 112, 1000, 0, 20, 10, true,
                null, 0, 0, 176, 112
        );
        PlacedEntity storage = new PlacedEntity(
                definition, 400f, 1104f, false, "StorageShelter"
        );

        assertTrue(storage.isStorage());
        assertEquals(20f, storage.distanceTo(380f, 1150f));
    }
}
