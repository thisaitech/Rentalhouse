package com.example.rentalhub.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.rentalhub.MainActivity
import com.example.rentalhub.R
import com.example.rentalhub.domain.model.Bill
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    init {
        createChannels()
    }

    fun notifyTenantBill(bill: Bill) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            bill.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, TENANT_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Monthly Bill: ${bill.billNumber}")
            .setContentText("${bill.tenantName} — ₹${"%.0f".format(bill.totalAmount)} due ${dateFormat.format(Date(bill.dueDate))}")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    buildString {
                        appendLine("Property: ${bill.propertyDisplay}")
                        appendLine("Rent: ₹${"%.2f".format(bill.rentAmount)}")
                        if (bill.electricityCharge > 0) appendLine("Electricity: ₹${"%.2f".format(bill.electricityCharge)}")
                        if (bill.waterCharge > 0) appendLine("Water: ₹${"%.2f".format(bill.waterCharge)}")
                        if (bill.maintenanceCharge > 0) appendLine("Maintenance: ₹${"%.2f".format(bill.maintenanceCharge)}")
                        if (bill.otherCharges > 0) appendLine("Other: ₹${"%.2f".format(bill.otherCharges)}")
                        append("Total: ₹${"%.2f".format(bill.totalAmount)}")
                    }
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notifySafely(bill.id.toInt(), notification)
    }

    fun notifyAdminBillsGenerated(count: Int, billingMonth: String) {
        val notification = NotificationCompat.Builder(context, ADMIN_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Monthly bills generated")
            .setContentText("$count tenant bill(s) created for $billingMonth")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notifySafely(ADMIN_NOTIFICATION_ID, notification)
    }

    private fun notifySafely(notificationId: Int, notification: android.app.Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationManagerCompat.from(context).areNotificationsEnabled()
        ) {
            return
        }
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(
                TENANT_CHANNEL_ID,
                "Tenant Bills",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Monthly rent and utility bill notifications"
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                ADMIN_CHANNEL_ID,
                "Bill Management",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Admin bill generation alerts"
            }
        )
    }

    companion object {
        private const val TENANT_CHANNEL_ID = "tenant_bills"
        private const val ADMIN_CHANNEL_ID = "admin_bills"
        private const val ADMIN_NOTIFICATION_ID = 9001
    }
}
