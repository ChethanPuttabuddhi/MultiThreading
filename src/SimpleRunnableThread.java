public class SimpleRunnableThread implements Runnable {

    @Override
    public void run() {
        System.out.println("2) Started thread "+Thread.currentThread().getName()+".....");
        try {
            Thread.sleep(6000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println("2) Ending thread "+Thread.currentThread().getName()+".....");
    }
}
