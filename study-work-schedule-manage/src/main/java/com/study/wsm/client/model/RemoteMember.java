package com.study.wsm.client.model;

/** 远端成员（含每周可用工时，负载率分母） */
public record RemoteMember(
        String name,
        String role,
        String email,
        Double weeklyCapacityHours) {
}
