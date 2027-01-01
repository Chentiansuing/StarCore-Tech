package com.owner.techdemo.pr6chem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 1.3 Prerelease 6 — 真实工业化学方程式库与质量守恒校核。
 * 每条方程式按元素原子数严格配平，支持元素周期表摩尔质量计算与理论产率。
 */
public final class ChemReactions {

    public static final class Equation {
        public final String name, condition;
        public final Map<String, Integer> reactants, products;
        Equation(String name, String condition, String reactants, String products) {
            this.name = name; this.condition = condition;
            this.reactants = parseSide(reactants);
            this.products = parseSide(products);
        }
        public String formula() { return side(reactants) + " → " + side(products); }
        private static String side(Map<String, Integer> m) {
            StringBuilder sb = new StringBuilder();
            for (var e : m.entrySet()) {
                if (sb.length() > 0) sb.append(" + ");
                sb.append(e.getValue() > 1 ? e.getValue() : "").append(e.getKey());
            }
            return sb.toString();
        }
        /** 质量守恒残差（g/mol），理想配平应为 0。 */
        public double massResidual() {
            double l = 0, r = 0;
            for (var e : reactants.entrySet()) l += e.getValue() * ChemElements.molarMass(e.getKey());
            for (var e : products.entrySet()) r += e.getValue() * ChemElements.molarMass(e.getKey());
            return l - r;
        }
        /** 以指定反应物质量求目标产物理论质量（g）。 */
        public double theoreticalProductG(String reactantFormula, double reactantG, String productFormula) {
            Integer ca = reactants.get(reactantFormula), cp = products.get(productFormula);
            if (ca == null || cp == null || ca <= 0) return 0.0;
            double ma = ChemElements.molarMass(reactantFormula), mp = ChemElements.molarMass(productFormula);
            if (ma <= 1e-9 || mp <= 1e-9) return 0.0;
            return reactantG / ma / ca * cp * mp;
        }
    }

