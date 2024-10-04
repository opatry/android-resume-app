/*
 Copyright 2024 Olivier Patry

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

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.composables.icons.lucide.Github
import com.composables.icons.lucide.Linkedin
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Twitter
import net.opatry.json.resume.model.JsonResume
import net.opatry.resume.R

enum class Pane {
    Profile,
    Work,
    Projects,
    Skills,
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ResumeScreen(resume: JsonResume) {
    val uriHandler = LocalUriHandler.current
    val navigator = rememberListDetailPaneScaffoldNavigator<Pane>()

    BackHandler(navigator.canNavigateBack()) {
        navigator.navigateBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(resume.basics?.name ?: stringResource(R.string.app_name)) },
                navigationIcon = {
                    resume.basics?.picture?.let { picture ->
                        ProfilePicture(picture)
                    }
                }
            )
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
                                        navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, Pane.Profile)
                                    },
                                    leadingContent = {
                                        Crossfade(
                                            targetState = profile.image,
                                            label = "avatar_crossfade"
                                        ) { pictureUrl ->
                                            when (pictureUrl) {
                                                null -> Icon(Icons.Outlined.Person, null)
                                                else -> ProfilePicture(pictureUrl)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        resume.work?.let {
                            item {
                                ListItem(
                                    headlineContent = { Text("Work") },
                                    modifier = Modifier.clickable {
                                        navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, Pane.Work)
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
                                        navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, Pane.Projects)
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
                                        navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, Pane.Skills)
                                    },
                                    leadingContent = {
                                        Icon(Icons.Outlined.Engineering, null)
                                    }
                                )
                            }
                        }

                        val profiles =
                            resume.basics?.profiles?.filter { it.network != null && it.url != null } ?: emptyList()
                        items(profiles) { profile ->
                            SocialProfileItem(profile) {
                                uriHandler.openUri(profile.url!!)
                            }
                        }
                    }
                }
            },
            detailPane = {
                AnimatedPane {
                    when (navigator.currentDestination?.content) {
                        null -> Text("EMPTY STATE CHOOSE PANE")
                        Pane.Profile -> resume.basics?.image?.let { ProfilePicture(it) }
                            ?: run { Text("NO PROFILE PICTURE") }

                        Pane.Work -> RolePane(resume.work!!)
                        Pane.Projects -> ProjectPane(resume.projects!!)
                        Pane.Skills -> Text("TODO SKILLS")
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

@Composable
fun RolePane(roles: List<JsonResume.Work>) {
    LazyColumn {
        items(roles) { role ->
            Role(role)
        }
    }
}

@Composable
fun Role(role: JsonResume.Work) {
    Text("ROLE ${role.position}")
}

@Composable
fun ProjectPane(projects: List<JsonResume.Project>) {
    LazyColumn {
        items(projects) { project ->
            Project(project)
        }
    }
}

@Composable
fun Project(project: JsonResume.Project) {
    Text("PROJ ${project.name}")
}