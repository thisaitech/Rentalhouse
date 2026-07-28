package com.example.rentalhub.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.rentalhub.theme.Red
import com.example.rentalhub.theme.Teal
import com.example.rentalhub.theme.TextMuted
import com.example.rentalhub.theme.TextPrimary

/**
 * Renders [content] only when the signed-in role is allowed to see it.
 *
 * Admin and customer destinations live in one graph, so without this a customer
 * session that reached an admin route (deep link, restored back stack, or a
 * mis-wired callback) would render admin data. Denied navigation is a dead end
 * rather than a silent redirect so the attempt stays visible to the user.
 */
@Composable
fun RoleGuard(
    hasAccess: Boolean,
    onExit: () -> Unit,
    content: @Composable () -> Unit
) {
    if (hasAccess) {
        content()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.Lock,
            contentDescription = null,
            tint = Red,
            modifier = Modifier.size(56.dp)
        )
        Text(
            "Access Denied",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            "Your account does not have permission to open this screen.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        TextButton(onClick = onExit, modifier = Modifier.padding(top = 12.dp)) {
            Text("Go back", color = Teal)
        }
    }
}

/**
 * Registers a destination whose content is wrapped in [RoleGuard]. [hasAccess] is
 * evaluated during composition, so it re-checks whenever the signed-in role changes.
 */
inline fun <reified T : Any> NavGraphBuilder.roleGuarded(
    noinline hasAccess: () -> Boolean,
    noinline onExit: () -> Unit,
    noinline content: @Composable (NavBackStackEntry) -> Unit
) {
    composable<T> { entry ->
        RoleGuard(hasAccess = hasAccess(), onExit = onExit) { content(entry) }
    }
}
