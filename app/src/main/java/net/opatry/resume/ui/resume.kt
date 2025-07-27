/*
 Copyright 2025 Olivier Patry

 Permission is hereby granted, free of charge, to any person obtaining
 a copy of this software and associated documentation files (the "Software"),
 to deal in the Software without restriction, including without limitation
 the rights to use, copy, modify, merge, publish, distribute, sublicense,
 and/or sell copies of the Software, and to permit persons to whom the Software
 is furnished to do so, subject to the following conditions:

 The above copyright notice and this permission notice shall be included in
 all copies or substantial portions of the Software.

 THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY
 CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
 TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE
 OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package net.opatry.resume.ui

import android.webkit.URLUtil
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.composables.icons.lucide.Github
import com.composables.icons.lucide.Linkedin
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Twitter
import kotlinx.coroutines.launch
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.opatry.json.resume.model.JsonResume
import net.opatry.resume.R
import java.text.SimpleDateFormat
import java.util.Locale
import net.opatry.resume.project.ui.R as ProjectUiR

@Serializable
sealed class Pane {
    @Serializable
    data object Profile : Pane()

    @Serializable
    data object Role : Pane()

    @Serializable
    data class RoleDetail(
        @SerialName("role")
        val role: JsonResume.Work
    ) : Pane()

    @Serializable
    data object Projects : Pane()

    @Serializable
    data class ProjectDetail(
        @SerialName("project")
        val project: JsonResume.Project
    ) : Pane()

    @Serializable
    data object Skills : Pane()
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ResumeScreen(resume: JsonResume) {
    // FIXME @Serializable is not enough to serialize in a Bundle
    //  would need a way to serialize/deserialize Pane with a callback
    //  -> crashes on config change or when leaving the app
    val navigator = rememberListDetailPaneScaffoldNavigator<Pane>()

    val scope = rememberCoroutineScope()

    BackHandler(navigator.canNavigateBack()) {
        scope.launch {
            navigator.navigateBack()
        }
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    val topAppBarElevation = animateDpAsState(
        navigator.currentDestination?.contentKey
            ?.let { 4.dp }
            ?: 0.dp,
        label = "top_app_bar_elevation"
    )
    val topAppBarHeightOffset = animateFloatAsState(
        navigator.currentDestination?.contentKey
            ?.let { -242f }
            ?: 0f,
//            ?.let { -TopAppBarDefaults.LargeAppBarExpandedHeight }
//            ?: -TopAppBarDefaults.LargeAppBarCollapsedHeight,
        label = "top_app_bar_height_offset"
    )
    scrollBehavior.state.heightOffset = topAppBarHeightOffset.value

    Scaffold(
        topBar = {
            Surface(shadowElevation = topAppBarElevation.value) {
                LargeTopAppBar(
//            TopAppBar(
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(resume.basics?.name ?: stringResource(R.string.app_name))
                            resume.basics?.label?.let { title ->
                                Text(title, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    },
                    navigationIcon = {
                        resume.basics?.picture?.let { picture ->
                            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                ProfilePicture(picture)
                            }
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            }
        },
    ) { innerPadding ->
        ListDetailPaneScaffold(
            modifier = Modifier.padding(innerPadding),
            directive = navigator.scaffoldDirective,
            value = navigator.scaffoldValue,
            listPane = {
                AnimatedPane {
                    LazyColumn {
                        resume.basics?.let { profile ->
                            item {
                                ListItem(
                                    headlineContent = { Text("Profile") },
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                Pane.Profile
                                            )
                                        }
                                    },
                                    leadingContent = {
                                        Icon(Icons.Outlined.Person, null)
                                    }
                                )
                            }
                        }

                        resume.work?.let {
                            item {
                                ListItem(
                                    headlineContent = { Text("Work") },
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                Pane.Role
                                            )
                                        }
                                    },
                                    leadingContent = {
                                        Icon(Icons.Outlined.WorkOutline, null)
                                    }
                                )
                            }
                        }

                        resume.projects?.let {
                            item {
                                ListItem(
                                    headlineContent = { Text("Projects") },
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                Pane.Projects
                                            )
                                        }
                                    },
                                    leadingContent = {
                                        Icon(Icons.Outlined.Inventory2, null)
                                    }
                                )
                            }
                        }

                        resume.skills?.let {
                            item {
                                ListItem(
                                    headlineContent = { Text("Skills") },
                                    modifier = Modifier.clickable {
                                        scope.launch {
                                            navigator.navigateTo(
                                                ListDetailPaneScaffoldRole.Detail,
                                                Pane.Skills
                                            )
                                        }
                                    },
                                    leadingContent = {
                                        Icon(Icons.Outlined.Engineering, null)
                                    }
                                )
                            }
                        }
                    }
                }
            },
            detailPane = {
                AnimatedPane {
                    when (navigator.currentDestination?.contentKey) {
                        null -> Text("EMPTY STATE CHOOSE PANE")
                        Pane.Profile -> ProfilePane(resume.basics!!)

                        Pane.Role -> RolePane(resume.work!!) { role ->
                            scope.launch {
                                navigator.navigateTo(
                                    ListDetailPaneScaffoldRole.Extra,
                                    Pane.RoleDetail(role)
                                )
                            }
                        }
                        Pane.Projects -> ProjectPane(resume.projects!!) { project ->
                            scope.launch {
                                navigator.navigateTo(
                                    ListDetailPaneScaffoldRole.Extra,
                                    Pane.ProjectDetail(project)
                                )
                            }
                        }

                        Pane.Skills -> SkillsPane(resume.skills!!)
                        is Pane.ProjectDetail -> Text("TODO PROJECT DETAIL") // SHOULDN'T, it's an extra pane
                        is Pane.RoleDetail -> Text("TODO ROLE DETAIL") // SHOULDN'T, it's an extra pane
                    }
                }
            },
            extraPane = {
                AnimatedPane {
                    when (val content = navigator.currentDestination?.contentKey) {
                        is Pane.RoleDetail -> RoleDetail(content.role)
                        is Pane.ProjectDetail -> ProjectDetail(content.project)
                        else -> Unit
                    }
                }
            }
        )

    }
}

@Composable
fun ProfilePicture(pictureUrl: String) {
    AsyncImage(
        pictureUrl, null,
        Modifier
            .clip(CircleShape)
            .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
    )
}

val JsonResume.Profile.icon: ImageVector?
    get() = when {
        network.equals("twitter", ignoreCase = true) -> Lucide.Twitter
        network.equals("github", ignoreCase = true) -> Lucide.Github
        network.equals("linkedin", ignoreCase = true) -> Lucide.Linkedin
        else -> null
    }

@Composable
fun SocialProfileItem(profile: JsonResume.Profile, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(profile.network!!) },
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            profile.icon?.let { icon ->
                Icon(icon, null)
            } ?: run {
                Spacer(Modifier.size(24.dp))
            }
        },
        trailingContent = {
            Icon(Icons.AutoMirrored.Outlined.OpenInNew, null)
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProfilePane(profile: JsonResume.Basics) {
    val uriHandler = LocalUriHandler.current

    Column(Modifier.padding(vertical = 16.dp, horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        profile.summary?.let { summary ->
            Text(summary, style = MaterialTheme.typography.bodyLarge)
        }

        if (!profile.profiles.isNullOrEmpty()) {
            LazyColumn {
                stickyHeader {
                    Text(
                        "Web links",
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                profile.profiles
                    ?.filter { it.network != null && it.url != null }
                    ?.let { profiles ->
                        profile.website?.let { website ->
                            item {
                                ListItem(
                                    headlineContent = { Text("Website") },
                                    modifier = Modifier.clickable {
                                        uriHandler.openUri(website)
                                    },
                                    leadingContent = { Icon(Icons.Outlined.Public, null) },
                                    trailingContent = { Icon(Icons.AutoMirrored.Outlined.OpenInNew, null) }
                                )
                            }
                        }
                        items(profiles) { profile ->
                            SocialProfileItem(profile) {
                                uriHandler.openUri(profile.url!!)
                            }
                        }
                    }
            }
        }
    }
}

@Composable
fun RolePane(roles: List<JsonResume.Work>, onClick: (JsonResume.Work) -> Unit) {
    // FIXME or group by company? (might be misleading if I worked for the same company multiple times)
    LazyColumn(Modifier.padding(vertical = 16.dp)) {
        items(roles) { role ->
            RoleRowItem(role) {
                onClick(role)
            }
        }
    }
}

@Composable
fun CompanyIcon(company: String, modifier: Modifier = Modifier) {
    when {
        company.contains("myscript", ignoreCase = true) ->
            // TODO
            Image(painterResource(R.drawable.logo_myscript), null, modifier)

        company.contains("microej", ignoreCase = true) ->
            Image(painterResource(ProjectUiR.drawable.microej), null, modifier)

        else -> Unit
    }
}

@Composable
fun RoleRowItem(role: JsonResume.Work, onClick: () -> Unit) {
    ListItem(
        overlineContent = {
            Text(role.company!!)
        },
        headlineContent = {
            Text(role.position!!, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            role.company?.let { company ->
                CompanyIcon(company, Modifier.size(24.dp))
            } ?: run {
                Spacer(Modifier.size(24.dp))
            }
        },
        supportingContent = {
            val sdf = SimpleDateFormat("MMM yyyy", Locale.getDefault())
            val startDate = sdf.format(role.startDate!!)
            val endDate = role.endDate?.let(sdf::format) ?: "Present"
            Text("$startDate - $endDate")
        }
    )
}

@Composable
fun RoleDetail(role: JsonResume.Work) {
    val uriHandler = LocalUriHandler.current

    val sdf = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    val era = if (role.startDate != null && role.endDate != null) {
        "${sdf.format(role.startDate!!)} - ${sdf.format(role.endDate!!)}"
    } else {
        null
    }
    Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            role.company?.let { company ->
                CompanyIcon(company, Modifier.size(48.dp))
            }
            Column(verticalArrangement = Arrangement.SpaceEvenly) {
                Text(
                    role.position!!,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (era != null) {
                    Text(era, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        role.summary?.let { summary ->
            Text(summary)
        }

        if (!role.highlights.isNullOrEmpty()) {
            Text("Highlights", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Column {
                role.highlights?.forEach { highlight ->
                    Text(" • $highlight")
                }
            }
        }

        role.website?.let { website ->
            TextButton(onClick = { uriHandler.openUri(website) }, Modifier.align(Alignment.CenterHorizontally)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${role.company}")
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, null)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProjectPane(projects: List<JsonResume.Project>, onClick: (JsonResume.Project) -> Unit) {
    LazyColumn(Modifier.padding(vertical = 16.dp)) {
        stickyHeader {
            Text(
                "Some significant projects I contributed to during my career.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(MaterialTheme.colorScheme.background),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        items(projects) { project ->
            ProjectRowItem(project) {
                onClick(project)
            }
        }
    }
}

@Composable
fun ProjectIcon(project: JsonResume.Project, modifier: Modifier = Modifier, useSpacerAsFallback: Boolean = true) {
    val name = project.name
    when {
        name == null -> if (useSpacerAsFallback) Spacer(modifier)
        name.contains("nebo", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_nebo), null, modifier)

        name.contains("calculator", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_calculator2), null, modifier)

        name.contains("delta dore", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_delta_dore), null, modifier)

        name.contains("microej", ignoreCase = true) ->
            Image(painterResource(ProjectUiR.drawable.microej), null, modifier)

        name.contains("dell", ignoreCase = true) ->
            Image(painterResource(R.drawable.logo_dell), null, modifier)

        name.contains("taskfolio", ignoreCase = true) ->
            Box(
                modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color(0xFF023232)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.CheckCircle,
                    null,
                    Modifier.fillMaxSize(.7f),
                    tint = Color(0xFF81FFDE)
                )
            }

        else -> if (useSpacerAsFallback) Spacer(modifier)
    }
}

@Composable
fun ProjectRowItem(project: JsonResume.Project, onClick: () -> Unit) {
    ListItem(
        headlineContent = {
            Text(project.name!!, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            ProjectIcon(project, Modifier.size(24.dp), useSpacerAsFallback = true)
        },
    )
}

@Composable
fun ProjectDetail(project: JsonResume.Project) {
    val uriHandler = LocalUriHandler.current

    val sdf = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    val era = if (project.startDate != null && project.endDate != null) {
        "${sdf.format(project.startDate!!)} - ${sdf.format(project.endDate!!)}"
    } else {
        null
    }
    Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ProjectIcon(project, Modifier.size(48.dp), useSpacerAsFallback = false)
            Column(verticalArrangement = Arrangement.SpaceEvenly) {
                Text(
                    project.name!!,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (era != null) {
                    Text(era, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        project.description?.let { description ->
            Text(description)
        }

        if (!project.highlights.isNullOrEmpty()) {
            Text("Highlights", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Column {
                project.highlights?.forEach { highlight ->
                    if (URLUtil.isNetworkUrl(highlight)) {
                        Text(
                            buildAnnotatedString {
                                append(" • ")
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.primary,
                                        textDecoration = TextDecoration.Underline
                                    )
                                ) {
                                    append(highlight)
                                }
                            },
                            Modifier.clickable { uriHandler.openUri(highlight) },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(" • $highlight")
                    }
                }
            }
        }

        project.url?.let { projectUrl ->
            TextButton(onClick = { uriHandler.openUri(projectUrl) }, Modifier.align(Alignment.CenterHorizontally)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Learn more")
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, null)
                }
            }
        }
    }
}

@Composable
fun SkillsPane(skills: List<JsonResume.Skill>) {
    LazyColumn(Modifier.padding(vertical = 16.dp)) {
        items(skills) { skill ->
            Skill(skill)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Skill(skill: JsonResume.Skill) {
    ListItem(
        headlineContent = { Text(skill.name!!, style = MaterialTheme.typography.titleMedium) },
        supportingContent = {
            FlowRow(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                skill.keywords?.forEach { keyword ->
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = .5f),
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Text(keyword, Modifier.padding(2.dp))
                    }
                }
            }
        }
    )
}