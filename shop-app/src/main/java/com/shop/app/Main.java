package com.shop.app;

import com.shop.concurrent.OrderDispatcher;
import com.shop.concurrent.OrderPipeline;
import com.shop.model.Clothing;
import com.shop.model.Electronics;
import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.model.ProductType;
import com.shop.model.exception.OrderProcessingException;
import com.shop.model.generator.ProductGenerator;
import com.shop.processing.OrderFilters;
import com.shop.processing.OrderProcessor;
import com.shop.processing.ProcessingResult;
import com.shop.storage.OrderRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) throws Exception {
        ProductGenerator generator = new ProductGenerator(2025);

        // --- 1. Сховища та узагальнені обробники з правилами у вигляді лямбда-виразів ---
        OrderRepository<Electronics> electronicsRepo = OrderRepository.inMemory();
        OrderRepository<Clothing> clothingRepo = OrderRepository.inMemory();

        OrderProcessor<Electronics> electronicsProcessor = new OrderProcessor<>(Electronics.class, electronicsRepo)
                .addRule("гарантія на електроніку має бути не менше 12 місяців",
                        o -> o.getProduct().getWarrantyMonths() >= 12)
                .addDiscountRule(o -> o.getQuantity() >= 3
                        ? o.getTotal().multiply(new BigDecimal("0.05")) : BigDecimal.ZERO);

        OrderProcessor<Clothing> clothingProcessor = new OrderProcessor<>(Clothing.class, clothingRepo)
                .addRule("не вказано розмір одягу", o -> o.getProduct().getSize() != null)
                .addDiscountRule(o -> o.getQuantity() >= 5
                        ? o.getTotal().multiply(new BigDecimal("0.10")) : BigDecimal.ZERO);

        // --- 2. Генерація замовлень (JavaFaker + Lombok @Builder) ---
        List<Order<? extends Product>> orders = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            orders.add(generator.order(Electronics.class));
            orders.add(generator.order(Clothing.class));
        }

        System.out.println("=== Згенеровані замовлення ===");
        orders.forEach(System.out::println);

        // --- 3. Лямбди та посилання на методи: фільтрація і групування ---
        System.out.println("\n=== Фільтрація та групування ===");
        System.out.println("Електроніка:");
        orders.stream().filter(OrderFilters.byType(ProductType.ELECTRONICS)).forEach(o -> System.out.println("  " + o));
        System.out.println("Замовлення від 1000:");
        orders.stream().filter(OrderFilters.minTotal(new BigDecimal("1000"))).forEach(o -> System.out.println("  " + o));
        Map<ProductType, Long> byType = orders.stream()
                .collect(Collectors.groupingBy(o -> o.getProduct().getType(), Collectors.counting()));
        byType.forEach((type, count) -> System.out.println(type.getLabel() + ": " + count + " шт."));

        // --- 4. Багатопотокова обробка через диспетчер (CompletableFuture) ---
        System.out.println("\n=== Асинхронна обробка (CompletableFuture) ===");
        try (OrderDispatcher dispatcher = new OrderDispatcher(4)) {
            dispatcher.register(Electronics.class, electronicsProcessor)
                    .register(Clothing.class, clothingProcessor);

            List<CompletableFuture<ProcessingResult<? extends Product>>> futures =
                    orders.stream().map(dispatcher::dispatchAsync).toList();
            futures.forEach(CompletableFuture::join);
            System.out.println("Оброблено замовлень: " + dispatcher.auditSize());

            // --- 5. Конвеєр "виробник - споживачі" (BlockingQueue) ---
            System.out.println("\n=== Конвеєр на BlockingQueue ===");
            OrderPipeline pipeline = new OrderPipeline(dispatcher);
            pipeline.start(3);
            for (int i = 0; i < 20; i++) {
                pipeline.submit(i % 2 == 0 ? generator.order(Electronics.class) : generator.order(Clothing.class));
            }
            // навмисно некоректні замовлення
            pipeline.submit(new Order<>(generator.electronics(), 0, "Тест Тестович"));
            pipeline.submit(new Order<>(Electronics.builder().name("Старий телефон")
                    .price(new BigDecimal("99.90")).brand("NoName").warrantyMonths(6).build(), 1, "Іван Петренко"));
            pipeline.finish();
            System.out.println("Успішно: " + pipeline.getProcessed() + ", з помилками: " + pipeline.getFailed());
            pipeline.getErrors().stream().sorted().forEach(e -> System.out.println("  ! " + e));
        }

        // --- 6. Підсумки зі сховищ ---
        System.out.println("\n=== Підсумки ===");
        BigDecimal electronicsSum = electronicsRepo.findAll().stream()
                .map(Order::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal clothingSum = clothingRepo.findAll().stream()
                .map(Order::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Електроніка: " + electronicsRepo.count() + " замовлень на " + electronicsSum);
        System.out.println("Одяг: " + clothingRepo.count() + " замовлень на " + clothingSum);

        // --- 7. Виключення, пов'язані з узагальненнями ---
        System.out.println("\n=== Обробка виключень ===");
        Order<? extends Product> clothingOrder = generator.order(Clothing.class);
        try {
            electronicsProcessor.process(clothingOrder);          // обробник електроніки отримав одяг
        } catch (OrderProcessingException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try {
            generator.generate(Product.class);                     // для базового типу генератора немає
        } catch (OrderProcessingException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try (OrderDispatcher onlyElectronics = new OrderDispatcher(1)) {
            onlyElectronics.register(Electronics.class, electronicsProcessor);
            onlyElectronics.dispatch(clothingOrder);               // обробника для одягу не зареєстровано
        } catch (OrderProcessingException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
