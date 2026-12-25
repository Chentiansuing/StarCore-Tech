# SMTP Server API Addon 1.1 Beta 1

前置库模组进入 Beta 阶段：生产级可靠传输与完整持久化队列。API `1.1` 修订号 `4`，**所有旧接口（含三参数 `send()`）100% 兼容**。

## 新增：`auth.SmtpAuth` EHLO 能力解析与 AUTH 协商
- 解析 EHLO 多行响应中的 `AUTH` / `STARTTLS` / `SIZE` / `PIPELINING`；STARTTLS 握手后按 RFC 3207 重新 EHLO
- `auto` 模式按服务器能力自动协商 **XOAUTH2 → PLAIN → LOGIN**，支持 `smtp.auth.mechanism` 手动指定，旧服务器无 AUTH 通告时回退 LOGIN
- 新增 `smtp.oauth2.token`（RFC 7628），PLAIN 凭证按 RFC 4616 编码；凭据绝不打印、不写日志

## 新增：`json.MiniJson` 严格 JSON 与原子落盘
- 替代 alpha 时代脆弱的 `indexOf('"')` 解析，正确处理转义引号、反斜杠、换行与控制字符
- 队列与历史完整保存 To/Cc/Bcc/HTML/优先级/附件（base64，带大小上限），重启后无损续发
- 临时文件 + `ATOMIC_MOVE` 原子写，断电不损坏队列；重复恢复自动按 ID 去重

## 修复与加固
- **FormSubmit 附件不再静默丢弃**：编码进 `_attachments` 并在正文列出清单，超限明确报错
- **FormSubmit 响应体校验**：HTTP 200 但 `{"success":false}` 不再被误判为发送成功
- **失败分类**：535/550/551/552/553 等永久 5xx 默认立即终止并回调，不浪费重试次数（可通过 `queue.retry.permanent.5xx=true` 覆盖）
- **队列控制**：新增 `SmtpApi.cancel(id)` 与 `SmtpApi.flush(timeoutMs)`
- **配置自检升级**：校验邮箱格式、AUTH 机制、OAuth2 token 与附件上限
- **GUI 升级**：AUTH 机制切换、重试次数/限速可调、一键自检、历史显示错误码与永久失败标记、取消待发

## 验证
- 58 项纯 Java 自测全过（`tools/selftest_b1.sh`，涵盖 EHLO 解析、AUTH 协商、MiniJson 严格转义、完整消息与附件跨重启恢复、去重、配置自检）
- `remapJar` 构建成功，jar 65,154 字节
- 与 StarCore Tech 1.3-alpha3 联动冒烟通过（前置加载与硬前置桥接正常）

## 兼容
Minecraft 1.20.1 / Fabric Loader 0.15.11+ / Fabric API / Java 17。
