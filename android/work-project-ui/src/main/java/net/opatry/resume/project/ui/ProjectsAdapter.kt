/*
 Copyright 2023 Olivier Patry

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

package net.opatry.resume.project.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import net.opatry.resume.project.IProjectDesc

// TODO move to android-utils
fun Context.getResourceIdByName(resIdName: String, resType: String) = resources.getIdentifier(resIdName, resType, packageName)

fun Context.getDrawableByName(name: String) = ResourcesCompat.getDrawable(resources, getResourceIdByName(name, "drawable"), theme)

sealed class ProjectDescViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    open fun unbind() = Unit

    class EmptyProject(parent: ViewGroup)
        : ProjectDescViewHolder(LayoutInflater.from(parent.context).inflate(LayoutId, parent, false)) {

        companion object {
            @LayoutRes
            val LayoutId = R.layout.empty_project
        }
    }

    class ConcreteProjectViewHolder(parent: ViewGroup)
        : ProjectDescViewHolder(LayoutInflater.from(parent.context).inflate(LayoutId, parent, false)) {

        private val projectName: TextView = itemView.findViewById(R.id.project_name)
        private val projectIcon: ImageView = itemView.findViewById(R.id.project_icon)

        fun bind(projectDesc: IProjectDesc) {
            val context = itemView.context
            projectName.text = projectDesc.name
            projectIcon.setImageDrawable(context.getDrawableByName(projectDesc.iconName))
        }

        companion object {
            @LayoutRes
            val LayoutId = R.layout.project_desc
        }
    }
}

val PROJECT_DESC_DIFF = object : DiffUtil.ItemCallback<IProjectDesc>() {
    override fun areItemsTheSame(oldItem: IProjectDesc, newItem: IProjectDesc) = oldItem == newItem

    override fun areContentsTheSame(oldItem: IProjectDesc, newItem: IProjectDesc) = true
}

val EMPTY_PROJECT = object : IProjectDesc {
    override val id = -1
    override val name = ""
    override val iconName = ""
}

class ProjectsAdapter : ListAdapter<IProjectDesc, ProjectDescViewHolder>(PROJECT_DESC_DIFF) {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int) = getItem(position).id.toLong()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = when (viewType) {
        ProjectDescViewHolder.EmptyProject.LayoutId -> ProjectDescViewHolder.EmptyProject(parent)
        else -> ProjectDescViewHolder.ConcreteProjectViewHolder(parent)
    }

    override fun onBindViewHolder(holder: ProjectDescViewHolder, position: Int) {
        when (holder) {
            is ProjectDescViewHolder.ConcreteProjectViewHolder -> holder.bind(getItem(position))
            is ProjectDescViewHolder.EmptyProject -> {}
        }
    }

    override fun onViewRecycled(holder: ProjectDescViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.unbind()
    }

    override fun getItemViewType(position: Int) = when (getItem(position)) {
        EMPTY_PROJECT -> ProjectDescViewHolder.EmptyProject.LayoutId
        else -> ProjectDescViewHolder.ConcreteProjectViewHolder.LayoutId
    }

    override fun submitList(list: List<IProjectDesc>?) {
        if (list.isNullOrEmpty()) {
            super.submitList(listOf(EMPTY_PROJECT))
        } else {
            super.submitList(list)
        }
    }
}
