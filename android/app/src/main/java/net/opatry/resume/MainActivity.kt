/*
 Copyright 2018 Olivier Patry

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
import android.preference.PreferenceManager
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import kotlinx.android.synthetic.main.main_activity.*
import net.opatry.resume.R.layout.main_activity
import net.opatry.resume.profile.ProfileViewModel
import net.opatry.resume.profile.ProfileViewModelFactory
import net.opatry.resume.project.ui.ProjectsAdapter
import net.opatry.resume.project.ui.ProjectsViewModel
import java.io.File

fun <T> LiveData<T>.observe(lifecycleOwner: LifecycleOwner, atLeast: Lifecycle.State = Lifecycle.State.INITIALIZED, block: (value: T) -> Unit) {
    observe(lifecycleOwner, Observer<T> {
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(atLeast)) {
            block(it)
        }
    })
}

class MainActivity : AppCompatActivity() {

    private val prefsViewModel: PrefsViewModel by lazy {
        ViewModelProviders.of(this, PrefsViewModelFactory(PreferenceManager.getDefaultSharedPreferences(applicationContext))) // FIXME inject
                .get(PrefsViewModel::class.java)
    }

    private val profileViewModel: ProfileViewModel by lazy {
        ViewModelProviders.of(this, ProfileViewModelFactory(File(cacheDir, "profile.json"))) // FIXME define invalidate policy
                .get(ProfileViewModel::class.java)
    }

    private val projectsViewModel: ProjectsViewModel by lazy {
        ViewModelProviders.of(this)
                .get(ProjectsViewModel::class.java)
    }

    private val projectsAdapter = ProjectsAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(main_activity)

        prefsViewModel.nightMode.observe(this, Lifecycle.State.RESUMED) {
             recreate()
        }

        profileViewModel.profileDisplayName.observe(this) { displayName ->
            main_name.text = displayName
        }
        profileViewModel.fetchProfile()

        projects_list.adapter = projectsAdapter
        projectsViewModel.projectsListLive.observe(this) { projects ->
            projectsAdapter.submitList(projects)
        }
        projectsViewModel.fetchProjects()

        // FIXME in ViewModel?
        GlideApp.with(this)
                .load(profileViewModel.gravatar.imageUrl())
                .placeholder(R.mipmap.ic_launcher)
                .into(main_avatar)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem?) = when (item?.itemId) {
        R.id.main_daynight -> {
            prefsViewModel.toggleNightMode()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }
}
