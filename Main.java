import java.util.*;
import java.io.*;

public class Main {
    public static void main(String[] args) throws Exception {
        FeedingQueue queue = new FeedingQueue();

        // Prepare tasks for zookeepers
        // Adjusted tasks: more adds first, selective feeds
        Task[] tasks1 = new Task[] {
            new Task(Task.Type.ADD, 5),
            new Task(Task.Type.ADD, 2),
            new Task(Task.Type.ADD, 8),
            new Task(Task.Type.FEED, 2),
            new Task(Task.Type.ADD, 10)
        };
        Task[] tasks2 = new Task[] {
            new Task(Task.Type.ADD, 5),
            new Task(Task.Type.ADD, 7),
            new Task(Task.Type.ADD, 3),
            new Task(Task.Type.FEED, 3),
            new Task(Task.Type.ADD, 6)
        };

        Zookeeper zk1 = new Zookeeper(1, queue, tasks1);
        Zookeeper zk2 = new Zookeeper(2, queue, tasks2);

        zk1.start();
        zk2.start();

        zk1.join();
        zk2.join();

        List<Integer> snapshot = queue.getQueueSnapshot();
        System.out.println("Final queue snapshot: " + snapshot);
        System.out.println("Contains 3? " + queue.isAnimalInQueue(3));
        System.out.println("Contains 5? " + queue.isAnimalInQueue(5));
    }
}
