package com.lvinagre.christmasbags

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.christmasbags.databinding.FragmentBagLotteryBinding
import com.lvinagre.christmasbags.models.Bag
import com.lvinagre.christmasbags.viewmodels.BagLotteryViewModel
import com.lvinagre.christmasbags.viewmodels.BagLotteryViewModelFactory

/*
 * Bag Lottery Fragment: Manages own and guarded bags.
 */
class BagLotteryFragment : Fragment() {

    private val args: BagLotteryFragmentArgs by navArgs()
    private lateinit var bagLotteryViewModel: BagLotteryViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bagLotteryViewModel = ViewModelProviders
            .of(this, BagLotteryViewModelFactory(args.email))
            .get(BagLotteryViewModel::class.java)


        val binding = FragmentBagLotteryBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = this@BagLotteryFragment
                lottery = bagLotteryViewModel

                lotteryGreetText.text = getString(R.string.bag_lottery_salutation, args.username)

                // Sets button to view the current guarded bag.
                // ================================================================================================================================================
                lotteryGuardianCheck.setOnClickListener {
                    view?.findNavController()?.navigate(
                        BagLotteryFragmentDirections.actionBagLotteryFragmentToBagDetailFragment(
                            bagLotteryViewModel.getGuardingBag().value!!,
                            false,
                            bagLotteryViewModel.getGuardingBagOwner().value,
                            null
                        )
                    )
                }
                // ================================================================================================================================================

                // Sets button to abandon the current guarded bag.
                // ================================================================================================================================================
                lotteryGuardianAbandon.setOnClickListener {
                    bagLotteryViewModel.abandonGuardingBag()
                }
                // ================================================================================================================================================

                // Sets button to open the list of bags to guard.
                // ================================================================================================================================================
                lotteryGuardBag.setOnClickListener {
                    view?.findNavController()
                        ?.navigate(
                            BagLotteryFragmentDirections.actionBagLotteryFragmentToBagListFragment(
                                args.email,
                                bagLotteryViewModel.getMyBagId()
                            )
                        )
                }
                // ================================================================================================================================================

                // Sets button to update the user's bag.
                // ================================================================================================================================================
                lotteryOwnerUpdate.setOnClickListener {
                    view?.findNavController()?.navigate(
                        BagLotteryFragmentDirections.actionBagLotteryFragmentToBagDetailFragment(
                            bagLotteryViewModel.getMyBag().value!!,
                            true,
                            args.email,
                            bagLotteryViewModel.getMyBagId()
                        )
                    )
                }
                // ================================================================================================================================================

                // Sets button to abandon the user's bag.
                // It prevents the user from abandoning it if the bag already has a guardian.
                // ================================================================================================================================================
                lotteryOwnerAbandon.setOnClickListener { v ->
                    bagLotteryViewModel.getMyBagId()?.let { myBagId ->
                        bagLotteryViewModel.findMyBagGuardian(myBagId)
                            .addOnSuccessListener {
                                if (it.firstOrNull()?.id == null) {
                                    bagLotteryViewModel.abandonMyBag()
                                } else {
                                    Snackbar.make(v, getString(R.string.bag_lottery_hasGuardian), Snackbar.LENGTH_LONG)
                                        .show()
                                }
                            }
                    }
                }
                // ================================================================================================================================================

                // Sets button to abandon the user's bag.
                // It prevents the user from abandoning it if the bag already has a guardian.
                // ================================================================================================================================================
                lotteryOwnerBagDelivered.setOnClickListener { v ->
                    bagLotteryViewModel.getMyBagId()?.let { myBagId ->
                        bagLotteryViewModel.findMyBagGuardian(myBagId)
                            .addOnSuccessListener {
                                if (it.firstOrNull()?.id != null) {
                                    bagLotteryViewModel.checkMyBagDelivered()
                                } else {
                                    Snackbar.make(v, getString(R.string.bag_lottery_ownerNoGuardian), Snackbar.LENGTH_LONG)
                                        .show()
                                }
                            }
                    }
                }
                // ================================================================================================================================================

                // Sets button to create the user's bag.
                // ** bagOwner and bagId are null because they are still not saved into the Database.
                // ================================================================================================================================================
                lotteryCreateBag.setOnClickListener {
                    view?.findNavController()
                        ?.navigate(
                            BagLotteryFragmentDirections.actionBagLotteryFragmentToBagDetailFragment(
                                Bag(),
                                true,
                                null,
                                null
                            )
                        )
                }
                // ================================================================================================================================================
            }

        return binding.root
    }

    // Attaches the ViewModel's listeners when fragment is presented to the user.
    // ================================================================================================================================================
    override fun onResume() {
        bagLotteryViewModel.attachListener()
        super.onResume()
    }
    // ================================================================================================================================================

    // Detaches the ViewModel's listeners when fragment is presented to the user.
    // ================================================================================================================================================
    override fun onPause() {
        bagLotteryViewModel.removeListener()
        super.onPause()
    }
    // ================================================================================================================================================
}
