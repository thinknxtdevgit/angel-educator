package com.example.educatorapp.StudentDashboard.ProfileFragment

import android.animation.LayoutTransition
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import com.example.educatorapp.R
import com.example.educatorapp.Reuseable.EditProfileActivity
import com.example.educatorapp.util.SessionManager
import dagger.hilt.android.AndroidEntryPoint
import java.io.Serializable
@AndroidEntryPoint
class StudentProfileInfoFragment : Fragment(R.layout.fragment_profile_info) {

    // ── Data models ────────────────────────────────────────────────
    sealed class ProfileField : Serializable {
        data class Detail(val label: String, val value: String, val editable: Boolean = true) : ProfileField()
        data class Action(val label: String) : ProfileField()
    }

    data class ProfileSection(val title: String, val fields: List<ProfileField>) : Serializable

    // ── State ──────────────────────────────────────────────────────
    private var currentlyExpandedIndex = -1
    private val sectionViews = mutableListOf<SectionViewHolder>()
    private lateinit var scrollView: NestedScrollView
    private lateinit var session: SessionManager
    private lateinit var container: LinearLayout
    private var currentUploadLabel: String? = null
    private var currentUploadSectionIndex: Int = -1

    private data class SectionViewHolder(
        val headerRow: View,
        val contentContainer: LinearLayout,
        val arrow: ImageView,
        val btnEdit: ImageButton,
        val sectionIndex: Int
    )
    private val editProfileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Refresh the section after successful save
            val sectionIndex = result.data?.getIntExtra("sectionIndex", -1) ?: -1
            if (sectionIndex != -1) {
                refreshSectionContent(sectionIndex)
                Toast.makeText(requireContext(), "Section updated", Toast.LENGTH_SHORT).show()
            }
        }
    }


    // ── Lifecycle ──────────────────────────────────────────────────
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())
        scrollView = view.findViewById(R.id.scrollView)
        container = view.findViewById(R.id.llSectionsContainer)

        // Enable layout transition so scroll bounds update on expand/collapse
        container.layoutTransition = LayoutTransition().apply {
            enableTransitionType(LayoutTransition.CHANGING)
        }

        inflateAllSections()

        // Expand "Basic Information" by default
        if (sectionViews.isNotEmpty()) {
            toggleSection(0)
        }
    }

    private fun inflateAllSections() {
        container.removeAllViews()
        sectionViews.clear()
        currentlyExpandedIndex = -1
        val sections = buildSections()
        inflateSections(container, sections)
    }

    // ── Build section data (reads saved values) ────────────────────
    private fun buildSections(): List<ProfileSection> = listOf(
        ProfileSection("Basic Information", listOf(
            ProfileField.Detail("Full Name", getSavedOrDefault("Full Name", session.getUserName() ?: "N/A")),
            ProfileField.Detail("Mobile No.", getSavedOrDefault("Mobile No.", "Not Provided")),
            ProfileField.Detail("Email Address", getSavedOrDefault("Email Address", session.getUserEmail() ?: "N/A")),
            ProfileField.Detail("Roll No.", getSavedOrDefault("Roll No.", "Pending Assignment")),
            ProfileField.Detail("About", getSavedOrDefault("About", "Student at ThinkNext")),
            ProfileField.Detail("Date of Joining", session.getJoinedDate() ?: "N/A", editable = false)
        )),
        ProfileSection("Parent's Information", listOf(
            ProfileField.Detail("Father's Name", getSavedOrDefault("Father's Name", "N/A")),
            ProfileField.Detail("Mother's Name", getSavedOrDefault("Mother's Name", "N/A")),
            ProfileField.Detail("Emergency Contact", getSavedOrDefault("Emergency Contact", "N/A"))
        )),
        ProfileSection("Personal Details", listOf(
            ProfileField.Detail("Date of Birth", getSavedOrDefault("Date of Birth", "Not Set")),
            ProfileField.Detail("Gender", getSavedOrDefault("Gender", "Not Set")),
            ProfileField.Detail("Nationality", getSavedOrDefault("Nationality", "Indian")),
            ProfileField.Detail("Blood Group", getSavedOrDefault("Blood Group", "N/A")),
            ProfileField.Detail("Aadhar Card No.", getSavedOrDefault("Aadhar Card No.", "XXXX-XXXX-XXXX")),
            ProfileField.Action("Aadhar Card Image"),
            ProfileField.Detail("PAN Card No.", getSavedOrDefault("PAN Card No.", "N/A")),
            ProfileField.Action("PAN Card Image"),
            ProfileField.Action("Signature Image")
        )),
        ProfileSection("Address", listOf(
            ProfileField.Detail("Permanent Address", getSavedOrDefault("Permanent Address", "Add Address")),
            ProfileField.Detail("Permanent PIN Code", getSavedOrDefault("Permanent PIN Code", "000000")),
            ProfileField.Detail("Correspondence Address", getSavedOrDefault("Correspondence Address", "Same as permanent")),
            ProfileField.Detail("Correspondence PIN Code", getSavedOrDefault("Correspondence PIN Code", "000000"))
        )),
        ProfileSection("Educational Details", listOf(
            ProfileField.Detail("College Name", getSavedOrDefault("College Name", "Not Set")),
            ProfileField.Detail("College Marks (%)", getSavedOrDefault("College Marks (%)", "N/A")),
            ProfileField.Action("College Result"),
            ProfileField.Detail("School Name", getSavedOrDefault("School Name", "Not Set")),
            ProfileField.Detail("XII Marks (%)", getSavedOrDefault("XII Marks (%)", "N/A")),
            ProfileField.Action("XII Result"),
            ProfileField.Detail("X Marks (%)", getSavedOrDefault("X Marks (%)", "N/A")),
            ProfileField.Action("X Result")
        ))
    )

    /** Returns the saved value for a field label, or the default if nothing saved yet. */
    private fun getSavedOrDefault(label: String, default: String): String {
        val saved = session.getProfileField(label)
        return if (saved.isNotEmpty()) saved else default
    }

    // ── Inflate all sections dynamically ───────────────────────────
    private fun inflateSections(container: LinearLayout, sections: List<ProfileSection>) {
        val inflater = LayoutInflater.from(requireContext())

        sections.forEachIndexed { index, section ->
            val sectionView = inflater.inflate(R.layout.item_section_header, container, false)

            // Header elements
            val tvNumber = sectionView.findViewById<TextView>(R.id.tvSectionNumber)
            val tvTitle = sectionView.findViewById<TextView>(R.id.tvSectionTitle)
            val btnEdit = sectionView.findViewById<ImageButton>(R.id.btnEditSection)
            val ivArrow = sectionView.findViewById<ImageView>(R.id.ivArrow)
            val headerRow = sectionView.findViewById<View>(R.id.headerRow)
            val contentContainer = sectionView.findViewById<LinearLayout>(R.id.contentContainer)

            // Edit icon starts hidden
            btnEdit.visibility = View.GONE

            // Set number badge dynamically
            tvNumber.text = (index + 1).toString()
            tvTitle.text = section.title

            // Populate content fields
            populateFields(inflater, contentContainer, section.fields, index)

            // Store view references
            val holder = SectionViewHolder(headerRow, contentContainer, ivArrow, btnEdit, index)
            sectionViews.add(holder)

            // Header click → accordion toggle
            headerRow.setOnClickListener {
                toggleSection(index)
            }

            // Edit icon click → show edit dialog for this section's Detail fields
            btnEdit.setOnClickListener {
                showEditActivity(section, index)
            }

            container.addView(sectionView)
        }
    }
    // ── Launch edit activity ───────────────────────────────────────────────
    private fun showEditActivity(section: ProfileSection, sectionIndex: Int) {
        val editableFields = section.fields.filter {
            (it is ProfileField.Detail && it.editable) || (it is ProfileField.Action)
        }

        if (editableFields.isEmpty()) {
            Toast.makeText(requireContext(), "No editable fields in this section", Toast.LENGTH_SHORT).show()
            return
        }

        // Launch the EditProfileActivity with data
        val intent = Intent(requireActivity(), EditProfileActivity::class.java).apply {
            putExtra("sectionTitle", section.title)
            putExtra("sectionIndex", sectionIndex)
            // Pass fields as a serializable list
            putExtra("editableFields", ArrayList(editableFields))
        }
        editProfileLauncher.launch(intent)
    }
    // ── Populate fields inside a section ───────────────────────────
    private fun populateFields(inflater: LayoutInflater, container: LinearLayout, fields: List<ProfileField>, sectionIndex: Int) {
        for (field in fields) {
            when (field) {
                is ProfileField.Detail -> {
                    val itemView = inflater.inflate(R.layout.item_profile_detail, container, false)
                    itemView.findViewById<TextView>(R.id.tvLabel).text = field.label
                    itemView.findViewById<TextView>(R.id.tvValue).text = field.value
                    container.addView(itemView)
                }
                is ProfileField.Action -> {
                    val itemView = inflater.inflate(R.layout.item_profile_action, container, false)
                    val tvStatus = itemView.findViewById<TextView>(R.id.tvStatus)
                    val btnAction = itemView.findViewById<Button>(R.id.btnAction)

                    itemView.findViewById<TextView>(R.id.tvActionLabel).text = field.label

                    // Check if file is already uploaded
                    val savedUri = session.getProfileField(field.label)
                    if (savedUri.isNotEmpty()) {
                        tvStatus.text = "Uploaded"
                        tvStatus.setTextColor(resources.getColor(R.color.success, null))
                        btnAction.text = "Change"
                    } else {
                        tvStatus.text = "Not Uploaded"
                        tvStatus.setTextColor(resources.getColor(R.color.error, null))
                        btnAction.text = "Upload"
                    }

                    // View only mode - no buttons
                    btnAction.visibility = View.GONE
                    container.addView(itemView)
                }
            }
        }
    }

    // ── Refresh a single section's content after edit ──────────────
    private fun refreshSectionContent(sectionIndex: Int) {
        val holder = sectionViews.getOrNull(sectionIndex) ?: return
        val contentContainer = holder.contentContainer
        contentContainer.removeAllViews()

        val sections = buildSections()
        val section = sections[sectionIndex]
        val inflater = LayoutInflater.from(requireContext())
        populateFields(inflater, contentContainer, section.fields, sectionIndex)
    }

    // ── Accordion toggle: only one section open at a time ──────────
    private fun toggleSection(index: Int) {
        if (index == currentlyExpandedIndex) {
            collapseSection(index)
            currentlyExpandedIndex = -1
        } else {
            if (currentlyExpandedIndex != -1) {
                collapseSection(currentlyExpandedIndex)
            }
            expandSection(index)
            currentlyExpandedIndex = index
        }
    }

    private fun expandSection(index: Int) {
        val holder = sectionViews[index]
        holder.contentContainer.visibility = View.VISIBLE
        holder.btnEdit.visibility = View.VISIBLE
        holder.arrow.animate().rotation(180f).setDuration(200).start()

        // Scroll to the expanded section
        holder.headerRow.post {
            scrollView.smoothScrollTo(0, holder.headerRow.top)
        }
    }

    private fun collapseSection(index: Int) {
        val holder = sectionViews[index]
        holder.contentContainer.visibility = View.GONE
        holder.btnEdit.visibility = View.GONE
        holder.arrow.animate().rotation(0f).setDuration(200).start()
    }
}