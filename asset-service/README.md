# 统一金币资产服务

`asset-service` 是金币余额与流水的目标写入方。现有余额继续存放在 `db_user.gold`，迁移不重置余额。执行 `sql/db_asset_operation.sql` 后，MySQL 和 Redis 连接参数从 `common/src/main/resources/shared-storage.yml` 与大厅共用；另外配置 `ASSET_INTERNAL_KEY` 启动。默认仅监听 127.0.0.1；跨主机部署时仍需配置私有网络与服务间认证。不要经网关公开 `/internal/assets/**`。

接口：

- `GET /internal/assets/balance/{userId}`：返回当前金币余额。
- `POST /internal/assets/settle`：请求体 `{ "userId": 123, "bizType": 6, "bizId": "spin-123", "debit": 100, "credit": 250 }`。同一个业务键重复请求返回首次结算结果，参数不同返回 409。`debit` 可为 0 表示纯入账，`credit` 可为 0 表示纯扣款。两者不能同时为 0。
- 两个接口都必须带 `X-Internal-Key`。不要将密钥放在客户端。

`bizType` 数字：1 充值、2 提现、3 签到、4 邮件、5 商城、6 Royal Slots、7 注册初始金币。业务键必须稳定、全局唯一，例如订单 ID、签到记录 ID、邮件 ID、Spin ID。失败后使用原键重试，不生成新键。纯 Spin 在一次调用中同时提交投注与中奖；先检查投注余额，再写最终余额和流水。

## 迁移边界

大厅的注册、签到、邮件、商城金币发放和提现已改为本地资产任务，提交后调用本服务；失败时大厅定时重试。大厅还需先执行 `sql/db_hall_asset_task.sql`。提现只有扣币成功后才转入待审核。现有充值模块尚无入账逻辑，后续实现时必须接入资产服务。任何新业务不得直接更新 `db_user.gold`。

Royal Slots 的首次 Spin 实现应先持久化不可变结果和待结算状态，使用 Spin ID 调用资产服务，再把记录标记为已结算。调用超时用相同 Spin ID 查询或重试，不可生成新结果；前端只展示已结算 Spin。发布前需补接口联调、并发幂等、余额不足和故障恢复验证。

Java 编译按项目约定由维护者人工执行。
'