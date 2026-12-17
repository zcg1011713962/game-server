# AI Engineering Guide / AI 工程指南

本文档体系采用 **中文说明 + English technical terms**。

## Language Policy / 语言规范

- 架构说明、接口规格、数据库说明使用中文。
- Java 类名、方法名、变量名、模块名使用英文。
- API path、JSON field、table/column name 保持英文原样。
- 技术概念保留英文，例如 `Spring Service`、`MyBatis Mapper`、`Gateway`、`Transaction`。
- 服务端异常消息和日志统一使用英文。
- Java/Maven 项目由开发者人工编译确认，AI 不自动执行 Maven build。

## Document Format / 文档格式

首次出现的概念使用“中文名称（English Term）”，后续使用 English Term。

## Complete AI R&D Flow / 完整 AI 研发流程

服务端工作从第 01 步开始，必须经过 PRD、API 契约、数据库设计和任务拆分后再编码。Java/Maven 编译由开发者人工确认。
