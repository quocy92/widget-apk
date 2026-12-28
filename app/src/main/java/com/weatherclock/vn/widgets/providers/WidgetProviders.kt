package com.weatherclock.vn.widgets.providers

import com.weatherclock.vn.widgets.render.WidgetKind

// Tab indices: 0 = Đồng hồ, 1 = Lịch, 2 = Thời tiết, 3 = Widget, 4 = Cài đặt
class SonThuyWidgetProvider : BaseAppWidgetProvider(WidgetKind.SON_THUY, 0)
class Glass3DClockWidgetProvider : BaseAppWidgetProvider(WidgetKind.GLASS_3D, 0)
class WeatherClockWidgetProvider : BaseAppWidgetProvider(WidgetKind.WEATHER_CLOCK, 2)
class FutureLuxuryWidgetProvider : BaseAppWidgetProvider(WidgetKind.FUTURE_LUXURY, 0)
class TetClockWidgetProvider : BaseAppWidgetProvider(WidgetKind.TET_CLOCK, 1)
class VietnamMapWidgetProvider : BaseAppWidgetProvider(WidgetKind.VN_MAP, 2)
class RobotFutureWidgetProvider : BaseAppWidgetProvider(WidgetKind.ROBOT_FUTURE, 0)
class CombinedCalendarWidgetProvider : BaseAppWidgetProvider(WidgetKind.COMBINED_CALENDAR, 1)
class MonthlyCalendarWidgetProvider : BaseAppWidgetProvider(WidgetKind.MONTHLY_CALENDAR, 1)
class CompactCalendarWidgetProvider : BaseAppWidgetProvider(WidgetKind.COMPACT_CALENDAR, 1)
class TodayCardWidgetProvider : BaseAppWidgetProvider(WidgetKind.TODAY_CARD, 1)
class BatteryWidgetProvider : BaseAppWidgetProvider(WidgetKind.BATTERY, 4)
class SystemWidgetProvider : BaseAppWidgetProvider(WidgetKind.SYSTEM, 4)
class CountdownSingleWidgetProvider : BaseAppWidgetProvider(WidgetKind.COUNTDOWN_SINGLE, 1)
class CountdownListWidgetProvider : BaseAppWidgetProvider(WidgetKind.COUNTDOWN_LIST, 1)
class QrPaymentWidgetProvider : BaseAppWidgetProvider(WidgetKind.QR_PAYMENT, 0)
class Photo2x2WidgetProvider : BaseAppWidgetProvider(WidgetKind.PHOTO_2X2, 3)
class Photo4x2WidgetProvider : BaseAppWidgetProvider(WidgetKind.PHOTO_4X2, 3)
class Photo4x4WidgetProvider : BaseAppWidgetProvider(WidgetKind.PHOTO_4X4, 3)
