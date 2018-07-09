package net.opatry.resume

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.main_activity.*
import net.opatry.resume.R.drawable.ic_launcher_background
import net.opatry.resume.R.layout.main_activity

class MainActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(main_activity)

        main_avatar.setImageResource(ic_launcher_background)
        main_name.text = "Olivier Patry"
    }

}
