package net.opatry.resume.ui.profile

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.model.Profile
import net.opatry.resume.ui.component.HeaderPin
import net.opatry.resume.ui.preview.PreviewData
import net.opatry.resume.ui.preview.ProfileProvider

@Preview(name = "Profile", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfileSectionPreview(@PreviewParameter(ProfileProvider::class) profile: Profile) {
    MyResumeTheme {
        ProfileSection(
            profile = profile,
            pin = rememberPin(),
            reveal = ProfileReveal(isDone = true),
            onOpenLink = {},
            onContactOpen = {},
            onOpenAbout = {},
        )
    }
}

@Preview(name = "Profile, largest font", showBackground = true, widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun ProfileLargeFontPreview() {
    MyResumeTheme {
        ProfileSection(
            profile = PreviewData.profileWithPicture,
            pin = rememberPin(),
            reveal = ProfileReveal(isDone = true),
            onOpenLink = {},
            onContactOpen = {},
            onOpenAbout = {},
        )
    }
}

@Preview(name = "Profile, landscape", showBackground = true, widthDp = 844, heightDp = 390)
@Composable
private fun ProfileLandscapePreview() {
    MyResumeTheme {
        ProfileSection(
            profile = PreviewData.profileWithPicture,
            pin = rememberPin(),
            reveal = ProfileReveal(isDone = true),
            onOpenLink = {},
            onContactOpen = {},
            onOpenAbout = {},
        )
    }
}

@Preview(name = "Profile photo", showBackground = true)
@Composable
private fun ProfilePhotoPreview() {
    MyResumeTheme {
        // Coil does not load in a preview: the placeholder stays on the print.
        ProfilePhoto(pictureUrl = "https://example.com/picture.jpg")
    }
}

@Preview(name = "Profile photo, doodled", showBackground = true)
@Composable
private fun PhotoDoodlePreview() {
    MyResumeTheme {
        PhotoPrint {
            PhotoPlaceholder(Modifier.fillMaxSize())
            PhotoDoodle(Modifier.fillMaxSize()) { 1f }
        }
    }
}

@Preview(name = "Contact sheet", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ContactSheetPreview(@PreviewParameter(ProfileProvider::class) profile: Profile) {
    MyResumeTheme {
        ContactSheet(profile = profile, onOpenLink = {}, onDismiss = {})
    }
}

@Composable
private fun rememberPin(): HeaderPin {
    val listState = rememberLazyListState()
    return remember(listState) { HeaderPin(listState) }
}
