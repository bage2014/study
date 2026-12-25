package com.example.cidi.order;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 内存版订单服务，仅用于样板工程打通「构建 → 部署 → 灰度 → 回滚」链路。
 */
@Service
public class OrderService {

    private final AtomicLong sequence = new AtomicLong();
    private final Map<String, Order> store = new ConcurrentHashMap<>();

    public Order create(String title) {
        String id = "O" + sequence.incrementAndGet();
        Order order = new Order(id, title, Instant.now());
        store.put(id, order);
        return order;
    }

    public List<Order> list() {
        return new ArrayList<>(store.values());
    }

    public Optional<Order> find(String id) {
        return Optional.ofNullable(store.get(id));
    }
}
