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

package net.opatry.resume.project

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

interface IProjectDesc {
    val id: Int
    val name: String
    val iconName: String
}

private data class ProjectDesc(override val id: Int, override val name: String, override val iconName: String) : IProjectDesc

interface IProject {
    val projectDesc: IProjectDesc
}

private data class Project(override val projectDesc: ProjectDesc) : IProject {
}

interface IProjectRepository {
    fun interface Provider {
        fun provideProjectRepository(): IProjectRepository
    }
    suspend fun getProjects(): List<IProjectDesc>
}

object StubProjectRepository : IProjectRepository {
    private val projectsList = mutableListOf<IProjectDesc>()

    override suspend fun getProjects() = withContext(Dispatchers.IO) {
        delay(1500)
        repeat(10) {
            projectsList += ProjectDesc(it, "FOOO $it", "foo")
        }
        return@withContext projectsList
    }
}

/**
 * Hardcoded concrete projects until local storage format and remote data API defined.
 */
object StaticProjectRepository : IProjectRepository {
    private val projectsList = mutableListOf<IProjectDesc>()

    override suspend fun getProjects() = withContext(Dispatchers.IO) {
        if (projectsList.isEmpty()) {
            projectsList += ProjectDesc(projectsList.size, "MyScript Nebo", "nebo")
            projectsList += ProjectDesc(projectsList.size, "MyScript Calculator", "calculator")
            projectsList += ProjectDesc(projectsList.size, "MicroEJ", "microej")
        }
        return@withContext projectsList
    }
}
