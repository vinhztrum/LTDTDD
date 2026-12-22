package com.nhom9.dtdd

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import java.text.NumberFormat
import java.util.Locale

class AdminHomeActivity : AppCompatActivity() {
    private val green get() = ContextCompat.getColor(this, R.color.primary_green)
    private val darkGreen get() = ContextCompat.getColor(this, R.color.primary_green_dark)
    private val mint get() = ContextCompat.getColor(this, R.color.primary_green_light)
    private val bg get() = ContextCompat.getColor(this, R.color.bg_screen)
    private val ink get() = ContextCompat.getColor(this, R.color.text_primary)
    private val muted get() = ContextCompat.getColor(this, R.color.text_secondary)
    private val border get() = ContextCompat.getColor(this, R.color.border_light)

    private var current = "dashboard"
    private var userId = "U002"
    private var propertyId = "NT001"
    private var roomId = ""
    private var maintenanceId = ""
    private var editing = false

    private lateinit var root: LinearLayout
    private lateinit var body: LinearLayout

    private val money = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AdminStore.init(this)
        MotelRepository.init(this)

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (current == "dashboard") {
                        finish()
                    } else {
                        show(parentRoute(current))
                    }
                }
            }
        )

        show("dashboard")
    }

    override fun onResume() {
        super.onResume()
        CloudSyncManager.startAutoSync(this) {
            if (current !in setOf("accountForm", "propertyForm", "changePassword")) {
                show(current)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        CloudSyncManager.stopAutoSync()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun shape(
        color: Int,
        radius: Int = 16,
        stroke: Int = Color.TRANSPARENT
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != Color.TRANSPARENT) {
                setStroke(dp(1), stroke)
            }
        }
    }

    private fun layout(horizontal: Boolean = false) =
        LinearLayout(this).apply {
            orientation = if (horizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        }

    private fun text(
        value: String,
        size: Float = 15f,
        bold: Boolean = false,
        color: Int = ink
    ): TextView {
        return TextView(this).apply {
            this.text = value
            textSize = size
            setTextColor(color)
            if (bold) {
                setTypeface(null, Typeface.BOLD)
            }
            includeFontPadding = true
            setLineSpacing(dp(2).toFloat(), 1.04f)
        }
    }

    private fun card(
        parent: LinearLayout,
        padding: Int = 16
    ): LinearLayout {
        val c = layout().apply {
            setBackgroundResource(R.drawable.bg_card_rounded16)
            elevation = dp(1).toFloat()
            setPadding(dp(padding), dp(padding), dp(padding), dp(padding))
        }
        parent.addView(
            c,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(12)
            }
        )
        return c
    }

    private fun heading(value: String) {
        body.addView(
            text(value, 16.5f, true),
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(10)
                bottomMargin = dp(10)
            }
        )
    }

    private fun pageBannerTitle(titleStr: String, subtitleStr: String) {
        body.addView(text(titleStr, 21f, true))
        body.addView(
            text(subtitleStr, 12.5f, false, muted),
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(2)
                bottomMargin = dp(14)
            }
        )
    }

    private fun paragraph(
        parent: LinearLayout,
        value: String
    ) {
        parent.addView(
            text(value, 13f, false, muted),
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(4)
            }
        )
    }

    private fun button(
        parent: LinearLayout,
        title: String,
        secondary: Boolean = false,
        action: () -> Unit
    ) {
        val b = TextView(this).apply {
            text = title
            textSize = 15f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(if (secondary) green else Color.WHITE)
            setBackgroundResource(
                if (secondary) R.drawable.bg_btn_outline else R.drawable.bg_btn_primary
            )
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

        parent.addView(
            b,
            LinearLayout.LayoutParams(-1, dp(50)).apply {
                topMargin = dp(8)
                bottomMargin = dp(4)
            }
        )
    }

    private fun symbolFor(value: String): String {
        return when {
            value.contains("tài khoản", true) ||
                value.contains("quản trị", true) ||
                value.contains("ADMIN", true) ||
                value.contains("CHU_TRO", true) ||
                value.contains("KHACH_THUE", true) -> "👤"
            value.contains("nhà trọ", true) -> "🏢"
            value.contains("phòng", true) -> "🏠"
            value.contains("thuê", true) -> "🔑"
            value.contains("hóa đơn", true) -> "🧾"
            value.contains("doanh thu", true) ||
                value.contains("báo cáo", true) ||
                value.contains("lấp đầy", true) -> "📊"
            value.contains("bảo trì", true) ||
                value.contains("sửa chữa", true) -> "🔧"
            value.contains("thông báo", true) -> "🔔"
            value.contains("quyền", true) -> "🛡️"
            value.contains("nhật ký", true) -> "📋"
            value.contains("hồ sơ", true) -> "🪪"
            else -> "✨"
        }
    }

    private fun localizeStatus(raw: String): String {
        return when (raw.uppercase(Locale.ROOT)) {
            "PAID" -> "Đã đóng"
            "PENDING" -> "Chờ đóng"
            "OVERDUE" -> "Quá hạn"
            "EMPTY" -> "Phòng trống"
            "URGENT" -> "Khẩn cấp"
            "NEW" -> "Mới gửi"
            "FIXING" -> "Đang sửa"
            "DONE" -> "Hoàn thành"
            else -> raw
        }
    }

    private fun statusChipView(rawStatus: String): TextView {
        val label = localizeStatus(rawStatus)
        val upper = rawStatus.uppercase(Locale.ROOT)
        val (bgRes, textColorRes) = when {
            upper == "OVERDUE" || upper == "URGENT" ||
                label.contains("khóa", true) || label.contains("quá hạn", true) ->
                R.drawable.bg_pill_red to R.color.pill_red_text

            upper == "PENDING" || upper == "NEW" ||
                label.contains("ngừng", true) || label.contains("chờ", true) ->
                R.drawable.bg_pill_yellow to R.color.pill_yellow_text

            upper == "FIXING" || label.contains("chi tiết", true) || label.contains("sửa", true) ->
                R.drawable.bg_pill_blue to R.color.pill_blue_text

            upper == "EMPTY" ->
                R.drawable.bg_emphasis_badge to R.color.text_secondary

            else ->
                R.drawable.bg_pill_green to R.color.pill_green_text
        }

        return text(label, 11.5f, true, ContextCompat.getColor(this, textColorRes)).apply {
            setBackgroundResource(bgRes)
            setPadding(dp(11), dp(4), dp(11), dp(4))
        }
    }

    private fun entry(
        parent: LinearLayout,
        title: String,
        subtitle: String,
        status: String = "",
        onClick: () -> Unit
    ) {
        val selectableBg = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackground, selectableBg, true)

        val c = card(parent, 14).apply {
            if (selectableBg.resourceId != 0) {
                foreground = ContextCompat.getDrawable(this@AdminHomeActivity, selectableBg.resourceId)
            }
        }

        val row = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        c.addView(row)

        val iconView = text(symbolFor(title), 19f, false, green).apply {
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_badge_room)
        }
        row.addView(iconView, LinearLayout.LayoutParams(dp(44), dp(44)))

        val content = layout().apply {
            setPadding(dp(12), 0, dp(8), 0)
        }
        row.addView(content, LinearLayout.LayoutParams(0, -2, 1f))

        content.addView(text(title, 15f, true))
        if (subtitle.isNotEmpty()) {
            paragraph(content, subtitle)
        }

        if (status.isNotEmpty()) {
            row.addView(
                statusChipView(status),
                LinearLayout.LayoutParams(-2, -2).apply {
                    rightMargin = dp(6)
                }
            )
        }

        val arrow = text("›", 22f, true, green).apply {
            gravity = Gravity.CENTER
        }
        row.addView(arrow, LinearLayout.LayoutParams(dp(18), dp(36)))

        c.isClickable = true
        c.isFocusable = true
        c.setOnClickListener { onClick() }
    }

    private fun detailRow(
        parent: LinearLayout,
        title: String,
        value: String
    ) {
        val row = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(10), 0, dp(10))
        }
        parent.addView(row)

        row.addView(
            text(title, 13.5f, false, muted),
            LinearLayout.LayoutParams(0, -2, 1f)
        )

        row.addView(
            text(value, 14f, true).apply {
                gravity = Gravity.END
            },
            LinearLayout.LayoutParams(0, -2, 1.4f)
        )

        parent.addView(
            View(this).apply { setBackgroundColor(border) },
            LinearLayout.LayoutParams(-1, dp(1))
        )
    }

    private fun input(
        parent: LinearLayout,
        title: String,
        value: String = "",
        numeric: Boolean = false
    ): EditText {
        val box = layout().apply {
            setBackgroundResource(R.drawable.bg_card_input)
            setPadding(dp(16), dp(10), dp(16), dp(10))
        }
        box.addView(text(title, 11.5f, false, muted))

        val e = EditText(this).apply {
            setText(value)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(ink)
            setSingleLine(true)
            background = null
            setPadding(0, dp(3), 0, 0)
            if (numeric) {
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
        }
        box.addView(e, LinearLayout.LayoutParams(-1, dp(34)))

        parent.addView(
            box,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(12)
            }
        )
        return e
    }

    private fun styledSpinner(parent: LinearLayout, label: String, items: List<String>, selectedIndex: Int): Spinner {
        val box = layout().apply {
            setBackgroundResource(R.drawable.bg_card_input)
            setPadding(dp(16), dp(10), dp(12), dp(6))
        }
        box.addView(text(label, 11.5f, false, muted))

        val spinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@AdminHomeActivity,
                android.R.layout.simple_spinner_dropdown_item,
                items
            )
            setSelection(selectedIndex.coerceAtLeast(0))
        }
        box.addView(spinner, LinearLayout.LayoutParams(-1, dp(42)))

        parent.addView(
            box,
            LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(14)
            }
        )
        return spinner
    }

    private fun search(
        parent: LinearLayout,
        onChange: (String) -> Unit
    ) {
        val e = EditText(this).apply {
            hint = "🔎  Nhập tên, email, số phòng hoặc từ khóa..."
            textSize = 13.5f
            setTextColor(ink)
            setSingleLine(true)
            setPadding(dp(16), 0, dp(16), 0)
            setBackgroundResource(R.drawable.bg_card_input)
        }
        parent.addView(
            e,
            LinearLayout.LayoutParams(-1, dp(48)).apply {
                bottomMargin = dp(10)
            }
        )

        e.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                onChange(s.toString())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun confirm(
        message: String,
        onYes: () -> Unit
    ) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận thao tác")
            .setMessage(message)
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xác nhận") { _, _ -> onYes() }
            .show()
    }

    private fun info(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Thông báo hệ thống")
            .setMessage(message)
            .setPositiveButton("Đóng", null)
            .show()
    }

    private fun price(value: Long): String = "${money.format(value)}đ"

    private fun finishAction(
        message: String,
        destination: String
    ) {
        AdminStore.writeAudit(this, message)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        show(destination)
    }

    private fun title(page: String): String {
        return mapOf(
            "dashboard" to "Tổng quan hệ thống",
            "accounts" to "Quản lý tài khoản",
            "accountDetail" to "Chi tiết tài khoản",
            "accountForm" to "Biểu mẫu tài khoản",
            "accountLock" to "Trạng thái tài khoản",
            "properties" to "Quản lý khu nhà trọ",
            "propertyDetail" to "Chi tiết khu nhà trọ",
            "propertyForm" to "Biểu mẫu khu nhà trọ",
            "rooms" to "Giám sát phòng trọ",
            "tenants" to "Danh sách khách thuê",
            "tenantDetail" to "Hồ sơ khách thuê",
            "invoices" to "Giám sát hóa đơn",
            "invoiceDetail" to "Chi tiết hóa đơn",
            "maintenance" to "Giám sát bảo trì",
            "maintenanceDetail" to "Chi tiết yêu cầu bảo trì",
            "reports" to "Báo cáo & Thống kê",
            "reportExport" to "Xuất báo cáo dữ liệu",
            "notifications" to "Thông báo hệ thống",
            "roles" to "Phân quyền vai trò",
            "audit" to "Nhật ký hoạt động",
            "settings" to "Cài đặt hệ thống",
            "profile" to "Hồ sơ Quản trị viên",
            "changePassword" to "Đổi mật khẩu Admin",
            "logout" to "Đăng xuất hệ thống",
            "empty" to "Tính năng mở rộng"
        )[page] ?: "Quản trị hệ thống"
    }

    private fun subtitleFor(page: String): String {
        return mapOf(
            "dashboard" to "Giám sát toàn bộ chuỗi nhà trọ, người dùng và doanh thu",
            "accounts" to "Quản lý quyền truy cập Chủ trọ, Khách thuê & Admin",
            "properties" to "Quản lý các cơ sở lưu trú trong hệ sinh thái Nhà Trọ Xanh",
            "reports" to "Tổng hợp chỉ số lấp đầy, dòng tiền và hiệu suất thu phí",
            "settings" to "Phân quyền bảo mật, nhật ký kiểm toán và cấu hình"
        )[page] ?: "Hệ thống quản trị trung tâm · Nhà Trọ Xanh"
    }

    private fun isTopLevelTab(page: String): Boolean =
        page in setOf("dashboard", "properties", "accounts", "reports", "settings")

    private fun parentRoute(page: String): String =
        when (page) {
            "accountDetail", "accountForm" -> "accounts"
            "accountLock" -> "accountDetail"
            "propertyDetail", "propertyForm", "rooms", "tenants" -> "properties"
            "tenantDetail" -> "tenants"
            "invoiceDetail" -> "invoices"
            "maintenanceDetail" -> "maintenance"
            "reportExport" -> "reports"
            "roles", "audit", "profile" -> "settings"
            "changePassword", "logout" -> "profile"
            else -> "dashboard"
        }

    private fun show(page: String) {
        current = page

        root = layout().apply {
            setBackgroundColor(bg)
        }
        setContentView(root)

        // =============================================================
        // UNIFIED 58dp EMERALD TOP APP BAR (Matches Landlord & Tenant!)
        // =============================================================
        val topBar = RelativeLayout(this).apply {
            setBackgroundResource(R.drawable.bg_topbar_emerald)
            elevation = dp(3).toFloat()
            setPadding(dp(16), 0, dp(16), 0)
        }
        root.addView(topBar, LinearLayout.LayoutParams(-1, dp(58)))

        val leftCluster = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = RelativeLayout.LayoutParams(-2, -2).apply {
                addRule(RelativeLayout.ALIGN_PARENT_START)
                addRule(RelativeLayout.CENTER_VERTICAL)
            }
        }

        if (isTopLevelTab(page)) {
            val logoBox = FrameLayout(this).apply {
                setBackgroundResource(R.drawable.bg_logo_gold)
            }
            val logoIcon = ImageView(this).apply {
                setImageResource(R.drawable.ic_brand_house)
                imageTintList = ColorStateList.valueOf(darkGreen)
            }
            logoBox.addView(
                logoIcon,
                FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER)
            )
            leftCluster.addView(logoBox, LinearLayout.LayoutParams(dp(34), dp(34)))

            val brandTextCol = layout().apply {
                setPadding(dp(10), 0, 0, 0)
            }
            brandTextCol.addView(text("Nhà Trọ Xanh", 15.5f, true, Color.WHITE))
            brandTextCol.addView(
                text(
                    "QUẢN TRỊ VIÊN · ADMIN",
                    10.5f,
                    false,
                    ContextCompat.getColor(this, R.color.text_subtitle_on_green)
                )
            )
            leftCluster.addView(brandTextCol)
        } else {
            val backBtn = text("‹ Quay lại", 13f, true, Color.WHITE).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_topbar_pill)
                setPadding(dp(12), dp(6), dp(12), dp(6))
                setOnClickListener { show(parentRoute(page)) }
            }
            leftCluster.addView(backBtn)

            val subTitleCol = layout().apply {
                setPadding(dp(10), 0, 0, 0)
            }
            subTitleCol.addView(text(title(page), 15.5f, true, Color.WHITE))
            subTitleCol.addView(
                text(
                    "ADMIN · NHÀ TRỌ XANH",
                    10.5f,
                    false,
                    ContextCompat.getColor(this, R.color.text_subtitle_on_green)
                )
            )
            leftCluster.addView(subTitleCol)
        }
        topBar.addView(leftCluster)

        val rightCluster = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = RelativeLayout.LayoutParams(-2, -2).apply {
                addRule(RelativeLayout.ALIGN_PARENT_END)
                addRule(RelativeLayout.CENTER_VERTICAL)
            }
        }

        val bellBtn = ImageView(this).apply {
            setImageResource(R.drawable.ic_bell)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            setBackgroundResource(R.drawable.bg_topbar_pill)
            setPadding(dp(7), dp(7), dp(7), dp(7))
            contentDescription = "Thông báo"
            setOnClickListener { show("notifications") }
        }
        rightCluster.addView(
            bellBtn,
            LinearLayout.LayoutParams(dp(34), dp(34)).apply { rightMargin = dp(8) }
        )

        val logoutBtn = ImageView(this).apply {
            setImageResource(R.drawable.ic_logout)
            imageTintList = ColorStateList.valueOf(Color.WHITE)
            setBackgroundResource(R.drawable.bg_topbar_pill)
            setPadding(dp(7), dp(7), dp(7), dp(7))
            contentDescription = "Đăng xuất"
            setOnClickListener { show("logout") }
        }
        rightCluster.addView(logoutBtn, LinearLayout.LayoutParams(dp(34), dp(34)))
        topBar.addView(rightCluster)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        body = layout().apply {
            setPadding(dp(18), dp(18), dp(18), dp(24))
        }
        scroll.addView(body)

        if (isTopLevelTab(page)) {
            pageBannerTitle(title(page), subtitleFor(page))
        }

        when (page) {
            "dashboard" -> dashboard()
            "accounts" -> accounts()
            "accountDetail" -> accountDetail()
            "accountForm" -> accountForm()
            "accountLock" -> accountLock()
            "properties" -> properties()
            "propertyDetail" -> propertyDetail()
            "propertyForm" -> propertyForm()
            "rooms" -> rooms()
            "tenants" -> tenants()
            "tenantDetail" -> tenantDetail()
            "invoices" -> invoices()
            "invoiceDetail" -> invoiceDetail()
            "maintenance" -> maintenance()
            "maintenanceDetail" -> maintenanceDetail()
            "reports" -> reports()
            "reportExport" -> reportExport()
            "notifications" -> notifications()
            "roles" -> roles()
            "audit" -> audit()
            "settings" -> settings()
            "profile" -> profile()
            "changePassword" -> changePassword()
            "logout" -> logout()
            "empty" -> empty()
            else -> dashboard()
        }

        // Divider + Unified Vector-Pill Bottom Navigation Bar
        root.addView(
            View(this).apply { setBackgroundColor(border) },
            LinearLayout.LayoutParams(-1, dp(1))
        )
        bottomBar()
    }

    private fun bottomBar() {
        val bar = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(4), 0, dp(4), 0)
            setBackgroundColor(Color.WHITE)
            elevation = dp(8).toFloat()
        }
        root.addView(bar, LinearLayout.LayoutParams(-1, dp(66)))

        val items = listOf(
            Triple(R.drawable.ic_nav_overview, "Tổng quan", "dashboard"),
            Triple(R.drawable.ic_nav_rooms, "Nhà trọ", "properties"),
            Triple(R.drawable.ic_nav_accounts, "Tài khoản", "accounts"),
            Triple(R.drawable.ic_nav_reports, "Báo cáo", "reports"),
            Triple(R.drawable.ic_nav_settings, "Cài đặt", "settings")
        )

        val selectableBorderless = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackgroundBorderless, selectableBorderless, true)

        items.forEach { (iconRes, label, destination) ->
            val selected =
                current == destination ||
                    (destination == "accounts" && current.startsWith("account")) ||
                    (destination == "properties" && (current.startsWith("property") || current == "rooms" || current == "tenants" || current == "tenantDetail")) ||
                    (destination == "reports" && current.startsWith("report")) ||
                    (destination == "settings" && current in setOf("roles", "audit", "profile", "changePassword", "logout"))

            val item = layout().apply {
                gravity = Gravity.CENTER
                if (selectableBorderless.resourceId != 0) {
                    setBackgroundResource(selectableBorderless.resourceId)
                }
                setOnClickListener { show(destination) }
            }

            bar.addView(item, LinearLayout.LayoutParams(0, -1, 1f))

            val pillIcon = ImageView(this).apply {
                setImageResource(iconRes)
                setBackgroundResource(
                    if (selected) R.drawable.bg_nav_pill_active else R.drawable.bg_nav_pill_inactive
                )
                setPadding(dp(13), dp(4), dp(13), dp(4))
                imageTintList = ColorStateList.valueOf(
                    if (selected) green else ContextCompat.getColor(this@AdminHomeActivity, R.color.text_nav_inactive)
                )
            }
            item.addView(pillIcon, LinearLayout.LayoutParams(dp(48), dp(28)))

            item.addView(
                text(
                    label,
                    11f,
                    selected,
                    if (selected) green else ContextCompat.getColor(this, R.color.text_nav_inactive)
                ).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, dp(3), 0, 0)
                }
            )
        }
    }

    private fun metricRow(
        first: Pair<String, String>,
        second: Pair<String, String>
    ) {
        val row = layout(true)
        body.addView(row)

        listOf(first, second).forEachIndexed { index, pair ->
            val c = layout().apply {
                setPadding(dp(15), dp(15), dp(15), dp(15))
                setBackgroundResource(R.drawable.bg_card_rounded16)
                elevation = dp(1).toFloat()
            }

            row.addView(
                c,
                LinearLayout.LayoutParams(0, -2, 1f).apply {
                    leftMargin = if (index == 1) dp(6) else 0
                    rightMargin = if (index == 0) dp(6) else 0
                    bottomMargin = dp(12)
                }
            )

            val top = layout(true).apply {
                gravity = Gravity.CENTER_VERTICAL
            }
            c.addView(top)

            val icon = text(symbolFor(pair.first), 14f, true, green).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_badge_room)
            }
            top.addView(icon, LinearLayout.LayoutParams(dp(32), dp(32)))

            top.addView(
                text(pair.first, 12.5f, true, muted).apply {
                    setPadding(dp(8), 0, 0, 0)
                },
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            c.addView(
                text(pair.second, 22f, true, green),
                LinearLayout.LayoutParams(-1, -2).apply {
                    topMargin = dp(10)
                }
            )
        }
    }

    private fun dashboard() {
        val rooms = MotelRepository.rooms
        val gross = rooms.sumOf {
            it.totalBill(
                MotelRepository.electricPrice,
                MotelRepository.waterPrice,
                MotelRepository.serviceFee
            )
        }
        val paid = rooms
            .filter { it.status == "PAID" }
            .sumOf {
                it.totalBill(
                    MotelRepository.electricPrice,
                    MotelRepository.waterPrice,
                    MotelRepository.serviceFee
                )
            }

        // Unified Emerald Gradient Hero Banner (Matches Landlord & Tenant!)
        val hero = layout().apply {
            setBackgroundResource(R.drawable.bg_banner_green)
            elevation = dp(2).toFloat()
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }
        body.addView(
            hero,
            LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
        )

        hero.addView(
            text(
                "DOANH THU TOÀN HỆ THỐNG",
                11.5f,
                true,
                ContextCompat.getColor(this, R.color.text_subtitle_on_green)
            )
        )
        hero.addView(
            text(price(gross), 28f, true, Color.WHITE),
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(6)
                bottomMargin = dp(10)
            }
        )

        val percent = if (gross > 0L) {
            (paid.toDouble() / gross * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }

        val track = layout(true).apply {
            setBackgroundResource(R.drawable.bg_progress_banner_track)
            weightSum = 100f
        }
        track.addView(
            View(this).apply { setBackgroundResource(R.drawable.bg_progress_mint) },
            LinearLayout.LayoutParams(0, dp(9), percent.coerceAtLeast(2).toFloat())
        )
        hero.addView(track, LinearLayout.LayoutParams(-1, dp(9)))

        hero.addView(
            text(
                "Đã thu: ${price(paid)}  •  Còn lại: ${price(gross - paid)}",
                12.5f,
                false,
                ContextCompat.getColor(this, R.color.text_subtitle_on_green)
            ),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(10) }
        )

        metricRow(
            "Khu nhà trọ" to AdminStore.properties.size.toString(),
            "Tài khoản" to AdminStore.users.size.toString()
        )

        metricRow(
            "Tổng số phòng" to rooms.size.toString(),
            "Đang thuê" to rooms.count { it.status != "EMPTY" }.toString()
        )

        heading("Cảnh báo vận hành")

        val unpaid = rooms.count { it.status == "PENDING" || it.status == "OVERDUE" }
        entry(
            body,
            "Hóa đơn chưa thanh toán",
            "$unpaid phòng đang chờ đóng hoặc quá hạn",
            "PENDING"
        ) {
            show("invoices")
        }

        val repairing = MotelRepository.maintenanceList.count { it.status != "DONE" }
        entry(
            body,
            "Yêu cầu bảo trì đang mở",
            "$repairing sự cố cần theo dõi tiến độ",
            "FIXING"
        ) {
            show("maintenance")
        }

        heading("Lối tắt quản trị")

        listOf(
            Triple("Hồ sơ khách thuê", "Danh sách từng hàng · chạm để mở hồ sơ chi tiết", "tenants"),
            Triple("Quản lý tài khoản", "Phân quyền & khóa/mở tài khoản", "accounts"),
            Triple("Quản lý khu nhà trọ", "Danh sách cơ sở & giám sát phòng", "properties"),
            Triple("Báo cáo doanh thu", "Hiệu suất lấp đầy & xuất đối soát", "reports"),
            Triple("Nhật ký hoạt động", "Lịch sử thao tác quản trị (Audit Log)", "audit")
        ).forEach { (name, sub, destination) ->
            entry(body, name, sub) { show(destination) }
        }
    }

    private fun accounts() {
        val results = layout()

        search(body) { keyword ->
            results.removeAllViews()
            renderAccounts(results, keyword)
        }

        button(body, "+ Thêm tài khoản mới") {
            editing = false
            show("accountForm")
        }

        heading("Danh sách tài khoản (${AdminStore.users.size})")

        body.addView(results)
        renderAccounts(results, "")
    }

    private fun renderAccounts(
        container: LinearLayout,
        keyword: String
    ) {
        val items = AdminStore.users.filter {
            it.name.contains(keyword, true) ||
                it.email.contains(keyword, true) ||
                it.role.contains(keyword, true) ||
                it.phone.contains(keyword, true)
        }

        if (items.isEmpty()) {
            val c = card(container)
            c.addView(text("Không tìm thấy tài khoản", 16f, true))
            paragraph(c, "Vui lòng thử lại với từ khóa khác.")
            return
        }

        items.forEach { user ->
            val role = when (user.role) {
                "ADMIN" -> "Quản trị viên"
                "CHU_TRO" -> "Chủ trọ"
                "KHACH_THUE" -> "Khách thuê"
                else -> user.role
            }

            entry(
                container,
                user.name,
                "$role · ${user.email}",
                if (user.active) "Hoạt động" else "Đã khóa"
            ) {
                userId = user.id
                show("accountDetail")
            }
        }
    }

    private fun selectedUser(): AdminUser? =
        AdminStore.users.firstOrNull { it.id == userId }

    private fun accountDetail() {
        val user = selectedUser() ?: return empty()

        val c = card(body, 18)

        val row = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        c.addView(row)

        val initials = user.name.trim().split("\\s+".toRegex())
            .takeLast(2).joinToString("") { it.take(1).uppercase() }
        row.addView(
            text(initials.ifEmpty { "AD" }, 18f, true, green).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_avatar_large)
            },
            LinearLayout.LayoutParams(dp(56), dp(56))
        )

        val names = layout().apply {
            setPadding(dp(14), 0, 0, 0)
        }
        row.addView(names, LinearLayout.LayoutParams(0, -2, 1f))

        names.addView(text(user.name, 18.5f, true))
        paragraph(names, user.email)

        c.addView(
            statusChipView(if (user.active) "Hoạt động" else "Đã khóa"),
            LinearLayout.LayoutParams(-2, -2).apply {
                topMargin = dp(14)
                bottomMargin = dp(8)
            }
        )

        detailRow(c, "Mã định danh", user.id)
        detailRow(c, "Email đăng nhập", user.email)
        detailRow(c, "Số điện thoại", user.phone)
        detailRow(c, "Nhóm vai trò", user.role)

        if (user.role != "ADMIN") {
            button(body, "✎ Chỉnh sửa tài khoản") {
                editing = true
                show("accountForm")
            }

            button(
                body,
                if (user.active) "🔒 Khóa tài khoản này" else "🔓 Mở khóa tài khoản",
                true
            ) {
                show("accountLock")
            }
        } else {
            val note = card(body)
            paragraph(note, "Tài khoản Quản trị viên gốc được bảo vệ an toàn trên hệ thống.")
        }
    }

    private fun accountForm() {
        val user = if (editing) selectedUser() else null

        if (user?.role == "ADMIN") {
            info("Không chỉnh sửa quyền ADMIN gốc trong bản demo.")
            show("accounts")
            return
        }

        pageBannerTitle(
            if (editing) "Chỉnh sửa tài khoản" else "Thêm tài khoản mới",
            "Cấp quyền truy cập cho Chủ trọ hoặc Khách thuê"
        )

        val name = input(body, "Họ và tên người dùng", user?.name ?: "")
        val email = input(body, "Địa chỉ Email", user?.email ?: "")
        val phone = input(body, "Số điện thoại liên hệ", user?.phone ?: "")

        val roles = listOf("CHU_TRO", "KHACH_THUE")
        val roleLabels = listOf("Chủ trọ (CHU_TRO)", "Khách thuê (KHACH_THUE)")
        val spinner = styledSpinner(
            body,
            "Vai trò trên hệ thống",
            roleLabels,
            roles.indexOf(user?.role).coerceAtLeast(0)
        )

        button(body, "Lưu thông tin tài khoản") {
            val n = name.text.toString().trim()
            val e = email.text.toString().trim()
            val p = phone.text.toString().trim()

            if (n.length < 2) {
                name.error = "Họ tên tối thiểu 2 ký tự"
                return@button
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                email.error = "Email không hợp lệ"
                return@button
            }
            if (AdminStore.users.any { it.email.equals(e, true) && it.id != user?.id }) {
                email.error = "Email đã tồn tại"
                return@button
            }

            if (user == null) {
                AdminStore.users.add(
                    AdminUser(
                        "U" + System.currentTimeMillis().toString().takeLast(6),
                        n,
                        e,
                        p,
                        roles[spinner.selectedItemPosition]
                    )
                )
            } else {
                user.name = n
                user.email = e
                user.phone = p
                user.role = roles[spinner.selectedItemPosition]
            }

            AdminStore.save(this)
            finishAction("Đã lưu tài khoản $n", "accounts")
        }
    }

    private fun accountLock() {
        val user = selectedUser() ?: return empty()

        if (user.role == "ADMIN") {
            info("Không thể khóa tài khoản ADMIN.")
            show("accounts")
            return
        }

        val actionName = if (user.active) "khóa" else "mở khóa"

        val c = card(body, 18)
        c.addView(text("Xác nhận $actionName tài khoản ${user.name}?", 17.5f, true))
        paragraph(
            c,
            "Toàn bộ dữ liệu lịch sử được bảo toàn, hệ thống chỉ cập nhật quyền đăng nhập của người dùng và ghi vào Nhật ký hoạt động."
        )

        button(body, "Xác nhận $actionName tài khoản") {
            confirm("Bạn chắc chắn muốn $actionName tài khoản ${user.name}?") {
                user.active = !user.active
                AdminStore.save(this)
                finishAction("Đã $actionName tài khoản ${user.name}", "accountDetail")
            }
        }

        button(body, "Quay lại", true) {
            show("accountDetail")
        }
    }

    private fun selectedProperty(): AdminProperty? =
        AdminStore.properties.firstOrNull { it.id == propertyId }

    private fun properties() {
        val results = layout()

        search(body) { keyword ->
            results.removeAllViews()
            renderProperties(results, keyword)
        }

        button(body, "+ Thêm khu nhà trọ mới") {
            editing = false
            show("propertyForm")
        }

        heading("Chuỗi cơ sở nhà trọ (${AdminStore.properties.size})")
        body.addView(results)
        renderProperties(results, "")

        heading("Giám sát vận hành trực tiếp")
        entry(body, "Giám sát sơ đồ phòng trọ", "${MotelRepository.rooms.size} phòng đang quản lý") {
            show("rooms")
        }
        entry(body, "Tra cứu danh sách khách thuê", "Hồ sơ & liên hệ khách đang lưu trú") {
            show("tenants")
        }
        entry(body, "Giám sát hóa đơn & công nợ", "Đối soát hóa đơn điện, nước, tiền phòng") {
            show("invoices")
        }
        entry(body, "Giám sát tiến độ bảo trì", "Theo dõi xử lý sự cố kỹ thuật tại phòng") {
            show("maintenance")
        }
    }

    private fun renderProperties(
        container: LinearLayout,
        keyword: String
    ) {
        val items = AdminStore.properties.filter {
            it.name.contains(keyword, true) || it.address.contains(keyword, true)
        }

        if (items.isEmpty()) {
            val c = card(container)
            c.addView(text("Không tìm thấy cơ sở nhà trọ", 15.5f, true))
            paragraph(c, "Hãy thử tìm với tên hoặc địa chỉ khác.")
            return
        }

        items.forEach { property ->
            entry(
                container,
                property.name,
                "Mã ${property.id} · ${property.address}",
                if (property.active) "Hoạt động" else "Tạm ngừng"
            ) {
                propertyId = property.id
                show("propertyDetail")
            }
        }
    }

    private fun propertyDetail() {
        val property = selectedProperty() ?: return empty()

        val owner = AdminStore.users.firstOrNull {
            it.id == property.ownerId
        }?.name ?: "Chưa phân công"

        val c = card(body, 18)
        c.addView(text(property.name, 20f, true))
        c.addView(
            statusChipView(if (property.active) "Hoạt động" else "Tạm ngừng"),
            LinearLayout.LayoutParams(-2, -2).apply {
                topMargin = dp(8)
                bottomMargin = dp(8)
            }
        )
        detailRow(c, "Mã cơ sở", property.id)
        detailRow(c, "Địa chỉ", property.address)
        detailRow(c, "Chủ trọ phụ trách", owner)

        button(body, "✎ Chỉnh sửa thông tin cơ sở") {
            editing = true
            show("propertyForm")
        }

        if (property.id == "NT001") {
            button(body, "Giám sát danh sách phòng", true) {
                show("rooms")
            }
            button(body, "Xem danh sách khách thuê", true) {
                show("tenants")
            }
        }

        button(
            body,
            if (property.active) "Tạm ngừng hoạt động cơ sở" else "Kích hoạt lại cơ sở",
            true
        ) {
            confirm("Bạn muốn đổi trạng thái hoạt động của ${property.name}?") {
                property.active = !property.active
                AdminStore.save(this)
                finishAction("Đã cập nhật trạng thái ${property.name}", "properties")
            }
        }
    }

    private fun propertyForm() {
        val property = if (editing) selectedProperty() else null

        pageBannerTitle(
            if (editing) "Cập nhật khu nhà trọ" else "Đăng ký khu nhà trọ mới",
            "Khai báo thông tin cơ sở và gán Chủ trọ vận hành"
        )

        val name = input(body, "Tên khu nhà trọ", property?.name ?: "")
        val address = input(body, "Địa chỉ khu trọ", property?.address ?: "")

        val owners = AdminStore.users.filter { it.role == "CHU_TRO" && it.active }
        val spinner = styledSpinner(
            body,
            "Chủ trọ phụ trách",
            owners.map { "${it.name} (${it.phone})" }.ifEmpty { listOf("Chưa có chủ trọ hoạt động") },
            owners.indexOfFirst { it.id == property?.ownerId }.coerceAtLeast(0)
        )

        button(body, "Lưu thông tin nhà trọ") {
            val n = name.text.toString().trim()
            val a = address.text.toString().trim()

            if (n.length < 3) {
                name.error = "Tên tối thiểu 3 ký tự"
                return@button
            }
            if (a.isEmpty()) {
                address.error = "Vui lòng nhập địa chỉ"
                return@button
            }
            if (owners.isEmpty()) {
                info("Bạn cần tạo tài khoản Chủ trọ đang hoạt động trước.")
                return@button
            }

            val ownerId = owners[spinner.selectedItemPosition].id
            if (property == null) {
                AdminStore.properties.add(
                    AdminProperty(
                        "NT" + System.currentTimeMillis().toString().takeLast(5),
                        n,
                        a,
                        ownerId
                    )
                )
            } else {
                property.name = n
                property.address = a
                property.ownerId = ownerId
            }

            AdminStore.save(this)
            finishAction("Đã lưu cơ sở $n", "properties")
        }
    }

    private fun rooms() {
        val results = layout()
        search(body) { q ->
            results.removeAllViews()
            renderRooms(results, q)
        }
        body.addView(results)
        renderRooms(results, "")
    }

    private fun renderRooms(
        container: LinearLayout,
        keyword: String
    ) {
        val items = MotelRepository.rooms.filter {
            it.roomNumber.contains(keyword, true) || it.tenantName.contains(keyword, true)
        }
        items.forEach { room ->
            val tenantLabel = room.tenantName.ifBlank { "Chưa có khách thuê" }
            entry(
                container,
                "Phòng ${room.roomNumber}",
                "Tầng ${room.floor} · ${price(room.roomRent)}/tháng · $tenantLabel",
                room.status
            ) {
                roomId = room.roomNumber
                show("invoiceDetail")
            }
        }
    }

    private fun tenants() {
        pageBannerTitle(
            "Hồ sơ khách thuê",
            "Danh sách hiển thị gọn theo từng hàng · chạm vào khách để xem hồ sơ chi tiết"
        )
        val results = layout()
        search(body) { q ->
            results.removeAllViews()
            renderTenants(results, q)
        }
        body.addView(results)
        renderTenants(results, "")
    }

    private fun renderTenants(
        container: LinearLayout,
        keyword: String
    ) {
        val items = MotelRepository.rooms.filter {
            it.status != "EMPTY" &&
                (it.tenantName.contains(keyword, true) ||
                    it.roomNumber.contains(keyword, true) ||
                    it.tenantPhone.contains(keyword, true))
        }

        if (items.isEmpty()) {
            val emptyCard = card(container)
            emptyCard.addView(text("Không tìm thấy khách thuê phù hợp", 15.5f, true))
            paragraph(emptyCard, "Hãy thử tìm theo tên khách, số phòng hoặc số điện thoại.")
            return
        }

        val selectableBg = TypedValue()
        theme.resolveAttribute(android.R.attr.selectableItemBackground, selectableBg, true)

        // Hiển thị gọn gàng thành từng hàng trong 1 bảng danh sách đồng bộ
        val tableCard = card(container, 0).apply {
            setPadding(0, dp(4), 0, dp(4))
        }

        // Hàng tiêu đề cột
        val headerRow = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(10), dp(16), dp(10))
            setBackgroundColor(mint)
        }
        headerRow.addView(
            text("PHÒNG", 11.5f, true, green),
            LinearLayout.LayoutParams(dp(58), -2)
        )
        headerRow.addView(
            text("HỌ VÀ TÊN KHÁCH THUÊ", 11.5f, true, green),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        headerRow.addView(
            text("HỒ SƠ", 11.5f, true, green),
            LinearLayout.LayoutParams(-2, -2)
        )
        tableCard.addView(headerRow)

        items.forEachIndexed { index, room ->
            val rowItem = layout(true).apply {
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(16), dp(13), dp(16), dp(13))
                if (selectableBg.resourceId != 0) {
                    foreground = ContextCompat.getDrawable(this@AdminHomeActivity, selectableBg.resourceId)
                }
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    roomId = room.roomNumber
                    show("tenantDetail")
                }
            }

            // Cột 1: Mã phòng gọn
            val roomBadge = text(room.roomNumber, 13.5f, true, green).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_badge_room)
            }
            rowItem.addView(
                roomBadge,
                LinearLayout.LayoutParams(dp(44), dp(36)).apply { rightMargin = dp(14) }
            )

            // Cột 2: Tên khách thuê + SĐT ngắn gọn trên 1 hàng
            val nameCol = layout()
            nameCol.addView(text(room.tenantName, 14.5f, true, ink))
            nameCol.addView(
                text("Tầng ${room.floor} · ${room.tenantPhone}", 12f, false, muted).apply {
                    setPadding(0, dp(2), 0, 0)
                }
            )
            rowItem.addView(nameCol, LinearLayout.LayoutParams(0, -2, 1f))

            // Cột 3: Nhãn Xem ›
            val viewLabel = text("Xem ›", 12.5f, true, green).apply {
                setBackgroundResource(R.drawable.bg_emphasis_badge)
                setPadding(dp(10), dp(5), dp(10), dp(5))
            }
            rowItem.addView(viewLabel)

            tableCard.addView(rowItem)

            if (index < items.lastIndex) {
                tableCard.addView(
                    View(this).apply { setBackgroundColor(border) },
                    LinearLayout.LayoutParams(-1, dp(1)).apply {
                        leftMargin = dp(16)
                        rightMargin = dp(16)
                    }
                )
            }
        }
    }

    private fun tenantDetail() {
        val room = MotelRepository.rooms.firstOrNull { it.roomNumber == roomId } ?: return empty()

        // 1. Thẻ Avatar + Họ tên + Phòng + Nút liên hệ nhanh
        val profileHero = card(body, 18).apply {
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val avatar = text(room.initials, 21f, true, green).apply {
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_avatar_large)
        }
        profileHero.addView(avatar, LinearLayout.LayoutParams(dp(68), dp(68)))

        profileHero.addView(
            text(room.tenantName.ifBlank { "Chưa có khách thuê" }, 19.5f, true, ink).apply {
                gravity = Gravity.CENTER
            },
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(10) }
        )

        val badgeRow = layout(true).apply {
            gravity = Gravity.CENTER
        }
        badgeRow.addView(
            text("Phòng ${room.roomNumber} · Tầng ${room.floor}", 12f, true, green).apply {
                setBackgroundResource(R.drawable.bg_emphasis_badge)
                setPadding(dp(11), dp(4), dp(11), dp(4))
            },
            LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8) }
        )
        badgeRow.addView(statusChipView(room.status))
        profileHero.addView(
            badgeRow,
            LinearLayout.LayoutParams(-2, -2).apply { topMargin = dp(8) }
        )

        val quickActions = layout(true).apply {
            gravity = Gravity.CENTER_VERTICAL
        }
        val callBtn = text("📞 Gọi khách", 13.5f, true, Color.WHITE).apply {
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_btn_primary)
            setOnClickListener {
                val phoneClean = room.tenantPhone.replace(" ", "")
                startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneClean")))
            }
        }
        val billBtn = text("🧾 Xem hóa đơn", 13.5f, true, green).apply {
            gravity = Gravity.CENTER
            setBackgroundResource(R.drawable.bg_btn_outline)
            setOnClickListener {
                show("invoiceDetail")
            }
        }
        quickActions.addView(
            callBtn,
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { rightMargin = dp(6) }
        )
        quickActions.addView(
            billBtn,
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(6) }
        )
        profileHero.addView(
            quickActions,
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) }
        )

        // 2. Bảng Thông tin cá nhân khách thuê
        heading("Thông tin cá nhân")
        val personalCard = card(body, 16)
        detailRow(personalCard, "Họ và tên", room.tenantName)
        detailRow(personalCard, "Số điện thoại", room.tenantPhone)
        detailRow(personalCard, "Số CCCD", room.tenantCccd)
        detailRow(personalCard, "Quê quán", room.tenantHometown)
        detailRow(personalCard, "Số người ở", "${room.occupants} người")
        detailRow(personalCard, "Biển số xe", room.vehiclePlate.ifBlank { "Chưa đăng ký" })

        // 3. Bảng Thông tin hợp đồng & Lưu trú
        heading("Thông tin hợp đồng & Lưu trú")
        val contractCard = card(body, 16)
        detailRow(contractCard, "Cơ sở lưu trú", "Nhà Trọ Xanh (NT001)")
        detailRow(contractCard, "Số phòng", "Phòng ${room.roomNumber} · Tầng ${room.floor}")
        detailRow(contractCard, "Ngày vào ở", room.moveInDate)
        detailRow(contractCard, "Thời hạn hợp đồng", room.contractPeriod)
        detailRow(contractCard, "Giá thuê phòng", "${price(room.roomRent)}/tháng")
        detailRow(contractCard, "Tiền đặt cọc", price(room.deposit))
        detailRow(contractCard, "Trạng thái phí tháng này", "${localizeStatus(room.status)} (${room.statusNote})")

        button(body, "← Quay lại danh sách khách thuê", true) {
            show("tenants")
        }
    }

    private fun invoices() {
        val results = layout()
        search(body) { q ->
            results.removeAllViews()
            renderInvoices(results, q)
        }
        body.addView(results)
        renderInvoices(results, "")
    }

    private fun renderInvoices(
        container: LinearLayout,
        keyword: String
    ) {
        MotelRepository.rooms.filter {
            it.status != "EMPTY" &&
                (it.roomNumber.contains(keyword, true) || it.tenantName.contains(keyword, true))
        }.forEach { room ->
            val amount = room.totalBill(
                MotelRepository.electricPrice,
                MotelRepository.waterPrice,
                MotelRepository.serviceFee
            )
            entry(
                container,
                "Hóa đơn Phòng ${room.roomNumber}",
                "${room.tenantName} · ${price(amount)}",
                room.status
            ) {
                roomId = room.roomNumber
                show("invoiceDetail")
            }
        }
    }

    private fun invoiceDetail() {
        val room = MotelRepository.rooms.firstOrNull { it.roomNumber == roomId } ?: return empty()
        val total = room.totalBill(
            MotelRepository.electricPrice,
            MotelRepository.waterPrice,
            MotelRepository.serviceFee
        )
        val c = card(body, 18)
        val topRow = layout(true).apply { gravity = Gravity.CENTER_VERTICAL }
        topRow.addView(text("Phòng ${room.roomNumber}", 20f, true), LinearLayout.LayoutParams(0, -2, 1f))
        topRow.addView(statusChipView(room.status))
        c.addView(topRow)

        paragraph(c, "Khách thuê: ${room.tenantName.ifBlank { "Phòng trống" }}")
        detailRow(c, "Tiền thuê phòng", price(room.roomRent))
        detailRow(c, "Điện tiêu thụ", "${room.electricUsed} kWh × ${price(MotelRepository.electricPrice)}")
        detailRow(c, "Nước tiêu thụ", "${room.waterUsed} m³ × ${price(MotelRepository.waterPrice)}")
        detailRow(c, "Phí dịch vụ chung", price(MotelRepository.serviceFee))
        c.addView(
            text("Tổng thanh toán: ${price(total)}", 19f, true, green),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) }
        )

        button(body, "Ghi nhận đối soát hóa đơn") {
            AdminStore.writeAudit(this, "Đối soát hóa đơn Phòng ${room.roomNumber}")
            info("Đã ghi nhận đối soát Phòng ${room.roomNumber} vào Nhật ký hoạt động hệ thống.")
        }
        if (room.status != "EMPTY") {
            button(body, "👤 Xem hồ sơ khách thuê phòng này", true) {
                show("tenantDetail")
            }
        }
    }

    private fun maintenance() {
        val results = layout()
        search(body) { q ->
            results.removeAllViews()
            renderMaintenance(results, q)
        }
        body.addView(results)
        renderMaintenance(results, "")
    }

    private fun renderMaintenance(
        container: LinearLayout,
        keyword: String
    ) {
        MotelRepository.maintenanceList.filter {
            it.title.contains(keyword, true) || it.roomNumber.contains(keyword, true)
        }.forEach { item ->
            entry(
                container,
                "Phòng ${item.roomNumber} · ${item.title}",
                "${item.category} · ${item.dateSent}",
                item.status
            ) {
                maintenanceId = item.id
                show("maintenanceDetail")
            }
        }
    }

    private fun maintenanceDetail() {
        val item = MotelRepository.maintenanceList.firstOrNull { it.id == maintenanceId } ?: return empty()
        val c = card(body, 18)
        c.addView(text(item.title, 19f, true))
        c.addView(
            statusChipView(item.status),
            LinearLayout.LayoutParams(-2, -2).apply {
                topMargin = dp(8)
                bottomMargin = dp(8)
            }
        )
        detailRow(c, "Số phòng", "Phòng ${item.roomNumber}")
        detailRow(c, "Hạng mục", item.category)
        detailRow(c, "Thời gian gửi", item.dateSent)
        paragraph(c, "Mô tả: ${item.description}")

        heading("Cập nhật trạng thái xử lý")
        listOf(
            "NEW" to "Đánh dấu: Mới tiếp nhận",
            "FIXING" to "Chuyển sang: Đang sửa chữa",
            "DONE" to "Xác nhận: Đã hoàn thành"
        ).forEach { (status, name) ->
            button(body, name, status != "DONE") {
                confirm("Cập nhật trạng thái yêu cầu bảo trì này?") {
                    item.status = status
                    MotelRepository.save(this)
                    finishAction("Cập nhật bảo trì Phòng ${item.roomNumber} (${localizeStatus(status)})", "maintenance")
                }
            }
        }
    }

    private fun reports() {
        val rooms = MotelRepository.rooms
        val occupied = rooms.count { it.status != "EMPTY" }
        val percent = if (rooms.isEmpty()) 0 else occupied * 100 / rooms.size

        metricRow(
            "Tỷ lệ lấp đầy" to "$percent%",
            "Khu nhà trọ" to AdminStore.properties.size.toString()
        )

        val total = rooms.sumOf {
            it.totalBill(
                MotelRepository.electricPrice,
                MotelRepository.waterPrice,
                MotelRepository.serviceFee
            )
        }
        val paid = rooms
            .filter { it.status == "PAID" }
            .sumOf {
                it.totalBill(
                    MotelRepository.electricPrice,
                    MotelRepository.waterPrice,
                    MotelRepository.serviceFee
                )
            }

        val c = card(body, 18)
        c.addView(text("Tổng hợp công nợ & doanh thu tháng", 15.5f, true))
        c.addView(
            text(price(total), 26f, true, green),
            LinearLayout.LayoutParams(-1, -2).apply {
                topMargin = dp(8)
                bottomMargin = dp(8)
            }
        )
        detailRow(c, "Đã thu thực tế", price(paid))
        detailRow(c, "Công nợ chưa thu", price(total - paid))
        detailRow(c, "Số phòng đã thanh toán", "${rooms.count { it.status == "PAID" }} phòng")
        detailRow(c, "Số phòng quá hạn", "${rooms.count { it.status == "OVERDUE" }} phòng")

        button(body, "📥 Xuất báo cáo tổng hợp") {
            show("reportExport")
        }
    }

    private fun reportExport() {
        val c = card(body, 18)
        c.addView(text("Xuất báo cáo đối soát hệ thống", 18.5f, true))
        paragraph(
            c,
            "Hệ thống sẽ đóng gói dữ liệu doanh thu, tỷ lệ lấp đầy và danh sách công nợ hiện tại và lưu dấu vết vào Nhật ký hoạt động."
        )
        button(body, "Xác nhận xuất báo cáo") {
            finishAction("Đã xuất báo cáo thống kê tháng 10/2026", "reports")
        }
    }

    private fun notifications() {
        val maintenanceCount = MotelRepository.maintenanceList.count { it.status != "DONE" }
        val overdueCount = MotelRepository.rooms.count { it.status == "OVERDUE" }

        entry(
            body,
            "Bảo trì chưa hoàn thành",
            "Hiện có $maintenanceCount yêu cầu sửa chữa đang xử lý",
            "FIXING"
        ) {
            show("maintenance")
        }
        entry(
            body,
            "Cảnh báo hóa đơn quá hạn",
            "Có $overdueCount phòng quá hạn thanh toán cần đôn đốc",
            "OVERDUE"
        ) {
            show("invoices")
        }
        entry(
            body,
            "Đồng bộ dữ liệu thời gian thực",
            "Dữ liệu giữa Chủ trọ, Khách thuê và Admin đang hoạt động ổn định",
            "Hoạt động"
        ) {
            info("Toàn bộ thao tác từ Chủ trọ và Khách thuê đều đồng bộ trực tiếp với bảng điều khiển Admin.")
        }
    }

    private fun roles() {
        listOf(
            Triple("ADMIN (Quản trị viên)", "Toàn quyền quản lý chuỗi nhà trọ, tài khoản, phân quyền & kiểm toán", "Hoạt động"),
            Triple("CHU_TRO (Chủ trọ)", "Quản lý sơ đồ phòng, ghi chỉ số AI, phát hành hóa đơn & xử lý bảo trì", "Hoạt động"),
            Triple("KHACH_THUE (Khách thuê)", "Tra cứu hóa đơn VietQR, gửi bảo trì, nhận bưu kiện & hợp đồng", "Hoạt động")
        ).forEach { (name, description, st) ->
            entry(body, name, description, st) {
                info("Nhóm quyền $name được tách biệt giao diện và phạm vi truy cập dữ liệu rõ ràng.")
            }
        }

        heading("Chính sách bảo mật")
        val c = card(body)
        paragraph(
            c,
            "• Mật khẩu quản trị được kiểm tra xác thực riêng biệt.\n• Mọi thao tác nhạy cảm đều tự động lưu vào Nhật ký hoạt động (Audit Log)."
        )
    }

    private fun audit() {
        val logs = AdminStore.audit(this)
        if (logs.isEmpty()) {
            val c = card(body, 18)
            c.addView(text("Chưa có nhật ký hoạt động", 17f, true))
            paragraph(c, "Các thao tác thêm/sửa nhà trọ, khóa tài khoản, xuất báo cáo sẽ tự động ghi lại tại đây.")
            return
        }
        logs.forEach { log ->
            entry(body, "Nhật ký hệ thống", log) {}
        }
    }

    private fun settings() {
        entry(body, "Phân quyền vai trò", "Quản lý quyền ADMIN, CHU_TRO, KHACH_THUE") {
            show("roles")
        }
        entry(body, "Nhật ký hoạt động (Audit Log)", "Truy vết lịch sử thao tác quản trị hệ thống") {
            show("audit")
        }
        entry(body, "Trung tâm thông báo", "Theo dõi cảnh báo công nợ và sự cố bảo trì") {
            show("notifications")
        }
        entry(body, "Hồ sơ Quản trị viên", "Thông tin tài khoản Admin & bảo mật") {
            show("profile")
        }
        entry(
            body,
            "Cấu hình Server đồng bộ (Nhiều máy)",
            if (CloudSyncManager.isConnected) "● Đang đồng bộ thời gian thực với Server" else "○ Chế độ Offline · chạm để nhập IP Server",
            if (CloudSyncManager.isConnected) "Hoạt động" else "PENDING"
        ) {
            CloudSyncManager.showConfigDialog(this) {
                show(current)
            }
        }
        entry(body, "Cấu hình nâng cao", "Tích hợp Cloud & cổng thanh toán mở rộng") {
            show("empty")
        }
    }

    private fun profile() {
        val c = card(body, 18)
        val top = layout(true).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(
            text("AD", 18f, true, green).apply {
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_avatar_large)
            },
            LinearLayout.LayoutParams(dp(56), dp(56))
        )
        val infoCol = layout().apply { setPadding(dp(14), 0, 0, 0) }
        infoCol.addView(text("Quản trị viên hệ thống", 18.5f, true))
        paragraph(infoCol, "admin@nhatroxanh.vn")
        top.addView(infoCol)
        c.addView(top)

        c.addView(View(this), LinearLayout.LayoutParams(1, dp(12)))
        detailRow(c, "Email quản trị", "admin@nhatroxanh.vn")
        detailRow(c, "Cấp độ quyền", "Super Admin")
        detailRow(c, "Trạng thái", "Đang trực tuyến")

        button(body, "Đổi mật khẩu quản trị") {
            show("changePassword")
        }
        button(body, "Đăng xuất khỏi hệ thống", true) {
            show("logout")
        }
    }

    private fun changePassword() {
        val currentPassword = input(body, "Mật khẩu hiện tại")
        val newPassword = input(body, "Mật khẩu mới")
        val confirmPassword = input(body, "Xác nhận mật khẩu mới")
        listOf(currentPassword, newPassword, confirmPassword).forEach {
            it.inputType =
                android.text.InputType.TYPE_CLASS_TEXT or
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        button(body, "Cập nhật mật khẩu") {
            info("Trong phiên bản Demo báo cáo, tài khoản Admin được giữ cố định (admin@nhatroxanh.vn / Admin@123) để thuận tiện chấm điểm.")
        }
    }

    private fun logout() {
        val c = card(body, 18)
        c.addView(text("Đăng xuất khỏi phân hệ Quản trị?", 18f, true))
        paragraph(c, "Bạn sẽ quay về màn hình Đăng nhập 3 vai trò của Nhà Trọ Xanh.")

        button(body, "Xác nhận đăng xuất") {
            val intent = Intent(this, LoginActivity::class.java).apply {
                putExtra("INITIAL_TAB", "ADMIN")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
        button(body, "Ở lại trang Quản trị", true) {
            show("dashboard")
        }
    }

    private fun empty() {
        val c = card(body, 18)
        c.addView(text("Định hướng mở rộng Cloud API", 18f, true))
        paragraph(
            c,
            "Module này được thiết kế sẵn kiến trúc để tích hợp Firebase Cloud Messaging và cổng thanh toán VietQR tự động trong giai đoạn tiếp theo."
        )
    }
}
