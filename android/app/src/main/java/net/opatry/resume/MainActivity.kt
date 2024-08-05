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

package net.opatry.resume

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.preference.PreferenceManager
import com.bumptech.glide.Glide
import net.opatry.resume.databinding.MainActivityBinding
import net.opatry.resume.profile.ProfileViewModel
import net.opatry.resume.project.ui.ProjectsAdapter
import net.opatry.resume.project.ui.ProjectsViewModel
import net.opatry.resume.util.openUrl

fun <T> LiveData<T>.observeWithState(lifecycleOwner: LifecycleOwner, atLeast: Lifecycle.State = Lifecycle.State.INITIALIZED, block: (value: T) -> Unit) {
    observe(lifecycleOwner) {
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(atLeast)) {
            block(it)
        }
    }
}

class MainActivity : AppCompatActivity() {

    private val prefs by lazy {
        AppsPrefsRepository(PreferenceManager.getDefaultSharedPreferences(application))
    }

    private val profileViewModel by viewModels<ProfileViewModel> { ProfileViewModel.Factory }

    private val projectsViewModel by viewModels<ProjectsViewModel> { ProjectsViewModel.Factory }

    // FIXME should be in a dedicated fragment
    private val projectsAdapter = ProjectsAdapter()

    private lateinit var viewBinding: MainActivityBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewBinding = MainActivityBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)

        prefs.nightMode.observeWithState(this, Lifecycle.State.RESUMED) {
            recreate()
        }

        profileViewModel.profile.observe(this) { profile ->
            viewBinding.mainName.text = profile.displayName
            Glide.with(this)
                .load(profile.imageUrl)
                .placeholder(R.mipmap.ic_launcher)
                .circleCrop()
                .into(viewBinding.mainAvatar)
        }

        viewBinding.projectsList.adapter = projectsAdapter
        projectsViewModel.projects.observe(this) { projects ->
            projectsAdapter.submitList(projects)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem) = when (item.itemId) {
        R.id.main_menu_daynight -> {
            prefs.toggleNightMode()
            true
        }

        R.id.main_menu_privacy_policy -> {
            openUrl(R.string.privacy_policy_url)
            true
        }

        else -> super.onOptionsItemSelected(item)
    }
}
