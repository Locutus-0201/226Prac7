import java.util.concurrent.locks.ReentrantLock;
import java.util.*;  // for List, ArrayList


public class FeedingQueue {
    private final Animal head;
    private final Animal tail;

    public FeedingQueue() {
        head = new Animal(Integer.MIN_VALUE);
        tail = new Animal(Integer.MAX_VALUE);
        head.next = tail;
    }

    private boolean validate(Animal pred, Animal curr) {
        // Traverse from head to pred ensuring reachability and adjacency
        Animal node = head;
        while (node.animal_id <= pred.animal_id) {
            if (node == pred) {
                return pred.next == curr; // curr still follows pred
            }
            node = node.next;
        }
        return false; // pred not found in expected order
    }

    public boolean isAnimalInQueue(int animal_id) {
        while (true) {
            Animal pred = head;
            Animal curr = pred.next;
            while (curr.animal_id < animal_id) { // traversal without locking
                pred = curr;
                curr = curr.next;
            }
            pred.lock.lock();
            curr.lock.lock();
            try {
                if (validate(pred, curr)) {
                    return (curr.animal_id == animal_id);
                }
                // else fall through to retry
            } finally {
                pred.lock.unlock();
                curr.lock.unlock();
            }
            // retry loop
        }
    }

    public boolean addAnimal(int animal_id) {
        while (true) {
            Animal pred = head;
            Animal curr = pred.next;
            // find position
            while (curr.animal_id < animal_id) {
                pred = curr;
                curr = curr.next;
            }
            pred.lock.lock();
            curr.lock.lock();
            try {
                if (validate(pred, curr)) {
                    if (curr.animal_id == animal_id) {
                        return false; // already present
                    } else {
                        Animal node = new Animal(animal_id);
                        node.next = curr;
                        pred.next = node;
                        return true;
                    }
                }
            } finally {
                pred.lock.unlock();
                curr.lock.unlock();
            }
            // retry if validation failed
        }
    }

    public boolean feedAnimal(int animal_id) {
        while (true) {
            Animal pred = head;
            Animal curr = pred.next;
            while (curr.animal_id < animal_id) {
                pred = curr;
                curr = curr.next;
            }
            pred.lock.lock();
            curr.lock.lock();
            try {
                if (validate(pred, curr)) {
                    if (curr.animal_id == animal_id) {
                        pred.next = curr.next; // remove
                        return true;
                    } else {
                        return false; // not found
                    }
                }
            } finally {
                pred.lock.unlock();
                curr.lock.unlock();
            }
            // retry if validation failed
        }
    }

    public List<Integer> getQueueSnapshot() {
        List<Integer> snapshot = new ArrayList<>();
        Animal node = head.next;
        while (node != null && node != tail) {
            snapshot.add(node.animal_id);
            node = node.next;
        }
        return snapshot;
    }
}