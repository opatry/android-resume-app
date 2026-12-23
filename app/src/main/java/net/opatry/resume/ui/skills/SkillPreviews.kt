package net.opatry.resume.ui.skills

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import net.opatry.resume.designsystem.theme.MyResumeTheme
import net.opatry.resume.ui.preview.PreviewData

@Preview(name = "Skills", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SkillListPreview() {
    MyResumeTheme {
        SkillList(skills = PreviewData.skills, listState = rememberLazyListState())
    }
}
