# Server Feature Task / 服务端功能任务

## Goal / 目标

## Module / 模块
- `common` / `gateway` / `hall`:

## API or Protocol / 接口或协议
- HTTP endpoint or command:
- Authentication requirement:

### Request
```json
{}
```

### Response
```json
{}
```

## Business Rules / 业务规则
1.

## Persistence / 持久化
- Tables:
- Generated model/mapper:
- Transaction requirement:

## Error Codes / 错误码

## Implementation Plan / 实现计划
1. Update contract.
2. Update request/response objects.
3. Implement service logic.
4. Update mapper/model only when schema requires it.

## Forbidden Changes / 禁止修改
- Do not put SQL in service classes.
- Do not modify generated files unless regeneration is impossible and the change is documented.
- Do not add credentials or secrets.

## Acceptance Criteria / 验收标准
- [ ]

## AI Change Report / AI 变更报告
- Changed files:
- SQL changes:
- Static checks:
- Manual build required: yes
- Known limitations:
