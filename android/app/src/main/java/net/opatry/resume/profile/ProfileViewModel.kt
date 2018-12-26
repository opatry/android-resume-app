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

package net.opatry.resume.profile

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

class ProfileViewModel(private val repository: IProfileRepository) : ViewModel(), CoroutineScope {

    private val job = Job()
    override var coroutineContext: CoroutineContext = Dispatchers.Main + job

    val profileDisplayName: MutableLiveData<String> by lazy { MutableLiveData<String>() }
    val profileImageUrl: MutableLiveData<String> by lazy { MutableLiveData<String>() }

    init {
        // TODO define first value built-in app
        // TODO define caching policy to avoid useless query
        profileDisplayName.value = "TODO"
        profileImageUrl.value = null
    }

    fun fetchProfile() {
        if (profileImageUrl.value == null) {
            launch {
                val profile = repository.loadGravatarProfile()
                profileDisplayName.value = profile.displayName
                profileImageUrl.value = repository.getProfileImageUrl()
            }
        }
    }

    override fun onCleared() {
        job.cancel()
        super.onCleared()
    }
}
