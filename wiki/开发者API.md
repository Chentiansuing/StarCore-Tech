# StarCore Tech 开发者 API（Dev 1.0，build 221a）

> 其他模组可通过 `com.owner.techdemo.api` 包接入 StarCore Tech，**无需接触内部实现**。
> 全部接口只用原版 Minecraft 类型，API 版本 `StarCoreApi.API_VERSION = 1`。

## 接入方式

在你的模组代码里直接引用（Gradle 依赖 StarCore Tech jar 或 dev maven）：

```java
import com.owner.techdemo.api.StarCoreApi;
import com.owner.techdemo.api.IEnergyHandler;

// 能量：向任意 StarCore 能量方块存取能量
int inserted = StarCoreApi.energy().insert(world, pos, 1000, false);
int stored   = StarCoreApi.energy().stored(world, pos);   // -1 = 非能量方块

// 机器：识别 / 描述
if (StarCoreApi.machines().isMachine(world, pos)) {
    String desc = StarCoreApi.machines().describe(world, pos);
}

// 注册：ID 自动命名空间化到你的 mod（不会污染 starcoretech 命名空间）
Block myBlock = StarCoreApi.registry().block("mymod", "my_block", new Block(...));

// 构造 StarCore 命名空间 id
Identifier id = StarCoreApi.id("dev_motor_tier1");
```

## 公开接口

| 接口 | 作用 |
|---|---|
| `StarCoreApi` | 门面：`energy()` / `machines()` / `registry()` / `id()` / `isStarCore()` |
| `IEnergyHandler` | 方块实体实现它即可暴露能量缓冲，被 API 与其他模组识别 |
| `EnergyBridge` | 能量存取/查询，全部 null-safe，空方块返回 0/-1 不抛异常 |
| `MachineBridge` | 机器识别、ID 查询、人类可读状态描述（只读） |
| `RegistryBridge` | 注册辅助（block/item/id），ID 命名空间化到调用方 |

## 让你的方块接入能量系统

只需在 BlockEntity 上实现 `IEnergyHandler`：

```java
public class MyMachineBlockEntity extends BlockEntity implements IEnergyHandler {
    @Override public int getEnergy() { return ...; }
    @Override public int getCapacity() { return ...; }
    @Override public int receiveEnergy(int amount, boolean simulate) { return ...; }
    @Override public int extractEnergy(int amount, boolean simulate) { return ...; }
}
```

StarCore 的电池（`TieredBatteryBlockEntity`）已实现此接口，可作为参考。

## 稳定性约定

- **API_VERSION** 只在破坏性改动时递增；新增方法不增版本。
- 所有 Bridge 方法**不抛异常**、不改世界状态（除显式 insert/extract）、可在客户端/服务端安全调用。
- 命名空间永远是调用方传入的 modId，不会写入 `starcoretech` 命名空间。

## Dev 1.0 内置工具

- `/dev help` — 帮助
- `/dev api` — 显示 API 版本与接入说明
- `/dev status` — 当前设备状态（马达/齿轮/调试终端/能量探针/监视器/控制器）
- `/dev power <1-100>` — 控制器功率
- `/dev rpm <0-4000>` — 马达转速

新方块：三级马达、大型齿轮、传动轴、齿轮外壳、调试终端、能量探针、系统监视器、开发控制器、接线器、速度传感器。
