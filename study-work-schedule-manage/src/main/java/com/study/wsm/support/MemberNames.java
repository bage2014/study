package com.study.wsm.support;

import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 成员名字符串拆分：兼容中英文逗号、顿号、分号、斜杠、空白 */
public final class MemberNames {

    private MemberNames() {
    }

    public static List<String> split(String raw) {
        Set<String> names = new LinkedHashSet<>();
        if (!StringUtils.hasText(raw)) {
            return new ArrayList<>(names);
        }
        for (String part : raw.split("[,，、;；/\\s]+")) {
            String name = part.trim();
            if (StringUtils.hasText(name)) {
                names.add(name);
            }
        }
        return new ArrayList<>(names);
    }
}
