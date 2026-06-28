package com.canteen.common.util;

public class DataMaskingUtil {

    public static String maskPhone(String phone) {
        if (phone == null || phone.length() < 7) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }

    public static String maskName(String name) {
        if (name == null || name.isEmpty()) return name;
        if (name.length() <= 2) return name.charAt(0) + "*";
        return name.charAt(0) + "*" + name.substring(2);
    }

    public static String maskEmployeeNo(String employeeNo) {
        if (employeeNo == null || employeeNo.length() < 4) return employeeNo;
        return employeeNo.substring(0, 3) + "***";
    }
}
