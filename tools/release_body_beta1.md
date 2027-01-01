# StarCore Tech 1.3 Beta 1 · 全域工业闭环与智能制造

> 纯科技 · 零魔法 / 零奇幻 / 零玄学 · Minecraft 1.20.1 Fabric · Java 17

Beta 1 把 Alpha 2 的四网总控、Alpha 5 的聚变与深空、Alpha 6 的晶圆厂与液冷超算连成可自动运转的工业闭环。全部机制落到真实工程原理与 SI 单位。

## 工程物理 `IntegrationMechanics`
- **OEE 设备综合效率**：`OEE = A × P × Q`，`A = MTBF/(MTBF+MTTR)`，`P = 理想节拍/实际节拍`
- **约束理论与在制品**：瓶颈节拍 `T_b = max(T_i)`，有效吞吐 `λ_max = 60/T_b × OEE`，Little's Law `L = λ·W`
- **集群排队**：`M/M/c` 与 Erlang C 等待概率、平均排队时间 `W_q`（`λ < c·μ` 稳定条件）
- **能效与热回收**：`PUE = P_total/P_IT`、`TFLOPS/kW`、卡诺余热回收 `η = 0.28(1 − T_c/T_h)`、液冷 `Q = ṁ·c_p·ΔT`（`c_p = 3.9 kJ/(kg·K)`）
- **物流与守恒**：AGV 往返周期 `2d/v + t_load + t_unload`、物料守恒残差 `输入 − (输出 + ΔWIP + 报废)`

## 12 功能方块 + 8 精密部件 + 20 配方
| 方块 | 真实机制 |
| --- | --- |
| MES 制造执行主控台 | 扫描 10 格内设备算 OEE 与总负载，红石按 OEE 输出 |
| OHT 天车吊具 | 1.2 m/s 悬挂轨道自动转运晶圆，0.9 kW / 10 s |
| AGV 充电桩 | 0.36 kW 给 0.48 kWh 磷酸铁锂电芯真充电，满电调度边缘节点 |
| 六轴伺服机械臂 | 4.5 s 轨迹节拍，谐波减速器装配，1.1 kW |
| CNC 数控机床 | 3.2 kW、24 mB 冷却液、45 kJ 排热、12 s 加工精密线性导轨 |
| 机器视觉质检工位 | 洁净室 ISO 门控泊松良率，良品裸片 → 先进逻辑芯片 |
| AS/RS 自动化立体仓库 | 5 s 堆垛节拍，光纤跳线 → OHT 吊具 |
| 超算集群调度器 | 扫描 12 格内液冷机柜，统计 TFLOPS 与 M/M/c 排队，红石按 Erlang C 输出 |
| 液冷 CDU 分配单元 | 12 L/min 冷却液、18 kW 换热能力，冷却液不足自动降载 |
| 余热回收发电模块 | 热网 ≥120 °C 时按卡诺效率取热，220 V 真并网发电 |
| 全厂能源路由器 | 32 A 过流跳闸并断导通，防全厂过载 |
| 工业订单网关 | 消耗逻辑芯片，按 120 币/单真实写入 `EconLedger` 国库 |

部件：伺服驱动器 / 精密线性导轨 / 工业视觉相机 / AGV 磷酸铁锂电池包 / OHT 悬挂吊具 / 边缘计算节点 / 光纤跳线 / 谐波减速器。

## 四网全接与统一命令
- 市电：12 方块全部纳入 `MainsGrid` 求解器；流体：CNC / CDU 接冷却液网；热工：CNC / CDU / 余热回收接热网；经济：工业网关接 `EconLedger`
- `A3Tech` 独有科技树 20 → 24 项（MES/OEE、自动化产线、集群调度、能源闭环）
- 全部命令统一挂在 `/starcoremain`：`/starcoremain beta1 physics|oee|line|queue|energy|recipes|status`

## 规模与前置
- 853 方块/物品 · 1052 配方 · 1932 语言键（8 语言）
- **Jar-in-Jar 内嵌 SMTP Server API Addon 1.1-beta1**，单 jar 开箱即用；SSAA 独立仓库继续保留供其它项目作前置库，剥离内嵌 jar 仍会崩溃拒绝启动
