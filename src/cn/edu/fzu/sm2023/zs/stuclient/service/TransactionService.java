package cn.edu.fzu.sm2023.zs.stuclient.service;

import cn.edu.fzu.sm2023.zs.stuclient.db.DB;
import cn.edu.fzu.sm2023.zs.stuclient.entity.Currency;

import javax.swing.*;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TransactionService {

    /**
     * 生成交易编号
     */
    public static String generateTransactionNo(String type) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String timestamp = sdf.format(new Date());
        String prefix = "EX";

        if ("TRANSFER".equals(type)) {
            prefix = "FTR";
        } else if ("EXCHANGE".equals(type)) {
            prefix = "EXC";
        }

        return prefix + timestamp + String.format("%03d", (int)(Math.random() * 1000));
    }

    /**
     * 执行货币兑换交易
     */
    public static boolean executeCurrencyExchange(int userId, Currency fromCurrency, Currency toCurrency,
                                                  BigDecimal amount, BigDecimal resultAmount,
                                                  BigDecimal exchangeRate, JFrame parentFrame) {
        try {
            String transactionNo = generateTransactionNo("EXCHANGE");

            String sql = "INSERT INTO transaction " +
                    "(transaction_no, user_id, type, from_currency, from_amount, " +
                    "to_currency, to_amount, exchange_rate, fee, total_amount, " +
                    "status, risk_level, create_time) " +
                    "VALUES (?, ?, 'EXCHANGE', ?, ?, ?, ?, ?, 0, ?, " +
                    "'PROCESSING', 'MEDIUM', NOW())";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, transactionNo);
                pstmt.setInt(2, userId);
                pstmt.setString(3, fromCurrency.getCode());
                pstmt.setBigDecimal(4, amount);
                pstmt.setString(5, toCurrency.getCode());
                pstmt.setBigDecimal(6, resultAmount);
                pstmt.setBigDecimal(7, exchangeRate);
                pstmt.setBigDecimal(8, amount);

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(parentFrame,
                            String.format("兑换申请提交成功！\n\n" +
                                            "交易编号：%s\n" +
                                            "兑换金额：%s %s\n" +
                                            "获得金额：%s %s\n" +
                                            "汇率：%s\n" +
                                            "状态：处理中，请等待审核",
                                    transactionNo, amount, fromCurrency.getCode(),
                                    resultAmount, toCurrency.getCode(), exchangeRate));
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "兑换失败: " + e.getMessage());
        }
        return false;
    }

    /**
     * 执行境外汇款交易
     */
    public static boolean executeForeignRemittance(int userId, Currency fromCurrency, Currency toCurrency,
                                                   BigDecimal amount, BigDecimal convertedAmount,
                                                   BigDecimal exchangeRate, BigDecimal fee,
                                                   String recipientName, String recipientCountry,
                                                   String recipientBank, String recipientAccount,
                                                   String purpose, String swiftCode, String remarks,
                                                   JFrame parentFrame) {
        try {
            String transactionNo = generateTransactionNo("TRANSFER");
            BigDecimal total = amount.add(fee);

            String sql = "INSERT INTO transaction " +
                    "(transaction_no, user_id, type, from_currency, from_amount, " +
                    "to_currency, to_amount, exchange_rate, fee, total_amount, " +
                    "status, recipient_name, recipient_country, recipient_bank, " +
                    "recipient_account, risk_level, remark, create_time) " +
                    "VALUES (?, ?, 'TRANSFER', ?, ?, ?, ?, ?, ?, ?, " +
                    "'PROCESSING', ?, ?, ?, ?, 'MEDIUM', ?, NOW())";

            try (PreparedStatement pstmt = DB.getConn().prepareStatement(sql)) {
                pstmt.setString(1, transactionNo);
                pstmt.setInt(2, userId);
                pstmt.setString(3, fromCurrency.getCode());
                pstmt.setBigDecimal(4, amount);
                pstmt.setString(5, toCurrency.getCode());
                pstmt.setBigDecimal(6, convertedAmount);
                pstmt.setBigDecimal(7, exchangeRate);
                pstmt.setBigDecimal(8, fee);
                pstmt.setBigDecimal(9, total);
                pstmt.setString(10, recipientName);
                pstmt.setString(11, recipientCountry);
                pstmt.setString(12, recipientBank);
                pstmt.setString(13, recipientAccount);

                StringBuilder remarkBuilder = new StringBuilder();
                remarkBuilder.append("用途：").append(purpose);
                if (swiftCode != null && !swiftCode.trim().isEmpty()) {
                    remarkBuilder.append("，SWIFT：").append(swiftCode.trim());
                }
                if (remarks != null && !remarks.trim().isEmpty()) {
                    remarkBuilder.append("，备注：").append(remarks.trim());
                }

                pstmt.setString(14, remarkBuilder.toString());

                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(parentFrame,
                            String.format("汇款申请提交成功！\n\n" +
                                            "交易编号：%s\n" +
                                            "汇款金额：%s %s\n" +
                                            "兑换金额：%s %s\n" +
                                            "汇率：%.6f\n" +
                                            "手续费：%s %s\n" +
                                            "总金额：%s %s\n" +
                                            "状态：处理中，请等待审核\n\n" +
                                            "预计1-3个工作日到账",
                                    transactionNo,
                                    amount, fromCurrency.getCode(),
                                    convertedAmount, toCurrency.getCode(),
                                    exchangeRate,
                                    fee, fromCurrency.getCode(),
                                    total, fromCurrency.getCode()));
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "提交失败: " + e.getMessage());
        }
        return false;
    }
}