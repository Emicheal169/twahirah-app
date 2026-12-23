package com.twahirah.center.ui.screens

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.twahirah.center.R
import com.twahirah.center.model.Course
import com.twahirah.center.model.PaymentEntry
import com.twahirah.center.model.PaymentStatus
import com.twahirah.center.model.UserProfile
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.LabeledDropdown
import com.twahirah.center.ui.components.LabeledTextField
import com.twahirah.center.ui.components.PageHeader
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.CanvasBg
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.ErrorAccent
import com.twahirah.center.ui.theme.GoldAccent
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.InputBorder
import com.twahirah.center.ui.theme.SurfaceWhite
import com.twahirah.center.util.Formatters

@Composable
fun PaymentsScreen(
    user: UserProfile,
    courses: List<Course>,
    payments: List<PaymentEntry>,
    initialCourseId: Int?,
    onSubmitPayment: (
        courseId: Int,
        provider: String,
        senderPhone: String,
        amountUgx: String,
        transactionRef: String,
        paymentDate: String,
        note: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val defaultCourse = remember(courses, initialCourseId) {
        courses.firstOrNull { it.id == initialCourseId }
            ?: courses.firstOrNull { it.feeUgx > 0 }
            ?: courses.firstOrNull()
    }
    var selectedCourse by remember(defaultCourse) { mutableStateOf(defaultCourse) }
    var provider by remember { mutableStateOf("MTN MoMo") }
    var senderPhone by remember {
        mutableStateOf(if (user.phoneNumber != "Admin Passcode") user.phoneNumber else "")
    }
    var amountUgx by remember { mutableStateOf((defaultCourse?.feeUgx?.takeIf { it > 0 } ?: 85000).toString()) }
    var txRef by remember { mutableStateOf("") }
    var paymentDate by remember { mutableStateOf(Formatters.todayIsoDate()) }
    var note by remember { mutableStateOf("") }
    var receiptModal by remember { mutableStateOf<PaymentEntry?>(null) }

    LaunchedEffect(initialCourseId, courses) {
        if (initialCourseId != null) {
            courses.firstOrNull { it.id == initialCourseId }?.let { c ->
                selectedCourse = c
                amountUgx = (if (c.feeUgx > 0) c.feeUgx else 85000).toString()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            PageHeader(
                title = "Mobile Money & Receipts",
                subtitle = "Submit your MTN MoMo or Airtel Money transaction reference and download verified tuition receipts."
            )
        }

        item {
            PortalCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Submit Payment Reference",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CanvasBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Center Mobile Money Channels",
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                                color = Ink
                            )
                            Text(
                                text = stringResource(R.string.mtn_momo_channel),
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                            Text(
                                text = stringResource(R.string.airtel_money_channel),
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                            Text(
                                text = "Use your Student ID (${user.studentCode}) as the reason.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }
                    HorizontalDivider(color = Hairline)

                    LabeledDropdown(
                        label = "Course",
                        options = courses,
                        selectedOption = selectedCourse,
                        optionLabel = { "${it.title} (${Formatters.formatUgx(it.feeUgx)})" },
                        onSelect = { course ->
                            selectedCourse = course
                            if (course.feeUgx > 0) amountUgx = course.feeUgx.toString()
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("MTN MoMo", "Airtel Money").forEach { channel ->
                            val selected = provider == channel
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) EmeraldWash else SurfaceWhite,
                                border = BorderStroke(1.dp, if (selected) EmeraldBrand else InputBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { provider = channel }
                            ) {
                                Text(
                                    text = channel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) EmeraldBrand else InkMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 13.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabeledTextField(
                            label = "Sender Phone",
                            value = senderPhone,
                            onValueChange = { senderPhone = it },
                            placeholder = "+256700123456",
                            isMono = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f)
                        )
                        LabeledTextField(
                            label = "Amount (UGX)",
                            value = amountUgx,
                            onValueChange = { amountUgx = it.filter { ch -> ch.isDigit() } },
                            placeholder = "85000",
                            isMono = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LabeledTextField(
                            label = "Transaction ID",
                            value = txRef,
                            onValueChange = { txRef = it.uppercase() },
                            placeholder = "MOMO24891023",
                            isMono = true,
                            modifier = Modifier.weight(1f),
                            testTag = "payment_tx_ref_input"
                        )
                        LabeledTextField(
                            label = "Payment Date",
                            value = paymentDate,
                            onValueChange = { paymentDate = it },
                            placeholder = "YYYY-MM-DD",
                            isMono = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    LabeledTextField(
                        label = "Note",
                        optionalHint = "(Optional)",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Name on MoMo account if different"
                    )

                    EmeraldPrimaryButton(
                        text = "Submit Payment Reference",
                        onClick = {
                            val course = selectedCourse ?: return@EmeraldPrimaryButton
                            onSubmitPayment(
                                course.id,
                                provider,
                                senderPhone,
                                amountUgx,
                                txRef,
                                paymentDate,
                                note
                            ) {
                                txRef = ""
                                note = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "submit_payment_button"
                    )
                }
            }
        }

        item {
            PortalCard(contentPadding = PaddingValues(0.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Payment History",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
                HorizontalDivider(color = Hairline)
                if (payments.isEmpty()) {
                    Text(
                        text = "No Mobile Money submissions yet. Submitted payments and verified receipts will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                } else {
                    payments.forEachIndexed { idx, p ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = p.courseTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = Formatters.formatUgx(p.amountUgx),
                                    fontFamily = IbmPlexMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Ink
                                )
                            }
                            Text(
                                text = "${p.provider} · ${p.transactionRef} · ${Formatters.formatDate(p.paymentDate)}",
                                fontFamily = IbmPlexMonoFamily,
                                fontSize = 11.sp,
                                color = InkMuted
                            )
                            if (!p.adminNote.isNullOrBlank()) {
                                Text(
                                    text = p.adminNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorAccent
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PaymentStatusLabel(p.status)
                                if (p.status == PaymentStatus.VERIFIED) {
                                    TextButton(
                                        onClick = { receiptModal = p },
                                        modifier = Modifier.testTag("view_receipt_${p.id}_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ReceiptLong,
                                            contentDescription = null,
                                            tint = EmeraldBrand,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("View Receipt", color = EmeraldBrand)
                                    }
                                }
                            }
                        }
                        if (idx < payments.lastIndex) HorizontalDivider(color = Hairline)
                    }
                }
            }
        }
    }

    receiptModal?.let { receipt ->
        OfficialReceiptDialog(
            payment = receipt,
            onDismiss = { receiptModal = null }
        )
    }
}

@Composable
fun PaymentStatusLabel(status: PaymentStatus) {
    val (color, icon) = when (status) {
        PaymentStatus.VERIFIED -> EmeraldBrand to Icons.Outlined.CheckCircle
        PaymentStatus.REJECTED -> ErrorAccent to Icons.Outlined.Cancel
        PaymentStatus.PENDING -> GoldAccent to Icons.Outlined.Schedule
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = status.label,
            tint = color,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

@Composable
private fun OfficialReceiptDialog(
    payment: PaymentEntry,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Twahirah Islamic Center",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Ink
                        )
                        Text(
                            text = "Official Tuition Payment Receipt",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close receipt",
                            tint = InkMuted
                        )
                    }
                }
                HorizontalDivider(color = Hairline)

                ReceiptRow("Receipt No.", payment.receiptNumber ?: "—", isMono = true, highlight = true)
                ReceiptRow("Student", payment.studentName)
                ReceiptRow("Student Code", payment.studentCode, isMono = true)
                ReceiptRow("Course", payment.courseTitle)
                ReceiptRow("Channel", payment.provider)
                ReceiptRow("Transaction Ref", payment.transactionRef, isMono = true)
                ReceiptRow(
                    "Verified Date",
                    Formatters.formatDate(payment.verifiedAt ?: payment.createdAt),
                    isMono = true
                )

                HorizontalDivider(color = Hairline)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Amount Paid", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(
                        text = Formatters.formatUgx(payment.amountUgx),
                        fontFamily = IbmPlexMonoFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = EmeraldBrand
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SubtleSecondaryButton(
                        text = "Share",
                        onClick = { shareReceipt(context, payment) },
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    EmeraldPrimaryButton(
                        text = "Print",
                        onClick = { printReceipt(context, payment) },
                        modifier = Modifier.weight(1f),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Print,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    isMono: Boolean = false,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = if (isMono) {
                MaterialTheme.typography.bodySmall.copy(
                    fontFamily = IbmPlexMonoFamily,
                    fontWeight = if (highlight) FontWeight.Medium else FontWeight.Normal
                )
            } else {
                MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
            },
            color = if (highlight) EmeraldBrand else Ink,
            textAlign = TextAlign.End
        )
    }
}

private fun shareReceipt(context: Context, p: PaymentEntry) {
    val text = buildString {
        appendLine("Twahirah Islamic Center — Official Tuition Receipt")
        appendLine("Receipt No.: ${p.receiptNumber ?: "-"}")
        appendLine("Student: ${p.studentName} (${p.studentCode})")
        appendLine("Course: ${p.courseTitle}")
        appendLine("Channel: ${p.provider}")
        appendLine("Transaction Ref: ${p.transactionRef}")
        appendLine("Amount Paid: ${Formatters.formatUgx(p.amountUgx)}")
        appendLine("Verified Date: ${Formatters.formatDate(p.verifiedAt ?: p.createdAt)}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Twahirah Receipt ${p.receiptNumber ?: ""}")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Receipt"))
}

private fun printReceipt(context: Context, p: PaymentEntry) {
    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?) = false
        override fun onPageFinished(view: WebView?, url: String?) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
            val jobName = "Twahirah_Receipt_${p.receiptNumber ?: p.id}"
            val adapter = webView.createPrintDocumentAdapter(jobName)
            printManager.print(jobName, adapter, PrintAttributes.Builder().build())
        }
    }
    val safeName = android.text.Html.escapeHtml(p.studentName)
    val safeCourse = android.text.Html.escapeHtml(p.courseTitle)
    val safeRef = android.text.Html.escapeHtml(p.transactionRef)
    val safeReceipt = android.text.Html.escapeHtml(p.receiptNumber ?: "-")
    val html = """
        <html><body style="font-family:sans-serif;padding:24px;color:#14201C;">
        <h2 style="margin:0 0 4px;">Twahirah Islamic Center</h2>
        <p style="margin:0 0 18px;color:#50615A;font-size:13px;">Official Tuition Payment Receipt</p>
        <hr style="border:none;border-top:1px solid #E1E6E0;margin:12px 0;" />
        <table style="width:100%;font-size:14px;border-collapse:collapse;">
          <tr><td style="padding:6px 0;color:#50615A;">Receipt No.</td><td style="text-align:right;color:#0F6B4E;font-weight:bold;">$safeReceipt</td></tr>
          <tr><td style="padding:6px 0;color:#50615A;">Student</td><td style="text-align:right;">$safeName</td></tr>
          <tr><td style="padding:6px 0;color:#50615A;">Student Code</td><td style="text-align:right;">${p.studentCode}</td></tr>
          <tr><td style="padding:6px 0;color:#50615A;">Course</td><td style="text-align:right;">$safeCourse</td></tr>
          <tr><td style="padding:6px 0;color:#50615A;">Channel</td><td style="text-align:right;">${p.provider}</td></tr>
          <tr><td style="padding:6px 0;color:#50615A;">Transaction Ref</td><td style="text-align:right;">$safeRef</td></tr>
          <tr><td style="padding:6px 0;color:#50615A;">Verified Date</td><td style="text-align:right;">${Formatters.formatDate(p.verifiedAt ?: p.createdAt)}</td></tr>
        </table>
        <hr style="border:none;border-top:1px solid #E1E6E0;margin:12px 0;" />
        <table style="width:100%;font-size:16px;font-weight:bold;">
          <tr><td>Amount Paid</td><td style="text-align:right;color:#0F6B4E;">${Formatters.formatUgx(p.amountUgx)}</td></tr>
        </table>
        </body></html>
    """.trimIndent()
    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
}
