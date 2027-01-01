# SMTP Server API Addon 1.1 Beta 2

前置库模组进入 Beta 2：RFC 5322 完整邮件头、SMTPUTF8 协商、优先级延迟队列与更精细的失败分类。API `1.1` 修订号 `5`，**所有旧接口（含三参数 `send()`）100% 兼容**。

## 新增：RFC 5322 完整邮件头与线程
- `MailMessage` 新增 `messageId()` / `inReplyTo()` / `references()` / `replyTo()` / `header(name, value)`
- SMTP 通道自动写入 `Date`（RFC 1123 UTC）、`Message-ID`、 `X-Mailer`、`Reply-To`、`In-Reply-To`、`References`，自定义头默认禁止覆盖核心头并做 CRLF 注入防护
- 新增头字段随持久化队列完整保存，重启续发不丢失

## 新增：SMTPUTF8 / 8BITMIME / DSN 能力解析
- `SmtpAuth.Capabilities` 解析 `SMTPUTF8`（RFC 6531）、`8BITMIME`（RFC 6152）、`DSN`（RFC 3461），保留 Beta 1 构造器兼容
- 服务器声明 SMTPUTF8 时 `MAIL FROM` 附带 `SMTPUTF8` 参数；未声明时明确拒绝非 ASCII 信封地址，不再发出协议损坏的邮件

## 新增：优先级队列与延迟投递
- `SmtpApi.enqueueDelayed(msg, delayMs)`、`SmtpApi.enqueuePriority(msg, priority)`、`SmtpApi.enqueueDelayed(msg, delayMs, callback, priority)`
- 队列按优先级降序 + 同优先级 FIFO 调度；延迟项不阻塞后续邮件；`priority` / `availableAt` 落盘并跨重启恢复

## 修复与加固
- **FormSubmit HTTP 4xx 永久失败**：404/403 等永久拒绝立即终止并回调失败，不再无谓重试；5xx 仍按指数退避重试
- **配置热重载**：`SmtpConfig.reload()` / `SmtpApi.reloadConfig()` 不清空队列
- **失败诊断**：`SmtpApi.getFailureBreakdown()` 按错误标签统计历史失败分布（不含凭据）
- **自检增强**：校验 `formsubmit.endpoint` 协议、邮箱语法（含 `smtp.user`）、超时/限速/重试边界
- **GUI 升级**：新增「重新载入磁盘配置」按钮

## 验证
- 58 项 Beta 1 回归自测 + 52 项 Beta 2 自测全过（`tools/selftest_b2.sh`）
- `remapJar` 构建成功，Jar-In-Jar 可被 StarCore Tech 内嵌开箱即用
