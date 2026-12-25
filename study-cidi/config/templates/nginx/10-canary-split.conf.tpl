# 由发布平台生成：{{PCT}}% 流量进入灰度槽，其余进入稳定槽
split_clients "${remote_addr}${http_user_agent}" $variant {
    {{PCT}}%    canary;
    *           stable;
}

map $variant $order_pool {
    canary  app_{{CANARY}};
    default app_{{STABLE}};
}
