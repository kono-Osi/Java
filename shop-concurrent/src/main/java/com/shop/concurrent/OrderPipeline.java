package com.shop.concurrent;

import com.shop.model.Order;
import com.shop.model.Product;
import com.shop.model.exception.OrderProcessingException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Конвеєр "виробник - споживачі": замовлення кладуться в BlockingQueue,
 * кілька робочих потоків їх забирають і передають диспетчеру.
 * Синхронізація: BlockingQueue, CountDownLatch, AtomicInteger, synchronized-список помилок.
 */
public class OrderPipeline {
    private record Task(Order<? extends Product> order) {
        static final Task POISON_PILL = new Task(null);
    }

    private final OrderDispatcher dispatcher;
    private final BlockingQueue<Task> queue = new LinkedBlockingQueue<>();
    private final AtomicInteger processed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();
    private final List<String> errors = new ArrayList<>();
    private final List<Thread> workers = new ArrayList<>();
    private CountDownLatch finished;

    public OrderPipeline(OrderDispatcher dispatcher) {
        this.dispatcher = dispatcher;
    }

    public void start(int workerCount) {
        finished = new CountDownLatch(workerCount);
        for (int i = 1; i <= workerCount; i++) {
            Thread worker = new Thread(this::consume, "pipeline-" + i);
            workers.add(worker);
            worker.start();
        }
    }

    public void submit(Order<? extends Product> order) throws InterruptedException {
        queue.put(new Task(order));
    }

    private void consume() {
        try {
            while (true) {
                Task task = queue.take();
                if (task == Task.POISON_PILL) {
                    return;
                }
                try {
                    dispatcher.dispatch(task.order());
                    processed.incrementAndGet();
                } catch (OrderProcessingException e) {
                    failed.incrementAndGet();
                    synchronized (errors) {
                        errors.add(e.getMessage());
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            finished.countDown();
        }
    }

    /** Сигналізує завершення та чекає, поки всі потоки опрацюють чергу. */
    public boolean finish() throws InterruptedException {
        workers.forEach(w -> queue.add(Task.POISON_PILL));
        return finished.await(30, TimeUnit.SECONDS);
    }

    public int getProcessed() {
        return processed.get();
    }

    public int getFailed() {
        return failed.get();
    }

    public List<String> getErrors() {
        synchronized (errors) {
            return List.copyOf(errors);
        }
    }
}
