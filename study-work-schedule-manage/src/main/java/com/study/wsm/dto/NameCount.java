package com.study.wsm.dto;

/** 通用「名称 + 数量」聚合项，用于状态 / 阶段 / 类型分布 */
public record NameCount(String name, long count) {
}
