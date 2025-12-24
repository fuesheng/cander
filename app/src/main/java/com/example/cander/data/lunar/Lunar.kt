package com.example.cander.data.lunar

import java.time.LocalDate
import java.time.ZoneId
import java.util.*

object Lunar {
    /* 公历节日 */
    private val solarFest = mapOf(
        "0101" to "元旦",
        "0214" to "情人节",
        "0308" to "妇女节",
        "0501" to "劳动节",
        "1001" to "国庆节",
        "1225" to "圣诞节"
    )

    /* 农历节日 */
    private val lunarFest = mapOf(
        "正月初一" to "春节",
        "正月十五" to "元宵节",
        "五月初五" to "端午节",
        "八月十五" to "中秋节",
        "九月初九" to "重阳节"
    )

    /* 生肖 */
    private val zodiac = arrayOf(
        "鼠", "牛", "虎", "兔", "龙", "蛇",
        "马", "羊", "猴", "鸡", "狗", "猪"
    )

    /* 对外唯一接口：节日优先 > 简化农历 */
    fun solarToLunarShort(date: LocalDate): String {
        val lunar = solarToLunar(date)
        val key = "${date.monthValue.toString().padStart(2, '0')}${date.dayOfMonth.toString().padStart(2, '0')}"
        return solarFest[key] ?: lunarFest[lunar] ?: lunar.substringAfterLast("月")
    }

    /* 年份生肖 */
    fun zodiacYear(year: Int): String = zodiac[(year - 4) % 12]

    /* 你原来的完整农历转换（不改动） */
    fun solarToLunar(date: LocalDate): String {
        val cal = Calendar.getInstance().apply {
            time = Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant())
        }
        val y = cal[Calendar.YEAR]
        val m = cal[Calendar.MONTH] + 1
        val d = cal[Calendar.DAY_OF_MONTH]
        val (ly, lm, ld, leap) = lunarDate(y, m, d)
        val leapStr = if (leap) "闰" else ""
        return "${leapStr}月${numCn(ld)}"
    }

    private fun numCn(n: Int): String = when (n) {
        1 -> "初一"
        2 -> "初二"
        3 -> "初三"
        4 -> "初四"
        5 -> "初五"
        6 -> "初六"
        7 -> "初七"
        8 -> "初八"
        9 -> "初九"
        10 -> "初十"
        11 -> "十一"
        12 -> "十二"
        13 -> "十三"
        14 -> "十四"
        15 -> "十五"
        16 -> "十六"
        17 -> "十七"
        18 -> "十八"
        19 -> "十九"
        20 -> "二十"
        21 -> "廿一"
        22 -> "廿二"
        23 -> "廿三"
        24 -> "廿四"
        25 -> "廿五"
        26 -> "廿六"
        27 -> "廿七"
        28 -> "廿八"
        29 -> "廿九"
        30 -> "三十"
        else -> "$n"
    }

    private data class LunarDate(val year: Int, val month: Int, val day: Int, val leap: Boolean)
    private fun lunarDate(y: Int, m: Int, d: Int): LunarDate {
        val base = Calendar.getInstance().apply { set(1900, 0, 31) }
        val obj = Calendar.getInstance().apply { set(y, m - 1, d) }
        var offset = ((obj.timeInMillis - base.timeInMillis) / 86400000).toInt()
        val info = lunarInfoTable
        var ly = 1900
        while (ly < 2050 && offset > 0) {
            val days = yearDays(ly, info)
            offset -= days
            if (offset < 0) {
                offset += days
                break
            }
            ly++
        }
        val leap = leapMonth(ly, info)
        var lm = 1
        var isLeap = false
        while (lm < 13 && offset > 0) {
            val days = when {
                leap > 0 && lm == leap + 1 -> {
                    if (!isLeap) {
                        isLeap = true
                        leapDays(ly, info)
                    } else {
                        isLeap = false
                        monthDays(ly, lm, info)
                    }
                }
                else -> monthDays(ly, lm, info)
            }
            offset -= days
            if (offset < 0) {
                offset += days
                break
            }
            if (isLeap && lm == leap + 1) isLeap = false else lm++
        }
        return LunarDate(ly, lm, offset + 1, isLeap)
    }
    private fun leapMonth(year: Int, info: IntArray) = info[year - 1900] and 0xf
    private fun leapDays(year: Int, info: IntArray) = if (leapMonth(year, info) != 0) 29 + (info[year - 1900] shr 16 and 1) else 0
    private fun monthDays(year: Int, month: Int, info: IntArray) = 29 + (info[year - 1900] shr (16 - month) and 1)
    private fun yearDays(year: Int, info: IntArray): Int {
        var sum = 348
        for (shift in 0..15) {
            if (info[year - 1900] and (0x8000 shr shift) != 0) sum++
        }
        return sum + leapDays(year, info)
    }
    private val lunarInfoTable = intArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2,
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977,
        0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970,
        0x06566, 0x0d4a0, 0x0ea50, 0x06e95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950,
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557,
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5d0, 0x14573, 0x052d0, 0x0a9a8, 0x0e950, 0x06aa0,
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0,
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b5a0, 0x195a6,
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570,
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x055c0, 0x0ab60, 0x096d5, 0x092e0,
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5,
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930,
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530,
        0x05aa0, 0x076a3, 0x096d0, 0x04bd7, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45,
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0
    )
}