import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class WearHouseServiceModern {

        public static class WearHouseException extends RuntimeException{
            public WearHouseException(String message) {
                super(message);
            }
        }

        private final Map<String, Integer> storage = new HashMap<>();
        //Дубль склада, с которым будем работать

        private void validateItem(String sku, Integer amount){
            if (sku == null || sku.isBlank()) {
                throw new WearHouseException("Неверный артикул: " + sku);
            }

            if (amount == null || amount <= 0)  {
                throw new WearHouseException("Неверное количество товара = " + amount + ", для артикула: " + sku);
            }
        }

        public void restock(String sku, Integer amount){
            validateItem(sku, amount);
            this.storage.merge(sku, amount, Integer::sum);
        }

        public WearHouseServiceModern(Map<String, Integer> tovars) {

            if (tovars == null || tovars.isEmpty()) {
                throw new WearHouseException("Переданная карта пустая");
            }

            for (Map.Entry<String, Integer> entry : tovars.entrySet()) {
                restock(entry.getKey(), entry.getValue());
            }
        }

        public void reserve(Map<String, Integer> orderItems){

            if (orderItems == null || orderItems.isEmpty()) {
                throw new WearHouseException("Заказ не может быть пустым"); }

            // Проверяем и ничего не меняем
            for(Map.Entry<String, Integer> entry : orderItems.entrySet()){
                String sku = entry.getKey();
                Integer amountOrder = entry.getValue();
                validateItem(sku, amountOrder);

                if (!this.storage.containsKey(sku)) throw new WearHouseException("Выбранного товара " + sku + " нет на складе");

                Integer amountHouse = this.storage.get(sku);

                if (amountOrder > amountHouse){
                    throw new WearHouseException("Выбранного товара " + sku + " нет на складе в нужном количестве");
                }
            }

            //Меняем
            for(Map.Entry<String, Integer> entry : orderItems.entrySet()){
                String sku = entry.getKey();

                if (this.storage.containsKey(sku)) {
                    Integer amountOrder = entry.getValue();
                    Integer amountHouse = this.storage.get(sku);

                    storage.put(sku, amountHouse - amountOrder);
                }
            }
        }

        public void cancelReservation(Map<String, Integer> orderItems){

            if (orderItems == null || orderItems.isEmpty()){
                throw new WearHouseException("Переданная карта пустая");
            }

            for(Map.Entry<String, Integer> entry : orderItems.entrySet()) {
                validateItem(entry.getKey(), entry.getValue());

                if (!this.storage.containsKey(entry.getKey())){
                    throw new WearHouseException("Неизвестный артикул: " + entry.getKey());
                }
            }

            for (Map.Entry<String, Integer> entry : orderItems.entrySet()){
                String key = entry.getKey();
                Integer amountOrder = entry.getValue();
                Integer amountHouse = this.storage.get(key);

                storage.put(key, amountHouse + amountOrder);

            }
        }

        public int getAvailable(String sku) {
            return sku == null ? 0 : this.storage.getOrDefault(sku, 0);
        }

        public static void main(){

            //Начальное состояние склада
            Map<String, Integer> tovars = new HashMap<>();
            tovars.put("shampoo", 15);
            tovars.put("gel", 5);
            tovars.put("ice Cream", 3);
            tovars.put("   ho", 6);
            tovars.put("keyboards", 10);
            tovars.put("mouses", 5);
            tovars.put("monitors", 1);


            WearHouseServiceModern wearHouseService = new WearHouseServiceModern(tovars);

            //Проверка конструкторов
            try {
                new WearHouseServiceModern(Collections.singletonMap("pizza", null)); //чтобы нул в мапе пропустить
            }catch (WearHouseException e){
                System.out.println("Тест 1 (null количество): " + e.getMessage());
            }
            System.out.println(" ");

            try {
                new WearHouseServiceModern(Collections.singletonMap(null, 5));
            }catch (WearHouseException e){
                System.out.println("Тест 2 (null артикул): " + e.getMessage());
            }
            System.out.println(" ");

            try {
                new WearHouseServiceModern(Map.of("meet", -2));
            }catch (WearHouseException e){
                System.out.println("Тест 3 (отрицательное количество): " + e.getMessage());
            }
            System.out.println(" ");
            System.out.println(" ");

            //Создание заказа
            Map<String, Integer> orderOne = Map.of(
                    "keyboards", 1,
                    "mouses", 1,
                    "monitors", 1
            );

            wearHouseService.reserve(orderOne);
            System.out.println("Заказ 1 сформирован");
            System.out.println("Осталось клавиатур на складе: " + wearHouseService.getAvailable("keyboards"));
            System.out.println("Осталось мышей на складе: " + wearHouseService.getAvailable("mouses"));
            System.out.println("Осталось мониторов на складе: " + wearHouseService.getAvailable("monitors"));
            System.out.println(" ");

            Map<String, Integer> orderTwo = Map.of(
                    "keyboards", 1,
                    "mouses", 1,
                    "monitors", 1
            );

            try {
                wearHouseService.reserve(orderTwo);
                System.out.println("ОШИБКА ТЕСТА: заказ 2 не должен был пройти!");
            } catch (WearHouseException e) {
                System.out.println("Ожидаемый отказ по заказу 2: " + e.getMessage());
            }


            System.out.println("Осталось клавиатур на складе: " + wearHouseService.getAvailable("keyboards"));
            System.out.println("Осталось мышей на складе: " + wearHouseService.getAvailable("mouses"));
            System.out.println("Осталось мониторов на складе: " + wearHouseService.getAvailable("monitors"));
            System.out.println(" ");

            Map<String, Integer> orderThree = Map.of(
                    "keyboards", 1,
                    "mouses", 3
            );

            try {
                wearHouseService.reserve(orderThree);
                System.out.println("Заказ 3 сформирован");
            } catch (WearHouseException e){
                System.out.println("Заказ 3 С ОШИБКОЙ: " +  e.getMessage());
            }
            System.out.println("Осталось клавиатур на складе: " + wearHouseService.getAvailable("keyboards"));
            System.out.println("Осталось мышей на складе: " + wearHouseService.getAvailable("mouses"));
            System.out.println("Осталось мониторов на складе: " + wearHouseService.getAvailable("monitors"));
            System.out.println(" ");

            //Проверка несуществующего
            System.out.println("Осталось монито на складе: " + wearHouseService.getAvailable("monito"));
        }
    }

