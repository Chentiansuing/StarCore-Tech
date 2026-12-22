## SMTP Server API Addon 1.1-alpha3

> 前置库模组 · Alpha 阶段 · Minecraft 1.20.1 Fabric · API 版本 `1.1`（修订 `3`）

### ① SMTP 协议健壮性（修复「假成功」）

- 每一步会话命令都校验回复码：`220/250/334/235/354/221`；多行 `250-...` 回复完整读取到最后一行
- 服务器返回 4xx/5xx 时立即抛错并进入重试，不再被误判为发送成功
- 信封地址做 CRLF 注入检查，拒绝换行字符

### ② 批量 / 回调 / 状态追踪（新 API）

- `SmtpApi.sendBulk(List<MailMessage>, callback)`、`SmtpApi.sendBatch(template, varsList, callback)`：批量入队，仍受原有队列限速
- `SmtpApi.enqueue(msg, callback)`：终态回调（成功或重试耗尽各调用一次），不再需要轮询猜结果
- `SmtpApi.getStatus(id)` 查单封状态；`SmtpApi.getStats()` 返回 `[sent, failed, pending, retrying]`
- `SmtpApi.checkConfig()` 配置自检：模式未知 / SMTP 缺凭据 / 端口非法 / 收件人为空都会返回明确原因

### ③ 队列重启恢复与失败重试

- 队列持久化现在包含**正文、重试次数和记录 ID**（`config/smtp-queue.json`）；`queue.restore=true`（默认）时启动自动续发，不再是「重启后附件丢失、正文还在但无法恢复 ID」
- 历史记录同样保存正文，失败的邮件可通过 `SmtpApi.retryFailed()` 或历史 GUI 的「重试失败」按钮一键重新入队（每条只重试一次）
- GUI 历史页新增成功/失败/待发/重试中统计，配置页新增「批量测试(3封)」按钮与发送前自检

### ④ 模板安全

- `MailTemplate.replaceEscaped(text, vars)`：`{{key}}` 自动 HTML 转义（`& < > " '`），`{{{key}}}` 输出原文
- `MailTemplate.renderBatch(template, varsList)`：一次渲染多封个性化邮件，供批量发送使用

### 兼容与验证

- 旧接口 `SmtpApi.send(to, subject, body, callback)`、三参数 `send()`（StarCore Tech 反射桥接使用）、`1.1-alpha2` 的富邮件/模板/队列接口全部保留，API 版本仍为 `1.1`。
- 纯 Java 自测 `tools/selftest_a3.sh`（无需 Minecraft）：17 项检查全过，覆盖回复码解析、多行回复、HTML 转义、批量渲染、配置自检、队列 JSON 往返与 ID 恢复。
- Gradle `remapJar` 构建成功；jar 47,614 字节。

**硬前置关系不变**：StarCore Tech 仍把 `smtpserverapiaddon >=1.0.0` 列为硬依赖，缺库会直接崩溃拒绝启动。
