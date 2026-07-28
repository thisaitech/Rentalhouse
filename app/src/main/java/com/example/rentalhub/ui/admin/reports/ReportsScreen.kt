package com.example.rentalhub.ui.admin.reports

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.House
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Villa
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentalhub.domain.model.PropertyType
import com.example.rentalhub.domain.model.ReportPeriod
import com.example.rentalhub.domain.model.ReportType
import com.example.rentalhub.domain.model.ReportsSnapshot
import com.example.rentalhub.theme.Amber
import com.example.rentalhub.theme.AmberLight
import com.example.rentalhub.theme.Blue
import com.example.rentalhub.theme.BlueLight
import com.example.rentalhub.theme.DarkNavy
import com.example.rentalhub.theme.GreenLight
import com.example.rentalhub.theme.Purple
import com.example.rentalhub.theme.PurpleLight
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.RedLight
import com.example.rentalhub.theme.SurfaceElevated
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TealDark
import com.example.rentalhub.theme.TealLight
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary
import com.example.rentalhub.ui.components.AppBackTopBar
import com.example.rentalhub.ui.components.BarChartEntry
import com.example.rentalhub.ui.components.DataTable
import com.example.rentalhub.ui.components.DetailRow
import com.example.rentalhub.ui.components.MiniBarChart
import com.example.rentalhub.ui.components.ProgressMeter
import com.example.rentalhub.ui.components.SectionHeader
import com.example.rentalhub.ui.components.ShimmerCard
import com.example.rentalhub.ui.components.ShimmerList
import com.example.rentalhub.ui.components.StatCard
import com.example.rentalhub.ui.components.SurfaceCardBox
import com.example.rentalhub.ui.theme.SlideUpFadeIn
import com.example.rentalhub.ui.theme.UiDimens
import com.example.rentalhub.util.Formatters
import com.example.rentalhub.util.pdf.DocumentShare
import com.example.rentalhub.util.pdf.ReportExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ReportsViewModel = hiltViewModel(),
    onTotalCollectionsClick: () -> Unit = {},
    onFineCollectionsClick: () -> Unit = {},
    onTotalPaymentsClick: () -> Unit = {},
    onActiveLeasesClick: () -> Unit = {},
    onTotalPropertiesClick: () -> Unit = {},
    onOccupiedClick: () -> Unit = {},
    onVacantClick: () -> Unit = {},
    onOccupancyRateClick: () -> Unit = {},
    onPropertyTypeClick: (PropertyType) -> Unit = {},
    onBack: () -> Unit = {}
) {
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val period by viewModel.period.collectAsStateWithLifecycle()
    val selectedReport by viewModel.selectedReport.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showExportSheet by remember { mutableStateOf(false) }
    val exportSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun runExport(action: ExportAction) {
        showExportSheet = false
        scope.launch {
            val message = withContext(Dispatchers.IO) {
                performExport(context, snapshot, selectedReport, action)
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            AppBackTopBar(title = "Reports & Analytics", onBack = onBack) {
                IconButton(onClick = { showExportSheet = true }) {
                    Icon(Icons.Default.IosShare, contentDescription = "Export report", tint = Teal)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = DarkNavy
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UiDimens.screenHorizontal, vertical = UiDimens.screenVertical),
            verticalArrangement = Arrangement.spacedBy(UiDimens.itemSpacing)
        ) {
            PeriodSelector(selected = period, onSelect = viewModel::selectPeriod)

            if (isLoading) {
                ShimmerCard(height = 120.dp)
                ShimmerCard(height = 120.dp)
                ShimmerList(count = 4)
                Spacer(Modifier.height(UiDimens.screenVertical))
                return@Column
            }

            HeadlineStats(
                snapshot = snapshot,
                onTotalCollectionsClick = onTotalCollectionsClick,
                onFineCollectionsClick = onFineCollectionsClick,
                onTotalPaymentsClick = onTotalPaymentsClick
            )

            ReportTypeSelector(selected = selectedReport, onSelect = viewModel::selectReport)

            when (selectedReport) {
                ReportType.OVERVIEW -> OverviewReport(
                    snapshot = snapshot,
                    onActiveLeasesClick = onActiveLeasesClick,
                    onTotalPropertiesClick = onTotalPropertiesClick,
                    onOccupiedClick = onOccupiedClick,
                    onVacantClick = onVacantClick,
                    onOccupancyRateClick = onOccupancyRateClick,
                    onPropertyTypeClick = onPropertyTypeClick
                )
                ReportType.COLLECTIONS_DAILY -> DailyCollectionsReport(snapshot)
                ReportType.COLLECTIONS_MONTHLY -> MonthlyCollectionsReport(snapshot)
                ReportType.DUE -> DueReport(snapshot)
                ReportType.OUTSTANDING -> OutstandingReport(snapshot)
                ReportType.FINE -> FineReport(snapshot)
                ReportType.PROPERTY -> PropertyReport(snapshot)
                ReportType.OCCUPANCY -> OccupancyReport(snapshot, onPropertyTypeClick)
                ReportType.CUSTOMER -> CustomerReport(snapshot)
            }

            Text(
                text = "Generated ${Formatters.dateTime(snapshot.generatedAt)} • ${snapshot.range.label}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(Modifier.height(UiDimens.screenVertical))
        }
    }

    if (showExportSheet) {
        ModalBottomSheet(
            onDismissRequest = { showExportSheet = false },
            sheetState = exportSheetState,
            containerColor = SurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = UiDimens.screenHorizontal)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Export ${selectedReport.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                ExportOption(Icons.Default.PictureAsPdf, "Share as PDF", "Send via WhatsApp, email or Drive") {
                    runExport(ExportAction.SHARE_PDF)
                }
                ExportOption(Icons.Default.Download, "Save PDF to Downloads", "Keep an offline copy on this device") {
                    runExport(ExportAction.DOWNLOAD_PDF)
                }
                ExportOption(Icons.Default.TableChart, "Share as CSV", "Open in Excel or Google Sheets") {
                    runExport(ExportAction.SHARE_CSV)
                }
            }
        }
    }
}

private enum class ExportAction { SHARE_PDF, DOWNLOAD_PDF, SHARE_CSV }

private fun performExport(
    context: Context,
    snapshot: ReportsSnapshot,
    type: ReportType,
    action: ExportAction
): String {
    return when (action) {
        ExportAction.SHARE_PDF -> {
            val file = ReportExporter.createPdf(context, snapshot, type)
                ?: return "Could not build the PDF"
            context.startActivity(
                DocumentShare.shareIntent(
                    context = context,
                    file = file,
                    subject = "RentalHub ${type.title}",
                    body = ReportExporter.summaryText(snapshot, type)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            "Sharing ${type.title}"
        }
        ExportAction.DOWNLOAD_PDF -> {
            val file = ReportExporter.createPdf(context, snapshot, type)
                ?: return "Could not build the PDF"
            val saved = DocumentShare.saveToDownloads(context, file, ReportExporter.fileName(type, "pdf"))
            saved?.let { "Saved to $it" } ?: "Could not save to Downloads"
        }
        ExportAction.SHARE_CSV -> {
            val file = ReportExporter.createCsv(context, snapshot, type)
                ?: return "Could not build the CSV"
            context.startActivity(
                DocumentShare.shareIntent(
                    context = context,
                    file = file,
                    subject = "RentalHub ${type.title} (CSV)",
                    body = ReportExporter.summaryText(snapshot, type)
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            "Sharing ${type.title} as CSV"
        }
    }
}

@Composable
private fun ExportOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Teal, modifier = Modifier.size(24.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeriodSelector(selected: ReportPeriod, onSelect: (ReportPeriod) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ReportPeriod.entries.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(option.label) },
                leadingIcon = if (option == selected) {
                    { Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else {
                    null
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Teal.copy(alpha = 0.18f),
                    selectedLabelColor = Teal,
                    selectedLeadingIconColor = Teal
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportTypeSelector(selected: ReportType, onSelect: (ReportType) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ReportType.entries.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(option.shortTitle) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Purple.copy(alpha = 0.2f),
                    selectedLabelColor = PurpleLight
                )
            )
        }
    }
}

@Composable
private fun HeadlineStats(
    snapshot: ReportsSnapshot,
    onTotalCollectionsClick: () -> Unit,
    onFineCollectionsClick: () -> Unit,
    onTotalPaymentsClick: () -> Unit
) {
    val f = snapshot.financial
    SlideUpFadeIn(index = 0) {
        StatRow {
            StatCard(
                title = "Collected (${snapshot.range.label})",
                value = Formatters.currencyShort(f.totalCollected),
                icon = Icons.Default.CurrencyRupee,
                gradientColors = listOf(TealLight, Teal),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = true,
                onClick = onTotalCollectionsClick
            )
            StatCard(
                title = "Outstanding",
                value = Formatters.currencyShort(f.totalOutstanding),
                icon = Icons.Default.Warning,
                gradientColors = listOf(RedLight, Red),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = true
            )
        }
    }
    SlideUpFadeIn(index = 1) {
        StatRow {
            StatCard(
                title = "Fines Collected",
                value = Formatters.currencyShort(f.fineCollected),
                icon = Icons.Default.Warning,
                gradientColors = listOf(AmberLight, Amber),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = true,
                onClick = onFineCollectionsClick
            )
            StatCard(
                title = "Transactions",
                value = "${f.transactionCount}",
                icon = Icons.Default.Receipt,
                gradientColors = listOf(BlueLight, Blue),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                compact = true,
                onClick = onTotalPaymentsClick
            )
        }
    }
}

@Composable
private fun OverviewReport(
    snapshot: ReportsSnapshot,
    onActiveLeasesClick: () -> Unit,
    onTotalPropertiesClick: () -> Unit,
    onOccupiedClick: () -> Unit,
    onVacantClick: () -> Unit,
    onOccupancyRateClick: () -> Unit,
    onPropertyTypeClick: (PropertyType) -> Unit
) {
    val occupancy = snapshot.occupancy

    SectionHeader("Portfolio", subtitle = "${occupancy.total} properties under management")
    StatRow {
        StatCard(
            title = "Total Properties",
            value = "${occupancy.total}",
            icon = Icons.Default.LocationCity,
            gradientColors = listOf(BlueLight, Blue),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            compact = true,
            onClick = onTotalPropertiesClick
        )
        StatCard(
            title = "Occupied",
            value = "${occupancy.occupied}",
            icon = Icons.Default.Home,
            gradientColors = listOf(TealLight, Teal),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            compact = true,
            onClick = onOccupiedClick
        )
    }
    StatRow {
        StatCard(
            title = "Vacant",
            value = "${occupancy.vacant}",
            icon = Icons.Default.HomeWork,
            gradientColors = listOf(PurpleLight, Purple),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            compact = true,
            onClick = onVacantClick
        )
        StatCard(
            title = "Occupancy Rate",
            value = "${occupancy.occupancyRate}%",
            icon = Icons.Default.Percent,
            gradientColors = listOf(AmberLight, Amber),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            compact = true,
            onClick = onOccupancyRateClick
        )
    }

    SectionHeader("Collection Trend", subtitle = "Last 12 months")
    SurfaceCardBox {
        if (snapshot.monthlyCollections.isEmpty()) {
            Text("No collections recorded yet", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        } else {
            MiniBarChart(
                entries = snapshot.monthlyCollections.reversed().map {
                    BarChartEntry(it.label.take(3), it.total)
                },
                valueFormatter = { Formatters.currencyShort(it) }
            )
        }
    }

    SectionHeader("Summary")
    SurfaceCardBox {
        DetailRow("Rent collected", Formatters.currency(snapshot.financial.rentCollected))
        DetailRow("Fine collected", Formatters.currency(snapshot.financial.fineCollected), valueColor = AmberLight)
        DetailRow("Total collected", Formatters.currency(snapshot.financial.totalCollected), valueColor = GreenLight)
        DetailRow("Successful payments", "${snapshot.financial.successCount}")
        if (snapshot.financial.pendingCount > 0) {
            DetailRow("Pending payments", "${snapshot.financial.pendingCount}", valueColor = AmberLight)
        }
        if (snapshot.financial.failedCount > 0) {
            DetailRow("Failed payments", "${snapshot.financial.failedCount}", valueColor = RedLight)
        }
        DetailRow("Rent outstanding", Formatters.currency(snapshot.financial.rentOutstanding), valueColor = RedLight)
        DetailRow("Fine outstanding", Formatters.currency(snapshot.financial.fineOutstanding), valueColor = RedLight)
        DetailRow("Active leases", "${snapshot.customers.count { it.isActive }}")
        DetailRow("Monthly rent roll", Formatters.currency(occupancy.realisedMonthlyRent))
        DetailRow("Vacancy loss / month", Formatters.currency(occupancy.vacancyLoss), valueColor = AmberLight)
    }

    SectionHeader("Property Types")
    occupancy.byType.chunked(2).forEach { pair ->
        StatRow {
            pair.forEach { typeStat ->
                val (icon, colors) = iconAndColorsFor(typeStat.type)
                StatCard(
                    title = typeStat.type.displayName() + "s",
                    value = "${typeStat.total}",
                    icon = icon,
                    gradientColors = colors,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    compact = true,
                    onClick = { onPropertyTypeClick(typeStat.type) }
                )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
        }
    }
    if (occupancy.byType.isEmpty()) {
        EmptyReportNote("Add properties to see the type breakdown")
    }

    Spacer(Modifier.height(4.dp))
    SurfaceCardBox {
        Text(
            "Active leases",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
        Text(
            "${snapshot.customers.count { it.isActive }} of ${snapshot.customers.size} tenants",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 2.dp)
        )
        Spacer(Modifier.height(10.dp))
        ProgressMeter(
            fraction = if (snapshot.customers.isEmpty()) 0f
            else snapshot.customers.count { it.isActive }.toFloat() / snapshot.customers.size
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Tap to manage leases",
            style = MaterialTheme.typography.bodySmall,
            color = Teal,
            modifier = Modifier.clickable(onClick = onActiveLeasesClick)
        )
    }
}

@Composable
private fun DailyCollectionsReport(snapshot: ReportsSnapshot) {
    SectionHeader("Daily Collections", subtitle = snapshot.range.label)
    if (snapshot.dailyCollections.isEmpty()) {
        EmptyReportNote("No payments recorded in this period")
        return
    }
    MiniBarChart(
        entries = snapshot.dailyCollections.take(10).reversed().map { BarChartEntry(it.label, it.total) },
        valueFormatter = { Formatters.currencyShort(it) }
    )
    Spacer(Modifier.height(4.dp))
    DataTable(
        headers = listOf("Date", "Txns", "Rent", "Fine", "Total"),
        rows = snapshot.dailyCollections.map {
            listOf(
                Formatters.date(it.periodStart),
                "${it.transactions}",
                Formatters.currencyCompact(it.rentCollected),
                Formatters.currencyCompact(it.fineCollected),
                Formatters.currencyCompact(it.total)
            )
        },
        weights = listOf(1.4f, 0.6f, 1f, 1f, 1.1f)
    )
}

@Composable
private fun MonthlyCollectionsReport(snapshot: ReportsSnapshot) {
    SectionHeader("Monthly Collections", subtitle = "Last 12 months")
    if (snapshot.monthlyCollections.isEmpty()) {
        EmptyReportNote("No payments recorded yet")
        return
    }
    MiniBarChart(
        entries = snapshot.monthlyCollections.reversed().map { BarChartEntry(it.label.take(3), it.total) },
        valueFormatter = { Formatters.currencyShort(it) }
    )
    Spacer(Modifier.height(4.dp))
    DataTable(
        headers = listOf("Month", "Txns", "Rent", "Fine", "Total"),
        rows = snapshot.monthlyCollections.map {
            listOf(
                it.label,
                "${it.transactions}",
                Formatters.currencyCompact(it.rentCollected),
                Formatters.currencyCompact(it.fineCollected),
                Formatters.currencyCompact(it.total)
            )
        },
        weights = listOf(1.4f, 0.6f, 1f, 1f, 1.1f)
    )
}

@Composable
private fun DueReport(snapshot: ReportsSnapshot) {
    SectionHeader("Due Report", subtitle = "${snapshot.dues.size} lease(s) with rent due")
    if (snapshot.dues.isEmpty()) {
        EmptyReportNote("Every tenant is up to date")
        return
    }
    DataTable(
        headers = listOf("Tenant", "Property", "Due Month", "Late", "Amount"),
        rows = snapshot.dues.map {
            listOf(
                it.tenantName,
                it.propertyName,
                it.rentMonthLabel,
                if (it.isOverdue) "${it.daysOverdue}d" else "—",
                Formatters.currencyCompact(it.amountDue)
            )
        },
        weights = listOf(1.3f, 1.4f, 1f, 0.6f, 1.1f),
        minTableWidth = 620.dp
    )
}

@Composable
private fun OutstandingReport(snapshot: ReportsSnapshot) {
    SectionHeader(
        "Outstanding Report",
        subtitle = "Total ${Formatters.currency(snapshot.financial.totalOutstanding)}"
    )
    if (snapshot.outstanding.isEmpty()) {
        EmptyReportNote("Nothing outstanding — all rent settled")
        return
    }
    DataTable(
        headers = listOf("Tenant", "Property", "Months", "Rent Due", "Fine", "Total"),
        rows = snapshot.outstanding.map {
            listOf(
                it.tenantName,
                it.propertyName,
                "${it.unpaidMonths}",
                Formatters.currencyCompact(it.rentOutstanding),
                Formatters.currencyCompact(it.fineOutstanding),
                Formatters.currencyCompact(it.total)
            )
        },
        weights = listOf(1.2f, 1.3f, 0.6f, 1f, 0.9f, 1f),
        minTableWidth = 680.dp
    )
}

@Composable
private fun FineReport(snapshot: ReportsSnapshot) {
    SectionHeader(
        "Fine Report",
        subtitle = "Collected ${Formatters.currency(snapshot.financial.fineCollected)}"
    )
    if (snapshot.fines.isEmpty()) {
        EmptyReportNote("No fines charged or accrued")
        return
    }
    DataTable(
        headers = listOf("Tenant", "Property", "Per Day", "Late", "Collected", "Pending"),
        rows = snapshot.fines.map {
            listOf(
                it.tenantName,
                it.propertyName,
                Formatters.currencyCompact(it.finePerDay),
                "${it.overdueDays}d",
                Formatters.currencyCompact(it.fineCollected),
                Formatters.currencyCompact(it.fineOutstanding)
            )
        },
        weights = listOf(1.2f, 1.3f, 0.8f, 0.6f, 1f, 1f),
        minTableWidth = 700.dp
    )
}

@Composable
private fun PropertyReport(snapshot: ReportsSnapshot) {
    SectionHeader("Property Report", subtitle = "${snapshot.properties.size} properties")
    if (snapshot.properties.isEmpty()) {
        EmptyReportNote("No properties added yet")
        return
    }
    DataTable(
        headers = listOf("Ref", "Name", "Type", "Status", "Tenant", "Rent"),
        rows = snapshot.properties.map {
            listOf(
                it.propertyRef,
                it.name,
                it.type.displayName(),
                it.status.name.lowercase().replaceFirstChar { c -> c.uppercase() },
                it.tenantName ?: "—",
                Formatters.currencyCompact(it.monthlyRent)
            )
        },
        weights = listOf(0.8f, 1.3f, 0.9f, 0.9f, 1.2f, 1f),
        minTableWidth = 720.dp
    )
    Spacer(Modifier.height(4.dp))
    SectionHeader("Utility Connections", subtitle = "EB & water numbers on record")
    DataTable(
        headers = listOf("Property", "EB Service No.", "Water Connection No."),
        rows = snapshot.properties.map {
            listOf(it.name, it.ebServiceNumber ?: "—", it.waterConnectionNumber ?: "—")
        },
        weights = listOf(1.2f, 1.2f, 1.4f),
        highlightLastColumn = false,
        minTableWidth = 600.dp
    )
}

@Composable
private fun OccupancyReport(
    snapshot: ReportsSnapshot,
    onPropertyTypeClick: (PropertyType) -> Unit
) {
    val occupancy = snapshot.occupancy
    SectionHeader("Occupancy Report", subtitle = "${occupancy.occupancyRate}% occupied")
    SurfaceCardBox {
        Text(
            "${occupancy.occupied} of ${occupancy.total} occupied",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))
        ProgressMeter(
            fraction = if (occupancy.total == 0) 0f else occupancy.occupied.toFloat() / occupancy.total
        )
        Spacer(Modifier.height(14.dp))
        DetailRow("Occupied", "${occupancy.occupied}", valueColor = GreenLight)
        DetailRow("Vacant", "${occupancy.vacant}", valueColor = AmberLight)
        DetailRow("Under maintenance", "${occupancy.maintenance}")
        DetailRow("Potential rent roll", Formatters.currency(occupancy.potentialMonthlyRent))
        DetailRow("Realised rent roll", Formatters.currency(occupancy.realisedMonthlyRent), valueColor = GreenLight)
        DetailRow("Vacancy loss / month", Formatters.currency(occupancy.vacancyLoss), valueColor = RedLight)
    }
    if (occupancy.byType.isEmpty()) {
        EmptyReportNote("Add properties to see occupancy by type")
        return
    }
    Spacer(Modifier.height(4.dp))
    DataTable(
        headers = listOf("Type", "Total", "Occupied", "Vacant", "Rate"),
        rows = occupancy.byType.map {
            listOf(it.type.displayName(), "${it.total}", "${it.occupied}", "${it.vacant}", "${it.occupancyRate}%")
        },
        weights = listOf(1.3f, 0.8f, 1f, 0.8f, 0.8f),
        onRowClick = { index -> occupancy.byType.getOrNull(index)?.let { onPropertyTypeClick(it.type) } }
    )
}

@Composable
private fun CustomerReport(snapshot: ReportsSnapshot) {
    SectionHeader("Customer Report", subtitle = "${snapshot.customers.size} tenants on record")
    if (snapshot.customers.isEmpty()) {
        EmptyReportNote("No tenants added yet")
        return
    }
    DataTable(
        headers = listOf("Tenant", "Mobile", "Property", "Rent", "Paid", "Due"),
        rows = snapshot.customers.map {
            listOf(
                it.name,
                it.mobile.ifBlank { "—" },
                it.propertyName,
                Formatters.currencyCompact(it.monthlyRent),
                Formatters.currencyCompact(it.totalPaid),
                Formatters.currencyCompact(it.outstanding + it.fineOutstanding)
            )
        },
        weights = listOf(1.2f, 1.1f, 1.3f, 0.9f, 0.9f, 0.9f),
        minTableWidth = 720.dp
    )
}

@Composable
private fun EmptyReportNote(message: String) {
    SurfaceCardBox {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(10.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
    }
}

@Composable
private fun StatRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

private fun iconAndColorsFor(type: PropertyType) = when (type) {
    PropertyType.HOUSE -> Icons.Default.House to listOf(TealLight, TealDark)
    PropertyType.APARTMENT -> Icons.Default.Apartment to listOf(BlueLight, Blue)
    PropertyType.VILLA -> Icons.Default.Villa to listOf(PurpleLight, Purple)
    PropertyType.SHOP -> Icons.Default.Store to listOf(AmberLight, Amber)
    PropertyType.COMMERCIAL -> Icons.Default.Business to listOf(RedLight, Red)
}
