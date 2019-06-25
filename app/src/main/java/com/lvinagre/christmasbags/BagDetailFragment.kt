package com.lvinagre.christmasbags

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat.getSystemService
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.findNavController
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.christmasbags.databinding.FragmentBagDetailBinding
import com.lvinagre.christmasbags.models.Bag
import com.lvinagre.christmasbags.viewmodels.BagDetailViewModel
import com.lvinagre.christmasbags.viewmodels.BagDetailViewModelFactory
import kotlinx.android.synthetic.main.fragment_bag_detail.*

/*
 * Bag Detail Fragment: Shows content of a bag or an editable form to create one.
 */
class BagDetailFragment : Fragment() {

    private val args: BagDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val email: String? = context?.getSharedPreferences(getString(R.string.shared_preferences), 0)
            ?.getString(getString(R.string.settings_userEmail), null)

        val bagDetailViewModel = ViewModelProviders
            .of(this, BagDetailViewModelFactory(args.bag, args.bagOwner))
            .get(BagDetailViewModel::class.java)

        val binding = FragmentBagDetailBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = this@BagDetailFragment
                bagDetail = bagDetailViewModel
                isEditable = args.editable

                // Sets gender according to bag value
                // ================================================================================================================================================
                bagDetailViewModel.getBag().observe(this@BagDetailFragment, Observer {
                    if (it.gender == "F") bagDetailGenderRadio.check(bagDetailGenderF.id)
                    else if (it.gender == "M") bagDetailGenderRadio.check(bagDetailGenderM.id)
                })
                // ================================================================================================================================================


                // Sets the button to create the user bag.
                // ================================================================================================================================================
                detailBagCreate.setOnClickListener { v ->
                    if (validBag())
                        email?.let { email ->
                            bagDetailViewModel.createBag(fillBag())
                                .addOnSuccessListener { doc ->
                                    bagDetailViewModel.createMyBagRef(email, doc.id)
                                        .addOnSuccessListener {
                                            view?.findNavController()?.popBackStack()
                                            getSystemService(
                                                v.context,
                                                InputMethodManager::class.java
                                            )?.hideSoftInputFromWindow(view?.windowToken, 0)
                                            Snackbar.make(
                                                v,
                                                getString(R.string.bag_detail_created),
                                                Snackbar.LENGTH_SHORT
                                            ).show()
                                        }
                                }
                        }
                }
                // ================================================================================================================================================

                // Sets the button to update the user bag.
                // ================================================================================================================================================
                detailBagUpdate.setOnClickListener { v ->
                    if (validBag())
                        args.bagId?.let { bagId ->
                            bagDetailViewModel
                                .updateBag(bagId, fillBag())
                                .addOnSuccessListener {
                                    view?.findNavController()?.popBackStack()
                                    getSystemService(
                                        v.context,
                                        InputMethodManager::class.java
                                    )?.hideSoftInputFromWindow(view?.windowToken, 0)
                                    Snackbar.make(v, getString(R.string.bag_detail_updated), Snackbar.LENGTH_SHORT)
                                        .show()
                                }
                        }
                }
                // ================================================================================================================================================

                // Icons 8 reference for licence purpose (thanks Icons8 for the icons used on the bag card)
                // ================================================================================================================================================
                bagDetailIcons8.setOnClickListener {
                    val icons8Intent = Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.icons8_url)))
                    startActivity(icons8Intent)
                }
                // ================================================================================================================================================
            }

        return binding.root
    }

    // Check if the bag content is valid (all info has been filled)
    // ================================================================================================================================================
    private fun validBag(): Boolean = !detail_bagNameTextView.editText?.text.isNullOrBlank()
            && !detail_bagAgeTextView.editText?.text.isNullOrBlank()
            && bag_detail_gender_radio.checkedRadioButtonId != -1
            && !detail_bagShoeSizeTextView.editText?.text.isNullOrBlank()
            && !detail_bagShirtSizeTextView.editText?.text.isNullOrBlank()
            && !detail_bagPantsSizeTextView.editText?.text.isNullOrBlank()
            && !detail_bagToyTextView.editText?.text.isNullOrBlank()

    // Create a bag with the content from the bag form.
    // ================================================================================================================================================
    private fun fillBag(): Bag {
        return Bag(
            detail_bagNameTextView.editText?.text.toString(),
            detail_bagAgeTextView.editText?.text.toString().toInt(),
            if (bag_detail_gender_F.isChecked) "F" else "M",
            detail_bagShoeSizeTextView.editText?.text.toString().toDouble(),
            detail_bagShirtSizeTextView.editText?.text.toString().toUpperCase(),
            detail_bagPantsSizeTextView.editText?.text.toString().toUpperCase(),
            detail_bagToyTextView.editText?.text.toString()
        )
    }
    // ================================================================================================================================================
}
