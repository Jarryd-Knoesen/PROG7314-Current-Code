package com.example.prog7314_mobile_app_v2

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.prog7314_mobile_app_v2.RoomDB.UserSession.UserSessionRepository
import kotlinx.coroutines.launch

class FragmentProfile : Fragment() {
    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        val btnSettings = view.findViewById<Button>(R.id.btnSettings)
        val tvName = view.findViewById<TextView>(R.id.tvProfileName)
        val tvEmail = view.findViewById<TextView>(R.id.tvProfileEmail)

        // Load saved session
        val repo = UserSessionRepository(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            val session = repo.getSession()

            if (session != null) {
                tvName.text = "${session.firstName} ${session.surname}"
                tvEmail.text = session.email
            }
        }

        btnSettings.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, FragmentSettings())
                .addToBackStack(null)
                .commit()

            (requireActivity() as AppCompatActivity)
                .supportActionBar
                ?.setDisplayHomeAsUpEnabled(true)
        }

        return view
    }
}
