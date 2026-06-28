package cn.edu.fzu.sm2023.zs.stuclient.service;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;
import cn.edu.fzu.sm2023.zs.stuclient.entity.Currency;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

public class CurrencyService {

    /**
     * 根据货币代码获取货币对象
     */
    public static Currency getCurrencyByCode(String code) {
        try {
            String sql = "SELECT id, code, name, symbol, exchange_rate FROM currency WHERE code = ? AND is_active = 1";
            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, code);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    Currency currency = new Currency();
                    currency.setId(rs.getInt("id"));
                    currency.setCode(rs.getString("code"));
                    currency.setName(rs.getString("name"));
                    currency.setSymbol(rs.getString("symbol"));
                    currency.setExchangeRate(rs.getBigDecimal("exchange_rate"));
                    return currency;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 获取所有有效货币列表
     */
    public static List<Currency> getAllCurrencies() {
        List<Currency> currencies = new ArrayList<>();
        try {
            String sql = "SELECT id, code, name, symbol, exchange_rate FROM currency WHERE is_active = 1 ORDER BY sort_order";
            ResultSet rs = DB.runQuery(sql);

            while (rs.next()) {
                Currency currency = new Currency();
                currency.setId(rs.getInt("id"));
                currency.setCode(rs.getString("code"));
                currency.setName(rs.getString("name"));
                currency.setSymbol(rs.getString("symbol"));
                currency.setExchangeRate(rs.getBigDecimal("exchange_rate"));
                currencies.add(currency);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return currencies;
    }

    /**
     * 获取汇率和手续费信息
     */
    public static Map<String, BigDecimal> getExchangeRateWithFee(String fromCurrency, String toCurrency) {
        Map<String, BigDecimal> result = new HashMap<>();

        try {
            String sql = "SELECT rate, fee_percentage, min_fee, max_fee FROM exchange_rate " +
                    "WHERE from_currency = ? AND to_currency = ? AND is_active = 1";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, fromCurrency);
                pstmt.setString(2, toCurrency);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    result.put("rate", rs.getBigDecimal("rate"));
                    result.put("fee_percentage", rs.getBigDecimal("fee_percentage"));
                    result.put("min_fee", rs.getBigDecimal("min_fee"));
                    result.put("max_fee", rs.getBigDecimal("max_fee"));
                } else {
                    // 使用默认值
                    BigDecimal rate = getExchangeRate(fromCurrency, toCurrency);
                    result.put("rate", rate != null ? rate : BigDecimal.ONE);
                    result.put("fee_percentage", new BigDecimal("0.01"));
                    result.put("min_fee", new BigDecimal("50"));
                    result.put("max_fee", new BigDecimal("500"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("rate", getExchangeRate(fromCurrency, toCurrency));
            result.put("fee_percentage", new BigDecimal("0.01"));
            result.put("min_fee", new BigDecimal("50"));
            result.put("max_fee", new BigDecimal("500"));
        }

        return result;
    }

    /**
     * 获取汇率
     */
    public static BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        try {
            // 如果货币相同，汇率为1
            if (fromCurrency.equals(toCurrency)) {
                return BigDecimal.ONE;
            }

            // 首先尝试直接获取汇率
            String sql = "SELECT rate FROM exchange_rate WHERE from_currency = ? AND to_currency = ? AND is_active = 1";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, fromCurrency);
                pstmt.setString(2, toCurrency);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return rs.getBigDecimal("rate");
                }
            }

            // 尝试通过CNY中转计算
            if (!fromCurrency.equals("CNY") && !toCurrency.equals("CNY")) {
                BigDecimal fromToCNY = getDirectExchangeRate(fromCurrency, "CNY");
                if (fromToCNY != null && fromToCNY.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal cnyToTo = getDirectExchangeRate("CNY", toCurrency);
                    if (cnyToTo != null && cnyToTo.compareTo(BigDecimal.ZERO) > 0) {
                        return fromToCNY.multiply(cnyToTo).setScale(6, BigDecimal.ROUND_HALF_UP);
                    }
                }
            }

            // 尝试反向汇率
            BigDecimal reverseRate = getDirectExchangeRate(toCurrency, fromCurrency);
            if (reverseRate != null && reverseRate.compareTo(BigDecimal.ZERO) > 0) {
                return BigDecimal.ONE.divide(reverseRate, 6, BigDecimal.ROUND_HALF_UP);
            }

            // 最后尝试currency表计算
            return calculateRateFromCurrencyTable(fromCurrency, toCurrency);

        } catch (Exception e) {
            e.printStackTrace();
            return calculateRateFromCurrencyTable(fromCurrency, toCurrency);
        }
    }

    /**
     * 直接获取汇率，不进行中转计算
     */
    private static BigDecimal getDirectExchangeRate(String fromCurrency, String toCurrency) {
        try {
            String sql = "SELECT rate FROM exchange_rate WHERE from_currency = ? AND to_currency = ? AND is_active = 1";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, fromCurrency);
                pstmt.setString(2, toCurrency);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return rs.getBigDecimal("rate");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 从currency表计算汇率（备用方法）
     */
    private static BigDecimal calculateRateFromCurrencyTable(String fromCurrency, String toCurrency) {
        try {
            String sql = "SELECT c1.exchange_rate as from_rate, c2.exchange_rate as to_rate " +
                    "FROM currency c1, currency c2 " +
                    "WHERE c1.code = ? AND c2.code = ?";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, fromCurrency);
                pstmt.setString(2, toCurrency);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    BigDecimal fromRate = rs.getBigDecimal("from_rate");
                    BigDecimal toRate = rs.getBigDecimal("to_rate");
                    return toRate.divide(fromRate, 6, BigDecimal.ROUND_HALF_UP);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 默认汇率
        if (fromCurrency.equals("CNY") && toCurrency.equals("USD")) {
            return new BigDecimal("0.138000");
        } else if (fromCurrency.equals("USD") && toCurrency.equals("CNY")) {
            return new BigDecimal("7.246376");
        }

        return BigDecimal.ONE;
    }

    /**
     * 计算金额转换
     */
    public static BigDecimal convertAmount(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal rate = getExchangeRate(fromCurrency, toCurrency);
        return amount.multiply(rate).setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}