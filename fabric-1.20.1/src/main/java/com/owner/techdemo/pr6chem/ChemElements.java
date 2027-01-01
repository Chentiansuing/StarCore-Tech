package com.owner.techdemo.pr6chem;

import java.util.Locale;

/**
 * 1.3 Prerelease 6 — 完整元素周期表（IUPAC 118 号元素真实数据）。
 * 字段：原子序数 | 符号 | 中文名 | 相对原子质量(u) | 族 | 周期 | 分类
 * 分类：碱金属 / 碱土金属 / 过渡金属 / 后过渡金属 / 类金属 / 非金属 / 卤素 / 稀有气体 / 镧系 / 锕系
 */
public final class ChemElements {

    public static final class Element {
        public final int z, group, period;
        public final String symbol, zh, mass, category;
        Element(int z, String symbol, String zh, String mass, int group, int period, String category) {
            this.z = z; this.symbol = symbol; this.zh = zh;
            this.mass = mass; this.group = group; this.period = period; this.category = category;
        }
        public double atomicMass() {
            try { return Double.parseDouble(mass); } catch (Exception e) { return z * 2.0; }
        }
        public String display() {
            return String.format(Locale.ROOT, "%d %s %s | %.4f u | 第%d周期 第%d族 | %s",
                    z, symbol, zh, atomicMass(), period, group, category);
        }
    }

    private static final String[] RAW = {
            "1|H|氢|1.008|1|1|非金属",
            "2|He|氦|4.0026|18|1|稀有气体",
            "3|Li|锂|6.94|1|2|碱金属",
            "4|Be|铍|9.0122|2|2|碱土金属",
            "5|B|硼|10.81|13|2|类金属",
            "6|C|碳|12.011|14|2|非金属",
            "7|N|氮|14.007|15|2|非金属",
            "8|O|氧|15.999|16|2|非金属",
            "9|F|氟|18.998|17|2|卤素",
            "10|Ne|氖|20.180|18|2|稀有气体",
            "11|Na|钠|22.990|1|3|碱金属",
            "12|Mg|镁|24.305|2|3|碱土金属",
            "13|Al|铝|26.982|13|3|后过渡金属",
            "14|Si|硅|28.085|14|3|类金属",
            "15|P|磷|30.974|15|3|非金属",
            "16|S|硫|32.06|16|3|非金属",
            "17|Cl|氯|35.45|17|3|卤素",
            "18|Ar|氩|39.948|18|3|稀有气体",
            "19|K|钾|39.098|1|4|碱金属",
            "20|Ca|钙|40.078|2|4|碱土金属",
            "21|Sc|钪|44.956|3|4|过渡金属",
            "22|Ti|钛|47.867|4|4|过渡金属",
            "23|V|钒|50.942|5|4|过渡金属",
            "24|Cr|铬|51.996|6|4|过渡金属",
            "25|Mn|锰|54.938|7|4|过渡金属",
            "26|Fe|铁|55.845|8|4|过渡金属",
            "27|Co|钴|58.933|9|4|过渡金属",
            "28|Ni|镍|58.693|10|4|过渡金属",
            "29|Cu|铜|63.546|11|4|过渡金属",
            "30|Zn|锌|65.38|12|4|过渡金属",
            "31|Ga|镓|69.723|13|4|后过渡金属",
            "32|Ge|锗|72.630|14|4|类金属",
            "33|As|砷|74.922|15|4|类金属",
            "34|Se|硒|78.971|16|4|非金属",
            "35|Br|溴|79.904|17|4|卤素",
            "36|Kr|氪|83.798|18|4|稀有气体",
            "37|Rb|铷|85.468|1|5|碱金属",
            "38|Sr|锶|87.62|2|5|碱土金属",
            "39|Y|钇|88.906|3|5|过渡金属",
            "40|Zr|锆|91.224|4|5|过渡金属",
            "41|Nb|铌|92.906|5|5|过渡金属",
            "42|Mo|钼|95.95|6|5|过渡金属",
            "43|Tc|锝|98|7|5|过渡金属",
            "44|Ru|钌|101.07|8|5|过渡金属",
            "45|Rh|铑|102.91|9|5|过渡金属",
            "46|Pd|钯|106.42|10|5|过渡金属",
            "47|Ag|银|107.87|11|5|过渡金属",
            "48|Cd|镉|112.41|12|5|过渡金属",
            "49|In|铟|114.82|13|5|后过渡金属",
            "50|Sn|锡|118.71|14|5|后过渡金属",
            "51|Sb|锑|121.76|15|5|类金属",
            "52|Te|碲|127.60|16|5|类金属",
            "53|I|碘|126.90|17|5|卤素",
            "54|Xe|氙|131.29|18|5|稀有气体",
            "55|Cs|铯|132.91|1|6|碱金属",
            "56|Ba|钡|137.33|2|6|碱土金属",
            "57|La|镧|138.91|3|6|镧系",
            "58|Ce|铈|140.12|3|6|镧系",
            "59|Pr|镨|140.91|3|6|镧系",
            "60|Nd|钕|144.24|3|6|镧系",
            "61|Pm|钷|145|3|6|镧系",
            "62|Sm|钐|150.36|3|6|镧系",
            "63|Eu|铕|151.96|3|6|镧系",
            "64|Gd|钆|157.25|3|6|镧系",
            "65|Tb|铽|158.93|3|6|镧系",
            "66|Dy|镝|162.50|3|6|镧系",
            "67|Ho|钬|164.93|3|6|镧系",
            "68|Er|铒|167.26|3|6|镧系",
            "69|Tm|铥|168.93|3|6|镧系",
            "70|Yb|镱|173.05|3|6|镧系",
            "71|Lu|镥|174.97|3|6|镧系",
            "72|Hf|铪|178.49|4|6|过渡金属",
            "73|Ta|钽|180.95|5|6|过渡金属",
            "74|W|钨|183.84|6|6|过渡金属",
            "75|Re|铼|186.21|7|6|过渡金属",
            "76|Os|锇|190.23|8|6|过渡金属",
            "77|Ir|铱|192.22|9|6|过渡金属",
            "78|Pt|铂|195.08|10|6|过渡金属",
            "79|Au|金|196.97|11|6|过渡金属",
            "80|Hg|汞|200.59|12|6|过渡金属",
            "81|Tl|铊|204.38|13|6|后过渡金属",
            "82|Pb|铅|207.2|14|6|后过渡金属",
            "83|Bi|铋|208.98|15|6|后过渡金属",
            "84|Po|钋|209|16|6|类金属",
            "85|At|砹|210|17|6|卤素",
            "86|Rn|氡|222|18|6|稀有气体",
            "87|Fr|钫|223|1|7|碱金属",
            "88|Ra|镭|226|2|7|碱土金属",
            "89|Ac|锕|227|3|7|锕系",
            "90|Th|钍|232.04|3|7|锕系",
            "91|Pa|镤|231.04|3|7|锕系",
            "92|U|铀|238.03|3|7|锕系",
            "93|Np|镎|237|3|7|锕系",
            "94|Pu|钚|244|3|7|锕系",
            "95|Am|镅|243|3|7|锕系",
            "96|Cm|锔|247|3|7|锕系",
            "97|Bk|锫|247|3|7|锕系",
            "98|Cf|锎|251|3|7|锕系",
            "99|Es|锿|252|3|7|锕系",
            "100|Fm|镄|257|3|7|锕系",
            "101|Md|钔|258|3|7|锕系",
            "102|No|锘|259|3|7|锕系",
            "103|Lr|铹|266|3|7|锕系",
            "104|Rf|104号元素|267|4|7|过渡金属",
            "105|Db|105号元素|268|5|7|过渡金属",
            "106|Sg|106号元素|269|6|7|过渡金属",
            "107|Bh|107号元素|270|7|7|过渡金属",
            "108|Hs|108号元素|277|8|7|过渡金属",
            "109|Mt|109号元素|278|9|7|过渡金属",
            "110|Ds|110号元素|281|10|7|过渡金属",
            "111|Rg|111号元素|282|11|7|过渡金属",
            "112|Cn|112号元素|285|12|7|过渡金属",
            "113|Nh|113号元素|286|13|7|后过渡金属",
            "114|Fl|114号元素|289|14|7|后过渡金属",
            "115|Mc|115号元素|290|15|7|后过渡金属",
            "116|Lv|116号元素|293|16|7|后过渡金属",
            "117|Ts|117号元素|294|17|7|卤素",
            "118|Og|118号元素|294|18|7|稀有气体"
    };

