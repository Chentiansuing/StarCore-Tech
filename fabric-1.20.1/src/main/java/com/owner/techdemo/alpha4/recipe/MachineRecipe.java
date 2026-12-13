package com.owner.techdemo.alpha4.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Alpha 4 自定义机器配方 —— 标准 RecipeType + RecipeSerializer。
 * JEI / REI 会自动扫描 RecipeType 并显示这些配方（无需硬依赖）。
 */
public final class MachineRecipe implements Recipe<Inventory> {

    public static final String TYPE_ID = "machine_processing";

    /** 三种配方类型（对应不同机器） */
    public enum Kind { ASSEMBLING, CRUSHING, REFINING }

    private final Identifier id;
    private final Kind kind;
    private final Ingredient input;
    private final ItemStack output;
    private final int count;
    private final int energyCost;

    public MachineRecipe(Identifier id, Kind kind, Ingredient input, ItemStack output, int count, int energyCost) {
        this.id = id;
        this.kind = kind;
        this.input = input;
        this.output = output;
        this.count = count;
        this.energyCost = energyCost;
    }

    public Kind getKind() { return kind; }
    public Ingredient getInput() { return input; }
    public int getEnergyCost() { return energyCost; }
    public int getCount() { return count; }

    @Override public boolean matches(Inventory inv, World world) {
        return !inv.isEmpty() && input.test(inv.getStack(0));
    }

    /** 便捷单参版本（供机器实体跨版本调用） */
    public boolean matches(Inventory inv) { return matches(inv, null); }

    /** Recipe 接口方法（1.20.1 带 registryManager 参数） */
    @Override
    public ItemStack craft(Inventory inv, net.minecraft.registry.DynamicRegistryManager registryManager) {
        return output.copy();
    }

    /** 便捷方法：机器实体调用 */
    public ItemStack craft(Inventory inv) {
        return output.copy();
    }

    /** 便捷方法：GUI/命令显示产物 */
    public ItemStack getResult() { return output.copy(); }

    @Override public boolean fits(int width, int height) { return true; }

    @Override public ItemStack getOutput(net.minecraft.registry.DynamicRegistryManager registryManager) { return output.copy(); }

    @Override public RecipeType<?> getType() { return TYPE; }
    @Override public Identifier getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return SERIALIZER; }
    @Override public boolean isIgnoredInRecipeBook() { return false; }

    /** 用给定库存执行配方：消耗输入、返回产物 */
    public ItemStack apply(Inventory inv) {
        if (!matches(inv, null)) return ItemStack.EMPTY;
        inv.getStack(0).decrement(count);
        return output.copy();
    }

    // ===== 注册 =====
    public static final RecipeType<MachineRecipe> TYPE = Registry.register(
            Registries.RECIPE_TYPE, new Identifier("starcoretech", TYPE_ID),
            new RecipeType<MachineRecipe>() {
                @Override public String toString() { return "starcoretech:" + TYPE_ID; }
            });

    public static final RecipeSerializer<MachineRecipe> SERIALIZER =
            RecipeSerializer.register("starcoretech:" + TYPE_ID, new Serializer());

    public static void register() {
        // 注册由静态字段初始化触发
    }

    /** 配方序列化器 */
    public static final class Serializer implements RecipeSerializer<MachineRecipe> {

        @Override
        public MachineRecipe read(Identifier id, JsonObject json) {
            String kindStr = json.has("machine_kind") ? json.get("machine_kind").getAsString() : "assembling";
            Kind kind = switch (kindStr.toLowerCase()) {
                case "crushing" -> Kind.CRUSHING;
                case "refining" -> Kind.REFINING;
                default -> Kind.ASSEMBLING;
            };
            Ingredient input = Ingredient.fromJson(json.get("ingredient"));
            ItemStack output = readItemStack(json.getAsJsonObject("result"));
            int count = json.has("count") ? json.get("count").getAsInt() : 1;
            int energy = json.has("energy") ? json.get("energy").getAsInt() : 200;
            return new MachineRecipe(id, kind, input, output, count, energy);
        }

        private ItemStack readItemStack(JsonObject obj) {
            String item = obj.get("item").getAsString();
            int c = obj.has("count") ? obj.get("count").getAsInt() : 1;
            net.minecraft.item.Item it = Registries.ITEM.get(new Identifier(item));
            return new ItemStack(it, c);
        }

        @Override
        public MachineRecipe read(Identifier id, PacketByteBuf buf) {
            Kind kind = Kind.values()[buf.readVarInt()];
            Ingredient input = Ingredient.fromPacket(buf);
            ItemStack output = buf.readItemStack();
            int count = buf.readVarInt();
            int energy = buf.readVarInt();
            return new MachineRecipe(id, kind, input, output, count, energy);
        }

        @Override
        public void write(PacketByteBuf buf, MachineRecipe recipe) {
            buf.writeVarInt(recipe.kind.ordinal());
            recipe.input.write(buf);
            buf.writeItemStack(recipe.output);
            buf.writeVarInt(recipe.count);
            buf.writeVarInt(recipe.energyCost);
        }
    }
}
