package net.opatry.resume.designsystem.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import net.opatry.resume.designsystem.component.PaperButton
import net.opatry.resume.designsystem.component.PaperOutlinedButton
import net.opatry.resume.designsystem.component.PaperProgressBar
import net.opatry.resume.designsystem.component.PaperSnackbar
import net.opatry.resume.designsystem.component.PaperTabs
import net.opatry.resume.designsystem.component.StatusMessage
import net.opatry.resume.designsystem.component.ButtonIcon
import net.opatry.resume.designsystem.icon.LucideIcons
import net.opatry.resume.designsystem.paper.PaperBar
import net.opatry.resume.designsystem.paper.PaperBarItem
import net.opatry.resume.designsystem.paper.PaperDialogSheet
import net.opatry.resume.designsystem.theme.MyResumeTheme

@Preview(name = "Buttons", showBackground = true)
@Composable
private fun PaperButtonsPreview() {
    MyResumeTheme {
        Column(Modifier.padding(16.dp)) {
            PaperButton(onClick = {}) {
                ButtonIcon(LucideIcons.Briefcase)
                Text("Main action")
            }
            PaperButton(onClick = {}, isBusy = true) {
                Text("Busy")
            }
            PaperOutlinedButton(onClick = {}) {
                Text("Secondary action")
            }
        }
    }
}

@Preview(name = "Status message", showBackground = true, widthDp = 390)
@Composable
private fun StatusMessagePreview() {
    MyResumeTheme {
        StatusMessage(LucideIcons.FileX, "The resume is empty.")
    }
}

@Preview(name = "Status message with action", showBackground = true, widthDp = 390)
@Composable
private fun StatusMessageActionPreview() {
    MyResumeTheme {
        StatusMessage(LucideIcons.GlobeOff, "No connection.") {
            PaperButton(onClick = {}) { Text("Retry") }
        }
    }
}

@Preview(name = "Tabs", showBackground = true, widthDp = 390)
@Composable
private fun PaperTabsPreview() {
    MyResumeTheme {
        PaperTabs(titles = listOf("Overview", "Details"), selectedIndex = 0, onSelect = {})
    }
}

@Preview(name = "Progress", showBackground = true, widthDp = 390)
@Composable
private fun PaperProgressBarPreview() {
    MyResumeTheme {
        PaperProgressBar(progress = 0.6f, contentDescription = null, modifier = Modifier.fillMaxWidth().padding(16.dp))
    }
}

@Preview(name = "Snackbar", showBackground = true, widthDp = 390)
@Composable
private fun PaperSnackbarPreview() {
    MyResumeTheme {
        PaperSnackbar(message = "The resume is not up to date.")
    }
}

@Preview(name = "Dialog", showBackground = true, widthDp = 390)
@Composable
private fun PaperDialogPreview() {
    MyResumeTheme {
        PaperDialogSheet(
            title = "Reset the saved resume?",
            text = "It is downloaded again the next time the app opens.",
            confirmLabel = "Reset",
            dismissLabel = "Cancel",
            onConfirm = {},
            onDismiss = {},
            modifier = Modifier.padding(24.dp),
        )
    }
}

@Preview(name = "Bottom bar", showBackground = true, widthDp = 390)
@Composable
private fun PaperBarPreview() {
    MyResumeTheme {
        PaperBar(
            items = listOf(
                PaperBarItem("Profile", LucideIcons.IdCard),
                PaperBarItem("Career", LucideIcons.Route),
                PaperBarItem("Skills", LucideIcons.Shapes),
            ),
            selectedIndex = 1,
            onSelect = {},
        )
    }
}
