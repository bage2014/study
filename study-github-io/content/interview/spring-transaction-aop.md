---
title: Spring 事务与 AOP 高频面试题
title_en: Spring Transactions and AOP FAQ
summary: 从代理机制出发解释事务失效的六种典型场景，配合传播行为对照表和 AOP 执行顺序，覆盖 Spring 面试中最容易被追问的部分。
summary_en: Explain transaction pitfalls through proxy mechanics, with propagation tables and AOP ordering.
category: spring
tags: [Spring, 事务, AOP, 动态代理]
date: 2026-12-12
level: advanced
access: public
---

## 一、AOP 的底层实现

Spring AOP 基于动态代理，只在运行时织入方法级别的增强：

- **JDK 动态代理**：目标类实现了接口时默认使用，基于 `InvocationHandler` 生成实现同一接口的代理类。
- **CGLIB**：目标类没有接口时使用，通过生成子类覆盖方法实现增强，无法代理 `final` 方法与 `private` 方法。

Spring Boot 2.x 之后默认 `proxyTargetClass = true`，即优先使用 CGLIB。

### 一条调用链的执行顺序

```text
around(before) → before → 目标方法 → around(after) → afterReturning → after
异常时：around(before) → before → 目标方法 → afterThrowing → after
```

`@Around` 可以完全控制是否执行目标方法，`@Before` / `@After` 则不能。

## 二、事务失效的典型场景

`@Transactional` 本质上也是 AOP 增强，只有调用经过代理对象时才会生效。

| 场景 | 失效原因 | 解决方式 |
| --- | --- | --- |
| 同类内部方法自调用 | 调用的是 `this`，不经过代理 | 注入自身代理、拆分到另一个 Bean |
| 方法不是 `public` | 默认只增强 public 方法 | 改为 public，或改用 AspectJ |
| 异常被 catch 吞掉 | 容器感知不到异常 | 重新抛出，或手动 `setRollbackOnly` |
| 抛出检查异常 | 默认只回滚 `RuntimeException` 与 `Error` | `rollbackFor = Exception.class` |
| 数据库引擎不支持 | MyISAM 无事务 | 使用 InnoDB |
| 多数据源未配置事务管理器 | 用错 `PlatformTransactionManager` | 通过 `@Transactional(transactionManager = ...)` 指定 |

### 自调用的两种修复方式

```java
@Service
public class OrderService {

    @Autowired
    private OrderService self;

    public void createOrder() {
        // 通过代理对象调用，事务生效
        self.saveOrder();
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveOrder() {
        // 写库操作
    }
}
```

更推荐的做法是把事务方法下沉到独立的 `OrderTxService`，从设计上避免自调用。

## 三、事务传播行为

| 传播行为 | 当前有事务 | 当前无事务 |
| --- | --- | --- |
| `REQUIRED`（默认） | 加入当前事务 | 新建事务 |
| `REQUIRES_NEW` | 挂起当前事务，新建独立事务 | 新建事务 |
| `NESTED` | 创建嵌套事务（保存点） | 新建事务 |
| `SUPPORTS` | 加入当前事务 | 以非事务方式执行 |
| `NOT_SUPPORTED` | 挂起当前事务 | 非事务执行 |
| `MANDATORY` | 加入当前事务 | 抛出异常 |
| `NEVER` | 抛出异常 | 非事务执行 |

`REQUIRES_NEW` 与 `NESTED` 的区别是高频考点：前者是真正的两个物理事务，外层回滚不影响内层已提交的结果；后者依赖保存点，外层回滚会一起回滚。

## 四、事务的隔离级别与只读

```java
@Transactional(
        propagation = Propagation.REQUIRED,
        isolation = Isolation.READ_COMMITTED,
        rollbackFor = Exception.class,
        readOnly = true,
        timeout = 3
)
public List<OrderVO> listOrders(Long userId) {
    return orderMapper.selectByUser(userId);
}
```

- `readOnly = true` 会提示数据库走只读优化，同时避免不必要的脏检查。
- 隔离级别通常交给数据库默认值（MySQL 默认 `REPEATABLE_READ`），不要在代码里随意覆盖。
- `timeout` 单位为秒，超时会抛 `TransactionTimedOutException` 并回滚。

## 五、Bean 的生命周期与循环依赖

面试中常把 AOP、事务、循环依赖串起来问：

1. 实例化（`instantiate`）→ 2. 属性填充（`populate`）→ 3. 初始化（`Aware`、`BeanPostProcessor`、`init-method`）→ 4. 使用 → 5. 销毁。
2. 三级缓存解决单例字段注入的循环依赖：`singletonObjects`、`earlySingletonObjects`、`singletonFactories`。
3. 构造器注入的循环依赖无法解决，因为对象还没实例化完就需要对方。
4. 代理对象的创建时机在 `BeanPostProcessor` 中，这也是为什么「注入的是代理，`this` 不是代理」。

## 六、常见追问

| 追问 | 回答要点 |
| --- | --- |
| 事务和锁的顺序？ | 先加锁再开启事务容易导致锁等待超时，尽量缩小事务范围 |
| 为什么大事务危险？ | 长时间占用连接与行锁，容易拖垮数据库 |
| `@Async` 与事务能一起用吗？ | 异步线程拿不到原线程的事务上下文 |
| 声明式事务能用在 private 方法吗？ | 不能，代理无法拦截 |

## 小结

遇到「事务为什么没生效」的问题，先确认调用是否经过代理，再确认异常类型与传播行为，最后检查数据源与引擎。这条排查路径比背结论更有效。
