# Game Server Context

## Project
- Build: Maven multi-module
- Modules: `common`, `gateway`, `hall`, `royal-slots`
- Configuration: module `src/main/resources/application.yml`
- SQL: `sql/`

## Rules
- Keep module boundaries explicit: shared code belongs in `common`; routing belongs in `gateway`; lobby business logic belongs in `hall`; Royal Slots logic belongs in `royal-slots`.
- Use generated MyBatis models/mappers instead of SQL strings in service classes.
- For every MySQL `AUTO_INCREMENT` primary key, annotate the Model field with `@TableId(type = IdType.AUTO)`; otherwise MyBatis-Plus may generate a Snowflake ID.
- Use English identifiers and error messages.
- Never commit credentials or production secrets.
- Preserve UTF-8 without BOM unless an existing file explicitly requires otherwise.

## Validation
- Build confirmation is manual; AI must not invoke Maven automatically.
- Check mapper/model consistency and SQL migration syntax.

## Module Map / 模块地图

- `common`: shared configuration, context, result objects and cross-module utilities.
- `gateway`: Netty server, client connections, sessions and message forwarding.
- `hall`: login, lobby, shop, payment, mail, banner and game configuration business logic.
- `royal-slots`: independent Royal Slots HTTP, game math and spin persistence.
- `sql`: database schema and migration scripts.

## HTTP Request Flow / HTTP 请求链路

`client -> hall controller -> service -> generated MyBatis service/mapper -> database`

Controllers are under `hall/src/main/java/game/hall/web`; business services are under `game/hall/service`; generated persistence code is under `game/hall/mybatis`.

## Gateway Flow / Gateway 链路

`client websocket -> gateway Netty server -> session/authentication -> command routing`

Gateway must not contain hall persistence or business rules.

## Configuration and Data / 配置与数据

- Module configuration is under each module's `src/main/resources/application.yml`.
- MyBatis configuration is in `hall/config/MyBatisConfig.java`.
- Redis configuration is module-owned; shared Redis beans must not be duplicated across modules.
- Database changes belong in `sql/` and must be reflected in generated model/mapper files.
