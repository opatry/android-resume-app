package net.opatry.resume.ui.profile

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.ui.preview.PreviewData

@Preview(name = "Profile, without picture", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfileWithoutPicturePreview() {
    MyResumeTheme {
        ProfileSection(
            profile = PreviewData.profile,
            listState = rememberLazyListState(),
            reveal = ProfileReveal(isDone = true),
            onOpenLink = {},
            onOpenAbout = {},
        )
    }
}

@Preview(name = "Profile, with picture", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfileWithPicturePreview() {
    MyResumeTheme {
        ProfileSection(
            profile = PreviewData.profileWithPicture,
            listState = rememberLazyListState(),
            reveal = ProfileReveal(isDone = true),
            onOpenLink = {},
            onOpenAbout = {},
        )
    }
}

@Preview(name = "Profile, largest font", showBackground = true, widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun ProfileLargeFontPreview() {
    MyResumeTheme {
        ProfileSection(
            profile = PreviewData.profile,
            listState = rememberLazyListState(),
            reveal = ProfileReveal(isDone = true),
            onOpenLink = {},
            onOpenAbout = {},
        )
    }
}

@Preview(name = "Profile, landscape", showBackground = true, widthDp = 844, heightDp = 390)
@Composable
private fun ProfileLandscapePreview() {
    MyResumeTheme {
        ProfileSection(
            profile = PreviewData.profile,
            listState = rememberLazyListState(),
            reveal = ProfileReveal(isDone = true),
            onOpenLink = {},
            onOpenAbout = {},
        )
    }
}
