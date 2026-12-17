# 大厅金币写入迁移

先执行 `sql/db_hall_asset_task.sql`，再配置大厅 `ASSET_SERVICE_URL` 和 `ASSET_INTERNAL_KEY`，与资产服务的 `ASSET_INTERNAL_KEY` 保持一致。启动顺序：资产服务，再大厅。两服务通过 `common/src/main/resources/shared-storage.yml` 读取相同的 MySQL 和 Redis 配置，但仅资产服务写 `db_user.gold`。不要将内部资产接口经网关开放给客户端。

大厅业务提交时写入 `db_hall_asset_task`。提交后立即调用资产服务，失败由每 5 秒运行的任务重试。资产流水中的 `(biz_type,biz_id)` 唯一键防止重试重复扣发。任务状态 0 待处理、1 已完成、2 永久失败。提现使用 6 待资产冻结状态，扣币成功才变为 1 待审核；余额不足时变为 5 失败。

注册初始金币从 0 通过资产任务入账，欢迎邮件仍是独立的可领取奖励。资产服务短暂不可用时，注册响应可能先显示 0，任务成功后余额更新。签到和邮件领取的业务记录先提交，金币可能延迟几秒到账；客户端应按业务状态显示处理中，并通过大厅余额刷新获取最新金额。商城金币发放也遵循此机制。

上线前对账：

```sql
SELECT status, COUNT(*) FROM db_hall_asset_task GROUP BY status;
SELECT t.id, t.biz_type, t.biz_id, t.user_id, t.debit, t.credit, t.last_error
FROM db_hall_asset_task t WHERE t.status <> 1 ORDER BY t.id;
SELECT t.id FROM db_hall_asset_task t LEFT JOIN db_asset_operation o
  ON o.biz_type = t.biz_type AND o.biz_id = t.biz_id
  WHERE t.status = 1 AND o.id IS NULL;
```

不得手动删除待处理任务。开发环境中若原有领取/提现记录已存在而没有资产流水，它们属于迁移前历史，不能自动重放，应先人工核对旧余额。

Java 编译由维护者人工执行。
