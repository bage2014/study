# 由发布平台生成：{{PCT}}% 流量进入灰度槽，其余进入稳定槽
# 使用 request_id 让每个请求独立随机；若要按用户粘性，可改为 "${remote_addr}${http_user_agent}"
split_clients "$request_id" $variant {
    {{PCT}}%    canary;
    *           stable;
}

map $variant $order_pool {
    canary  app_{{CANARY}};
    default app_{{STABLE}};
}
