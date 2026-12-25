package com.study.wsm.client;

import com.study.wsm.client.model.RemoteSnapshot;

/**
 * OpenProject 底座数据访问接口。
 * 当前实现：HttpOpenProjectClient（真实 /api/v3）；后续接入其他底座可新增实现。
 */
public interface OpenProjectClient {

    /** 数据源标识：HTTP */
    String mode();

    /** 拉取全量快照（项目 / 工作项 / 工时 / 成员） */
    RemoteSnapshot fetchSnapshot();
}
