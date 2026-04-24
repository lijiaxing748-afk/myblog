package com.myBlog.Util;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.Week;

import java.util.Date;

public class DateUtil {
    public static String getCurrentDateString(){
        return cn.hutool.core.date.DateUtil.format(new Date(),"yyyy-MM-dd HH:mm:ss");
    }
    public static String getCurrentWeek() {
        Week week = cn.hutool.core.date.DateUtil.dayOfWeekEnum(new Date());
        return week.toChinese();
    }
    public static long getDaysBetween(Date startDate, Date endDate) {
        return cn.hutool.core.date.DateUtil.between(startDate,endDate, DateUnit.DAY);
    }
}
