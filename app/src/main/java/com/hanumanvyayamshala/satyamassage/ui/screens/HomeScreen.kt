package com.hanumanvyayamshala.satyamassage.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hanumanvyayamshala.satyamassage.model.PractitionerInfo
import com.hanumanvyayamshala.satyamassage.model.SessionPackage
import com.hanumanvyayamshala.satyamassage.ui.components.PrimaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SavingsBadge
import com.hanumanvyayamshala.satyamassage.ui.components.SecondaryActionButton
import com.hanumanvyayamshala.satyamassage.ui.components.SectionCard
import com.hanumanvyayamshala.satyamassage.ui.components.SectionTitle
import com.hanumanvyayamshala.satyamassage.ui.theme.Cream
import com.hanumanvyayamshala.satyamassage.ui.theme.Maroon
import com.hanumanvyayamshala.satyamassage.ui.theme.Terracotta
import com.hanumanvyayamshala.satyamassage.util.toRupees

@Composable
fun HomeScreen(
    onBook: (SessionPackage?) -> Unit,
    onCall: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        PractitionerHeader()

        SectionCard(title = "About the Practice") {
            Text(PractitionerInfo.ABOUT, style = MaterialTheme.typography.bodyLarge)
            listOf(
                "Gentle care for elders",
                "Relief from stiffness, strain & fatigue",
                "He comes to your home",
            ).forEach { point ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(point, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        SectionTitle("Simple, Clear Pricing")
        PricingCard(SessionPackage.SINGLE, onClick = { onBook(SessionPackage.SINGLE) })
        PricingCard(SessionPackage.FIVE_PACK, onClick = { onBook(SessionPackage.FIVE_PACK) })

        PrimaryActionButton(
            text = "Book a Home Session",
            onClick = { onBook(null) },
            icon = Icons.Filled.DateRange,
        )
        SecondaryActionButton(
            text = "Call ${PractitionerInfo.NAME}",
            onClick = onCall,
            icon = Icons.Filled.Phone,
        )

        Text(
            "Each session is 1 hour, at your home. Booking takes about a minute.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )
    }
}

@Composable
private fun PractitionerHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(Terracotta, Maroon)))
            .padding(24.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(76.dp).clip(CircleShape).background(Cream),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "SV",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = Maroon,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        PractitionerInfo.NAME,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        PractitionerInfo.AKHADA,
                        style = MaterialTheme.typography.titleSmall,
                        color = Cream,
                    )
                }
            }
            Text(
                PractitionerInfo.TRADITION,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
            Text(
                "Age-old bodywork from the akhada, offered with respect for seniors and for those recovering from injury.",
                style = MaterialTheme.typography.bodyMedium,
                color = Cream,
            )
        }
    }
}

@Composable
private fun PricingCard(pkg: SessionPackage, onClick: () -> Unit) {
    val highlight = pkg == SessionPackage.FIVE_PACK
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClickLabel = "Book ${pkg.title}", role = Role.Button, onClick = onClick),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (highlight) 2.5.dp else 1.5.dp,
            if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (highlight) SavingsBadge("Best Value · Save ${pkg.savings.toRupees()}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(pkg.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        pkg.durationLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    pkg.total.toRupees(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                when (pkg) {
                    SessionPackage.SINGLE -> "₹500 massage + ₹250 home visit = ₹750 total"
                    SessionPackage.FIVE_PACK -> "All-inclusive — visiting charges included"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Tap to book this",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
