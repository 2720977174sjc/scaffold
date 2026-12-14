package com.aurora.scaffold.common.util;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;

/**
 * 工具箱
 */
public  class Toolbox {
    /**
     * 获取客户端IP地址
     * @param request HttpServletRequest对象
     * @return 客户端IP地址
     */
    public static String getClientIP(HttpServletRequest request) {
        // 处理常见的代理头
        String[] headers = {
                "X-Forwarded-For",
                "X-Real-IP",
                "Proxy-Client-IP",
                "WL-Proxy-Client-IP",
                "HTTP_X_FORWARDED_FOR",
                "HTTP_X_FORWARDED",
                "HTTP_X_CLUSTER_CLIENT_IP",
                "HTTP_CLIENT_IP",
                "HTTP_FORWARDED_FOR",
                "HTTP_FORWARDED",
                "HTTP_VIA",
                "REMOTE_ADDR"
        };

        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                // X-Forwarded-For可能包含多个IP，取第一个
                if ("X-Forwarded-For".equalsIgnoreCase(header)) {
                    String[] ips = ip.split(",");
                    for (String singleIp : ips) {
                        singleIp = singleIp.trim();
                        // 排除私有地址
                        if (!isPrivateAddress(singleIp)) {
                            return singleIp;
                        }
                    }
                } else if (!isPrivateAddress(ip)) {
                    return ip;
                }
            }
        }

        // 最后使用remote address
        return request.getRemoteAddr();
    }


    /**
     * 将单元格值转换为字符串
     *
     * @param cell 单元格
     * @return 字符串值
     */
    public static String getCellValueAsString(Cell cell) {
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // 处理数字类型，避免科学计数法
                    DataFormatter dataFormatter = new DataFormatter();
                    return dataFormatter.formatCellValue(cell);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    /**
     * 检查IP地址是否为私有地址
     *
     * @param ipAddress IP地址
     * @return 如果是私有地址则返回true，否则返回false
     */
    private static boolean isPrivateAddress(String ipAddress) {
        if (ipAddress == null || ipAddress.isEmpty()) {
            return true;
        }
        // 检查是否为私有地址
        return ipAddress.startsWith("10.") ||
                ipAddress.startsWith("172.") &&
                        ipAddress.substring(4).matches("^1[6-9]|2[0-9]|3[01]\\.\\d+.*") ||
                ipAddress.startsWith("192.168.");
    }

}
