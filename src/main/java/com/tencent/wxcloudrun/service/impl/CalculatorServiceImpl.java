package com.tencent.wxcloudrun.service.impl;

import com.tencent.wxcloudrun.service.CalculatorService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CalculatorServiceImpl implements CalculatorService {

  private static final String TYPE_DAILY = "daily";
  private static final String TYPE_BREAKEVEN = "breakeven";
  private static final String TYPE_PRODUCT = "product";
  private static final String TYPE_CLEARANCE = "clearance";

  @Override
  public Map<String, Object> calculateByType(String type, Map<String, Object> input) {
    if (TYPE_DAILY.equals(type)) {
      return calculateDaily(input);
    }
    if (TYPE_BREAKEVEN.equals(type)) {
      return calculateBreakEven(input);
    }
    if (TYPE_PRODUCT.equals(type)) {
      return calculateProduct(input);
    }
    if (TYPE_CLEARANCE.equals(type)) {
      return calculateClearance(input);
    }
    throw new IllegalArgumentException("记录类型不正确");
  }

  private Map<String, Object> calculateDaily(Map<String, Object> input) {
    double revenue = num(input, "revenue");
    double boothFee = num(input, "boothFee");
    double purchaseCost = num(input, "purchaseCost");
    double packagingCost = num(input, "packagingCost");
    double transportCost = num(input, "transportCost");
    double laborCost = num(input, "laborCost");
    double utilityCost = num(input, "utilityCost");
    double equipmentCost = num(input, "equipmentCost");
    double otherCost = num(input, "otherCost");
    double remainingInventoryValue = num(input, "remainingInventoryValue");
    double wasteCost = num(input, "wasteCost");
    double grossCost = boothFee + purchaseCost + packagingCost + transportCost + laborCost + utilityCost + equipmentCost + otherCost;
    double effectiveCost = grossCost - remainingInventoryValue + wasteCost;
    double netProfit = revenue - effectiveCost;
    double profitRate = revenue > 0 ? netProfit / revenue : 0;
    List<Map<String, Object>> costItems = new ArrayList<>();
    costItems.add(cost("摊位费", boothFee));
    costItems.add(cost("进货/原料", purchaseCost));
    costItems.add(cost("包装耗材", packagingCost));
    costItems.add(cost("交通停车", transportCost));
    costItems.add(cost("人工帮工", laborCost));
    costItems.add(cost("水电燃气", utilityCost));
    costItems.add(cost("设备消耗", equipmentCost));
    costItems.add(cost("其他成本", otherCost));
    costItems.add(cost("报废损耗", wasteCost));
    costItems.add(cost("剩余库存抵扣", -remainingInventoryValue));
    Map<String, Object> largestCost = largestCost(costItems);

    String status = "warning";
    String tag = "回本";
    String title = "今天刚好回本";
    String amount = "0";
    String description = "收款刚好覆盖成本。";
    if (revenue <= 0) {
      status = "empty";
      tag = "待填写";
      title = "填今日收款和成本";
      amount = "--";
      description = "填几个数字，马上知道赚没赚。";
    } else if (netProfit > 0) {
      status = "profit";
      tag = "赚钱";
      amount = money(netProfit);
      title = "今天净赚 " + money(netProfit) + " 元";
      description = "利润率约 " + percent(profitRate) + "，" + (largestCost == null ? "成本结构很轻。" : "主要成本是" + largestCost.get("label") + "。");
    } else if (netProfit < 0) {
      status = "loss";
      tag = "亏了";
      amount = money(Math.abs(netProfit));
      title = "今天亏了 " + money(Math.abs(netProfit)) + " 元";
      description = "成本超过收款，" + (largestCost == null ? "先看看成本项。" : largestCost.get("label") + "占比较高。");
    }

    Map<String, Object> result = base(TYPE_DAILY, status, tag, title, amount, "元", description);
    put(result, "revenue", revenue);
    put(result, "grossCost", grossCost);
    put(result, "effectiveCost", effectiveCost);
    put(result, "netProfit", netProfit);
    put(result, "profitRate", profitRate);
    result.put("costItems", costItems);
    result.put("largestCost", largestCost);
    result.put("metrics", metrics(
        metric("今日收款", revenue <= 0 ? "--" : money(revenue), "元", ""),
        metric("总成本", money(effectiveCost), "元", ""),
        metric("利润率", revenue <= 0 ? "--" : percent(profitRate), "", ""),
        metric("最大成本", largestCost == null ? "--" : String.valueOf(largestCost.get("label")), "", "")
    ));
    result.put("summaryValue", revenue <= 0 ? "还没算" : (netProfit >= 0 ? "赚 " : "亏 ") + money(Math.abs(netProfit)) + " 元");
    result.put("summaryDesc", revenue <= 0 ? "填今日收款后保存记录" : "收款 " + money(revenue) + " 元，成本 " + money(effectiveCost) + " 元");
    return result;
  }

  private Map<String, Object> calculateBreakEven(Map<String, Object> input) {
    double boothFee = num(input, "boothFee");
    double transportCost = num(input, "transportCost");
    double laborCost = num(input, "laborCost");
    double otherFixedCost = num(input, "otherFixedCost");
    double unitPrice = num(input, "unitPrice");
    double unitCost = num(input, "unitCost");
    double packageCost = num(input, "packageCost");
    double otherUnitCost = num(input, "otherUnitCost");
    int soldCount = integer(input, "soldCount");
    double fixedCost = boothFee + transportCost + laborCost + otherFixedCost;
    double unitVariableCost = unitCost + packageCost + otherUnitCost;
    double unitProfit = unitPrice - unitVariableCost;
    Integer breakEvenUnits = unitProfit > 0 ? (int) Math.ceil(fixedCost / unitProfit) : null;
    Integer remainingUnits = breakEvenUnits == null ? null : Math.max(0, breakEvenUnits - soldCount);
    double currentProfit = soldCount * unitProfit - fixedCost;
    double progress = breakEvenUnits != null && breakEvenUnits > 0 ? Math.min(1, soldCount * 1.0 / breakEvenUnits) : (fixedCost == 0 && unitProfit > 0 ? 1 : 0);

    if (unitProfit <= 0 && (unitPrice > 0 || unitVariableCost > 0)) {
      Map<String, Object> result = base(TYPE_BREAKEVEN, "loss", "回不了本", "这个价格回不了本", "--", "份",
          "每份到手赚为 " + money(unitProfit) + " 元，需要提高售价或降低成本。");
      put(result, "fixedCost", fixedCost);
      put(result, "unitVariableCost", unitVariableCost);
      put(result, "unitProfit", unitProfit);
      result.put("breakEvenUnits", null);
      put(result, "currentProfit", currentProfit);
      put(result, "progress", 0);
      result.put("metrics", metrics(
          metric("固定成本", money(fixedCost), "元", ""),
          metric("每份赚", money(unitProfit), "元", "loss"),
          metric("回本份数", "--", "份", ""),
          metric("当前利润", money(currentProfit), "元", currentProfit < 0 ? "loss" : "profit")
      ));
      result.put("summaryValue", "回不了本");
      result.put("summaryDesc", "每份亏 " + money(Math.abs(unitProfit)) + " 元");
      return result;
    }

    String status = soldCount > 0 && remainingUnits != null && remainingUnits > 0 ? "warning" : "info";
    String tag = soldCount > 0 && remainingUnits != null && remainingUnits > 0 ? "还差" : "回本";
    String title = soldCount > 0 && remainingUnits != null && remainingUnits > 0
        ? "已卖 " + soldCount + " 份，还差 " + remainingUnits + " 份回本"
        : "卖到第 " + (breakEvenUnits == null ? 0 : breakEvenUnits) + " 份开始赚钱";
    String description = "每份到手赚 " + money(unitProfit) + " 元，固定成本 " + money(fixedCost) + " 元。";
    if (soldCount > 0 && remainingUnits != null && remainingUnits == 0) {
      status = "profit";
      tag = "已回本";
      title = "已经回本";
      description = "后面每份约赚 " + money(unitProfit) + " 元。";
    }

    Map<String, Object> result = base(TYPE_BREAKEVEN, status, tag, title, breakEvenUnits == null ? "0" : String.valueOf(breakEvenUnits), "份", description);
    put(result, "fixedCost", fixedCost);
    put(result, "unitVariableCost", unitVariableCost);
    put(result, "unitProfit", unitProfit);
    result.put("breakEvenUnits", breakEvenUnits);
    result.put("remainingUnits", remainingUnits);
    put(result, "currentProfit", currentProfit);
    put(result, "progress", progress);
    result.put("metrics", metrics(
        metric("固定成本", money(fixedCost), "元", ""),
        metric("每份赚", money(unitProfit), "元", "profit"),
        metric("回本份数", breakEvenUnits == null ? "0" : String.valueOf(breakEvenUnits), "份", ""),
        metric("当前利润", money(currentProfit), "元", currentProfit < 0 ? "loss" : "profit")
    ));
    result.put("summaryValue", (breakEvenUnits == null ? "0" : breakEvenUnits) + " 份回本");
    result.put("summaryDesc", "每份赚 " + money(unitProfit) + " 元");
    return result;
  }

  private Map<String, Object> calculateProduct(Map<String, Object> input) {
    double price = num(input, "price");
    double unitCost = num(input, "unitCost");
    double packagingCost = num(input, "packagingCost");
    double otherUnitCost = num(input, "otherUnitCost");
    double lossRate = percentRate(input, "lossRate");
    double targetProfit = num(input, "targetProfit");
    double targetMarginRate = percentRate(input, "targetMarginRate");
    double lossCost = unitCost * lossRate;
    double totalUnitCost = unitCost + packagingCost + otherUnitCost + lossCost;
    double unitProfit = price - totalUnitCost;
    double marginRate = price > 0 ? unitProfit / price : 0;
    double breakEvenPrice = totalUnitCost;
    Double targetProfitPrice = targetProfit > 0 ? totalUnitCost + targetProfit : null;
    Double targetMarginPrice = targetMarginRate > 0 && targetMarginRate < 1 ? totalUnitCost / (1 - targetMarginRate) : null;

    String status = "profit";
    String tag = "能卖";
    String title = "每份到手赚 " + money(unitProfit) + " 元";
    String description = "毛利率约 " + percent(marginRate) + "，这个价格可以卖。";
    if (unitProfit < 0) {
      status = "loss";
      tag = "亏了";
      title = "每份亏 " + money(Math.abs(unitProfit)) + " 元";
      description = "这个价格卖一份亏一份。";
    } else if (unitProfit <= 1) {
      status = "warning";
      tag = "利润薄";
      title = "每份只赚 " + money(unitProfit) + " 元";
      description = "利润偏薄，遇到损耗可能就不划算。";
    }

    Map<String, Object> result = base(TYPE_PRODUCT, status, tag, title, money(Math.abs(unitProfit)), "元", description);
    put(result, "lossCost", lossCost);
    put(result, "totalUnitCost", totalUnitCost);
    put(result, "unitProfit", unitProfit);
    put(result, "marginRate", marginRate);
    put(result, "breakEvenPrice", breakEvenPrice);
    result.put("targetProfitPrice", targetProfitPrice);
    result.put("targetMarginPrice", targetMarginPrice);
    result.put("metrics", metrics(
        metric("每份成本", money(totalUnitCost), "元", ""),
        metric("每份赚", money(unitProfit), "元", unitProfit < 0 ? "loss" : "profit"),
        metric("毛利率", percent(marginRate), "", ""),
        metric("最低不亏价", money(breakEvenPrice), "元", "")
    ));
    result.put("summaryValue", (unitProfit >= 0 ? "赚 " : "亏 ") + money(Math.abs(unitProfit)) + " 元/份");
    result.put("summaryDesc", "售价 " + money(price) + " 元，成本 " + money(totalUnitCost) + " 元");
    return result;
  }

  private Map<String, Object> calculateClearance(Map<String, Object> input) {
    int remainingQuantity = integer(input, "remainingQuantity");
    double unitCost = num(input, "unitCost");
    double originalPrice = num(input, "originalPrice");
    double clearancePrice = num(input, "clearancePrice");
    Object wasteRateValue = input == null ? null : input.get("wasteRate");
    double wasteRate = wasteRateValue == null || "".equals(wasteRateValue) ? 1 : percentRate(input, "wasteRate");
    boolean canKeepNextTime = bool(input, "canKeepNextTime");
    double clearanceRevenue = remainingQuantity * clearancePrice;
    double unitClearanceProfit = clearancePrice - unitCost;
    double clearanceProfit = unitClearanceProfit * remainingQuantity;
    double wasteLoss = unitCost * remainingQuantity * wasteRate;
    double recoveredComparedWithWaste = clearanceRevenue + wasteLoss;
    double breakEvenPrice = unitCost;
    double originalRevenue = remainingQuantity * originalPrice;

    String status = "profit";
    String tag = "可以清";
    String title = "可以清，每份还赚 " + money(unitClearanceProfit) + " 元";
    String description = "全部清掉预计" + (clearanceProfit >= 0 ? "赚" : "亏") + " " + money(Math.abs(clearanceProfit)) + " 元。";
    if (unitClearanceProfit < 0 && canKeepNextTime) {
      status = "loss";
      tag = "先别急";
      title = "这个价格亏得太多";
      description = "如果还能留到下次，先别急着降这么低。";
    } else if (unitClearanceProfit < 0) {
      status = "warning";
      tag = "少亏";
      title = "虽然亏，但比扔掉划算";
      description = "清掉能多挽回 " + money(recoveredComparedWithWaste) + " 元。";
    }

    Map<String, Object> result = base(TYPE_CLEARANCE, status, tag, title, money(Math.abs(unitClearanceProfit)), "元", description);
    result.put("remainingQuantity", remainingQuantity);
    put(result, "clearanceRevenue", clearanceRevenue);
    put(result, "unitClearanceProfit", unitClearanceProfit);
    put(result, "clearanceProfit", clearanceProfit);
    put(result, "wasteLoss", wasteLoss);
    put(result, "recoveredComparedWithWaste", recoveredComparedWithWaste);
    put(result, "breakEvenPrice", breakEvenPrice);
    put(result, "originalRevenue", originalRevenue);
    result.put("metrics", metrics(
        metric("每份赚亏", money(unitClearanceProfit), "元", unitClearanceProfit < 0 ? "loss" : "profit"),
        metric("清货收入", money(clearanceRevenue), "元", ""),
        metric("总赚亏", money(clearanceProfit), "元", clearanceProfit < 0 ? "loss" : "profit"),
        metric("最低不亏价", money(breakEvenPrice), "元", "")
    ));
    result.put("summaryValue", (clearanceProfit >= 0 ? "赚 " : "亏 ") + money(Math.abs(clearanceProfit)) + " 元");
    result.put("summaryDesc", remainingQuantity + " 份，清货价 " + money(clearancePrice) + " 元");
    return result;
  }

  private Map<String, Object> base(String type, String status, String tag, String title, String amount, String unit, String description) {
    Map<String, Object> result = new LinkedHashMap<>();
    result.put("type", type);
    result.put("status", status);
    result.put("tag", tag);
    result.put("title", title);
    result.put("amount", amount);
    result.put("unit", unit);
    result.put("description", description);
    return result;
  }

  private Map<String, Object> cost(String label, double value) {
    Map<String, Object> item = new LinkedHashMap<>();
    item.put("label", label);
    put(item, "value", value);
    return item;
  }

  private Map<String, Object> largestCost(List<Map<String, Object>> costItems) {
    Map<String, Object> largest = null;
    double largestValue = 0;
    for (Map<String, Object> item : costItems) {
      double value = ((Number) item.get("value")).doubleValue();
      if (value > largestValue) {
        largestValue = value;
        largest = item;
      }
    }
    return largest;
  }

  private List<Map<String, Object>> metrics(Map<String, Object> a, Map<String, Object> b, Map<String, Object> c, Map<String, Object> d) {
    List<Map<String, Object>> items = new ArrayList<>();
    items.add(a);
    items.add(b);
    items.add(c);
    items.add(d);
    return items;
  }

  private Map<String, Object> metric(String label, String value, String unit, String status) {
    Map<String, Object> item = new LinkedHashMap<>();
    item.put("label", label);
    item.put("value", value);
    item.put("unit", unit == null ? "" : unit);
    item.put("status", status == null ? "" : status);
    return item;
  }

  private void put(Map<String, Object> map, String key, double value) {
    map.put(key, BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().doubleValue());
  }

  private double num(Map<String, Object> input, String key) {
    if (input == null || !input.containsKey(key) || input.get(key) == null) {
      return 0;
    }
    Object value = input.get(key);
    if (value instanceof Number) {
      return Math.max(0, ((Number) value).doubleValue());
    }
    try {
      return Math.max(0, Double.parseDouble(String.valueOf(value)));
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  private int integer(Map<String, Object> input, String key) {
    return Math.max(0, (int) Math.floor(num(input, key)));
  }

  private double percentRate(Map<String, Object> input, String key) {
    return Math.min(100, num(input, key)) / 100;
  }

  private boolean bool(Map<String, Object> input, String key) {
    if (input == null || !input.containsKey(key)) {
      return false;
    }
    Object value = input.get(key);
    if (value instanceof Boolean) {
      return (Boolean) value;
    }
    return "true".equalsIgnoreCase(String.valueOf(value)) || "1".equals(String.valueOf(value));
  }

  private String money(double value) {
    BigDecimal decimal = BigDecimal.valueOf(value).setScale(Math.abs(value) < 10 && value % 1 != 0 ? 2 : 1, RoundingMode.HALF_UP).stripTrailingZeros();
    return decimal.toPlainString();
  }

  private String percent(double rate) {
    return BigDecimal.valueOf(rate * 100).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString() + "%";
  }
}
