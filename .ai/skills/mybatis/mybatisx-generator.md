# MyBatisX Generator Standard / MyBatisX 自动生成规范

## Purpose / 目的

统一使用 MyBatisX-Generator 生成数据库 Model、Mapper、Service，避免手写基础持久化代码。

## Database Rules / 数据库规则

- 表名使用 `db_` 前缀。
- 主键字段统一为 `id`，类型优先使用 `BIGINT`。
- 时间字段统一使用 `created_at`、`updated_at`。
- 字段必须填写中文 `COMMENT`。
- 业务类型字段使用数字枚举，不使用文字状态。
- JSON 配置字段统一使用 `config_json`。

## Generator Settings / 生成器配置

### Data Source / 数据源

- Database: MySQL
- Schema: 当前项目业务数据库
- Table: 选择需要生成的 `db_*` 表

### Package / 包路径

```text
Base package: game.hall
Domain: game.hall.mybatis.domain
Mapper: game.hall.mybatis.mapper
Service: game.hall.mybatis.service
Service Impl: game.hall.mybatis.service.impl
```

### Naming / 命名

| Database | Java |
|---|---|
| `db_activity_config` | `DbActivityConfig` |
| `activity_id` | `activityId` |
| `config_json` | `configJson` |
| `created_at` | `createdAt` |
| `updated_at` | `updatedAt` |

### Output Rules / 输出规则

- 允许生成 Model、Mapper、Service、ServiceImpl。
- 不生成 Controller，Controller 由业务开发手写。
- 不生成业务逻辑。
- 不覆盖已有的手写扩展文件，覆盖前必须确认。
- 生成后检查 package、表名和字段类型。

## Post-Generation Checklist / 生成后检查

- [ ] Model 字段与数据库字段一致。
- [ ] 数据库主键为 `AUTO_INCREMENT` 时，Model 的 `id` 必须显式使用 `@TableId(type = IdType.AUTO)`，并导入 `TableId`、`IdType`；不能依赖 MyBatis-Plus 默认 `ASSIGN_ID`（雪花 ID）。
- [ ] JSON 字段使用项目统一 JSON 转换方式。
- [ ] Mapper XML 或注解没有指向旧表名。
- [ ] Service 只提供基础 CRUD，不混入活动业务规则。
- [ ] 业务 Service 通过生成的 Service/Mapper 访问数据库。
- [ ] 手动编译确认由开发者执行。

## Example / 示例

表：`db_activity_config`

生成：

```text
DbActivityConfig.java
DbActivityConfigMapper.java
DbActivityConfigService.java
DbActivityConfigServiceImpl.java
```

业务代码中只依赖：

```java
DbActivityConfigService
```

不要在业务 Service 中直接拼接 SQL。