    private static Map<String, Integer> parseSide(String s) {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String term : s.split("\\+")) {
            String t = term.trim().replace(" ", "");
            if (t.isEmpty()) continue;
            int idx = 0;
            while (idx < t.length() && Character.isDigit(t.charAt(idx))) idx++;
            int coef = idx > 0 ? Integer.parseInt(t.substring(0, idx)) : 1;
            String formula = t.substring(idx);
            out.merge(formula, coef, Integer::sum);
        }
        return out;
    }

    public static final List<Equation> ALL = new ArrayList<>();
    private static void add(String name, String cond, String left, String right) {
        ALL.add(new Equation(name, cond, left, right));
    }

    static {
        // 粗盐提纯 → 氯碱 → 纯碱工业链
        add("粗盐溶解", "H2O, 20°C", "NaCl", "Na+ + Cl-");
        add("氯化镁除杂", "NaOH", "MgCl2 + 2NaOH", "Mg(OH)2 + 2NaCl");
        add("氯化钙除杂", "Na2CO3", "CaCl2 + Na2CO3", "CaCO3 + 2NaCl");
        add("硫酸根除杂", "BaCl2", "Na2SO4 + BaCl2", "BaSO4 + 2NaCl");
        add("氯碱电解", "隔膜电解槽 DC", "2NaCl + 2H2O", "2NaOH + H2 + Cl2");
        add("氨合成", "Fe 催化 450°C 20MPa", "N2 + 3H2", "2NH3");
        add("索尔维制碱", "NH3 + CO2 + H2O", "NaCl + NH3 + CO2 + H2O", "NaHCO3 + NH4Cl");
        add("碳酸氢钠煅烧", "160°C", "2NaHCO3", "Na2CO3 + CO2 + H2O");
        add("石灰石煅烧", "1000°C", "CaCO3", "CaO + CO2");
        add("生石灰消化", "H2O", "CaO + H2O", "Ca(OH)2");
        // 酸碱 / 中和 / 沉淀
        add("盐酸中和", "常温", "HCl + NaOH", "NaCl + H2O");
        add("硫酸中和", "常温", "H2SO4 + 2NaOH", "Na2SO4 + 2H2O");
        add("硝酸银沉淀", "Cl- 检验", "AgNO3 + NaCl", "AgCl + NaNO3");
        add("硫酸钡沉淀", "SO4 检验", "BaCl2 + Na2SO4", "BaSO4 + 2NaCl");
        add("碳酸钙沉淀", "硬水软化", "CaCl2 + Na2CO3", "CaCO3 + 2NaCl");
        // 冶金 / 氧化还原
        add("高炉还原", "CO 1450°C", "Fe2O3 + 3CO", "2Fe + 3CO2");
        add("铝热还原", "点火", "Fe2O3 + 2Al", "Al2O3 + 2Fe");
        add("接触法制硫酸", "V2O5 450°C", "2SO2 + O2", "2SO3");
        add("硫酸吸收", "98% H2SO4", "SO3 + H2O", "H2SO4");
        add("合成气变换", "Fe-Cr 350°C", "CO + H2O", "CO2 + H2");
        add("甲烷重整", "Ni 850°C", "CH4 + H2O", "CO + 3H2");
        add("电解水", "DC 碱性", "2H2O", "2H2 + O2");
        add("氯气与水", "常温", "Cl2 + H2O", "HCl + HClO");
        add("次氯酸钠制备", "冷 NaOH", "Cl2 + 2NaOH", "NaCl + NaClO + H2O");
        add("硝酸铜热分解", "加热", "2Cu(NO3)2", "2CuO + 4NO2 + O2");
    }

    public static Equation byName(String name) {
        for (Equation e : ALL) if (e.name.equals(name)) return e;
        return null;
    }

    /** 逐元素核对方程式是否配平（仅支持简单化学式，离子式跳过）。 */
    public static String[] balanceReport() {
        int checked = 0, balanced = 0;
        StringBuilder bad = new StringBuilder();
        for (Equation e : ALL) {
            Map<String, Integer> l = countAtoms(e.reactants), r = countAtoms(e.products);
            if (l == null || r == null) continue;
            checked++;
            if (l.equals(r)) balanced++;
            else bad.append(e.name).append(" ");
        }
        return new String[]{
                String.format(Locale.ROOT, "配平校核：%d/%d 条质量守恒通过%s",
                        balanced, checked, bad.length() > 0 ? " | 异常: " + bad : " | 全部守恒"),
                "示例：氯碱电解 " + byName("氯碱电解").formula()
                        + " | 100 g NaCl → " + String.format(Locale.ROOT, "%.2f g NaOH",
                        byName("氯碱电解").theoreticalProductG("NaCl", 100, "NaOH"))
        };
    }

    private static Map<String, Integer> countAtoms(Map<String, Integer> side) {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (var entry : side.entrySet()) {
            String f = entry.getKey();
            if (f.contains("+") || f.contains("-")) return null; // 离子式跳过
            Map<String, Integer> one = parseFormula(f);
            if (one == null) return null;
            for (var a : one.entrySet()) out.merge(a.getKey(), a.getValue() * entry.getValue(), Integer::sum);
        }
        return out;
    }

    private static Map<String, Integer> parseFormula(String f) {
        Map<String, Integer> m = new LinkedHashMap<>();
        int i = 0;
        while (i < f.length()) {
            char ch = f.charAt(i);
            if (ch == '(') {
                int depth = 1, j = i + 1;
                while (j < f.length() && depth > 0) {
                    if (f.charAt(j) == '(') depth++; else if (f.charAt(j) == ')') depth--;
                    j++;
                }
                Map<String, Integer> inner = parseFormula(f.substring(i + 1, j - 1));
                if (inner == null) return null;
                int[] nr = readNum(f, j);
                int mult = nr[0], end = nr[1];
                for (var e : inner.entrySet()) m.merge(e.getKey(), e.getValue() * mult, Integer::sum);
                i = end;
            } else if (Character.isUpperCase(ch)) {
                int j = i + 1;
                while (j < f.length() && Character.isLowerCase(f.charAt(j))) j++;
                String sym = f.substring(i, j);
                if (ChemElements.bySymbol(sym) == null) return null;
                int[] nr = readNum(f, j);
                m.merge(sym, nr[0], Integer::sum);
                i = nr[1];
            } else return null;
        }
        return m;
    }

    private static int[] readNum(String s, int start) {
        int end = start;
        while (end < s.length() && Character.isDigit(s.charAt(end))) end++;
        return new int[]{end == start ? 1 : Integer.parseInt(s.substring(start, end)), end};
    }

    private ChemReactions() {}
}
