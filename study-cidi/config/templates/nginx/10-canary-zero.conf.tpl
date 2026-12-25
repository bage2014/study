# 由发布平台生成：100% 流量进入稳定槽
map $host $order_pool {
    default app_{{STABLE}};
}
