package com.example.educatorapp.Reuseable

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.educatorapp.R
import com.example.educatorapp.StudentDashboard.ProfileFragment.StudentProfileInfoFragment
import com.example.educatorapp.TeacherDashboard.ProfileFragment.TeacherProfileInfoFragment
import com.example.educatorapp.util.SessionManager

class EditProfileActivity : AppCompatActivity() {

    private lateinit var fieldsContainer: LinearLayout
    private lateinit var saveButton: Button
    private lateinit var cancelButton: ImageButton

    private lateinit var title: TextView
    private lateinit var fieldsList: List<Any>
    private lateinit var sectionTitle: String
    private lateinit var session: SessionManager
    private var sectionIndex: Int = -1

    // Map to store updated values before saving
    private val fieldViews = mutableMapOf<String, Any>() // label -> View (EditText, RadioGroup, Spinner) or "Upload"
    private val uploadedUris = mutableMapOf<String, String>() // label -> Uri string
    private var currentUploadLabel: String? = null

    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val label = currentUploadLabel ?: return@let
            uploadedUris[label] = it.toString()
            // Update UI to show uploaded status
            val container = fieldViews[label] as? View
            container?.findViewById<TextView>(R.id.upload_status)?.apply {
                text = "File Selected"
                setTextColor(getColor(R.color.success))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_layout)

        // Initialize session
        session = SessionManager(this)

        // Retrieve data from Intent
        sectionTitle = intent.getStringExtra("sectionTitle") ?: ""
        sectionIndex = intent.getIntExtra("sectionIndex", -1)

        // Safely retrieve the list
        val serializableExtra = intent.getSerializableExtra("editableFields")
        fieldsList = if (serializableExtra is List<*>) {
            serializableExtra.filterNotNull()
        } else {
            emptyList()
        }

        // Initialize views
        fieldsContainer = findViewById(R.id.fields_container)
        title = findViewById(R.id.topbar_title)
        saveButton = findViewById(R.id.btn_save)
        cancelButton = findViewById(R.id.btn_cancel)

        // Set title
        title.text = "Edit $sectionTitle"

        // Dynamically add field items
        for (field in fieldsList) {
            val fieldItemView = LayoutInflater.from(this).inflate(R.layout.edit_field_items, fieldsContainer, false)
            val labelTextView = fieldItemView.findViewById<TextView>(R.id.field_label)

            // Views
            val editText = fieldItemView.findViewById<EditText>(R.id.field_edit_text)
            val radioGroup = fieldItemView.findViewById<RadioGroup>(R.id.field_radio_group)
            val spinner = fieldItemView.findViewById<Spinner>(R.id.field_spinner)
            val uploadContainer = fieldItemView.findViewById<LinearLayout>(R.id.field_upload_container)
            val btnUpload = fieldItemView.findViewById<Button>(R.id.btn_upload)
            val uploadStatus = fieldItemView.findViewById<TextView>(R.id.upload_status)

            val label: String
            val initialValue: String?
            val isAction: Boolean

            when (field) {
                is StudentProfileInfoFragment.ProfileField.Detail -> {
                    label = field.label
                    initialValue = field.value
                    isAction = false
                }
                is StudentProfileInfoFragment.ProfileField.Action -> {
                    label = field.label
                    initialValue = null
                    isAction = true
                }
                is TeacherProfileInfoFragment.ProfileField.Detail -> {
                    label = field.label
                    initialValue = field.value
                    isAction = false
                }
                is TeacherProfileInfoFragment.ProfileField.Action -> {
                    label = field.label
                    initialValue = null
                    isAction = true
                }
                else -> continue
            }

            labelTextView.text = label

            // Check session for last saved info to override initial value if exists
            val savedValue = session.getProfileField(label)
            val valueToShow = if (savedValue.isNotEmpty()) savedValue else (initialValue ?: "")

            if (isAction) {
                editText.visibility = View.GONE
                uploadContainer.visibility = View.VISIBLE

                if (savedValue.isNotEmpty()) {
                    uploadStatus.text = "Current: Uploaded"
                    uploadStatus.setTextColor(getColor(R.color.success))
                    btnUpload.text = "Change"
                } else {
                    uploadStatus.text = "Not Uploaded"
                    uploadStatus.setTextColor(getColor(R.color.error))
                    btnUpload.text = "Upload"
                }

                btnUpload.setOnClickListener {
                    currentUploadLabel = label
                    filePickerLauncher.launch("*/*")
                }

                fieldViews[label] = uploadContainer
            } else {
                when (label) {
                    "Gender" -> {
                        editText.visibility = View.GONE
                        radioGroup.visibility = View.VISIBLE

                        when (valueToShow.lowercase()) {
                            "male" -> radioGroup.check(R.id.radio_male)
                            "female" -> radioGroup.check(R.id.radio_female)
                            else -> radioGroup.check(R.id.radio_other)
                        }
                        fieldViews[label] = radioGroup
                    }
                    "Nationality" -> {
                        editText.visibility = View.GONE
                        spinner.visibility = View.VISIBLE

                        val nationalities = listOf("Indian", "Other")
                        val adapter = ArrayAdapter(
                            this,
                            android.R.layout.simple_spinner_item,
                            nationalities
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinner.adapter = adapter

                        val position = nationalities.indexOf(valueToShow).coerceAtLeast(0)
                        spinner.setSelection(position)

                        fieldViews[label] = spinner
                    }
                    else -> {
                        editText.visibility = View.VISIBLE
                        editText.setText(valueToShow)
                        fieldViews[label] = editText
                    }
                }
            }
            fieldsContainer.addView(fieldItemView)
        }

        // Handle Save button
        saveButton.setOnClickListener {
            // Check for new upload URIs first
            for ((label, uri) in uploadedUris) {
                 session.saveProfileField(label, uri)
            }

            // Save other field values
            for ((label, view) in fieldViews) {
                var valueToSave: String? = null

                when (view) {
                    is EditText -> {
                        valueToSave = view.text.toString().trim()
                    }
                    is RadioGroup -> {
                        val selectedId = view.checkedRadioButtonId
                        if (selectedId != -1) {
                            val radioButton = view.findViewById<RadioButton>(selectedId)
                            valueToSave = radioButton.text.toString()
                        }
                    }
                    is Spinner -> {
                        valueToSave = view.selectedItem.toString()
                    }
                }

                if (valueToSave != null && valueToSave.isNotEmpty()) {
                    session.saveProfileField(label, valueToSave)
                }
            }

            // Return success result
            val resultIntent = Intent().apply {
                putExtra("sectionIndex", sectionIndex)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        // Handle Cancel button
        cancelButton.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
