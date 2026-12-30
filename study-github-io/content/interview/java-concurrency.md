---
title: Java 并发编程核心要点梳理
title_en: Java Concurrency Essentials
summary: 围绕 JMM、synchronized、volatile、线程池与 AQS 五个高频考点，把原理、对比和常见追问串成一套可以直接复述的回答结构。
summary_en: A structured review of JMM, synchronized, volatile, thread pools and AQS for backend interviews.
category: java
tags: [并发, JMM, 线程池, AQS, synchronized]
date: 2026-12-18
level: advanced
access: public
---

> 并发问题在面试里很少单纯考背诵，更多是在考你能不能把「现象 → 原理 → 代码 → 边界」串起来。本文按这条主线整理，便于逐条复述。

## 一、JMM 与 happens-before

Java 内存模型（JMM）规定了多线程读写共享变量时的可见性与有序性，是理解 `volatile`、`synchronized` 的前提。

### 三个核心概念

- **原子性**：一个或一组操作不会被线程调度打断。基本类型的单次读写是原子的，`long` / `double` 在 32 位虚拟机上不一定。
- **可见性**：一个线程修改共享变量后，其他线程能立刻看到。缓存不一致是主要原因。
- **有序性**：编译器与处理器可能重排指令，单线程语义不变，但多线程下会出问题。

| 概念 | 问题来源 | 常用手段 |
| --- | --- | --- |
| 原子性 | 线程切换导致操作被拆分 | `synchronized`、`Atomic` 系列、`Lock` |
| 可见性 | CPU 缓存与工作内存 | `volatile`、`synchronized`、`final` |
| 有序性 | 指令重排 | `volatile`（内存屏障）、`synchronized` |

### happens-before 规则

只要满足下面任意一条，前一个操作的结果对后一个操作可见：

1. 程序顺序规则：同一线程内，前面的代码先于后面的代码。
2. 监视器锁规则：解锁先于对同一把锁的加锁。
3. `volatile` 规则：写先于后续的读。
4. 线程启动规则：`Thread.start()` 先于线程内的任意操作。
5. 线程终止规则：线程内的所有操作先于其他线程检测到它终止。
6. 传递性：A 先于 B、B 先于 C，则 A 先于 C。

### 双重检查锁为什么要加 volatile

```java
public final class Singleton {

    private static volatile Singleton instance;

    private Singleton() {
    }

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    // 1. 分配内存 2. 初始化对象 3. 引用指向内存
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }
}
```

`new` 并不是原子的，2 和 3 可能被重排。若没有 `volatile`，其他线程可能拿到「引用已赋值但对象未初始化完成」的半成品实例。

## 二、synchronized 的实现原理

- 修饰实例方法：锁当前实例对象；修饰静态方法：锁 `Class` 对象；修饰代码块：锁括号里的对象。
- 字节码层面是 `monitorenter` / `monitorexit`，异常时会自动释放，因此不会因为异常导致死锁。
- 锁信息保存在对象头的 Mark Word 中，JDK 6 之后引入了锁升级：无锁 → 偏向锁 → 轻量级锁 → 重量级锁。
- 偏向锁在 JDK 15 之后默认关闭，回答时可以主动提一句，属于加分项。

### 与 ReentrantLock 的对比

| 维度 | synchronized | ReentrantLock |
| --- | --- | --- |
| 实现层级 | JVM 内置关键字 | JDK 层面的 AQS |
| 锁释放 | 自动释放 | 必须 `finally` 中 `unlock` |
| 公平性 | 非公平 | 可选公平 / 非公平 |
| 高级能力 | 无 | 可中断、可超时、多条件队列 |
| 适用场景 | 绝大多数同步场景 | 需要超时、中断、条件变量时 |

## 三、volatile 的两个语义

1. **保证可见性**：写操作后会立即刷回主内存，读操作会从主内存重新加载。
2. **禁止指令重排**：通过内存屏障（LoadLoad / StoreStore / LoadStore / StoreLoad）实现。

注意：`volatile` **不保证原子性**，`i++` 依然是「读-改-写」三步。需要原子性时使用 `AtomicInteger` 或加锁。

## 四、线程池的关键参数

```java
ThreadPoolExecutor executor = new ThreadPoolExecutor(
        4,                              // corePoolSize
        8,                              // maximumPoolSize
        60L, TimeUnit.SECONDS,          // keepAliveTime
        new ArrayBlockingQueue<>(200),   // workQueue
        new NamedThreadFactory("order"), // threadFactory
        new ThreadPoolExecutor.CallerRunsPolicy() // handler
);
```

任务提交后的处理顺序：核心线程 → 阻塞队列 → 非核心线程 → 拒绝策略。

四种拒绝策略：

| 策略 | 行为 | 使用场景 |
| --- | --- | --- |
| `AbortPolicy` | 抛出 `RejectedExecutionException` | 默认，需要感知失败 |
| `CallerRunsPolicy` | 由提交任务的线程自己执行 | 削峰、不希望丢任务 |
| `DiscardPolicy` | 静默丢弃 | 可容忍丢失的日志类任务 |
| `DiscardOldestPolicy` | 丢弃队列中最老的任务 | 只关心最新数据 |

### 为什么不推荐 Executors 工厂方法

- `newFixedThreadPool` / `newSingleThreadExecutor` 使用无界队列，任务堆积会 OOM。
- `newCachedThreadPool` 最大线程数是 `Integer.MAX_VALUE`，高并发下可能创建过多线程。

### 线程数怎么定

- CPU 密集型：`N + 1`，减少上下文切换。
- IO 密集型：`2N` 起步，更准确的方式是 `N × (1 + 等待时间 / 计算时间)`。
- 线上更推荐配合压测结果动态调整，并做好监控。

## 五、AQS 的核心设计

AQS（AbstractQueuedSynchronizer）用一个 `volatile int state` 表示同步状态，加上一个 CLH 双向队列保存等待线程。

- **独占模式**：`ReentrantLock`、`ReentrantReadWriteLock` 的写锁。
- **共享模式**：`Semaphore`、`CountDownLatch`、读锁。
- 获取失败时封装成 `Node` 入队，并 `LockSupport.park()` 阻塞；释放时唤醒后继节点。
- `ReentrantLock` 的非公平锁在 `tryAcquire` 中直接 CAS 抢锁，失败才排队；公平锁会先检查队列中是否有前驱。

### Condition 的作用

`Condition` 把等待队列按条件拆分，`await` / `signal` 等价于 `Object.wait` / `notify`，但一个锁可以挂多个条件队列，适合实现生产者-消费者中的「不满」与「不空」两个条件。

## 六、高频追问清单

| 追问 | 回答要点 |
| --- | --- |
| `synchronized` 锁的是什么？ | 对象头 Mark Word；方法锁的是实例或 Class |
| 锁升级是否可逆？ | 一般不可降级，只能升级 |
| `volatile` 能替代锁吗？ | 不能，缺少原子性 |
| 线程池队列满了怎么办？ | 先扩容到最大线程数，再走拒绝策略 |
| 如何避免死锁？ | 固定加锁顺序、超时释放、减少锁粒度 |
| `ThreadLocal` 会内存泄漏吗？ | 弱引用 key + 强引用 value，用完必须 `remove` |

## 小结

回答并发问题时的三段式：先说现象（可见性 / 原子性 / 有序性），再说底层机制（JMM、Mark Word、AQS state），最后补一句边界与线上经验（线程池参数、监控、`ThreadLocal` 清理）。
