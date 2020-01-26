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

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class ProfileData(val displayName: String, val imageUrl: String)

class ProfileViewModel(private val repository: IProfileRepository,
                       private val uiDispatcher: CoroutineDispatcher = Dispatchers.Main) : ViewModel() {

    private val _profile = MutableLiveData<ProfileData>()
    val profile: LiveData<ProfileData>
      get() = _profile

    init {
        // forces the display of a place holder
        _profile.value = ProfileData("", "")
        fetchProfile()
    }

    private fun fetchProfile() {
        viewModelScope.launch(uiDispatcher) {
            val profile = repository.getProfile()
            _profile.value = ProfileData(profile.displayName, profile.imageUrl)
        }
    }
}
