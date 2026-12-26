# StarCore Tech 1.3 Alpha 6 · 半导体与超算工业

Alpha 6 把工业 Frontier 推进到**晶圆制造与液冷超算**：13.5 nm EUV 光刻、ISO 洁净室、刻蚀/沉积/退火/CMP 工序链、泊松良率分选、2.5D 先进封装、αCV²f 功耗建模与 ṁ·c_p·ΔT 液冷热管理。全部按 SI 单位算真账并接入既有市电/流体/热工/经济四网与统一命令入口 `/starcoremain`。**纯科技硬约束：零魔法、零奇幻、零玄学。**

## 半导体与超算工程物理（SemiconductorMechanics，全 SI 单位）
- **瑞利光刻分辨率**：`R = k₁λ/NA`；EUV 13.5 nm / NA 0.33 / k₁ 0.35 → 14.3 nm；焦深 `DOF = k₂λ/NA²`；曝光剂量 `D = P·t/A` (mJ/cm²)，典型 EUV 窗口 25–55 mJ/cm²
- **多重曝光**：7 nm 及以上 1×，5 nm 2× SADP，3 nm 4× SAQP；先进节点按曝光次数真实增加工时与电耗
- **ISO 14644-1 洁净度**：≥0.5 µm 粒子浓度 `Cₙ ≈ 0.0352·10ᴺ` 个/m³；缺陷密度 `D₀` 随洁净室等级与制程节点上升
- **泊松良率**：`Y = exp(−D₀·A_die)`，并附 Murphy 模型 `Y = ((1−e^(−D₀A))/(D₀A))²`；逐裸片单元真实随机抽样，次品如实计入废品统计
- **芯片功耗**：`P_dyn = α·C_eff·V²·f`、`P_leak = I_leak·V`；晶体管密度按 28/14/7/5/3 nm 真实产业量级 45/90/170/280/450 MTr/mm² 拟合；峰值算力 `N_MAC × 2 FLOP/cycle × f`，MAC 阵列面积密度按 7 nm 200 MAC/mm² 标定（真实芯片仅少数面积用于算术逻辑）
- **液冷换热**：`Q = ṁ·c_p·ΔT`（`c_p = 4186 J/(kg·K)`，1 L/min = 60 mB/tick）；`ΔT ≤ 15 K` 满载，超出按 `15/ΔT` 热降频
- **集群加速**：`PUE = P_total/P_IT`、Amdahl `S = 1/((1−p)+p/N)`
- 命令：`/starcoremain semiconductor`、`physics`、`litho <nm> <NA>`、`yield <ISO> <die_mm2> <nm>`、`power <nm> <GHz> <die_mm2>`、`cooling <L/min> <kW>`、`cluster <节点数> <并行度>`、`recipes`、`status`

## 十二种 Alpha 6 方块与真实四网联动
- **EUV 极紫外光刻机**（1.8 kW）：按瑞利判据与节点校验曝光，必须存在 EUV 掩模、超纯水 `a6s_upw` 与足够等级洁净室；右键切换 28/14/7/5/3 nm，输出带工艺 NBT（节点 / 工序 / 剂量）的晶圆
- **ISO 洁净室模块**（4–15.2 kW）：右键切换 ISO 1/2/3/4/5/7，槽 0 装 ULPA 滤芯每 4000 tick 真实消耗，无滤芯退化限 ISO 5；为 8 格内设备提供洁净度
- **等离子刻蚀机 / 薄膜沉积台 / 晶圆热处理炉 / 化学机械抛光台**：工序严格按 stage 0→1→2→3→4 接力，不能跳步；分别真实消耗高纯工艺气体、超纯水与市电，退火须从 301a 热网获得 ≥650 °C 真实热量并排热 12 kJ
- **晶圆测试分选机**（1.4 kW）：按 ISO 等级与节点计算 `D₀`，以泊松良率逐单元真实抽样产出良品裸片，次品计入废品统计
- **先进封装台**（2.0 kW）：1 良品裸片 + 1 导热界面材料 (TIM) → 1 先进逻辑芯片（保留节点 NBT），排热 8 kJ 入热网
- **液冷超算机柜**：插最多 4 颗逻辑芯片，按 αCV²f 逐 tick 核算 IT 功耗（右键切 1.5/2.0/2.5/3.0 GHz），算力与 `N_MAC·2f` 成正比；邻接歧管流量不足或热网吃不下排热时自动热降频，红石信号实时反映负载率
- **液冷分配歧管**（0.8 kW）：接入 220b 冷却液网 `a6s_coolant` 与 301a 热网，按 `ṁ·c_p·ΔT` 真实抽热并给出温升，右键切 1/2/4/6 L/min
- **高速互连交换矩阵**（1.2 kW）：提供 Amdahl 并行度 `p`（基础 0.45，矩阵叠加最高 0.96）
- **EDA 设计终端**（6 kW）：每 200 tick 真实消耗市电产 RP，邻接超算机柜按有效算力加速至 4×，为科技树提供不死锁的 RP 来源

## 独有科技树扩展（A3Tech 16 → 20 项）
新增 4 项 Alpha 6 半导体分支，仍由研究装置/EDA 终端真实消耗市电产 RP + 企业币双重门控：
EUV 光刻与多重曝光 → ISO 洁净室与缺陷控制 → 晶圆工序链与先进封装 → 液冷超算与高速互连。命令 `/starcoremain tech unlock <0..19>`。

## 统计与验证
- 905 个注册 ID 零冲突、833 方块、939 blockstates、1032 配方、1912 语言键
- 重复 ID / 预发布 / 静态初始化 / 深度代码审计全部通过
- **Jar-in-Jar 内嵌前置**：SMTP Server API Addon 1.1-beta1 已随主 jar 打包（`META-INF/jars/` + `fabric.mod.json` jars 声明），单 jar 开箱即用；SSAA 独立仓库仍保留，供其它模组作为前置库使用。若手动剥离内嵌 jar，缺少 `smtpserverapiaddon` 仍会崩溃拒绝启动

**内嵌前置（独立可选，供其它项目使用）**：[SMTP Server API Addon 1.1-beta1](https://github.com/Chentiansuing/SMTP-Server-API-Addon/releases/tag/v1.1-beta1)
