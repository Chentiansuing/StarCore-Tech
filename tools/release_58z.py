#!/usr/bin/env python3
"""Create GitHub Release for StarCore Tech v1.3-alpha-m1-interim-alpha2-build58z."""
import sys, json, urllib.request

TOKEN = sys.stdin.read().strip()
H = {"Authorization": "token " + TOKEN, "Accept": "application/vnd.github+json", "User-Agent": "WorkBuddy"}
op = urllib.request.build_opener(urllib.request.ProxyHandler({}))
urllib.request.install_opener(op)
BASE = "https://api.github.com/repos/Chentiansuing/StarCore-Tech"
VER = "1.3-alpha-m1-interim-alpha2-build58z"
JAR = f"fabric-1.20.1/build/libs/starcore-tech-fabric-1.20.1-{VER}.jar"
JAR_NAME = f"starcore-tech-fabric-1.20.1-{VER}.jar"

BODY = """## StarCore Tech 1.3 Alpha Milestone 1 (Interim Alpha 2) · Build 58z

> 市电系统 · Minecraft 1.20.1 Fabric · 分支 Future-Platform

### ① 全新市电系统（交流 220V / 50Hz 模型）

独立于旧能量网 / 绿石网：**电压-电流-功率**真实求解（`MainsGrid`）：

- 连通分量 BFS（上限 256 节点，遇到断开/跳闸断路器即断路）
- 多源最大电压松弛：**每过一格线损 0.1%**，**变压器 ×0.5 降压**，**稳压器 ≥180V 拉回 220V**
- 电源容量不足 → 全网**电压跌落**（按 supply/demand 比例）
- 总负载 **> 16A → 断路器过流跳闸**，回路断电，排除故障后右键复位
- 每 tick 求解一次并按坐标缓存，同一网络的所有设备共享一次 BFS

### ② 13 种市电方块（全部真功能）

| 方块 | 功能 |
|---|---|
| **交流发电机** | 烧煤/木炭（1600 tick）/煤炭块（16000 tick），输出 220V · 16A，右键加燃料/看状态 |
| **插座** | 开关插座（右键通断），通电（≥100V 且有电流）时点亮状态并输出 **1-15 强度红石信号**（正比电压） |
| **插头** | 紧贴通电插座即「插上」：占 **2A 负载**，插上后持续输出 **红石 15** |
| **电线** | 导体（每格 -0.1% 压降），右键读所在回路诊断 |
| **电表** | 串联计量：实时 V / A / W + 累计 **kWh** + 运行时长；潜行右键清零 |
| **断路器** | 16A 空气开关：右键通断；过流自动跳闸，右键复位 |
| **配电箱** | 统计回路插座数、峰值电流、累计输出电量、负载率；潜行右键清零 |
| **变压器** | 220V → 110V（逐级 ×0.5），右键看输入/输出 |
| **稳压器** | 上游 ≥180V 时把电压拉回标称 220V（消除线路压降/跌落），统计稳压动作 |
| **逆变器** | 红石信号 0-15 → 交流 0-220.5V（每级 14.7V），额定 5A，无需燃料 |
| **蓄电池** | 1 kWh：有主电源时 5A 充电，无主电源时 8A 放电顶替，NBT 持久化 |
| **电灯** | 0.3A 负载，≥100V 且有电流时点亮（LIT 状态 → 光照等级 15），电压跌落自动熄灭 |
| **电暖器** | 8A 大功率负载，≥180V 时发热融化 2 格内冰/雪（每次最多 4 格） |

配套 3 种部件：**铜线圈** / **保险丝** / **灯泡**（16 条新配方，全为原版材料或本系统部件）。

### ③ 交互与命令

- 右键每台设备查看读数 / 开关；潜行右键电表 / 配电箱清零
- `/mains` 帮助 · `/mains status` 回路状态（电压/电流/功率/供电/需求/跳闸/跌落告警）· `/mains nodes` 回路方块统计 · `/mains reset` 复位附近跳闸断路器

### ④ 兼容性修复（1.3 系历史 bug）

- **启动崩溃修复**：1.3 Prototype 1 清理唱片/玩具核弹/自行车时只删了注册行，遗留 5 个未注册 `Item` 字段（`DISC_STAR/DISC_NOTE/DISC_SUN/TOY_NUKE/BICYCLE`）。`Item` 构造即创建 intrusive holder，开局 `Registry.freeze` 抛 `Some intrusive holders were not registered` —— 1.3 全系构建都会崩，本版彻底清理；审计脚本同步新增「空壳 Item 字段检测」。
- **配方格式修复**：43a/101b/58z 生成器把 `result` 写成了 1.20.5+ 的 `"id"`，1.20.1 只认 `"item"` → 26 条配方（电脑 7、PLC 3、市电 16）全部加载失败，现已修正（生成器同步改正）；绿石锭配方 `pattern` 字符串 → 数组。
- **失效配方清理**：删除 6 条指向已移除内容的配方（自行车/唱片/玩具核弹/路牌）与 4 组遗留方块资源。

### 质量

746 注册 ID 零冲突、729 方块、835 blockstates、885 配方、1745 语言键；静态初始化 1353 方法零危险、预发布审计 0 issues；runClient 实机启动零崩溃。

### ⚠️ 硬前置

**SMTP Server API Addon 是硬前置**（独立仓库），缺少它 Fabric 直接拒绝启动。请先安装 v1.1-alpha2：https://github.com/Chentiansuing/SMTP-Server-API-Addon/releases/tag/v1.1-alpha2
"""


def main():
    r = urllib.request.Request(BASE + "/releases", data=json.dumps({
        "tag_name": "v" + VER,
        "name": "StarCore Tech 1.3 Alpha Milestone 1 (Interim Alpha 2) · Build 58z",
        "body": BODY,
        "draft": False,
        "prerelease": True,
    }, ensure_ascii=False).encode(), method="POST", headers=H)
    d = json.loads(urllib.request.urlopen(r, timeout=60).read())
    print("CREATED:", d["html_url"])
    upload = d["upload_url"].split("{")[0]
    data = open(JAR, "rb").read()
    r2 = urllib.request.Request(upload + "?name=" + JAR_NAME, data=data, method="POST",
                                headers={**H, "Content-Type": "application/java-archive"})
    a = json.loads(urllib.request.urlopen(r2, timeout=90).read())
    print("UPLOADED:", a["browser_download_url"], "|", len(data), "bytes")


if __name__ == "__main__":
    main()
