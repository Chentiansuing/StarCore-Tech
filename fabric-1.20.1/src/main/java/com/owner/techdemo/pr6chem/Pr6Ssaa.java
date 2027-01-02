package com.owner.techdemo.pr6chem;

import com.owner.smtpapi.MailMessage;
import com.owner.smtpapi.SendRecord;
import com.owner.smtpapi.SmtpApi;
import com.owner.techdemo.BuildInfo;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/**
 * 1.3 Prerelease 6 — SSAA（SMTP Server API Addon 1.1-beta2）深度集成。
 * 使用真实 SSAA API：RFC 5322 头、HTML 正文、CSV 附件、优先级/延迟队列、
 * 配置自检、失败分布统计、历史与重试。
 */
public final class Pr6Ssaa {

    /** 构造带 CSV 附件与 HTML 正文的工业报表邮件（RFC 5322 合规）。 */
    public static MailMessage reportMail(String subject, String title, String csv, String html,
                                         int priority, String recipient) {
        String id = "<sct-" + Long.toUnsignedString(System.nanoTime()) + "@starcoretech.local>";
        MailMessage m = new MailMessage()
                .subject(subject)
                .body(title + "\n" + csv)
                .htmlBody(html == null || html.isBlank() ? "<h2>" + title + "</h2><pre>" + csv + "</pre>" : html)
                .priority(priority)
                .messageId(id)
                .header("X-SCT-Module", "WCCE Prerelease 6")
                .header("X-SCT-Version", BuildInfo.VERSION);
        if (recipient != null && !recipient.isBlank()) m.to(recipient.trim());
        if (csv != null && !csv.isBlank()) {
            m.attach(new MailMessage.Attachment(
                    "sct_report.csv", csv.getBytes(StandardCharsets.UTF_8), "text/csv; charset=utf-8"));
        }
        return m.withDefaultRecipient();
    }

    /** 高优先级设备报警邮件（走 SSAA 优先级队列）。 */
    public static SendRecord sendAlert(String device, String metric, String recipient) {
        String csv = "device,metric,timestamp\n\"" + safe(device) + "\",\"" + safe(metric)
                + "\"," + System.currentTimeMillis() + "\n";
        String html = "<h2>StarCore Comprehensive 设备报警</h2><p>设备：" + safe(device)
                + "</p><p>实时 SI 指标：" + safe(metric) + "</p>";
        return SmtpApi.enqueuePriority(
                reportMail("[SCT 报警] " + device, "工业设备异常报警", csv, html, 2, recipient), 2);
    }

    /** 低优先级延迟日报（走 SSAA 延迟队列，不阻塞实时报警）。 */
    public static SendRecord sendDelayedReport(String title, String csv, long delayMs, String recipient) {
        String html = "<h2>" + safe(title) + "</h2><pre>" + safe(csv) + "</pre>";
        return SmtpApi.enqueueDelayed(
                reportMail("[SCT 报表] " + title, title, csv, html, -1, recipient), delayMs, null, -1);
    }

    /** 即时打印报表邮件（工业打印机 / 批量报表机）。 */
    public static SendRecord sendReport(String title, String csv, String recipient) {
        String html = "<h2>" + safe(title) + "</h2><pre>" + safe(csv) + "</pre>";
        return SmtpApi.enqueue(reportMail("[SCT 报表] " + title, title, csv, html, 0, recipient));
    }

    /** 待办清单到期提醒邮件。 */
    public static SendRecord sendTodoReminder(List<Pr6Todo.Task> due, String recipient) {
        StringBuilder sb = new StringBuilder("id,due_epoch,text\n");
        for (Pr6Todo.Task t : due) {
            sb.append(t.id).append(',').append(t.dueEpochSec).append(",\"")
                    .append(t.text.replace("\"", "'")).append("\"\n");
        }
        String html = "<h2>StarCore Comprehensive 待办到期提醒</h2><p>共 " + due.size()
                + " 项任务到期或即将到期。</p><pre>" + safe(sb.toString()) + "</pre>";
        return SmtpApi.enqueuePriority(
                reportMail("[SCT 待办] " + due.size() + " 项到期", "待办到期提醒",
                        sb.toString(), html, 1, recipient), 1);
    }

    /** 化学系统校核报告邮件。 */
    public static SendRecord sendChemistryReport(String recipient) {
        String[] lines = ChemMechanics.report();
        String[] bal = ChemReactions.balanceReport();
        StringBuilder csv = new StringBuilder("section,detail\n");
        for (String s : lines) csv.append("physics,\"").append(plain(s).replace("\"", "'")).append("\"\n");
        for (String s : bal) csv.append("balance,\"").append(plain(s).replace("\"", "'")).append("\"\n");
        return sendReport("Prerelease 6 化学与元素周期表校核", csv.toString(), recipient);
    }

    public static String checkConfig() {
        String err = SmtpApi.checkConfig();
        return err == null ? "§aSSAA 配置正常" : "§eSSAA 配置提示: " + err;
    }

    public static String[] statsLines() {
        int[] s = SmtpApi.getStats();
        return new String[]{
                String.format(Locale.ROOT, "§b=== SSAA 队列状态 ==="),
                "§f模式 §e" + SmtpApi.getMode() + " §7| 默认收件人 §f" + SmtpApi.getRecipient(),
                "§f成功 §a" + s[0] + " §7| 失败 §c" + s[1] + " §7| 待发 §e" + s[2]
                        + " §7| 重试中 §e" + s[3] + " §7| 当前队列 §f" + SmtpApi.getPending().size(),
                "§f失败分布 §7" + SmtpApi.getFailureBreakdown()
        };
    }

    public static String[] historyLines(int limit) {
        List<SendRecord> hist = SmtpApi.getHistory();
        int n = Math.min(limit, hist.size());
        String[] out = new String[n + 1];
        out[0] = "§b=== SSAA 发送历史（最近 " + n + " / 共 " + hist.size() + "）===";
        for (int i = 0; i < n; i++) {
            SendRecord r = hist.get(hist.size() - 1 - i);
            out[i + 1] = "§f" + r.id.substring(0, Math.min(8, r.id.length()))
                    + " §7| " + r.status + " §7| " + r.subject;
        }
        return out;
    }

    public static String plain(String s) {
        return s == null ? "" : s.replaceAll("§.", "").replace("⁻¹", "-1").replace("·", "*");
    }

    private static String safe(String s) { return plain(s).replace("<", "&lt;").replace(">", "&gt;"); }

    private Pr6Ssaa() {}
}
