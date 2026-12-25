package com.study.wsm.client.model;

import java.util.List;

/**
 * 一次同步所需的全量数据快照，隔离底座 API 与薄层内部模型。
 */
public record RemoteSnapshot(
        List<RemoteProject> projects,
        List<RemoteWorkPackage> workPackages,
        List<RemoteTimeEntry> timeEntries,
        List<RemoteMember> members) {
}
