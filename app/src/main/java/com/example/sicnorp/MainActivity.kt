package com.example.sicnorp

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.net.Uri
import android.os.Bundle
import android.telecom.TelecomManager
import android.text.InputType
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermissions(
            arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.POST_NOTIFICATIONS), 1
        )

        val number = EditText(this).apply {
            hint = "Номер телефона"
            inputType = InputType.TYPE_CLASS_PHONE
        }
        val callBtn = Button(this).apply {
            text = "Позвонить"
            setOnClickListener {
                val n = number.text.toString().trim()
                if (n.isNotEmpty()) {
                    getSystemService(TelecomManager::class.java)
                        .placeCall(Uri.fromParts("tel", n, null), Bundle())
                }
            }
        }
        val roleBtn = Button(this).apply {
            text = "Сделать звонилкой по умолчанию"
            setOnClickListener {
                val rm = getSystemService(RoleManager::class.java)
                startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_DIALER), 2)
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            addView(roleBtn); addView(number); addView(callBtn)
        })
    }
}