    public static final Element[] ALL = new Element[118];

    static {
        for (String raw : RAW) {
            String[] p = raw.split("\\|");
            int z = Integer.parseInt(p[0]);
            ALL[z - 1] = new Element(z, p[1], p[2], p[3],
                    Integer.parseInt(p[4]), Integer.parseInt(p[5]), p[6]);
        }
    }

    public static Element byZ(int z) {
        return z >= 1 && z <= 118 ? ALL[z - 1] : null;
    }

    public static Element bySymbol(String symbol) {
        if (symbol == null) return null;
        for (Element e : ALL) if (e.symbol.equalsIgnoreCase(symbol.trim())) return e;
        return null;
    }

    /** 按化学式解析摩尔质量，支持元素符号与整数下标，例如 NaCl、H2SO4、Ca(OH)2、Fe2O3。 */
    public static double molarMass(String formula) {
        if (formula == null || formula.isBlank()) return 0.0;
        String f = formula.replace(" ", "");
        double total = 0.0;
        int i = 0;
        while (i < f.length()) {
            char ch = f.charAt(i);
            if (ch == '(') {
                int depth = 1, j = i + 1;
                while (j < f.length() && depth > 0) {
                    if (f.charAt(j) == '(') depth++;
                    else if (f.charAt(j) == ')') depth--;
                    j++;
                }
                double inner = molarMass(f.substring(i + 1, j - 1));
                int end = j;
                StringBuilder num = new StringBuilder();
                while (end < f.length() && Character.isDigit(f.charAt(end))) num.append(f.charAt(end++));
                int mult = num.length() > 0 ? Integer.parseInt(num.toString()) : 1;
                total += inner * mult;
                i = end;
            } else if (Character.isUpperCase(ch)) {
                int j = i + 1;
                while (j < f.length() && Character.isLowerCase(f.charAt(j))) j++;
                Element e = bySymbol(f.substring(i, j));
                if (e == null) return 0.0;
                int end = j;
                StringBuilder num = new StringBuilder();
                while (end < f.length() && Character.isDigit(f.charAt(end))) num.append(f.charAt(end++));
                int mult = num.length() > 0 ? Integer.parseInt(num.toString()) : 1;
                total += e.atomicMass() * mult;
                i = end;
            } else {
                return 0.0;
            }
        }
        return total;
    }

    /** 周期表网格坐标（0-based）：镧系/锕系放在第 8、9 行。 */
    public static int gridRow(Element e) {
        if (e.z >= 57 && e.z <= 71) return 8;
        if (e.z >= 89 && e.z <= 103) return 9;
        return e.period - 1;
    }

    public static int gridCol(Element e) {
        if (e.z >= 57 && e.z <= 71) return e.z - 57 + 3;
        if (e.z >= 89 && e.z <= 103) return e.z - 89 + 3;
        return e.group - 1;
    }

    private ChemElements() {}
}
