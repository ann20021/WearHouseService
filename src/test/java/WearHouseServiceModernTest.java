import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

    class WearHouseServiceModernTest {

        private WearHouseServiceModern warehouse;

        @BeforeEach
        void setUp() {
            Map<String, Integer> initialStock = new HashMap<>();
            initialStock.put("keyboards", 10);
            initialStock.put("mouses", 5);
            initialStock.put("monitors", 1);
            warehouse = new WearHouseServiceModern(initialStock);
        }

        @Test
        void shouldReserveItemsSuccessfully() {
            warehouse.reserve(Map.of("keyboards", 2, "monitors", 1));

            assertEquals(8, warehouse.getAvailable("keyboards"));
            assertEquals(0, warehouse.getAvailable("monitors"));
        }

        @Test
        void shouldNotChangeStockWhenReservationFails() {
            Map<String, Integer> badOrder = Map.of("keyboards", 2, "monitors", 5);

            assertThrows(WearHouseServiceModern.WearHouseException.class, () -> warehouse.reserve(badOrder));
            assertEquals(10, warehouse.getAvailable("keyboards"));
        }


        @Test
        void shouldReturnItemsWhenReservationCancelled(){
            Map<String, Integer> order = Map.of("keyboards", 3, "monitors", 1);

            warehouse.reserve(order);
            warehouse.cancelReservation(order);

            assertEquals(10, warehouse.getAvailable("keyboards"));
            assertEquals(1, warehouse.getAvailable("monitors"));
        }


        @Test
        void shouldAddTovars(){

            warehouse.restock("monitors", 4);
            assertEquals(5, warehouse.getAvailable("monitors"));

        }

        @Test
        void shouldAddUnknownTovars(){

            warehouse.restock("Ice Cream", 3);
            assertEquals(0, warehouse.getAvailable("unknown"));

        }

        @Test
        void errorsInConstructorsAndMethods(){

            //new WearHouseServiceModern(Map.of("meet", -2));
            assertThrows(WearHouseServiceModern.WearHouseException.class, () -> new WearHouseServiceModern(Map.of("meet", -2)));
            assertThrows(WearHouseServiceModern.WearHouseException.class, () -> warehouse.reserve(null));

        }

    }