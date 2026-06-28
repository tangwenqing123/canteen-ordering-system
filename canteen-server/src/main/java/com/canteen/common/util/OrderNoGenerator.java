package com.canteen.common.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class OrderNoGenerator {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final AtomicInteger sequence = new AtomicInteger(0);

    private volatile String lastTimestamp = "";

    public String generate() {
        String ts = LocalDateTime.now().format(FMT);
        if (!ts.equals(lastTimestamp)) {
            synchronized (this) {
                if (!ts.equals(lastTimestamp)) {
                    sequence.set(0);
                    lastTimestamp = ts;
                }
            }
        }
        return "ORD" + ts + String.format("%04d", sequence.incrementAndGet() % 10000);
    }
}
