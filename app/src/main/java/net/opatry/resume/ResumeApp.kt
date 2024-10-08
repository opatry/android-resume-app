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

import android.app.Application
import android.os.Build
import android.os.StrictMode
import net.opatry.resume.profile.GravatarProfileRepository
import net.opatry.resume.profile.IProfileRepository
import net.opatry.resume.project.IProjectRepository
import net.opatry.resume.project.StaticProjectRepository
import java.io.File


class ResumeApp : Application(), IProfileRepository.Provider, IProjectRepository.Provider {

    private lateinit var profileRepository: IProfileRepository
    private lateinit var projectRepository: IProjectRepository

    override fun onCreate() {
        if (BuildConfig.DEBUG) {
            configureStrictMode()
        }

        super.onCreate()

        profileRepository = GravatarProfileRepository(File(filesDir, "profile.json"))
        projectRepository = StaticProjectRepository
    }

    private fun configureStrictMode() {
        val threadPolicyBuilder = StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            threadPolicyBuilder.detectResourceMismatches()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            threadPolicyBuilder.detectUnbufferedIo()
        }
        StrictMode.setThreadPolicy(threadPolicyBuilder
                .penaltyLog()
                .penaltyFlashScreen()
                .build())

        val vmPolicyBuilder = StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .detectActivityLeaks()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vmPolicyBuilder.detectContentUriWithoutPermission()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            vmPolicyBuilder.detectNonSdkApiUsage()
        }
        StrictMode.setVmPolicy(vmPolicyBuilder
                .penaltyLog()
                .build())
    }

    override fun provideProfileRepository(): IProfileRepository {
        return profileRepository
    }

    override fun provideProjectRepository(): IProjectRepository {
        return projectRepository
    }

}
