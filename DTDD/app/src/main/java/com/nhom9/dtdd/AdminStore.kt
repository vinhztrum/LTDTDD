package com.nhom9.dtdd
data class AdminUser(
    var id: String,
    var name: String,
    var email: String,
    var phone: String,
    var role: String,
    var active: Boolean = true
)

data class AdminProperty(
    var id: String,
    var name: String,
    var address: String,
    var ownerId: String,
    var active: Boolean = true
)

object AdminStore {

    val users = mutableListOf(
        AdminUser(
            id = "U001",
            name = "Quản trị viên",
            email = "admin@nhatroxanh.vn",
            phone = "0900000000",
            role = "ADMIN"
        ),
        AdminUser(
            id = "U002",
            name = "Trần Văn Minh",
            email = "minh@gmail.com",
            phone = "0912345678",
            role = "CHU_TRO"
        ),
        AdminUser(
            id = "U003",
            name = "Phạm Trần Thanh Vinh",
            email = "vinh@gmail.com",
            phone = "0930123456",
            role = "KHACH_THUE"
        ),
        AdminUser(
            id = "U004",
            name = "Nguyễn Văn An",
            email = "an.nguyen@gmail.com",
            phone = "0905112233",
            role = "KHACH_THUE"
        ),
        AdminUser(
            id = "U005",
            name = "Trần Thị Mai",
            email = "mai.tran@gmail.com",
            phone = "0914223344",
            role = "KHACH_THUE"
        ),
        AdminUser(
            id = "U006",
            name = "Lê Quang Minh",
            email = "qminh.le@gmail.com",
            phone = "0944778899",
            role = "KHACH_THUE"
        )
    )

    val properties = mutableListOf(
        AdminProperty(
            id = "NT001",
            name = "Nhà Trọ Xanh - Cơ sở Hải Châu",
            address = "48 Cao Thắng, Quận Hải Châu, TP. Đà Nẵng",
            ownerId = "U002"
        )
    )

    private const val PREF_NAME = "admin_store"

    fun init(context: android.content.Context) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            android.content.Context.MODE_PRIVATE
        )

        val userJson = prefs.getString("users", null)
        val propertyJson = prefs.getString("properties", null)

        if (userJson != null) {
            users.clear()
            val array = org.json.JSONArray(userJson)

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)

                users.add(
                    AdminUser(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        email = obj.getString("email"),
                        phone = obj.getString("phone"),
                        role = obj.getString("role"),
                        active = obj.optBoolean("active", true)
                    )
                )
            }
        }

        if (propertyJson != null) {
            properties.clear()
            val array = org.json.JSONArray(propertyJson)

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)

                properties.add(
                    AdminProperty(
                        id = obj.getString("id"),
                        name = obj.getString("name"),
                        address = obj.getString("address"),
                        ownerId = obj.getString("ownerId"),
                        active = obj.optBoolean("active", true)
                    )
                )
            }
        }
    }

    fun save(context: android.content.Context) {
        saveLocalOnly(context)
        CloudSyncManager.pushNow(context)
    }

    fun saveLocalOnly(context: android.content.Context) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            android.content.Context.MODE_PRIVATE
        )

        prefs.edit()
            .putString("users", exportUsersJson().toString())
            .putString("properties", exportPropertiesJson().toString())
            .apply()
    }

    fun exportUsersJson(): org.json.JSONArray {
        val userArray = org.json.JSONArray()
        users.forEach { user ->
            val obj = org.json.JSONObject()
            obj.put("id", user.id)
            obj.put("name", user.name)
            obj.put("email", user.email)
            obj.put("phone", user.phone)
            obj.put("role", user.role)
            obj.put("active", user.active)
            userArray.put(obj)
        }
        return userArray
    }

    fun exportPropertiesJson(): org.json.JSONArray {
        val propertyArray = org.json.JSONArray()
        properties.forEach { property ->
            val obj = org.json.JSONObject()
            obj.put("id", property.id)
            obj.put("name", property.name)
            obj.put("address", property.address)
            obj.put("ownerId", property.ownerId)
            obj.put("active", property.active)
            propertyArray.put(obj)
        }
        return propertyArray
    }

    fun importUsersJson(array: org.json.JSONArray) {
        if (array.length() == 0) return
        users.clear()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            users.add(
                AdminUser(
                    id = obj.optString("id", "U$i"),
                    name = obj.optString("name", ""),
                    email = obj.optString("email", ""),
                    phone = obj.optString("phone", ""),
                    role = obj.optString("role", "KHACH_THUE"),
                    active = obj.optBoolean("active", true)
                )
            )
        }
    }

    fun importPropertiesJson(array: org.json.JSONArray) {
        if (array.length() == 0) return
        properties.clear()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            properties.add(
                AdminProperty(
                    id = obj.optString("id", "NT$i"),
                    name = obj.optString("name", ""),
                    address = obj.optString("address", ""),
                    ownerId = obj.optString("ownerId", "U002"),
                    active = obj.optBoolean("active", true)
                )
            )
        }
    }

    fun exportAuditsJson(context: android.content.Context): org.json.JSONArray {
        val items = audit(context)
        val arr = org.json.JSONArray()
        items.forEach { arr.put(it) }
        return arr
    }

    fun importAuditsJson(context: android.content.Context, array: org.json.JSONArray) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            android.content.Context.MODE_PRIVATE
        )
        // AdminStore lưu audit theo thứ tự cũ -> mới, còn Web Admin/JSON lưu mới -> cũ
        val reversed = org.json.JSONArray()
        for (i in array.length() - 1 downTo 0) {
            reversed.put(array.optString(i, ""))
        }
        prefs.edit().putString("audit", reversed.toString()).apply()
    }

    fun writeAudit(
        context: android.content.Context,
        message: String
    ) {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            android.content.Context.MODE_PRIVATE
        )

        val oldLogs = prefs.getString(
            "audit",
            "[]"
        ) ?: "[]"

        val logs = org.json.JSONArray(oldLogs)

        val date = java.text.SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            java.util.Locale.getDefault()
        ).format(java.util.Date())

        logs.put("$date - $message")

        prefs.edit()
            .putString("audit", logs.toString())
            .apply()
        CloudSyncManager.pushNow(context)
    }

    fun audit(
        context: android.content.Context
    ): List<String> {
        val prefs = context.getSharedPreferences(
            PREF_NAME,
            android.content.Context.MODE_PRIVATE
        )

        val json = prefs.getString(
            "audit",
            "[]"
        ) ?: "[]"

        val array = org.json.JSONArray(json)

        return (0 until array.length())
            .map { array.getString(it) }
            .reversed()
    }
}
