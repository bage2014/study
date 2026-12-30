---
title: Redis 缓存三大问题与持久化机制
title_en: Redis Caching Pitfalls and Persistence
summary: 缓存穿透、击穿、雪崩的成因与工程化方案，配合 RDB / AOF 持久化对比、过期淘汰策略与分布式锁实现要点。
summary_en: Causes and engineering solutions for cache penetration, breakdown and avalanche, plus persistence and eviction strategies.
category: middleware
tags: [Redis, 缓存, 持久化, 分布式锁]
date: 2026-12-22
level: advanced
access: member
---

> 本文属于进阶内容，登录后可阅读完整版本。

## 一、缓存穿透

查询一个数据库里也不存在的 key，请求每次都绕过缓存打到数据库。常见方案：

1. **空值缓存**：查询结果为空时也写入缓存，设置较短过期时间（如 60 秒）。
2. **布隆过滤器**：在缓存前拦截一定不存在的 key，注意有误判率且不支持删除。
3. **参数校验**：在网关层过滤明显非法的 ID。

```java
public UserVO getUser(Long id) {
    String key = "user:" + id;
    String cached = redis.get(key);
    if ("__NULL__".equals(cached)) {
        return null;
    }
    if (cached != null) {
        return JSON.parseObject(cached, UserVO.class);
    }
    UserVO user = userMapper.selectById(id);
    if (user == null) {
        redis.setex(key, 60, "__NULL__");
        return null;
    }
    redis.setex(key, 1800, JSON.toJSONString(user));
    return user;
}
```

## 二、缓存击穿

热点 key 过期瞬间，大量并发请求同时打到数据库。方案：

- **互斥锁重建**：只允许一个线程回源，其余线程短暂等待。
- **逻辑过期**：value 中带过期时间，异步刷新，读取方永远不阻塞。
- **热点预热**：在活动开始前主动加载。

```java
// 互斥锁 + 双重检查
String value = redis.get(key);
if (value != null) {
    return value;
}
String lockKey = "lock:" + key;
if (redis.set(lockKey, "1", "NX", "EX", 10)) {
    try {
        value = redis.get(key);
        if (value == null) {
            value = loadFromDb(key);
            redis.setex(key, 1800, value);
        }
    } finally {
        redis.del(lockKey);
    }
}
return value;
```

## 三、缓存雪崩

大量 key 在同一时间过期，或 Redis 整体不可用，导致流量直接压垮数据库。方案：

- 过期时间加随机抖动，避免同时失效。
- 多级缓存：本地缓存（Caffeine）+ Redis。
- 限流与降级：保护数据库的最后一道闸门。
- 高可用部署：哨兵或集群模式。

## 四、持久化机制

| 维度 | RDB | AOF |
| --- | --- | --- |
| 原理 | 定时生成内存快照 | 追加写命令日志 |
| 恢复速度 | 快 | 慢，需要重放命令 |
| 数据安全 | 可能丢失两次快照之间的数据 | 取决于 `appendfsync` 策略 |
| 文件体积 | 小，压缩存储 | 大，可触发重写 |
| 适用场景 | 备份、灾备 | 追求更低的丢失窗口 |

`appendfsync` 三个取值：`always`（最安全、最慢）、`everysec`（默认，最多丢 1 秒）、`no`（交给操作系统，最快）。

Redis 4.0 之后支持**混合持久化**：AOF 重写时前半部分写 RDB 格式，后半部分追加增量命令，兼顾恢复速度与数据安全。

## 五、过期删除与内存淘汰

- **惰性删除**：访问时判断是否过期，过期则删除。
- **定期删除**：周期性随机抽样检查并删除过期 key。
- **淘汰策略**：`noeviction`、`allkeys-lru`、`allkeys-lfu`、`volatile-lru`、`volatile-ttl`、`random` 等。

缓存场景通常选择 `allkeys-lru`；若 Redis 中同时存放其他重要数据，则用 `volatile-*` 只淘汰设置了过期时间的 key。

## 六、分布式锁要点

```lua
-- 释放锁时必须校验持有者，避免误删他人的锁
if redis.call('get', KEYS[1]) == ARGV[1] then
    return redis.call('del', KEYS[1])
else
    return 0
end
```

- 加锁：`SET key value NX PX 30000`，value 使用唯一标识（如 UUID）。
- 释锁：必须用 Lua 脚本保证「判断 + 删除」的原子性。
- 续期：业务执行时间不确定时引入看门狗，或改用 Redisson。
- 局限：主从切换可能导致锁丢失，强一致场景需要 RedLock 或 ZooKeeper。

## 小结

三大问题的本质都是「缓存没有挡住流量」：穿透是查不到、击穿是一个点、雪崩是一大片。回答时先定位类型，再给出组合方案，最后补一句监控与降级策略。
