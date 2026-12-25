# 由发布平台生成：两个槽的上游，靠 Docker 内置 DNS 解析
resolver 127.0.0.11 valid=10s ipv6=off;

upstream app_blue {
    zone app_blue 64k;
    server app-blue:8080 resolve;
    keepalive 32;
}

upstream app_green {
    zone app_green 64k;
    server app-green:8080 resolve;
    keepalive 32;
}
