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

## 架构说明

```
请求 → 过滤器与拦截器 → 业务处理 → MySQL / Redis / Elasticsearch
```

- 访问风控：过滤器校验 IP 黑名单，Nacos 监听配置变化后在本地重建黑名单快照；Redis Lua 统计访问频次，超过阈值触发封禁。
- 登录与权限：Sa-Token 管理登录态，并按角色校验权限。
- 限流熔断：Sentinel 对接口做 QPS 限流、热点参数限流和熔断。
- 题目检索：查询 Elasticsearch。题目数据来自 MySQL，先分页全量同步，再按重叠时间窗口定时增量同步。
- 题库批量关联：自定义线程池配合 CompletableFuture 并行处理，每批在独立事务中提交。
- 热点缓存：JD HotKey 探测到热点题库后，缓存题库详情。

## 压测数据

测试环境：单台笔记本（锐龙 7 5800H，16 线程，16GB 内存），压测工具 JMeter 5.6.3，压测机与全部服务运行在同一台机器上，Elasticsearch 分配 1GB 堆内存。以下数据只说明同一环境下的相对差距，不代表生产环境容量。

| 场景 | 测试条件 | 结果 |
| --- | --- | --- |
| 题目检索（Elasticsearch） | 10 万道题目，关键词命中 1 万条，每页 10 条；200 个线程、5 秒内启动，预热 20 秒后统计 60 秒 | QPS 约 648，平均 295.73ms，P99 459ms，0 失败 |
| 题目列表（MySQL 模糊查询） | 同上 | QPS 约 38.8，平均 5029.7ms，P99 7158ms，0 失败 |
| 题库批量关联（并行提交） | 5 万道题目加入一个题库，每批 500 条，共三轮 | 4.16 秒、2.16 秒、1.76 秒 |
| 题库批量关联（逐批串行提交） | 同上，共三轮 | 11.38 秒、10.38 秒、9.94 秒 |

说明：

- MySQL 模糊查询的查询条件以通配符开头，无法使用索引；分页查询还会先执行一次统计总数的语句，所以每个请求相当于扫描两遍表。
- 每一轮批量关联结束后都核对了关联表的记录数，均为 5 万条。串行提交的结果来自一份增加了开关的代码副本，本仓库的代码只包含并行方式。
