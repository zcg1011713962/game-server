# Seven-Day Sign-In Tasks / 七天签到任务拆分

## Current Status / 当前状态

Technical Design complete / 技术设计已完成。

## Server Tasks / 服务端任务

- [x] Execute `db_activity_sign_in_record.sql`
- [x] Generate `DbActivitySignInRecord` persistence classes
- [ ] Developer manually compiles and confirms generated classes
- [ ] Add JSON DTO for activity configuration
- [ ] Add numeric enum validation
- [ ] Implement status query service
- [ ] Implement idempotent claim transaction
- [ ] Grant coins using existing asset service
- [ ] Add status endpoint
- [ ] Add claim endpoint
- [ ] Update API documentation

## Client Tasks / 客户端任务

- [ ] Create `SevenDaySignInPopup.prefab`
- [ ] Create reusable `DayItem`
- [ ] Add sign-in API client methods
- [ ] Bind `SignInItem` entry point
- [ ] Render server state
- [ ] Implement claim loading/success/failure states
- [ ] Refresh coin balance and activity red dot

## Integration Tasks / 联调任务

- [ ] Verify authentication
- [ ] Verify claim idempotency
- [ ] Verify restart persistence
- [ ] Verify disabled/expired activity
- [ ] Verify localization layout
- [ ] Human acceptance

## Rules / 规则

- Do not implement client business calculation for sign-in day.
- Server is the only authority for claim state and reward amount.
- Java/Maven compilation is manually confirmed by the developer.
