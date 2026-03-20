# ClawLedger

语言：

- [English](README.md)
- 简体中文
- [Русский](README.ru-RU.md)

ClawLedger 是一套面向 OpenClaw 工作流的轻量账本与提醒后端。

当前 MVP 已包含：

- 用户登录
- 组织与账本
- 账户与分类
- 交易创建与查询
- 一次性提醒与循环提醒
- 通知通道
- 月报
- OpenClaw 内部接口
- 提醒调度与 outbox 领取

## 产品定位

ClawLedger 面向：

- 个人
- 家庭
- 小团队
- 需要和 OpenClaw 配合的自动化场景

它重点解决：

- 结构化账本数据
- 稳定提醒
- 审计可追踪
- 受控 API 调用
- Agent 与数据库之间的安全边界

## 技术栈

- Java 21
- Spring Boot 3.4
- PostgreSQL
- Redis
- Flyway

## 本地运行

启动基础设施：

```bash
sudo docker compose up -d
```

启动应用：

```bash
./mvnw spring-boot:run
```

健康检查：

```bash
curl http://localhost:18080/actuator/health
```

默认初始化账号：

- account: `admin`
- password: `ChangeMe123!`

## 测试

```bash
./mvnw test
```

## 烟测脚本

普通业务链路：

```bash
bash scripts/smoke_test.sh
```

OpenClaw 内部接口链路：

```bash
bash scripts/openclaw_internal_smoke.sh
```

## 社区

贡献说明：

- [English / 中文 / Русский](CONTRIBUTING.md)

项目目标：

- 建立多语种开源社区
- 保持生产级安全边界
- 通过 API 对接 OpenClaw，而不是让 Agent 直连数据库
- 把提醒与报表做稳
