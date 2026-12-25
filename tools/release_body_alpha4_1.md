# StarCore Tech 1.3 Alpha 4.1 · 统一命令入口 /starcoremain 与航天轨道工业

Alpha 4.1 把全项目 45 组命令收拢进唯一总入口 **`/starcoremain`**，并制作完成 Alpha 4 的航天与轨道工业系统：液体火箭、真发射台、推进剂流体网、低温制冷、地面测控、开普勒轨道卫星与载荷合同，全部接进已有的四网、经济账本与独有科技树。所有推力、Δv、轨道周期、质量流与耗电均为真实物理与物料守恒计算，不存在空壳或凭空产出。

## 统一命令总入口 `/starcoremain`（Alpha 4.1 新增）
- 原有 45 组散落根命令**全部合并**为 `/starcoremain <子系统>`，同名命令树（`/space`、`/network`、`/factory` 等）递归合并，不丢子命令、无重复节点冲突
- 自带元命令：`/starcoremain` 摘要、`help [类别]`、`list`、`search <词>`、`stats`、`version`、`modules`
- 新增功能只需通过 `StarCoreMainCommands.add(literal("新子系统")...)` 挂接，自动归入统一入口；不再注册独立根命令
- 常用示例：`/starcoremain space orbit 200`、`/starcoremain tech`、`/starcoremain units`、`/starcoremain mains status`、`/starcoremain factory status`、`/starcoremain fluid status`、`/starcoremain thermal status`、`/starcoremain econ balance`

## 轨道力学核心（OrbitalMechanics，全 SI 单位）
- 圆轨道速度 `v = √(μ/(R+h))`、逃逸速度 `√(2μ/(R+h))`、轨道周期 `T = 2π√((R+h)³/μ)`、重力 `g(h) = μ/(R+h)²`
- 齐奥尔科夫斯基 `Δv = Isp·g0·ln(m0/mf)`、推力 `F = ṁ·Isp·g0`、质量流 `ṁ = F/(Isp·g0)`
- 大气密度 `ρ(h) = 1.225·exp(-h/8500)`、气动阻力 `D = 0.5ρv²C_dA`、重力转弯与 1560 m/s 重力/气动损失预算
- 推进剂：RP-1/LOX（Isp 311 s，0.80 kg/mB）与 LH2/LOX（Isp 452 s，0.24 kg/mB）；1 tick = 0.25 s 模拟飞行时间
- 命令：`/starcoremain space`、`/starcoremain space physics`、`/starcoremain space orbit <km>`、`/starcoremain space launch`、`/starcoremain space satellites`、`/starcoremain space recipes`

## 可驾驶液体火箭（RocketEntity，服务端权威物理）
- 干重 12 t、推进剂 30 t（起飞总质量 42 t）、海平面推力 760 kN、迎风面积 3.8 m²、阻力系数 0.32
- 按住 W 点火：逐 tick 按真实质量流扣除推进剂，若存量不足则按比例缩放推力，严格守恒
- 重力转弯由 90° 垂直平滑过渡至水平；达到 160 km 且速度 ≥95% 圆轨道速度时自动入轨并部署卫星载荷；推进剂耗尽未入轨则弹道坠毁
- 客户端 3D 顶点着色箭体/尾翼/整流罩/尾焰渲染，actionbar 每 2 秒刷新 SI 仪表（高度/速度/推力/质量流/推进剂/剩余 Δv/Isp）

## 十二种航天方块与真实四网联动
- **发射台**（12 kW 市电）：校验科技、市电与推进剂，从 4 格内推进剂储罐按真实 mB → kg 抽取燃料与氧化剂后点火发射
- **推进剂储罐**（接入 220b 流体网 `FluidNode`，65536 mB）：按介质与沸点真实蒸发，罐装/回抽交互
- **低温制冷机**（10 kW 市电 + 301a 热网抽热 2.5 kJ/tick）：维持相邻储罐 -185°C / -255°C，抑制液氧/液氢沸腾
- **火箭总装架**（14 kW）：5 条真实装配配方（RP-1 火箭 / LH2 火箭 / 遥感 / 中继 / 微重力卫星），严格校验科技门槛与物料
- **太阳能阵列**：按太阳高度角与天气向 220V 市电并网（峰值 220 V × 8 A）
- **地面测控天线**（4 kW）：按距离与仰角建立卫星链路，输出红石与 kbps 带宽
- **任务控制台**（3 kW）：把已链路遥感卫星的数据按 80 币/单位结算进 `EconLedger`
- **卫星追踪屏**：可见卫星、轨道高度与红石信号
- **轨道中继上行站 / 遥感地面站 / 微重力解算站 / 轨道升降机锚站**：把市电真实转成在轨卫星电芯 kWh，或把在轨数据兑现为 50 币/单位、0.5 RP/单位与 120 币/件货运收入

## 开普勒轨道卫星（SatelliteEntity）
- 轨道周期按真实开普勒第三定律计算（游戏内 1 tick = 15 s 轨道时间加速以便观测）
- 三种载荷：遥测中继、对地遥感、微重力实验；只有被地面测控天线链接且自身电芯有电时才耗电产出数据
- 数据在地面站兑现为 RP / 企业币，完整打通「市电 → 火箭推进剂 → 在轨耗电 → 数据 → 科技与经济」闭环

## 独有科技树扩展（A3Tech 8 → 12 项）
新增 4 项 Alpha 4 航天分支，仍由研究装置真实消耗 8 kW 市电产 RP + 企业币双重门控：
低温推进与深冷储存 → 拉瓦尔喷管与液体火箭发动机 → 惯性制导与轨道入轨控制 → 卫星平台与轨道工业。命令 `/starcoremain tech` 与 `/starcoremain tech unlock <0..11>`。

## 统计与验证
- 865 个注册 ID 零冲突、809 方块、915 blockstates、995 配方、1871 语言键
- 重复 ID / 预发布 / 静态初始化 / 深度代码审计全部通过
- **Jar-in-Jar 内嵌前置**：SMTP Server API Addon 1.1-beta1 已随主 jar 打包（`META-INF/jars/` + `fabric.mod.json` jars 声明），只需一个 jar 即可启动；SSAA 独立仓库仍保留，供其它模组作为前置库使用。若手动剥离内嵌 jar，缺少 `smtpserverapiaddon` 仍会崩溃拒绝启动

**内嵌前置（独立可选，供其它项目使用）**：[SMTP Server API Addon 1.1-beta1](https://github.com/Chentiansuing/SMTP-Server-API-Addon/releases/tag/v1.1-beta1)
