package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CheckPointStatus
import com.example.model.OverallCheckStatus
import com.example.ui.theme.FailRed
import com.example.ui.theme.FailRedBg
import com.example.ui.theme.GgpGreenContainer
import com.example.ui.theme.GgpGreenPrimary
import com.example.ui.theme.GgpYellowAccent
import com.example.ui.theme.PassGreen
import com.example.ui.theme.PassGreenBg
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberBg

@Composable
fun CorporateLetterheadCard(
    documentNumber: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_ggp),
                        contentDescription = stringResource(id = R.string.cd_company_logo),
                        modifier = Modifier.size(60.dp),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.company_name),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GgpGreenPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(id = R.string.department_name),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (documentNumber.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "No. Form: $documentNumber",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Double accent border echoing the Word letterhead
            HorizontalDivider(thickness = 2.dp, color = GgpGreenPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            HorizontalDivider(thickness = 2.dp, color = GgpYellowAccent)
        }
    }
}

@Composable
fun CheckStatusPill(
    status: CheckPointStatus,
    modifier: Modifier = Modifier,
) {
    val (label, bg, fg, icon) = when (status) {
        CheckPointStatus.PASS -> Quadruple(
            stringResource(id = R.string.status_pass),
            PassGreenBg,
            PassGreen,
            Icons.Rounded.CheckCircle
        )
        CheckPointStatus.FAIL -> Quadruple(
            stringResource(id = R.string.status_fail),
            FailRedBg,
            FailRed,
            Icons.Rounded.Error
        )
        CheckPointStatus.INCOMPLETE -> Quadruple(
            stringResource(id = R.string.status_incomplete),
            PendingAmberBg,
            PendingAmber,
            Icons.Rounded.Schedule
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

@Composable
fun OverallStatusBanner(
    overallStatus: OverallCheckStatus,
    passCount: Int,
    failCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier,
) {
    val (title, subtitle, bg, fg, icon) = when (overallStatus) {
        OverallCheckStatus.PASS -> Quintuple(
            "MEMENUHI SYARAT (PASS)",
            "$passCount dari $totalCount titik pengujian dalam batas toleransi.",
            GgpGreenContainer,
            PassGreen,
            Icons.Rounded.CheckCircle
        )
        OverallCheckStatus.FAIL -> Quintuple(
            "TIDAK MEMENUHI SYARAT (FAIL)",
            "Ditemukan $failCount titik melebihi batas toleransi. Perlu kalibrasi ulang.",
            FailRedBg,
            FailRed,
            Icons.Rounded.Error
        )
        OverallCheckStatus.INCOMPLETE -> Quintuple(
            "MENUNGGU DATA PENGUJIAN",
            "Lengkapi pembacaan & toleransi pada seluruh titik uji ($passCount/$totalCount selesai).",
            PendingAmberBg,
            PendingAmber,
            Icons.Rounded.Schedule
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = fg,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = fg
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
private data class Quintuple<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E,
)
