package com.example.cidi.order;

import java.time.Instant;

/**
 * 订单实体。样板工程用内存存储，真实项目替换为 JPA/MyBatis 即可。
 */
public record Order(String id, String title, Instant createdAt) {
}
