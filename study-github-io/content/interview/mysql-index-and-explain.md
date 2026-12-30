---
title: MySQL 索引原理与执行计划分析
title_en: MySQL Indexing and EXPLAIN
summary: B+ 树结构、聚簇索引与二级索引、最左前缀原则、回表与覆盖索引，配一份 EXPLAIN 结果的逐列解读。
summary_en: B+ tree structure, clustered and secondary indexes, leftmost prefix rule, and reading EXPLAIN output column by column.
category: database
tags: [MySQL, 索引, EXPLAIN, 优化]
date: 2026-12-08
level: basic
access: public
---

## 一、为什么是 B+ 树

MySQL 的 InnoDB 使用 B+ 树作为索引结构，原因可以归纳为三点：

1. **矮胖**：非叶子节点只存键值，一页 16KB 能放更多索引项，三层即可支撑千万级数据。
2. **顺序访问友好**：叶子节点通过双向链表相连，范围查询与排序效率高。
3. **查询稳定**：所有数据都在叶子节点，任何一次查找都走相同的层数。

作为对比，B 树每个节点都存数据，单节点能放的键更少，树更高；哈希索引只支持等值查询，不支持范围与排序。

## 二、聚簇索引与二级索引

- **聚簇索引**：主键索引，叶子节点存放整行数据，一张表只有一个。
- **二级索引**：叶子节点存放索引列 + 主键值，查询非索引列时需要**回表**。
- 没有主键时，InnoDB 会选唯一非空索引，再没有就生成隐藏的 `row_id`。

### 回表与覆盖索引

```sql
-- 需要回表：idx_name 只能定位主键，还要回聚簇索引取 age
SELECT age FROM users WHERE name = 'Tom';

-- 覆盖索引：索引中已包含所有需要的列
SELECT name, id FROM users WHERE name = 'Tom';
```

把高频查询的列放进联合索引，让查询变成覆盖索引，是最常见的优化手段之一。

## 三、最左前缀与索引下推

联合索引 `idx_abc (a, b, c)` 能命中的条件组合：

| 查询条件 | 是否走索引 |
| --- | --- |
| `a` | 是 |
| `a, b` | 是 |
| `a, b, c` | 是 |
| `b, c` | 否 |
| `a, c` | 只用到 `a` |

当范围查询出现在中间列时（如 `a = 1 AND b > 2 AND c = 3`），`c` 无法继续用于索引查找，但 MySQL 5.6 之后可以通过**索引条件下推（ICP）**在存储引擎层过滤，减少回表次数。

## 四、EXPLAIN 逐列解读

```sql
EXPLAIN SELECT id, name
FROM users
WHERE city = 'Hangzhou' AND age > 25
ORDER BY created_at DESC
LIMIT 20;
```

| 列 | 关注点 |
| --- | --- |
| `type` | 访问类型，优先级：`system > const > eq_ref > ref > range > index > ALL`，出现 `ALL` 需要警惕 |
| `key` | 实际使用的索引，为 `NULL` 说明没走索引 |
| `key_len` | 索引使用长度，可判断联合索引用到了几列 |
| `rows` | 预估扫描行数，越小越好 |
| `filtered` | 存储引擎返回后剩余比例，配合 `rows` 估算真实扫描量 |
| `Extra` | `Using index` 覆盖索引；`Using filesort` 需要额外排序；`Using temporary` 使用了临时表 |

`Using index` 是好消息，`Using filesort` 与 `Using temporary` 通常需要优化。

## 五、索引失效的常见原因

1. 在索引列上做函数运算或表达式计算，例如 `WHERE DATE(created_at) = '2026-01-01'`。
2. 隐式类型转换，字符串列用数字比较会退化为全表扫描。
3. 前导模糊匹配 `LIKE '%abc'`。
4. `OR` 连接的列中存在无索引列。
5. 联合索引不满足最左前缀。
6. 优化器估算走索引更慢（如区分度极低的列），主动放弃索引。

## 六、实践建议

- 单表索引数量控制在 5 个以内，写多读少的表尤其要克制。
- 区分度低的列（性别、状态）不适合单独建索引，可以放在联合索引后置位。
- 分页深翻页用「延迟关联」或「游标分页」：

```sql
-- 延迟关联：先取主键，再回表
SELECT u.*
FROM users u
JOIN (SELECT id FROM users ORDER BY created_at DESC LIMIT 100000, 20) t ON u.id = t.id;
```

## 小结

索引问题先看执行计划，再看数据分布。回答时给出「现象 → 原因 → 验证方式 → 改造方案」四步，比单纯背诵失效场景更有说服力。
