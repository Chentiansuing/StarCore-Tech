(function () {
  "use strict";

  // 命令节点来自 1.3-beta2 源码中 StarCoreMainCommands.add(literal(...)) 的真实注册
  var COMMANDS = [
    ["starcoremain", "核心", "唯一命令总入口（help/list/search/stats/version/modules）"],
    ["starcore", "核心", "模组信息与版本"],
    ["github", "核心", "项目地址"],
    ["space", "航天", "轨道力学 / 火箭 / 卫星 / 配方"],
    ["deepspace", "深空", "霍曼转移 / D-T 聚变 / 光行时 / 探测器"],
    ["semiconductor", "半导体", "EUV 光刻 / 泊松良率 / 芯片功耗 / 液冷 / Amdahl 集群"],
    ["beta1", "闭环", "MES/OEE / OHT / AGV / CNC / M-M-c 排队 / 余热回收"],
    ["beta2", "孪生", "威布尔 / 振动频谱 / 卡尔曼 / PID / EOQ / SPC / OPC UA"],
    ["2.0-proto4", "场物理", "固定绳 / 螺丝 / 抗震 / 插口线缆 / 重力与磁场 / StarCore Comprehensive 定名"],
    ["2.0-proto3", "结构与光追", "22 承重构件 / 结构力学有限元 / labPBR / CPU 软件光追"],
    ["2.0-proto2", "实体铁路", "可驾驶实体机车 / 挂接货厢 / 轨道图寻路 / 多方块结构引擎"],
    ["2.0-proto1", "重载运输", "柴油/电力机车 / 矿用自卸车 / 重轨道岔信号 / 调度塔"],
    ["1.3", "正式版", "拉闸器 / 36 交互开关 / 1437 个 3D 图标 / 关于模组页"],
    ["prerelease6", "化学与 SSAA", "118 元素周期表 / 粗盐精制 / 矿石筛网 / 打印机 / 待办 / EULA 2"],
    ["prerelease5", "化工与电力", "反应釜 / 精馏 / 立体库 / AGV / 并网发电 / 64x64 高清纹理"],
    ["prerelease4", "影像与绿石", "实景相片 / 光盘刻录 / 公式计算器 / 7 态运行状态 / 14 矿石 / 绿石增强"],
    ["prerelease3", "机械", "滑索 / 两种滑轮 / 电梯系列 / 粉碎轮 / 压制器 / 猫眼与声学门禁"],
    ["prerelease2", "产线", "矿山采选 / 高炉轧制 / 32x32 高清工业纹理 / 出货结算"],
    ["prerelease1", "引导", "自有 EULA / 游戏内教程 / 彻底移除 Ponder"],
    ["beta4", "传动", "动力/热力 SI 单位 / 齿轮 / 带链 / 飞轮 / 蒸汽轮机 / 机壳装饰"],
    ["tech", "科技", "24 项独有科技树与解锁"],
    ["units", "计量", "SI/IEC 单位与实时读数"],
    ["mains", "电网", "市电回路状态 / 节点 / 复位"],
    ["fluid", "流体", "流体与蒸汽管网状态"],
    ["thermal", "热工", "热网温度场与 kJ 求解"],
    ["econ", "经济", "账户 / 行情 / 交易 / 国库"],
    ["factory", "工厂", "四网联调 / 库存 / 订单"],
    ["a3", "工业", "装配配方与载具信息"],
    ["alpha4", "航天", "Alpha 4 航天系统信息"],
    ["os", "计算", "VirtualOS / 虚拟文件系统"],
    ["plc", "控制", "PLC 虚拟机"],
    ["control", "监控", "中央控制台"],
    ["compute", "计算", "计算机/处理器状态"],
    ["network", "网络", "网络存储与节点管理"],
    ["greenstone", "材料", "绿石系列能源与自动化"],
    ["grid", "能源", "智能电网状态"],
    ["fusion", "能源", "聚变能源与粒子物理"],
    ["quantum", "能源", "量子存储与物质压缩"],
    ["quantum13", "能源", "1.3 量子计算系统"],
    ["steam", "能源", "蒸汽动力闭环"],
    ["frontier", "工业", "多方块冶炼厂 / 科技树 / 采矿"],
    ["dyn", "工业", "动态机械：传送带/能量管道/旋转轴"],
    ["spd", "工业", "高速马达与传动链"],
    ["chemistry", "化工", "化学/生态肥料系统"],
    ["logistics", "物流", "智能物流仓储"],
    ["logi", "物流", "智能物流仓储"],
    ["ctl", "监控", "全系统汇总监控"],
    ["farm", "农业", "智能农场管理"],
    ["eco", "生态", "生态与气候系统"],
    ["radar", "探测", "雷达扫描"],
    ["redstone", "红石", "红石逻辑与随机器"],
    ["nano", "科技", "纳米科技与分子制造"],
    ["ai", "智能", "AI 核心与机器人"],
    ["corp", "公司", "公司系统"],
    ["dev", "开发", "开发者诊断 API"],
    ["demo", "演示", "智能制造 Demo"],
    ["beta", "测试", "Beta 测试工具"],
    ["beta2", "测试", "Beta 2 测试工具"],
    ["beta3", "测试", "Beta 3 测试工具"],
    ["alpha1x", "历史", "Alpha 1x 模块"],
    ["b110", "历史", "build 110 模块"],
    ["p13", "历史", "Pre-Alpha 13 模块"],
    ["prealpha1", "历史", "Pre-Alpha 1 电脑系统"],
    ["wep", "历史", "早期武器/实验模块"]
  ];

  var listEl = document.getElementById("cmdList");
  var filterEl = document.getElementById("cmdFilter");

  function render(filter) {
    var q = (filter || "").trim().toLowerCase();
    var rows = COMMANDS.filter(function (c) {
      return !q || c[0].indexOf(q) >= 0 || c[1].toLowerCase().indexOf(q) >= 0 || c[2].toLowerCase().indexOf(q) >= 0;
    });
    listEl.innerHTML = "";
    if (!rows.length) {
      listEl.innerHTML = '<div class="cmd-row"><small>没有匹配的命令</small></div>';
      return;
    }
    rows.forEach(function (c) {
      var row = document.createElement("div");
      row.className = "cmd-row";
      var code = document.createElement("code");
      code.textContent = "/starcoremain " + c[0];
      var small = document.createElement("small");
      small.textContent = c[1] + " · " + c[2];
      row.appendChild(code);
      row.appendChild(small);
      listEl.appendChild(row);
    });
  }
  render("");
  if (filterEl) filterEl.addEventListener("input", function () { render(filterEl.value); });

  // Modrinth 公开状态探测：只读公开 API，不提交任何审核催办请求
  var projects = [
    { el: "mr-sct", slug: "starcore-technology" },
    { el: "mr-ssaa", slug: "smtp-server-api-addon" }
  ];
  function setStatus(id, text, cls) {
    var node = document.querySelector("#" + id + " .mr-state");
    if (!node) return;
    node.textContent = text;
    node.className = "mr-state " + (cls || "");
  }
  var now = new Date();
  var timeEl = document.getElementById("mr-time");
  if (timeEl) timeEl.textContent = now.toLocaleString("zh-CN");

  projects.forEach(function (p) {
    fetch("https://api.modrinth.com/v2/project/" + encodeURIComponent(p.slug), {
      method: "GET"
    }).then(function (resp) {
      if (resp.status === 200) return resp.json().then(function (d) {
        setStatus(p.el, "已通过审核 · " + (d.status || "published"), "ok");
      });
      if (resp.status === 404) {
        setStatus(p.el, "审核中 · 未公开", "pending");
      } else {
        setStatus(p.el, "状态 " + resp.status, "fail");
      }
    }).catch(function () {
      setStatus(p.el, "未能查询", "fail");
    });
  });

  // ===== WorkBuddy 云服务接入（真实云端数据库） =====
  // 来自当前应用的 publicConfig：endpoint / oauthRelayBaseUrl / publishableKey
  var publicConfig = {
    endpoint: "https://starcore-tech.app.workbuddy.host",
    oauthRelayBaseUrl: "https://www.workbuddy.cn/v2/as/genie-baas/oauth",
    publishableKey: "wbpk_z80TTAq0oJ5hrJG7sEBavc_gOJrn3qWno9z0HXzpwNkmmYvmTisiD3h"
  };
  var cloud = null;
  if (window.WorkBuddyCloud && typeof window.WorkBuddyCloud.createWorkBuddyCloud === "function") {
    cloud = window.WorkBuddyCloud.createWorkBuddyCloud({
      endpoint: publicConfig.endpoint,
      oauthRelayBaseUrl: publicConfig.oauthRelayBaseUrl,
      publishableKey: publicConfig.publishableKey
    });
  }

  function cloudError(err) {
    var code = err && (err.code || (err.error && err.error.code));
    var msg = err && (err.message || (err.error && err.error.message)) || "未知错误";
    if (code === "42501") return "云端权限不足，请稍后重试";
    if (code === "42P01") return "云端数据表尚未就绪";
    if (code === "23505") return "记录已存在";
    if (/quota|limit|额度|配额/i.test(msg)) return "云端额度不足，请稍后再试";
    return "云端连接失败：" + msg;
  }
  function setCloudState(id, text, cls) {
    var el = document.getElementById(id);
    if (!el) return;
    el.textContent = text;
    el.className = "mr-state " + (cls || "");
  }

  function loadStats() {
    if (!cloud) {
      setCloudState("cloud-state", "云服务未加载", "fail");
      return;
    }
    setCloudState("cloud-state", "同步中…", "pending");
    var all = cloud.database.from("download_events").select("*", { count: "exact", head: true });
    var sct = cloud.database.from("download_events").select("*", { count: "exact", head: true }).eq("artifact", "sct-main");
    var ssaa = cloud.database.from("download_events").select("*", { count: "exact", head: true }).eq("artifact", "ssaa-prereq");
    Promise.all([all, sct, ssaa]).then(function (rs) {
      for (var i = 0; i < rs.length; i++) {
        if (rs[i] && rs[i].error) throw rs[i].error;
      }
      document.getElementById("dl-total").textContent = rs[0].count || 0;
      document.getElementById("dl-sct").textContent = rs[1].count || 0;
      document.getElementById("dl-ssaa").textContent = rs[2].count || 0;
      setCloudState("cloud-state", "云端实时", "ok");
    }).catch(function (err) {
      setCloudState("cloud-state", cloudError(err), "fail");
    });
  }

  function recordDownload(artifact, version) {
    if (!cloud) return;
    cloud.database.from("download_events").insert({
      artifact: artifact,
      version: version,
      channel: "website"
    }).then(function (res) {
      if (res && res.error) setCloudState("cloud-state", cloudError(res.error), "fail");
      else loadStats();
    }).catch(function (err) {
      setCloudState("cloud-state", cloudError(err), "fail");
    });
  }

  document.querySelectorAll("[data-cloud-download]").forEach(function (a) {
    a.addEventListener("click", function () {
      recordDownload(a.getAttribute("data-cloud-download"), a.getAttribute("data-cloud-version") || "unknown");
    });
  });

  function escapeHtml(s) {
    return String(s || "").replace(/[&<>"']/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
    });
  }
  function loadFeedback() {
    if (!cloud) {
      setCloudState("fb-state", "云服务未加载", "fail");
      return;
    }
    cloud.database.from("site_feedback").select("author, contact, message, created_at")
      .order("created_at", { ascending: false }).limit(20).then(function (res) {
        if (res.error) throw res.error;
        var box = document.getElementById("fb-list");
        box.innerHTML = "";
        var rows = res.data || [];
        if (!rows.length) {
          box.innerHTML = '<div class="fb-empty">还没有留言，来做第一个吧～</div>';
        } else {
          rows.forEach(function (r) {
            var item = document.createElement("div");
            item.className = "fb-item";
            var t = r.created_at ? new Date(r.created_at).toLocaleString("zh-CN") : "";
            var contact = r.contact ? " · " + escapeHtml(r.contact) : "";
            item.innerHTML = '<div class="fb-meta"><b>' + escapeHtml(r.author) + '</b><small>' + escapeHtml(t) + contact + '</small></div><p>' + escapeHtml(r.message) + '</p>';
            box.appendChild(item);
          });
        }
        setCloudState("fb-state", "云端实时", "ok");
      }).catch(function (err) {
        setCloudState("fb-state", cloudError(err), "fail");
      });
  }

  var fbForm = document.getElementById("fb-form");
  if (fbForm) fbForm.addEventListener("submit", function (e) {
    e.preventDefault();
    if (!cloud) {
      setCloudState("fb-state", "云服务未加载", "fail");
      return;
    }
    var author = document.getElementById("fb-author").value.trim();
    var contact = document.getElementById("fb-contact").value.trim();
    var message = document.getElementById("fb-message").value.trim();
    if (!author || !message) return;
    setCloudState("fb-state", "发送中…", "pending");
    cloud.database.from("site_feedback").insert({
      author: author, contact: contact || null, message: message
    }).then(function (res) {
      if (res.error) throw res.error;
      document.getElementById("fb-message").value = "";
      loadFeedback();
    }).catch(function (err) {
      setCloudState("fb-state", cloudError(err), "fail");
    });
  });

  loadStats();
  loadFeedback();
})();
