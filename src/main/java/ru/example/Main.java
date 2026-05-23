package ru.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static ru.example.RobotDelivery.*;
public class Main {

    static void main(String[] args) throws InterruptedException {
        int routeLength = 100;
        int threadsCount = 1000;

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < threadsCount; i++) {
            Thread t = new Thread(() -> {
                String route = generateRoute("RLRFR", routeLength);
                int rCount = countR(route);

                synchronized (sizeToFreq) {
                    sizeToFreq.merge(rCount, 1, Integer::sum);
                }
            });
            threads.add(t);
        }

        for (Thread t : threads) {
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        int maxFreq = 0;
        int bestSize = -1;
        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getValue() > maxFreq) {
                maxFreq = entry.getValue();
                bestSize = entry.getKey();
            }
        }

        System.out.printf("Самое частое количество повторений %d (встретилось %d раз)%n", bestSize, maxFreq);
        System.out.println("Другие размеры:");
        List<Integer> keys = new ArrayList<>(sizeToFreq.keySet());
        keys.remove(Integer.valueOf(bestSize));
        Collections.sort(keys);
        for (int key : keys) {
            System.out.printf("- %d (%d раз)%n", key, sizeToFreq.get(key));
        }
    }
}

