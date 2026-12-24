package manoellribeiro.dev.martp.scenes.userInfoBottomSheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import manoellribeiro.dev.martp.core.data.local.entities.UserInfoEntity
import manoellribeiro.dev.martp.core.extensions.visible
import manoellribeiro.dev.martp.databinding.FragmentSetUserInfoBottomSheetBinding
import manoellribeiro.dev.martp.scenes.createNewMapArt.CreateNewMapArtUiState
import manoellribeiro.dev.martp.scenes.createNewMapArt.CreateNewMapArtViewModel

class SetUserInfoBottomSheetFragment: BottomSheetDialogFragment() {

    companion object {
        const val requestKey = "SetUserInfoBottomSheetFragment"
        private const val idKey = "id"
        private const val usernameKey = "username"
        private const val emailKey = "email"

        fun newInstance(userInfo: UserInfoEntity) = SetUserInfoBottomSheetFragment().apply {
            arguments = userInfo.toBundle()
        }

        fun userInfoFrom(bundle: Bundle) = UserInfoEntity(
            id = bundle.getString(idKey).orEmpty(),
            username = bundle.getString(usernameKey),
            email = bundle.getString(emailKey)
        )

        private fun UserInfoEntity.toBundle() = bundleOf(
            idKey to id,
            usernameKey to username,
            emailKey to email
        )
    }

    private val viewModel: CreateNewMapArtViewModel by activityViewModels()
    private lateinit var binding: FragmentSetUserInfoBottomSheetBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSetUserInfoBottomSheetBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupViews()
        setupObservables()
    }

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.apply {
            skipCollapsed = true
            state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    private fun setupObservables() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state
                .flowWithLifecycle(viewLifecycleOwner.lifecycle)
                .collect { state ->
                    val isArtReady = state is CreateNewMapArtUiState.ImageDownloaded
                    binding.saveWithNameMB.isEnabled = isArtReady
                    binding.saveAnonymouslyMB.isEnabled = isArtReady
                }
        }
    }

    private fun setupViews() = with(binding) {
        val userInfo = userInfoFrom(requireArguments())
        if(userInfo.username.isNullOrEmpty()) saveAnonymouslyMB.visible()
        usernameMTI.currentText = userInfo.username.orEmpty()
        emailMTI.currentText = userInfo.email.orEmpty()
        saveAnonymouslyMB.setOnClickListener {
            sendResult(userInfo)
        }
        saveWithNameMB.setOnClickListener {
            sendResult(
                userInfo.copy(
                    username = usernameMTI.currentText,
                    email = emailMTI.currentText
                )
            )
        }
    }

    private fun sendResult(userInfo: UserInfoEntity) {
        setFragmentResult(requestKey, userInfo.toBundle())
        dismiss()
    }

}
