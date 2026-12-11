# 在线面试刷题平台（后端）

基于 Spring Boot 的在线面试刷题平台后端服务，提供用户登录鉴权、题目与题库管理、题目检索、热点缓存和访问风控等能力。

作者：[MingYWang1234](https://github.com/MingYWang1234)

## 技术栈

- Spring Boot 2.7、Spring MVC、MyBatis-Plus、Druid
- MySQL、Redis（Redisson）、Elasticsearch
- Sa-Token（登录与权限校验）、Sentinel（限流熔断）、Nacos（配置中心）
- JD HotKey（热点探测）、Knife4j（接口文档）、FreeMarker（代码生成器）

## 功能模块

- 用户：注册、登录、多端登录态管理与角色权限校验
- 题目与题库：题目、题库、题库题目关联的增删改查与批量操作
- 题目检索：Elasticsearch 多字段检索与多标签过滤，全量同步加定时增量同步
- 热点缓存：JD HotKey 探测热点题库并缓存详情
- 访问风控：Nacos 动态更新 IP 黑名单，布隆过滤器初筛，Redis Lua 统计访问频次
- 限流熔断：接口 QPS 限流、热点参数限流、慢调用与异常比例熔断
- 代码生成器：按模板生成 Controller、Service、DTO、VO

## 快速开始

1. 执行 `sql/create_table.sql` 初始化库表。
2. 启动 MySQL、Redis、Elasticsearch、Nacos、etcd。
3. 按本机环境修改 `src/main/resources/application.yml` 中的连接信息。
4. 运行 `MainApplication`，启动后访问 `http://localhost:8101/api/doc.html` 查看接口文档。
