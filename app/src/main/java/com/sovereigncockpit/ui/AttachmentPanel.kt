// File: app/src/main/java/com/sovereigncockpit/ui/AttachmentPanel.kt
package com.sovereigncockpit.ui

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sovereigncockpit.R // To access drawable resources for icons

/**
 * [AttachmentPanel] provides a pop-up menu of actions related to attachments and advanced AI functions.
 * This panel is triggered by the paperclip icon in the message input field on the [CockpitScreen].
 *
 * Each option in the panel corresponds to a specific action, which is handled by its respective
 * callback function. This architecture ensures that the AttachmentPanel is a UI-only component,
 * delegating its actions to the appropriate ViewModels or managers.
 *
 * @param onFilePicked Callback for when a generic file is picked. Provides the [Uri] of the selected file.
 * @param onImageCaptured Callback for when an image is captured (e.g., via camera). Provides the [Uri] of the image.
 * @param onVoiceToggle Callback to toggle voice recording/listening.
 * @param onVaultInject Callback to initiate injecting content from the Vault.
 * @param onGenerateImage Callback to trigger image generation from text.
 * @param onDeepResearch Callback to activate a deep research mode for the AI.
 * @param onThinkLonger Callback to instruct the AI to spend more time thinking/processing.
 * @param onStudyLearn Callback to activate a study and learning mode for knowledge acquisition.
 * @param onWebSearch Callback to perform an integrated web search.
 * @param onToggleBuild Callback to toggle a build process (e.g., in Blackbox).
 * @param onToggleMess Callback to toggle the "Mess Mode" for creative/chaotic output.
 * @param onDismiss Callback to dismiss the attachment panel, typically when an action is selected or user taps outside.
 */
@Composable
fun AttachmentPanel(
    onFilePicked: (Uri) -> Unit,
    onImageCaptured: (Uri) -> Unit,
    onVoiceToggle: () -> Unit,
    onVaultInject: () -> Unit,
    onGenerateImage: () -> Unit,
    onDeepResearch: () -> Unit,
    onThinkLonger: () -> Unit,
    onStudyLearn: () -> Unit,
    onWebSearch: () -> Unit,
    onToggleBuild: () -> Unit,
    onToggleMess: () -> Unit,
    onDismiss: () -> Unit
) {
    // Column that serves as the root for the attachment panel.
    // It is designed to appear as a bottom sheet.
    Column(
        modifier = Modifier
            .fillMaxWidth() // Takes full width
            .background(Color(0xFF121417)) // Dark background color matching the bottom bar
            .padding(16.dp) // Padding around the panel's content
    ) {
        // Each AttachmentOption corresponds to a specific action.

        // Standard File Operations
        AttachmentOption("Send File", R.drawable.ic_file) { onFilePicked(Uri.EMPTY) } // Note: Uri.EMPTY will be replaced by actual file picker result
        AttachmentOption("Capture Image", R.drawable.ic_camera) { onImageCaptured(Uri.EMPTY) } // Actual URI will come from camera intent
        AttachmentOption("Record Voice", R.drawable.ic_mic) { onVoiceToggle() }

        // Vault and System Integration
        AttachmentOption("Inject from Vault", R.drawable.ic_vault) { onVaultInject() }

        // Core AI Capability Triggers (from your detailed specifications)
        AttachmentOption("Generate Image", R.drawable.ic_generate_image) { onGenerateImage() }
        AttachmentOption("Deep Research", R.drawable.ic_deep_research) { onDeepResearch() }
        AttachmentOption("Think Longer", R.drawable.ic_think_longer) { onThinkLonger() }
        AttachmentOption("Study & Learn", R.drawable.ic_study_learn) { onStudyLearn() }
        AttachmentOption("Web Search", R.drawable.ic_web_search) { onWebSearch() }

        // Mode Toggles (from your detailed specifications)
        // If a project is being built or manipulated in Blackbox, this can switch its state.
        AttachmentOption("Toggle Build", R.drawable.ic_toggle_build) { onToggleBuild() }
        // Activates/deactivates a "Mess Mode" for the AI (creative chaos).
        AttachmentOption("Toggle Mess Mode", R.drawable.ic_mess_mode) { onToggleMess() }
    }
}

/**
 * A reusable Composable for each individual option within the [AttachmentPanel].
 * It displays an icon and text, and is clickable.
 *
 * @param title The text label for the attachment option.
 * @param icon The drawable resource ID for the icon to be displayed.
 * @param onClick A callback function invoked when this option is clicked.
 */
@Composable
private fun AttachmentOption(
    title: String,
    @DrawableRes icon: Int, // Annotation ensures the provided Int is a drawable resource ID
    onClick: () -> Unit
) {
    // Row to hold the icon and title horizontally.
    Row(
        verticalAlignment = Alignment.CenterVertically, // Vertically center the icon and text
        modifier = Modifier
            .fillMaxWidth() // Item takes full width
            .clickable { onClick() } // Make the entire row clickable
            .padding(vertical = 12.dp) // Vertical padding for spacing
    ) {
        // Icon display. Tinted White for consistency, with Cyan text.
        Icon(
            painterResource(id = icon),
            contentDescription = title, // Accessibility content description
            tint = Color.White
        )
        // Spacer for horizontal separation.
        Spacer(modifier = Modifier.width(10.dp))
        // Text label for the option. Cyan color as per typical UI elements.
        Text(title, color = Color.Cyan, fontSize = 16.sp)
    }
}
