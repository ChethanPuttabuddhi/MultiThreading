package com.interview.preperation;

public class SimpleThreadExample extends Thread {
    @Override
    public void run() {
        System.out.println("1) Thread task "+Thread.currentThread().getName()+" started....");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println("1) Thread task "+Thread.currentThread().getName()+" ended....");
    }
}
