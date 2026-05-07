package com.campus.runner.common.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 地理位置工具类
 * 使用 Haversine 公式计算两点间的地球表面距离
 */
public class LocationUtils {

    /**
     * 地球平均半径（单位：米）
     */
    private static final double EARTH_RADIUS = 6371000;

    /**
     * 私有构造函数，防止实例化
     */
    private LocationUtils() {
    }

    /**
     * 计算两点间的距离（使用 Haversine 公式）
     *
     * @param lat1 第一个点的纬度
     * @param lon1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lon2 第二个点的经度
     * @return 两点间的距离（单位：米）
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // 将度数转换为弧度
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double radLon1 = Math.toRadians(lon1);
        double radLon2 = Math.toRadians(lon2);

        // Haversine 公式
        double dLat = radLat2 - radLat1;
        double dLon = radLon2 - radLon1;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2)
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }

    /**
     * 计算两点间的距离（使用 BigDecimal 参数）
     *
     * @param lat1 第一个点的纬度
     * @param lon1 第一个点的经度
     * @param lat2 第二个点的纬度
     * @param lon2 第二个点的经度
     * @return 两点间的距离（单位：米），保留2位小数
     */
    public static BigDecimal calculateDistance(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            return BigDecimal.valueOf(-1);
        }
        double distance = calculateDistance(
                lat1.doubleValue(),
                lon1.doubleValue(),
                lat2.doubleValue(),
                lon2.doubleValue()
        );
        return BigDecimal.valueOf(distance).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 格式化距离显示
     *
     * @param distance 距离（单位：米）
     * @return 格式化后的距离字符串
     */
    public static String formatDistance(double distance) {
        if (distance < 0) {
            return "未知";
        }
        if (distance < 1000) {
            return String.format("%.0f米", distance);
        } else {
            return String.format("%.1f公里", distance / 1000);
        }
    }

    /**
     * 格式化距离显示（使用 BigDecimal）
     *
     * @param distance 距离（单位：米）
     * @return 格式化后的距离字符串
     */
    public static String formatDistance(BigDecimal distance) {
        if (distance == null) {
            return "未知";
        }
        return formatDistance(distance.doubleValue());
    }

    /**
     * 检查坐标是否有效
     *
     * @param latitude  纬度
     * @param longitude 经度
     * @return 是否有效
     */
    public static boolean isValidCoordinate(double latitude, double longitude) {
        return latitude >= -90 && latitude <= 90 && longitude >= -180 && longitude <= 180;
    }

    /**
     * 检查坐标是否有效（使用 BigDecimal）
     *
     * @param latitude  纬度
     * @param longitude 经度
     * @return 是否有效
     */
    public static boolean isValidCoordinate(BigDecimal latitude, BigDecimal longitude) {
        if (latitude == null || longitude == null) {
            return false;
        }
        return isValidCoordinate(latitude.doubleValue(), longitude.doubleValue());
    }
}
