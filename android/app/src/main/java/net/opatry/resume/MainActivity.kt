/*
 Copyright 2020 Olivier Patry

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

package net.opatry.resume

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.main_activity.*
import net.opatry.resume.R.layout.main_activity
import net.opatry.resume.profile.ProfileViewModel
import net.opatry.resume.project.ui.ProjectsAdapter
import net.opatry.resume.project.ui.ProjectsViewModel
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

fun <T> LiveData<T>.observe(lifecycleOwner: LifecycleOwner, atLeast: Lifecycle.State = Lifecycle.State.INITIALIZED, block: (value: T) -> Unit) {
    observe(lifecycleOwner, Observer<T> {
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(atLeast)) {
            block(it)
        }
    })
}

class MainActivity : AppCompatActivity() {

    private val prefs by inject<AppsPrefsRepository>()

    private val profileViewModel by viewModel<ProfileViewModel>()

    private val projectsViewModel by viewModel<ProjectsViewModel>()

    // FIXME should be in a dedicated fragment
    private val projectsAdapter = ProjectsAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(main_activity)

        prefs.nightMode.observe(this, Lifecycle.State.RESUMED) {
             recreate()
        }

        profileViewModel.profileDisplayName.observe(this) { displayName ->
            main_name.text = displayName
        }

        profileViewModel.profileImageUrl.observe(this) { profileImageUrl ->
            GlideApp.with(this)
                    .load(profileImageUrl)
                    .placeholder(R.mipmap.ic_launcher)
                    .circleCrop()
                    .into(main_avatar)
        }
        profileViewModel.fetchProfile()

        projects_list.adapter = projectsAdapter
        projectsViewModel.projectsListLive.observe(this) { projects ->
            projectsAdapter.submitList(projects)
        }
        projectsViewModel.fetchProjects()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem?) = when (item?.itemId) {
        R.id.main_daynight -> {
            prefs.toggleNightMode()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
