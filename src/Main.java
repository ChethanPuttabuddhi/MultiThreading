import com.interview.preperation.SimpleThreadExample;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {

        // With Thread class directly
        System.out.println("Hello and welcome! to Multi Threads");
        SimpleThreadExample simpleThreadExample = new SimpleThreadExample();
        simpleThreadExample.start();

        // With Runnable Interface
        Thread thread1 = new Thread(new SimpleRunnableThread());
        thread1.start();

        // Using Runnable Functional Interface
        Runnable runnableThread2 = () -> {
            System.out.println("3) Inside Runnable interface thread started ....");
            try {
                Thread.sleep(7000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("3) Inside Runnable interface thread ended ....");
        };
        Thread thread2 = new Thread(runnableThread2);
        thread2.start();

        // Executor service, Callable Functional Interface, Single thread task, With return value expected.
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Callable<String> c = () -> {
            System.out.println("4) Inside single executors callable thread started ... ");
            Thread.sleep(8000);
            System.out.println("4) Inside single executors callable thread ended ... ");
            return "done";
        };
        Future<String> f = executor.submit(c);
        try {
            System.out.println("newSingleThreadExecutor Future result "+f.get());
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        }
        executor.shutdown();

        // Multiple threads using Callable Functional interface, Return value from each thread,
        System.out.println("Multi thread with return values, Implemented using Callable functional interface");
        ExecutorService multiThreadExecutor = Executors.newFixedThreadPool(2);
        // int[] threadArr = {5,6};
        List<Integer> threadArrList = Arrays.asList(5,6,7);
        List<Callable<String>> listOfCallables = threadArrList.stream()
                .map((i) -> (Callable<String>) () -> {
                    Thread.sleep(5000);
                    return "Inside Callable thread no " + i;
                })
                .collect(Collectors.toList());
        try {
            List<Future<String>> futures = multiThreadExecutor.invokeAll(listOfCallables);
            futures.stream().forEach((f1) -> {
                try {
//                    Thread.sleep(5000);
                    System.out.println(f1.get());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } catch (ExecutionException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (java.lang.InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Using runnable interface, Multiple threads at a time, No return value with Runnable interface
        ExecutorService runnableExecutors = Executors.newFixedThreadPool(3);
        List<Integer> runnableThreadNumbers = Arrays.asList(8,9,10);
        // Using simple forloop
        for(Integer k : runnableThreadNumbers) {
            runnableExecutors.execute(() -> {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                System.out.println("Inside runnableExecutors thread no "+k);
            });
        }
       // Using foreach
        runnableThreadNumbers.stream().forEach((l) -> {
            runnableExecutors.execute(() -> {
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                System.out.println("Inside runnableExecutors thread no "+l);
            });
        });

        // Schedule executors, this can work with Callable or Runnable functional interface
        // Below example shows working with callable interface
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);
        List<Integer> scheduleThreadNumbers = Arrays.asList(11,12,13);
        List<Callable<String>> scheduleThreadCallables = scheduleThreadNumbers.stream()
                .map((i) -> (Callable<String>) () -> "Schedule thread number "+i)
                .collect(Collectors.toUnmodifiableList());
        List<ScheduledFuture> scheduleThreadFutures = scheduleThreadCallables.stream()
                        .map((scheduleThreadCallable) ->
                                scheduler.schedule(scheduleThreadCallable,20000, TimeUnit.MILLISECONDS))
                                .collect(Collectors.toUnmodifiableList());
        scheduleThreadFutures.stream().forEach((scheduleThreadFuture)
                -> {
            try {
                System.out.println(scheduleThreadFuture.get());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            } catch (ExecutionException e) {
                throw new RuntimeException(e);
            }
        });


        // Completable Future, Run async or Supply Async
        //Simpleone without any return value
        CompletableFuture cfutures = CompletableFuture.runAsync( () -> {
            System.out.println("Starting CompletableFuture runAsync");
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("Ending CompletableFuture runAsync");
        });
        cfutures.join();
        //Simpleone with return value using SupplyAsync, Handle return value, Handle exception if any, Executes finally method (.handle)
        ExecutorService completableExecutor = Executors.newFixedThreadPool(3);
        CompletableFuture cSfutures = CompletableFuture.supplyAsync(() -> {
                    System.out.println("Starting CompletableFuture supplyAsync");
                    try {
                        Thread.sleep(5000);
                        System.out.println("Ending CompletableFuture supplyAsync");
                        return "returned from supplyAsync";
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }, completableExecutor)
                .thenAccept((x) -> {
                    System.out.println("Accepted value from supplyAsync thread is " + x);
                    throw new RuntimeException("Dummy exception");
                })
                .exceptionally(( e) -> {
                    System.out.println("Caught exception  "+e.getMessage());
                    return null;
                 })
                .handle((r, U) -> {
                    System.out.println("This will be executed either with or without exception");
                    return null;
                });
        cSfutures.join();
        completableExecutor.shutdown();

        List<Integer> completableFutureNumbers = Arrays.asList(12,13,14);
        List<CompletableFuture> parallelFutures = completableFutureNumbers.stream()
                .map( (i) -> {
                    return CompletableFuture.supplyAsync( () -> {
                        try {
                            Thread.sleep(2000);
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                        // System.out.println("Inside Completable future thread : nooo " + i);
                        return "Inside Completable future thread : nooo " + i;
                    }).thenAccept( y -> System.out.println(y));
                }).collect(Collectors.toUnmodifiableList());
        CompletableFuture allparallelFutures = CompletableFuture.allOf(parallelFutures.get(0), parallelFutures.get(1), parallelFutures.get(2));
        allparallelFutures.join();
    }
}