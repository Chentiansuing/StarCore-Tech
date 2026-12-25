(function () {
  "use strict";

  // 命令节点来自 1.3-alpha4.1 源码中 StarCoreMainCommands.add(literal(...)) 的真实注册
  var COMMANDS = [
    ["starcoremain", "核心", "唯一命令总入口（help/list/search/stats/version/modules）"],
    ["starcore", "核心", "模组信息与版本"],
    ["github", "核心", "项目地址"],
    ["space", "航天", "轨道力学 / 火箭 / 卫星 / 配方"],
    ["tech", "科技", "12 项独有科技树与解锁"],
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
      method: "GET",
      headers: { "User-Agent": "StarCoreTech-Website/1.0" }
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
})();
