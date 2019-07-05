package com.lvinagre.christmasbags

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.christmasbags.databinding.BagCardBinding
import com.lvinagre.christmasbags.databinding.FragmentBagListBinding
import com.lvinagre.christmasbags.viewmodels.BagListViewModel
import com.lvinagre.christmasbags.viewmodels.BagListViewModelFactory

/*
 * Bag List Fragment: Shows list of bags that can be guarded
 * and give the option to guard one.
 */
class BagListFragment : Fragment() {

    private val args: BagListFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val bagListViewModel = ViewModelProviders
            .of(this, BagListViewModelFactory(args.email, args.owningBagId))
            .get(BagListViewModel::class.java)

        val binding = FragmentBagListBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = this@BagListFragment
                bagList = bagListViewModel
                bagListRecyclerView.layoutManager = LinearLayoutManager(context)
                bagListRecyclerView.adapter = BagListAdapter(bagListViewModel)

                // Updates the layout when the ViewModel bag list is modified.
                // ================================================================================================================================================
                bagListViewModel.getBags().observe(this@BagListFragment, Observer {
                    bagListNoBagsHolder.visibility = if (it.size == 0) View.VISIBLE else View.GONE
                    bagListRecyclerView.visibility = if (it.size > 0) View.VISIBLE else View.GONE
                    if (it.size > 1) bagListRandom.show() else bagListRandom.hide()
                    (bagListRecyclerView.adapter as BagListAdapter).notifyDataSetChanged()
                })
                // ================================================================================================================================================

                // Sets button to adopt random bag.
                // ================================================================================================================================================
                bagListRandom.setOnClickListener { v ->
                    val bagIndex = (0 until bagListViewModel.getBags().value!!.size).shuffled().first()
                    bagListViewModel.findBagGuardian(bagListViewModel.getBags().value!![bagIndex].first)
                        .addOnSuccessListener { qs ->
                            if (qs.isEmpty) {
                                bagListViewModel.guardBag(
                                    bagListViewModel.email,
                                    bagListViewModel.getBags().value!![bagIndex].first
                                )
                                    .addOnSuccessListener {
                                        v.findNavController()?.popBackStack()
                                        Snackbar.make(
                                            v,
                                            v.context.getString(
                                                R.string.bag_list_bagGuarded,
                                                bagListViewModel.getBags().value!![bagIndex].second.name
                                            ),
                                            Snackbar.LENGTH_LONG
                                        )
                                            .show()
                                    }
                            } else {
                                bagListViewModel.removeBag(bagIndex)
                                bagListRandom.performClick()
                            }
                        }
                }
                // ================================================================================================================================================

                // Icons 8 reference for licence purpose (thanks Icons8 for the icons used on the bag card)
                // ================================================================================================================================================
                bagListIcons8.setOnClickListener {
                    val icons8Intent = Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.icons8_url)))
                    startActivity(icons8Intent)
                }
                // ================================================================================================================================================
            }

        return binding.root
    }
}

// Custom Adapter class to handle the bag list content.
// ================================================================================================================================================
class BagListAdapter(private val bagListViewModel: BagListViewModel) :
    RecyclerView.Adapter<BagListAdapter.BagItemViewHolder>() {

    // Inflate the bindable layout and pass it to the ViewHolder constructor.
    // ================================================================================================================================================
    override fun  onCreateViewHolder(parent: ViewGroup, viewType: Int): BagItemViewHolder {
        val binding = BagCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BagItemViewHolder(binding)
    }
    // ================================================================================================================================================

    override fun getItemCount() = bagListViewModel.getBags().value?.size ?: 0

    // Sets the content of the ViewHolder on bind.
    // The bag content to be shown and the button to guard the bag
    // ================================================================================================================================================
    override fun onBindViewHolder(holder: BagItemViewHolder, position: Int) {
        val bag = bagListViewModel.getBags().value!![position].second
        holder.binding.bag = bag
        holder.binding.bagCardGuardBag.setOnClickListener { v ->
            bagListViewModel.findBagGuardian(bagListViewModel.getBags().value!![position].first)
                .addOnSuccessListener { qs ->
                    if (qs.isEmpty) {
                        bagListViewModel.guardBag(
                            bagListViewModel.email,
                            bagListViewModel.getBags().value!![position].first
                        )
                            .addOnSuccessListener {
                                v.findNavController()?.popBackStack()
                                Snackbar.make(
                                    v,
                                    v.context.getString(
                                        R.string.bag_list_bagGuarded,
                                        bagListViewModel.getBags().value!![position].second.name
                                    ),
                                    Snackbar.LENGTH_LONG
                                )
                                    .show()
                            }
                    } else {
                        Snackbar.make(v, v.context.getString(R.string.bag_list_hasGuardian), Snackbar.LENGTH_LONG)
                            .show()
                        bagListViewModel.removeBag(position)
                    }
                }
        }
        holder.binding.executePendingBindings()
    }
    // ================================================================================================================================================

    // Class for the Recycler Adapter ViewHolder
    // The binding val is to set the (inflated layout) binding
    // ================================================================================================================================================
    class BagItemViewHolder(bagCardBinding: BagCardBinding) : RecyclerView.ViewHolder(bagCardBinding.root) {
        val binding: BagCardBinding = bagCardBinding
    }
    // ================================================================================================================================================
}
// ================================================================================================================================================